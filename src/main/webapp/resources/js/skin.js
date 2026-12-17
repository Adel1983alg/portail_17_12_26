
 var SKINS = ['skin-taupe','skin-blue','skin-dark','skin-teal','skin-purple','skin-red'];
   var SKIN_LABELS = {
     'skin-taupe':'Taupe', 'skin-blue':'Bleu',   'skin-dark':'Sombre',
     'skin-teal':'Sauge',  'skin-purple':'Violet','skin-red':'Rubis'
   };

   				  
   				  // SUPPRIMER window.changeSkin = function(skinClass, label) { ... }
		// REMPLACER PAR :
		
		window.applySkinJS = function(skinClass, label) {
		  SKINS.forEach(function(s){ document.body.classList.remove(s); });
		  document.body.classList.add(skinClass);
		  localStorage.setItem('appSkin', skinClass);
		
		  var dot  = document.getElementById('activeSkinDot');
		  var name = document.getElementById('activeSkinName');
		  if (dot)  dot.className = 'sw-dot sw-swatch-' + skinClass.replace('skin-','');
		  if (name) name.textContent = label || SKIN_LABELS[skinClass] || skinClass;
		
		  document.querySelectorAll('.sw-item').forEach(function(el) {
		    el.classList.remove('sw-active');
		    var oc = el.getAttribute('onclick') || '';
			    if (oc.indexOf("'" + skinClass + "'") > -1) {
			      el.classList.add('sw-active');
			    }
		  });
		  // ferme le dropdown
		  var dd = document.getElementById('skinDropdown');
		  if (dd) dd.classList.remove('sw-open');
		};

   window.toggleSkinDropdown = function(btn) {
     var dd = document.getElementById('skinDropdown');
     if (dd) dd.classList.toggle('sw-open');
   };

   // Ferme si clic ailleurs
   document.addEventListener('click', function(e) {
     if (!e.target.closest('.skin-switcher-wrapper')) {
       var dd = document.getElementById('skinDropdown');
       if (dd) dd.classList.remove('sw-open');
     }
   });

   // ── INIT au chargement : skin-taupe par défaut ──
   /*document.addEventListener('DOMContentLoaded', function() {
     var saved = localStorage.getItem('appSkin');
     // Si rien sauvé OU skin sauvé inconnu → skin-taupe par défaut
     if (!saved || SKINS.indexOf(saved) === -1) {
       saved = 'skin-taupe';
     }
     window.changeSkin(saved, SKIN_LABELS[saved]);
   });
   */
   /* Couleur de la scrollbar globale : on recopie le thème actif sur <html>
      (data-scroll-theme="skin-…"). La CSS peut ainsi colorer la scrollbar
      du viewport, y compris en RTL (barre à gauche) et sous Firefox. */
   var SCROLL_THEME_ATTR = 'data-scroll-theme';

   function setScrollTheme(skinClass) {
     document.documentElement.setAttribute(SCROLL_THEME_ATTR, skinClass || 'skin-taupe');
   }

   function readActiveSkin() {
     /* La classe portée par <body> est la seule source de vérité du thème
        réellement appliqué par la CSS. Sans classe = thème taupe par défaut
        (on ne se fie pas à localStorage, qui peut être resté sur un ancien
        thème alors que la page, elle, est bien en taupe). */
     if (document.body) {
       for (var i = 0; i < document.body.classList.length; i++) {
         var c = document.body.classList[i];
         if (c.indexOf('skin-') === 0) { return c; }
       }
     }
     return 'skin-taupe';
   }

   function syncScrollTheme() {
     setScrollTheme(readActiveSkin());
   }
   
   // ── INIT : lit le thème déjà posé sur <body> (ou localStorage) ──
   function initScrollTheme() {
     syncScrollTheme();
     if (document.body && window.MutationObserver) {
       new MutationObserver(syncScrollTheme)
         .observe(document.body, { attributes: true, attributeFilter: ['class'] });
     }
   }
   if (document.readyState === 'loading') {
     document.addEventListener('DOMContentLoaded', initScrollTheme);
   } else {
     initScrollTheme();
   }