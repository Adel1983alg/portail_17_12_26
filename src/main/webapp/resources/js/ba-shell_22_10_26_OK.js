/* ba-shell.js — compagnon de skin-shell-premium.css
   1. Sidebar réduite à l'ouverture (le gros du travail est fait avant le premier affichage par le
      petit script inline du template) + mémorisation du choix pour la session du navigateur.
   2. Bouton de sidebar « à cheval » sur le bord (EDGE_TOGGLE) — il déclenche le bouton de la top-bar.
   3. aria-expanded / libellés des deux boutons.
   4. Flyout : limite la hauteur de la carte à l'écran.
   5. Badges #snot / #mailBadge masqués quand vides ou à 0.
   6. Fil d'Ariane : data-ico sur chaque puce (icône choisie d'après le libellé).
   7. MODE LÉGER adaptatif : html.sh-lite si la machine peine (voir §LITE du CSS).
   Aucune dépendance (pas de jQuery). */
(function () {
  'use strict';

  var KEY = 'ba.sb.open';
  var PERSIST = true;       /* false = la sidebar repart réduite à chaque page */
  var EDGE_TOGGLE = true;   /* false = pas de bouton sur le bord de la sidebar (celui de la top-bar reste) */
  var AUTO_LITE = true;     /* false = ne jamais passer en mode léger automatiquement */

  function qs(s, r) { return (r || document).querySelector(s); }
  function isCollapsed() { return document.body.classList.contains('sidebar-collapse'); }

  /* ── 2 + 3 : boutons ─────────────────────────────────────────── */
  function syncAria() {
    var c = isCollapsed();
    var t = qs('.main-header .sidebar-toggle');
    if (t) {
      t.setAttribute('aria-expanded', c ? 'false' : 'true');
      t.setAttribute('aria-label', c ? 'Déplier le menu' : 'Replier le menu');
    }
    var e = qs('.main-sidebar > .sh-edge-toggle');
    if (e) {
      e.setAttribute('aria-expanded', c ? 'false' : 'true');
      e.setAttribute('aria-label', c ? 'Déplier le menu' : 'Replier le menu');
      e.setAttribute('data-tip', c ? 'Déplier le menu' : 'Replier le menu');
    }
  }

  function buildEdgeToggle() {
    if (!EDGE_TOGGLE) { return; }
    var sb = qs('.main-sidebar');
    if (!sb || qs('.sh-edge-toggle', sb)) { return; }
    var a = document.createElement('a');
    a.href = '#';
    a.className = 'sh-edge-toggle';
    a.setAttribute('role', 'button');
    a.setAttribute('data-tip-pos', 'right');
    a.innerHTML = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="m14.5 6-6 6 6 6"/></svg>';
    a.addEventListener('click', function (ev) {
      ev.preventDefault();
      var top = qs('.main-header .sidebar-toggle');
      if (top) { top.click(); }                         /* même chemin que le bouton de la top-bar */
      else { document.body.classList.toggle('sidebar-collapse'); persist(); syncAria(); }
    });
    sb.appendChild(a);
    syncAria();
  }

  function persist() {
    try {
      if (PERSIST && window.innerWidth > 767) {
        if (isCollapsed()) { sessionStorage.removeItem(KEY); } else { sessionStorage.setItem(KEY, '1'); }
      }
    } catch (x) { /* stockage indisponible : sans conséquence */ }
  }

  document.addEventListener('click', function (e) {
    var t = e.target.closest ? e.target.closest('.sidebar-toggle') : null;
    if (t) { setTimeout(function () { persist(); syncAria(); }, 80); }
    /* déconnexion : la prochaine session repart réduite et rejoue l'intro */
    var l = e.target.closest ? e.target.closest('a[href$="/logout"]') : null;
    if (l) { try { sessionStorage.removeItem(KEY); sessionStorage.removeItem('ba.intro'); } catch (x) { } }
  }, true);

  /* ── 4 : flyout ──────────────────────────────────────────────── */
  document.addEventListener('mouseover', function (e) {
    if (!isCollapsed() || !e.target.closest) { return; }
    var li = e.target.closest('.sidebar-menu > li.treeview');
    if (!li || li.__shMeasured === window.innerHeight) { return; }
    requestAnimationFrame(function () {
      var m = li.querySelector(':scope > .treeview-menu');
      if (!m) { return; }
      var top = li.getBoundingClientRect().top + 2;
      var max = Math.max(180, window.innerHeight - top - 16) + 'px';
      li.style.setProperty('--sh-fly-max', max);
      m.style.setProperty('--sh-fly-max', max);
      li.__shMeasured = window.innerHeight;
    });
  });

  /* ── 5 : badges ──────────────────────────────────────────────── */
  function watchBadge(el) {
    if (!el) { return; }
    var sync = function () {
      var v = (el.textContent || '').trim();
      el.classList.toggle('is-zero', v === '' || v === '0');
    };
    sync();
    new MutationObserver(sync).observe(el, { childList: true, characterData: true, subtree: true });
  }

  /* ── 6 : fil d'Ariane ────────────────────────────────────────── */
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
    var root = qs('.content-wrapper') || document.body;
    /* on ne réagit QUE si la mutation concerne le fil d'Ariane (pas les tableaux, pas les dialogues) */
    new MutationObserver(function (muts) {
      for (var i = 0; i < muts.length; i++) {
        var m = muts[i], n = m.target;
        if (n.nodeType === 1 && (n.matches('.breadcrumb, .breadcrumb *, .content-header') || (m.addedNodes.length && n.closest && n.closest('.content-header')))) {
          clearTimeout(crumbTimer); crumbTimer = setTimeout(tagCrumbs, 60); return;
        }
      }
    }).observe(root, { childList: true, subtree: true });
  }

  /* ── 7 : mode léger adaptatif ────────────────────────────────────
     Le template pose déjà html.sh-lite avant le premier affichage d'après le matériel
     (≤ 2 cœurs / ≤ 2 Go) ou d'après ce qui a été mesuré plus tôt dans la session. Ici on MESURE
     la fluidité réelle : 60 images consécutives, 2 s après le chargement. Si la moyenne dépasse
     32 ms (< 31 i/s) on bascule en léger pour le reste de la session (sessionStorage : une
     fausse alerte ne dure jamais plus qu'une session). */
  function probeFps() {
    var de = document.documentElement;
    if (!AUTO_LITE || de.classList.contains('sh-lite')) { return; }
    try { if (localStorage.getItem('ba.lite') !== null) { return; } } catch (x) { }
    var n = 0, sum = 0, last = 0;
    function frame(t) {
      if (document.hidden) { return; }
      if (last) { sum += (t - last); n++; }
      last = t;
      if (n < 60) { requestAnimationFrame(frame); return; }
      if (sum / n > 32) {
        de.classList.add('sh-lite');
        try { sessionStorage.setItem('ba.lite.auto', '1'); } catch (x) { }
      }
    }
    setTimeout(function () { requestAnimationFrame(frame); }, 2000);
  }

  function init() {
    buildEdgeToggle();
    watchCrumbs();
    syncAria();
    watchBadge(document.getElementById('snot'));
    watchBadge(document.getElementById('mailBadge'));
    /* on réactive les transitions après le tout premier affichage */
    requestAnimationFrame(function () {
      requestAnimationFrame(function () { document.body.classList.remove('ba-pre'); });
    });
    if (document.readyState === 'complete') { probeFps(); } else { window.addEventListener('load', probeFps); }
  }
  if (document.readyState === 'loading') { document.addEventListener('DOMContentLoaded', init); } else { init(); }
})();
