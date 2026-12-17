/* ba-shell.js — compagnon de skin-shell-premium.css
   ════════════════════════════════════════════════════════════════════════════════════════
   1. Sidebar réduite à l'ouverture + mémorisation du choix (session du navigateur).
   2. Bouton de sidebar à cheval sur le bord (EDGE_TOGGLE) — déclenche celui de la top-bar.
   3. NIVEAU D'EFFETS (full / lite / static) : préférences du navigateur et de l'utilisateur,
      mesure réelle de fluidité, message discret + bouton « Rétablir ». Voir BAFx plus bas.
   4. INFO-BULLES « portail » : une seule bulle, rattachée à <body>, positionnée en JS. Elle
      échappe à tout z-index, overflow ou contexte d'empilement des pages (et passe en couche
      supérieure du navigateur quand l'API Popover existe).
   5. Sous-menu : le filet se dessine puis les traits de liaison et l'étincelle suivent, ligne
      par ligne, à CHAQUE ouverture (classe .sh-opening posée ici, voir le CSS).
   6. Projecteur : la lumière du survol suit le pointeur (variables --mx / --my).
   7. Flyout (hauteur), badges, fil d'Ariane (icônes).
   Aucune dépendance (pas de jQuery).
   ════════════════════════════════════════════════════════════════════════════════════════
   RÉGLAGES RAPIDES
     PERSIST      false = la sidebar repart réduite à chaque page
     EDGE_TOGGLE  false = pas de bouton sur le bord de la sidebar (celui de la top-bar reste)
     MEASURE_FPS  false = ne jamais passer en « lite » d'après la fluidité mesurée
     NOTICE       false = ne jamais afficher le message « effets réduits »
   CONSOLE : BAFx.get() · BAFx.set('full'|'lite'|'static') · BAFx.set(null) = retour à l'automatique */
(function () {
  'use strict';

  var KEY = 'ba.sb.open';
  var PERSIST = true;
  var EDGE_TOGGLE = true;
  var MEASURE_FPS = true;
  var NOTICE = true;

  var de = document.documentElement;
  function qs(s, r) { return (r || document).querySelector(s); }
  function qsa(s, r) { return Array.prototype.slice.call((r || document).querySelectorAll(s)); }
  function isCollapsed() { return document.body.classList.contains('sidebar-collapse'); }
  function fxLevel() { return de.getAttribute('data-fx') || 'full'; }
  var POPOVER = typeof HTMLElement !== 'undefined' && typeof HTMLElement.prototype.showPopover === 'function';

  /* ══ 3. NIVEAU D'EFFETS ══════════════════════════════════════════════════════════════ */
  function setFx(level, why, remember) {
    de.setAttribute('data-fx', level);
    de.setAttribute('data-fx-why', why || '');
    de.classList.toggle('sh-lite', level !== 'full');
    de.classList.toggle('sh-static', level === 'static');
    if (level !== 'static') { de.classList.remove('sh-no-intro'); }
    if (remember) { try { localStorage.setItem('ba.fx', level); } catch (e) { } }
  }
  window.BAFx = {
    get: function () { return { level: fxLevel(), why: de.getAttribute('data-fx-why') || '' }; },
    set: function (level) {
      if (level === null || level === undefined) {
        try { localStorage.removeItem('ba.fx'); sessionStorage.removeItem('ba.fx.auto'); } catch (e) { }
        location.reload();
      } else { setFx(level, 'user', true); }
    }
  };

  var NOTE_TXT = {
    measured:       ['Effets visuels allégés pour préserver la fluidité de votre poste.', 'Rétablir les effets'],
    data:           ['Effets visuels allégés : économiseur de données activé.',            'Rétablir les effets'],
    transparency:   ['Transparences réduites, selon votre préférence système.',            'Rétablir les effets'],
    'slow-display': ['Effets visuels allégés pour votre écran.',                           'Rétablir les effets'],
    motion:         ['Animations réduites, selon la préférence « réduire les animations » de votre système.', 'Activer quand même']
  };
  function showNotice() {
    var why = de.getAttribute('data-fx-why') || '';
    if (!NOTICE || fxLevel() === 'full' || why === 'user' || !NOTE_TXT[why]) { return; }
    try { if (sessionStorage.getItem('ba.fx.noted') === why) { return; } sessionStorage.setItem('ba.fx.noted', why); } catch (e) { }
    var n = document.createElement('div');
    n.className = 'sh-fxnote';
    n.setAttribute('role', 'status');
    n.innerHTML = '<span class="sh-fxnote-ico" aria-hidden="true"><svg viewBox="0 0 24 24"><path d="M12 3v3M12 18v3M3 12h3M18 12h3M5.6 5.6l2.1 2.1M16.3 16.3l2.1 2.1M18.4 5.6l-2.1 2.1M7.7 16.3l-2.1 2.1"/><circle cx="12" cy="12" r="2.6"/></svg></span>' +
      '<span class="sh-fxnote-txt"></span><button type="button" class="sh-fxnote-act"></button>' +
      '<button type="button" class="sh-fxnote-x" aria-label="Fermer"><svg viewBox="0 0 24 24"><path d="M6 6l12 12M18 6 6 18"/></svg></button>';
    qs('.sh-fxnote-txt', n).textContent = NOTE_TXT[why][0];
    qs('.sh-fxnote-act', n).textContent = NOTE_TXT[why][1];
    var timer;
    function close() { clearTimeout(timer); n.classList.remove('show'); setTimeout(function () { if (n.parentNode) { n.parentNode.removeChild(n); } }, 500); }
    qs('.sh-fxnote-x', n).addEventListener('click', close);
    qs('.sh-fxnote-act', n).addEventListener('click', function () { setFx('full', 'user', true); close(); });
    n.addEventListener('mouseenter', function () { clearTimeout(timer); });
    n.addEventListener('mouseleave', function () { timer = setTimeout(close, 4000); });
    document.body.appendChild(n);
    void n.offsetWidth;
    n.classList.add('show');
    timer = setTimeout(close, 11000);
  }

  /* Mesure réelle : 2 fenêtres de 30 images (la 1re pendant l'intro, la 2de après). Les deux
     doivent être lentes (médiane > 40 ms, soit < 25 i/s) pour basculer en « lite » : une saccade
     isolée pendant le chargement de la page n'est pas une raison de dégrader l'interface. */
  function measureFps() {
    if (!MEASURE_FPS || fxLevel() !== 'full') { return; }
    try { if (localStorage.getItem('ba.fx')) { return; } } catch (e) { }
    function window30(done) {
      var d = [], last = 0;
      function f(t) {
        if (document.hidden) { done(null); return; }
        if (last) { d.push(t - last); }
        last = t;
        if (d.length < 30) { requestAnimationFrame(f); return; }
        d = d.slice(3).sort(function (a, b) { return a - b; });
        done(d[Math.floor(d.length / 2)]);
      }
      requestAnimationFrame(f);
    }
    setTimeout(function () {
      window30(function (m1) {
        if (m1 === null || m1 <= 40) { return; }
        setTimeout(function () {
          window30(function (m2) {
            if (m2 === null || m2 <= 40) { return; }
            try { sessionStorage.setItem('ba.fx.auto', 'lite'); } catch (e) { }
            setFx('lite', 'measured', false);
            showNotice();
          });
        }, 1500);
      });
    }, 500);
  }

  /* ══ 2. BOUTONS DE SIDEBAR ═══════════════════════════════════════════════════════════ */
  function syncAria() {
    var c = isCollapsed(), label = c ? 'Déplier le menu' : 'Replier le menu';
    var t = qs('.main-header .sidebar-toggle');
    if (t) { t.setAttribute('aria-expanded', c ? 'false' : 'true'); t.setAttribute('aria-label', label); }
    var e = qs('.main-sidebar > .sh-edge-toggle');
    if (e) { e.setAttribute('aria-expanded', c ? 'false' : 'true'); e.setAttribute('aria-label', label); e.setAttribute('data-tip', label); }
  }
  function persist() {
    try {
      if (PERSIST && window.innerWidth > 767) {
        if (isCollapsed()) { sessionStorage.removeItem(KEY); } else { sessionStorage.setItem(KEY, '1'); }
      }
    } catch (x) { }
  }
  function buildEdgeToggle() {
    if (!EDGE_TOGGLE) { return; }
    var sb = qs('.main-sidebar');
    if (!sb || qs('.sh-edge-toggle', sb)) { return; }
    var a = document.createElement('a');
    a.href = '#';
    a.className = 'sh-edge-toggle';
    a.setAttribute('role', 'button');
    a.setAttribute('data-tip-pos', 'right');
    /* même langage graphique que le bouton de la top-bar : un panneau avec sa colonne et un chevron */
    a.innerHTML = '<svg viewBox="0 0 24 24" aria-hidden="true"><rect x="3.5" y="4.5" width="17" height="15" rx="4.2"/><path d="M9.5 4.5v15"/><path class="chev" d="m16.6 9.4-2.8 2.6 2.8 2.6"/></svg>';
    a.addEventListener('click', function (ev) {
      ev.preventDefault();
      var top = qs('.main-header .sidebar-toggle');
      if (top) { top.click(); }
      else { document.body.classList.toggle('sidebar-collapse'); persist(); syncAria(); }
    });
    sb.appendChild(a);
    syncAria();
  }
  document.addEventListener('click', function (e) {
    var t = e.target.closest ? e.target.closest('.sidebar-toggle') : null;
    if (t) { setTimeout(function () { persist(); syncAria(); }, 80); }
    var l = e.target.closest ? e.target.closest('a[href$="/logout"]') : null;
    if (l) { try { sessionStorage.removeItem(KEY); } catch (x) { } }
  }, true);

  /* ══ 4. INFO-BULLES « PORTAIL » ══════════════════════════════════════════════════════ */
  var tip, tipT, tipTarget, tipRaf;
  function ensureTip() {
    if (tip) { return tip; }
    tip = document.createElement('div');
    tip.id = 'sh-tip';
    tip.className = 'sh-tip';
    tip.setAttribute('role', 'tooltip');
    if (POPOVER) { tip.setAttribute('popover', 'manual'); }
    tip.innerHTML = '<span class="sh-tip-t"></span><i class="sh-tip-a"></i>';
    document.body.appendChild(tip);
    return tip;
  }
  function placeTip(el) {
    var r = el.getBoundingClientRect();
    if (!r.width && !r.height) { return false; }
    var vw = document.documentElement.clientWidth, vh = document.documentElement.clientHeight, gap = 13, m = 8;
    var tw = tip.offsetWidth, th = tip.offsetHeight;
    var side = el.getAttribute('data-tip-pos') || 'bottom';
    var fits = {
      bottom: r.bottom + gap + th <= vh - m, top: r.top - gap - th >= m,
      right: r.right + gap + tw <= vw - m,   left: r.left - gap - tw >= m
    };
    if (!fits[side]) { var alt = { bottom: 'top', top: 'bottom', right: 'left', left: 'right' }[side]; if (fits[alt]) { side = alt; } }
    var x, y, end = el.getAttribute('data-tip-align') === 'end';
    if (side === 'bottom' || side === 'top') {
      x = end ? r.right - tw + 8 : r.left + r.width / 2 - tw / 2;
      y = side === 'bottom' ? r.bottom + gap : r.top - gap - th;
    } else {
      x = side === 'right' ? r.right + gap : r.left - gap - tw;
      y = r.top + r.height / 2 - th / 2;
    }
    x = Math.max(m, Math.min(x, vw - m - tw));
    y = Math.max(m, Math.min(y, vh - m - th));
    var ax = (side === 'bottom' || side === 'top') ? Math.max(14, Math.min(r.left + r.width / 2 - x, tw - 14)) : 0;
    var ay = (side === 'left' || side === 'right') ? Math.max(12, Math.min(r.top + r.height / 2 - y, th - 12)) : 0;
    tip.style.setProperty('--x', Math.round(x) + 'px');
    tip.style.setProperty('--y', Math.round(y) + 'px');
    tip.style.setProperty('--ax', Math.round(ax) + 'px');
    tip.style.setProperty('--ay', Math.round(ay) + 'px');
    tip.setAttribute('data-side', side);
    return true;
  }
  function showTip(el) {
    var txt = el.getAttribute('data-tip');
    if (!txt) { return; }
    ensureTip();
    tipTarget = el;
    qs('.sh-tip-t', tip).textContent = txt;
    if (POPOVER) { try { tip.showPopover(); } catch (e) { } }
    tip.classList.remove('show');
    if (!placeTip(el)) { return; }
    el.setAttribute('aria-describedby', 'sh-tip');
    cancelAnimationFrame(tipRaf);
    tipRaf = requestAnimationFrame(function () { tip.classList.add('show'); });
  }
  function hideTip() {
    clearTimeout(tipT);
    if (!tip) { return; }
    tip.classList.remove('show');
    if (tipTarget) { tipTarget.removeAttribute('aria-describedby'); tipTarget = null; }
    var t = tip;
    setTimeout(function () { if (!t.classList.contains('show') && POPOVER) { try { t.hidePopover(); } catch (e) { } } }, 220);
  }
  function tipHost(e) { return e.target && e.target.closest ? e.target.closest('[data-tip]') : null; }
  document.addEventListener('pointerover', function (e) {
    if (e.pointerType === 'touch') { return; }
    var h = tipHost(e);
    if (!h || h === tipTarget) { return; }
    clearTimeout(tipT);
    tipT = setTimeout(function () { showTip(h); }, tipTarget ? 80 : 350);   /* « intention » de survol */
  }, true);
  document.addEventListener('pointerout', function (e) {
    var h = tipHost(e);
    if (!h) { return; }
    var to = e.relatedTarget;
    if (to && h.contains(to)) { return; }
    hideTip();
  }, true);
  document.addEventListener('focusin', function (e) { var h = tipHost(e); if (h) { clearTimeout(tipT); tipT = setTimeout(function () { showTip(h); }, 120); } });
  document.addEventListener('focusout', hideTip);
  document.addEventListener('pointerdown', hideTip, true);
  document.addEventListener('keydown', function (e) { if (e.key === 'Escape') { hideTip(); } }, true);
  window.addEventListener('scroll', hideTip, true);
  window.addEventListener('resize', hideTip);

  /* ══ 5. SOUS-MENU : cascade à l'ouverture ════════════════════════════════════════════ */
  function playTree(li) {
    if (fxLevel() === 'static') { return; }
    li.classList.remove('sh-opening');
    void li.offsetWidth;                                 /* relance l'animation */
    li.classList.add('sh-opening');
    clearTimeout(li.__shT);
    li.__shT = setTimeout(function () { li.classList.remove('sh-opening'); }, 2200);
  }
  function watchTree() {
    var menu = qs('.main-sidebar .sidebar-menu');
    if (!menu) { return; }
    qsa(':scope > li.treeview.menu-open', menu).forEach(function (li) { setTimeout(function () { playTree(li); }, 650); });
    new MutationObserver(function (muts) {
      muts.forEach(function (m) {
        var li = m.target;
        if (!li.classList || !li.classList.contains('treeview')) { return; }
        var was = (m.oldValue || '').split(/\s+/).indexOf('menu-open') > -1;
        if (!was && li.classList.contains('menu-open')) { playTree(li); }
      });
    }).observe(menu, { attributes: true, attributeFilter: ['class'], attributeOldValue: true, subtree: true });
  }

  /* ══ 6. PROJECTEUR : la lumière du survol suit le pointeur ═══════════════════════════ */
  var SPOT = '.sidebar-menu a, .main-header .navbar a.sh-act, .skin-switcher-btn, .sw-item, .ug-btn, .lf-tg, .lf-lng, .content-header > .breadcrumb > li, .sh-edge-toggle, .sidebar-toggle';
  var spotEl, spotEv, spotRaf;
  document.addEventListener('pointermove', function (e) {
    if (e.pointerType === 'touch' || fxLevel() !== 'full') { return; }
    var t = e.target.closest ? e.target.closest(SPOT) : null;
    if (!t) { return; }
    spotEl = t; spotEv = e;
    if (!spotRaf) {
      spotRaf = requestAnimationFrame(function () {
        spotRaf = 0;
        var r = spotEl.getBoundingClientRect();
        var x = spotEv.clientX - r.left, y = spotEv.clientY - r.top;
        spotEl.style.setProperty('--mx', Math.round(x) + 'px');
        spotEl.style.setProperty('--my', Math.round(y) + 'px');
        if (spotEl.matches('.sw-item') && r.width) {            /* relief 3D : cartes du sélecteur de thème */
          spotEl.style.setProperty('--ry', ((x / r.width - .5) * 11).toFixed(2) + 'deg');
          spotEl.style.setProperty('--rx', (-(y / r.height - .5) * 9).toFixed(2) + 'deg');
        }
      });
    }
  }, { passive: true });

  document.addEventListener('pointerout', function (e) {          /* la carte retombe à plat quand la souris la quitte */
    var t = e.target.closest ? e.target.closest('.sw-item') : null;
    if (t && !(e.relatedTarget && t.contains(e.relatedTarget))) { t.style.removeProperty('--rx'); t.style.removeProperty('--ry'); }
  }, true);

  /* ══ 7. FLYOUT · BADGES · FIL D'ARIANE ═══════════════════════════════════════════════ */
  document.addEventListener('mouseover', function (e) {
    if (!isCollapsed() || !e.target.closest) { return; }
    var li = e.target.closest('.sidebar-menu > li.treeview');
    if (!li || li.__shMeasured === window.innerHeight) { return; }
    requestAnimationFrame(function () {
      var m = li.querySelector(':scope > .treeview-menu');
      if (!m) { return; }
      var top = li.getBoundingClientRect().top + 2;
      var max = Math.max(180, window.innerHeight - top - 16) + 'px';
      li.style.setProperty('--sh-fly-max', max);
      m.style.setProperty('--sh-fly-max', max);
      li.__shMeasured = window.innerHeight;
    });
  });
  function watchBadge(el) {
    if (!el) { return; }
    var sync = function () { var v = (el.textContent || '').trim(); el.classList.toggle('is-zero', v === '' || v === '0'); };
    sync();
    new MutationObserver(sync).observe(el, { childList: true, characterData: true, subtree: true });
  }
  var CRUMB = [
    [/accueil|home|index|الرئيسية/i, 'home'],
    [/t[ée]l[ée]vers|upload|رفع/i, 'upload'],
    [/t[ée]l[ée]charg|download|تحميل/i, 'download'],
    [/agenda|calend|تقويم/i, 'calendar'],
    [/histori|history|سجل/i, 'clock'],
    [/avis|commentaire|feedback|comment/i, 'message'],
    [/fichier|file|ملف/i, 'file'],
    [/mot de passe|password|utilisateur|user|compte/i, 'user']
  ];
  function tagCrumbs() {
    var ol = qs('.content-header > .breadcrumb');
    if (!ol) { return; }
    Array.prototype.forEach.call(ol.children, function (li, i) {
      if (li.tagName !== 'LI') { return; }
      var t = (li.textContent || '').trim(), ico = i === 0 ? 'home' : 'dot';
      for (var k = 0; k < CRUMB.length; k++) { if (CRUMB[k][0].test(t)) { ico = CRUMB[k][1]; break; } }
      if (li.getAttribute('data-ico') !== ico) { li.setAttribute('data-ico', ico); }
    });
    ol.scrollLeft = ol.scrollWidth;                     /* piste défilante : on montre la page courante */
  }
  var crumbTimer;
  function watchCrumbs() {
    tagCrumbs();
    var root = qs('.content-wrapper') || document.body;
    new MutationObserver(function (muts) {
      for (var i = 0; i < muts.length; i++) {
        var m = muts[i], n = m.target;
        if (n.nodeType === 1 && (n.matches('.breadcrumb, .breadcrumb *, .content-header') || (m.addedNodes.length && n.closest && n.closest('.content-header')))) {
          clearTimeout(crumbTimer); crumbTimer = setTimeout(tagCrumbs, 60); return;
        }
      }
    }).observe(root, { childList: true, subtree: true });
  }

  /* ══ CASCADE : --i par élément (max 14) — les délais d'entrée en dépendent (skin-shell-clay.css) ══ */
  function indexCascade() {
    ['.main-sidebar .sidebar-menu > li', '.main-header .navbar .nav.navbar-nav > li', '.skin-switcher-dropdown .sw-item'].forEach(function (sel) {
      qsa(sel).forEach(function (el, i) { el.style.setProperty('--i', Math.min(i, 14)); });
    });
    qsa('.lf-tg').forEach(function (a) { a.setAttribute('aria-pressed', a.classList.contains('lf-tg--on') ? 'true' : 'false'); });
    qsa('.lf-lng').forEach(function (a) { a.setAttribute('aria-pressed', a.classList.contains('is-on') ? 'true' : 'false'); });
  }

  /* ══ INIT ════════════════════════════════════════════════════════════════════════════ */
  function init() {
    de.classList.add('sh-tips');                    /* les info-bulles CSS d'origine cèdent la place au portail */
    buildEdgeToggle();
    indexCascade();
    watchTree();
    watchCrumbs();
    syncAria();
    watchBadge(document.getElementById('snot'));
    watchBadge(document.getElementById('mailBadge'));
    requestAnimationFrame(function () {
      requestAnimationFrame(function () { document.body.classList.remove('ba-pre'); });
    });
    measureFps();
    setTimeout(showNotice, 1800);
  }
  if (document.readyState === 'loading') { document.addEventListener('DOMContentLoaded', init); } else { init(); }
})();
