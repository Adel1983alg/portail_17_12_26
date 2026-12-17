/* fileUploadTabView_fx.js — effets + aides de découverte (page uploads Portail BA) */
(function () {
  'use strict';
  var FU_PEEK = true;                 // false = supprime l'aperçu automatique (mécanisme 3)
  var PEEK_KEY = 'fuPeekSeen_v1';     // changer la valeur pour le rejouer chez tout le monde
  var NAV = '#tabViewId > .ui-tabs-nav > li';
  var waiting = false, t1 = null, raf = 0, state = '', peekOn = false, lastPos = null, lastMove = 0, tries = 0;

  /* ── utilitaires ── */
  function vis(sel) { return [].slice.call(document.querySelectorAll(sel)).filter(function (e) { return e.offsetParent !== null; }); }
  function head()  { return vis('#tabViewId .fu-reports-head')[0] || vis('#tabViewId .ui-selectlistbox-filter-container')[0]; }
  function items() { return vis('#tabViewId .ui-selectlistbox-item'); }
  function jump(y) { window.scrollTo({ top: Math.max(0, y), behavior: 'smooth' }); }
  function toReports() { var h = head(); if (h) jump(window.pageYOffset + h.getBoundingClientRect().top - 84); }
  function toSectors() { var n = document.getElementById('tabViewId'); if (n) jump(window.pageYOffset + n.getBoundingClientRect().top - 70); }
  window.fuGoReports = toReports;

  function prep() {
    [].forEach.call(document.querySelectorAll('#tabViewId .ui-selectlistbox-filter'), function (i) {
      if (!i.placeholder) i.placeholder = 'Rechercher un rapport…';
    });
  }

  /* ── mécanisme 2 : pastille flottante (descendre / remonter) ── */
  var cue = document.createElement('button');
  cue.type = 'button'; cue.className = 'fu-cue';
  cue.innerHTML = '<span class="fu-cue-ico"><svg class="fu-chev" viewBox="0 0 24 24" aria-hidden="true">' +
    '<path d="M5.5 4.5l6.5 6 6.5-6"/><path d="M5.5 10.5l6.5 6 6.5-6"/><path d="M5.5 16.5l6.5 6 6.5-6"/></svg></span>' +
    '<span class="fu-cue-t"><small></small><strong></strong></span>';
  document.body.appendChild(cue);
  var sm = cue.querySelector('small'), st = cue.querySelector('strong');

  function setState(s) {
    if (s === state) return;
    state = s;
    cue.classList.toggle('is-on', !!s);
    cue.classList.toggle('is-up', s === 'up');
    if (s === 'down') sm.textContent = 'Rapports du secteur';
    if (s === 'up') { sm.textContent = 'Autre secteur ?'; st.textContent = 'Revenir aux secteurs'; }
  }
  function upd() {
    raf = 0;
    var it = items(), h = head(), tab = document.getElementById('tabViewId'), rail = tab && tab.querySelector('.ui-tabs-nav');
    var cw = document.querySelector('.content-wrapper');
    if (cw) { var r = cw.getBoundingClientRect(); cue.style.left = (r.left + r.width / 2) + 'px'; }
    if (!h || !rail) { setState(''); return; }
    var probe = (it[0] || h).getBoundingClientRect().top, vh = window.innerHeight;
    if (probe > vh * 0.82) {
      st.textContent = it.length + (it.length > 1 ? ' rapports à découvrir' : ' rapport à découvrir');
      setState('down');
    } else if (rail.getBoundingClientRect().bottom < Math.max(80, vh * 0.3)) setState('up');   /* zone morte réduite avec la grille aérée */
    else setState('');
  }
  function sched() { if (!raf) raf = requestAnimationFrame(upd); }
  cue.addEventListener('click', function () { peekOn = false; if (state === 'up') toSectors(); else toReports(); });
  window.addEventListener('scroll', sched, { passive: true });
  window.addEventListener('resize', sched);

  /* ── clic sur un secteur : on descend vers ses rapports ── */
  function goFirst() { waiting = false; clearTimeout(t1); prep(); toReports(); sched(); }
  document.addEventListener('click', function (e) {
    if (e.target.closest && e.target.closest(NAV)) { waiting = true; clearTimeout(t1); t1 = setTimeout(goFirst, 1300); }
  });
  if (window.jQuery) jQuery(document).on('pfAjaxComplete', function () {
    if (waiting) setTimeout(goFirst, 300); else { prep(); setTimeout(sched, 350); }
  });

  /* ── mécanisme 3 : aperçu automatique, une seule fois ── */
  function stopPeek() { peekOn = false; }
  ['wheel', 'touchstart', 'keydown', 'pointerdown'].forEach(function (ev) { window.addEventListener(ev, stopPeek, { passive: true }); });
  window.addEventListener('mousemove', function (e) {
    lastMove = Date.now();
    if (!peekOn) return;
    if (!lastPos) { lastPos = [e.clientX, e.clientY]; return; }
    if (Math.abs(e.clientX - lastPos[0]) + Math.abs(e.clientY - lastPos[1]) > 12) peekOn = false;
  }, { passive: true });
  function ease(t) { return t < .5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2; }
  function glide(from, to, ms, done) {
    var t0 = performance.now();
    (function step(now) {
      if (!peekOn) return;
      var k = Math.min(1, (now - t0) / ms);
      window.scrollTo({ top: from + (to - from) * ease(k), left: 0, behavior: 'instant' });
      if (k < 1) requestAnimationFrame(step); else if (done) done();
    })(t0);
  }
  function peek() {
    try { if (!FU_PEEK || localStorage.getItem(PEEK_KEY)) return; } catch (e) { return; }
    if (document.hidden || window.pageYOffset > 40) return;
    if (window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;
    if (Date.now() - lastMove < 900 && tries++ < 3) { setTimeout(peek, 1000); return; }
    var h = head(); if (!h) return;
    var vh = window.innerHeight, top = h.getBoundingClientRect().top;
    if (top < vh * 0.6) return;                       // rapports déjà visibles
    var y0 = window.pageYOffset, dy = Math.min(top - vh * 0.5, 460);
    try { localStorage.setItem(PEEK_KEY, '1'); } catch (e) {}
    peekOn = true; lastPos = null;
    glide(y0, y0 + dy, 1100, function () {
      setTimeout(function () { if (peekOn) glide(y0 + dy, y0, 1000, function () { peekOn = false; }); }, 1400);
    });
  }

  /* ── lumière + inclinaison des cartes secteur ── */
  document.addEventListener('pointermove', function (e) {
    if (e.pointerType !== 'mouse') return;
    var li = e.target.closest && e.target.closest(NAV); if (!li) return;
    var r = li.getBoundingClientRect(), x = (e.clientX - r.left) / r.width, y = (e.clientY - r.top) / r.height;
    li.style.setProperty('--mx', x * 100 + '%'); li.style.setProperty('--my', y * 100 + '%');
    li.style.setProperty('--ry', (x - .5) * 9 + 'deg'); li.style.setProperty('--rx', (.5 - y) * 7 + 'deg');
  }, { passive: true });
  document.addEventListener('pointerout', function (e) {
    var li = e.target.closest && e.target.closest(NAV);
    if (!li || li.contains(e.relatedTarget)) return;
    li.style.removeProperty('--rx'); li.style.removeProperty('--ry');
  });

  /* ── barre de recherche : s'élargit avec la frappe ── */
  document.addEventListener('input', function (e) {
    var i = e.target; if (!i.classList || !i.classList.contains('ui-selectlistbox-filter')) return;
    var c = i.parentNode;
    if (i.value) c.style.setProperty('--w', Math.min(780, 560 + i.value.length * 9) + 'px'); else c.style.removeProperty('--w');
    sched();
  });

  window.addEventListener('load', function () { prep(); sched(); setTimeout(peek, 2600); });
})();
