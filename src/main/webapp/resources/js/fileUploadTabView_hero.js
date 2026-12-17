/* fileUploadTabView_hero.js — scène « upload » du hero (à charger avec fileUploadTabView_hero.css).
   • Injecte la scène à côté de l'ancien <svg class="fu-hero-art"> (qui reste dans le DOM, masqué) : aucun changement du XHTML.
   • Aucun texte de langue (seulement les codes XLSX / PDF / XML) ; aucun appel réseau ; ~3 Ko.
   • Pause automatique hors écran / onglet masqué ; parallaxe souris légère (souris uniquement, jamais en mouvement réduit).
   RETOUR À L'ANCIEN HERO : retire ce fichier ET fileUploadTabView_hero.css. */
(function () {
  'use strict';

  function doc(n, t) {
    var d = '<b></b><i></i><i></i><i></i>';
    return '<div class="sc-doc sc-d' + n + ' sc-g sc-g2"></div><div class="sc-doc sc-d' + n + ' sc-g sc-g1"></div>' +
           '<div class="sc-doc sc-d' + n + '" data-t="' + t + '">' + d + '</div>';
  }
  var SCENE =
    '<div class="sc-glow"></div>' +
    '<div class="sc-l sc-l1">' +
      '<div class="sc-tray"><i class="sc-led"></i></div>' +
      '<div class="sc-dock"><i class="sc-bezel"></i><i class="sc-well"></i>' +
        '<svg class="sc-ring" viewBox="0 0 100 100"><circle class="rb" cx="50" cy="50" r="46"/><circle class="rg" cx="50" cy="50" r="46"/><circle class="rf" cx="50" cy="50" r="46"/></svg>' +
        '<svg class="sc-ic sc-ic-up" viewBox="0 0 24 24"><path class="f" d="M7.2 18.4a4.4 4.4 0 0 1-.7-8.75A6 6 0 0 1 18 10.1a4.15 4.15 0 0 1-.6 8.3z"/><path d="M12 16.6v-6.2"/><path d="M9.3 13l2.7-2.7 2.7 2.7"/></svg>' +
        '<svg class="sc-ic sc-ic-ok" viewBox="0 0 24 24"><path d="M6.6 12.6l3.7 3.7 7.2-7.9"/></svg>' +
        '<i class="sc-ripple"></i>' +
      '</div>' +
    '</div>' +
    '<div class="sc-l sc-l2">' +
      '<svg class="sc-trail" viewBox="0 0 56 28"><path d="M9.8 13 C 15.5 -1, 38 -2, 45.5 14"/></svg>' +
      doc(1, 'XLSX') + doc(2, 'PDF') + doc(3, 'XML') +
    '</div>';

  function build() {
    var hero = document.querySelector('.fu-sectors .fu-hero');
    if (!hero || hero.querySelector('.fu-scene')) return;
    var sc = document.createElement('div');
    sc.className = 'fu-scene';
    sc.setAttribute('aria-hidden', 'true');
    sc.innerHTML = '<div class="sc-stage">' + SCENE + '</div>';
    var art = hero.querySelector(':scope > .fu-hero-art');
    if (art && art.parentNode === hero) art.insertAdjacentElement('afterend', sc); else hero.appendChild(sc);
    /* le même instant démarre la scène ET les étapes (classe has-scene) → synchro parfaite */
    requestAnimationFrame(function () { hero.classList.add('has-scene'); });
    wire(hero, sc);
  }

  function wire(hero, sc) {
    /* pause hors écran / onglet masqué */
    if ('IntersectionObserver' in window) {
      new IntersectionObserver(function (es) {
        es.forEach(function (e) { sc.classList.toggle('is-idle', !e.isIntersecting); });
      }, { threshold: 0.05 }).observe(hero);
    }
    document.addEventListener('visibilitychange', function () { sc.classList.toggle('is-idle', document.hidden); });

    /* parallaxe douce, souris uniquement */
    var rm = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    var root = document.documentElement;
    if (rm || root.classList.contains('sh-lite') || root.classList.contains('sh-static')) return;
    var raf = 0, nx = 0, ny = 0;
    function apply() { raf = 0; sc.style.setProperty('--px', nx.toFixed(3)); sc.style.setProperty('--py', ny.toFixed(3)); }
    hero.addEventListener('pointermove', function (e) {
      if (e.pointerType !== 'mouse') return;
      var r = hero.getBoundingClientRect();
      nx = ((e.clientX - r.left) / r.width - .5) * 2;
      ny = ((e.clientY - r.top) / r.height - .5) * 2;
      if (!raf) raf = requestAnimationFrame(apply);
    }, { passive: true });
    hero.addEventListener('pointerleave', function () { nx = 0; ny = 0; if (!raf) raf = requestAnimationFrame(apply); });
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', build); else build();
  if (window.jQuery) jQuery(document).on('pfAjaxComplete', build);   /* idempotent : si le hero est re-rendu */
})();
