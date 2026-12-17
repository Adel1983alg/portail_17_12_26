/* ════════════════════════════════════════════════════════════════════════
   login_wow.js — couche premium ADDITIVE (login_wow.xhtml uniquement)
   Ne remplace aucun script existant : construit des décorations, met à jour
   deux variables CSS (--wow-sp, --wt) et s'efface si basse performance.
   ES5 défensif, aucun conflit avec BM_Build / login.js.
   ════════════════════════════════════════════════════════════════════════ */
(function () {
  'use strict';

  var html = document.documentElement;
  if (!html || !document.body) return;
  if (window.__baWowInit) return;

  /* Mode « connexion seule » (navigateur très ancien) : on ne touche à rien. */
  try {
    if (html.className.indexOf('bm-login-only') !== -1) return;
  } catch (e) { return; }

  /* ── détection : mouvement réduit + basse performance (déjà calculés par la page) ── */
  var RED = false, LOW = false;
  try {
    RED = !!(window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches);
  } catch (e) { RED = false; }
  try {
    LOW = /low-power|perf-low/.test(html.className) ||
      !!(window.__perf && (window.__perf.low === true || window.__perf.level === 'low'));
  } catch (e) { LOW = false; }

  var LITE = RED || LOW;

  try {
    html.classList.add('wow-on');
    if (LITE) html.classList.add('wow-lite');
  } catch (e) { return; }

  window.__baWowInit = 1;

  /* ── helpers ─────────────────────────────────────────────────────────── */
  var raf = window.requestAnimationFrame || function (fn) { return window.setTimeout(fn, 16); };
  var caf = window.cancelAnimationFrame || window.clearTimeout;
  function mk(tag, cls) {
    var n = document.createElement(tag);
    if (cls) n.className = cls;
    return n;
  }
  function clamp(v, a, b) { return v < a ? a : (v > b ? b : v); }
  function smooth(t) { t = clamp(t, 0, 1); return t * t * (3 - 2 * t); }

  /* ── 1. barre de progression de lecture ──────────────────────────────── */
  var bar = null;
  try {
    bar = mk('div');
    bar.id = 'wow-progress';
    bar.setAttribute('aria-hidden', 'true');
    bar.appendChild(mk('span'));
    document.body.appendChild(bar);
  } catch (e) { bar = null; }

  /* ── 2. plan technique crème (SVG, même viewBox que le diagramme) ─────── */
  function blueprintMarkup() {
    var s = '<svg viewBox="0 0 800 448" preserveAspectRatio="xMidYMid meet" aria-hidden="true" focusable="false">';
    var i, x, y, a, r1, r2, x1, y1, x2, y2;

    s += '<g class="wow-bp-faint">';
    for (x = 80; x < 800; x += 80) s += '<line x1="' + x + '" y1="6" x2="' + x + '" y2="442"/>';
    for (y = 56; y < 448; y += 56) s += '<line x1="6" y1="' + y + '" x2="794" y2="' + y + '"/>';
    s += '</g>';

    s += '<g class="wow-bp-line">';
    s += '<circle class="wow-bp-orbit" cx="400" cy="224" r="206"/>';
    s += '<circle cx="400" cy="224" r="164" stroke-dasharray="3 9"/>';
    s += '<circle cx="400" cy="224" r="118"/>';
    s += '<ellipse cx="400" cy="330" rx="196" ry="52" stroke-dasharray="5 10"/>';
    s += '<path d="M40 224H170M630 224H760"/>';
    s += '<path d="M400 16V62M400 386V432"/>';
    s += '<path d="M244 74L556 374M556 74L244 374" opacity=".55"/>';
    s += '<path d="M116 78v22M105 89h22M684 78v22M673 89h22M116 348v22M105 359h22M684 348v22M673 359h22"/>';
    s += '<circle cx="547" cy="224" r="28" stroke-dasharray="2 5"/>';
    s += '</g>';

    s += '<g class="wow-bp-tick">';
    for (i = 0; i < 32; i++) {
      a = i * Math.PI / 16;
      r1 = 194;
      r2 = (i % 4 === 0) ? 213 : 202;
      x1 = 400 + Math.cos(a) * r1; y1 = 224 + Math.sin(a) * r1;
      x2 = 400 + Math.cos(a) * r2; y2 = 224 + Math.sin(a) * r2;
      s += '<line x1="' + x1.toFixed(1) + '" y1="' + y1.toFixed(1) + '" x2="' + x2.toFixed(1) + '" y2="' + y2.toFixed(1) + '"/>';
    }
    var cross = [[120, 103.2], [120, 224], [120, 344.8], [299.2, 224], [356, 224], [452.8, 224], [547, 224], [650, 224]];
    for (i = 0; i < cross.length; i++) {
      x = cross[i][0]; y = cross[i][1];
      s += '<path d="M' + (x - 4) + ' ' + y + 'H' + (x + 4) + 'M' + x + ' ' + (y - 4) + 'V' + (y + 4) + '"/>';
    }
    s += '</g>';

    s += '<g class="wow-bp-dots">';
    s += '<circle cx="400" cy="224" r="2.6"/>';
    s += '<circle cx="356" cy="224" r="2"/>';
    s += '<circle cx="452.8" cy="224" r="2"/>';
    s += '<circle cx="547" cy="224" r="2"/>';
    s += '</g>';

    s += '</svg>';
    return s;
  }

  /* ── 3. construction de la scène héro ────────────────────────────────── */
  var hero = document.querySelector('.hero-visual');
  var wrap = hero ? hero.querySelector('.net-wrap') : null;

  function buildScene() {
    if (!wrap) return;

    try { wrap.classList.add('wow-scene'); } catch (e) {}

    if (!wrap.querySelector('.wow-blueprint-wrap')) {
      var bp = mk('div', 'wow-blueprint-wrap');
      bp.setAttribute('aria-hidden', 'true');
      try { bp.innerHTML = blueprintMarkup(); } catch (e) { bp = null; }
      if (bp) wrap.appendChild(bp);
    }

    if (!wrap.querySelector('.wow-dais')) {
      var dais = mk('div', 'wow-dais');
      dais.setAttribute('aria-hidden', 'true');
      wrap.appendChild(dais);
    }

    if (!LITE && !wrap.querySelector('.wow-hub-orbit')) {
      var orbit = mk('div', 'wow-hub-orbit');
      orbit.setAttribute('aria-hidden', 'true');
      orbit.appendChild(mk('i'));
      orbit.appendChild(mk('i'));
      orbit.appendChild(mk('i'));
      wrap.appendChild(orbit);
    }

    if (!LITE && !wrap.querySelector('.wow-sparks')) {
      var sparks = mk('div', 'wow-sparks');
      sparks.setAttribute('aria-hidden', 'true');
      var pts = [
        ['14%', '16%', '0s', '9s', '2.4px'],
        ['86%', '22%', '-2.4s', '10.5s', '2px'],
        ['24%', '80%', '-4.1s', '8.6s', '2.2px'],
        ['74%', '86%', '-1.6s', '11.4s', '2.6px'],
        ['49%', '6%', '-6.2s', '9.8s', '2px'],
        ['7%', '58%', '-3.3s', '12s', '1.8px'],
        ['93%', '60%', '-7.1s', '10.2s', '2.2px'],
        ['45%', '93%', '-5.2s', '9.2s', '1.9px']
      ];
      for (var p = 0; p < pts.length; p++) {
        var dot = mk('i');
        dot.style.setProperty('--x', pts[p][0]);
        dot.style.setProperty('--y', pts[p][1]);
        dot.style.setProperty('--delay', pts[p][2]);
        dot.style.setProperty('--dur', pts[p][3]);
        dot.style.setProperty('--s', pts[p][4]);
        sparks.appendChild(dot);
      }
      wrap.appendChild(sparks);
    }

    /* reflets + halos de cœur sur chaque pastille */
    var chips = wrap.querySelectorAll('.net-node-chip');
    for (var c = 0; c < chips.length; c++) {
      var chip = chips[c];
      if (!chip.querySelector('.wow-shine')) {
        var sh = mk('span', 'wow-shine');
        sh.setAttribute('aria-hidden', 'true');
        chip.appendChild(sh);
      }
      var core = chip.querySelector('.net-core');
      if (core && !LITE && !core.querySelector('.wow-core-halo')) {
        var halo = mk('span', 'wow-core-halo');
        halo.setAttribute('aria-hidden', 'true');
        core.insertBefore(halo, core.firstChild);
      }
    }
  }

  try { buildScene(); } catch (e) {}

  /* ── 4. titres de section : écho + jauge de révélation ───────────────── */
  var titles = [];
  try {
    titles = [].slice.call(document.querySelectorAll(
      '#stats-section h2,#features-section h2,.process-title,.banks-title,.hero-title-login'
    ));
  } catch (e) { titles = []; }

  function prepTitles() {
    for (var i = 0; i < titles.length; i++) {
      var h = titles[i];
      if (!h) continue;

      if (!h.classList.contains('wow-tt')) {
        try { h.classList.add('wow-tt'); } catch (e) {}
      }

      if (!h.getAttribute('data-wow-echo')) {
        var txt = (h.textContent || '').replace(/\s+/g, ' ').replace(/^ +| +$/g, '');
        if (txt && txt.length <= 70) {
          try { h.setAttribute('data-wow-echo', txt); } catch (e) {}
        }
      }

      if (!h.querySelector('.wow-tt-line')) {
        var line = mk('span', 'wow-tt-line');
        line.setAttribute('aria-hidden', 'true');
        h.appendChild(line);
      }

      try {
        if (h.parentNode && h.parentNode.classList) h.parentNode.classList.add('wow-tt-host');
      } catch (e) {}

      try { h.style.setProperty('--wt', '1'); } catch (e) {}
    }
  }
  try { prepTitles(); } catch (e) {}

  /* ── 5. mise à jour au scroll : progression + titres ─────────────────── */
  function updateProgress() {
    var doc = document.documentElement;
    var body = document.body;
    var max = Math.max(doc.scrollHeight, body.scrollHeight) - (window.innerHeight || doc.clientHeight || 0);
    var y = window.pageYOffset || doc.scrollTop || body.scrollTop || 0;
    var p = max > 0 ? clamp(y / max, 0, 1) : 0;
    try { doc.style.setProperty('--wow-sp', p.toFixed(4)); } catch (e) {}
  }

  function updateTitles() {
    if (LITE || !titles.length) return;
    var vh = window.innerHeight || 900;
    for (var i = 0; i < titles.length; i++) {
      var h = titles[i];
      if (!h) continue;

      var e;
      if (typeof h.__bt === 'number' && isFinite(h.__bt)) {
        e = h.__bt; /* parfaitement synchronisé avec l'entrée existante */
      } else {
        var r = h.getBoundingClientRect();
        e = smooth((vh * 0.96 - r.top) / (vh * 0.56));
      }

      try { h.style.setProperty('--wt', e.toFixed(3)); } catch (err) {}
    }
  }

  function updateAll() {
    try { updateProgress(); } catch (e) {}
    try { updateTitles(); } catch (e) {}
  }

  var queued = false;
  function queue() {
    if (queued) return;
    queued = true;
    raf(function () { queued = false; updateAll(); });
  }

  try {
    window.addEventListener('scroll', queue, { passive: true });
    window.addEventListener('resize', queue, { passive: true });
  } catch (e) {
    try { window.addEventListener('scroll', queue, false); } catch (e2) {}
  }

  /* état initial + recalage après chargement des polices */
  updateAll();
  try { window.setTimeout(updateAll, 120); } catch (e) {}
  try { window.setTimeout(updateAll, 900); } catch (e) {}
  try { window.addEventListener('load', function () { window.setTimeout(updateAll, 350); }); } catch (e) {}

  /* ── 6. parallaxe pointeur (fine pointer uniquement, désactivée en lite) ── */
  try {
    var fine = !LITE && (!window.matchMedia || window.matchMedia('(pointer: fine)').matches);
    if (hero && fine && !RED) {
      var pm = false, nx = 0, ny = 0;
      hero.addEventListener('pointermove', function (ev) {
        try {
          var b = hero.getBoundingClientRect();
          if (!b.width || !b.height) return;
          nx = ((ev.clientX - b.left) / b.width - .5) * 2;
          ny = ((ev.clientY - b.top) / b.height - .5) * 2;
          nx = clamp(nx, -1, 1); ny = clamp(ny, -1, 1);
          if (pm) return;
          pm = true;
          raf(function () {
            pm = false;
            hero.style.setProperty('--wow-px', nx.toFixed(3));
            hero.style.setProperty('--wow-py', ny.toFixed(3));
          });
        } catch (e) {}
      }, { passive: true });

      hero.addEventListener('pointerleave', function () {
        try {
          hero.style.setProperty('--wow-px', '0');
          hero.style.setProperty('--wow-py', '0');
        } catch (e) {}
      }, { passive: true });
    }
  } catch (e) {}

  /* ── 7. pause des animations décoratives hors écran ──────────────────── */
  try {
    if (wrap && !LITE && 'IntersectionObserver' in window) {
      var io = new IntersectionObserver(function (entries) {
        for (var i = 0; i < entries.length; i++) {
          var on = entries[i].isIntersecting;
          try { wrap.classList.toggle('wow-offscreen', !on); } catch (e) {}
        }
      }, { threshold: 0.01 });
      io.observe(hero || wrap);
    }
  } catch (e) {}

  /* ── 8. reprise douce quand l'onglet redevient visible ───────────────── */
  try {
    document.addEventListener('visibilitychange', function () {
      if (!document.hidden) {
        try { caf(0); } catch (e) {}
        updateAll();
      }
    });
  } catch (e) {}

})();
