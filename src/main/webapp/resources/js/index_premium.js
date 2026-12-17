/* ══════════════════════════════════════════════════════════════════════
   index_premium.js — Portail BA · Accueil premium
   Charger avec :  <h:outputScript name="index_premium.js" library="js" target="body"/>

   PRINCIPE : ce fichier ne remplace AUCUNE logique existante.
   • Le p:selectOneMenu #advanced2 (widgetVar selOneNature) reste la source
     de vérité → le sélecteur premium le pilote (PF('selOneNature').selectValue).
   • handleCompleteNew / handleComplete / handleMonthChang sont seulement
     ENVELOPPÉES (appel de l'original, puis rafraîchissement de l'UI).
   • Aucun élément <a> n'est créé ici (le JS historique colore tous les <a>
     dont le texte = « Jan », « 12 »…).
   ══════════════════════════════════════════════════════════════════════ */
(function (window, document, $) {
  'use strict';
  if (!$) { return; }

  var SELECT_ID = 'advanced2_input';
  var ALL_LABEL = 'Tous les rapports';
  /* diagnostic : console → localStorage.bhDebug='1' puis recharger (retirer : localStorage.removeItem('bhDebug')) */
  var DEBUG = false; try { DEBUG = window.localStorage.getItem('bhDebug') === '1'; } catch (e) { DEBUG = false; }

  /* classe CSS posée par le JS historique → lettres de couleur (b bleu · r rouge · g vert · o or) */
  var MAP = {
    blue: 'b', red50: 'r', red1: 'r', red2: 'r', orange: 'o', green: 'g', green1: 'g',
    red: 'rb', bluered: 'br', redorange: 'ro', orangeblue: 'ob', redgreen: 'rg', orangegreen: 'og', bluegreen: 'bg',
    orangebluered: 'obr', orangebluegreen: 'obg', orangeredgreen: 'org', redbluegreen: 'rbg'
  };

  var root, grid, observer, timer = null;
  var busy = 0, calDone = false, wrapped = false, spot = null;
  var comboOpen = false, hl = null;

  /* ── utilitaires ─────────────────────────────────────────────────── */
  function byId(id) { return document.getElementById(id); }
  function esc(s) { return String(s).replace(/[&<>"']/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]; }); }
  function norm(s) {
    s = String(s || '').toLowerCase();
    try { s = s.normalize('NFD').replace(/[\u0300-\u036f]/g, ''); } catch (e) { /* vieux navigateur */ }
    return s;
  }
  function cap(s) { return s ? s.charAt(0).toUpperCase() + s.slice(1) : s; }
  function setText(el, txt) { if (el && el.textContent !== txt) { el.textContent = txt; } }
  function raf(fn) { return (window.requestAnimationFrame || window.setTimeout)(fn, 16); }
  function colorSet(el) {
    var s = '', cl = (el.className || '').toString().split(/\s+/);
    for (var i = 0; i < cl.length; i++) { if (MAP[cl[i]]) { s += MAP[cl[i]]; } }
    return s;
  }

  /* ── HERO : date du jour, trame animée, halo souris ──────────────── */
  function initHero() {
    var t = byId('bhToday');
    if (t) {
      var n = new Date();
      var wd = n.toLocaleDateString('fr-FR', { weekday: 'long' });
      var my = n.toLocaleDateString('fr-FR', { month: 'long', year: 'numeric' });
      t.innerHTML = '<b>' + n.getDate() + '</b><div><span>' + esc(cap(wd)) + '</span><small>' + esc(my) + '</small></div>';
      t.setAttribute('datetime', n.getFullYear() + '-' + ('0' + (n.getMonth() + 1)).slice(-2) + '-' + ('0' + n.getDate()).slice(-2));
    }
    var art = byId('bhArt');
    if (art && !art.firstChild) {
      var h = '';
      for (var i = 0; i < 35; i++) {
        h += '<span class="bh-dot" style="--d:' + (((i % 7) + Math.floor(i / 7)) * 0.34).toFixed(2) + 's"></span>';
      }
      art.innerHTML = h;
    }
    var hero = root.querySelector('.bh-hero'), tick = false;
    if (hero) {
      hero.addEventListener('pointermove', function (e) {
        if (tick) { return; }
        tick = true;
        raf(function () {
          var r = hero.getBoundingClientRect();
          hero.style.setProperty('--mx', (e.clientX - r.left) + 'px');
          hero.style.setProperty('--my', (e.clientY - r.top) + 'px');
          tick = false;
        });
      });
    }
  }

  /* ── SÉLECTEUR DE RAPPORT (pilote #advanced2 / selOneNature) ─────── */
  var ICON_DOC = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M7 3h7l5 5v12a1 1 0 0 1-1 1H7a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1z"/><path d="M14 3v5h5"/><path d="M9 13h6M9 17h4"/></svg>';
  var ICON_ALL = '<svg viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="4" width="18" height="16" rx="3"/><path d="M3 9h18M8 4v5M16 4v5"/><path d="M8 14h3M13 14h3M8 17h3"/></svg>';
  var ICON_CK  = '<svg class="bh-opt-ck" viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12.5l4.2 4.2L19 7"/></svg>';

  function nativeSelect() { return byId(SELECT_ID); }
  function options() {
    var arr = [];
    $('#' + SELECT_ID + ' option').each(function (i) { arr.push({ i: i, v: this.value, t: $.trim($(this).text()) }); });
    return arr;
  }
  function selIndex() { var s = nativeSelect(); return s ? Math.max(0, s.selectedIndex) : 0; }

  function activeLabel() {
    var idx = selIndex(), opts = options();
    var rn = $.trim($('#newReport').val() || '');
    if (idx > 0) { return rn || (opts[idx] ? opts[idx].t : ALL_LABEL); }
    return (rn && rn.toLowerCase() !== 'vide') ? rn : ALL_LABEL;
  }

  function paintButton() {
    var val = byId('bhComboValue'); if (!val) { return; }
    var filtered = selIndex() > 0, label = activeLabel();
    setText(val, label);
    val.parentNode.parentNode.title = label;
    setText(byId('bhComboState'), filtered ? 'Calendrier filtré' : 'Vue globale');
    var c = byId('bhCombo'), x = byId('bhComboClear');
    if (c) { c.classList.toggle('is-filtered', filtered); }
    if (x) { x.classList.toggle('is-on', filtered); }
  }

  /* PF10 : PF('selOneNature').selectValue() plante tant que le panneau natif n'a pas été ouvert
     (this.items indéfini). On pilote donc directement le <select> natif : le p:ajax valueChange
     est attaché à son évènement « change », exactement comme avec l'ancien menu. */
  function commit(i) {
    var o = options()[i]; if (!o) { return; }
    closeCombo(true);
    var s = nativeSelect(); if (!s) { return; }
    if (s.selectedIndex !== i) {
      s.selectedIndex = i;
      $(s).trigger('change');
    }
    paintButton();
  }

  function highlight(label, q) {
    if (!q) { return esc(label); }
    var nl = norm(label), nq = norm(q), k = nl.indexOf(nq);
    if (k < 0 || nl.length !== label.length) { return esc(label); }
    return esc(label.slice(0, k)) + '<mark>' + esc(label.slice(k, k + q.length)) + '</mark>' + esc(label.slice(k + q.length));
  }

  function renderList(q) {
    var list = byId('bhComboList'); if (!list) { return; }
    var opts = options(), cur = selIndex(), nq = norm(q), html = '', shown = 0;
    for (var k = 0; k < opts.length; k++) {
      var it = opts[k], label = k === 0 ? ALL_LABEL : it.t;
      if (nq && norm(label).indexOf(nq) < 0) { continue; }
      shown++;
      html += '<li role="option" class="bh-opt' + (k === cur ? ' is-active' : '') + (k === 0 ? ' is-all' : '') + '" data-i="' + k + '" aria-selected="' + (k === cur) + '">' +
        '<span class="bh-opt-ico">' + (k === 0 ? ICON_ALL : ICON_DOC) + '</span>' +
        '<span class="bh-opt-t">' + (k === 0 ? esc(label) : highlight(label, q)) + '</span>' + ICON_CK + '</li>';
    }
    list.innerHTML = html || '<li class="bh-opt-empty">Aucun rapport ne correspond à « ' + esc(q) + ' »</li>';
    var total = Math.max(0, opts.length - 1);
    setText(byId('bhComboCount'), nq ? (Math.max(0, shown - (norm(ALL_LABEL).indexOf(nq) > -1 ? 1 : 0)) + ' résultat(s)') : (total + ' rapport' + (total > 1 ? 's' : '')));
    var start = list.querySelector('.is-active') || list.querySelector('.bh-opt[data-i]');
    setHl(start, true);
  }

  function setHl(el, scroll) {
    var list = byId('bhComboList'); if (!list) { return; }
    if (hl) { hl.classList.remove('is-hl'); }
    hl = el || null;
    if (!hl) { return; }
    hl.classList.add('is-hl');
    if (scroll) {
      var top = hl.offsetTop, bottom = top + hl.offsetHeight;
      if (top < list.scrollTop + 8) { list.scrollTop = top - 8; }
      else if (bottom > list.scrollTop + list.clientHeight - 8) { list.scrollTop = bottom - list.clientHeight + 8; }
    }
  }

  function openCombo() {
    var c = byId('bhCombo'); if (!c || comboOpen) { return; }
    comboOpen = true;
    c.classList.add('is-open');
    byId('bhComboBtn').setAttribute('aria-expanded', 'true');
    var s = byId('bhComboSearch'); s.value = '';
    renderList('');
    setTimeout(function () { try { s.focus({ preventScroll: true }); } catch (e) { s.focus(); } }, 30);
  }
  function closeCombo(focusBack) {
    var c = byId('bhCombo'); if (!c || !comboOpen) { return; }
    comboOpen = false;
    c.classList.remove('is-open');
    byId('bhComboBtn').setAttribute('aria-expanded', 'false');
    if (focusBack) { byId('bhComboBtn').focus(); }
  }

  function onSearchKey(e) {
    var list = byId('bhComboList'), items = list ? list.querySelectorAll('.bh-opt[data-i]') : [];
    var pos = -1, i;
    for (i = 0; i < items.length; i++) { if (items[i] === hl) { pos = i; break; } }
    if (e.key === 'ArrowDown') { e.preventDefault(); if (items.length) { setHl(items[Math.min(items.length - 1, pos + 1)], true); } }
    else if (e.key === 'ArrowUp') { e.preventDefault(); if (items.length) { setHl(items[Math.max(0, pos - 1)], true); } }
    else if (e.key === 'Enter') { e.preventDefault(); e.stopPropagation(); if (hl) { commit(+hl.getAttribute('data-i')); } }   /* jamais de submit du formulaire */
    else if (e.key === 'Tab') { closeCombo(false); }
  }

  function initCombo() {
    if (!byId('bhCombo')) { return; }
    $('#bhComboBtn').on('click', function (e) { e.preventDefault(); if (comboOpen) { closeCombo(true); } else { openCombo(); } })
      .on('keydown', function (e) { if (e.key === 'ArrowDown' && !comboOpen) { e.preventDefault(); openCombo(); } });
    $('#bhComboClear').on('click', function (e) { e.preventDefault(); e.stopPropagation(); commit(0); });
    $('#bhComboSearch').on('input', function () { renderList(this.value); }).on('keydown', onSearchKey);
    $('#bhComboList').on('click', '.bh-opt[data-i]', function () { commit(+this.getAttribute('data-i')); })
      .on('mousemove', '.bh-opt[data-i]', function () { if (hl !== this) { setHl(this, false); } });
    $('#bhScrim').on('click', function () { closeCombo(true); });
    $(document).on('mousedown.bh', function (e) { if (comboOpen && !$(e.target).closest('#bhCombo').length) { closeCombo(false); } })
      .on('keydown.bh', function (e) { if (e.key === 'Escape' && comboOpen) { closeCombo(true); } });
    paintButton();
  }

  /* ── LÉGENDE : compteurs du mois affiché + projecteur par couleur ─── */
  function refreshLegend() {
    var counts = { b: 0, r: 0, g: 0, o: 0 };
    $('#dateJ table td a').each(function () {
      var s = colorSet(this);
      for (var c in counts) { if (s.indexOf(c) > -1) { counts[c]++; } }
    });
    $('.bh-pill[data-c]').each(function () {
      var c = this.getAttribute('data-c'), n = counts[c] || 0, em = this.querySelector('.bh-pill-n');
      if (em) { setText(em, String(n)); em.classList.toggle('is-zero', n === 0); }
      this.title = n + ' jour' + (n > 1 ? 's' : '') + ' avec cette couleur ce mois-ci';
    });
  }
  function applySpot() {
    var $cells = $('#dateJ table td a, #dateP .ui-monthpicker-month');
    $cells.removeClass('bh-dim');
    var present = spot && $('.bh-pill[data-c="' + spot + '"]').length;
    if (!present) { spot = null; }
    $('.bh-pill[data-c]').each(function () {
      var on = !!spot && this.getAttribute('data-c') === spot;
      this.classList.toggle('is-on', on);
      this.setAttribute('aria-pressed', on ? 'true' : 'false');
    });
    if (!spot) { return; }
    $cells.each(function () { if (colorSet(this).indexOf(spot) < 0) { $(this).addClass('bh-dim'); } });
  }
  function initLegend() {
    $(document).on('click.bh', '.bh-pill[data-c]', function (e) {
      e.preventDefault();
      var c = this.getAttribute('data-c');
      spot = (spot === c) ? null : c;
      applySpot();
    });
  }

  /* ── Mise en page : colonne « années » + sous-titres + état vide ──── */
  function refreshRail() {
    var g = byId('grid1'), on = false;
    if (g && g.querySelector('.bh-tagtitle')) { on = window.getComputedStyle(g).display !== 'none'; }
    if (grid) { grid.classList.toggle('has-rail', on); }
  }
  function titleOf(sel) {
    var $t = $(sel + ' .ui-datepicker-title').first();
    if (!$t.length) { return ''; }
    var y = $t.find('select.ui-datepicker-year option:selected').text(), m = $t.find('select.ui-datepicker-month option:selected').text();
    var txt = (m || y) ? $.trim((m + ' ' + y)) : $.trim($t.text());
    return txt.replace(/\s+/g, ' ');
  }
  function refreshSubs() {
    var a = titleOf('#dateP'), b = titleOf('#dateJ');
    setText(byId('bhMonthSub'), a ? ('Année ' + a + ' · choisissez un mois') : 'Choisissez un mois');
    setText(byId('bhDaySub'), b ? (b + ' · cliquez un jour coloré') : 'Cliquez un jour coloré');
  }
  function refreshEmpty() {
    var e = byId('bhEmpty'); if (!e) { return; }
    var has = false;
    $('#dateP .ui-monthpicker-month, #dateJ table td a').each(function () { if (colorSet(this)) { has = true; return false; } });
    var show = calDone && busy === 0 && !has && $('#dateP').length > 0;
    e.classList.toggle('is-on', show);
    if (show) {
      var filtered = selIndex() > 0;
      setText(byId('bhEmptyT'), filtered ? 'Aucun téléversement pour ce rapport' : 'Aucun téléversement sur cette période');
      setText(byId('bhEmptyS'), filtered ? ('« ' + activeLabel() + ' » n’a pas de dépôt pour l’année affichée. Essayez une autre année ou affichez tous les rapports.') : 'Changez d’année ou choisissez un rapport.');
    }
  }

  /* ── Rafraîchissement central (anti-boucle : on déconnecte l'observer) ─ */
  function refresh() {
    if (observer) { observer.disconnect(); }
    try { paintButton(); refreshRail(); refreshLegend(); applySpot(); refreshSubs(); refreshEmpty(); }
    finally { observe(); }
  }
  function schedule() { clearTimeout(timer); timer = setTimeout(refresh, 70); }
  function observe() {
    if (!window.MutationObserver) { return; }
    if (!observer) { observer = new MutationObserver(schedule); }
    ['bhGrid', 'bhBar', 'formFiles'].forEach(function (id) { var n = byId(id); if (n) { observer.observe(n, { childList: true, subtree: true }); } });
  }

  /* ── Enveloppe (sans rien changer) des callbacks historiques ─────── */
  function wrapCallbacks() {
    ['handleCompleteNew', 'handleComplete', 'handleMonthChang'].forEach(function (name) {
      var orig = window[name];
      if (typeof orig !== 'function' || orig.__bh) { return; }
      var w = function () {
        if (DEBUG) { try { console.log('[bh]', name, 'status=' + arguments[1], 'args=', arguments[2]); } catch (e) { /* noop */ } }
        try { return orig.apply(this, arguments); }
        finally { calDone = true; schedule(); }
      };
      w.__bh = true;
      window[name] = w;
      wrapped = true;
    });
  }

  /* ── Indicateur de chargement Ajax ───────────────────────────────── */
  function initBusy() {
    if (DEBUG) { $(document).on('pfAjaxSend.bhdbg pfAjaxComplete.bhdbg pfAjaxError.bhdbg', function (e, xhr, opts) { try { console.log('[bh] ' + e.type, opts && opts.source ? (opts.source.id || opts.source) : ''); } catch (x) { /* noop */ } }); }
    $(document).on('pfAjaxSend.bh', function () { busy++; root.classList.add('is-busy'); })
      .on('pfAjaxComplete.bh pfAjaxError.bh', function () {
        busy = Math.max(0, busy - 1);
        if (!busy) { root.classList.remove('is-busy'); }
        if (!wrapped) { setTimeout(function () { calDone = true; schedule(); }, 400); }
        schedule();
      });
  }

  /* ── Démarrage ───────────────────────────────────────────────────── */
  function init() {
    root = byId('bhHome'); if (!root) { return; }
    grid = byId('bhGrid');
    initHero(); initCombo(); initLegend(); initBusy();
    wrapCallbacks(); observe(); refresh();
    $(window).on('load', function () { wrapCallbacks(); schedule(); });
  }
  $(init);

})(window, document, window.jQuery);
