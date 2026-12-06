package asia.jpedu.mail.notification

import android.content.Context
import androidx.work.*
import androidx.work.ExistingWorkPolicy.*
import androidx.work.ListenableWorker.Result
import asia.jpedu.mail.data.local.*
import asia.jpedu.mail.data.model.*
import asia.jpedu.mail.data.remote.ApiClientFactory.create
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.*
import okhttp3.ResponseBody
import retrofit2.Response
import java.security.MessageDigest
import java.util.concurrent.TimeUnit.*
import kotlin.coroutines.resume

object FcmDeviceSyncManager {
  private const val WORK = "jmail_fcm_sync"; private const val MAX = 5; private const val DAY = 86_400_000L
  private fun key(s: SessionData) = if (s.isLoggedIn && SessionStore.hasCanonicalAccountKey(s)) SessionStore.accountKey(s) else null
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1))
  private val lock = Mutex()
  fun onNewToken(c: Context, t: String) { val v = t.trim().ifEmpty { return }; val a = c.applicationContext; go(a) { SessionStore(a).run { putFcmMeta(fcmMeta().copy(tok = v)) } } }
  fun syncCurrent(c: Context) = go(c.applicationContext) {}
  fun onAccountChanged(c: Context, old: SessionData) = leave(c, old, true)
  fun onLogout(c: Context, old: SessionData, del: Boolean = false) = leave(c, old, !del)
  private fun go(a: Context, pre: suspend () -> Unit) { scope.launch { try { lock.withLock { pre(); sync(a, true) } } catch (e: CancellationException) { throw e } catch (_: Throwable) {} } }
  private fun leave(c: Context, old: SessionData, q: Boolean) {
    val a = c.applicationContext; go(a) {
      val k = key(old) ?: return@go; val st = SessionStore(a); val m = st.fcmMeta()
      if (!q) drop(st) { it.k == k }
      if (m.rKey != k || m.rSt == 0) return@go
      st.putFcmMeta(clr(m))
      if (q && st.isPrefsEncrypted) {
        val p = FcmUnreg(k, m.rTok, old.copy(baseUrl = SessionStore.normalizeBaseUrl(old.baseUrl)), System.currentTimeMillis())
        st.putFcmPend((st.fcmPend().filterNot { it.k == k && it.t == m.rTok } + p).takeLast(MAX))
      } else unreg(old, m.rTok)
    }
  }
  suspend fun runWork(c: Context, n: Int): Result = lock.withLock {
    val a = c.applicationContext; val o = sync(a, false)
    if (o > 0L) { enq(a, o, APPEND_OR_REPLACE); Result.success() } else if (o < 0L && n < MAX) Result.retry() else Result.success()
  }
  private fun clr(m: FcmMeta) = m.copy(rSt = 0, rKey = "", rTok = "", rAt = 0L)
  private fun drop(st: SessionStore, f: (FcmUnreg) -> Boolean) { st.fcmPend().let { l -> l.filterNot(f).takeIf { it.size != l.size }?.let(st::putFcmPend) } }
  private suspend fun sync(a: Context, sched: Boolean): Long {
    val st = SessionStore(a); val now = System.currentTimeMillis(); val s = st.loadSession()
    val on = st.loadPreferences().newMailNotificationsEnabled; val k = key(s); var m = st.fcmMeta()
    val po = drain(st, if (k != null && on) k else null, m.tok, now)
    if (k == null || !on) {
      val oo = if (k != null && m.rKey == k && m.rSt != 0) unreg(s, m.rTok).let { r -> if (r == -4L) -1L else if (r > 0L) r else { st.putFcmMeta(clr(m)); 0L } } else 0L
      if (!s.isLoggedIn && st.fcmPend().isEmpty()) { runCatching { WorkManager.getInstance(a).cancelUniqueWork(WORK) }; return 0L }
      return end(a, sched, mrg(po, oo))
    }
    val base = SessionStore.normalizeBaseUrl(s.baseUrl)
    (m.ep[base] ?: 0L).takeIf { it > now }?.let { return end(a, sched, mrg(po, it - now)) }
    val cred = if (s.authMode == AuthMode.ADMIN) s.adminPassword else s.addressJwt
    val fp = MessageDigest.getInstance("SHA-256").digest("${s.authMode}|$base|$cred|${s.customAuth}".toByteArray()).joinToString("") { "%02x".format(it) }
    if (m.fp[k] == fp) return end(a, sched, po)
    val (tok, rt) = fetchTok(a, st, m, now); m = st.fcmMeta()
    if (tok.isEmpty()) return end(a, sched, if (rt) -1L else po)
    drop(st) { it.k == k && it.t == tok }
    if (m.rSt == 2 && m.rKey == k && m.rTok == tok && now - m.rAt < 7L * DAY) return end(a, sched, po)
    val prev = m.rTok.takeIf { m.rKey == k && m.rSt != 0 && it != tok }
    val r = call { create { s }.registerDevice(DeviceRegisterRequest(tok)) }
    val bm = if (m.rKey == k) clr(m) else m
    val ro = when (r) {
    0L -> { st.putFcmMeta(m.copy(rSt = 2, rKey = k, rTok = tok, rAt = now, ep = m.ep - base, fp = m.fp - k)); drop(st) { it.s.baseUrl == base && it.t == tok }; if (prev != null) unreg(s, prev); 0L }
    -1L -> { st.putFcmMeta(bm.copy(fp = m.fp + (k to fp))); 0L }
    -2L, -3L -> { st.putFcmMeta(bm.copy(ep = m.ep + (base to (now + DAY)))); if (r == -2L) DAY else 0L }
    -4L -> { st.putFcmMeta(m.copy(rSt = 1, rKey = k, rTok = tok, rAt = now)); -1L }
    else -> r
    }
    return end(a, sched, mrg(po, ro))
  }
  private suspend fun drain(st: SessionStore, ak: String?, at: String, now: Long): Long {
    val list = st.fcmPend(); if (list.isEmpty()) return 0L
    val kept = mutableListOf<FcmUnreg>(); var rt = false; var md = Long.MAX_VALUE
    for (p in list) {
      if (p.n >= MAX || now - p.at > if (p.s.authMode == AuthMode.ADMIN) DAY else 3L * DAY) continue
      if (ak != null && at.isNotBlank() && p.k == ak && p.t == at) continue
      if (p.nx > now) { kept += p; md = minOf(md, p.nx - now); continue }
      val r = unreg(p.s, p.t); val nn = p.n + 1
      if (nn < MAX && r == -4L) { kept += p.copy(n = nn, nx = now + (30_000L shl (nn * 2).coerceAtMost(10)).coerceAtMost(7_200_000L)); rt = true }
      else if (nn < MAX && r > 0L) { kept += p.copy(n = nn, nx = now + r); md = minOf(md, r) }
    }
    st.putFcmPend(kept.takeLast(MAX))
    return if (rt) -1L else if (md < Long.MAX_VALUE) md else 0L
  }
  private suspend fun fetchTok(a: Context, st: SessionStore, m: FcmMeta, now: Long): Pair<String, Boolean> {
    if (m.gms > now || !runCatching { FirebaseApp.getApps(a).isNotEmpty() || FirebaseApp.initializeApp(a) != null }.getOrDefault(false)) return (if (m.gms > now) m.tok else "") to false
    val g = try {
      withTimeoutOrNull(10_000L) { suspendCancellableCoroutine<Pair<String, Boolean>> { c ->
        runCatching { FirebaseMessaging.getInstance().token.addOnCompleteListener { t ->
          if (c.isActive) { val v = if (t.isSuccessful) t.result?.trim().orEmpty() else ""; c.resume(if (v.isNotEmpty()) v to false else "" to (!t.isSuccessful && perm(t.exception))) }
        } }.onFailure { e -> if (c.isActive) c.resume("" to perm(e)) }
      } } ?: ("" to false)
    } catch (e: CancellationException) { throw e } catch (t: Throwable) { "" to perm(t) }
    if (g.first.isNotEmpty()) { st.putFcmMeta(m.copy(tok = g.first, gms = 0L)); return g.first to false }
    if (g.second) { st.putFcmMeta(m.copy(gms = now + DAY)); return m.tok to false }
    return m.tok to m.tok.isEmpty()
  }
  private fun perm(t: Throwable?) = generateSequence(t) { it.cause }.any { c -> c is IllegalStateException || c.message.orEmpty().uppercase().let { "MISSING_INSTANCEID" in it || "AUTHENTICATION_FAILED" in it || "FIS_AUTH_ERROR" in it } }
  private suspend fun unreg(s: SessionData, t: String) = withTimeoutOrNull(6_000L) { call { create { s }.unregisterDevice(DeviceUnregisterRequest(t)) } } ?: -4L
  private suspend fun call(b: suspend () -> Response<ResponseBody>): Long = try {
    val r = b()
    try {
      val ct = r.headers()["Content-Type"].orEmpty().lowercase(); val cd = r.code()
      if (r.isSuccessful) if (cd == 204 || ("html" !in ct && ("application/json" in ct || "+json" in ct)) || (ct.isBlank() && r.body()?.contentLength() == 0L)) 0L else -2L else when (cd) {
      401, 403 -> -1L; 404, 405, 410, 501 -> -2L; 400, 422 -> -3L
      429 -> r.headers()["Retry-After"]?.trim()?.toLongOrNull()?.takeIf { it > 0L }?.let { (it * 1000L).coerceIn(60_000L, DAY) } ?: 300_000L
      else -> -4L
      }
    } finally { runCatching { r.body()?.close() }; runCatching { r.errorBody()?.close() } }
  } catch (e: CancellationException) { throw e } catch (_: Throwable) { -4L }
  private fun mrg(a: Long, b: Long) = if (a < 0 || b < 0) -1L else if (a > 0 && b > 0) minOf(a, b) else maxOf(a, b)
  private fun end(a: Context, s: Boolean, o: Long) = o.also { if (s && o != 0L) enq(a, if (o < 0) 30_000L else o, REPLACE) }
  private fun enq(a: Context, ms: Long, p: ExistingWorkPolicy) { runCatching { WorkManager.getInstance(a).enqueueUniqueWork(WORK, p, OneTimeWorkRequestBuilder<FcmDeviceSyncWorker>().setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()).setInitialDelay(maxOf(ms, 15_000L), MILLISECONDS).setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30L, SECONDS).build()) } }
}
