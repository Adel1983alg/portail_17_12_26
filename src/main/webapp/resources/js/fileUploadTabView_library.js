/* fileUploadTabView_library.js — finitions « bibliothèque numérique » (optionnel).
   1. Garde-fou molette : neutralise l'ancien listener « wheel » du XHTML (qui bloquait le scroll sur les cartes).
   2. Compteur de rapports : décompte animé, une seule fois, quand la carte est visible.
   Aucun texte, aucun appel serveur. Sans ce fichier : tout fonctionne, sans animation des nombres. */
(function () {
  'use strict';

  /* 1 ── la molette sur les cartes ne doit JAMAIS être détournée (écouteur capture, passif) */
  window.addEventListener('wheel', function (e) {
    var t = e.target;
    if (t && t.closest && t.closest('#tabViewId > .ui-tabs-nav')) e.stopImmediatePropagation();
  }, { capture: true, passive: true });

  /* 2 ── décompte des nombres */
  var root = document.documentElement;
  if ((window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches) ||
      root.classList.contains('sh-lite') || root.classList.contains('sh-static') ||
      !('IntersectionObserver' in window)) return;

  function run(b) {
    var n = +b.getAttribute('data-lb-n');
    var d = 700 + Math.min(n, 40) * 14, t0 = performance.now();
    (function step(now) {
      var k = Math.min(1, (now - t0) / d), e = 1 - Math.pow(1 - k, 4);
      b.textContent = k < 1 ? Math.round(n * e) : n;
      if (k < 1) requestAnimationFrame(step); else b.style.minWidth = '';
    })(t0);
  }

  var io = new IntersectionObserver(function (es) {
    es.forEach(function (e) {
      if (!e.isIntersecting) return;
      io.unobserve(e.target);
      setTimeout(function () { run(e.target); }, 650);     /* laisse finir l'entrée de la carte */
    });
  }, { threshold: .6 });

  function scan() {
    [].forEach.call(document.querySelectorAll('#tabViewId > .ui-tabs-nav .sec-count b'), function (b) {
      if (b.getAttribute('data-lb-n')) return;
      var n = parseInt(String(b.textContent).replace(/\D/g, ''), 10);
      if (!isFinite(n) || n < 2) { b.setAttribute('data-lb-n', '-'); return; }   /* 0/1 ou chiffres non latins : inchangé */
      b.setAttribute('data-lb-n', n);
      b.style.minWidth = b.offsetWidth + 'px';
      b.textContent = '0';
      io.observe(b);
      setTimeout(function () { b.textContent = n; b.style.minWidth = ''; }, 6000);  /* filet de sécurité */
    });
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', scan); else scan();
  if (window.jQuery) jQuery(document).on('pfAjaxComplete', function () { setTimeout(scan, 120); });
})();
