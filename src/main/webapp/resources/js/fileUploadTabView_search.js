/* fileUploadTabView_search.js — recherche globale des rapports (nom / code) avec suggestions.
   Index lu depuis #fuIndex (rendu serveur). Aucun appel serveur. */
(function () {
  'use strict';
  function init() {
  var root = document.getElementById('fuSearch');
  if (!root) return;
  var input = root.querySelector('.fu-search-input'),
      panel = root.querySelector('.fu-search-panel'),
      clear = root.querySelector('.fu-search-clear');
  var DB = [], shown = [], active = -1, built = false;

  /* ── normalisation 1 caractère → 1 caractère (positions conservées pour le surlignage) ── */
  var SPECIAL = { 'œ': 'o', 'æ': 'a', 'ß': 's', 'ø': 'o', 'đ': 'd', 'ł': 'l', 'ı': 'i' };
  var LET = /[\p{L}\p{N}]/u;
  function norm1(str) {
    var out = '';
    for (var i = 0; i < str.length; i++) {
      var b = str.charAt(i).normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
      if (SPECIAL[b]) b = SPECIAL[b];
      out += (b && LET.test(b.charAt(0))) ? b.charAt(0) : ' ';
    }
    return out;
  }
  function expand(str) { return str.replace(/[œŒ]/g, 'oe').replace(/[æÆ]/g, 'ae').replace(/ß/g, 'ss'); }
  function norm2(str) { return norm1(expand(str)); }   /* pour la comparaison seulement (œ → oe) */
  function esc(s) { return String(s).replace(/[&<>"']/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]; }); }
  function txt(el, sel) { var n = el.querySelector(sel); return n ? n.textContent.replace(/\s+/g, ' ').trim() : ''; }
  function visible(el) { return el.offsetParent !== null; }

  /* ── index ── */
  function build() {
    DB = [].slice.call(document.querySelectorAll('#fuIndex .fu-idx')).map(function (el) {
      var icon = el.querySelector('.ftype-icon');
      var name = txt(el, '.x-name'), code = txt(el, '.x-code');
      return {
        tab: parseInt(el.getAttribute('data-tab'), 10), sec: el.getAttribute('data-sec') || '', echId: el.getAttribute('data-ech-id') || '',
        name: name, n1: norm1(name), n2: norm2(name), code: code, c1: norm1(code).replace(/\s+/g, ''),
        nat: txt(el, '.x-nat'), ech: txt(el, '.x-ech'),
        icon: icon ? icon.outerHTML.replace(/\sid="[^"]*"/g, '') : ''
      };
    });
    built = true;
    var n = DB.length;
    input.placeholder = n ? 'Rechercher parmi ' + n + (n > 1 ? ' rapports' : ' rapport') + ' — par nom ou par code…' : 'Aucun rapport disponible';
  }

  /* ── score : code exact > début de code > nom ── */
  function score(rec, tokens) {
    var qc = tokens.join(''), s = 0;
    if (rec.c1 && rec.c1 === qc) return 1000;
    if (rec.c1 && tokens.length === 1 && rec.c1.indexOf(qc) === 0) return 800;
    function has(t) { return rec.n1.indexOf(t) !== -1 || rec.n2.indexOf(t) !== -1; }
    function word(t) { return (' ' + rec.n1).indexOf(' ' + t) !== -1 || (' ' + rec.n2).indexOf(' ' + t) !== -1; }
    if (tokens.every(has)) {
      s = 300;
      var f = tokens[0];
      if (rec.n1.replace(/^\s+/, '').indexOf(f) === 0 || rec.n2.replace(/^\s+/, '').indexOf(f) === 0) s += 120;
      tokens.forEach(function (t) { if (word(t)) s += 40; });
      return s + Math.max(0, 20 - Math.floor(rec.n1.length / 10));
    }
    if (rec.c1 && tokens.length === 1 && rec.c1.indexOf(qc) !== -1) return 200;
    return 0;
  }

  /* ── surlignage insensible aux accents ── */
  function mark(orig, norm, tokens) {
    var rng = [];
    tokens.forEach(function (t) {
      var i = (' ' + norm).indexOf(' ' + t); i = i === -1 ? norm.indexOf(t) : i;
      if (i !== -1) rng.push([i, i + t.length]);
    });
    if (!rng.length) return esc(orig);
    rng.sort(function (a, b) { return a[0] - b[0]; });
    var merged = [rng[0]];
    for (var k = 1; k < rng.length; k++) {
      var last = merged[merged.length - 1];
      if (rng[k][0] <= last[1]) last[1] = Math.max(last[1], rng[k][1]); else merged.push(rng[k]);
    }
    var out = '', pos = 0;
    merged.forEach(function (r) { out += esc(orig.slice(pos, r[0])) + '<mark>' + esc(orig.slice(r[0], r[1])) + '</mark>'; pos = r[1]; });
    return out + esc(orig.slice(pos));
  }

  /* ── rendu ── */
  function render(q) {
    var tokens = norm1(expand(q)).split(/\s+/).filter(Boolean);
    if (!tokens.length) { shown = []; close(); return; }
    shown = DB.map(function (r) { return { r: r, s: score(r, tokens) }; })
              .filter(function (x) { return x.s > 0; })
              .sort(function (a, b) { return b.s - a.s || a.r.name.localeCompare(b.r.name, 'fr'); })
              .slice(0, 40).map(function (x) { return x.r; });
    var h = '';
    if (!shown.length) {
      h = '<div class="fu-sres-empty"><span class="fu-sres-ico"></span><b>Aucun rapport ne correspond à « ' + esc(q.trim()) + ' »</b>' +
          '<span>Vérifiez l’orthographe ou essayez le code du rapport.</span></div>';
    } else {
      h = '<div class="fu-search-head"><span>' + shown.length + (shown.length > 1 ? ' rapports trouvés' : ' rapport trouvé') +
          '</span><span class="fu-search-keys"><kbd>↑</kbd><kbd>↓</kbd> naviguer <kbd>↵</kbd> choisir <kbd>esc</kbd></span></div>';
      shown.forEach(function (r, i) {
        h += '<div class="fu-sug ' + esc(r.sec) + '" role="option" data-i="' + i + '">' +
             '<span class="fu-sug-ico">' + r.icon + '</span>' +
             '<span class="fu-sug-main"><span class="fu-sug-name">' + mark(r.name, r.n1, tokens) + '</span>' +
             '<span class="fu-sug-meta"><span class="fu-sug-sec"><i></i><b>' + esc(r.nat) + '</b></span>' +
             (r.ech ? '<span class="badge-echeancier badge-' + esc(r.echId) + '">' + esc(r.ech) + '</span>' : '') +
             (r.code ? '<span class="fu-sug-code">' + esc(r.code) + '</span>' : '') + '</span></span>' +
             '<span class="fu-sug-go"></span></div>';
      });
    }
    panel.innerHTML = h;
    active = shown.length ? 0 : -1;
    paint();
    open();
  }
  function paint() {
    [].forEach.call(panel.querySelectorAll('.fu-sug'), function (el, i) { el.classList.toggle('is-active', i === active); });
    var a = panel.querySelector('.fu-sug.is-active');
    if (a && a.scrollIntoView) a.scrollIntoView({ block: 'nearest' });
  }
  function open() { panel.classList.add('is-open'); input.setAttribute('aria-expanded', 'true'); }
  function close() { panel.classList.remove('is-open'); input.setAttribute('aria-expanded', 'false'); }
  function grow() {
    var n = input.value.length;
    root.classList.toggle('has-text', n > 0);
    if (n) root.style.setProperty('--sw', Math.min(900, 720 + n * 8) + 'px'); else root.style.removeProperty('--sw');
  }

  /* ── choix : on bascule sur le secteur, on descend, on met le rapport en évidence ── */
  function choose(i) {
    var rec = shown[i]; if (!rec) return;
    close(); input.value = rec.name; grow(); input.blur();
    var lis = [].slice.call(document.querySelectorAll('#tabViewId > .ui-tabs-nav > li'));
    var cur = lis.findIndex(function (l) { return l.classList.contains('ui-state-active'); });
    if (rec.tab !== cur) {
      if (window.PF && PF('tabNat') && PF('tabNat').select) PF('tabNat').select(rec.tab);
      else if (lis[rec.tab]) lis[rec.tab].click();
    }
    wait(rec, 0);
  }
  function findItem(rec) {
    var lis = document.querySelectorAll('#tabViewId > .ui-tabs-nav > li');
    if (lis[rec.tab] && !lis[rec.tab].classList.contains('ui-state-active')) return null;
    var items = [].slice.call(document.querySelectorAll('#tabViewId .ui-tabs-panel .ui-selectlistbox-item')).filter(visible), fallback = null;
    for (var k = 0; k < items.length; k++) {
      if (norm1(txt(items[k], '.fileBackN')) !== rec.n1) continue;
      if (!rec.ech || norm1(txt(items[k], '.badge-echeancier')) === norm1(rec.ech)) return items[k];
      fallback = fallback || items[k];
    }
    return fallback;
  }
  function wait(rec, n) {
    var it = findItem(rec);
    if (it) return reveal(it);
    if (n < 60) setTimeout(function () { wait(rec, n + 1); }, 120);
  }
  function reveal(it) {
    setTimeout(function () {
      var heads = [].slice.call(document.querySelectorAll('#tabViewId .fu-reports-head')).filter(visible),
          y0 = window.pageYOffset, itTop = it.getBoundingClientRect().top + y0, h = window.innerHeight,
          yList = heads[0] ? heads[0].getBoundingClientRect().top + y0 - 84 : itTop - 160,
          y = (itTop - yList > h * 0.7) ? itTop - h * 0.38 : yList;
      window.scrollTo({ top: Math.max(0, y), behavior: 'smooth' });
      it.classList.add('fu-found');
      setTimeout(function () { it.classList.remove('fu-found'); }, 3400);
    }, 380);
  }

  /* ── événements ── */
  input.addEventListener('focus', function () { if (!built) build(); if (input.value.trim()) render(input.value); });
  input.addEventListener('input', function () { if (!built) build(); grow(); render(input.value); });
  input.addEventListener('keydown', function (e) {
    if (e.key === 'ArrowDown') { e.preventDefault(); if (shown.length) { if (!panel.classList.contains('is-open')) open(); active = (active + 1) % shown.length; paint(); } }
    else if (e.key === 'ArrowUp') { e.preventDefault(); if (shown.length) { active = (active - 1 + shown.length) % shown.length; paint(); } }
    else if (e.key === 'Enter') { e.preventDefault(); if (active > -1) choose(active); }
    else if (e.key === 'Escape') { if (panel.classList.contains('is-open')) close(); else { input.value = ''; grow(); } }
    else if (e.key === 'Tab') close();
  });
  panel.addEventListener('pointerdown', function (e) { e.preventDefault(); });
  panel.addEventListener('mouseover', function (e) {
    var el = e.target.closest && e.target.closest('.fu-sug'); if (!el) return;
    var i = +el.getAttribute('data-i'); if (i !== active) { active = i; [].forEach.call(panel.querySelectorAll('.fu-sug'), function (x, k) { x.classList.toggle('is-active', k === i); }); }
  });
  panel.addEventListener('click', function (e) { var el = e.target.closest && e.target.closest('.fu-sug'); if (el) choose(+el.getAttribute('data-i')); });
  clear.addEventListener('click', function () { input.value = ''; grow(); close(); input.focus(); });
  document.addEventListener('pointerdown', function (e) { if (!root.contains(e.target)) close(); });
  document.addEventListener('keydown', function (e) {
    if (e.key !== '/' || e.ctrlKey || e.metaKey || e.altKey) return;
    var t = e.target, tag = t && t.tagName;
    if (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT' || (t && t.isContentEditable)) return;
    e.preventDefault(); input.focus();
  });
  build();
  }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init); else init();
})();

/* ── cartes rapport : halo lumineux + léger relief 3D au survol (souris uniquement) ── */
(function () {
  'use strict';
  if (window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;
  var ROW = '#tabViewId .ui-selectlistbox-item';
  document.addEventListener('pointermove', function (e) {
    if (e.pointerType !== 'mouse') return;
    var row = e.target.closest && e.target.closest(ROW); if (!row) return;
    var r = row.getBoundingClientRect(), px = (e.clientX - r.left) / r.width, py = (e.clientY - r.top) / r.height;
    row.style.setProperty('--mx', (px * 100) + '%'); row.style.setProperty('--my', (py * 100) + '%');
    row.style.setProperty('--rx', ((0.5 - py) * 4.5) + 'deg'); row.style.setProperty('--ry', ((px - 0.5) * 6) + 'deg');
  }, { passive: true });
  document.addEventListener('pointerout', function (e) {
    var row = e.target.closest && e.target.closest(ROW);
    if (!row || row.contains(e.relatedTarget)) return;
    row.style.removeProperty('--mx'); row.style.removeProperty('--my');
    row.style.setProperty('--rx', '0deg'); row.style.setProperty('--ry', '0deg');
  });
})();
