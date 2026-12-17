/* fileUploadTabView_library.js — finitions « bibliothèque numérique » (optionnel).
   • Compteur de rapports : décompte animé, une seule fois, quand la carte devient visible.
   • Aucun texte, aucun appel serveur. Coupé si « animations réduites » ou html.sh-lite / sh-static.
   Supprimer ce fichier = les nombres s'affichent simplement, sans animation. */
(function () {
  'use strict';
  var reduce = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  var root = document.documentElement;
  if (reduce || root.classList.contains('sh-lite') || root.classList.contains('sh-static')) return;

  function run(b) {
    var n = parseInt(String(b.textContent).replace(/\D/g, ''), 10);
    if (!isFinite(n) || n < 2) return;                 // chiffres non latins ou 0/1 : on ne touche pas
    var d = 600 + Math.min(n, 40) * 12, t0 = performance.now();
    b.style.minWidth = b.offsetWidth + 'px';           // évite que la ligne « saute » pendant le décompte
    (function step(now) {
      var k = Math.min(1, (now - t0) / d), e = 1 - Math.pow(1 - k, 3);
      b.textContent = k < 1 ? Math.round(n * e) : n;
      if (k < 1) requestAnimationFrame(step); else b.style.minWidth = '';
    })(t0);
  }

  var io = 'IntersectionObserver' in window ? new IntersectionObserver(function (es) {
    es.forEach(function (e) {
      if (!e.isIntersecting) return;
      io.unobserve(e.target); run(e.target);
    });
  }, { threshold: .6 }) : null;

  function scan() {
    [].forEach.call(document.querySelectorAll('#tabViewId > .ui-tabs-nav .sec-count b'), function (b) {
      if (b.getAttribute('data-lb')) return;
      b.setAttribute('data-lb', '1');
      if (io) io.observe(b); else run(b);
    });
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', scan); else scan();
  window.addEventListener('load', scan);
  if (window.jQuery) jQuery(document).on('pfAjaxComplete', function () { setTimeout(scan, 120); });
})();
