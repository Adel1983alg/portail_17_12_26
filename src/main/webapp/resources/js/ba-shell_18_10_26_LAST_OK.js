/* ba-shell.js — compagnon de skin-shell-premium.css
   1. Sidebar réduite à l'ouverture (le gros du travail est fait plus tôt par
      le petit script inline du template, avant le premier affichage).
   2. Mémorise le choix de l'utilisateur pour la session du navigateur.
   3. aria-expanded sur le bouton toggle.
   4. Flyout : limite la hauteur de la carte à l'écran.
   5. Badges #snot / #mailBadge masqués quand vides ou à 0.
   6. Fil d'Ariane : pose data-ico sur chaque puce (icône choisie d'après le libellé).
   Aucune dépendance (pas de jQuery). */
(function () {
  'use strict';

  var KEY = 'ba.sb.open';
  var PERSIST = true;      /* false = toujours réduite à chaque page */

  function qs(s, r) { return (r || document).querySelector(s); }
  function isCollapsed() { return document.body.classList.contains('sidebar-collapse'); }

  /* 2 + 3 ─ toggle */
  function syncAria() {
    var t = qs('.main-header .sidebar-toggle');
    if (!t) { return; }
    t.setAttribute('aria-expanded', isCollapsed() ? 'false' : 'true');
    t.setAttribute('aria-label', isCollapsed() ? 'Déplier le menu' : 'Replier le menu');
  }
  document.addEventListener('click', function (e) {
    var t = e.target.closest ? e.target.closest('.sidebar-toggle') : null;
    if (t) {
      setTimeout(function () {
        try {
          if (PERSIST && window.innerWidth > 767) {
            if (isCollapsed()) { sessionStorage.removeItem(KEY); } else { sessionStorage.setItem(KEY, '1'); }
          }
        } catch (x) { /* stockage indisponible : sans conséquence */ }
        syncAria();
      }, 80);
    }
    /* déconnexion : la prochaine session repart réduite */
    var l = e.target.closest ? e.target.closest('a[href$="/logout"]') : null;
    if (l) { try { sessionStorage.removeItem(KEY); } catch (x) { } }
  }, true);

  /* 4 ─ flyout */
  document.addEventListener('mouseover', function (e) {
    if (!isCollapsed() || !e.target.closest) { return; }
    var li = e.target.closest('.sidebar-menu > li.treeview');
    if (!li || li.__shMeasured === window.innerHeight) { return; }
    requestAnimationFrame(function () {
      var m = li.querySelector(':scope > .treeview-menu');
      if (!m) { return; }
      var top = li.getBoundingClientRect().top + 2;
      li.style.setProperty('--sh-fly-max', Math.max(180, window.innerHeight - top - 16) + 'px');
      m.style.setProperty('--sh-fly-max', Math.max(180, window.innerHeight - top - 16) + 'px');
      li.__shMeasured = window.innerHeight;
    });
  });

  /* 5 ─ badges */
  function watchBadge(el) {
    if (!el) { return; }
    var sync = function () {
      var v = (el.textContent || '').trim();
      el.classList.toggle('is-zero', v === '' || v === '0');
    };
    sync();
    new MutationObserver(sync).observe(el, { childList: true, characterData: true, subtree: true });
  }

  /* 6 ─ fil d'Ariane : une icône par puce, choisie d'après son libellé */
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
  }
  var crumbTimer;
  function watchCrumbs() {
    tagCrumbs();
    new MutationObserver(function () { clearTimeout(crumbTimer); crumbTimer = setTimeout(tagCrumbs, 60); })
      .observe(document.body, { childList: true, subtree: true });
  }

  function init() {
    watchCrumbs();
    syncAria();
    watchBadge(document.getElementById('snot'));
    watchBadge(document.getElementById('mailBadge'));
    /* on réactive les transitions après le tout premier affichage */
    requestAnimationFrame(function () {
      requestAnimationFrame(function () { document.body.classList.remove('ba-pre'); });
    });
  }
  if (document.readyState === 'loading') { document.addEventListener('DOMContentLoaded', init); } else { init(); }
})();
