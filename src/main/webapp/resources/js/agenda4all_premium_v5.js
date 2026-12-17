/* ═══════════════════════════════════════════════════════════════════
   agenda4all_premium_v5.js  — remplace v1 à v4
   Principe : AUCUNE dépendance aux widgets p:selectOneMenu.
   - Carte banque  -> p:remoteCommand  baSelectBank  -> ScheduleJava8View.selectBank()
   - Rail d'années -> p:remoteCommand  baSelectYear  -> ScheduleJava8View.selectYear() -> gotoYear()
   - Rail de mois  -> calendar.gotoDate()  (100 % navigateur)
   - Recherche     -> met en lumière les pastilles du mois affiché (100 % navigateur,
                      donc elle ne voit que ce que l'utilisateur a le droit de voir)
   - Compteurs     -> lus dans le calendrier affiché
   Tous les clics écrivent un message dans la console ([agenda] …) pour diagnostiquer.
   ═══════════════════════════════════════════════════════════════════ */
(function (w, d) {
  'use strict';
  var LOG = '[agenda] ', $ = w.jQuery;
  var lang = ((d.documentElement.lang || 'fr') + '').slice(0, 2);

  /* ───────── utilitaires ───────── */
  function fold(s) {                         // minuscules, sans accents, séparateurs unifiés
    s = (s || '').toString().toLowerCase();
    if (s.normalize) { s = s.normalize('NFD').replace(/[\u0300-\u036f]/g, ''); }
    return s.replace(/[\s_\-\.]+/g, ' ').trim();
  }
  function pad(n) { return ('0' + n).slice(-2); }
  function cal() { try { return w.PF('myschedule').calendar; } catch (e) { return null; } }
  function scrollSched() { try { w.PrimeFaces.scrollTo('schedule'); } catch (e) { /* ignoré */ } }
  function each(list, fn) { [].forEach.call(list, fn); }

  /* ───────── 1. Carrousel de banques ───────── */
  var root, track, cards = [], nav, current, orgSearch, bar;

  function setActive(card) {
    cards.forEach(function (c) { c.classList.remove('is-active'); c.setAttribute('aria-pressed', 'false'); });
    if (!card) { track.classList.remove('has-active'); if (current) { current.innerHTML = ''; } return; }
    card.classList.add('is-active');
    card.setAttribute('aria-pressed', 'true');
    track.classList.add('has-active');
    if (current) {
      current.innerHTML = 'Banque active : <b></b>';
      current.querySelector('b').textContent = card.getAttribute('data-name') || '';
    }
    var left = card.offsetLeft - (track.clientWidth - card.offsetWidth) / 2;
    if (track.scrollTo) { track.scrollTo({ left: left, behavior: 'smooth' }); } else { track.scrollLeft = left; }
  }

  function selectBank(card) {
    var code = card.getAttribute('data-code');
    console.log(LOG + 'clic banque, code =', code);
    if (typeof w.baSelectBank !== 'function') {
      console.error(LOG + 'p:remoteCommand name="baSelectBank" introuvable dans la page');
      return;
    }
    setActive(card);
    unlockBar();
    clearSearch();
    w.baSelectBank([{ name: 'bankCode', value: code }]);
  }

  function updateNav() {
    if (!nav) { return; }
    var max = track.scrollWidth - track.clientWidth - 2;
    nav.prev.disabled = track.scrollLeft <= 2;
    nav.next.disabled = track.scrollLeft >= max;
  }

  function filterCards(q) {
    q = fold(q);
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
    orgSearch = root.querySelector('.ba-orgs-search input');
    var prev = root.querySelector('[data-nav="prev"]'), next = root.querySelector('[data-nav="next"]');
    nav = (prev && next) ? { prev: prev, next: next } : null;

    cards.forEach(function (c) {
      var ini = c.querySelector('.ba-org-ini');
      if (ini) {
        var parts = (c.getAttribute('data-name') || '').split(/[\s\-']+/).filter(Boolean);
        ini.textContent = ((parts[0] || '').charAt(0) + (parts[1] || '').charAt(0)).toUpperCase();
      }
      var img = c.querySelector('img');
      if (img && img.complete && img.naturalWidth === 0) { c.querySelector('.ba-org-logo').classList.add('is-noimg'); }
    });

    var act = root.querySelector('.ba-org-card.is-active');
    if (act) {
      track.classList.add('has-active');
      if (current) { current.innerHTML = 'Banque active : <b></b>'; current.querySelector('b').textContent = act.getAttribute('data-name') || ''; }
    }

    root.addEventListener('click', function (e) {
      var c = e.target.closest ? e.target.closest('.ba-org-card') : null;
      if (c) { e.preventDefault(); selectBank(c); }
    });
    track.addEventListener('keydown', function (e) {
      if (e.key !== 'ArrowRight' && e.key !== 'ArrowLeft') { return; }
      var vis = cards.filter(function (c) { return !c.classList.contains('is-hidden'); });
      var i = vis.indexOf(d.activeElement);
      if (i < 0) { return; }
      var n = vis[i + (e.key === 'ArrowRight' ? 1 : -1)];
      if (n) { n.focus(); e.preventDefault(); }
    });
    if (nav) {
      var step = function () { return Math.max(240, track.clientWidth * 0.8); };
      nav.prev.addEventListener('click', function () { track.scrollBy({ left: -step(), behavior: 'smooth' }); });
      nav.next.addEventListener('click', function () { track.scrollBy({ left: step(), behavior: 'smooth' }); });
    }
    track.addEventListener('scroll', function () { w.requestAnimationFrame(updateNav); }, { passive: true });
    w.addEventListener('resize', updateNav);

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
    if (orgSearch) { orgSearch.addEventListener('input', function () { filterCards(orgSearch.value); }); }
    updateNav();
  }

  /* ───────── 2. Recherche avancée : fichier · année · mois ───────── */
  var yearsWrap, yearsBox, yPrev, yNext, monthsWrap, years = [], months = [];
  var sInput, sCount, sPrev, sNext, sClear, sTimer = null, hits = [], cur = -1, serverIds = [], serverTitles = [], hitMonths = [], serverFor = '', pending = null, jumpedFor = '', lastSig = '';

  function unlockBar() { if (bar && bar.classList.contains('is-locked')) { bar.classList.remove('is-locked'); setTimeout(moveThumbs, 60); } }

  function moveThumb(wrap) {
    if (!wrap) { return; }
    var on = wrap.querySelector('.is-on'), th = wrap.querySelector('.ba-thumb');
    if (!th) { return; }
    if (!on) { th.style.setProperty('--w', '0px'); return; }
    th.style.setProperty('--x', on.offsetLeft + 'px');
    th.style.setProperty('--w', on.offsetWidth + 'px');
  }
  function moveThumbs() { moveThumb(yearsBox); moveThumb(monthsWrap); yearsState(); }

  // rail d'années : défile, se centre sur l'année active, flèches seulement si nécessaire
  function yearsState() {
    if (!yearsBox) { return; }
    var max = yearsBox.scrollWidth - yearsBox.clientWidth;
    yearsWrap.classList.toggle('no-scroll', max <= 2);
    if (yPrev) { yPrev.disabled = yearsBox.scrollLeft <= 2; }
    if (yNext) { yNext.disabled = yearsBox.scrollLeft >= max - 2; }
  }
  function centerYear() {
    if (!yearsBox) { return; }
    var on = yearsBox.querySelector('.is-on');
    yearsBox.scrollLeft = on ? on.offsetLeft - (yearsBox.clientWidth - on.offsetWidth) / 2 : yearsBox.scrollWidth;
  }

  function setOn(list, target) { list.forEach(function (b) { b.classList.toggle('is-on', b === target); b.setAttribute('aria-pressed', b === target ? 'true' : 'false'); }); }

  // aligne année / mois actifs sur le mois réellement affiché par le calendrier
  function syncPeriod() {
    var c = cal();
    if (!c || !c.view || !c.view.currentStart) { return; }
    var s = c.view.currentStart, y = s.getFullYear(), m = s.getMonth();
    years.forEach(function (b) { b.classList.toggle('is-on', +b.getAttribute('data-year') === y); });
    months.forEach(function (b) { b.classList.toggle('is-on', +b.getAttribute('data-m') === m); });
    moveThumbs(); centerYear();
  }

  function pickYear(btn) {
    var y = btn.getAttribute('data-year');
    console.log(LOG + 'clic année', y);
    if (typeof w.baSelectYear !== 'function') { console.error(LOG + 'p:remoteCommand name="baSelectYear" introuvable dans la page'); return; }
    setOn(years, btn); moveThumb(yearsBox); centerYear();
    clearSearch();
    w.baSelectYear([{ name: 'year', value: y }]);       // -> selectYear() -> gotoYear() : dernier mois de l'année
  }

  function pickMonth(btn) {
    var c = cal();
    if (!c) { console.error(LOG + 'calendrier myschedule non construit : son conteneur est-il masqué (display:none) ?'); return; }
    var m = +btn.getAttribute('data-m'), y = c.view.currentStart.getFullYear();
    console.log(LOG + 'clic mois', y + '-' + pad(m + 1));
    setOn(months, btn); moveThumb(monthsWrap);
    clearSearch();
    c.gotoDate(y + '-' + pad(m + 1) + '-01');
    scrollSched();
  }

  /* recherche : repli client (titre de la pastille) + résultat serveur (nom, codification, code) */
  function eventText(el) {
    var t = el.querySelector('.fc-event-title');
    return fold(t ? t.textContent : (el.getAttribute('title') || el.textContent));
  }

  function paintCount(text, none) {
    if (!sCount) { return; }
    sCount.textContent = text || '';
    sCount.classList.toggle('is-none', !!none);
    sCount.classList.toggle('is-on', !!text);
  }

  function resetServer() { serverIds = []; serverTitles = []; hitMonths = []; serverFor = ''; pending = null; jumpedFor = ''; }

  function iso(dt) { return dt.getFullYear() + '-' + pad(dt.getMonth() + 1) + '-' + pad(dt.getDate()); }

  function curMonthStr() {                 // "yyyy-MM" du mois affiché
    var c = cal();
    if (!c || !c.view || !c.view.currentStart) { return ''; }
    var s = c.view.currentStart;
    return s.getFullYear() + '-' + pad(s.getMonth() + 1);
  }

  function gotoMonth(m) {                  // m = "yyyy-MM-01" (format renvoyé par le serveur)
    var c = cal();
    if (c && m) { console.log(LOG + 'recherche : navigation vers', m); c.gotoDate(m.slice(0, 7) + '-01'); scrollSched(); }
  }

  // mois à résultats le plus proche du mois affiché : delta < 0 = plus ancien, delta > 0 = plus récent
  function monthAround(delta) {
    var cm = curMonthStr() + '-01', i;      // hitMonths est trié du plus récent au plus ancien
    if (delta < 0) { for (i = 0; i < hitMonths.length; i++) { if (hitMonths[i] < cm) { return hitMonths[i]; } } }
    else { for (i = hitMonths.length - 1; i >= 0; i--) { if (hitMonths[i] > cm) { return hitMonths[i]; } } }
    return null;
  }

  function focusCur() {
    var el = hits[cur];
    if (!el) { return; }
    hits.forEach(function (h) { h.classList.remove('is-focus'); });
    el.classList.add('is-focus');
    if (el.scrollIntoView) { el.scrollIntoView({ block: 'center', inline: 'nearest', behavior: 'smooth' }); }
    paintCount((cur + 1) + ' / ' + hits.length);
  }

  // Mise en lumière : (1) titre de la pastille, instantané ; (2) résultat serveur (id, sinon titre exact)
  function applySearch() {
    var sch = d.getElementById('schedule'); if (!sch || !sInput) { return; }
    var q = fold(sInput.value);
    hits = []; cur = -1;
    each(sch.querySelectorAll('.fc-event'), function (el) {
      if (el.closest('.fc-popover')) { return; }
      var id = el.getAttribute('data-eid'), t = eventText(el);
      var ok = !q || t.indexOf(q) !== -1 || (id && serverIds.indexOf(id) !== -1) || (!id && serverTitles.indexOf(t) !== -1);
      el.classList.toggle('ba-hit', !!q && ok);
      el.classList.toggle('ba-dim', !!q && !ok);
      el.classList.remove('is-focus');
      if (q && ok && el.getClientRects().length) { hits.push(el); }
    });
    sClear.classList.toggle('is-on', !!sInput.value);
    if (!q) { paintCount(''); toggleNavBtns(false); return; }

    var known = serverFor === sInput.value.trim();                  // le serveur a répondu pour cette saisie
    var ici = hitMonths.indexOf(curMonthStr() + '-01') !== -1;
    var autres = hitMonths.length - (ici ? 1 : 0);
    toggleNavBtns(hits.length > 1 || autres > 0);
    if (!hits.length) {
      if (!known) { paintCount('Recherche…'); }
      else if (autres > 0) { paintCount('Voir ' + autres + (autres > 1 ? ' autres mois' : ' autre mois')); }
      else { paintCount('Aucun résultat pour cette banque', true); }
    } else {
      paintCount(hits.length + (hits.length > 1 ? ' résultats' : ' résultat') + (autres > 0 ? ' · +' + autres + ' mois' : ''));
    }
    // un saut de mois est en attente et le nouveau mois contient des résultats → on cible le premier / le dernier
    if (pending !== null && hits.length) { cur = pending < 0 ? hits.length - 1 : 0; pending = null; focusCur(); }
  }

  function runSearch() {                      // interroge le serveur (ScheduleJava8View.searchFiles)
    var q = sInput.value.trim();
    if (!q) { resetServer(); applySearch(); return; }
    if (typeof w.baSearch !== 'function') { console.warn(LOG + 'p:remoteCommand baSearch introuvable : recherche limitée au titre'); return; }
    var c = cal(), params = [{ name: 'q', value: q }];
    if (c && c.view) { params.push({ name: 'from', value: iso(c.view.activeStart) }, { name: 'to', value: iso(c.view.activeEnd) }); }
    console.log(LOG + 'recherche serveur', params);
    w.baSearch(params);
  }

  function split(s, sep) { return (typeof s === 'string') ? s.split(sep).filter(Boolean) : []; }

  function onSearch(args) {                   // oncomplete du remoteCommand baSearch
    args = args || {};
    if (args.q !== undefined && args.q !== sInput.value.trim()) { return; }   // réponse périmée (l'utilisateur a continué à taper)
    serverIds = split(args.hits, ',');
    serverTitles = split(args.titles, '|').map(fold);
    hitMonths = split(args.months, ',');
    serverFor = sInput.value.trim();
    var nbDom = d.querySelectorAll('#schedule .fc-event[data-eid]').length;
    console.log(LOG + 'recherche serveur : ' + (args.total || 0) + ' résultat(s) au total, ' + hitMonths.length + ' mois, '
      + serverIds.length + ' dans la vue ; pastilles avec data-eid : ' + nbDom);
    if (serverIds.length && !nbDom) { console.warn(LOG + 'aucune pastille ne porte data-eid : ajoute la ligne dans eventDidMount (repli sur le titre exact)'); }
    applySearch();
    // AUTO-SAUT : le mois affiché n'a aucun résultat → dernier mois (le plus récent) qui en contient
    if (!hits.length && hitMonths.length && jumpedFor !== serverFor) { jumpedFor = serverFor; gotoMonth(hitMonths[0]); }
  }

  function toggleNavBtns(on) { sPrev.disabled = !on; sNext.disabled = !on; }

  function goHit(delta) {                     // ◀ = plus ancien, ▶ = plus récent ; traverse les mois
    if (!hits.length) {
      var m0 = monthAround(delta) || hitMonths[0];
      if (m0) { pending = delta; gotoMonth(m0); }
      return;
    }
    if (cur < 0) { cur = delta < 0 ? hits.length - 1 : 0; focusCur(); return; }
    var n = cur + delta;
    if (n >= 0 && n < hits.length) { cur = n; focusCur(); return; }
    var nm = monthAround(delta);              // bornes du mois atteintes → mois suivant / précédent contenant des résultats
    if (nm) { pending = delta; gotoMonth(nm); }
    else { cur = (n + hits.length) % hits.length; focusCur(); }
  }

  function clearSearch() { if (sInput && sInput.value) { sInput.value = ''; resetServer(); applySearch(); } }

  function signature() {
    var sch = d.getElementById('schedule'), out = [];
    if (!sch) { return ''; }
    each(sch.querySelectorAll('.fc-event'), function (el) { if (!el.closest('.fc-popover')) { out.push(el.getAttribute('data-eid') || eventText(el)); } });
    return out.join('|');
  }

  function initBar() {
    bar = d.getElementById('baBar');
    if (!bar) { return; }
    yearsWrap = bar.querySelector('.ba-years-wrap');
    yearsBox = bar.querySelector('.ba-years');
    yPrev = bar.querySelector('[data-y="prev"]');
    yNext = bar.querySelector('[data-y="next"]');
    monthsWrap = bar.querySelector('.ba-months');
    years = [].slice.call(bar.querySelectorAll('.ba-y'));

    // mois générés selon la langue de la page (fr / en / ar)
    if (monthsWrap) {
      var th = d.createElement('span'); th.className = 'ba-thumb'; monthsWrap.appendChild(th);
      for (var m = 0; m < 12; m++) {
        var b = d.createElement('button');
        b.type = 'button'; b.className = 'ba-m'; b.setAttribute('data-m', m);
        b.textContent = new Date(2026, m, 1).toLocaleDateString(lang, { month: 'short' }).replace('.', '');
        monthsWrap.appendChild(b);
      }
      months = [].slice.call(monthsWrap.querySelectorAll('.ba-m'));
    }

    sInput = bar.querySelector('.ba-s input');
    sCount = bar.querySelector('.ba-s-count');
    sPrev = bar.querySelector('[data-s="prev"]');
    sNext = bar.querySelector('[data-s="next"]');
    sClear = bar.querySelector('[data-s="clear"]');

    // verrouillée tant qu'aucune banque n'est choisie (rôles internes)
    if (d.querySelector('.ba-orgs') && !d.querySelector('.ba-org-card.is-active')) { bar.classList.add('is-locked'); }

    bar.addEventListener('click', function (e) {
      var y = e.target.closest ? e.target.closest('.ba-y') : null;
      var m = e.target.closest ? e.target.closest('.ba-m') : null;
      if (y) { pickYear(y); } else if (m) { pickMonth(m); }
    });

    var tg = bar.querySelector('.ba-bar-toggle');
    if (tg) {
      tg.addEventListener('click', function () {
        var c = bar.classList.toggle('is-collapsed');
        tg.setAttribute('aria-expanded', c ? 'false' : 'true');
        setTimeout(moveThumbs, 620);
      });
    }

    if (yPrev && yNext) {
      yPrev.addEventListener('click', function () { yearsBox.scrollBy({ left: -yearsBox.clientWidth * 0.8, behavior: 'smooth' }); });
      yNext.addEventListener('click', function () { yearsBox.scrollBy({ left: yearsBox.clientWidth * 0.8, behavior: 'smooth' }); });
      yearsBox.addEventListener('scroll', function () { w.requestAnimationFrame(yearsState); }, { passive: true });
    }

    sInput.addEventListener('input', function () {
      jumpedFor = ''; serverFor = '';
      applySearch();                                  // instantané (titre)
      clearTimeout(sTimer); sTimer = setTimeout(runSearch, 250);   // complet (serveur)
    });
    sInput.addEventListener('keydown', function (e) {
      if (e.key === 'Enter') { e.preventDefault(); applySearch(); goHit(e.shiftKey ? -1 : 1); }
      else if (e.key === 'Escape') { sInput.value = ''; resetServer(); applySearch(); }
    });
    sPrev.addEventListener('click', function () { goHit(-1); });
    sNext.addEventListener('click', function () { goHit(1); });
    sClear.addEventListener('click', function () { sInput.value = ''; resetServer(); applySearch(); sInput.focus(); });
    toggleNavBtns(false);

    w.addEventListener('resize', moveThumbs);
    syncPeriod();
  }

  /* ───────── 3. Légende : filtre par état ───────── */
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
        applySearch();
      });
    });
    var all = d.querySelector('.ba-lg-all');
    if (all) {
      all.addEventListener('click', function () {
        btns.forEach(function (b) {
          b.classList.remove('is-off'); b.classList.add('is-on'); b.setAttribute('aria-pressed', 'true');
          sch.classList.remove('ba-off-' + b.getAttribute('data-st'));
        });
        applySearch();
      });
    }
  }

  /* ───────── 4. Compteurs (lus dans le calendrier affiché) ───────── */
  var STATES = ['blue', 'green', 'red'];

  function tween(el, to) {
    el.__to = to;
    var from = parseInt(el.textContent, 10) || 0;
    if (from === to) { el.textContent = to; return; }
    var t0 = w.performance.now(), dur = 520;
    (function step(t) {
      if (el.__to !== to) { return; }
      var k = Math.min(1, (t - t0) / dur), e = 1 - Math.pow(1 - k, 3);
      el.textContent = Math.round(from + (to - from) * e);
      if (k < 1) { w.requestAnimationFrame(step); }
    })(t0);
  }

  function countNow() {
    var sch = d.getElementById('schedule'); if (!sch) { return; }
    var c = { blue: 0, green: 0, red: 0 };
    each(sch.querySelectorAll('.fc-event'), function (el) {
      if (el.closest('.fc-popover') || el.closest('.fc-day-other')) { return; }
      STATES.forEach(function (k) { if (el.classList.contains(k)) { c[k]++; } });
    });
    var total = c.blue + c.green + c.red;
    STATES.forEach(function (k) {
      var n = d.querySelector('.ba-lg-n[data-n="' + k + '"]');
      if (n) { tween(n, c[k]); }
      var r = d.querySelector('.ba-lg-ratio i[data-r="' + k + '"]');
      if (r) { r.style.flexGrow = c[k]; }
    });
    var t = d.querySelector('.ba-lg-total b');
    if (t) { tween(t, total); }
    var tl = d.querySelector('.ba-lg-total small');
    if (tl) { tl.textContent = total > 1 ? 'rapports' : 'rapport'; }
  }

  function initWatch() {
    var sch = d.getElementById('schedule');
    if (!sch || !w.MutationObserver) { return; }
    var t = null;
    new MutationObserver(function () {
      // index d'apparition (cascade des pastilles) : immédiat
      var i = 0;
      each(sch.querySelectorAll('.fc-event'), function (el) { if (!el.__i) { el.__i = 1; el.style.setProperty('--i', Math.min(i++, 40)); } });
      clearTimeout(t);
      t = setTimeout(function () {
        countNow(); syncPeriod();
        if (sInput && sInput.value) {
          applySearch();
          var sig = signature();
          if (sig !== lastSig) { lastSig = sig; runSearch(); }   // nouveau mois / nouveaux événements
        }
      }, 120);
    }).observe(sch, { childList: true, subtree: true, characterData: true });
  }

  /* ───────── 5. Barre de chargement (requêtes ajax PrimeFaces) ───────── */
  function initLoading() {
    var form = d.querySelector('form.ba-ag'), pend = 0;
    if (!form || !$) { return; }
    $(d).on('pfAjaxSend.baAg', function () { pend++; form.classList.add('is-loading'); });
    $(d).on('pfAjaxComplete.baAg pfAjaxError.baAg', function () { pend = Math.max(0, pend - 1); if (!pend) { form.classList.remove('is-loading'); } });
  }

  w.baAgenda = { onSearch: onSearch };

  d.addEventListener('DOMContentLoaded', function () {
    initOrgs(); initBar(); initLegend(); initWatch(); initLoading();
  });
  w.addEventListener('load', function () { countNow(); syncPeriod(); moveThumbs(); centerYear(); });
})(window, document);
