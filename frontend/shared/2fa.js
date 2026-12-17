/* shared source: 2fa application logic. Loaded by BOTH the standalone page
 * (frontend/pages/2fa-auth/index.html) and the hub module (frontend/hub/modules/2fa)
 * — one copy; hub integration hooks live in the module plumbing, not here. */
'use strict';
const ICONS = {
  key:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="8" cy="15" r="4.5"/><path d="m11.2 11.8 8.3-8.3M17 5l3 3M14 8l2.5 2.5"/></svg>',
  facebook:'<svg viewBox="0 0 24 24" fill="currentColor"><path d="M13.5 21v-7.2h2.4l.4-2.8h-2.8V9.2c0-.8.2-1.4 1.4-1.4h1.5V5.3c-.3 0-1.2-.1-2.2-.1-2.2 0-3.7 1.3-3.7 3.8v2H8v2.8h2.5V21h3Z"/></svg>',
  instagram:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><rect x="3.5" y="3.5" width="17" height="17" rx="4.5"/><circle cx="12" cy="12" r="4"/><circle cx="17.2" cy="6.8" r=".6" fill="currentColor"/></svg>',
  threads:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 21c-4.8-.4-8-3.9-8-9s3.2-8.6 8-9c4.9.4 7.8 3.6 8 8-.1 2.8-1.6 4.4-3.6 4.3-1.7-.1-2.7-1.3-2.6-2.9.1-1.7 1.4-2.8 3.2-2.7 1.5.1 2.6 1 3.2 2.3"/><path d="M12 9.2c-1.9.6-3 2-3 3.9 0 2.3 1.5 3.7 3 3.7s3-1.4 3-3.7c0-1.9-1.1-3.3-3-3.9Z"/></svg>',
  tiktok:'<svg viewBox="0 0 24 24" fill="currentColor"><path d="M16.6 3c.4 2.1 1.8 3.6 4 3.9v3c-1.6 0-3-.5-4-1.3v6.2a6.1 6.1 0 1 1-6.1-6.1c.3 0 .7 0 1 .1v3.1a3 3 0 1 0 2 2.9V3h3Z"/></svg>',
  cookie:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 12.5A9 9 0 1 1 11.5 3a3.5 3.5 0 0 0 4.6 4.6A3.5 3.5 0 0 0 21 12.5Z"/><circle cx="9" cy="10" r=".7" fill="currentColor"/><circle cx="13.5" cy="15" r=".7" fill="currentColor"/><circle cx="8" cy="15.5" r=".7" fill="currentColor"/></svg>',
  mail:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="5" width="18" height="14" rx="2.5"/><path d="m4 7 8 6 8-6"/></svg>',
  file:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14 3H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V8Z"/><path d="M14 3v5h5M9 13h6M9 17h6"/></svg>',
  table:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><rect x="3.5" y="4.5" width="17" height="15" rx="2"/><path d="M3.5 9.5h17M3.5 14.5h17M9.5 4.5v15M15.5 9.5v10"/></svg>',
  pencil:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 3.5a2.6 2.6 0 1 1 3.5 3.5L8 19.5l-4.2 1.2L5 16.5Z"/></svg>',
  globe:'<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="12" cy="12" r="9"/><path d="M3 12h18M12 3c2.5 2.5 3.8 5.6 3.8 9S14.5 18.5 12 21c-2.5-2.5-3.8-5.6-3.8-9S9.5 5.5 12 3Z"/></svg>',
  sun:'<svg class="icon-sun" width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="12" cy="12" r="4"/><path d="M12 2.5v2.2M12 19.3v2.2M2.5 12h2.2M19.3 12h2.2M5 5l1.6 1.6M17.4 17.4 19 19M19 5l-1.6 1.6M6.6 17.4 5 19"/></svg>',
  moon:'<svg class="icon-moon" width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20 13.2A8.2 8.2 0 0 1 10.8 4 8.5 8.5 0 1 0 20 13.2Z"/></svg>',
  copy:'<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="9" y="9" width="11" height="11" rx="2"/><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/></svg>',
  check:'<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="m4.5 12.5 5 5 10-11"/></svg>',
  clock:'<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3.5 2"/></svg>'
};

/* ================= Menu data (same list as before) ================= */
const MENU = [
  {icon:'key',       zh:'在线获取2FA验证码',     en:'2FA OTP Generator',       mZh:'2FA验证码',  mEn:'2FA',       active:true},
  {icon:'facebook',  zh:'检测Facebook账户存活',  en:'Check Live Facebook',     mZh:'FB检测',     mEn:'Facebook'},
  {icon:'instagram', zh:'检测Instagram账户存活', en:'Check Live Instagram',    mZh:'IG检测',     mEn:'Instagram'},
  {icon:'threads',   zh:'检测Threads账户存活',   en:'Check Live Threads',      mZh:'Threads',    mEn:'Threads'},
  {icon:'tiktok',    zh:'检测TikTok账户存活',    en:'Check Live TikTok',       mZh:'TikTok',     mEn:'TikTok'},
  {icon:'cookie',    zh:'在线Cookie格式转换',    en:'Cookie Converter',        mZh:'Cookie', mEn:'Cookie'},
  {icon:'mail',      zh:'快速阅读微软邮件',      en:'Email Reader',            mZh:'邮件阅读',   mEn:'Email'},
  {icon:'file',      zh:'在线文本处理工具',      en:'Text Processor',          mZh:'文本处理',   mEn:'Text'},
  {icon:'table',     zh:'文本转表格工具',        en:'Text to Table',           mZh:'文本转表格', mEn:'Table'},
  {icon:'pencil',    zh:'在线笔记分享工具',      en:'Note Sharing',            mZh:'笔记分享',   mEn:'Notes'}
];
const MENU_BADGES = [
  {zh:'核心', en:'Core'}, {zh:'批量', en:'Batch'}, {zh:'社媒', en:'Social'}, {zh:'社媒', en:'Social'}, {zh:'热门', en:'Hot'},
  {zh:'互转', en:'Convert'}, {zh:'接码', en:'Mail'}, {zh:'清洗', en:'Clean'}, {zh:'表格', en:'Table'}, {zh:'便签', en:'Notes'}
];
let activeMenuIdx = 0;
function renderMenus(lang){
  const zh = lang === 'zh';
  document.getElementById('sidebarMenuList').innerHTML = MENU.map((m, i) =>
    '<button type="button" class="sidebar-nav-item' + (i === activeMenuIdx ? ' active' : '') + '" data-menu-idx="' + i + '">' +
      '<span class="nav-item-index">' + ICONS[m.icon] + '</span>' +
      '<span class="nav-item-label">' + (zh ? m.zh : m.en) + '</span>' +
      '<span class="nav-item-tag">' + (zh ? MENU_BADGES[i].zh : MENU_BADGES[i].en) + '</span>' +
    '</button>').join('');
  document.getElementById('quickToolBar').innerHTML = MENU.map((m, i) =>
    '<button type="button" class="tool-chip' + (i === activeMenuIdx ? ' active' : '') + '" data-menu-idx="' + i + '">' +
      '<span class="tool-chip-inner">' + ICONS[m.icon] + '<span>' + (zh ? m.mZh : m.mEn) + '</span></span>' +
    '</button>').join('');
}
document.addEventListener('click', e => {
  const item = e.target.closest('[data-menu-idx]');
  if (item){ activeMenuIdx = Number(item.getAttribute('data-menu-idx')); renderMenus(currentLang); toggleMobileSidebar(false); return; }
  if (e.target.closest('[data-menu-home]')){ e.preventDefault(); activeMenuIdx = 0; renderMenus(currentLang); toggleMobileSidebar(false); }
});

/* ================= i18n (same dictionary as before + new UI keys) ================= */
const i18n = {
  zh:{menuTitle:'功能菜单', brandSub:'安全双因素验证工作台', footerTitle:'纯前端本地计算',
      footerText:'所有 2FA 密钥解析与动态验证码均在浏览器本地生成，零网络上传',
      '2faTitle':'在线2FA验证工具', inputTitle:'在线获取2FA验证码',
      '2faLabel':'2FA双重验证码（谷歌身份验证器的网页版）',
      '2faPlaceholder':'也可以输入完整格式：UID|密码|2FA|邮箱|邮箱密码... 每行1个账户',
      getCodeBtn:'获取验证码', generatedBtn:'已生成验证码', maskKey:'隐藏密钥', 
      otpFrom:'来自2FA的信息', refreshIn:'刷新倒计时', codeLabel:'验证码', copyBtn:'复制', copiedBtn:'已复制',
      outputSub:'每 30 秒自动更新 · 点复制按钮复制验证码',
      statusBadge:'RFC 6238 · 30s 实时同步', panelTitle:'12色弥散主题', panelHint:'长按滑动或点击选择',
      emptyState:'验证码会显示在这里',
      emptyTip:'没有识别到有效的 2FA 密钥，请检查格式（Base32 密钥，或每行 UID|密码|2FA|...）',
      usageTitle:'使用说明',
      usageDesc1:'2FA双重验证（Two-factor authentication）是保障账户安全的重要机制，在登录时除密码外还需输入动态验证码',
      usageDesc2:'本工具作为谷歌身份验证器(Google Authenticator)的网页版本，支持通过2FA密钥生成6位动态验证码',
      stepTag1:'输入密钥', step1:'输入您的2FA密钥',
      stepTag2:'获取验证码', step2:'点击"获取验证码"按钮',
      stepTag3:'复制使用', step3:'系统将生成当前有效的验证码，您可以复制使用',
      stepTag4:'30秒更新', step4:'验证码每30秒自动更新一次',
      stepTag5:'更多工具', step5:'本站还免费提供账号检测、Cookie转换、文本处理等工具',
      tip:'提示：请妥善保管您的2FA密钥，不要泄露给他人，以确保您的账户安全',
      lines:'行', toastCopied:'已复制', toastCopyFail:'复制失败，请手动复制', toastInvalid:'未识别到有效密钥'},
  en:{menuTitle:'TOOLS', brandSub:'Secure two-factor workspace', footerTitle:'Local-only computing',
      footerText:'All secrets are parsed and codes are generated locally in your browser. Nothing is uploaded',
      '2faTitle':'Online 2FA Authenticator', inputTitle:'2FA OTP Generator',
      '2faLabel':'Two-factor Authentication (Web version of Google Authenticator)',
      '2faPlaceholder':'Format: UID|password|2FA|email|emailPwd... one per line',
      getCodeBtn:'Get Codes', generatedBtn:'Generated', maskKey:'Mask keys', 
      otpFrom:'Codes from 2FA', refreshIn:'Refresh in', codeLabel:'Code', copyBtn:'Copy', copiedBtn:'Copied',
      outputSub:'Auto-refreshes every 30s · Copy with the copy button',
      statusBadge:'RFC 6238 · 30s live sync', panelTitle:'12 Diffuse Themes', panelHint:'Long-press, slide or tap to pick',
      emptyState:'Codes will appear here',
      emptyTip:'No valid 2FA secret found. Check the format (Base32 secret, or UID|password|2FA|... per line).',
      usageTitle:'Instructions',
      usageDesc1:'Two-factor authentication adds an extra layer of security. After password, enter a dynamic 6-digit code.',
      usageDesc2:'This web tool works like Google Authenticator: generate 2FA codes from your secret keys.',
      stepTag1:'Enter', step1:'Paste your 2FA secret(s)',
      stepTag2:'Generate', step2:'Click "Get Codes"',
      stepTag3:'Copy', step3:'Current valid codes will be displayed, ready to copy',
      stepTag4:'30s refresh', step4:'Codes refresh every 30 seconds',
      stepTag5:'More tools', step5:'This site also offers free account checks, cookie converter, text tools...',
      tip:'Keep your 2FA secrets safe. Never share them.',
      lines:'lines', toastCopied:'Copied', toastCopyFail:'Copy failed, please copy manually', toastInvalid:'No valid secret found'}
};
let currentLang = (navigator.language || 'zh').toLowerCase().startsWith('zh') ? 'zh' : 'en';
(function(){ var li = document.documentElement.getAttribute('data-lang-init'); if (li) currentLang = li; })();

/* ================= Shared prefs Cookie A ================= */
function readSharedA(){ return window.SiteCommon.readA(); }
function writeSharedA(){ window.SiteCommon.writeA({lang: currentLang, mode: isBlackMode ? 'black' : (isDarkMode ? 'dark' : 'light'), themeIdx: currentThemeIdx}); }
function persistTheme(){ try{ localStorage.setItem('2fa-aura-theme', String(currentThemeIdx)); localStorage.setItem('2fa-aura-black', isBlackMode ? '1' : '0'); }catch(e){} writeSharedA(); }

/* ================= 12 aura themes ================= */
const allThemes = window.SiteCommon.THEMES;
let currentThemeIdx = 11;
(function(){ var ti = document.documentElement.getAttribute('data-theme-idx'); if (ti !== null){ var n = parseInt(ti, 10); if (n >= 0 && n <= 11) currentThemeIdx = n; } })();
let isDarkMode = document.documentElement.getAttribute('data-dark') === 'true';
let isBlackMode = document.documentElement.getAttribute('data-mode') === 'black';
document.documentElement.setAttribute('data-mode', isBlackMode ? 'black' : (isDarkMode ? 'dark' : 'light'));

function applyTheme(idx){
  currentThemeIdx = idx;
  const th = allThemes[idx]; if (!th) return;
  const root = document.documentElement;
  root.style.setProperty('--orb-color-1', th.orb1);
  root.style.setProperty('--orb-color-2', th.orb2);
  root.style.setProperty('--refresh-btn-bg', th.refreshBg);
  root.style.setProperty('--send-circle-bg', th.sendCircleBg);
  root.style.setProperty('--theme-accent', th.accent);
  root.style.setProperty('--theme-tag-bg', th.tagBg);
  root.style.setProperty('--theme-tag-text', th.tagText);
  root.style.setProperty('--search-glow', th.glow);
  if (th.isHolo) root.setAttribute('data-holo', 'true'); else root.removeAttribute('data-holo');
  if (!isDarkMode){
    root.style.setProperty('--page-bg', th.pageBg);
    const mt = document.querySelector('meta[name="theme-color"]'); if (mt) mt.setAttribute('content', th.pageBg);
  }
  updateSwatchActiveState();
}
function renderThemeSwatches(){
  const zh = currentLang === 'zh';
  document.getElementById('themeSwatchGrid').innerHTML = allThemes.map((t, idx) =>
    '<div class="theme-swatch-item' + (idx === currentThemeIdx ? ' active' : '') + '" data-theme-idx="' + idx + '">' +
      '<span class="swatch-orb-preview' + (t.isHolo ? ' holo-animated' : '') + '" style="background:linear-gradient(135deg,' + t.orb1 + ' 0%,' + t.orb2 + ' 65%,' + t.refreshBg + ' 100%)"></span>' +
      '<span class="swatch-label">' + (zh ? t.name : t.nameEn) + '</span>' +
    '</div>').join('');
}
function updateSwatchActiveState(){
  document.querySelectorAll('.theme-swatch-item').forEach(el => {
    el.classList.toggle('active', Number(el.getAttribute('data-theme-idx')) === currentThemeIdx);
  });
}
function openThemePanel(){
  document.getElementById('themePopover').classList.add('open');
  document.getElementById('themeBackdrop').classList.add('open');
  if (navigator.vibrate) navigator.vibrate(18);
}
function closeThemePanel(){
  document.getElementById('themePopover').classList.remove('open');
  document.getElementById('themeBackdrop').classList.remove('open');
  document.querySelectorAll('.theme-swatch-item').forEach(el => el.classList.remove('sliding-hover'));
}
document.getElementById('themeBackdrop').addEventListener('click', closeThemePanel);
document.getElementById('themeSwatchGrid').addEventListener('click', e => {
  const item = e.target.closest('.theme-swatch-item'); if (!item) return;
  applyTheme(Number(item.getAttribute('data-theme-idx'))); persistTheme(); closeThemePanel();
});

/* theme button: tap = day/night, long-press = open panel + slide to pick */
const themeBtn = document.getElementById('themeModeBtn');
function renderThemeBtnIcon(){
  themeBtn.innerHTML =
    '<svg class="sun-moon-svg icon-sun" viewBox="0 0 24 24"><circle cx="12" cy="12" r="4"></circle><line x1="12" y1="2" x2="12" y2="4.5"></line><line x1="12" y1="19.5" x2="12" y2="22"></line><line x1="4.93" y1="4.93" x2="6.7" y2="6.7"></line><line x1="17.3" y1="17.3" x2="19.07" y2="19.07"></line><line x1="2" y1="12" x2="4.5" y2="12"></line><line x1="19.5" y1="12" x2="22" y2="12"></line><line x1="4.93" y1="19.07" x2="6.7" y2="17.3"></line><line x1="17.3" y1="6.7" x2="19.07" y2="4.93"></line></svg>' +
    '<svg class="sun-moon-svg icon-half" viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"></circle><path d="M12 3a9 9 0 0 1 0 18z" fill="currentColor" stroke="none"></path></svg>' +
    '<svg class="sun-moon-svg icon-moon" viewBox="0 0 24 24"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z" fill="currentColor" stroke="none"></path></svg>';
}
function toggleDarkMode(){
  if (!isDarkMode){ isDarkMode = true; isBlackMode = false; }
  else if (!isBlackMode){ isBlackMode = true; }
  else { isDarkMode = false; isBlackMode = false; }
  const root = document.documentElement;
  themeBtn.classList.add('rotating'); setTimeout(() => themeBtn.classList.remove('rotating'), 450);
  const mt = document.querySelector('meta[name="theme-color"]');
  /* 三态 mode：light / dark / black（对应 Cookie A 日夜位 1 / 0 / 2），界面不显示状态名 */
  root.setAttribute('data-mode', isBlackMode ? 'black' : (isDarkMode ? 'dark' : 'light'));
  if (isDarkMode){ root.setAttribute('data-dark', 'true'); if (isBlackMode) root.style.removeProperty('--page-bg'); else root.style.setProperty('--page-bg', '#090D16'); if (mt) mt.setAttribute('content', isBlackMode ? '#000000' : '#090D16'); }
  else { root.removeAttribute('data-dark'); const th = allThemes[currentThemeIdx]; root.style.setProperty('--page-bg', th.pageBg); if (mt) mt.setAttribute('content', th.pageBg); }
  writeSharedA();
}
(function initThemeButtonGestures(){
  const btn=themeBtn;
  window.SiteCommon.pressDrag({el:btn,itemSelector:".theme-swatch-item",
    onTap:()=>{const popover=document.getElementById("themePopover"); if(popover.classList.contains("open")) closeThemePanel(); else toggleDarkMode();},
    onOpen:()=>{openThemePanel()},
    onSlide:item=>{if(item){applyTheme(Number(item.getAttribute('data-theme-idx'))); if(navigator.vibrate)try{navigator.vibrate(8)}catch(e){}}},
    onSelect:()=>{persistTheme(); closeThemePanel()}
  });
})();

/* ================= Sidebar drawer ================= */
let sidebarLockedScrollY = null;
function toggleMobileSidebar(open){
  const mobileOpen = !!open && window.innerWidth <= 1120;
  const wasOpen = sidebarLockedScrollY !== null;
  if(mobileOpen && !wasOpen){
    sidebarLockedScrollY = window.scrollY;
    document.body.style.top = -sidebarLockedScrollY + 'px';
  }
  document.getElementById('appSidebar').classList.toggle('open', mobileOpen);
  document.getElementById('sidebarBackdrop').classList.toggle('open', mobileOpen);
  document.documentElement.classList.toggle('sidebar-drawer-open', mobileOpen);
  if(!mobileOpen && wasOpen){
    const y = sidebarLockedScrollY;
    sidebarLockedScrollY = null;
    document.body.style.top = '';
    window.scrollTo({top:y,behavior:'instant'});
  }
}
document.getElementById('sidebarBackdrop').addEventListener('click', () => toggleMobileSidebar(false));
document.getElementById('drawerCloseBtn').addEventListener('click', () => toggleMobileSidebar(false));
document.getElementById('drawerTriggerBtn').addEventListener('click', () => {
  if (window.innerWidth <= 1120) toggleMobileSidebar(!document.getElementById('appSidebar').classList.contains('open'));
  else document.querySelector('.layout-shell').classList.toggle('desktop-sidebar-hidden');
});

/* ================= Guide steps ================= */
function renderGuideSteps(){
  const t = i18n[currentLang];
  const arrow = '<div class="step-flow-connector" aria-hidden="true"><span class="flow-arrow-pill"><svg class="flow-arrow-svg" viewBox="0 0 24 24"><line x1="5" y1="12" x2="19" y2="12"></line><polyline points="13 6 19 12 13 18"></polyline></svg></span></div>';
  let out = '';
  for (let n = 1; n <= 5; n++){
    if (n > 1) out += arrow;
    out += '<div class="guide-step-box"><div class="step-top-head"><span class="step-num-circle">STEP 0' + n + '</span><span class="step-tag-label">' + t['stepTag' + n] + '</span></div><span class="step-desc-text">' + t['step' + n] + '</span></div>';
  }
  document.getElementById('guideStepsFlow').innerHTML = out;
}

/* ================= Language ================= */
function applyLanguage(lang, skipOtp){
  currentLang = lang;
  document.documentElement.lang = lang === 'zh' ? 'zh-CN' : 'en';
  document.querySelectorAll('[data-i18n]').forEach(el => { const k = el.getAttribute('data-i18n'); if (i18n[lang][k]) el.innerText = i18n[lang][k]; });
  document.querySelectorAll('[data-i18n-ph]').forEach(el => { const k = el.getAttribute('data-i18n-ph'); if (i18n[lang][k]) el.placeholder = i18n[lang][k]; });
  document.querySelectorAll('.lang-text').forEach(el => { el.textContent = lang === 'zh' ? '中文' : 'English'; });
  renderMenus(lang); renderThemeSwatches(); renderGuideSteps(); updateMeta(); if (!skipOtp) renderOtpCodes(true);
}
document.querySelectorAll('[data-action="lang"]').forEach(b => b.addEventListener('click', () => { applyLanguage(currentLang === 'zh' ? 'en' : 'zh'); writeSharedA(); }));

/* ================= Toast ================= */
let toastTimer = null;
function toast(msg, isError){
  const el = document.getElementById('auraToast');
  el.textContent = msg;
  el.classList.toggle('error', !!isError);
  el.classList.add('show');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => el.classList.remove('show'), 2200);
}

/* ================= TOTP core (RFC 4226 / 6238, HMAC-SHA1) ================= */
const B32 = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ234567';
function base32Decode(str){
  const clean = String(str).toUpperCase().replace(/=+$/,'').replace(/[^A-Z2-7]/g,'');
  if (!clean) return null;
  let bits = 0, value = 0; const out = [];
  for (const ch of clean){
    value = (value << 5) | B32.indexOf(ch); bits += 5;
    if (bits >= 8){ out.push((value >>> (bits - 8)) & 0xff); bits -= 8; }
  }
  return new Uint8Array(out);
}
function isValidSecret(s){
  if (!s || !/^[0-9a-zA-Z]+$/.test(s)) return false;
  try { const d = base32Decode(s); return !!d && d.length >= 6; } catch(e){ return false; }
}
const __totpKeyCache = new Map();
async function getTotpKey(secret){
  let keyPromise = __totpKeyCache.get(secret);
  if (!keyPromise){
    const keyBytes = base32Decode(secret);
    keyPromise = crypto.subtle.importKey('raw', keyBytes, {name:'HMAC', hash:'SHA-1'}, false, ['sign']);
    __totpKeyCache.set(secret, keyPromise);
  }
  return keyPromise;
}
async function totp(secret, epochSec){
  const counter = Math.floor(epochSec / 30);
  const msg = new ArrayBuffer(8); const view = new DataView(msg);
  view.setUint32(4, counter >>> 0); view.setUint32(0, Math.floor(counter / 4294967296));
  const key = await getTotpKey(secret);
  const sig = new Uint8Array(await crypto.subtle.sign('HMAC', key, msg));
  const offset = sig[sig.length - 1] & 0xf;
  const binary = ((sig[offset] & 0x7f) << 24) | ((sig[offset+1] & 0xff) << 16) | ((sig[offset+2] & 0xff) << 8) | (sig[offset+3] & 0xff);
  return String(binary % 1000000).padStart(6,'0');
}
/* Same parsing rule as original get-2fa-otp.js:
   per line split by | , title = first email-like field or first field,
   secret = field[2] or field[0] that decodes as base32. */
function parseSecrets(text){
  const emailRe = /\S+@\S+\.\S+/;
  const seen = new Set(); const out = [];
  for (const rawLine of String(text).split('\n')){
    const parts = rawLine.replace(/ /g,'').split('|');
    if (!parts.length || !parts[0]) continue;
    const title = parts.find(p => emailRe.test(p)) || parts[0];
    const secret = [parts[2], parts[0]].find(isValidSecret);
    if (secret && !seen.has(secret.toUpperCase())){ seen.add(secret.toUpperCase()); out.push({title, secret:secret.toUpperCase()}); }
  }
  return out;
}

/* ================= Form + result rendering ================= */
const textarea  = document.getElementById('SECRET2FA');
const btnGet    = document.getElementById('btnGet');
const btnGetLabel = document.getElementById('btnGetLabel');
const inlineClearX = document.getElementById('inlineClearX');
const btnMask   = document.getElementById('btnMask');
const lineCount = document.getElementById('lineCount');
const otpList   = document.getElementById('otpList');
const otpEmpty  = document.getElementById('otpEmpty');
const wrapEl    = document.getElementById('textareaWrap');
let activated = false;
let codesGenerated = false;
let lastSignature = '';

function emptyNoteHtml(){ return '<div class="results-empty-note">' + i18n[currentLang].emptyState + '</div>'; }
function refreshGetBtn(){
  btnGet.disabled = codesGenerated || !textarea.value.trim();
  btnGetLabel.textContent = i18n[currentLang][codesGenerated ? 'generatedBtn' : 'getCodeBtn'];
}
function updateMeta(){
  const n = textarea.value ? textarea.value.split('\n').filter(l => l.trim()).length : 0;
  lineCount.textContent = n + ' ' + i18n[currentLang].lines;
  refreshGetBtn();
  inlineClearX.classList.toggle('visible', !!textarea.value);
}
let __otpInputTimer = null;
textarea.addEventListener('input', () => {
  codesGenerated = false; wrapEl.classList.remove('error'); otpEmpty.classList.remove('show'); updateMeta();
  if (!activated) return;
  clearTimeout(__otpInputTimer);
  __otpInputTimer = setTimeout(() => renderOtpCodes(true), 120);
});
textarea.addEventListener('keydown', e => { if ((e.ctrlKey || e.metaKey) && e.key === 'Enter'){ e.preventDefault(); document.getElementById('formSecret').requestSubmit(); } });
function clearInput(){
  textarea.value = ''; activated = false; codesGenerated = false; lastSignature = '';
  otpList.innerHTML = emptyNoteHtml(); updateMeta(); textarea.focus();
}
inlineClearX.addEventListener('click', clearInput);
btnMask.addEventListener('click', () => textarea.classList.toggle('masked-mode'));

document.getElementById('formSecret').addEventListener('submit', e => {
  e.preventDefault();
  const secrets = parseSecrets(textarea.value);
  if (!secrets.length){
    wrapEl.classList.remove('error'); void wrapEl.offsetWidth; wrapEl.classList.add('error');
    otpEmpty.classList.add('show'); toast(i18n[currentLang].toastInvalid, true); return;
  }
  activated = true; codesGenerated = true; refreshGetBtn(); renderOtpCodes(true);
});

/* button ripple */
btnGet.addEventListener('click', e => {
  const r = document.createElement('span'); r.className = 'ripple';
  const rect = btnGet.getBoundingClientRect(); const size = Math.max(rect.width, rect.height);
  r.style.width = r.style.height = size + 'px';
  r.style.left = (e.clientX - rect.left - size/2) + 'px'; r.style.top = (e.clientY - rect.top - size/2) + 'px';
  btnGet.appendChild(r); setTimeout(() => r.remove(), 600);
});

function secretPreview(secret){ return '\u2022\u2022\u2022\u2022 ' + secret.slice(-4); }
let __ringWraps = [];
function updateRings(remain){
  const off = (81.68 * (1 - remain/30)).toFixed(2);
  for (let i = 0; i < __ringWraps.length; i++){
    const { wrap, fg, sec } = __ringWraps[i];
    wrap.classList.toggle('urgent', remain <= 5);
    if (fg) fg.style.strokeDashoffset = off;
    if (sec) sec.textContent = remain;
  }
}
async function renderOtpCodes(force){
  if (!activated) return;
  const now = Math.floor(Date.now()/1000);
  const remain = 30 - (now % 30);
  const secrets = parseSecrets(textarea.value);
  if (!secrets.length){ lastSignature = ''; __ringWraps = []; otpList.innerHTML = emptyNoteHtml(); return; }
  const signature = secrets.map(s => s.secret).join(',') + '|' + Math.floor(now/30) + '|' + currentLang;
  if (!force && signature === lastSignature){
    updateRings(remain);
    return;
  }
  const codes = await Promise.all(secrets.map(s => totp(s.secret, now)));
  lastSignature = signature;
  const t = i18n[currentLang];
  otpList.innerHTML = secrets.map((s, i) =>
    '<div class="totp-code-item">' +
      '<div class="totp-label-line">' +
        '<span class="totp-account-tag">' + escapeHtml(s.title && s.title.toUpperCase() !== s.secret ? shortTitle(s.title) : t.codeLabel) + '</span>' +
        '<span class="totp-secret-preview">' + secretPreview(s.secret) + '</span>' +
      '</div>' +
      '<div class="totp-digits-row">' +
        '<div class="totp-big-code">' + codes[i] + '</div>' +
        '<div class="totp-ring-wrap"><svg class="totp-ring" viewBox="0 0 30 30"><circle class="ring-bg" cx="15" cy="15" r="13"></circle><circle class="ring-fg" cx="15" cy="15" r="13"></circle></svg><span class="ring-sec">' + remain + '</span></div>' +
        '<button type="button" class="copy-code-btn" data-code="' + codes[i] + '">' + ICONS.copy + '<span>' + t.copyBtn + '</span></button>' +
      '</div>' +
    '</div>'
  ).join('');
  __ringWraps = Array.from(otpList.querySelectorAll('.totp-ring-wrap')).map(wrap => ({
    wrap,
    fg: wrap.querySelector('.ring-fg'),
    sec: wrap.querySelector('.ring-sec')
  }));
  updateRings(remain);
}
function escapeHtml(s){ return String(s).replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c])); }
function shortTitle(s){ return s.length > 26 ? s.slice(0,26) + '…' : s; }


otpList.addEventListener('click', async e => {
  const btn = e.target.closest('.copy-code-btn'); if (!btn) return;
  const code = btn.getAttribute('data-code');
  try { await navigator.clipboard.writeText(code); }
  catch(err){
    const ta = document.createElement('textarea'); ta.value = code; document.body.appendChild(ta); ta.select();
    try { document.execCommand('copy'); } catch(e2){ toast(i18n[currentLang].toastCopyFail, true); ta.remove(); return; }
    ta.remove();
  }
  const span = btn.querySelector('span'); const old = span.textContent;
  btn.classList.add('copied'); span.textContent = i18n[currentLang].copiedBtn;
  toast(i18n[currentLang].toastCopied + ': ' + code);
  setTimeout(() => { btn.classList.remove('copied'); span.textContent = old; }, 1600);
});

/* per-second tick: countdown + auto refresh at window rollover; pause in background */
let __otpInterval = null;
function startOtpTimer(){
  if (__otpInterval !== null || document.hidden) return;
  __otpInterval = setInterval(() => { renderOtpCodes(false); }, 1000);
}
function stopOtpTimer(){
  if (__otpInterval !== null){ clearInterval(__otpInterval); __otpInterval = null; }
}
document.addEventListener('visibilitychange', () => {
  if (document.hidden) stopOtpTimer();
  else { renderOtpCodes(false); startOtpTimer(); }
});
startOtpTimer();

/* ================= Init ================= */
/* Link-in: secret carried at the end of the URL is filled in and generated on load.
   Supported: #tok/<secret>, #<secret>, ?tok=<secret>, and path forms /tok/<secret> or /<secret> when a host rewrites them to this page.
   The # form never leaves the browser; all codes are computed locally as usual. */
(function(){
  var cand = '';
  try { cand = decodeURIComponent(location.hash.replace(/^#\/?/, '').replace(/^tok\//, '')); } catch(e){}
  if (!parseSecrets(cand).length){
    cand = '';
    try { var q = new URLSearchParams(location.search); cand = q.get('tok') || q.get('key') || q.get('secret') || ''; } catch(e){}
  }
  if (!parseSecrets(cand).length){
    cand = '';
    var segs = location.pathname.split('/').filter(function(x){ return x; });
    var last = segs.length ? segs[segs.length - 1] : '';
    if (last && last !== 'tok'){ try { cand = decodeURIComponent(last); } catch(e){ cand = last; } }
  }
  if (parseSecrets(cand).length){ textarea.value = cand; activated = true; codesGenerated = true; }
})();
/* A # link opened in a tab already showing this page fires hashchange without reloading; reload so the new secret takes effect. */
window.addEventListener('hashchange', function(){ location.reload(); });
renderThemeBtnIcon();
applyTheme(currentThemeIdx);
if (isDarkMode){ document.documentElement.style.setProperty('--page-bg', isBlackMode ? '#000000' : '#090D16'); const mt = document.querySelector('meta[name="theme-color"]'); if (mt) mt.setAttribute('content', isBlackMode ? '#000000' : '#090D16'); }
applyLanguage(currentLang, true);
if (activated) renderOtpCodes(true);
else otpList.innerHTML = emptyNoteHtml();
updateMeta();

/* 长按禁原生菜单（ken 定版）：控件 contextmenu 全局委托拦截，输入区放行 */
document.addEventListener("contextmenu",function(e){if(e.target.closest("input,textarea,[contenteditable]"))return;if(e.target.closest("button,a,[role='button']"))e.preventDefault()});
