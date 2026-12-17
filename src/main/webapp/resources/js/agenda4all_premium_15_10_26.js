/* ═══════════════════════════════════════════════════════════════════
   agenda4all_premium.js (v1)
   - Carrousel de cartes banques : pilote le p:selectOneMenu (widgetVar="orgMenu")
     => le p:ajax valueChange / handlevalueChange / refetchEvents restent INCHANGÉS.
   - Légende interactive (filtre par état) + compteurs du mois affiché.
   Aucune dépendance externe (jQuery de PrimeFaces uniquement).
   ═══════════════════════════════════════════════════════════════════ */
(function (w, d) {
  'use strict';
  var $ = w.jQuery;
  if (!$) { return; }

  function fold(s) {
    s = (s || '').toString().toLowerCase();
    return s.normalize ? s.normalize('NFD').replace(/[\u0300-\u036f]/g, '') : s;
  }
  function menu() { try { return w.PF && w.PF('orgMenu'); } catch (e) { return null; } }

  /* ───────── 1. Carrousel de banques ───────── */
  var root, track, cards, nav, current, searchInput;

  function setActive(card, scroll) {
    cards.forEach(function (c) { c.classList.remove('is-active'); c.setAttribute('aria-pressed', 'false'); });
    if (!card) { track.classList.remove('has-active'); if (current) { current.innerHTML = ''; } return; }
    card.classList.add('is-active');
    card.setAttribute('aria-pressed', 'true');
    track.classList.add('has-active');
    if (current) { current.innerHTML = 'Banque active : <b></b>'; current.querySelector('b').textContent = card.getAttribute('data-name'); }
    if (scroll !== false) { centerCard(card); }
  }

  function centerCard(card) {
    var left = card.offsetLeft - (track.clientWidth - card.offsetWidth) / 2;
    track.scrollTo ? track.scrollTo({ left: left, behavior: 'smooth' }) : (track.scrollLeft = left);
  }

  function pick(card) {
    var m = menu();
    if (!m) { return; }
    var name = card.getAttribute('data-name'), idx = -1;
    m.options.each(function (i) { if ($.trim($(this).text()) === name) { idx = i; return false; } });
    if (idx < 0) { idx = parseInt(card.getAttribute('data-idx'), 10) + 1; }   // +1 : item « Selectionner la Banque »
    setActive(card);
    m.selectItem(m.items.eq(idx));      // déclenche le p:ajax valueChange existant
  }

  function syncFromMenu() {
    var m = menu();
    if (!m || !m.input || !m.input[0]) { return; }
    var opt = m.input[0].options[m.input[0].selectedIndex];
    var name = opt ? $.trim(opt.text) : '';
    var found = null;
    cards.forEach(function (c) { if (c.getAttribute('data-name') === name && name) { found = c; } });
    setActive(found, true);
  }

  function updateNav() {
    if (!nav) { return; }
    var max = track.scrollWidth - track.clientWidth - 2;
    nav.prev.disabled = track.scrollLeft <= 2;
    nav.next.disabled = track.scrollLeft >= max;
  }

  function filterCards(q) {
    q = fold(q).trim();
    var shown = 0;
    cards.forEach(function (c) {
      var ok = !q || fold(c.getAttribute('data-name')).indexOf(q) !== -1;
      c.classList.toggle('is-hidden', !ok);
      if (ok) { shown++; }
    });
    root.classList.toggle('is-empty', shown === 0);
    track.scrollLeft = 0;
    updateNav();
  }

  function initOrgs() {
    root = d.querySelector('.ba-orgs');
    if (!root) { return; }
    track = root.querySelector('.ba-orgs-track');
    cards = [].slice.call(root.querySelectorAll('.ba-org-card'));
    current = root.querySelector('.ba-orgs-current');
    searchInput = root.querySelector('.ba-orgs-search input');
    var prev = root.querySelector('[data-nav="prev"]'), next = root.querySelector('[data-nav="next"]');
    nav = (prev && next) ? { prev: prev, next: next } : null;

    // initiales de repli si le logo est introuvable
    cards.forEach(function (c) {
      var ini = c.querySelector('.ba-org-ini');
      if (ini) {
        var parts = (c.getAttribute('data-name') || '').split(/[\s\-']+/).filter(Boolean);
        ini.textContent = ((parts[0] || '').charAt(0) + (parts[1] || '').charAt(0)).toUpperCase();
      }
      var img = c.querySelector('img');
      if (img && img.complete && img.naturalWidth === 0) { c.querySelector('.ba-org-logo').classList.add('is-noimg'); }
    });

    // clic (délégation) + clavier
    root.addEventListener('click', function (e) {
      var c = e.target.closest ? e.target.closest('.ba-org-card') : null;
      if (c) { pick(c); }
    });
    track.addEventListener('keydown', function (e) {
      if (e.key !== 'ArrowRight' && e.key !== 'ArrowLeft') { return; }
      var vis = cards.filter(function (c) { return !c.classList.contains('is-hidden'); });
      var i = vis.indexOf(d.activeElement);
      if (i < 0) { return; }
      var n = vis[i + (e.key === 'ArrowRight' ? 1 : -1)];
      if (n) { n.focus(); centerCard(n); e.preventDefault(); }
    });

    // flèches + molette verticale → défilement horizontal
    if (nav) {
      var step = function () { return Math.max(240, track.clientWidth * 0.8); };
      nav.prev.addEventListener('click', function () { track.scrollBy({ left: -step(), behavior: 'smooth' }); });
      nav.next.addEventListener('click', function () { track.scrollBy({ left: step(), behavior: 'smooth' }); });
    }
    track.addEventListener('scroll', function () { w.requestAnimationFrame(updateNav); }, { passive: true });
    w.addEventListener('resize', updateNav);

    // inclinaison 3D + reflet (souris uniquement)
    if (w.matchMedia && w.matchMedia('(hover:hover)').matches) {
      track.addEventListener('pointermove', function (e) {
        var c = e.target.closest ? e.target.closest('.ba-org-card') : null;
        if (!c || c.classList.contains('is-active')) { return; }
        var r = c.getBoundingClientRect(), px = (e.clientX - r.left) / r.width, py = (e.clientY - r.top) / r.height;
        c.style.setProperty('--ry', ((px - .5) * 12).toFixed(2) + 'deg');
        c.style.setProperty('--rx', ((.5 - py) * 10).toFixed(2) + 'deg');
        c.style.setProperty('--mx', (px * 100).toFixed(1) + '%');
        c.style.setProperty('--my', (py * 100).toFixed(1) + '%');
      });
      track.addEventListener('pointerout', function (e) {
        var c = e.target.closest ? e.target.closest('.ba-org-card') : null;
        if (c) { c.style.setProperty('--rx', '0deg'); c.style.setProperty('--ry', '0deg'); }
      });
    }

    if (searchInput) { searchInput.addEventListener('input', function () { filterCards(searchInput.value); }); }
    updateNav();
  }

  /* ───────── 2. Légende interactive + compteurs ───────── */
  var counts = { blue: 0, green: 0, red: 0 };

  function paintCounts() {
    ['blue', 'green', 'red'].forEach(function (k) {
      var el = d.querySelector('.ba-lg-n[data-n="' + k + '"]');
      if (el) { el.textContent = counts[k]; }
    });
  }

  // reçoit les compteurs calculés côté serveur (ScheduleJava8View.loadCounts)
  function setCounts(args) {
    args = args || {};
    counts = { blue: +args.cntBlue || 0, green: +args.cntGreen || 0, red: +args.cntRed || 0 };
    paintCounts();
  }

  // demande les compteurs du mois affiché (appelé quand FullCalendar a fini de charger)
  var cTimer = null;
  function refreshCounts() {
    clearTimeout(cTimer);
    cTimer = setTimeout(function () {
      try {
        var v = w.PF('myschedule').calendar.view, s = v.currentStart;
        var ym = s.getFullYear() + '-' + ('0' + (s.getMonth() + 1)).slice(-2);
        if (w.fetchCounts) { w.fetchCounts([{ name: 'ym', value: ym }]); }
      } catch (e) { /* widget pas prêt */ }
    }, 60);
  }

  // après le choix d'une banque : aller au mois du dernier téléversement
  function afterBank(args) {
    var cal;
    try { cal = w.PF('myschedule').calendar; } catch (e) { return; }
    var t = args && args.targetDate;
    if (!t) { cal.refetchEvents(); return; }
    var target = new Date(t + 'T12:00:00'), v = cal.view;
    if (target >= v.currentStart && target < v.currentEnd) { cal.refetchEvents(); }   // même mois : on recharge
    else { cal.gotoDate(target); }                                                    // autre mois : gotoDate recharge seul
  }

  function initLegend() {
    var sch = d.getElementById('schedule');
    var btns = [].slice.call(d.querySelectorAll('.ba-lg[data-st]'));
    if (!btns.length || !sch) { return; }
    btns.forEach(function (b) {
      b.addEventListener('click', function () {
        var st = b.getAttribute('data-st'), off = b.classList.toggle('is-off');
        b.classList.toggle('is-on', !off);
        b.setAttribute('aria-pressed', off ? 'false' : 'true');
        sch.classList.toggle('ba-off-' + st, off);
      });
    });
    var all = d.querySelector('.ba-lg-all');
    if (all) {
      all.addEventListener('click', function () {
        btns.forEach(function (b) {
          b.classList.remove('is-off'); b.classList.add('is-on'); b.setAttribute('aria-pressed', 'true');
          sch.classList.remove('ba-off-' + b.getAttribute('data-st'));
        });
      });
    }
  }

  w.baAgenda = { setCounts: setCounts, refreshCounts: refreshCounts, afterBank: afterBank, syncBank: syncFromMenu };

  d.addEventListener('DOMContentLoaded', function () { initOrgs(); initLegend(); });
  // les widgets PrimeFaces sont prêts après le chargement complet
  w.addEventListener('load', function () { syncFromMenu(); });
})(window, document);
