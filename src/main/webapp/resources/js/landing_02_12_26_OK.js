/* portal-fx.js v2 — à charger APRÈS login.js (fin de <h:body>).
   Chaque module est isolé : une erreur n'empêche JAMAIS la connexion. */
(function () {
  'use strict';
  window.__BA_UI = 'landing';   /* témoin : prouve au filet de sécurité (login-head-fix.js) que ce fichier a bien été chargé */
  var D = document, R = D.documentElement;
  function $(s, c) { return (c || D).querySelector(s); }
  function $$(s, c) { return [].slice.call((c || D).querySelectorAll(s)); }
  function safe(n, f) { try { f(); } catch (e) { try { console.warn('[BA-FX] ' + n, e); } catch (_) {} } }
  function sget(k) { try { return localStorage.getItem(k); } catch (e) { return null; } }
  function sset(k, v) { try { localStorage.setItem(k, v); } catch (e) {} }
  function ssget(k) { try { return sessionStorage.getItem(k); } catch (e) { return null; } }
  function ssset(k, v) { try { sessionStorage.setItem(k, v); } catch (e) {} }
  function clamp(v, a, b) { return v < a ? a : v > b ? b : v; }
  function sm(a, b, x) { x = clamp((x - a) / (b - a), 0, 1); return x * x * (3 - 2 * x); }
  function pad(n) { return (n < 10 ? '0' : '') + n; }
  var lang = (R.getAttribute('lang') || window.ADM_LANG || 'fr').slice(0, 2); if (['fr', 'en', 'ar'].indexOf(lang) < 0) lang = 'fr';
  var rtl = (R.getAttribute('dir') || '') === 'rtl';
  function mq(q) { try { return matchMedia(q).matches; } catch (e) { return false; } }
  var REDUCED = mq('(prefers-reduced-motion: reduce)');
  var FORCED = sget('ba-fx') === '1';

  function kick() {}
  function deb(fn, ms) { var t = 0; return function () { clearTimeout(t); t = setTimeout(fn, ms); }; }
  var T = {
    fr: { sw: 'Animations', swOn: 'Animations activées', swOff: 'Animations désactivées',
      offMsg: function (n) { return n + ' animations ramenées à leur état final · défilement natif. La connexion reste inchangée.'; },
      onMsg: 'Diagramme, statistiques et démonstrations sont de nouveau animés.',
      reduced: 'Votre système demande de réduire les animations (option d’accessibilité ou économiseur de batterie Windows). Page en mode statique : utilisez le commutateur pour les forcer.',
      forceMsg: 'Animations forcées malgré le réglage système. Rechargement…',
      lite: 'Mode allégé', liteMsg: 'Performances limitées : effets lourds réduits, animations conservées.',
      off: 'Mode statique', offAuto: 'Appareil saturé : animations arrêtées, la page reste pleinement utilisable.',
      note: 'Aperçu statique : animations désactivées pour garder la page fluide sur cet appareil.',
      old: 'Pour une expérience optimale, utilisez Chrome ou Edge 104+, Firefox 103+ ou Safari 15.4+. Un autre navigateur n’empêche pas la connexion au portail : seules certaines animations sont simplifiées.',
      tipT: 'Animations', tipOn: 'Actives. Cliquer pour figer la page (état final affiché, défilement natif).', tipOff: 'Figées. Cliquer pour réactiver les animations du portail.',
      close: 'Fermer', prev: 'Précédent', next: 'Suivant', stats: 'Statistiques', play: 'Lecture / pause',
      title: 'Contrôle d’accès', rows: ['Identifiants bancaires', 'Captcha', 'Session unique'], vals: ['vérifiés', 'validé', 'active'],
      steps: ['Initialisation', 'Identifiants bancaires', 'Captcha', 'Session unique', 'Accès accordé'], granted: 'Accès accordé', hub: 'Flux opérationnel' },
    en: { sw: 'Animations', swOn: 'Animations on', swOff: 'Animations off',
      offMsg: function (n) { return n + ' animations moved to their final state · native scrolling. Sign-in is unaffected.'; },
      onMsg: 'Diagram, statistics and demos are animated again.',
      reduced: 'Your system asks for reduced motion (accessibility option or Windows battery saver). Page is static: use the switch to force animations.',
      forceMsg: 'Animations forced despite the system setting. Reloading…',
      lite: 'Lite mode', liteMsg: 'Limited performance: heavy effects reduced, animations kept.',
      off: 'Static mode', offAuto: 'Device overloaded: animations stopped, the page stays fully usable.',
      note: 'Static preview: animations are off to keep the page smooth on this device.',
      old: 'For the best experience use Chrome or Edge 104+, Firefox 103+ or Safari 15.4+. Another browser does not prevent signing in: only some animations are simplified.',
      tipT: 'Animations', tipOn: 'On. Click to freeze the page (final state shown, native scrolling).', tipOff: 'Frozen. Click to turn the portal animations back on.',
      close: 'Close', prev: 'Previous', next: 'Next', stats: 'Statistics', play: 'Play / pause',
      title: 'Access control', rows: ['Bank credentials', 'Captcha', 'Single session'], vals: ['verified', 'passed', 'active'],
      steps: ['Initialising', 'Bank credentials', 'Captcha', 'Single session', 'Access granted'], granted: 'Access granted', hub: 'Operational flow' },
    ar: { sw: 'الحركات', swOn: 'الحركات مفعّلة', swOff: 'الحركات متوقفة',
      offMsg: function (n) { return 'تم إرجاع ' + n + ' حركة إلى حالتها النهائية · تمرير أصلي. تسجيل الدخول لا يتأثر.'; },
      onMsg: 'عادت الحركات إلى الرسم والإحصائيات والعروض.',
      reduced: 'نظامك يطلب تقليل الحركة (خيار إمكانية الوصول أو موفّر البطارية). الصفحة ثابتة: استعمل المفتاح لفرض الحركات.',
      forceMsg: 'تم فرض الحركات رغم إعداد النظام. جارٍ إعادة التحميل…',
      lite: 'الوضع الخفيف', liteMsg: 'أداء محدود: خُفّضت المؤثرات الثقيلة مع بقاء الحركات.',
      off: 'الوضع الثابت', offAuto: 'الجهاز مثقل: أُوقفت الحركات وتبقى الصفحة قابلة للاستخدام.',
      note: 'معاينة ثابتة: أُوقفت الحركات للحفاظ على سلاسة الصفحة على هذا الجهاز.',
      old: 'لتجربة مثالية استعمل Chrome أو Edge 104+ أو Firefox 103+ أو Safari 15.4+. المتصفح الآخر لا يمنع تسجيل الدخول: تُبسَّط بعض الحركات فقط.',
      tipT: 'الحركات', tipOn: 'مفعّلة. انقر لتجميد الصفحة (عرض الحالة النهائية).', tipOff: 'مجمّدة. انقر لإعادة تفعيل حركات البوابة.',
      close: 'إغلاق', prev: 'السابق', next: 'التالي', stats: 'الإحصائيات', play: 'تشغيل / إيقاف',
      title: 'مراقبة الدخول', rows: ['بيانات اعتماد البنك', 'التحقق', 'جلسة واحدة'], vals: ['تم التحقق', 'تم', 'نشطة'],
      steps: ['تهيئة', 'بيانات اعتماد البنك', 'التحقق', 'جلسة واحدة', 'تم منح الدخول'], granted: 'تم منح الدخول', hub: 'التدفق التشغيلي' }
  };
  function t(k) { var v = T[lang] && T[lang][k]; return v != null ? v : T.fr[k]; }

  function toast(type, title, msg, ms) {
    try { if (typeof window.showToast === 'function') { window.showToast(type, title, msg, ms || 6500); return; } } catch (e) {}
    var el = D.createElement('div'); el.className = 'fx-old'; el.setAttribute('role', 'status'); el.style.bottom = '78px';
    el.innerHTML = '<span><b></b> <i></i></span>'; el.querySelector('b').textContent = title; el.querySelector('i').textContent = msg;
    D.body.appendChild(el); setTimeout(function () { if (el.parentNode) el.parentNode.removeChild(el); }, ms || 6500);
  }
  function toastOnce(key, type, title, msg, ms) { if (ssget('ba-t-' + key)) return; ssset('ba-t-' + key, '1'); toast(type, title, msg, ms); }

  /* ═══ A. GOUVERNEUR DE PERFORMANCE — jamais d'arrêt « surprise » ═══
     lite  = on retire seulement le coûteux (inclinaison souris, mot géant) — les animations RESTENT.
     off   = uniquement : choix utilisateur, réglage système (reduced-motion) non forcé, ou machine à l'agonie (<7 fps soutenus). */
  var FX = window.BA_FX = { level: 'full', user: sget('ba-fx') !== '0', reason: '' };
  function envOff() { return /low-power|perf-low/.test(R.className) || REDUCED || R.classList.contains('fx-legacy'); }
  function isOff() { return !FX.user || envOff() || FX.level === 'off'; }
  function freeze() {
    try { if (!D.getAnimations) return; D.getAnimations().forEach(function (a) { try { var it = a.effect && a.effect.getComputedTiming().iterations; if (it === Infinity) a.cancel(); else a.finish(); } catch (e) {} }); } catch (e) {}
  }
  function apply() {
    var off = isOff();
    R.classList.toggle('fx-off', off); R.classList.toggle('fx-lite', !off && FX.level === 'lite');
    if (off) { freeze(); setTimeout(freeze, 1200); setTimeout(freeze, 3500); }
    try { window.dispatchEvent(new CustomEvent('ba:fx', { detail: { off: off, level: FX.level } })); } catch (e) {}
  }
  var bad = 0, worse = 0;
  function degrade(level, why) {
    var rank = { full: 0, lite: 1, off: 2 }; if (rank[level] <= rank[FX.level]) return;
    FX.level = level; FX.reason = why || 'auto'; apply();
    if (level === 'off') toastOnce('off', 'info', t('off'), t('offAuto'), 8000);   /* lite : silencieux */
  }
  function browser() { var u = navigator.userAgent, m; if ((m = u.match(/Edg\/(\d+)/))) return { n: 'edge', v: +m[1] }; if ((m = u.match(/(?:OPR|Opera)\/(\d+)/))) return { n: 'opera', v: +m[1] }; if ((m = u.match(/Firefox\/(\d+)/))) return { n: 'firefox', v: +m[1] }; if ((m = u.match(/Chrome\/(\d+)/))) return { n: 'chrome', v: +m[1] }; if ((m = u.match(/Version\/(\d+(?:\.\d+)?).*Safari/))) return { n: 'safari', v: parseFloat(m[1]) }; return { n: 'other', v: 0 }; }
  var MINV = { chrome: 104, edge: 104, opera: 90, firefox: 103, safari: 15.4 };
  safe('perf', function () {
    var cores = navigator.hardwareConcurrency, mem = navigator.deviceMemory;
    if ((typeof cores === 'number' && cores <= 2) || (typeof mem === 'number' && mem <= 2)) FX.level = 'lite';
    var ok = false;
    try { ok = !!(window.CSS && CSS.supports && CSS.supports('translate', '0 0') && CSS.supports('inset', '0') && CSS.supports('aspect-ratio', '1/1') && 'IntersectionObserver' in window); } catch (e) {}
    var br = browser(), oldBr = (MINV[br.n] && br.v < MINV[br.n]) || br.n === 'other';
    if (!ok || oldBr) {
      if (!ok) R.classList.add('fx-legacy');
      if (!ssget('ba-old')) {
        ssset('ba-old', '1'); var b = D.createElement('div'); b.className = 'fx-old'; b.setAttribute('role', 'alert');
        b.innerHTML = '<span></span><button type="button" aria-label="' + t('close') + '">&#10005;</button>';
        b.firstChild.textContent = t('old'); b.lastChild.onclick = function () { b.parentNode && b.parentNode.removeChild(b); }; D.body.appendChild(b);
      }
    }
    apply();
    if (REDUCED && !FORCED && FX.user) toastOnce('red', 'info', t('off'), t('reduced'), 11000);
    D.addEventListener('visibilitychange', function () { R.classList.toggle('ba-hidden', D.hidden); });
    function sample(n, cb) { var a = [], l = 0, c = 0; (function f(ts) { if (l) a.push(ts - l); l = ts; if (++c < n && !D.hidden) requestAnimationFrame(f); else cb(a); })(performance.now()); }
    function med(a) { a = a.slice().sort(function (x, y) { return x - y; }); return a.length ? a[a.length >> 1] : 16; }
    function judge(a) {
      if (a.length < 20) return; var m = med(a);
      if (m > 140) { if (++worse >= 3) degrade('off', 'fps'); } else worse = 0;
      if (m > 42) { if (++bad >= 2) degrade('lite', 'fps'); } else bad = 0;
    }
    function loop(k) { if (k <= 0) return; sample(45, function (a) { judge(a); setTimeout(function () { loop(k - 1); }, 4000); }); }
    function start() { if (D.hidden) { D.addEventListener('visibilitychange', function w() { if (!D.hidden) { D.removeEventListener('visibilitychange', w); start(); } }); return; } loop(4); }
    if (D.readyState === 'complete') setTimeout(start, 2500); else window.addEventListener('load', function () { setTimeout(start, 2500); });
    try { if (!(window.PerformanceObserver && PerformanceObserver.supportedEntryTypes && PerformanceObserver.supportedEntryTypes.indexOf('longtask') >= 0)) throw 0; var lt = 0; new PerformanceObserver(function (l) { l.getEntries().forEach(function (e) { if (e.duration > 150) lt++; }); if (lt >= 8) degrade('lite', 'longtask'); }).observe({ type: 'longtask', buffered: true }); } catch (e) {}
  });

  /* ═══ B. SWITCHER (neige dense, infobulle) ═══ */
  safe('switcher', function () {
    var cta = $('.nav-cta-pill'); if (!cta || $('#fx-sw')) return;
    var wrap = D.createElement('span'); wrap.className = 'fx-swwrap';
    var b = D.createElement('button'); b.type = 'button'; b.id = 'fx-sw'; b.className = 'fx-sw'; b.setAttribute('role', 'switch'); b.setAttribute('aria-label', t('sw')); b.setAttribute('aria-describedby', 'fx-tip');
    function flake(top, size, du, de, o, dy) { return '<i style="--t:' + top.toFixed(0) + '%;--s:' + size.toFixed(2) + 'px;--du:' + du.toFixed(2) + 's;--de:' + de.toFixed(2) + 's;--o:' + o.toFixed(2) + ';--dy:' + dy.toFixed(1) + 'px"></i>'; }
    var snow = '', k, g;
    for (k = 0; k < 24; k++) snow += flake(4 + Math.random() * 92, 1 + Math.random() * 1.8, 2.8 + Math.random() * 3.4, -Math.random() * 6, .35 + Math.random() * .5, Math.random() * 12 - 6);
    for (g = 0; g < 2; g++) for (k = 0; k < 14; k++) snow += flake(4 + Math.random() * 92, .9 + Math.random() * 1.5, 7, -(g * 3.5 + Math.random() * .8), .55 + Math.random() * .4, Math.random() * 14 - 7);   /* deux « rafales » denses qui reviennent toutes les 7 s */
    b.innerHTML = '<span class="fx-sw-p" aria-hidden="true">' + snow + '</span><span class="fx-sw-k" aria-hidden="true"><svg viewBox="0 0 24 24"><path d="M12 3v18M4.2 7.5l15.6 9M19.8 7.5l-15.6 9"/><path d="m9.6 4.6 2.4 2 2.4-2M9.6 19.4l2.4-2 2.4 2"/></svg></span><span class="fx-sw-sr"></span>';
    var tip = D.createElement('span'); tip.id = 'fx-tip'; tip.className = 'fx-tip'; tip.setAttribute('role', 'tooltip');
    function sync() { var on = !R.classList.contains('fx-off'); b.setAttribute('aria-checked', String(on)); $('.fx-sw-sr', b).textContent = on ? t('swOn') : t('swOff'); tip.innerHTML = '<b></b><span></span>'; tip.firstChild.textContent = on ? t('swOn') : t('swOff'); tip.lastChild.textContent = on ? t('tipOn') : t('tipOff'); }
    function running() { try { return D.getAnimations ? D.getAnimations().filter(function (a) { return a.playState === 'running'; }).length : 0; } catch (e) { return 0; } }
    b.addEventListener('click', function () {
      var wasOff = R.classList.contains('fx-off');
      if (!wasOff) { var n = running(); FX.user = false; sset('ba-fx', '0'); apply(); sync(); toast('success', t('swOff'), t('offMsg')(n), 7000); }
      else if (REDUCED || /low-power|perf-low/.test(R.className)) { sset('ba-fx', '1'); toast('success', t('swOn'), t('forceMsg'), 2500); setTimeout(function () { location.reload(); }, 1200); }
      else { FX.user = true; FX.level = 'full'; sset('ba-fx', '1'); apply(); sync(); toast('success', t('swOn'), t('onMsg'), 6000); }
    });
    wrap.appendChild(b); wrap.appendChild(tip); cta.parentNode.insertBefore(wrap, cta); sync(); window.addEventListener('ba:fx', sync);
  });

  /* ═══ C. DIAGRAMME : révélé juste après le texte hero ═══ */
  safe('hero', function () {
    var st = $('#nx-stage'); if (!st) return;
    function fit() { var w = st.clientWidth || 600, s = clamp(w / 960, .3, 1.25); st.style.setProperty('--s', s.toFixed(4)); st.style.setProperty('--bs', clamp(.72 / s, 1, 1.35).toFixed(3)); }
    fit(); try { new ResizeObserver(fit).observe(st); } catch (e) { window.addEventListener('resize', fit); }
    try { new IntersectionObserver(function (en) { st.classList.toggle('is-off', !en[0].isIntersecting); }, { threshold: 0 }).observe(st); } catch (e) {}
    var started = false;
    function start() { if (started) return; started = true; st.classList.remove('nx-pre'); st.classList.add('nx-go'); }
    if (R.classList.contains('fx-off')) start();
    else {
      var tm = setTimeout(start, Math.max(0, 3200 - performance.now())), h1 = $('#title-text');
      if (h1) {
        if (h1.classList.contains('hero-go')) { clearTimeout(tm); setTimeout(start, 700); }
        else try { new MutationObserver(function (m, o) { if (h1.classList.contains('hero-go')) { o.disconnect(); clearTimeout(tm); setTimeout(start, 700); } }).observe(h1, { attributes: true, attributeFilter: ['class'] }); } catch (e) {}
      }
    }
    window.addEventListener('ba:fx', function () { if (R.classList.contains('fx-off')) start(); });
    var note = $('.nx-note', st);
    function msg() { if (!note) return; if (R.classList.contains('fx-off') && (envOff() || FX.level === 'off')) { note.textContent = t('note'); note.hidden = false; } else note.hidden = true; }
    msg(); window.addEventListener('ba:fx', msg);
    if (!mq('(pointer:fine)')) return;
    var tx = 0, ty = 0, cx = 0, cy = 0, raf = 0;
    function step() { raf = 0; cx += (tx - cx) * .12; cy += (ty - cy) * .12; st.style.setProperty('--px', cx.toFixed(3)); st.style.setProperty('--py', cy.toFixed(3)); if (Math.abs(tx - cx) > .003 || Math.abs(ty - cy) > .003) raf = requestAnimationFrame(step); }
    function kick() { if (!raf) raf = requestAnimationFrame(step); }
    st.addEventListener('pointermove', function (e) { if (R.classList.contains('fx-off') || R.classList.contains('fx-lite')) return; var r = st.getBoundingClientRect(); tx = ((e.clientX - r.left) / r.width - .5) * 2; ty = ((e.clientY - r.top) / r.height - .5) * 2; kick(); }, { passive: true });
    st.addEventListener('pointerleave', function () { tx = ty = 0; kick(); });
  });

  /* ═══ D. STATISTIQUES : cartes navy, moteur à transformation (pin au scroll, sinon libre) ═══ */
  var TL = { fr: { files: 'Fichiers téléversés', ok: 'Traités', ko: 'Rejetés' }, en: { files: 'Files uploaded', ok: 'Processed', ko: 'Rejected' }, ar: { files: 'الملفات المودعة', ok: 'المعالَجة', ko: 'المرفوضة' } };
  function tl(k) { return (TL[lang] || TL.fr)[k]; }
  var CHK = '<svg viewBox="0 0 24 24"><path d="m5 12.5 4.5 4.5L19 7.5"/></svg>', XXX = '<svg viewBox="0 0 24 24"><path d="m7 7 10 10M17 7 7 17"/></svg>';
  var ICONS = { bank: '<path d="M3 9.5 12 4l9 5.5"/><path d="M5 10v8M9.5 10v8M14.5 10v8M19 10v8M3 20.5h18"/>', ok: '<circle cx="12" cy="12" r="9"/><path d="m8 12.5 3 3 5-6"/>', ko: '<circle cx="12" cy="12" r="9"/><path d="m9 9 6 6M15 9l-6 6"/>',
    file: '<path d="M7 3h7l4 4v14H7z"/><path d="M14 3v4h4M9.5 12h5M9.5 16h5"/>', clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>', trend: '<path d="M4 17l5-5 4 4 7-8"/><path d="M15 8h5v5"/>', cal: '<rect x="4" y="5" width="16" height="15" rx="2"/><path d="M4 10h16M9 3v4M15 3v4"/>', up: '<path d="M12 16V5M7.5 9.5 12 5l4.5 4.5M5 19h14"/>' };
  function buildSpark(wrap, canvas) {
    var vals; try { vals = JSON.parse(canvas.getAttribute('data-values') || '[]'); } catch (e) { vals = []; }
    if (!vals || !vals.length) vals = [0, 0, 0, 0, 0, 0, 0]; if (vals.length === 1) vals = [vals[0], vals[0]];
    var W = 600, H = 190, PX = 36, PT = 40, PB = 34, n = vals.length, mx = Math.max.apply(null, vals) || 1, gh = H - PT - PB, stp = (W - PX * 2) / (n - 1);
    var P = vals.map(function (v, i) { return [PX + i * stp, PT + gh - (v / mx) * gh]; });
    var d = 'M' + P[0][0] + ' ' + P[0][1];
    for (var i = 1; i < n; i++) { var xc = (P[i - 1][0] + P[i][0]) / 2; d += 'C' + xc + ' ' + P[i - 1][1] + ' ' + xc + ' ' + P[i][1] + ' ' + P[i][0] + ' ' + P[i][1]; }
    var days = ((window.ADM_I18N && window.ADM_I18N.sparkDays) || 'J-6,J-5,J-4,J-3,J-2,J-1,Auj').split(',');
    /* userSpaceOnUse : un dégradé « objectBoundingBox » sur une ligne parfaitement plate (0 dépôt) est invalide et le trait disparaît */
    var g = '<svg class="sx-spark" viewBox="0 0 ' + W + ' ' + H + '" role="img" aria-label="' + vals.join(', ') + '"><defs>' +
      '<linearGradient id="sxAr" gradientUnits="userSpaceOnUse" x1="0" y1="' + PT + '" x2="0" y2="' + (PT + gh) + '"><stop offset="0" style="stop-color:#f3dc86;stop-opacity:.4"/><stop offset="1" style="stop-color:#f3dc86;stop-opacity:0"/></linearGradient>' +
      '<linearGradient id="sxLn" gradientUnits="userSpaceOnUse" x1="' + PX + '" y1="0" x2="' + (W - PX) + '" y2="0"><stop offset="0" style="stop-color:#8fc3ff"/><stop offset="1" style="stop-color:#f3dc86"/></linearGradient></defs>';
    for (var k = 0; k < 3; k++) { var y = PT + gh * k / 2; g += '<line class="gr" x1="' + PX + '" x2="' + (W - PX) + '" y1="' + y + '" y2="' + y + '"/>'; }
    g += '<path class="ar" d="' + d + 'L' + P[n - 1][0] + ' ' + (PT + gh) + 'L' + P[0][0] + ' ' + (PT + gh) + 'Z"/><path class="ln" pathLength="1" d="' + d + '"/>';
    P.forEach(function (p, i) {
      g += '<circle class="pt" style="--i:' + i + '" cx="' + p[0] + '" cy="' + p[1] + '" r="5.2"/>';
      if (vals[i] > 0) g += '<text class="tx vl" x="' + p[0] + '" y="' + Math.max(14, p[1] - 12) + '">' + String(vals[i]).replace(/\B(?=(\d{3})+(?!\d))/g, '\u202f') + '</text>';
      g += '<text class="tx" x="' + p[0] + '" y="' + (H - 10) + '">' + (days[i] || '') + '</text>';
    });
    wrap.insertAdjacentHTML('beforeend', g + '</svg>'); wrap.classList.add('sx-has-svg'); return $('.sx-spark', wrap);
  }
  function unclip(el) {   /* un ancêtre overflow:hidden/auto casse position:sticky */
    var v = 'visible'; try { if (CSS.supports('overflow', 'clip')) v = 'clip'; } catch (e) {}
    for (var p = el.parentElement; p && p !== D.body && p !== R; p = p.parentElement) { var cs = getComputedStyle(p); if (/(hidden|auto|scroll)/.test(cs.overflowX + cs.overflowY)) p.style.setProperty('overflow', v, 'important'); }
  }
  safe('stats', function () {
    var sec = $('#stats-section'); if (!sec || sec.__sx) return;
    var stage = $('.stats-stage', sec), row = $('.hero-micro-row', sec), cons = $('.console-panel', sec), cw = $('.stats-console-wrap', sec);
    if (!stage || !row || !cons) return;
    var isl = $$('.island', row), labs = $$('.section-label', cons), spk = $('.sparkline-canvas-wrap', cons), cv = $('#sparkCanvas', cons),
      stats = $$('.stat-card', cons), ftT = $('.ft-ttl', cons), fts = $$('.ft-card', cons),
      chips = cw ? $$('.console-chip', cw) : [], live = $('.console-live', cons), ctitle = $('.console-title', cons);
    function tx(el) { return el ? (el.textContent || '').replace(/\s+/g, ' ').replace(/Activitié/g, 'Activité').trim() : ''; }
    var root = D.createElement('div'); root.className = 'sx';
    root.innerHTML = '<div class="sx-pin"><div class="sx-bgword" aria-hidden="true">' + ({ fr: 'Statistiques', en: 'Statistics', ar: 'الإحصاءات' }[lang] || 'Statistiques') + '</div>' +
      '<div class="sx-viewport" tabindex="0" role="region" aria-roledescription="carousel" aria-label="' + t('stats') + '"><div class="sx-track"></div></div>' +
      '<div class="sx-bar"><button type="button" class="sx-btn sx-prev" aria-label="' + t('prev') + '"><svg viewBox="0 0 24 24"><path d="m15 5-7 7 7 7"/></svg></button>' +
      '<div class="sx-mid"><div class="sx-rail"><i class="sx-thumb"></i></div><div class="sx-grp"></div></div><div class="sx-count" aria-live="polite"></div>' +
      '<button type="button" class="sx-btn sx-next" aria-label="' + t('next') + '"><svg viewBox="0 0 24 24"><path d="m9 5 7 7-7 7"/></svg></button></div></div>';
    var track = $('.sx-track', root), cards = [];
    function mk(kicker, cls, nodes, ico, extra) {
      nodes = nodes.filter(Boolean); if (!nodes.length) return null;
      var c = D.createElement('article'); c.className = 'sx-card ' + (cls || ''); c.setAttribute('role', 'group'); c.setAttribute('aria-roledescription', 'slide'); c.setAttribute('data-g', kicker || '');
      c.innerHTML = '<div class="sx-k"><span class="sx-kt"></span><i class="sx-idx" aria-hidden="true"></i></div><div class="sx-body"></div>';
      $('.sx-kt', c).textContent = kicker || ''; var b = $('.sx-body', c);
      if (ico) b.insertAdjacentHTML('beforeend', '<span class="sx-ico"><svg viewBox="0 0 24 24">' + ICONS[ico] + '</svg></span>');
      nodes.forEach(function (n) { b.appendChild(n); });
      if (extra) { var e = D.createElement('span'); e.className = 'sx-tag'; e.textContent = extra; b.appendChild(e); }
      track.appendChild(c); cards.push(c); return c;
    }
    function lab(i) { return isl[i] ? tx($('.hero-micro-l', isl[i])) : ''; }
    function piece(i, q) { return isl[i] ? $(q, isl[i]) : null; }
    var l0 = lab(0), l1 = lab(1), l2 = lab(2);
    function duo(ms) {
      var okN = ms && $('.ok .count-up', ms), koN = ms && $('.ko .count-up', ms), d = D.createElement('div'); d.className = 'sx-duo';
      d.innerHTML = '<div class="sx-pill ok"><span class="ic">' + CHK + '</span><span class="t"><b></b><small></small></span></div><div class="sx-pill ko"><span class="ic">' + XXX + '</span><span class="t"><b></b><small></small></span></div>';
      var bs = $$('b', d), sm2 = $$('small', d); if (okN) bs[0].appendChild(okN); else bs[0].textContent = '0'; if (koN) bs[1].appendChild(koN); else bs[1].textContent = '0';
      sm2[0].textContent = tl('ok'); sm2[1].textContent = tl('ko'); return d;
    }
    function lbl(txt) { var e = D.createElement('div'); e.className = 'sx-lbl'; e.textContent = txt; return e; }
    mk(l0, '', [piece(0, '.hero-micro-n'), duo(piece(0, '.hero-micro-s'))]);
    /* carte 2 : titre « Global », donut maison + pourcentage, libellé « Taux traité » */
    var rp = piece(1, '.ring-pct'), rs = piece(1, '.ring-svg'), dnEl = null;
    if (rp) {
      var dn = D.createElement('div'); dn.className = 'sx-donut';
      var tk = ''; dn.innerHTML = '<svg viewBox="0 0 120 120"><defs><linearGradient id="sxDn" gradientUnits="userSpaceOnUse" x1="10" y1="10" x2="110" y2="110"><stop offset="0" stop-color="#8fc3ff"/><stop offset=".55" stop-color="#f3dc86"/><stop offset="1" stop-color="#fff3c4"/></linearGradient></defs><circle class="tk" cx="60" cy="60" r="57"/><circle class="tr" cx="60" cy="60" r="46"/><circle class="arc" cx="60" cy="60" r="46" pathLength="100" transform="rotate(-90 60 60)"/></svg><div class="sx-pct"><div><span class="pv">0.0</span><small>%</small></div></div>';
      var hold = D.createElement('div'); hold.className = 'sx-hidden'; hold.appendChild(rp); if (rs) hold.appendChild(rs);
      function updDn() { var v = parseFloat(String(rp.textContent || '0').replace(',', '.')) || 0; $('.pv', dn).textContent = v.toFixed(1); dn.style.setProperty('--v', clamp(v, 0, 100).toFixed(1)); }
      updDn(); try { new MutationObserver(updDn).observe(rp, { childList: true, characterData: true, subtree: true }); } catch (e) {}
      mk(l2, '', [dn, lbl(l1), piece(1, '.hero-micro-s'), hold]); dnEl = dn;
    }
    var actT = tx(labs[0]), monT = tx(labs[1]), ic = ['bank', 'ok', 'ko'];
    if (spk && cv) mk(actT, 'sx-w', [spk]);
    stats.forEach(function (st, i) { mk(st.getAttribute('data-k') || monT, '', [st], st.getAttribute('data-ico') || ic[i] || 'ok'); });
    mk(l2, '', [piece(2, '.hero-micro-n'), lbl(tl('files')), duo(piece(2, '.hero-micro-s'))]);   /* cumul depuis 2022 */
    var ftk = tx(ftT); fts.forEach(function (f) { mk(ftk, '', [f]); });
    var ch = D.createElement('div'); ch.className = 'sx-chips'; chips.forEach(function (c) { ch.appendChild(c); });
    mk(tx(ctitle), 'sx-m', [live, chips.length ? ch : null]);
    var N = cards.length; if (!N) return; sec.__sx = 1;
    cards.forEach(function (c, i) { $('.sx-idx', c).textContent = pad(i + 1) + ' / ' + pad(N); c.setAttribute('aria-label', (i + 1) + ' / ' + N); });
    stage.insertBefore(root, row);
    /* masquage inline !important : gagne contre n'importe quelle règle de feuille de style */
    [row, cw, cons].forEach(function (e) { if (!e) return; function hide() { e.style.setProperty('display', 'none', 'important'); } hide(); try { new MutationObserver(function () { if (e.style.display !== 'none') hide(); }).observe(e, { attributes: true, attributeFilter: ['style', 'class'] }); } catch (x) {} });
    function strip() { sec.classList.remove('bm-pin', 'bm-hole-on'); }
    strip(); try { new MutationObserver(function () { if (sec.classList.contains('bm-pin') || sec.classList.contains('bm-hole-on')) strip(); }).observe(sec, { attributes: true, attributeFilter: ['class'] }); } catch (e) {}
    unclip(root);

    var vp = $('.sx-viewport', root), pin = $('.sx-pin', root), prev = $('.sx-prev', root), next = $('.sx-next', root), rail = $('.sx-rail', root), thumb = $('.sx-thumb', root), cnt = $('.sx-count', root), grp = $('.sx-grp', root);
    root.style.setProperty('--n', N); thumb.style.setProperty('--n', N); rail.style.setProperty('--n', N); thumb.style.setProperty('--dir', rtl ? -1 : 1);
    var ticks = []; for (var i = 0; i < N; i++) (function (i) { var tk = D.createElement('button'); tk.type = 'button'; tk.className = 'sx-tick'; tk.setAttribute('aria-label', (i + 1) + ' / ' + N); tk.onclick = function (e) { e.stopPropagation(); go(i); }; rail.insertBefore(tk, thumb); ticks.push(tk); })(i);
    var spark = null, c4 = null; safe('spark', function () { if (spk && cv) { spark = buildSpark(spk, cv); c4 = spk.closest('.sx-card'); } });

    var mode = '', cx = [], avg = 330, W = 0, vh = 0, f = 0, tgt = 0, cur = -1, raf = 0, anim = 0, fail = 0;
    function measure() { W = vp.clientWidth || 800; vh = window.innerHeight || 800; cx = cards.map(function (c) { return c.offsetLeft + c.offsetWidth / 2; }); avg = N > 1 ? Math.abs(cx[N - 1] - cx[0]) / (N - 1) : 330; }
    function stepPx() { return Math.max(240, Math.round(vh * .38)); }
    function render(ff) {
      f = clamp(ff, 0, N - 1); var i0 = Math.floor(f), i1 = Math.min(N - 1, i0 + 1), tt = f - i0, c = cx[i0] + (cx[i1] - cx[i0]) * tt;
      track.style.transform = 'translate3d(' + (W / 2 - c).toFixed(1) + 'px,0,0)';
      cards.forEach(function (el, i) { var d = (cx[i] - c) / avg; el.style.setProperty('--d', d.toFixed(3)); el.style.setProperty('--a', Math.min(1.5, Math.abs(d)).toFixed(3)); });
      var best = Math.round(f); thumb.style.setProperty('--f', f.toFixed(3)); root.style.setProperty('--sx-p', (N > 1 ? f / (N - 1) : 0).toFixed(3));
      if (best !== cur) {
        cur = best; cards.forEach(function (el, i) { el.classList.toggle('on', i === best); }); ticks.forEach(function (tk, i) { tk.setAttribute('aria-current', String(i === best)); });
        cnt.innerHTML = '<b>' + pad(best + 1) + '</b> / ' + pad(N); grp.textContent = cards[best].getAttribute('data-g') || ''; prev.disabled = best === 0; next.disabled = best === N - 1;
      }
      if (c4 && spark) { var a4 = parseFloat(c4.style.getPropertyValue('--a')); if (a4 < .9) spark.classList.add('drawn'); else if (a4 > 1.45) spark.classList.remove('drawn'); }
      if (dnEl) { var cd = dnEl.closest('.sx-card'), ad = parseFloat(cd.style.getPropertyValue('--a')); if (ad < .9) dnEl.classList.add('drawn'); else if (ad > 1.45) dnEl.classList.remove('drawn'); }
    }
    function pinProgress() { var r = root.getBoundingClientRect(), span = Math.max(1, root.offsetHeight - vh); return { p: clamp(-r.top / span, 0, 1), span: span, top: r.top + (window.pageYOffset || R.scrollTop || 0) }; }
    function frame() {
      raf = 0;
      if (mode === 'pin') {
        var q = pinProgress(); render(q.p * (N - 1));
        if (q.p > .04 && q.p < .96) { if (Math.abs(pin.getBoundingClientRect().top) > 6) { if (++fail > 8) setMode('free'); } else fail = 0; }
      }
    }
    function sched() { if (!raf) raf = requestAnimationFrame(frame); }
    function animTo(i) {
      tgt = clamp(i, 0, N - 1); if (anim) return;
      if (R.classList.contains('fx-off')) { render(tgt); return; }
      (function stepf() { var d = tgt - f; if (Math.abs(d) < .003) { anim = 0; render(tgt); return; } render(f + d * .16); anim = requestAnimationFrame(stepf); })();
    }
    function go(i) {
      i = clamp(i, 0, N - 1);
      if (mode === 'pin') { var q = pinProgress(); window.scrollTo({ top: q.top + (N > 1 ? i / (N - 1) : 0) * q.span, behavior: R.classList.contains('fx-off') ? 'auto' : 'smooth' }); }
      else animTo(i);
    }
    function setMode(m) {
      if (m === 'pin' && !(window.CSS && CSS.supports && CSS.supports('position', 'sticky'))) m = 'free';
      mode = m; root.classList.toggle('nat', m === 'free'); fail = 0;
      kick();
      if (m === 'pin') { root.style.height = (vh + (N - 1) * stepPx()) + 'px'; sched(); }
      else { root.style.height = ''; cancelAnimationFrame(anim); anim = 0; render(f); }
    }
    function want() { return R.classList.contains('fx-off') ? 'free' : 'pin'; }
    prev.onclick = function () { go(cur - 1); }; next.onclick = function () { go(cur + 1); };
    cards.forEach(function (c, i) { c.addEventListener('click', function () { if (vp.__nc) return; if (i !== cur) go(i); }); });
    window.addEventListener('scroll', sched, { passive: true });
    window.addEventListener('resize', deb(function () { measure(); setMode(want()); }, 160), { passive: true });
    root.addEventListener('keydown', function (e) { var sg = rtl ? -1 : 1, k = e.key; if (!root.contains(D.activeElement)) return; if (k === 'ArrowRight') { go(cur + sg); e.preventDefault(); } else if (k === 'ArrowLeft') { go(cur - sg); e.preventDefault(); } else if (k === 'Home') { go(0); e.preventDefault(); } else if (k === 'End') { go(N - 1); e.preventDefault(); } });
    window.addEventListener('ba:fx', function () { var m = want(); if (m !== mode) setMode(m); if (m === 'free' && spark) spark.classList.add('drawn'); });
    /* barre cliquable / glissable */
    var rd = false;
    function railTo(x, snap) {
      var r = rail.getBoundingClientRect(), pp = clamp((x - r.left) / Math.max(1, r.width), 0, 1); if (rtl) pp = 1 - pp;
      if (mode === 'pin') { var q = pinProgress(); window.scrollTo({ top: q.top + pp * q.span, behavior: 'auto' }); } else { cancelAnimationFrame(anim); anim = 0; render(pp * (N - 1)); if (snap) animTo(Math.round(f)); }
    }
    rail.addEventListener('pointerdown', function (e) { if (e.target.closest && e.target.closest('.sx-tick')) return; rd = true; try { rail.setPointerCapture(e.pointerId); } catch (_) {} railTo(e.clientX, false); });
    rail.addEventListener('pointermove', function (e) { if (rd) railTo(e.clientX, false); });
    function endRd(e) { if (!rd) return; rd = false; if (mode === 'free') animTo(Math.round(f)); }
    rail.addEventListener('pointerup', endRd); rail.addEventListener('pointercancel', endRd);
    /* glisser les cartes (mode libre : souris + tactile) */
    var dr = null;
    vp.addEventListener('pointerdown', function (e) { if (mode !== 'free' || e.button > 0 || (e.target.closest && e.target.closest('a,button,input,[role=button]'))) return; dr = { x: e.clientX, f0: f, m: false }; cancelAnimationFrame(anim); anim = 0; });
    window.addEventListener('pointermove', function (e) { if (!dr) return; var dx = e.clientX - dr.x; if (!dr.m && Math.abs(dx) > 6) { dr.m = true; root.classList.add('is-drag'); } if (dr.m) render(dr.f0 - (rtl ? -dx : dx) / avg); }, { passive: true });
    window.addEventListener('pointerup', function () { if (!dr) return; var m = dr.m; dr = null; root.classList.remove('is-drag'); if (m) { vp.__nc = 1; setTimeout(function () { vp.__nc = 0; }, 0); animTo(Math.round(f)); } });
    /* molette horizontale / geste trackpad en mode libre */
    vp.addEventListener('wheel', function (e) { if (mode !== 'free' || Math.abs(e.deltaX) <= Math.abs(e.deltaY)) return; e.preventDefault(); animTo(Math.round(f) + (e.deltaX > 0 ? 1 : -1)); }, { passive: false });
    measure(); render(0); setMode(want());
    function remeasure() { measure(); setMode(want()); if (mode === 'free') render(f); }
    window.addEventListener('load', function () { setTimeout(remeasure, 300); setTimeout(remeasure, 1800); });
    try { new ResizeObserver(function () { if (vp.clientWidth !== W) remeasure(); }).observe(vp); } catch (e) {}
    if (R.classList.contains('fx-off')) { if (spark) spark.classList.add('drawn'); if (dnEl) dnEl.classList.add('drawn'); }
  });

  /* ═══ E. PARCOURS : grille premium à 4 cartes + 4 démos animées ═══ */
  var TD = {
    fr: { t1: 'Contrôle d’accès', r1: ['Identifiants', 'Captcha', 'Session unique'], s1: ['Initialisation', 'Identifiants bancaires', 'Captcha', 'Session unique', 'Accès accordé'], ok1: 'Accès accordé',
      tabs: ['Canevas vierge', 'Déjà téléversé'], pa: 'Opérations › Downloads', pb: 'Historique › Fichiers téléversés', sec: ['Supervision', 'Extérieur'],
      cap: ['Menu Opérations › Downloads', 'Choisir le secteur', 'Télécharger le canevas vierge', 'À remplir, puis à téléverser (étape 03)', 'Historique › Fichiers téléversés', 'Cliquer la pastille du rapport', 'Rapport + PDF résumé et rejet', 'Téléchargement du PDF de rejet'],
      toastA: 'Canevas_01.xlsx téléchargé', toastB: 'Rejet.pdf téléchargé',
      t3: 'Dépôt sécurisé', drop: 'Déposer le fichier', r3: ['Format .xlsx / .xml / .pdf', 'Conformité du canevas', 'Reçu et horodaté'], s3: ['En attente du fichier', 'Fichier déposé', 'Contrôle du format', 'Contrôle de conformité', 'Dépôt accepté'], ok3: 'Dépôt accepté',
      st: ['En validation', 'Validée', 'Rejetée'], mail: 'E-mail de décision envoyé', s4: ['Dépôts reçus', 'Rapport validé', 'Rapport rejeté + PDF d’anomalie', 'E-mail de décision envoyé', 'Historique consultable'], ok4: 'Historique consultable' },
    en: { t1: 'Access control', r1: ['Credentials', 'Captcha', 'Single session'], s1: ['Initialising', 'Bank credentials', 'Captcha', 'Single session', 'Access granted'], ok1: 'Access granted',
      tabs: ['Blank template', 'Already uploaded'], pa: 'Operations › Downloads', pb: 'History › Uploaded files', sec: ['Supervision', 'External'],
      cap: ['Operations › Downloads menu', 'Pick the sector', 'Download the blank template', 'Fill it in, then upload (step 03)', 'History › Uploaded files', 'Click the report pill', 'Report + summary and rejection PDFs', 'Downloading the rejection PDF'],
      toastA: 'Template_01.xlsx downloaded', toastB: 'Rejection.pdf downloaded',
      t3: 'Secure upload', drop: 'Drop the file', r3: ['Format .xlsx / .xml / .pdf', 'Template compliance', 'Received and timestamped'], s3: ['Waiting for the file', 'File dropped', 'Format check', 'Compliance check', 'Upload accepted'], ok3: 'Upload accepted',
      st: ['Under review', 'Validated', 'Rejected'], mail: 'Decision email sent', s4: ['Uploads received', 'Report validated', 'Report rejected + anomaly PDF', 'Decision email sent', 'History available'], ok4: 'History available' },
    ar: { t1: 'مراقبة الدخول', r1: ['المعرّف', 'التحقق', 'جلسة واحدة'], s1: ['تهيئة', 'بيانات اعتماد البنك', 'التحقق', 'جلسة واحدة', 'تم منح الدخول'], ok1: 'تم منح الدخول',
      tabs: ['نموذج فارغ', 'مُودَع سابقًا'], pa: 'العمليات › التنزيلات', pb: 'السجل › الملفات المودعة', sec: ['الإشراف', 'الخارج'],
      cap: ['قائمة العمليات › التنزيلات', 'اختيار القطاع', 'تنزيل النموذج الفارغ', 'يُملأ ثم يُودَع (المرحلة 03)', 'السجل › الملفات المودعة', 'انقر على شارة التقرير', 'التقرير + ملفا الملخص والرفض', 'تنزيل ملف الرفض'],
      toastA: 'تم تنزيل النموذج', toastB: 'تم تنزيل ملف الرفض',
      t3: 'إيداع آمن', drop: 'أفلت الملف', r3: ['الصيغة xlsx / xml / pdf', 'مطابقة النموذج', 'تم الاستلام والتأريخ'], s3: ['بانتظار الملف', 'تم إيداع الملف', 'فحص الصيغة', 'فحص المطابقة', 'تم قبول الإيداع'], ok3: 'تم قبول الإيداع',
      st: ['قيد المصادقة', 'مقبولة', 'مرفوضة'], mail: 'تم إرسال بريد القرار', s4: ['استلام الإيداعات', 'تقرير مقبول', 'تقرير مرفوض + ملف الملاحظات', 'إرسال بريد القرار', 'السجل متاح'], ok4: 'السجل متاح' }
  };
  function td(k) { return (TD[lang] || TD.fr)[k]; }
  function player(el, o) {
    var N = o.N, step = 0, timer = 0, playing = true, ended = false, vis = true, dots = [], pp = $('.pd-pp', el), stw = $('.pd-st', el), cp = $('.pd-cp', el);
    var IP = '<svg viewBox="0 0 24 24"><path d="M7 5h4v14H7zM13 5h4v14h-4z"/></svg>', IL = '<svg viewBox="0 0 24 24"><path d="M7 4.5v15l12-7.5z"/></svg>';
    function off() { return !o.keep && R.classList.contains('fx-off'); }
    function show(i) { step = i; o.show(i); cp.textContent = o.cap[i]; dots.forEach(function (b, k) { b.setAttribute('aria-current', String(k === i)); }); }
    function arm() { clearTimeout(timer); if (!playing || !vis || off() || D.hidden) return; timer = setTimeout(function () { if (o.once && step >= N - 1) { playing = false; ended = true; sync(); return; } show((step + 1) % N); arm(); }, Math.round(o.dur[step] * 1.8)); }
    function sync() { pp.innerHTML = playing && !off() ? IP : IL; pp.setAttribute('aria-pressed', String(playing)); }
    for (var i = 0; i < N; i++) (function (i) { var b = D.createElement('button'); b.type = 'button'; b.setAttribute('aria-label', o.cap[i]); b.onclick = function () { show(i); if (o.once && i < N - 1) { playing = true; ended = false; sync(); } arm(); }; stw.appendChild(b); dots.push(b); })(i);
    pp.onclick = function () { if (ended) { ended = false; playing = true; show(0); sync(); arm(); return; } playing = !playing; sync(); arm(); };
    try { new IntersectionObserver(function (en) { vis = en[0].isIntersecting; arm(); }, { threshold: .2 }).observe(el); } catch (e) {}
    D.addEventListener('visibilitychange', arm);
    window.addEventListener('ba:fx', function () { if (off()) { clearTimeout(timer); show(o.final); } else { show(0); arm(); } sync(); });
    el.__show = function (i) { show(i); if (o.once) { playing = true; ended = false; sync(); } arm(); };
    if (off()) show(o.final); else show(0); sync(); arm();
  }
  var CTL = '<div class="pd-ctl"><button type="button" class="pd-pp"></button><span class="pd-st"></span><span class="pd-cp" aria-live="polite"></span></div>';
  var DLI = '<svg viewBox="0 0 24 24"><path d="M12 4v11M7.5 11 12 15.5 16.5 11M5 20h14"/></svg>';
  var SHL = '<svg viewBox="0 0 24 24"><path d="M12 3l8 3v6c0 4.4-3.2 7.6-8 9-4.8-1.4-8-4.6-8-9V6z"/><path d="m8.6 12.2 2.5 2.5 4.5-5"/></svg>';
  function checklist(el, lis, PG) {
    return function (i) { el.setAttribute('data-step', i); el.style.setProperty('--pg', PG[i]); lis.forEach(function (li, k) { li.classList.remove('run'); li.classList.toggle('ok', i === 4 || k < i - 1); }); if (i >= 1 && i <= 3) lis[i - 1].classList.add('run'); };
  }
  function demo1(host) {
    var el = D.createElement('div'); el.className = 'pd pd1'; el.setAttribute('data-step', '0'); el.setAttribute('role', 'group'); el.setAttribute('aria-label', td('t1'));
    el.innerHTML = '<div class="pd-top"><span class="pd-seal">' + SHL + '</span><span class="pd-ttl"></span></div><ul class="pd-list"><li><i class="pd-ck"></i><span></span></li><li><i class="pd-ck"></i><span></span></li><li><i class="pd-ck"></i><span></span></li></ul><div class="pd-meter"><i></i></div><div class="pd-ok"></div>' + CTL;
    $('.pd-ttl', el).textContent = td('t1'); $('.pd-ok', el).textContent = td('ok1');
    var lis = $$('.pd-list li', el); lis.forEach(function (li, i) { li.lastChild.textContent = td('r1')[i]; });
    host.appendChild(el); player(el, { N: 5, dur: [1300, 1700, 1700, 1700, 3200], final: 4, cap: td('s1'), show: checklist(el, lis, [0, .2, .45, .72, 1]) });
  }
  function demo2(host) {
    var el = D.createElement('div'); el.className = 'pd pd2'; el.setAttribute('data-sc', 'a'); el.setAttribute('data-step', '0'); el.setAttribute('role', 'group'); el.setAttribute('aria-label', td('tabs').join(' / '));
    var cal = ['1', '2', '3', '4', '5', '6', '7'].map(function (d, i) { return i === 1 ? '<span class="p2-pill pa">XLSX</span>' : i === 3 ? '<span class="p2-pill">XML</span>' : i === 5 ? '<span class="p2-pill">PDF</span>' : '<span>' + d + '</span>'; }).join('');
    el.innerHTML = '<div class="p2-tabs" role="tablist"><button type="button" role="tab" data-sc="a"></button><button type="button" role="tab" data-sc="b"></button></div>' +
      '<div class="p2-screen"><div class="p2-a"><span class="p2-path"></span><div class="p2-sectors"><span class="p2-sec s1"></span><span class="p2-sec s2"></span></div>' +
      '<ul class="p2-files"><li><span>Canevas_01.xlsx</span><i class="p2-dl">' + DLI + '</i></li><li><span>Canevas_02.xlsx</span><i class="p2-dl">' + DLI + '</i></li><li><span>Canevas_03.xml</span><i class="p2-dl">' + DLI + '</i></li></ul></div>' +
      '<div class="p2-b"><span class="p2-path"></span><div class="p2-cal">' + cal + '</div><div class="p2-pop"><div class="p2-row"><span>Rapport.xlsx</span><i class="p2-dl">' + DLI + '</i></div><div class="p2-row"><span>Résumé.pdf</span><i class="p2-dl">' + DLI + '</i></div><div class="p2-row"><span>Rejet.pdf</span><i class="p2-dl">' + DLI + '</i></div></div></div><div class="p2-toast"></div></div>' + CTL;
    var tb = $$('.p2-tabs button', el); tb[0].textContent = td('tabs')[0]; tb[1].textContent = td('tabs')[1];
    $$('.p2-path', el)[0].textContent = td('pa'); $$('.p2-path', el)[1].textContent = td('pb'); $('.s1', el).textContent = td('sec')[0]; $('.s2', el).textContent = td('sec')[1];
    host.appendChild(el); var toast = $('.p2-toast', el);
    player(el, { N: 8, dur: [1500, 1500, 1700, 2300, 1500, 1500, 1800, 2400], final: 7, cap: td('cap'), show: function (i) {
      var sc = i < 4 ? 'a' : 'b'; el.setAttribute('data-sc', sc); el.setAttribute('data-step', i % 4); toast.textContent = sc === 'a' ? td('toastA') : td('toastB');
      tb.forEach(function (b) { b.setAttribute('aria-selected', String(b.getAttribute('data-sc') === sc)); }); } });
    tb.forEach(function (b) { b.onclick = function () { el.__show(b.getAttribute('data-sc') === 'a' ? 0 : 4); }; });
  }
  function demo3(host) {
    var el = D.createElement('div'); el.className = 'pd pd3'; el.setAttribute('data-step', '0'); el.setAttribute('role', 'group'); el.setAttribute('aria-label', td('t3'));
    el.innerHTML = '<div class="pd-top"><span class="pd-seal"><svg viewBox="0 0 24 24"><path d="M12 16V5M7.5 9.5 12 5l4.5 4.5M5 19h14"/></svg></span><span class="pd-ttl"></span></div>' +
      '<div class="p3-drop"><span class="p3-hint"></span><span class="p3-file">rapport_2026.xlsx</span></div>' +
      '<ul class="pd-list"><li><i class="pd-ck"></i><span></span></li><li><i class="pd-ck"></i><span></span></li><li><i class="pd-ck"></i><span></span></li></ul><div class="pd-meter"><i></i></div><div class="pd-ok"></div>' + CTL;
    $('.pd-ttl', el).textContent = td('t3'); $('.p3-hint', el).textContent = td('drop'); $('.pd-ok', el).textContent = td('ok3');
    var lis = $$('.pd-list li', el); lis.forEach(function (li, i) { li.lastChild.textContent = td('r3')[i]; });
    host.appendChild(el); player(el, { N: 5, dur: [1300, 1500, 1600, 1600, 3000], final: 4, cap: td('s3'), show: checklist(el, lis, [0, .25, .5, .78, 1]) });
  }
  function demo4(host) {
    var el = D.createElement('div'); el.className = 'pd pd4'; el.setAttribute('data-step', '0'); el.setAttribute('role', 'group'); el.setAttribute('aria-label', td('t1'));
    var st = td('st');
    el.innerHTML = '<div class="p4-rows"><div class="p4-row p4-r1"><span>rapport_01.xlsx</span><span class="p4-st"><i class="a">' + st[0] + '</i><i class="b">' + st[1] + '</i></span></div>' +
      '<div class="p4-row p4-r2"><span>declaration_02.xml</span><span class="p4-pdf">PDF</span><span class="p4-st"><i class="a">' + st[0] + '</i><i class="b">' + st[2] + '</i></span></div></div>' +
      '<div class="p4-mail"><svg viewBox="0 0 24 24"><rect x="3" y="5" width="18" height="14" rx="3"/><path d="m4 7 8 6 8-6"/></svg><span></span></div><div class="pd-ok"></div>' + CTL;
    $('.p4-mail span', el).textContent = td('mail'); $('.pd-ok', el).textContent = td('ok4');
    host.appendChild(el); player(el, { N: 5, dur: [1300, 1600, 1700, 1700, 3000], final: 4, cap: td('s4'), show: function (i) { el.setAttribute('data-step', i); } });
  }
  safe('journey', function () {
    var sec = $('#process-section'); if (!sec || sec.__pj) return;
    function steps() {
      var out = [], nums = $$('.process-step-num', sec);
      ['01', '02', '03', '04'].forEach(function (n) {
        for (var i = 0; i < nums.length; i++) if (nums[i].textContent.trim() === n) {
          var s = nums[i].closest('.process-step') || nums[i].parentNode, tt = $('.process-step-t', s) || $('h3', s), dd = $('.process-step-d', s);
          out.push({ n: n, t: tt ? tt.textContent.trim() : '', d: dd ? dd.textContent.trim() : '' }); return;
        }
      });
      return out;
    }
    function build() {
      if (sec.__pj) return true; var st = steps(); if (st.length < 4) return false; sec.__pj = 1;
      var host = $('.process-steps', sec), pj = D.createElement('div'); pj.className = 'pj'; pj.setAttribute('role', 'list');
      st.forEach(function (x) {
        var c = D.createElement('article'); c.className = 'pj-card'; c.setAttribute('role', 'listitem'); c.setAttribute('data-n', x.n);
        c.innerHTML = '<div class="pj-head"><span class="pj-num"></span><i class="pj-line"></i></div><h3 class="pj-t"></h3><p class="pj-d"></p><div class="pj-demo"></div>';
        $('.pj-num', c).textContent = x.n; $('.pj-t', c).textContent = x.t; $('.pj-d', c).textContent = x.d; pj.appendChild(c);
      });
      var wrap = D.createElement('div'), pinEl = D.createElement('div'); wrap.className = 'pj-wrap'; pinEl.className = 'pj-pin'; pinEl.appendChild(pj); wrap.appendChild(pinEl);
      if (host && host.parentNode) host.parentNode.insertBefore(wrap, host.nextSibling); else sec.appendChild(wrap);
      if (host) { host.style.setProperty('display', 'none', 'important'); try { new MutationObserver(function () { if (host.style.display !== 'none') host.style.setProperty('display', 'none', 'important'); }).observe(host, { attributes: true, attributeFilter: ['style', 'class'] }); } catch (e) {} }
      var demos = [demo1, demo2, demo3, demo4], slots = $$('.pj-demo', pj);
      slots.forEach(function (sl, i) { try { demos[i](sl); } catch (e) { try { console.warn('[BA-FX] demo ' + (i + 1), e); } catch (_) {} } });
      /* création des cartes une à une, pilotée par le scroll (épinglage), repli automatique en grille complète */
      var mode2 = '', fail2 = 0, retry2 = 0, raf2 = 0, cardsEl = $$('.pj-card', pj);
      function vhh() { return window.innerHeight || 800; }
      function strip2() { sec.classList.remove('bm-pin', 'bm-hole-on'); }
      strip2(); try { new MutationObserver(function () { if (sec.classList.contains('bm-pin') || sec.classList.contains('bm-hole-on')) strip2(); }).observe(sec, { attributes: true, attributeFilter: ['class'] }); } catch (e) {}
      function setP(m) {
        if (m === 'pin' && !(window.CSS && CSS.supports && CSS.supports('position', 'sticky'))) m = 'nat';
        mode2 = m; wrap.classList.toggle('nat', m === 'nat'); fail2 = 0; var vh = vhh();
        kick();
        if (m === 'pin') { pj.style.setProperty('--ps', '1'); var ps = clamp((vh - 90) / Math.max(1, pj.offsetHeight), .5, 1); pj.style.setProperty('--ps', ps.toFixed(3)); wrap.style.height = ((pinEl.offsetHeight || vh) + Math.round(vh * 4.6)) + 'px'; }
        else { wrap.style.height = ''; pj.style.setProperty('--ps', 1); cardsEl.forEach(function (c) { c.style.setProperty('--r', 1); }); }
        sch();
      }
      function fr2() {
        raf2 = 0; if (mode2 !== 'pin') return;
        var r = wrap.getBoundingClientRect(), span = Math.max(1, wrap.offsetHeight - pinEl.offsetHeight), p = clamp(-r.top / span, 0, 1);
        cardsEl.forEach(function (c, i) { c.style.setProperty('--r', sm(.03 + i * .21, .03 + i * .21 + .2, p).toFixed(3)); });
        if (p > .04 && p < .96) { if (Math.abs(pinEl.getBoundingClientRect().top) > 6) { if (++fail2 > 8) { setP('nat'); if (++retry2 <= 3) setTimeout(function () { if (!R.classList.contains('fx-off')) setP('pin'); }, 2500); } } else fail2 = 0; }
      }
      function sch() { if (!raf2) raf2 = requestAnimationFrame(fr2); }
      function want2() { return R.classList.contains('fx-off') ? 'nat' : 'pin'; }
      window.addEventListener('scroll', sch, { passive: true }); window.addEventListener('resize', deb(function () { setP(want2()); }, 160), { passive: true }); window.addEventListener('ba:fx', function () { setP(want2()); });
      window.addEventListener('load', function () { setTimeout(function () { setP(want2()); }, 400); });
      unclip(wrap); setP(want2());
      return true;
    }
    var tries = 0; (function tick() { if (build()) return; if (++tries < 14) setTimeout(tick, 500); })();
  });

  /* ═══ F. SCROLL : progression + titres fantômes (position mesurée sur le fantôme lui-même) ═══ */
  safe('scroll', function () {
    var bar = D.createElement('i'); bar.className = 'ba-prog'; bar.setAttribute('aria-hidden', 'true'); D.body.appendChild(bar);
    var q = 0, ghosts = [];
    function collect() { ghosts = $$('.bm-ghost'); ghosts.forEach(function (g, i) { if (g.__dir == null) g.__dir = (i % 2) ? 1 : -1; }); }
    function frame() {
      q = 0; var y = window.pageYOffset || R.scrollTop || 0, h = Math.max(1, R.scrollHeight - window.innerHeight), vh = window.innerHeight || 800, vw = window.innerWidth || 1200;
      bar.style.setProperty('--p', clamp(y / h, 0, 1).toFixed(4));
      if (R.classList.contains('fx-off')) { ghosts.forEach(function (g) { g.style.setProperty('--gx', 0); g.style.setProperty('--gf', 0); }); return; }
      if (R.classList.contains('fx-lite')) return;
      ghosts.forEach(function (g) {
        var r = g.getBoundingClientRect(); if (!r.height) return;
        var c = (r.top + r.height / 2) / vh;                          /* 1 = bas d'écran · .5 = centre · 0 = haut */
        var slide = sm(1.05, .6, c);                                   /* glisse depuis le côté jusqu'à 60 % */
        var fill = sm(.62, .5, c) * (1 - sm(.4, .26, c));             /* plein autour du centre, puis redevient creux */
        g.style.setProperty('--gx', (g.__dir * (1 - slide) * Math.min(vw * .55, 620)).toFixed(1));
        g.style.setProperty('--gf', fill.toFixed(3));
      });
    }
    function sched() { if (!q) q = requestAnimationFrame(frame); }
    window.addEventListener('scroll', sched, { passive: true }); window.addEventListener('resize', sched, { passive: true });
    collect(); frame(); setTimeout(function () { collect(); frame(); }, 1500); setTimeout(function () { collect(); frame(); }, 3500);
    window.addEventListener('ba:fx', frame);
  });

  /* ═══ UI. Boutons premium, sélecteur d'apparence (langue, chevron, orbe) ═══ */
  safe('ui', function () {
    var LOCK = '<svg viewBox="0 0 24 24"><path d="M12 2.6 4.6 5.7v5.7c0 4.7 3.1 8.3 7.4 9.9 4.3-1.6 7.4-5.2 7.4-9.9V5.7z"/><rect x="8.6" y="10.8" width="6.8" height="5.4" rx="1.5"/><path d="M10.2 10.8V9.4a1.8 1.8 0 0 1 3.6 0v1.4"/></svg>';
    var ARW = '<svg viewBox="0 0 24 24"><path d="M5 12h13M13 6.5 18.5 12 13 17.5"/></svg>';
    var CMP = '<svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"/><path d="m15.8 8.2-2.1 5.5-5.5 2.1 2.1-5.5z"/></svg>';
    var GLB = '<svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"/><path d="M3 12h18M12 3c2.6 2.4 4 5.6 4 9s-1.4 6.6-4 9c-2.6-2.4-4-5.6-4-9s1.4-6.6 4-9z"/></svg>';
    var CHV = '<svg viewBox="0 0 24 24"><path d="m6 9.5 6 6 6-6"/></svg>';
    function mkIcon(cls, html) { var e = D.createElement('span'); e.className = cls; e.setAttribute('aria-hidden', 'true'); e.innerHTML = html; return e; }
    function dressed(btn, key, icon, first) { if (!btn || btn.__aur) return; btn.__aur = 1; $$('i.fas,i.fa', btn).forEach(function (i) { var p = i.parentNode; if (p !== btn && p.children.length === 1 && p.tagName !== 'A') p.style.display = 'none'; i.style.display = 'none'; }); if (first) btn.insertBefore(icon, btn.firstChild); else btn.appendChild(icon); }
    var apb = $('.ap-btn'); if (apb) apb.removeAttribute('title');
    var btn = $('.ap-btn'); if (!btn || btn.__aur2) return; btn.__aur2 = 1;
    var txt = $('.ap-txt', btn), cv = $('.ap-cv', btn), orb = $('.ap-orb svg', btn);
    if (orb) { orb.setAttribute('viewBox', '0 0 24 24'); ['fill', 'stroke', 'width', 'height'].forEach(function (a) { orb.removeAttribute(a); }); }
    if (cv) cv.innerHTML = CHV;
    if (txt) { var lg = D.createElement('span'); lg.className = 'aur-lg'; lg.innerHTML = GLB + '<b></b>'; lg.lastChild.style.fontWeight = 'normal'; lg.lastChild.textContent = (R.getAttribute('lang') || lang || 'fr').slice(0, 2).toUpperCase(); txt.parentNode.insertBefore(lg, cv || txt.nextSibling); }
  });

  /* ═══ UI2. Sélecteur (thème + langue dans un seul creux), langue active, bouton de connexion ═══ */
  safe('ui2', function () {
    var cur = $('#ap-cur'), lg = $('.ap-btn .aur-lg'), txt = $('.ap-btn .ap-txt');
    if (txt && cur && lg && !$('.aur-row', txt)) { var row = D.createElement('div'); row.className = 'aur-row'; row.appendChild(cur); row.appendChild(lg); txt.appendChild(row); }
    var map = { fr: 'fr', en: 'en', ar: 'ar', 'ع': 'ar' };
    $$('.ap-lang').forEach(function (b) { var c = $('.ap-code', b), k = c ? map[(c.textContent || '').trim().toLowerCase()] : null; if (k === lang) b.classList.add('aur-on'); });
    $$('.nav-cta-pill').forEach(function (b) { var t0 = (b.textContent || '').replace(/\s+/g, ' ').trim(); if (t0) { b.setAttribute('aria-label', t0); b.removeAttribute('title'); } });
  });
  var TJ = {
    fr: { go: 'Voir la démo animée', title: 'Comment fonctionne le jigsaw', close: 'Fermer', tabs: ['Déplacer la pièce', 'Code'], cap: ['Repérez la pièce et son contour', 'La pièce attend dans la zone du bas', 'Saisissez la pièce', 'Faites-la glisser vers le contour', 'Elle se verrouille sur son emplacement', 'Validation automatique', 'Option : basculer sur « Code »', 'Recopiez le code de l’image'] },
    en: { go: 'Watch the animated demo', title: 'How the jigsaw works', close: 'Close', tabs: ['Move the piece', 'Code'], cap: ['Spot the piece and its outline', 'The piece waits in the lower zone', 'Grab the piece', 'Slide it toward the outline', 'It locks into place', 'Automatic validation', 'Option: switch to “Code”', 'Retype the code from the image'] },
    ar: { go: 'شاهد العرض المتحرك', title: 'كيف تعمل القطعة المتحركة', close: 'إغلاق', tabs: ['حرّك القطعة', 'الرمز'], cap: ['حدّد القطعة ومحيطها', 'القطعة بانتظارك في الأسفل', 'أمسك القطعة', 'اسحبها نحو المحيط', 'تستقر في مكانها', 'تحقق تلقائي', 'خيار: التبديل إلى «الرمز»', 'أعد كتابة الرمز من الصورة'] }
  };
  /* ═══ DÉMO DE CONNEXION : boîte de dialogue, titre selon le mode, légende dans la dalle, jamais figée ═══ */
  TJ = {
    fr: { go: 'Voir la démo animée', title: 'Connexion sécurisée', or: 'Au choix : l’une ou l’autre méthode', close: 'Fermer', tabs: ['Déplacer l’image', 'Code'],
      cap: ['Repérez la pièce et son contour', 'La pièce attend en bas', 'Saisissez la pièce', 'Faites-la glisser vers le contour', 'Elle se verrouille sur son emplacement', 'Validation automatique', 'Ou bien : choisissez « Code »', 'Recopiez le code de l’image'] },
    en: { go: 'Watch the animated demo', title: 'Secure sign-in', or: 'Your choice: either method', close: 'Close', tabs: ['Move the image', 'Code'],
      cap: ['Spot the piece and its outline', 'The piece waits below', 'Grab the piece', 'Slide it toward the outline', 'It locks into place', 'Automatic validation', 'Or choose “Code”', 'Retype the code from the image'] },
    ar: { go: 'شاهد العرض المتحرك', title: 'تسجيل دخول آمن', or: 'اختر إحدى الطريقتين', close: 'إغلاق', tabs: ['حرّك الصورة', 'الرمز'],
      cap: ['حدّد القطعة ومحيطها', 'القطعة بانتظارك في الأسفل', 'أمسك القطعة', 'اسحبها نحو المحيط', 'تستقر في مكانها', 'تحقق تلقائي', 'أو اختر «الرمز»', 'أعد كتابة الرمز من الصورة'] }
  };
  safe('jigsaw2', function () {
    var note = $('.hero-secure-note'); if (!note || note.__jd2) return; note.__jd2 = 1; var L = TJ[lang] || TJ.fr;
    var btn = D.createElement('button'); btn.type = 'button'; btn.className = 'jd-btn'; btn.setAttribute('aria-haspopup', 'dialog');
    btn.innerHTML = '<span class="o"><svg viewBox="0 0 24 24"><path d="M7 4.5v15l12-7.5z"/></svg></span><span></span>'; btn.lastChild.textContent = L.go; note.appendChild(btn);
    var crest = '<path d="M-14 8h28M-10 8V-6M-3 8V-6M3 8V-6M10 8V-6M-16 -6h32M0 -18l16 12h-32z"/>';
    var ov = null, panel = null, started = false, h3 = null, capEl = null;
    function build() {
      ov = D.createElement('div'); ov.className = 'jd-ov'; ov.hidden = true;
      ov.innerHTML = '<div class="jd-dlg fx-keep" role="dialog" aria-modal="true"><button type="button" class="jd-x"><svg viewBox="0 0 24 24"><path d="m6 6 12 12M18 6 6 18"/></svg></button><h3 class="jd-h"></h3><p class="jd-or"></p><div class="jd" data-step="0">' +
        '<div class="jd-tabs"><i class="jd-kn"></i><span></span><span></span></div><div class="jd-stage"><div class="jd-cap"></div>' +
        '<svg class="jd-svg" viewBox="0 0 360 190" aria-hidden="true"><defs><linearGradient id="jdP" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#f6e39a"/><stop offset="1" stop-color="#b98f2a"/></linearGradient></defs>' +
        '<g><circle class="jd-out" cx="180" cy="62" r="34"/><g class="jd-crest" transform="translate(180 64) scale(.8)">' + crest + '</g></g><rect class="jd-slot" x="134" y="114" width="92" height="66" rx="16"/>' +
        '<g class="jd-piece"><circle class="pc" cx="180" cy="148" r="28"/><g class="pk" transform="translate(180 150) scale(.8)">' + crest + '</g></g><g class="jd-chk"><circle r="14"/><path d="m-6 0 4 4 8-8"/></g>' +
        '<g class="jd-cur"><path d="M0 0v18l5-4 4 9 3-1-4-9h7z" fill="#fff" stroke="#0b1830" stroke-width="1.4" stroke-linejoin="round"/></g></svg>' +
        '<div class="jd-code"><div class="jd-cimg">4kw5</div><div class="jd-cin"><i>4</i><i>k</i><i>w</i><i>5</i></div></div></div>' + CTL + '</div></div>';
      h3 = $('.jd-h', ov); capEl = $('.jd-cap', ov); $('.jd-or', ov).textContent = L.or; $('.jd-x', ov).setAttribute('aria-label', L.close); $('.jd-dlg', ov).setAttribute('aria-label', L.title);
      panel = $('.jd', ov); var tb = $$('.jd-tabs span', panel); tb[0].textContent = L.tabs[0]; tb[1].textContent = L.tabs[1];
      D.body.appendChild(ov);
      $('.jd-x', ov).onclick = close; ov.addEventListener('click', function (e) { if (e.target === ov) close(); });
      D.addEventListener('keydown', function (e) { if (!ov.hidden && e.key === 'Escape') { e.preventDefault(); close(); } });
    }
    function close() { if (!ov) return; ov.hidden = true; try { btn.focus({ preventScroll: true }); } catch (e) { btn.focus(); } }
    function show(i) { panel.setAttribute('data-step', i); capEl.textContent = L.cap[i]; h3.textContent = i < 6 ? L.tabs[0] : L.tabs[1]; }
    btn.onclick = function () {
      if (!ov) build(); ov.hidden = false;
      if (!started) { started = true; show(0); player(panel, { N: 8, keep: true, once: true, dur: [1900, 1400, 1100, 1500, 1400, 2000, 1700, 3400], final: 5, cap: L.cap, show: show }); }
      else if (panel.__show) panel.__show(0);
      try { $('.jd-x', ov).focus({ preventScroll: true }); } catch (e) {}
    };
  });

  /* ═══ EFFET LANDING PAGE : titres fantômes lettre par lettre + seuils lumineux, contenu révélé après le titre ═══
     Fonction pure de la position de chaque section (réversible). Alignée sur le rail : le titre est centré quand le rail change de section. */
  var WORDS = {
    fr: { 'stats-section': 'Statistiques', 'features-section': 'Services', 'process-section': 'Parcours', 'banks-section': 'Banques', 'login-section': 'Connexion' },
    en: { 'stats-section': 'Statistics', 'features-section': 'Services', 'process-section': 'Journey', 'banks-section': 'Banks', 'login-section': 'Sign in' },
    ar: { 'stats-section': 'الإحصاءات', 'features-section': 'الخدمات', 'process-section': 'المسار', 'banks-section': 'البنوك', 'login-section': 'الدخول' }
  };
  function cfgWord(k, fb) { try { var v = window.BA_CFG && window.BA_CFG.w && window.BA_CFG.w[k]; if (v && String(v).indexOf('???') === -1 && String(v).indexOf('#{') === -1) return String(v).replace(/_/g, ' ').trim(); } catch (e) {} return fb; }
  function letters(el, text, split) { var out = []; (split ? Array.from(text) : [text]).forEach(function (ch) { var b = D.createElement('b'); b.textContent = ch === ' ' ? '\u00a0' : ch; el.appendChild(b); out.push(b); }); return out; }
  safe('landing', function () {
    var defs = [['stats-section', '02', 'stats', 1, '#stats-section h2'], ['features-section', '03', 'features', 1], ['process-section', '04', 'process', 0, '#process-section .process-header h2, #process-section .process-header .process-title, #process-section h2'], ['banks-section', '05', 'banks', 0, '#banks-section .banks-title, #banks-section h2'], ['login-section', '06', 'login']], items = [], W = WORDS[lang] || WORDS.fr, split = lang !== 'ar';
    var layer = D.createElement('div'), front = D.createElement('div'), lines = D.createElement('div'); front.id = 'hx-front'; front.setAttribute('aria-hidden', 'true'); layer.id = 'hx-layer'; lines.id = 'hx-lines'; layer.setAttribute('aria-hidden', 'true'); lines.setAttribute('aria-hidden', 'true');
    defs.forEach(function (d, i) {
      var sec = $('#' + d[0]); if (!sec) return;
      var g = D.createElement('div'); g.className = 'hx-g ' + (i % 2 ? 'r' : 'l'); g.innerHTML = '<span class="hx-n"></span><span class="hx-w"></span>';
      var lw = letters($('.hx-w', g), cfgWord(d[2], W[d[0]]), split), ln = letters($('.hx-n', g), d[1], true);
      var l = D.createElement('div'); l.className = 'hx-l'; (d[3] ? front : layer).appendChild(g); lines.appendChild(l); sec.setAttribute('data-hx', '1');
      items.push({ sec: sec, g: g, l: l, lw: lw, ln: ln, fr: !!d[3], tsel: d[4] || '', tt: null, fly: null, dir: i % 2 ? 1 : -1, last: '' });
    });
    if (!items.length) return; D.body.insertBefore(layer, D.body.firstChild); D.body.appendChild(front); D.body.appendChild(lines); R.classList.add('hx-on');
    function mkFly(it) {
      var t = it.tt; if (!t || it.fly) return; var cs = getComputedStyle(t), f = D.createElement('div'); f.className = 'hx-fly'; f.setAttribute('aria-hidden', 'true');
      f.textContent = (t.textContent || '').replace(/\s+/g, ' ').trim();
      ['fontFamily', 'fontSize', 'fontWeight', 'fontStyle', 'letterSpacing', 'lineHeight', 'textTransform', 'textAlign', 'color', 'textShadow'].forEach(function (p) { f.style[p] = cs[p]; });
      var bi = cs.backgroundImage; if (bi && bi !== 'none') { f.style.backgroundImage = bi; f.style.backgroundSize = cs.backgroundSize; f.style.webkitBackgroundClip = 'text'; f.style.backgroundClip = 'text'; f.style.webkitTextFillColor = 'transparent'; }
      D.body.appendChild(f); it.fly = f;
    }
    var q = 0;
    function fillLetters(arr, f) { var n = arr.length; arr.forEach(function (b, k) { var c = clamp(f * (n + 1.5) - k, 0, 1); if (Math.abs(c - (b.__c || 0)) > .01) { b.__c = c; b.style.setProperty('--c', c.toFixed(2)); } }); }
    function frame() {
      q = 0; var vh = window.innerHeight || 800, vw = window.innerWidth || 1200, off = R.classList.contains('fx-off');
      var rects = items.map(function (it) { return it.sec.getBoundingClientRect(); });
      var trs = items.map(function (it) { return it.fly && it.tt ? it.tt.getBoundingClientRect() : null; });
      items.forEach(function (it, k) {
        var r = rects[k], T = r.top / vh, B = r.bottom / vh;
        var a = sm(.86, .60, T), f = sm(.64, .40, T), z = sm(.38, .24, T), o = sm(.88, .76, T) * (1 - sm(.40, .30, T)), h = sm(.14, .07, T), ln = sm(.9, .5, T), ta = sm(.34, .28, T), h1 = sm(.22, .075, T);
        var vis = !off && o > .01 && B > 0, key = vis + '|' + a.toFixed(3) + '|' + f.toFixed(3) + '|' + z.toFixed(3) + '|' + o.toFixed(3) + '|' + ln.toFixed(3) + '|' + T.toFixed(3);
        if (key !== it.last) {
          it.last = key; var st = it.g.style; st.visibility = vis ? 'visible' : 'hidden';
          if (vis) {
            st.setProperty('--gy', Math.max(50, T * 100 + 18).toFixed(2));
            st.setProperty('--x', (it.dir * (1 - a) * Math.min(vw * .85, 1100)).toFixed(1)); st.setProperty('--nx', (-it.dir * (1 - a) * Math.min(vw * .6, 800)).toFixed(1));
            st.setProperty('--y', (-z * 10).toFixed(2)); st.setProperty('--s', (1 - .14 * z).toFixed(3)); st.setProperty('--o', o.toFixed(3));
            fillLetters(it.lw, f); fillLetters(it.ln, f);
          }
          var ls = it.l.style, lv = !off && T > -.06 && T < 1.06; ls.visibility = lv ? 'visible' : 'hidden';
          if (lv) { ls.transform = 'translate3d(0,' + (T * vh).toFixed(1) + 'px,0)'; ls.setProperty('--ln', ln.toFixed(3)); }
        }
        if (!off) {
          it.sec.style.setProperty('--hxc', h.toFixed(3)); it.sec.classList.toggle('hx-done', h > .995);
          if (it.tsel) {
            if (!it.tt) { it.tt = $(it.tsel); if (it.tt) mkFly(it); }
            var tr = trs[k], fl = it.fly;
            if (tr && fl && tr.width) {
              var e = 1 - Math.pow(1 - h1, 3), cy = (vh * .5) * (1 - e) + (tr.top + tr.height / 2) * e, sc = 1 + .35 * (1 - e) + .15 * (1 - ta);
              fl.style.width = tr.width + 'px'; fl.style.left = tr.left + 'px';
              fl.style.transform = 'translate3d(0,' + (cy - tr.height / 2).toFixed(1) + 'px,0) scale(' + sc.toFixed(3) + ')';
              fl.style.opacity = (ta * (1 - sm(.96, 1, h1))).toFixed(3); fl.style.filter = ta < 1 ? 'blur(' + ((1 - ta) * 8).toFixed(1) + 'px)' : 'none';
              fl.style.visibility = (ta > .01 && h1 < .995) ? 'visible' : 'hidden';
              it.tt.style.setProperty('opacity', h1 >= .985 ? '' : '0', 'important');
            }
          }
        } else if (it.fly) { it.fly.style.visibility = 'hidden'; if (it.tt) it.tt.style.removeProperty('opacity'); }
      });
      var lr = rects[items.length - 1]; R.classList.toggle('kt-lv', lr.top < vh && lr.bottom > 0);
    }
    function sched() { if (!q) q = requestAnimationFrame(frame); }
    window.addEventListener('scroll', sched, { passive: true }); window.addEventListener('resize', sched, { passive: true }); window.addEventListener('ba:fx', function () { items.forEach(function (it) { it.last = ''; }); frame(); });
    frame(); window.addEventListener('load', function () { setTimeout(frame, 300); setTimeout(frame, 1500); });
  });

  /* ═══ SÉLECTEUR D'APPARENCE : capsule maison (thème + langue), chevron, panneau toujours dans l'écran ═══ */
  safe('ap2', function () {
    var btn = $('.ap-btn'); if (!btn || btn.__hx) return; btn.__hx = 1;
    var small = $('.ap-txt small', btn), cur = $('#ap-cur'), cap = D.createElement('span'); cap.className = 'hx-ap';
    cap.innerHTML = '<span class="hx-t"><small></small><span class="hx-row"><b></b><i class="hx-sep"></i><span class="hx-lg"><svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"/><path d="M3 12h18M12 3c2.6 2.4 4 5.6 4 9s-1.4 6.6-4 9c-2.6-2.4-4-5.6-4-9s1.4-6.6 4-9z"/></svg><em></em></span></span></span><span class="hx-chev"><svg viewBox="0 0 24 24"><path d="m6 9.5 6 6 6-6"/></svg></span>';
    $('small', cap).textContent = small ? small.textContent : ''; btn.appendChild(cap);
    function sync() { $('b', cap).textContent = cur ? (cur.textContent || '').trim() : ''; $('em', cap).textContent = (R.getAttribute('lang') || lang).slice(0, 2).toUpperCase(); }
    sync(); try { if (cur) new MutationObserver(sync).observe(cur, { childList: true, characterData: true, subtree: true }); new MutationObserver(sync).observe(R, { attributes: true, attributeFilter: ['data-skin', 'class', 'lang'] }); } catch (e) {}
    var panel = $('.ap-panel'), w = $('.ap-wrap');
    function clampPanel() { if (!panel) return; panel.style.removeProperty('translate'); var r = panel.getBoundingClientRect(), vw = window.innerWidth, dx = 0; if (r.left < 8) dx = 8 - r.left; else if (r.right > vw - 8) dx = vw - 8 - r.right; if (dx) panel.style.setProperty('translate', dx + 'px 0'); }
    if (w && panel) try { new MutationObserver(function () { if (w.classList.contains('open')) { requestAnimationFrame(clampPanel); setTimeout(clampPanel, 380); } }).observe(w, { attributes: true, attributeFilter: ['class'] }); } catch (e) {}
    window.addEventListener('resize', function () { if (w && w.classList.contains('open')) clampPanel(); }, { passive: true });
  });

  /* ═══ NAVIGATION PAR ANCRES : un seul mouvement maîtrisé ; rejoue l'animation de la section visée ═══ */
  var SECIDS = { 'landing-page': 1, 'stats-section': 1, 'features-section': 1, 'process-section': 1, 'banks-section': 1, 'login-section': 1 };
  function secY(id) { var sec = D.getElementById(id); return sec ? sec.getBoundingClientRect().top + (window.pageYOffset || R.scrollTop || 0) : null; }
  function restY(id) { var Y = secY(id), vh = window.innerHeight || 800; if (Y == null) return null; if (id === 'landing-page') return 0; if (id === 'login-section') return Math.max(0, Math.round(Y - 72)); return Math.max(0, Math.round(Y - vh * .05)); }
  var cancelNav = null;
  safe('anchors', function () {
    function stop() { if (cancelNav) { cancelNav(); cancelNav = null; } }
    ['wheel', 'touchstart', 'keydown', 'mousedown'].forEach(function (ev) { window.addEventListener(ev, stop, { passive: true }); });
    function rAFscroll(to, ms) {
      var from = window.pageYOffset || R.scrollTop || 0, t0 = performance.now(), dead = false;
      cancelNav = function () { dead = true; };
      (function step(n) { if (dead) return; var k = clamp((n - t0) / ms, 0, 1), e = k < .5 ? 4 * k * k * k : 1 - Math.pow(-2 * k + 2, 3) / 2; window.scrollTo(0, from + (to - from) * e); if (k < 1) requestAnimationFrame(step); else cancelNav = null; })(t0);
    }
    function go(id) {
      var vh = window.innerHeight || 800, cur = window.pageYOffset || R.scrollTop || 0, y2 = restY(id), Y = secY(id); if (y2 == null) return;
      var off = R.classList.contains('fx-off');
      if (off || id === 'landing-page' || id === 'login-section' || cur >= y2 - 4) { window.scrollTo({ top: y2, behavior: off ? 'auto' : 'smooth' }); return; }
      var y1 = Math.max(0, Math.round(Y - vh * .98));
      if (cur >= y1 - 4) { rAFscroll(y2, 1700); return; }
      window.scrollTo({ top: y1, behavior: 'smooth' });
      var dead = false, tm = 0, t = setTimeout(leg2, 1800);
      function onS() { clearTimeout(tm); tm = setTimeout(function () { if (Math.abs((window.pageYOffset || R.scrollTop || 0) - y1) < 4) leg2(); }, 70); }
      function leg2() { if (dead) return; dead = true; clearTimeout(t); clearTimeout(tm); window.removeEventListener('scroll', onS); rAFscroll(restY(id), 1700); }
      cancelNav = function () { dead = true; clearTimeout(t); clearTimeout(tm); window.removeEventListener('scroll', onS); };
      window.addEventListener('scroll', onS, { passive: true });
    }
    D.addEventListener('click', function (e) {
      if (e.defaultPrevented || e.button > 0 || e.metaKey || e.ctrlKey || e.shiftKey || e.altKey) return;
      var a = e.target.closest && e.target.closest('a[href^="#"]'); if (!a || a.classList.contains('nav-cta-pill') || a.hasAttribute('onclick')) return;
      var id = (a.getAttribute('href') || '').slice(1); if (!SECIDS[id]) return;
      e.preventDefault(); e.stopPropagation(); stop(); go(id);
      try { history.replaceState(null, '', '#' + id); } catch (x) {}
      if (id === 'login-section') setTimeout(function () { try { if (typeof window.openPortal === 'function') window.openPortal(); } catch (x) {} }, 900);
    }, true);
  });
  safe('restore', function () {
    try { if ('scrollRestoration' in history) history.scrollRestoration = 'manual'; } catch (e) {}
    var id = (location.hash || '').slice(1); if (!SECIDS[id]) return; var user = false;
    ['wheel', 'touchstart', 'keydown', 'mousedown'].forEach(function (ev) { window.addEventListener(ev, function () { user = true; }, { passive: true, once: true }); });
    function place() { if (user) return; var y = restY(id); if (y != null) window.scrollTo(0, y); }
    window.addEventListener('load', function () { setTimeout(place, 350); setTimeout(place, 1200); setTimeout(place, 2600); });
  });
  var TT = { fr: { cta: ['Se connecter', 'Ouvrir le formulaire de connexion sécurisée'], ap: ['Apparence', 'Choisir le thème et la langue'] }, en: { cta: ['Sign in', 'Open the secure sign-in form'], ap: ['Appearance', 'Choose the theme and the language'] }, ar: { cta: ['تسجيل الدخول', 'فتح نموذج الدخول الآمن'], ap: ['المظهر', 'اختيار السمة واللغة'] } };
  safe('tips', function () {
    var tip = D.createElement('div'); tip.className = 'kt-tip'; tip.setAttribute('role', 'tooltip'); D.body.appendChild(tip); var L = TT[lang] || TT.fr;
    function show(d, el) { tip.innerHTML = '<b></b><span></span>'; tip.firstChild.textContent = d[0]; tip.lastChild.textContent = d[1]; var r = el.getBoundingClientRect(), w = tip.offsetWidth; tip.style.left = clamp(r.left + r.width / 2 - w / 2, 8, (window.innerWidth || 1200) - w - 8) + 'px'; tip.style.top = (r.bottom + 12) + 'px'; tip.classList.add('on'); }
    function hide() { tip.classList.remove('on'); }
    function attach(el, d) { if (!el || el.__kt) return; el.__kt = 1; el.removeAttribute('title'); ['mouseenter', 'focus'].forEach(function (ev) { el.addEventListener(ev, function () { show(d, el); }); }); ['mouseleave', 'blur', 'click'].forEach(function (ev) { el.addEventListener(ev, hide); }); }
    attach($('.nav-cta-pill'), L.cta); attach($('.ap-btn'), L.ap); window.addEventListener('scroll', hide, { passive: true });
  });
  safe('brand', function () { $$('.brand-mark').forEach(function (m) { if ($('.ba-logo', m)) m.classList.add('has-logo'); }); });

  /* ═══ Orbes des boutons du hero : SVG en ligne à double trait (visible sur toute couleur d'orbe) ═══ */
  safe('orbs', function () {
    var A = '<svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" style="display:block;overflow:visible"><path d="M5 12h13M13 6.5 18.5 12 13 17.5" stroke="#0b1830" stroke-opacity=".9" stroke-width="5"/><path d="M5 12h13M13 6.5 18.5 12 13 17.5" stroke="#ffffff" stroke-width="2.4"/></svg>';
    var C = '<svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" style="display:block;overflow:visible"><circle cx="12" cy="12" r="9" stroke="#0b1830" stroke-opacity=".9" stroke-width="4.8"/><path d="m15.8 8.2-2.1 5.5-5.5 2.1 2.1-5.5z" stroke="#0b1830" stroke-opacity=".9" stroke-width="4.8"/><circle cx="12" cy="12" r="9" stroke="#fff" stroke-width="2.2"/><path d="m15.8 8.2-2.1 5.5-5.5 2.1 2.1-5.5z" stroke="#fff" stroke-width="2.2"/></svg>';
    function fix(sel, svg) { $$(sel).forEach(function (i) { if (i.__kt) return; i.__kt = 1; i.className = 'kt-orb'; i.innerHTML = svg; }); }
    fix('.hero-actions a.btn-gold-pill i', A); fix('.hero-actions a.btn-ghost-pill i', C);
    window.__ktDebug = function () { return $$('.hero-actions i').map(function (i) { var r = i.getBoundingClientRect(), cs = getComputedStyle(i); return { cls: i.className, w: r.width, h: r.height, display: cs.display, color: cs.color, svg: !!i.querySelector('svg') }; }); };
  });
  safe('alerts', function () {
    $$('#loginCard .alert').forEach(function (a) { var n = a.firstChild; if (n && n.nodeType === 3) { try { n.nodeValue = n.nodeValue.replace(/^[^\p{L}\p{N}]+/u, ''); } catch (e) { n.nodeValue = n.nodeValue.replace(/^[\u231B\u2713\u2714\u26A0\u26D4\uFE0F\s]+/, ''); } } });
  });

  /* ═══ Textes sans soulignés : repli en attendant les clés du bundle ═══ */
  var TXD = { fr: ['Statistiques en direct', 'Services'], en: ['Live statistics', 'Services'], ar: ['إحصاءات مباشرة', 'الخدمات'] };
  safe('texts', function () {
    var d = TXD[lang] || TXD.fr;
    function walk(n) {
      if (n.nodeType === 3) { var v = n.nodeValue; if (v && v.indexOf('_') !== -1) { var w = v.replace(/Sys_Stats\s*[·•]\s*Live/gi, d[0]).replace(/System_Specs/gi, d[1]); if (w !== v) n.nodeValue = w; } }
      else if (n.nodeType === 1 && n.nodeName !== 'SCRIPT' && n.nodeName !== 'STYLE') for (var i = 0; i < n.childNodes.length; i++) walk(n.childNodes[i]);
    }
    ['top-nav', 'stats-section', 'features-section'].forEach(function (id) { var e = D.getElementById(id); if (e) walk(e); });
    $$('.dg-lb').forEach(function (e) { e.textContent = (e.textContent || '').replace(/_/g, ' ').trim(); });
  });

  /* ═══ Diagramme : annotations des banques, alignées par MESURE sur le socle de chaque banque (aucun calcul 3D à deviner) ═══ */
  safe('callouts', function () {
    var st = $('#nx-stage'), host = st && st.parentNode; if (!st || !host || $('.nx-call', host)) return;
    var banks = $$('.dg-bank', st); if (!banks.length) return;
    var calls = banks.map(function (b) {
      var lb = $('.dg-lb', b), c = D.createElement('div'); c.className = 'nx-call'; c.setAttribute('aria-hidden', 'true'); c.innerHTML = '<span class="nx-call-t"></span><i class="nx-call-l"></i>';
      $('.nx-call-t', c).textContent = lb ? (lb.textContent || '').replace(/_/g, ' ').replace(/\s+/g, ' ').trim() : ''; host.appendChild(c); return { b: b, c: c };
    });
    var q = 0;
    function place() {
      q = 0; var hr = host.getBoundingClientRect(); if (!hr.width) return;
      var rs = calls.map(function (o) { var f = $('.dg-floor', o.b) || o.b; return f.getBoundingClientRect(); });
      calls.forEach(function (o, k) {
        var r = rs[k]; if (!r.width && !r.height) { o.c.style.visibility = 'hidden'; return; }
        var w = o.c.offsetWidth || 120, cx = r.left - hr.left + r.width / 2, by = r.bottom - hr.top + 4;
        o.c.style.visibility = 'visible'; o.c.style.transform = 'translate3d(' + Math.round(cx - w + 16) + 'px,' + Math.round(by) + 'px,0)';
      });
    }
    function sched() { if (!q) q = requestAnimationFrame(place); }
    window.addEventListener('resize', sched, { passive: true }); st.addEventListener('pointermove', sched, { passive: true }); st.addEventListener('pointerleave', sched, { passive: true });
    try { new MutationObserver(sched).observe(R, { attributes: true, attributeFilter: ['class'] }); } catch (e) {}
    function arm() { place(); setTimeout(place, 600); setTimeout(function () { place(); calls.forEach(function (o) { o.c.classList.add('on'); }); }, 2100); }
    if (st.classList.contains('nx-go')) arm(); else try { var mo = new MutationObserver(function () { if (st.classList.contains('nx-go')) { mo.disconnect(); arm(); } }); mo.observe(st, { attributes: true, attributeFilter: ['class'] }); } catch (e) { arm(); }
    window.addEventListener('load', function () { setTimeout(place, 400); setTimeout(place, 2400); });
  });
  /* ═══ Bouton de connexion : décor SVG injecté (extrémité circulaire d'un seul tenant, flèche extrudée, traînées de réacteur) ═══ */
  safe('loginbtn', function () {
    var b = $('#loginForm button.login-btn-modern') || $('button.login-btn-modern'); if (!b || b.__kt) return; b.__kt = 1;
    function rib(r) { return '<path class="kt-sr" d="M' + r[0] + ' ' + (r[1] - r[6] / 2) + 'Q' + r[4] + ' ' + r[5] + ' ' + r[2] + ' ' + r[3] + 'Q' + r[4] + ' ' + r[5] + ' ' + r[0] + ' ' + (r[1] + r[6] / 2) + 'Z" fill="url(#ktS)"/>'; }
    var sr = [[77, 10.5, 8, 15, 46, 3, 4.2], [77, 65.5, 6, 61, 44, 73, 4.2], [56, 22, 4, 26, 28, 19, 3.4], [53, 38, 0, 38, 26, 36, 4.6], [56, 54, 6, 50, 30, 57, 3.4], [65, 13, 26, 12, 44, 8, 2.4], [65, 63, 28, 64, 44, 68, 2.4]].map(rib).join('') +
      '<circle cx="30" cy="30" r="1.1" style="fill:var(--kt-st)" opacity=".8"/><circle cx="16" cy="47" r="1" style="fill:var(--kt-st)" opacity=".7"/><circle cx="40" cy="53" r=".9" style="fill:var(--kt-st)" opacity=".6"/>';
    var svg = '<svg viewBox="0 0 118 76" width="118" height="76" aria-hidden="true" focusable="false"><defs>' +
      '<linearGradient id="ktB" gradientUnits="userSpaceOnUse" x1="0" y1="6" x2="0" y2="70"><stop offset="0" style="stop-color:var(--kt-bd1)"/><stop offset="1" style="stop-color:var(--kt-bd2)"/></linearGradient>' +
      '<linearGradient id="ktR" x1="0" y1="0" x2="1" y2="1"><stop offset="0" style="stop-color:var(--kt-r1)"/><stop offset="1" style="stop-color:var(--kt-r2)"/></linearGradient>' +
      '<linearGradient id="ktS" gradientUnits="userSpaceOnUse" x1="72" y1="0" x2="0" y2="0"><stop offset="0" style="stop-color:var(--kt-st);stop-opacity:.95"/><stop offset=".55" style="stop-color:var(--kt-st);stop-opacity:.5"/><stop offset="1" style="stop-color:var(--kt-st);stop-opacity:0"/></linearGradient>' +
      '<radialGradient id="ktD" cx=".36" cy=".3" r=".85"><stop offset="0" style="stop-color:var(--kt-d1)"/><stop offset=".6" style="stop-color:var(--kt-d2)"/><stop offset="1" style="stop-color:var(--kt-d3)"/></radialGradient>' +
      '<filter id="ktG" x="-10%" y="-60%" width="120%" height="220%"><feGaussianBlur stdDeviation="2.2"/></filter>' +
      '<filter id="ktH" x="-60%" y="-60%" width="220%" height="220%"><feGaussianBlur stdDeviation="7"/></filter></defs>' +
      /* halo + ombre dessinés DANS le SVG, seulement autour du cercle : rien ne déborde sur la jonction */
      '<circle cx="81" cy="52" r="30" fill="#000" opacity=".32" filter="url(#ktH)"/><circle cx="81" cy="38" r="36" style="fill:var(--kt-glow)" filter="url(#ktH)"/>' +
      '<path d="M0 6H46C60 6 66 1 81 1A37 37 0 0 1 81 75C66 75 60 70 46 70H0Z" fill="url(#ktB)"/>' +
      '<g filter="url(#ktG)" opacity=".7">' + sr + '</g><g>' + sr + '</g>' +
      '<path d="M0 7H46C60 7 66 1.5 81 1.5A36.5 36.5 0 0 1 81 74.5C66 74.5 60 69 46 69H0" fill="none" stroke="url(#ktR)" stroke-width="2"/>' +
      '<circle cx="81" cy="38" r="30" fill="url(#ktR)"/><circle cx="81" cy="38" r="27" fill="url(#ktD)"/>' +
      '<g class="kt-arw" fill="none" stroke-linecap="round" stroke-linejoin="round"><path d="M69 39.4h22M83.5 30.9 92 39.4l-8.5 8.5" stroke="#ffffff" stroke-opacity=".9" stroke-width="3.8"/><path d="M69 38h22M83.5 29.5 92 38l-8.5 8.5" style="stroke:var(--kt-ink)" stroke-width="3.8"/></g></svg>';
    var bd = D.createElement('span'); bd.className = 'kt-bd'; bd.setAttribute('aria-hidden', 'true');
    var cp = D.createElement('span'); cp.className = 'kt-cp'; cp.setAttribute('aria-hidden', 'true'); cp.innerHTML = svg;
    b.classList.add('kt-go'); b.insertBefore(bd, b.firstChild); b.appendChild(cp);
  });
  /* ═══ Bouton « actualiser » du code : icône SVG à double trait (visible sur n'importe quelle couleur) ═══ */
  safe('refresh', function () {
    var a = $('#loginForm a.refresh-btn'); if (!a || a.__kt) return; a.__kt = 1;
    var d1 = 'M20 5v5h-5', d2 = 'M19.2 14a8 8 0 1 1-2.1-7.9L20 10';
    a.insertAdjacentHTML('beforeend', '<svg viewBox="0 0 24 24" fill="none" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="' + d1 + '" stroke="#0b1830" stroke-opacity=".9" stroke-width="4.6"/><path d="' + d2 + '" stroke="#0b1830" stroke-opacity=".9" stroke-width="4.6"/><path d="' + d1 + '" stroke="#fff" stroke-width="2.2"/><path d="' + d2 + '" stroke="#fff" stroke-width="2.2"/></svg>');
  });
  /* ═══ Garde-fou : le formulaire reste visible ; message calme si un script échoue ═══ */
  var GN = { fr: 'Le formulaire de connexion est opérationnel. Les animations et statistiques sont momentanément indisponibles ; en cas de besoin, contactez l\u2019administrateur.', en: 'The sign-in form is working. Animations and statistics are temporarily unavailable; if needed, please contact the administrator.', ar: 'نموذج تسجيل الدخول يعمل بشكل طبيعي. الحركات والإحصاءات غير متاحة مؤقتاً؛ عند الحاجة يرجى التواصل مع المسؤول.' };
  safe('guard', function () {
    var shown = false, errs = 0;
    function note() {
      if (shown) return; shown = true; var f = $('#loginForm'); if (!f || $('.kt-note')) return;
      var m = ''; try { m = window.BA_CFG && window.BA_CFG.n; } catch (e) {}
      var d = D.createElement('div'); d.className = 'alert alert-orange kt-note'; d.setAttribute('role', 'status');
      d.textContent = (m && String(m).indexOf('???') === -1 && String(m).indexOf('#{') === -1) ? String(m) : (GN[lang] || GN.fr); f.insertBefore(d, f.firstChild); R.classList.add('ba-safe');
    }
    window.addEventListener('error', function (e) {
      var f = (e && e.filename) || '', m = (e && e.message) || ''; if (/ResizeObserver/i.test(m)) return;
      if (/login-main|login\.js|login-fix|login-head|heron|osprey/.test(f)) { errs++; if (errs >= 1) note(); }
    });
    window.addEventListener('load', function () {
      setTimeout(function () { var c = $('#loginCard'); if (!c) return; var cs = getComputedStyle(c); if (cs.display === 'none' || cs.visibility === 'hidden') R.classList.add('ba-safe'); }, 4500);
    });
  });

  /* ═══ G. MENU APPARENCE : icône + libellé suivent le thème ═══ */
  safe('theme', function () {
    var orb = $('.ap-orb svg'), cur = $('#ap-cur'); if (!orb) return;
    var P = { dark: '<path d="M20.9 13A9 9 0 0 1 11 3.1 9 9 0 1 0 20.9 13Z"/>', light: '<circle cx="12" cy="12" r="4"/><path d="M12 2.5v2M12 19.5v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2.5 12h2M19.5 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4"/>', lux: '<path d="M6 4h12l4 6-10 11L2 10z"/><path d="M2 10h20M9 4l-2 6 5 11 5-11-2-6"/>' };
    function sync() {
      var s = R.getAttribute('data-skin') || (R.classList.contains('theme-lux') ? 'lux' : R.classList.contains('theme-light') ? 'light' : 'dark'); if (!P[s]) s = 'dark';
      orb.innerHTML = P[s]; var on = $('.ap-tile.on .ap-name'); if (cur && on) cur.textContent = on.textContent;
    }
    sync(); try { new MutationObserver(sync).observe(R, { attributes: true, attributeFilter: ['data-skin', 'class'] }); } catch (e) {}
    $$('.ap-tile').forEach(function (b) { b.addEventListener('click', function () { setTimeout(sync, 30); }); });
  });

  /* ═══ H. i18n de secours (jetons ???clé??? visibles dans « Parcours ») ═══ */
  safe('i18n', function () {
    var FB = { 'landing.process.hub': t('hub') }, RX = /\?{2,3}\s*(landing\.[A-Za-z0-9_.]+)\s*\?{2,3}/g;
    function fix(n) {
      if (n.nodeType === 3) { var s = n.nodeValue; if (s && s.indexOf('landing.') !== -1 && s.indexOf('?') !== -1) n.nodeValue = s.replace(RX, function (m, k) { return FB[k] || m; }); }
      else if (n.nodeType === 1 && n.nodeName !== 'SCRIPT' && n.nodeName !== 'STYLE') for (var i = 0; i < n.childNodes.length; i++) fix(n.childNodes[i]);
    }
    function run() { var s = $('#process-section'); if (s) fix(s); }
    run(); setTimeout(run, 1200); setTimeout(run, 3200); window.addEventListener('load', function () { setTimeout(run, 600); });
    try { var s = $('#process-section'); if (s) { var o = new MutationObserver(run); o.observe(s, { childList: true, subtree: true, characterData: true }); setTimeout(function () { o.disconnect(); }, 9000); } } catch (e) {}
  });
  /* ═══ Nav intelligente : se retire en descendant, revient en remontant ou vers le haut de l'écran ═══ */
  safe('navhide', function () {
    var nav = $('#top-nav'); if (!nav) return; var last = window.pageYOffset || 0, hid = false, keep = 0, q = 0;
    function set(h) { if (h === hid) return; hid = h; R.classList.toggle('nav-hide', h); }
    function onS() {
      q = 0; var y = window.pageYOffset || 0, d = y - last; if (Math.abs(d) < 8) return; last = y;
      if (y < 120 || Date.now() < keep || R.classList.contains('fx-off')) { set(false); return; }
      if (d > 0) { if (!nav.matches(':hover') && !nav.contains(D.activeElement) && !$('.ap-wrap.open')) set(true); } else set(false);
    }
    window.addEventListener('scroll', function () { if (!q) q = requestAnimationFrame(onS); }, { passive: true });
    window.addEventListener('pointermove', function (e) { if (hid && e.clientY < 70) set(false); }, { passive: true });
    nav.addEventListener('focusin', function () { set(false); });
    D.addEventListener('click', function (e) { if (e.target.closest && e.target.closest('#top-nav')) keep = Date.now() + 3400; }, true);
  });
  /* ═══ Rail : sections passées + chiffre qui défile ═══ */
  safe('railx', function () {
    var tries = 0; (function go() {
      var rail = $('.bm-rail'); if (!rail) { if (++tries < 12) setTimeout(go, 500); return; }
      var b = $('.bm-rail-count b', rail);
      function past() { var its = $$('.bm-rail-item', rail), cur = -1; its.forEach(function (e, i) { if (e.classList.contains('bm-cur')) cur = i; }); its.forEach(function (e, i) { e.classList.toggle('kt-past', i < cur); }); }
      past(); try { new MutationObserver(past).observe(rail, { subtree: true, attributes: true, attributeFilter: ['class'] }); } catch (e) {}
      if (b) try { new MutationObserver(function () { b.classList.remove('kt-roll'); void b.offsetWidth; b.classList.add('kt-roll'); }).observe(b, { childList: true, characterData: true, subtree: true }); } catch (e) {}
    })();
  });
  /* ═══ Fin du chargement : on lève le masque posé dans <head> (un filet de 2,5 s existe déjà là-bas) ═══ */
  requestAnimationFrame(function () { requestAnimationFrame(function () { R.classList.remove('ba-pending'); }); });
})();
