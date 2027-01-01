package com.example.ankiapidemo;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.content.Context;
import android.os.Bundle;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Anki API 增删改查演示 v3.0
 * 界面是 HTML，按钮通过桥接喊原生代码，原生用 content:// 地址触发 AnkiDroid API。
 * 设计原则：拍一眼就懂——分步骤、每步一句话说明、数字不用自己填（自动填）、
 * 牌组从下拉列表选（能查到的全部牌组都在里面），也可以自己打名字新建。
 */
public class MainActivity extends Activity {

    private static final String[] PERMISSIONS = {
            "asia.jpedu.anki.permission.READ_WRITE_DATABASE",
            "com.ichi2.anki.permission.READ_WRITE_DATABASE"};
    private String authority() {
        return getPackageManager().resolveContentProvider("asia.jpedu.anki.flashcards", 0) != null
                ? "content://asia.jpedu.anki.flashcards" : "content://com.ichi2.anki.flashcards";
    }
    private boolean hasPermission() {
        for (String p : PERMISSIONS)
            if (checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED) return true;
        return false;
    }
    // 只申请手机里真登记了的权限；没登记就明说，拒绝过不再弹窗就去系统设置手动开
    private void askPermission() {
        if (hasPermission()) { showResult("Anki 数据库权限已自动批准，不用弹窗。"); return; }
        java.util.ArrayList<String> ask = new java.util.ArrayList<>();
        for (String p : PERMISSIONS) {
            try {
                if (checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED
                        && getPackageManager().getPermissionInfo(p, 0) != null) ask.add(p);
            } catch (Exception ignored) { }
        }
        if (ask.isEmpty()) {
            showResult("手机里没有登记 Anki 数据库权限，系统不会弹窗。"
                    + "先打开 Anki，在高级设置里启用 AnkiDroid API，再回来点申请权限。");
            return;
        }
        boolean rationale = false;
        for (String p : ask) rationale |= shouldShowRequestPermissionRationale(p);
        android.content.SharedPreferences sp = getSharedPreferences("perm", MODE_PRIVATE);
        if (sp.getBoolean("asked", false) && !rationale) {
            showResult("系统已经不再弹窗了，正在打开本应用的系统设置，"
                    + "在权限里把 Anki 数据库读写打开，再回来。");
            startActivity(new android.content.Intent(
                    android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + getPackageName())));
            return;
        }
        sp.edit().putBoolean("asked", true).apply();
        requestPermissions(ask.toArray(new String[0]), 1);
    }
    private static final String DEFAULT_DECK = "API演示";
    private static final String SEP = "\u001f";

    private WebView webView;
    private boolean autoLoadPending;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 忽略刘海，内容伸入状态栏下面：状态栏透明，绿色头部铺到屏幕最顶
        android.view.Window window = getWindow();
        window.setStatusBarColor(android.graphics.Color.TRANSPARENT);
        window.setNavigationBarColor(android.graphics.Color.TRANSPARENT);
        if (android.os.Build.VERSION.SDK_INT >= 30) window.setDecorFitsSystemWindows(false);
        else window.getDecorView().setSystemUiVisibility(
                android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        if (android.os.Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            window.setAttributes(lp);
        }
        webView = new WebView(this);
        // 把刘海/状态栏安全高度注入 WebView，暴露为 CSS 变量 --safe-top，页面据此避开
        window.getDecorView().setOnApplyWindowInsetsListener(new android.view.View.OnApplyWindowInsetsListener() {
            @Override public android.view.WindowInsets onApplyWindowInsets(
                    android.view.View v, android.view.WindowInsets insets) {
                int top = insets.getSystemWindowInsetTop();
                if (android.os.Build.VERSION.SDK_INT >= 28
                        && insets.getDisplayCutout() != null) {
                    top = Math.max(top, insets.getDisplayCutout().getSafeInsetTop());
                }
                final float dp = top / getResources().getDisplayMetrics().density;
                webView.evaluateJavascript("document.documentElement.style.setProperty("
                        + "'--safe-top','" + dp + "px')", null);
                return insets;
            }
        });
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setCacheMode(android.webkit.WebSettings.LOAD_NO_CACHE);
        webView.clearCache(true);
        webView.setLongClickable(false);
        webView.setHapticFeedbackEnabled(false);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                // 桥接能读写 Anki 数据库，只允许加载自家网页版，跳去别处一律拦下
                return !url.startsWith("https://kenguba.github.io/useful-all/frontend/pages/anki-api-consumer/");
            }
            @Override public void onPageFinished(WebView view, String url) {
                view.requestApplyInsets();
            }
        });
        webView.addJavascriptInterface(new Bridge(), "Android");
        webView.loadUrl("https://kenguba.github.io/useful-all/frontend/pages/anki-api-consumer/");
        setContentView(webView);
    }

    @Override protected void onResume() { super.onResume();
        if (webView != null) webView.evaluateJavascript("window.reprobeStatus&&reprobeStatus()", null); }
    @Override
    public void onBackPressed() {
        webView.evaluateJavascript("handleBack()", new ValueCallback<String>() {
            @Override
            public void onReceiveValue(String value) {
                if (!"true".equals(value)) {
                    MainActivity.super.onBackPressed();
                }
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (autoLoadPending && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            autoLoadPending = false;
            loadDecksInternal(true);
        }
    }

    private void loadDecksInternal(final boolean auto) {
        runWithPermission(new Runnable() {
            @Override public void run() {
                try {
                    JSONArray decks = queryDecksJson();
                    JSONArray models = queryModelsJson();
                    callJs("fillDecks(" + JSONObject.quote(decks.toString()) + ")");
                    callJs("setModelList(" + JSONObject.quote(models.toString()) + ")");
                    showResult("查到了 " + decks.length() + " 个牌组、"
                            + models.length() + " 种结构类型。");
                } catch (Exception e) { showResult(failureText(e)); }
            }
        }, auto);
    }

    private JSONArray queryModelsJson() throws Exception {
        JSONArray models = new JSONArray();
        Cursor cursor = getContentResolver().query(Uri.parse(authority() + "/models/"),
                new String[]{"_id", "name", "field_names"}, null, null, null);
        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    JSONObject model = new JSONObject();
                    model.put("id", cursor.getLong(0));
                    model.put("name", cursor.getString(1));
                    String[] fields = cursor.getString(2) == null
                            ? new String[0] : cursor.getString(2).split(SEP, -1);
                    model.put("fields", new JSONArray(java.util.Arrays.asList(fields)));
                    models.put(model);
                }
            } finally { cursor.close(); }
        }
        return models;
    }

    private void showResult(final String text) {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                webView.evaluateJavascript("showResult(" + JSONObject.quote(text) + ")", null);
            }
        });
    }

    private void callJs(final String js) {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                webView.evaluateJavascript(js, null);
            }
        });
    }

    public class Bridge {
        @JavascriptInterface
        public void hideKeyboard() {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    InputMethodManager imm = (InputMethodManager)
                            getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null && webView != null) {
                        imm.hideSoftInputFromWindow(webView.getWindowToken(), 0);
                    }
                    if (webView != null) webView.clearFocus();
                }
            });
        }

        @JavascriptInterface public void checkStatus() {
            new Thread(new Runnable() { @Override public void run() {
                String state;
                try {
                    boolean a = getPackageManager().resolveContentProvider("asia.jpedu.anki.flashcards", 0) != null;
                    boolean b = getPackageManager().resolveContentProvider("com.ichi2.anki.flashcards", 0) != null;
                    if (!a && !b) state = "noapp";
                    else { queryDecksJson(); state = "ok"; }
                    final String diag = "门牌新" + a + "旧" + b + " 权限新"
                            + (checkSelfPermission(PERMISSIONS[0]) == PackageManager.PERMISSION_GRANTED)
                            + "旧" + (checkSelfPermission(PERMISSIONS[1]) == PackageManager.PERMISSION_GRANTED);
                    runOnUiThread(new Runnable() { @Override public void run() {
                        android.widget.Toast.makeText(MainActivity.this, diag,
                                android.widget.Toast.LENGTH_LONG).show(); } });
                } catch (SecurityException e) { state = "noperm"; }
                  catch (Exception e) { state = "apioff"; }
                callJs("setAnkiStatus(" + JSONObject.quote(state) + ")");
            } }).start();
        }
        @JavascriptInterface public void requestAnkiPermission() {
            runOnUiThread(new Runnable() { @Override public void run() {
                autoLoadPending = true;
                android.widget.Toast.makeText(MainActivity.this,
                        "正在申请 Anki 数据库权限", android.widget.Toast.LENGTH_SHORT).show();
                askPermission();
            } });
        }
        @JavascriptInterface public void openAnki() {
            runOnUiThread(new Runnable() { @Override public void run() {
                android.content.Intent it = getPackageManager().getLaunchIntentForPackage("asia.jpedu.anki");
                if (it != null) startActivity(it); } });
        }
        @JavascriptInterface
        public void addCard(final String front, final String back,
                            final String deckName, final String tags) {
            runWithPermission(new Runnable() {
                @Override public void run() {
                    try {
                        String result = doAddCard(front, back, deckName, tags);
                        showResult(result);
                        int marker = result.indexOf("noteId=");
                        if (marker >= 0) {
                            String id = result.substring(marker + 7).split("\\s")[0];
                            callJs("setNoteId(" + JSONObject.quote(id) + ")");
                        }
                    } catch (Exception e) { showResult(failureText(e)); }
                }
            });
        }

        @JavascriptInterface
        public void createModel(final String name, final String fieldsText) {
            runWithPermission(new Runnable() {
                @Override public void run() {
                    try {
                        JSONObject model = doCreateModel(name, fieldsText);
                        callJs("setCustomModel(" + JSONObject.quote(model.toString()) + ")");
                        callJs("setModelList(" + JSONObject.quote(queryModelsJson().toString()) + ")");
                        callJs("openFill()");
                        showResult("新建好了：结构类型「" + model.getString("name")
                                + "」，字段 " + model.getJSONArray("fields").length()
                                + " 个。填写弹窗已经打开，直接填。");
                    } catch (Exception e) { showResult(failureText(e)); }
                }
            });
        }

        @JavascriptInterface
        public void addCardCustom(final String modelId, final String valuesJson,
                                  final String deckName, final String tags) {
            runWithPermission(new Runnable() {
                @Override public void run() {
                    try {
                        String result = doAddCardCustom(modelId, valuesJson, deckName, tags);
                        showResult(result);
                        int marker = result.indexOf("noteId=");
                        if (marker >= 0) {
                            String id = result.substring(marker + 7).split("\\s")[0];
                            callJs("setNoteId(" + JSONObject.quote(id) + ")");
                        }
                    } catch (Exception e) { showResult(failureText(e)); }
                }
            });
        }

        @JavascriptInterface
        public void createModelAndAdd(final String name, final String fieldsText,
                                      final String valuesJson, final String deckName,
                                      final String tags) {
            runWithPermission(new Runnable() {
                @Override public void run() {
                    try {
                        JSONObject model = doCreateModel(name, fieldsText);
                        callJs("setCustomModel(" + JSONObject.quote(model.toString()) + ")");
                        callJs("setModelList(" + JSONObject.quote(queryModelsJson().toString()) + ")");
                        String result = doAddCardCustom(String.valueOf(model.getLong("id")),
                                valuesJson, deckName, tags);
                        showResult(result);
                        int marker = result.indexOf("noteId=");
                        if (marker >= 0) {
                            String id = result.substring(marker + 7).split("\\s")[0];
                            callJs("setNoteId(" + JSONObject.quote(id) + ")");
                        }
                    } catch (Exception e) { showResult(failureText(e)); }
                }
            });
        }

        @JavascriptInterface
        public void loadDecks() {
            loadDecksInternal(true);
        }

        @JavascriptInterface
        public void loadModels() {
            runWithPermission(new Runnable() {
                @Override public void run() {
                    try {
                        JSONArray models = queryModelsJson();
                        callJs("setModelList(" + JSONObject.quote(models.toString()) + ")");
                        showResult("查到了 " + models.length() + " 种结构类型。");
                    } catch (Exception e) { showResult(failureText(e)); }
                }
            });
        }

        @JavascriptInterface
        public void deckInfo(final String deckName) {
            runWithPermission(new Runnable() {
                @Override public void run() {
                    try {
                        JSONObject matched = dominantModelForDeck(deckName);
                        if (matched != null) {
                            callJs("setCustomModel("
                                    + JSONObject.quote(matched.toString()) + ")");
                        }
                        callJs("showInfo(" + JSONObject.quote("牌组「" + deckName + "」")
                                + "," + JSONObject.quote(doDeckInfo(deckName)) + ")");
                    } catch (Exception e) { showResult(failureText(e)); }
                }
            });
        }

        @JavascriptInterface
        public void listDecks() {
            runWithPermission(new Runnable() {
                @Override public void run() {
                    try { showResult(doListDecks()); }
                    catch (Exception e) { showResult(failureText(e)); }
                }
            });
        }

        @JavascriptInterface
        public void listModels() {
            runWithPermission(new Runnable() {
                @Override public void run() {
                    try { showResult(doListModels()); }
                    catch (Exception e) { showResult(failureText(e)); }
                }
            });
        }

        @JavascriptInterface
        public void searchNotes(final String keyword) {
            runWithPermission(new Runnable() {
                @Override public void run() {
                    try {
                        callJs("showInfo(" + JSONObject.quote("搜索结果")
                                + "," + JSONObject.quote(doSearchNotes(keyword)) + ")");
                    } catch (Exception e) { showResult(failureText(e)); }
                }
            });
        }

        @JavascriptInterface
        public void listNotes(final String deckName, final String keyword, final int offset) {
            runWithPermission(new Runnable() {
                @Override public void run() {
                    try {
                        callJs("setNoteList(" + JSONObject.quote(
                                doListNotesJson(deckName, keyword, offset)) + ")");
                    } catch (Exception e) { showResult(failureText(e)); }
                }
            });
        }

        @JavascriptInterface
        public void getNote(final String noteId) {
            runWithPermission(new Runnable() {
                @Override public void run() {
                    try {
                        callJs("showNoteEditor(" + JSONObject.quote(doGetNoteJson(noteId)) + ")");
                    } catch (Exception e) { showResult(failureText(e)); }
                }
            });
        }

        @JavascriptInterface
        public void updateNote(final String noteId, final String front,
                               final String back, final String tags) {
            runWithPermission(new Runnable() {
                @Override public void run() {
                    try { showResult(doUpdateNote(noteId, front, back, tags)); }
                    catch (Exception e) { showResult(failureText(e)); }
                }
            });
        }

        @JavascriptInterface public void updateNoteFields(final String noteId,
                final String valuesJson, final String tags) {
            runWithPermission(new Runnable() { @Override public void run() {
                try { showResult(doUpdateNoteFields(noteId, valuesJson, tags));
                      callJs("afterNoteChange()"); }
                catch (Exception e) { showResult(failureText(e)); } } });
        }
        @JavascriptInterface
        public void moveNote(final String noteId, final String deckName) {
            runWithPermission(new Runnable() {
                @Override public void run() {
                    try { showResult(doMoveNote(noteId, deckName)); }
                    catch (Exception e) { showResult(failureText(e)); }
                }
            });
        }

        @JavascriptInterface
        public void deleteNote(final String noteId) {
            runWithPermission(new Runnable() {
                @Override public void run() {
                    try { showResult(doDeleteNote(noteId)); callJs("afterNoteChange()"); }
                    catch (Exception e) { showResult(failureText(e)); }
                }
            });
        }
    }

    private void runWithPermission(final Runnable work) {
        runWithPermission(work, false);
    }

    private void runWithPermission(final Runnable work, final boolean autoReload) {
        if (!hasPermission()) {
            if (autoReload) autoLoadPending = true;
            runOnUiThread(new Runnable() {
                @Override public void run() { askPermission(); }
            });
            showResult(autoReload
                    ? "先批准 Anki 数据库读写权限，批准后会自动查全部牌组装进列表。"
                    : "先批准 Anki 数据库读写权限，批准后再点一次刚才的按钮。");
            return;
        }
        showResult("正在触发 AnkiDroid API…");
        new Thread(work).start();
    }

    private String failureText(Exception e) {
        if (e instanceof SecurityException) {
            return "失败：权限被拒。\n处理：确认 Anki 高级设置里「启用 AnkiDroid API」开着，"
                    + "并在系统设置里给本应用批准数据库读写权限，再点一次。";
        }
        return "失败：" + e.getClass().getSimpleName() + ": " + e.getMessage()
                + "\n请确认 Anki 已安装、已完成首次设置，且高级设置里「启用 AnkiDroid API」已打开。";
    }

    /** 查全部牌组，provider 没响应时自动重试 3 次。 */
    private Cursor queryDecksWithRetry(StringBuilder log) throws Exception {
        Uri decksUri = Uri.parse(authority() + "/decks/");
        for (int attempt = 1; attempt <= 3; attempt++) {
            Cursor decks = getContentResolver().query(decksUri,
                    new String[]{"deck_id", "deck_name", "deck_count"}, null, null, null);
            if (decks != null) {
                if (attempt > 1) log.append("第 ").append(attempt).append(" 次重试成功\n");
                return decks;
            }
            log.append("第 ").append(attempt).append(" 次查牌组没响应");
            if (attempt < 3) {
                log.append("，0.8 秒后重试…\n");
                Thread.sleep(800);
            } else {
                log.append("\n");
            }
        }
        throw new IllegalStateException("重试 3 次后 Anki 仍没响应。\n"
                + "最常见原因：① Anki 高级设置里「启用 AnkiDroid API」关着；"
                + "② Anki 被强制停止过，手动打开一次 Anki 解冻；"
                + "③ Anki 没完成首次设置。和登录无关。\n记录：\n" + log);
    }

    private JSONArray queryDecksJson() throws Exception {
        JSONArray array = new JSONArray();
        Cursor decks = queryDecksWithRetry(new StringBuilder());
        try {
            while (decks.moveToNext()) {
                JSONObject deck = new JSONObject();
                deck.put("id", decks.getLong(0));
                deck.put("name", decks.getString(1));
                try {
                    JSONArray counts = new JSONArray(decks.getString(2));
                    deck.put("learnCount", counts.optInt(0));
                    deck.put("reviewCount", counts.optInt(1));
                    deck.put("newCount", counts.optInt(2));
                } catch (Exception ignored) {
                    deck.put("learnCount", 0);
                    deck.put("reviewCount", 0);
                    deck.put("newCount", 0);
                }
                array.put(deck);
            }
        } finally {
            decks.close();
        }
        return array;
    }

    /** 找牌组编号，没有就新建，返回编号。 */
    private long ensureDeck(String deckName, StringBuilder log) throws Exception {
        Cursor decks = queryDecksWithRetry(log);
        long deckId = -1;
        try {
            while (decks.moveToNext()) {
                if (deckName.equals(decks.getString(1))) deckId = decks.getLong(0);
            }
        } finally {
            decks.close();
        }
        if (deckId < 0) {
            ContentValues values = new ContentValues();
            values.put("deck_name", deckName);
            Uri uri = getContentResolver().insert(Uri.parse(authority() + "/decks/"), values);
            if (uri == null) throw new IllegalStateException("新建牌组失败");
            deckId = Long.parseLong(uri.getLastPathSegment());
            log.append("已新建牌组「").append(deckName).append("」\n");
        }
        return deckId;
    }

    private JSONObject dominantModelForDeck(String deckName) throws Exception {
        java.util.Map<Long, Integer> countByMid = new java.util.LinkedHashMap<>();
        Cursor notes = getContentResolver().query(Uri.parse(authority() + "/notes"),
                new String[]{"mid"}, "deck:\"" + deckName + "\"", null, null);
        if (notes != null) {
            try {
                while (notes.moveToNext()) {
                    long mid = notes.getLong(0);
                    countByMid.put(mid, countByMid.containsKey(mid)
                            ? countByMid.get(mid) + 1 : 1);
                }
            } finally { notes.close(); }
        }
        if (countByMid.isEmpty()) return null;
        long bestMid = -1;
        int bestCount = -1;
        for (java.util.Map.Entry<Long, Integer> entry : countByMid.entrySet()) {
            if (entry.getValue() > bestCount) {
                bestMid = entry.getKey();
                bestCount = entry.getValue();
            }
        }
        JSONArray models = queryModelsJson();
        for (int i = 0; i < models.length(); i++) {
            JSONObject model = models.getJSONObject(i);
            if (model.getLong("id") == bestMid) return model;
        }
        return null;
    }

    private String doDeckInfo(String deckName) throws Exception {
        StringBuilder log = new StringBuilder();
        JSONArray decks = queryDecksJson();
        boolean found = false;
        for (int i = 0; i < decks.length(); i++) {
            JSONObject d = decks.getJSONObject(i);
            if (deckName.equals(d.getString("name"))) {
                found = true;
                log.append("编号 ").append(d.getLong("id"))
                        .append(" · 新").append(d.getInt("newCount"))
                        .append(" 学").append(d.getInt("learnCount"))
                        .append(" 复").append(d.getInt("reviewCount")).append("<br>");
            }
        }
        if (!found) log.append("这个牌组还不存在，加卡时会自动新建。<br>");

        // 全部结构类型：编号 -> 名字、字段名数组
        java.util.Map<Long, String> modelNames = new java.util.HashMap<>();
        java.util.Map<Long, String[]> modelFields = new java.util.HashMap<>();
        Cursor models = getContentResolver().query(Uri.parse(authority() + "/models/"),
                new String[]{"_id", "name", "field_names"}, null, null, null);
        if (models != null) {
            try {
                while (models.moveToNext()) {
                    modelNames.put(models.getLong(0), models.getString(1));
                    modelFields.put(models.getLong(0), models.getString(2) == null
                            ? new String[0] : models.getString(2).split(SEP, -1));
                }
            } finally { models.close(); }
        }

        // 牌组内笔记：按结构类型分组，留第一条作示例
        java.util.Map<Long, String[]> sampleByMid = new java.util.LinkedHashMap<>();
        java.util.Map<Long, Integer> countByMid = new java.util.LinkedHashMap<>();
        int noteCount = 0;
        Cursor notes = getContentResolver().query(Uri.parse(authority() + "/notes"),
                new String[]{"_id", "mid", "flds"}, "deck:\"" + deckName + "\"", null, null);
        if (notes != null) {
            try {
                while (notes.moveToNext()) {
                    noteCount++;
                    long mid = notes.getLong(1);
                    countByMid.put(mid, countByMid.containsKey(mid) ? countByMid.get(mid) + 1 : 1);
                    if (!sampleByMid.containsKey(mid)) {
                        sampleByMid.put(mid, notes.getString(2) == null
                                ? new String[0] : notes.getString(2).split(SEP, -1));
                    }
                }
            } finally { notes.close(); }
        }
        log.append("共 ").append(noteCount).append(" 条笔记");
        if (!countByMid.isEmpty()) {
            long bestMid = -1;
            int bestCount = -1;
            for (java.util.Map.Entry<Long, Integer> entry : countByMid.entrySet()) {
                if (entry.getValue() > bestCount) {
                    bestMid = entry.getKey();
                    bestCount = entry.getValue();
                }
            }
            log.append("<br>牌组里条数最多的结构类型：<b>")
                    .append(escapeHtml(modelNames.containsKey(bestMid)
                            ? modelNames.get(bestMid) : ("编号 " + bestMid)))
                    .append("</b>（这个牌组里 ").append(bestCount).append(" 条，最多）");
        }
        if (sampleByMid.isEmpty()) {
            log.append("<br>还没有笔记，没有字段可看。加一张卡后这里会用表格显示全部字段。");
            return log.toString();
        }
        java.util.List<java.util.Map.Entry<Long, String[]>> sorted =
                new java.util.ArrayList<>(sampleByMid.entrySet());
        sorted.sort((a, b) -> countByMid.get(b.getKey()) - countByMid.get(a.getKey()));
        for (java.util.Map.Entry<Long, String[]> entry : sorted) {
            long mid = entry.getKey();
            String[] fieldNames = modelFields.containsKey(mid)
                    ? modelFields.get(mid) : new String[0];
            String[] sample = entry.getValue();
            String mName = modelNames.containsKey(mid) ? modelNames.get(mid) : ("编号 " + mid);
            log.append("<div class='deck-model-card'><b>结构类型：")
                    .append(escapeHtml(mName))
                    .append("（").append(countByMid.get(mid)).append(" 条 · ")
                    .append(fieldNames.length).append(" 字段）</b>")
                    .append("<button class='gray deck-model-switch' data-m=\"")
                    .append(escapeHtml(mName).replace("\"", "&quot;"))
                    .append("\" onclick='switchDeckModel(this.dataset.m)'>切换到这一套</button>")
                    .append("<table class='ftable'><tr><th>序号</th><th>字段名</th><th>示例（第一条）</th></tr>");
            int rows = Math.max(fieldNames.length, sample.length);
            for (int i = 0; i < rows; i++) {
                log.append("<tr><td>").append(i + 1).append("</td><td>")
                        .append(escapeHtml(i < fieldNames.length ? fieldNames[i] : ""))
                        .append("</td><td>")
                        .append(escapeHtml(i < sample.length ? stripHtml(sample[i]) : ""))
                        .append("</td></tr>");
            }
            log.append("</table></div>");
        }
        return log.toString();
    }

    private String escapeHtml(String text) {
        return text == null ? "" : text.replace("&", "&amp;")
                .replace("<", "&lt;").replace(">", "&gt;");
    }

    private String stripHtml(String text) {
        if (text == null) return "";
        String plain = text.replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
        return plain.length() > 80 ? plain.substring(0, 80) + "…" : plain;
    }

    private String doListDecks() throws Exception {
        JSONArray decks = queryDecksJson();
        StringBuilder log = new StringBuilder();
        for (int i = 0; i < decks.length(); i++) {
            JSONObject d = decks.getJSONObject(i);
            log.append(d.getString("name"))
                    .append("（新 ").append(d.getInt("newCount"))
                    .append(" · 学 ").append(d.getInt("learnCount"))
                    .append(" · 复 ").append(d.getInt("reviewCount")).append("）\n");
        }
        log.append("共 ").append(decks.length()).append(" 个牌组，全部都能在第 1 步列表里选。");
        return log.toString();
    }

    private String doListModels() throws Exception {
        StringBuilder log = new StringBuilder();
        Cursor models = getContentResolver().query(Uri.parse(authority() + "/models/"),
                new String[]{"_id", "name", "field_names"}, null, null, null);
        if (models == null) return "查结构类型没响应，请确认 API 开关开着。";
        int count = 0;
        try {
            while (models.moveToNext()) {
                count++;
                String fields = models.getString(2) == null
                        ? "" : models.getString(2).replace(SEP, " / ");
                log.append(models.getString(1)).append("（字段：").append(fields).append("）\n");
            }
        } finally {
            models.close();
        }
        log.append("共 ").append(count).append(" 种结构类型。加卡时自动选 2 字段的那种，不用管。");
        return log.toString();
    }

    private JSONObject doCreateModel(String nameInput, String fieldsText) throws Exception {
        String name = nameInput == null ? "" : nameInput.trim();
        if (name.isEmpty()) throw new IllegalArgumentException("结构类型名不能为空");
        java.util.List<String> fields = new java.util.ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        String[] parts = (fieldsText == null ? "" : fieldsText).split("[\\n,，]+", -1);
        for (String part : parts) {
            String line = part.trim();
            if (line.isEmpty()) continue;
            String field = line.split("\\s+", 2)[0];
            if (field.contains("{{") || field.contains("}}")) {
                throw new IllegalArgumentException("字段名不能带 {{ 或 }}：" + field);
            }
            if (!seen.add(field)) throw new IllegalArgumentException("字段名重复：" + field);
            fields.add(field);
        }
        if (fields.size() < 2) throw new IllegalArgumentException("至少写 2 个字段，一行一个");

        Uri modelsUri = Uri.parse(authority() + "/models/");
        java.util.Map<String, Long> existingIds = new java.util.HashMap<>();
        java.util.Map<String, String[]> existingFields = new java.util.HashMap<>();
        Cursor existing = getContentResolver().query(modelsUri,
                new String[]{"_id", "name", "field_names"}, null, null, null);
        if (existing != null) {
            try {
                while (existing.moveToNext()) {
                    existingIds.put(existing.getString(1), existing.getLong(0));
                    existingFields.put(existing.getString(1), existing.getString(2) == null
                            ? new String[0] : existing.getString(2).split(SEP, -1));
                }
            } finally { existing.close(); }
        }
        String actualName = name;
        for (int suffix = 1; existingIds.containsKey(actualName); suffix++) {
            if (java.util.Arrays.equals(existingFields.get(actualName),
                    fields.toArray(new String[0]))) {
                JSONObject model = new JSONObject();
                model.put("id", existingIds.get(actualName));
                model.put("name", actualName);
                model.put("fields", new JSONArray(fields));
                return model;
            }
            actualName = name + " " + (suffix + 1);
        }
        name = actualName;

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("field_names", String.join(SEP, fields));
        values.put("num_cards", 1);
        values.put("css", ".card { font-family: arial; font-size: 20px; text-align: center; }");
        Uri modelUri = getContentResolver().insert(modelsUri, values);
        if (modelUri == null) throw new IllegalStateException("新建结构类型失败");
        long modelId = Long.parseLong(modelUri.getLastPathSegment());

        StringBuilder answer = new StringBuilder("{{FrontSide}}<hr id=\"answer\">");
        for (int i = 1; i < fields.size(); i++) {
            answer.append("<div>{{").append(fields.get(i)).append("}}</div>");
        }
        ContentValues template = new ContentValues();
        template.put("card_template_name", "Card 1");
        template.put("question_format", "{{" + fields.get(0) + "}}");
        template.put("answer_format", answer.toString());
        getContentResolver().update(Uri.parse(authority() + "/models/" + modelId + "/templates/0"),
                template, null, null);

        JSONObject model = new JSONObject();
        model.put("id", modelId);
        model.put("name", name);
        model.put("fields", new JSONArray(fields));
        return model;
    }

    private String doAddCardCustom(String modelIdInput, String valuesJson,
                                   String deckNameInput, String tags) throws Exception {
        long modelId = Long.parseLong(modelIdInput);
        JSONArray valuesArray = new JSONArray(valuesJson);
        java.util.Map<Long, String> modelNames = loadModelNames();
        java.util.Map<Long, String[]> modelFields = loadModelFields();
        String[] fieldNames = modelFields.get(modelId);
        if (fieldNames == null) throw new IllegalStateException("没找到这个结构类型");
        if (valuesArray.length() != fieldNames.length) {
            throw new IllegalStateException("字段数量对不上：类型有 " + fieldNames.length
                    + " 个，填了 " + valuesArray.length() + " 个");
        }
        String[] values = new String[fieldNames.length];
        for (int i = 0; i < values.length; i++) values[i] = valuesArray.optString(i, "");

        StringBuilder log = new StringBuilder();
        final String deckName = (deckNameInput == null || deckNameInput.trim().isEmpty())
                ? DEFAULT_DECK : deckNameInput.trim();
        long deckId = ensureDeck(deckName, log);
        ContentValues noteValues = new ContentValues();
        noteValues.put("mid", modelId);
        noteValues.put("flds", String.join(SEP, values));
        noteValues.put("tags", tags == null ? "" : tags.trim());
        Uri noteUri = getContentResolver().insert(Uri.parse(authority() + "/notes"), noteValues);
        if (noteUri == null) throw new IllegalStateException("加卡失败");
        String noteId = noteUri.getLastPathSegment();
        moveCardsToDeck(noteUri, deckId);

        log.append("加好了：");
        for (int i = 0; i < fieldNames.length; i++) {
            log.append("\n").append(fieldNames[i]).append("：").append(values[i]);
        }
        log.append("\n放进了牌组「").append(deckName).append("」")
                .append("\n结构类型：").append(modelNames.get(modelId))
                .append("\nnoteId=").append(noteId);
        return log.toString();
    }

    private java.util.Map<Long, String> loadModelNames() {
        java.util.Map<Long, String> names = new java.util.HashMap<>();
        Cursor models = getContentResolver().query(Uri.parse(authority() + "/models/"),
                new String[]{"_id", "name"}, null, null, null);
        if (models != null) {
            try {
                while (models.moveToNext()) names.put(models.getLong(0), models.getString(1));
            } finally { models.close(); }
        }
        return names;
    }

    private java.util.Map<Long, String[]> loadModelFields() {
        java.util.Map<Long, String[]> fields = new java.util.HashMap<>();
        Cursor models = getContentResolver().query(Uri.parse(authority() + "/models/"),
                new String[]{"_id", "field_names"}, null, null, null);
        if (models != null) {
            try {
                while (models.moveToNext()) {
                    fields.put(models.getLong(0), models.getString(1) == null
                            ? new String[0] : models.getString(1).split(SEP, -1));
                }
            } finally { models.close(); }
        }
        return fields;
    }

    private String doAddCard(String front, String back, String deckNameInput, String tags)
            throws Exception {
        ContentResolver resolver = getContentResolver();
        StringBuilder log = new StringBuilder();
        final String deckName = (deckNameInput == null || deckNameInput.trim().isEmpty())
                ? DEFAULT_DECK : deckNameInput.trim();
        long deckId = ensureDeck(deckName, log);

        // 选 2 字段结构类型，没有就新建
        Uri modelsUri = Uri.parse(authority() + "/models/");
        long modelId = -1, fallbackId = -1;
        String modelName = null, fallbackName = null;
        Cursor models = resolver.query(modelsUri,
                new String[]{"_id", "name", "field_names"}, null, null, null);
        if (models == null) throw new IllegalStateException("查结构类型没响应");
        try {
            while (models.moveToNext()) {
                String fieldNames = models.getString(2);
                int numFields = fieldNames == null ? 0 : fieldNames.split(SEP, -1).length;
                if (numFields == 2) {
                    if (fallbackId < 0) {
                        fallbackId = models.getLong(0);
                        fallbackName = models.getString(1);
                    }
                    String name = models.getString(1);
                    if (name != null && (name.contains("Basic") || name.contains("基础"))) {
                        modelId = models.getLong(0);
                        modelName = name;
                        break;
                    }
                }
            }
        } finally {
            models.close();
        }
        if (modelId < 0) { modelId = fallbackId; modelName = fallbackName; }
        if (modelId < 0) {
            ContentValues mv = new ContentValues();
            mv.put("name", "API演示基础");
            mv.put("field_names", "Front" + SEP + "Back");
            mv.put("num_cards", 1);
            mv.put("css", ".card { font-family: arial; font-size: 20px; text-align: center; }");
            Uri modelUri = resolver.insert(modelsUri, mv);
            if (modelUri == null) throw new IllegalStateException("新建结构类型失败");
            modelId = Long.parseLong(modelUri.getLastPathSegment());
            modelName = "API演示基础";
            ContentValues tv = new ContentValues();
            tv.put("card_template_name", "Card 1");
            tv.put("question_format", "{{Front}}");
            tv.put("answer_format", "{{FrontSide}}<hr id=\"answer\">{{Back}}");
            resolver.update(Uri.parse(authority() + "/models/" + modelId + "/templates/0"),
                    tv, null, null);
            log.append("已新建结构类型「API演示基础」\n");
        }

        ContentValues noteValues = new ContentValues();
        noteValues.put("mid", modelId);
        noteValues.put("flds", front + SEP + back);
        noteValues.put("tags", tags == null ? "" : tags.trim());
        Uri noteUri = resolver.insert(Uri.parse(authority() + "/notes"), noteValues);
        if (noteUri == null) throw new IllegalStateException("加卡失败");
        String noteId = noteUri.getLastPathSegment();
        moveCardsToDeck(noteUri, deckId);

        log.append("加好了：").append(front).append(" → ").append(back)
                .append("\n放进了牌组「").append(deckName).append("」")
                .append("\n结构类型：").append(modelName)
                .append("\nnoteId=").append(noteId)
                .append("\n编号已自动填到下面框里，想改想删直接点对应按钮。");
        return log.toString();
    }

    private void moveCardsToDeck(Uri noteUri, long deckId) {
        Uri cardsUri = Uri.withAppendedPath(noteUri, "cards");
        Cursor cards = getContentResolver().query(cardsUri, null, null, null, null);
        if (cards == null) return;
        try {
            int ordIndex = cards.getColumnIndex("ord");
            while (cards.moveToNext()) {
                Uri cardUri = Uri.withAppendedPath(cardsUri, cards.getString(ordIndex));
                ContentValues values = new ContentValues();
                values.put("deck_id", deckId);
                getContentResolver().update(cardUri, values, null, null);
            }
        } finally {
            cards.close();
        }
    }

    private String noteFieldsTable(long noteId, long modelId, String[] values, String tags,
                                   java.util.Map<Long, String> modelNames,
                                   java.util.Map<Long, String[]> modelFields) {
        String[] fieldNames = modelFields.containsKey(modelId)
                ? modelFields.get(modelId) : new String[0];
        StringBuilder html = new StringBuilder();
        html.append("<tr><th colspan='3'>编号 ").append(noteId)
                .append(" · ").append(escapeHtml(modelNames.containsKey(modelId)
                        ? modelNames.get(modelId) : ("类型 " + modelId)))
                .append(" · 标签 ").append(escapeHtml(tags == null ? "" : tags))
                .append("</th></tr>");
        int rows = Math.max(fieldNames.length, values.length);
        for (int i = 0; i < rows; i++) {
            html.append("<tr><td>").append(i + 1).append("</td><td>")
                    .append(escapeHtml(i < fieldNames.length ? fieldNames[i] : "字段" + (i + 1)))
                    .append("</td><td>")
                    .append(escapeHtml(i < values.length ? stripHtml(values[i]) : ""))
                    .append("</td></tr>");
        }
        return html.toString();
    }

    private String doSearchNotes(String keyword) throws Exception {
        java.util.Map<Long, String> modelNames = loadModelNames();
        java.util.Map<Long, String[]> modelFields = loadModelFields();
        Cursor notes = getContentResolver().query(Uri.parse(authority() + "/notes"),
                new String[]{"_id", "mid", "flds", "tags"}, keyword, null, null);
        if (notes == null) return "搜「" + escapeHtml(keyword) + "」没有结果。";
        StringBuilder html = new StringBuilder();
        int count = 0;
        try {
            while (notes.moveToNext() && count < 50) {
                count++;
                String[] values = notes.getString(2) == null
                        ? new String[0] : notes.getString(2).split(SEP, -1);
                html.append(noteFieldsTable(notes.getLong(0), notes.getLong(1), values,
                        notes.getString(3), modelNames, modelFields));
            }
        } finally {
            notes.close();
        }
        if (count == 0) return "搜「" + escapeHtml(keyword) + "」没有结果。";
        return "共 " + count + " 条（最多显示 50 条）"
                + "<table class='ftable'><tr><th>序号</th><th>字段</th><th>内容</th></tr>"
                + html + "</table>";
    }

    private String doListNotesJson(String deckName, String keyword, int offset) throws Exception {
        String deck = deckName == null ? "" : deckName.trim().replace("\"", "");
        String word = keyword == null ? "" : keyword.trim();
        // 选全部才搜全部；选具体牌组严格只搜那个，不贪婪跨牌组
        String model = "";
        int sep = deck.indexOf("\n");
        if (sep >= 0) { model = deck.substring(sep + 1).replace("\"", ""); deck = deck.substring(0, sep); }
        String query = (deck.isEmpty() ? "" : "deck:\"" + deck + "\" ")
                + (model.isEmpty() ? "" : "note:\"" + model + "\" ")
                + (word.isEmpty() ? "" : "(" + word + ")");
        query = query.trim();
        Cursor notes = getContentResolver().query(Uri.parse(authority() + "/notes"),
                new String[]{"_id", "mid", "flds", "tags"}, query, null, null);
        JSONArray array = new JSONArray();
        JSONObject result = new JSONObject();
        if (notes == null) {
            result.put("total", 0); result.put("offset", offset); result.put("notes", array);
            return result.toString();
        }
        try {
            result.put("total", notes.getCount());
            result.put("offset", offset);
            if (offset > 0) notes.moveToPosition(offset - 1);
            while (notes.moveToNext() && array.length() < 100) {
                String[] values = notes.getString(2) == null
                        ? new String[0] : notes.getString(2).split(SEP, -1);
                String title = values.length > 0 ? stripHtml(values[0]).trim() : "";
                String sub = "";
                for (int i = 1; i < values.length; i++) {
                    String value = stripHtml(values[i]).trim();
                    if (!value.isEmpty() && !value.equals(title)) { sub = value; break; }
                }
                StringBuilder meta = new StringBuilder();
                String modelName = loadModelNames().get(notes.getLong(1));
                String tags = notes.getString(3) == null ? "" : notes.getString(3).trim();
                if (!tags.isEmpty()) {
                    if (meta.length() > 0) meta.append(" · 标签 ");
                    meta.append(tags);
                }
                for (int i = 1; i < values.length; i++) {
                    String value = stripHtml(values[i]).trim();
                    if (!value.isEmpty() && !value.equals(title) && !value.equals(sub)) {
                        if (meta.length() > 0) meta.append(" · ");
                        meta.append(value);
                    }
                }
                JSONObject item = new JSONObject();
                item.put("id", notes.getLong(0));
                item.put("meta", meta.length() > 200 ? meta.substring(0, 200) : meta.toString());
                item.put("title", title.length() > 120 ? title.substring(0, 120) : title);
                item.put("sub", sub.length() > 160 ? sub.substring(0, 160) : sub);
                array.put(item);
            }
        } finally {
            notes.close();
        }
        result.put("notes", array);
        return result.toString();
    }

    private String doGetNote(String noteId) throws Exception {
        long id = parseNoteId(noteId);
        Cursor note = getContentResolver().query(Uri.parse(authority() + "/notes/" + id),
                new String[]{"_id", "mid", "flds", "tags"}, null, null, null);
        if (note == null || !note.moveToFirst()) {
            if (note != null) note.close();
            return "没找到编号 " + id + " 这条笔记，检查数字抄对没有。";
        }
        try {
            String[] values = note.getString(2) == null
                    ? new String[0] : note.getString(2).split(SEP, -1);
            return "<table class='ftable'><tr><th>序号</th><th>字段</th><th>内容</th></tr>"
                    + noteFieldsTable(note.getLong(0), note.getLong(1), values,
                            note.getString(3), loadModelNames(), loadModelFields())
                    + "</table>";
        } finally {
            note.close();
        }
    }

    private String doGetNoteJson(String noteId) throws Exception {
        long id = parseNoteId(noteId);
        Cursor note = getContentResolver().query(Uri.parse(authority() + "/notes/" + id),
                new String[]{"_id", "mid", "flds", "tags"}, null, null, null);
        if (note == null || !note.moveToFirst()) { if (note != null) note.close();
            throw new Exception("没找到编号 " + id); }
        try {
            String[] values = note.getString(2) == null ? new String[0]
                    : note.getString(2).split(SEP, -1);
            long mid = note.getLong(1);
            String[] names = loadModelFields().containsKey(mid)
                    ? loadModelFields().get(mid) : new String[0];
            JSONObject out = new JSONObject();
            out.put("id", id); out.put("tags", note.getString(3) == null ? "" : note.getString(3));
            out.put("model", loadModelNames().containsKey(mid) ? loadModelNames().get(mid) : "");
            JSONArray fs = new JSONArray();
            int rows = Math.max(names.length, values.length);
            for (int i = 0; i < rows; i++) { JSONObject f = new JSONObject();
                f.put("name", i < names.length ? names[i] : "字段" + (i + 1));
                f.put("value", i < values.length ? stripHtml(values[i]) : ""); fs.put(f); }
            out.put("fields", fs); return out.toString();
        } finally { note.close(); }
    }
    private String doUpdateNoteFields(String noteId, String valuesJson, String tags)
            throws Exception {
        long id = parseNoteId(noteId);
        JSONArray arr = new JSONArray(valuesJson);
        StringBuilder flds = new StringBuilder();
        for (int i = 0; i < arr.length(); i++) {
            if (i > 0) flds.append(SEP); flds.append(arr.optString(i)); }
        ContentValues cv = new ContentValues();
        cv.put("flds", flds.toString()); cv.put("tags", tags == null ? "" : tags);
        int n = getContentResolver().update(Uri.parse(authority() + "/notes/" + id), cv, null, null);
        return n > 0 ? "已保存编号 " + id : "没找到编号 " + id + "，保存不了";
    }
    private String doUpdateNote(String noteId, String front, String back, String tags)
            throws Exception {
        long id = parseNoteId(noteId);
        Uri noteUri = Uri.parse(authority() + "/notes/" + id);
        Cursor note = getContentResolver().query(noteUri,
                new String[]{"flds"}, null, null, null);
        if (note == null || !note.moveToFirst()) {
            if (note != null) note.close();
            return "没找到编号 " + id + "，改不了，检查数字抄对没有。";
        }
        String[] fields;
        try {
            fields = note.getString(0) == null
                    ? new String[0] : note.getString(0).split(SEP, -1);
        } finally {
            note.close();
        }
        if (fields.length < 2) return "这条笔记字段不足 2 个，演示应用不改它。";
        fields[0] = front;
        fields[1] = back;
        ContentValues values = new ContentValues();
        values.put("flds", String.join(SEP, fields));
        values.put("tags", tags == null ? "" : tags.trim());
        int updated = getContentResolver().update(noteUri, values, null, null);
        return "改好了：编号 " + id + " 现在是 " + front + " → " + back
                + "（update 返回 " + updated + "）";
    }

    private String doMoveNote(String noteId, String deckNameInput) throws Exception {
        long id = parseNoteId(noteId);
        final String deckName = (deckNameInput == null || deckNameInput.trim().isEmpty())
                ? DEFAULT_DECK : deckNameInput.trim();
        StringBuilder log = new StringBuilder();
        long deckId = ensureDeck(deckName, log);
        moveCardsToDeck(Uri.parse(authority() + "/notes/" + id), deckId);
        log.append("挪好了：编号 ").append(id).append(" 已移到牌组「").append(deckName).append("」。");
        return log.toString();
    }

    private String doDeleteNote(String noteId) throws Exception {
        long id = parseNoteId(noteId);
        int deleted = getContentResolver().delete(
                Uri.parse(authority() + "/notes/" + id), null, null);
        return deleted > 0
                ? "删好了：编号 " + id + " 已删除，连它的卡片一起没了。"
                : "没删掉：编号 " + id + " 可能不存在，检查数字抄对没有。";
    }

    private long parseNoteId(String noteId) {
        try {
            return Long.parseLong(noteId.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "笔记编号框里不是数字。加卡成功后会自动填；改删旧卡从搜索结果抄长数字填进来。");
        }
    }
}
