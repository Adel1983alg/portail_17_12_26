/**
 * ═══════════════════════════════════════════════════════════════
 *  PORTAIL BA — COMPANION ONBOARDING ENGINE v3.0
 *
 *  NEW in v3:
 *   • tour-* CSS class selectors (menu-patch.md applied)
 *   • Role-aware UX: UPLOAD / CONSULT / METIER / VALIDER_FILES / BIGBOSS
 *   • Role auto-detected from DOM (Spring Security tags rendered)
 *   • Sophisticated 60+ entry KB with action routing
 *   • Actions: navigate, click-element, open-dropdown, open-theme
 *   • Extensible: window.PortailCompanion.addKB(entry) for custom words
 *   • Context path auto-detected
 *   • 100% offline — zero CDN, no fetch(), no AI server
 * ═══════════════════════════════════════════════════════════════ */
(function (W, D) {
  'use strict';

  /* ─────────────────────────────────────────
   * 0. CONFIG
   * ───────────────────────────────────────── */
  var CFG = {
    STORAGE_KEY      : 'cp_seen_v3',
    TOUR_KEY         : 'cp_done_tours',
    PENDING_KEY      : 'cp_pending_tour',
    ROLE_KEY         : 'cp_role',
    POPOVER_GAP      : 16,
    SCROLL_OFFSET    : 80,
    FIRST_VISIT_DELAY: 1800,
    /* JSON knowledge-base (external dictionary). Embedded KB stays as a
       zero-risk fallback; the JSON file enriches/overrides it when present. */
    JSON_KB          : 'companion-data.json',
    JSON_KB_URLS     : function () {
      var ctx = CFG.CTX || '';
      var urls = [];
      /* Same directory as the script itself (most reliable when deployed). */
      try {
        var s = document.querySelector('script[src*="companion"][src$="companion.js"], script[src*="companion.js"]');
        if (s) {
          var base = s.src.replace(/companion\.js[^/]*$/, '');
          urls.push(base + 'companion-data.json');
        }
      } catch (e) { /* ignore */ }
      /* JSF resource layout candidates */
      urls.push(ctx + '/javax.faces.resource/companion-data.json?ln=js');
      urls.push(ctx + '/js/companion-data.json');
      urls.push(ctx + '/resources/js/companion-data.json');
      return urls;
    },
    /* CTX = first URL path segment, e.g. /portailBA (auto-detected) */
    CTX : (function () {
      try { var m = W.location.pathname.match(/^(\/[^\/]+)/); return m ? m[1] : ''; }
      catch (e) { return ''; }
    }()),
    /* LOGO PATH — FIX #1 (v4.1):
       The real brand file used by the app is images/IMG/logo_full.png
       (see template.xhtml "logo" define). Detection order:
        1. any <img> with class "logo"  or  src containing "logo_full"
        2. header brand img inside .logo/.navbar-brand/.main-header
        3. legacy t0.png scan (kept for backward-compat)
        4. manual JSF URL built from CTX (same mapping as p:graphicImage)
       An async validator (ensureLogo) later re-verifies by actually
       preloading the chosen URL; if nothing loads, a pure inline-SVG
       brand mark is used so the bubble NEVER shows a broken/anchor icon. */
    get LOGO_PATH () {
      if (_logoOverride) return _logoOverride;
      var src = pickLogoGuess();
      return src;
    }
  };

  /* ─────────────────────────────────────────
   * 1. ROLE DETECTION
   *    Reads DOM rendered by Spring Security tags.
   *    Falls back to sessionStorage cache across pages.
   * ───────────────────────────────────────── */

  /* ═════════════════════════════════════════════════════════
   * LOGO RESOLUTION — pick, validate, guarantee.
   * The app's real brand file is images/IMG/logo_full.png.
   * We prefer any already-rendered logo <img>, validate the
   * chosen URL by preloading it, and as a last resort use an
   * inline SVG brand mark (gold/blue) — so the bubble never
   * shows a broken image or the old ⚓ fallback.
   * ═════════════════════════════════════════════════════════ */
  var _logoOverride = null;

  function pickLogoGuess () {
    var ctx = CFG.CTX || '';
    var imgs = null;
    try { imgs = D.querySelectorAll('img.logo, img[src*="logo_full"], img[src*="IMG/t0"], img[src*="t0.png"]'); } catch (e) { imgs = null; }
    if (imgs && imgs.length) {
      for (var i = 0; i < imgs.length; i++) {
        var s = imgs[i].getAttribute('src') || imgs[i].src || '';
        if (s && s.indexOf('http') === 0 && s.indexOf(ctx) !== -1) return s;   /* absolute JSF URL already */
        if (s && s.indexOf('/') === 0) return s;                                /* root-relative */
        if (s) return ctx + '/' + s.replace(/^\.\//, '');
      }
    }
    /* Manual mapping — p:graphicImage "/resources/images/IMG/logo_full.png"
       renders to {ctx}/javax.faces.resource/IMG/logo_full.png?ln=images */
    return ctx + '/javax.faces.resource/IMG/logo_full.png?ln=images';
  }

  var LOGO_SVG_FALLBACK =
    'data:image/svg+xml;charset=utf-8,' + encodeURIComponent(
      '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64">' +
        '<defs><linearGradient id="g" x1="0" y1="0" x2="1" y2="1">' +
          '<stop offset="0" stop-color="#E1CD5E"/><stop offset="1" stop-color="#A4741F"/>' +
        '</linearGradient></defs>' +
        '<circle cx="32" cy="32" r="30" fill="#002F5C" stroke="url(#g)" stroke-width="3"/>' +
        '<rect x="20" y="24" width="24" height="18" rx="2" fill="url(#g)"/>' +
        '<rect x="26" y="18" width="12" height="6" rx="2" fill="#E1CD5E"/>' +
        '<circle cx="29" cy="31" r="2" fill="#002F5C"/><circle cx="35" cy="31" r="2" fill="#002F5C"/>' +
        '<path d="M28 34h8" stroke="#002F5C" stroke-width="2" stroke-linecap="round"/>' +
      '</svg>');

  function logoCandidates () {
    var list = [];
    try {
      var imgs = D.querySelectorAll('img.logo, img[src*="logo_full"], img[src*="IMG/t0"]');
      for (var i = 0; i < imgs.length; i++) {
        var s = imgs[i].getAttribute('src') || '';
        if (s) list.push(s.charAt(0)==='/' ? s : (CFG.CTX ? CFG.CTX + '/' : '') + s);
      }
    } catch (e) { /* ignore */ }
    list.push((CFG.CTX||'') + '/javax.faces.resource/IMG/logo_full.png?ln=images');
    list.push((CFG.CTX||'') + '/javax.faces.resource/IMG/t0.png?ln=images');
    list.push(LOGO_SVG_FALLBACK);
    /* de-duplicate */
    var seen = {}, out = [];
    for (var j = 0; j < list.length; j++) {
      var u = list[j];
      if (!seen[u]) { seen[u] = 1; out.push(u); }
    }
    return out;
  }

  function applyLogo (url) {
    try {
      var imgs = D.querySelectorAll('img.cp-bubble-logo, img.cp-avatar-logo');
      for (var i = 0; i < imgs.length; i++) imgs[i].src = url;
    } catch (e) { /* ignore */ }
  }

  function ensureLogo () {
    var cands = logoCandidates();
    var i = 0;
    (function tryNext () {
      if (i >= cands.length) return;
      var u = cands[i++];
      var im = new Image();
      im.onload = function () {
        if (im.naturalWidth && im.naturalWidth > 4) {
          _logoOverride = u;
          applyLogo(u);
        } else { tryNext(); }
      };
      im.onerror = function () { tryNext(); };
      im.src = u;
    })();
  }

  /* Give the <img onerror> handlers a stable, tiny reference to the
     guaranteed SVG brand mark (keeps inline HTML strings small). */
  W.__cpLogoFb = LOGO_SVG_FALLBACK;

  var ROLES = {
    BIGBOSS       : false,
    UPLOAD        : false,
    CONSULT       : false,
    METIER        : false,
    VALIDER_FILES : false,
    MANAGER_BANK  : false,
    BANK_MANAGER  : false,
    CONSULTDGE    : false,
    CONSULTDGIG   : false,
    CONSULTFILES  : false,
    EDITCOMPLEMENT: false,
    ADD_BP        : false
  };

  function detectRoles () {
    /* Heuristic 0: server-rendered role markers (Spring Security sec:authorize).
       Each marker is a tiny hidden node like <span data-cp-role="VALIDER_FILES">
       rendered ONLY when the authenticated user holds that authority. This is
       the single most reliable signal and works on every page thanks to the
       markers added in top-bar.xhtml. */
    var markers = null;
    try { markers = D.querySelectorAll('[data-cp-role]'); } catch (e) { markers = null; }
    if (markers && markers.length) {
      for (var mi = 0; mi < markers.length; mi++) {
        var rn = (markers[mi].getAttribute('data-cp-role') || '').toUpperCase();
        if (ROLES.hasOwnProperty(rn)) ROLES[rn] = true;
      }
    }
    /* Heuristic 1: look for role-specific menu items rendered by Spring Security */
    if (ROLES.BIGBOSS === false &&
        D.querySelector('.tour-admin-menu, a[href*="poolMetrics"], a[href*="listOrganisme"]')) {
      ROLES.BIGBOSS = true;
    }
    if (ROLES.UPLOAD === false &&
        D.querySelector('.tour-upload-link, a[id$="linkUP3"]')) {
      ROLES.UPLOAD = true;
    }
    if (ROLES.CONSULT === false && ROLES.CONSULTDGE === false &&
        ROLES.CONSULTDGIG === false && ROLES.CONSULTFILES === false &&
        D.querySelector('.tour-agenda-link, a[href*="agenda4all"]')) {
      /* shared by several roles — refine below */
      ROLES.CONSULT = true;
    }
    if (ROLES.ADD_BP === false &&
        D.querySelector('a[href*="transactionBanque"]')) {
      ROLES.ADD_BP = true;
    }
    if (ROLES.BIGBOSS === false &&
        D.querySelector('.tour-pool-link, a[href*="poolMetrics"]')) {
      ROLES.BIGBOSS = true;
    }
    /* Heuristic 2: hidden inputs set by sessionMB (already in top-bar.xhtml) */
    var u = D.getElementById('us99');
    /* no role info from us99, but we note username */
    if (u) CFG.USERNAME = u.value || '';

    /* Heuristic 3: if BIGBOSS menu present, user is not just UPLOAD */
    if (ROLES.BIGBOSS) {
      ROLES.UPLOAD = false; /* BIGBOSS has separate admin menu */
    }

    /* Cache in sessionStorage for pages that don't render all menus */
    var cached = ssGet(CFG.ROLE_KEY);
    if (!ROLES.BIGBOSS && !ROLES.UPLOAD && cached) {
      try {
        var c = JSON.parse(cached);
        Object.keys(c).forEach(function (k) { if (c[k]) ROLES[k] = true; });
      } catch (e) { /* ignore */ }
    } else {
      ssSet(CFG.ROLE_KEY, JSON.stringify(ROLES));
    }
  }

  /* Convenience: what the current user CAN do */
  function can (cap) {
    switch (cap) {
      case 'upload'        : return ROLES.UPLOAD || ROLES.EDITCOMPLEMENT;
      case 'download'      : return true; /* everyone with session can download their own results */
      /* FIX point 3: downloading EMPTY CANEVAS templates is only relevant
         to roles that actually deposit files (UPLOAD/EDITCOMPLEMENT).
         CONSULT/METIER/VALIDER_FILES never fill or submit canevas. */
      case 'downloadCanevas': return ROLES.UPLOAD || ROLES.EDITCOMPLEMENT;
      case 'agenda'        : return ROLES.UPLOAD || ROLES.CONSULT || ROLES.METIER ||
                                ROLES.VALIDER_FILES || ROLES.CONSULTDGE ||
                                ROLES.CONSULTDGIG || ROLES.CONSULTFILES ||
                                ROLES.BIGBOSS;
      case 'validate'      : return ROLES.VALIDER_FILES;
      case 'selectBank'    : return ROLES.VALIDER_FILES || ROLES.CONSULT || ROLES.METIER ||
                                ROLES.CONSULTDGE || ROLES.CONSULTDGIG || ROLES.CONSULTFILES;
      case 'admin'     : return ROLES.BIGBOSS;
      case 'bp'        : return ROLES.ADD_BP;
      default          : return false;
    }
  }

  /* Role display label */
  function roleLabel () {
    if (ROLES.BIGBOSS)       return 'Administrateur';
    if (ROLES.UPLOAD)        return 'Déposant';
    if (ROLES.VALIDER_FILES) return 'Valideur';
    if (ROLES.METIER)        return 'Métier';
    if (ROLES.CONSULT)       return 'Consultant';
    if (ROLES.MANAGER_BANK || ROLES.BANK_MANAGER) return 'Responsable Banque';
    return 'Utilisateur';
  }

  /* ─────────────────────────────────────────
   * 2. TOUR DEFINITIONS
   *    All selectors use tour-* classes first
   * ───────────────────────────────────────── */
  var ALL_TOURS = {

    welcome: {
      id: 'welcome', title: 'Bienvenue', icon: '🏦',
      roles: null, /* shown to everyone */
      steps: [
        {
          selector : '.main-header .logo, .navbar-brand, .logo-lg',
          title    : 'Portail Banque d\'Algérie',
          body     : 'Bienvenue ! Je suis votre assistant de navigation. Ce portail gère les déclarations réglementaires de la Banque d\'Algérie.'
        },
        {
          selector : 'ul.sidebar-menu.tree',
          title    : 'Menu de navigation',
          body     : 'Le menu latéral s\'adapte à votre profil <strong>#{ROLE}</strong>. Seules les sections autorisées s\'affichent.'
        },
        {
          /* FIX #4: detail the files menu and its sub-menus */
          selector   : '.tour-files-menu, li.treeview:has(.tour-upload-link)',
          fallback   : '.sidebar-menu li.treeview',
          title      : 'Opérations sur les fichiers',
          body       : 'Ce menu principal contient deux sous-menus :<br><strong>① Téléverser</strong> — déposer un rapport réglementaire rempli (xlsx, csv, pdf)<br><strong>② Télécharger</strong> — télécharger des <em>canevas vides</em> de déclarations mis à disposition par la Banque d\'Algérie, à remplir au niveau de votre banque avant de les téléverser.',
          beforeShow : 'expandFilesMenu'
        },
        {
          /* FIX #4: detail the stats/agenda menu — covers both the classic
             « Statistiques » menu (UPLOAD/CONSULT…) and the « Historique »
             menu (BIGBOSS). tour-* classes are added in menu.xhtml. */
          selector   : '.tour-stats-menu, .tour-historique-menu, li.treeview:has(.tour-agenda-link)',
          fallback   : '.sidebar-menu li.treeview.tour-stats-menu',
          title      : 'Statistiques & Agenda',
          body       : 'Ce menu donne accès à l\'<strong>Agenda des dépôts</strong> : un calendrier mensuel interactif. Chaque pastille représente un fichier que vous avez téléversé. Vous pouvez :<br>• <strong>Consulter l\'état</strong> de chaque dépôt (validé ✅, rejeté ❌, en attente 🔵)<br>• <strong>Voir le détail</strong> du dépôt (montants, période, date)<br>• <strong>Télécharger le PDF</strong> de la déclaration générée<br>• <strong>Télécharger le rapport associé</strong> s\'il existe (fichier lié au dépôt)',
          beforeShow : 'expandStatsMenu'
        },
        {
          selector   : '.tour-profile-menu, li.dropdown.user.user-menu',
          title      : 'Votre profil utilisateur',
          body       : 'Cliquez sur votre photo pour accéder à votre profil, <strong>modifier votre mot de passe</strong> ou vous déconnecter.',
          beforeShow : 'openProfileDropdown'
        },
        {
          selector   : '.tour-theme-switcher, .skin-switcher-wrapper, .skin-switcher-btn',
          title      : 'Personnalisation du thème',
          body       : 'Changez l\'apparence : Taupe, Bleu marine, Sombre, Sauge, Violet, Rubis, Néon Glass. Votre choix est sauvegardé.',
          beforeShow : 'openThemeSwitcher'
        },
        {
          /* FIX #3: logout button in sidebar — last line of the menu.
             tour-logout-sidebar/tour-logout-link are added in menu.xhtml. */
          selector   : '.tour-logout-sidebar > a, .tour-logout-sidebar a, .sidebar-menu > li:last-child > a, a[href*="logout"].ui-link',
          fallback   : '.sidebar-menu li:last-child a',
          title      : 'Déconnexion depuis le menu',
          body       : 'Vous pouvez également vous déconnecter via ce bouton rouge dans le menu latéral. Il ferme votre session de manière sécurisée. Pensez toujours à vous déconnecter avant de quitter votre poste.'
        }
      ]
    },

    upload: {
      id: 'upload', title: 'Déposer un fichier', icon: '📤',
      roles: ['UPLOAD', 'EDITCOMPLEMENT'],
      navigateFirst: '/user/fileUploadTabView',
      steps: [
        {
          selector   : '.tour-files-menu, li.treeview:has(.tour-upload-link)',
          fallback   : '.sidebar-menu li.treeview',
          title      : 'Menu — Opérations fichiers',
          body       : 'Ce menu regroupe le <strong>Téléversement</strong> et la <strong>Consultation / Téléchargement</strong>. Cliquez pour l\'ouvrir.',
          beforeShow : 'expandFilesMenu'
        },
        {
          selector   : '.tour-upload-link, a[id$="linkUP3"]',
          fallback   : '.sidebar-menu .treeview-menu li:first-child a',
          title      : 'Accéder au Téléversement',
          body       : 'Ce lien vous amène à la page de dépôt de fichiers réglementaires.',
          beforeShow : 'expandFilesMenu'
        },
        {
          selector : '#tabViewId .ui-tabs-nav, .ui-tabview-nav, .ui-tabs.ui-tabs-left',
          fallback : '.ui-tabview',
          title    : 'Étape 1 — Choisir le secteur (catégorie)',
          body     : 'À <strong>gauche</strong> se trouvent les secteurs de rapports. Sélectionnez l\'onglet correspondant à votre déclaration : <strong>Rapport mensuel</strong>, <strong>ALC</strong>, <strong>ALU</strong>, <strong>Balance Paiement</strong>…',
          delay    : 400,
          ghost    : true
        },
        {
          selector : '.ui-selectlistbox, #advanced, .ui-selectlistbox-list',
          fallback : 'form .ui-panel:first-of-type',
          title    : 'Étape 2 — Cliquer sur le rapport',
          body     : 'Dans la liste, <strong>cliquez sur le rapport exact</strong> à déposer. Utilisez la <em>recherche</em> pour aller plus vite.<br>⚠️ Au clic, la <strong>fenêtre de dépôt s\'ouvre automatiquement</strong> et le <strong>sélecteur de fichiers</strong> de votre poste peut s\'afficher aussitôt — c\'est le comportement normal de la page (fermez-le si besoin pour continuer la visite).',
          delay    : 300,
          ghost    : true
        },
        {
          selector   : '#uploadNcstFileDialog, .ui-dialog[aria-describedby*="uploadNcstFileDialog"]',
          fallback   : null,
          allowHidden: true,                 /* dialog is hidden until the hook reveals it */
          beforeShow : 'openUploadDialogStep',
          title      : 'Étape 3 — La fenêtre de dépôt s\'ouvre',
          body       : 'Voici la fenêtre <strong>« Téléversement »</strong> qui s\'affiche :<br>• En haut : les <strong>4 étapes</strong> de traitement (Téléversement → Validation → Enregistrement → PDF)<br>• Le nom du <strong>rapport sélectionné</strong><br>• La marque <strong>définitif / provisoire</strong><br>• La zone de <strong>glisser-déposer</strong> du fichier.<br><em>(La visite l\'ouvre sans toucher à votre disque — c\'est votre clic sur le rapport qui déclencherait le vrai sélecteur.</em>',
          delay    : 400,
          skipIfMissing: true,
          ghost    : true
        },
        {
          selector   : '#fileUpId1, #fileUpId1 .ui-fileupload-buttonbar, .ui-fileupload',
          fallback   : null,
          allowHidden: true,                 /* inside the dialog revealed at step 3 */
          title      : 'Étape 4 — Glisser-déposer le fichier',
          body       : 'Faites glisser votre fichier dans la zone pointillée, ou cliquez sur <em>Choisir</em> pour parcourir votre poste.<br>Formats acceptés : <code>.xlsx</code>, <code>.csv</code>, <code>.pdf</code> — Max <strong>50 Mo</strong>.',
          skipIfMissing: true,
          ghost    : true
        },
        {
          selector   : '.ui-fileupload-buttonbar .ui-fileupload-upload, button.ui-fileupload-upload, #fileUpId1 .ui-fileupload-upload',
          fallback   : null,
          allowHidden: true,                 /* inside the dialog revealed at step 3 */
          title      : 'Étape 5 — Envoyer le fichier',
          body       : 'Cliquez sur <strong>Envoyer</strong> pour lancer le téléversement. Le traitement est <strong>asynchrone</strong> — la progression s\'affiche et vous serez notifié par email.<br>Pour certains rapports (ALC), une boîte de <strong>confirmation des correspondances</strong> peut apparaître avant l\'enregistrement.',
          skipIfMissing: true,
          ghost    : true
        },
        {
          selector   : '#pdfDownloadPanel, #pdfDownloadPanelFsWrapper, .ui-panel[id*="pdf"]',
          fallback   : null,
          title      : 'Étape 6 — Télécharger votre PDF',
          body       : 'Le <strong>PDF de votre déclaration</strong> apparaît ici après traitement. Pour l\'ALC : boutons <em>Générer PDF ALC</em> et <em>PDF IRRÉGULARITÉS</em>. Vous le retrouverez aussi dans l\'Agenda.',
          delay      : 100,
          skipIfMissing: true
        }
      ]
    },

    download: {
      id: 'download', title: 'Télécharger un fichier', icon: '📥',
      roles: null,
      steps: [
        {
          selector   : '.tour-files-menu, li.treeview:has(.tour-download-link)',
          fallback   : '.sidebar-menu li.treeview',
          title      : 'Menu — Opérations fichiers',
          body       : 'Ouvrez ce menu pour accéder à la consultation et au téléchargement de vos fichiers.',
          beforeShow : 'expandFilesMenu'
        },
        {
          selector   : '.tour-download-link, a[id$="linkDown"]',
          fallback   : '.sidebar-menu .treeview-menu li:nth-child(2) a',
          title      : 'Consulter et Télécharger',
          body       : 'Ce lien affiche la liste de vos fichiers disponibles au téléchargement. Le badge indique le nombre de fichiers en attente.',
          beforeShow : 'expandFilesMenu'
        }
      ]
    },

    agenda: {
      id: 'agenda', title: 'Agenda des dépôts', icon: '📅',
      roles: null,
      navigateFirst: '/user/agenda4all',
      steps: [
        {
          selector : '.fc-toolbar, .fc-header-toolbar',
          fallback : '#fOrg',
          title    : 'Calendrier des dépôts',
          body     : 'L\'agenda affiche tous vos dépôts sous forme de calendrier. Naviguez par mois avec les flèches.',
          delay    : 500
        },
        {
          selector : '.ba-legend-bar, .ba-legend-pill, .ba-legend',
          fallback : '.fc-view-container',
          title    : 'Légende des couleurs',
          body     : '<span style="color:#4ade80">●</span> Validé &nbsp; <span style="color:#60a5fa">●</span> Déposé &nbsp; <span style="color:#f87171">●</span> Rejeté &nbsp; <span style="color:#fbbf24">●</span> En traitement'
        },
        {
          selector : '.fc-event, .fc-daygrid-event',
          fallback : '.fc-daygrid-body',
          title    : 'Détails d\'un dépôt',
          body     : 'Cliquez sur une pastille pour voir : nom du fichier, état, montants, dates et lien de téléchargement PDF.'
        },
        {
          selector : '#inptOrganisme, [id$="inptOrganisme"]',
          fallback : null,
          title    : 'Filtrer par organisme',
          body     : 'Ce sélecteur vous permet de consulter l\'agenda d\'une banque spécifique (si votre profil le permet).',
          skipIfMissing: true
        }
      ]
    },

    validate: {
      id: 'validate', title: 'Valider des fichiers', icon: '✅',
      roles: ['VALIDER_FILES'],
      steps: [
        {
          selector   : '.tour-agenda-link, a[href*="agenda4all"]',
          beforeShow : 'expandStatsMenu',
          title      : 'Accéder à l\'agenda de validation',
          body       : 'En tant que valideur, vous accédez à l\'agenda de toutes les banques et pouvez traiter les dépôts en attente.'
        },
        {
          selector : '#inptOrganisme, [id$="inptOrganisme"]',
          fallback : 'form .form-group:first-child',
          title    : 'Sélectionner une banque',
          body     : 'Choisissez la banque dont vous souhaitez valider les dépôts. La liste complète des organismes est disponible.'
        },
        {
          selector : '.fc-event, .fc-daygrid-event',
          fallback : '.fc-daygrid-body',
          title    : 'Traiter un dépôt',
          body     : 'Cliquez sur une pastille bleue (en attente) pour l\'ouvrir. Vous pouvez <strong>valider</strong> ou <strong>rejeter</strong> le dépôt avec un motif.'
        }
      ]
    },

    admin: {
      id: 'admin', title: 'Administration', icon: '⚙️',
      roles: ['BIGBOSS'],
      steps: [
        {
          selector   : '.tour-admin-menu, .sidebar-menu .treeview[data-label*="eferentiel"]',
          fallback   : '.sidebar-menu .treeview:first-child',
          title      : 'Référentiel',
          body       : 'Gérez les organismes, utilisateurs, secteurs, directions et fichiers. Ces données alimentent toutes les fonctionnalités.',
          beforeShow : 'expandAdminMenu'
        },
        {
          selector   : '.tour-pool-link, a[href*="poolMetrics"]',
          fallback   : '.sidebar-menu a:nth-child(8)',
          title      : 'Pool Metrics',
          body       : 'Surveillance en temps réel des exécuteurs asynchrones. Vérifiez la charge des pools <em>upload</em> et <em>mail</em> en cas de lenteur.',
          beforeShow : 'expandAdminMenu'
        },
        {
          selector   : '.tour-activeusers-link, a[href*="activeUsers"]',
          fallback   : '.sidebar-menu a:nth-child(9)',
          title      : 'Utilisateurs actifs',
          body       : 'Liste des sessions en cours sur le portail. Utile pour le diagnostic et la supervision.',
          beforeShow : 'expandAdminMenu'
        }
      ]
    },

    profile: {
      id: 'profile', title: 'Profil & Mot de passe', icon: '👤',
      roles: null,
      steps: [
        {
          selector   : '.tour-profile-menu, li.dropdown.user.user-menu',
          title      : 'Ouvrir le menu profil',
          body       : 'Cliquez sur votre photo pour ouvrir votre menu personnel.',
          beforeShow : 'openProfileDropdown'
        },
        {
          selector   : '.tour-change-password, a[href*="changeUserPassword"]',
          fallback   : '.user-footer .btn-success',
          title      : 'Modifier le mot de passe',
          body       : 'Ce bouton vous amène au formulaire de modification de mot de passe. Choisissez un mot de passe fort d\'au moins 8 caractères.',
          beforeShow : 'openProfileDropdown'
        },
        {
          selector   : '.tour-logout-link, a[href*="logout"]',
          fallback   : '.user-footer .btn-danger',
          title      : 'Déconnexion sécurisée',
          body       : 'Ce bouton ferme votre session de manière sécurisée. Déconnectez-vous toujours avant de quitter votre poste.',
          beforeShow : 'openProfileDropdown'
        }
      ]
    },

    theme: {
      id: 'theme', title: 'Changer le thème', icon: '🎨',
      roles: null,
      steps: [
        {
          selector   : '.tour-theme-switcher, .skin-switcher-btn',
          title      : 'Sélecteur de thème',
          body       : 'Cliquez ici pour ouvrir la palette de thèmes disponibles.',
          beforeShow : 'openThemeSwitcher'
        },
        {
          selector   : '.skin-switcher-dropdown, #skinDropdown',
          fallback   : '.skin-switcher-wrapper',
          title      : 'Thèmes disponibles',
          body       : 'Choisissez parmi : <strong>Taupe</strong> (chaud), <strong>Bleu</strong> (officiel), <strong>Sombre</strong> (anthracite), <strong>Sauge</strong> (vert), <strong>Violet</strong>, <strong>Rubis</strong>, <strong>Néon Glass</strong>. Le choix est sauvegardé en session.',
          beforeShow : 'openThemeSwitcher'
        }
      ]
    }
  };

  /* ─────────────────────────────────────────
   * 3. KNOWLEDGE BASE — 60+ entries
   *    action types:
   *      reply    → show text + chips
   *      navigate → window.location
   *      click    → querySelector.click()
   *      tour     → start named tour
   *      tours    → show tour picker
   *      close    → close window
   * ───────────────────────────────────────── */
  var KB = [

    /* ══════════════════════════════════════════════════════════
       1. MOT DE PASSE & PROFIL
       ══════════════════════════════════════════════════════════ */
    { id:'profile_password',
      kx:[/\bpass\b/i, /passeword/i, /passwd/i, /\bpasse\b/i, /\bpw\b/i,
          /mot de passe/i, /password/i, /modifier.{0,15}mot de passe/i,
          /changer.{0,15}(pass|password|mdp)/i, /\bmdp\b/i, /reset/i,
          /nouveau.{0,10}(pass|mot de passe)/i, /ancien.{0,10}(pass|mot de passe)/i,
          /mon compte/i, /\bprofil\b/i, /\bphoto\b/i, /informations? compte/i,
          /qui suis-?je/i, /mes informations/i, /fiche utilisateur/i,
          /accéder.{0,10}profil/i, /ouvrir.{0,10}profil/i, /voir.{0,10}profil/i],
      a:'reply',
      r:'Pour gérer votre profil ou modifier votre mot de passe :<br>'+
        '1. Cliquez sur votre <strong>photo</strong> ou votre <strong>nom</strong> en haut à droite pour ouvrir le menu personnel.<br>'+
        '2. Cliquez sur le bouton vert <strong>« Changer mot de passe »</strong>.<br>'+
        '3. Choisissez un mot de passe fort d\'au moins 8 caractères combinant lettres, chiffres et symboles.<br><br>'+
        'C\'est ici également que vous pouvez accéder à vos informations de compte et vous <strong>déconnecter</strong>.<br><br>'+
        'Mot de passe oublié ou problème de connexion → contactez l\'administrateur : '+
        '<a href="mailto:belattar@bank-of-algeria.dz" style="color:var(--cp-gold)">belattar@bank-of-algeria.dz</a>',
      c:['Accéder au profil','Visite guidée Profil','Contacter l\'admin']
    },

    /* ══════════════════════════════════════════════════════════
       2. TÉLÉVERSEMENT / UPLOAD DE FICHIERS
       ══════════════════════════════════════════════════════════ */
    { id:'file_upload',
      kx:[/\bupload\b/i, /téléverser/i, /uploader/i, /\bdéposer\b/i, /envoyer.{0,10}fichier/i,
          /\bfichier\b.{0,15}(envoyer|déposer)/i, /\brapport\b/i, /\bmensuel\b/i,
          /\balc\b/i, /\balu\b/i, /balance.{0,10}paiement/i, /\bsoumettre\b/i,
          /nouveau.{0,10}dépôt/i, /allocation touristique/i, /touristique/i,
          /comment.{0,15}déposer/i, /catégorie.{0,10}rapport/i, /onglet.{0,10}rapport/i,
          /choisir.{0,10}rapport/i, /quel rapport/i],
      a:'reply',
      r:'Pour <strong>téléverser</strong> un rapport réglementaire rempli (formats acceptés : <code>.xlsx</code>, <code>.csv</code>, <code>.pdf</code> — Max 50 Mo) :<br>'+
        '• Ouvrez le menu <strong>Opérations sur les fichiers → Téléverser</strong> (ou naviguez vers <em>/user/fileUploadTabView.xhtml</em>).<br>'+
        '<strong>Étape 1 :</strong> Sélectionnez l\'onglet de catégorie (<em>Rapport mensuel</em>, <em>ALC / ALU</em> ou <em>Balance Paiement</em>).<br>'+
        '<strong>Étape 2 :</strong> Choisissez le rapport exact dans la liste (filtre de recherche disponible).<br>'+
        '<strong>Étape 3 :</strong> Glissez-déposez votre fichier ou cliquez sur <em>Choisir</em>.<br>'+
        '<strong>Étape 4 :</strong> Cliquez sur le bouton d\'envoi. Le traitement est <strong>asynchrone</strong> — vous recevrez une notification par email.',
      c:['Aller à la page Upload','Visite guidée Upload','Voir mes dépôts'],
      rolesRequired: ['UPLOAD','EDITCOMPLEMENT']
    },

    /* ══════════════════════════════════════════════════════════
       3. TÉLÉCHARGEMENT DE CANEVAS / MODÈLES VIDES
       ══════════════════════════════════════════════════════════ */
    { id:'file_download',
      kx:[/télécharger/i, /\bcanevas\b/i, /\bmodèle\b/i, /\bgabarit\b/i, /\bvide\b/i,
          /formulaire/i, /\bdownload\b/i, /téléchargement/i, /maquette.{0,10}rapport/i,
          /fichier.{0,10}modèle/i, /récupérer.{0,10}modèle/i],
      a:'reply',
      r:'Avant de téléverser une déclaration, vous devez récupérer les modèles officiels fournis par la Banque d\'Algérie :<br>'+
        '1. Allez dans le menu <strong>Opérations sur les fichiers</strong>.<br>'+
        '2. Sélectionnez le sous-menu <strong>Télécharger</strong>.<br>'+
        '3. Téléchargez les <strong>canevas vides</strong> de déclarations réglementaires mis à disposition.<br>'+
        '4. Remplissez le modèle au niveau de votre banque avant de revenir le <strong>téléverser</strong>.',
      c:['Visite guidée Téléchargement','Aller à la page Upload'],
      rolesRequired: ['UPLOAD','EDITCOMPLEMENT','CONSULT']
    },

    /* ══════════════════════════════════════════════════════════
       3b. RÉCUPÉRER UN PDF DÉJÀ GÉNÉRÉ (dépôt existant)
       ══════════════════════════════════════════════════════════ */
    { id:'pdf_retrieve',
      kx:[/\bpdf\b/i, /récupérer.{0,10}pdf/i, /télécharger.{0,10}pdf/i,
          /pdf.{0,10}(manquant|perdu|non reçu)/i, /pdf.{0,10}allocation/i,
          /pas reçu.{0,10}pdf/i, /pas.{0,10}pu.{0,10}télécharger/i],
      a:'reply',
      r:'Si vous n\'avez pas pu télécharger le PDF lors du dépôt :<br>'+
        '1. Ouvrez l\'<strong>Agenda</strong><br>'+
        '2. Naviguez au mois du dépôt concerné<br>'+
        '3. Cliquez sur la pastille du rapport<br>'+
        '4. Cliquez sur <em>Télécharger PDF</em> dans la fiche détail',
      c:['Aller à l\'agenda','Visite guidée Agenda']
    },

    /* ══════════════════════════════════════════════════════════
       4. AGENDA & COULEURS DES PASTILLES (SUIVI)
       ══════════════════════════════════════════════════════════ */
    { id:'agenda_tracking',
      kx:[/\bagenda\b/i, /\bcalendrier\b/i, /\bsuivi\b/i, /\bpastille\b/i, /\bcouleur\b/i,
          /\bétat\b/i, /\bstatut\b/i, /\bvalidé\b/i, /\brejeté\b/i, /en attente/i,
          /\bvert\b/i, /\bbleu\b/i, /\brouge\b/i, /\bjaune\b/i, /historique.{0,10}dépôt/i,
          /mes dépôts/i, /voir.{0,10}dépôts/i, /consulter.{0,10}dépôts/i,
          /où en est/i, /traitement/i, /\bpending\b/i, /erreur.{0,10}dépôt/i,
          /fichier.{0,10}refusé/i, /non accepté/i, /\binvalid/i, /redéposer/i,
          /corriger.{0,10}dépôt/i, /remplacer.{0,10}fichier/i, /état.{0,10}dépôt/i],
      a:'reply',
      r:'L\'<strong>Agenda des dépôts</strong> est un calendrier mensuel interactif qui vous permet de suivre l\'état de vos fichiers téléversés. Voici la signification des couleurs des pastilles :<br>'+
        '<span style="color:#4ade80">●</span> <strong>Vert</strong> : Validé ✅<br>'+
        '<span style="color:#60a5fa">●</span> <strong>Bleu</strong> : Déposé / En attente de validation 🔵<br>'+
        '<span style="color:#f87171">●</span> <strong>Rouge</strong> : Rejeté ❌ (motif de rejet consultable)<br>'+
        '<span style="color:#fbbf24">●</span> <strong>Jaune</strong> : En traitement 🟡<br><br>'+
        'En cliquant sur une pastille, vous pouvez consulter le détail (montants, période, date), télécharger le <strong>PDF de la déclaration générée</strong> et le rapport associé s\'il existe.',
      c:['Aller à l\'agenda','Visite guidée Agenda','Filtrer par banque']
    },

    /* ══════════════════════════════════════════════════════════
       5. VALIDATION DE FICHIERS (RÔLE VALIDEUR)
       ══════════════════════════════════════════════════════════ */
    { id:'file_validation',
      kx:[/\bvalider\b/i, /\bvalidation\b/i, /\bapprouver\b/i, /rejeter.{0,10}dépôt/i,
          /motif.{0,10}rejet/i, /traiter.{0,10}dépôt/i, /\bdécision\b.{0,10}dépôt/i],
      a:'reply',
      r:'Si vous possédez le rôle <strong>Valideur</strong>, vous pouvez traiter les fichiers reçus depuis l\'Agenda (<em>/user/agenda4all</em>) :<br>'+
        '1. <strong>Sélectionnez la banque</strong> dont vous souhaitez traiter les dépôts via le filtre d\'organisme.<br>'+
        '2. Repérez les pastilles <span style="color:#60a5fa">bleues</span> (dépôts en attente de validation).<br>'+
        '3. Cliquez sur la pastille pour ouvrir le volet de traitement.<br>'+
        '4. Vous pouvez alors <strong>Valider</strong> le dépôt ✅ ou le <strong>Rejeter avec un motif obligatoire</strong> ❌.',
      c:['Visite guidée Validation','Aller à l\'agenda'],
      rolesRequired: ['VALIDER_FILES']
    },

    /* ══════════════════════════════════════════════════════════
       6. RECHERCHE / FILTRE PAR ORGANISME (BANQUE)
       ══════════════════════════════════════════════════════════ */
    { id:'agenda_filter',
      kx:[/\bfiltrer\b/i, /\borganisme\b/i, /banque spécifique/i, /chercher.{0,10}banque/i,
          /liste.{0,10}organismes/i, /choisir.{0,10}banque/i, /sélectionner.{0,10}banque/i,
          /filtrer.{0,10}banque/i],
      a:'reply',
      r:'Le sélecteur de filtrage par organisme vous permet de changer de vue de calendrier instantanément.<br>'+
        'Cette option est affichée en haut des pages Agenda et Validation selon les droits accordés à votre profil (<em>Valideur, Consultant, Métier</em>).',
      c:['Aller à l\'agenda'],
      rolesRequired: ['VALIDER_FILES','CONSULT','METIER','BIGBOSS']
    },

    /* ══════════════════════════════════════════════════════════
       7. PERSONNALISATION DES THÈMES
       ══════════════════════════════════════════════════════════ */
    { id:'theme_customization',
      kx:[/\bthème\b/i, /\bskin\b/i, /\bpalette\b/i, /personnaliser/i, /\bapparence\b/i,
          /\btaupe\b/i, /\bdoré\b/i, /\bnéon\b/i, /\bglass\b/i, /\bsombre\b/i, /\bdark\b/i,
          /\bsauge\b/i, /\blook\b/i, /\binterface\b/i, /mode nuit/i, /changer.{0,10}couleur/i],
      a:'reply',
      r:'Le Portail BA propose <strong>7 thèmes visuels</strong> adaptés à vos préférences, accessibles depuis l\'icône palette 🎨 dans la barre supérieure :<br>'+
        '• <strong>Taupe Doré</strong> — Chaud et institutionnel <em>(recommandé)</em><br>'+
        '• <strong>Néon Glass</strong> — Électrique, moderne, style vitré<br>'+
        '• <strong>Bleu Marine</strong> — Officiel et de nuit<br>'+
        '• <strong>Sombre</strong> — Anthracite et épuré<br>'+
        '• <strong>Sauge</strong>, <strong>Violet</strong> ou <strong>Rubis</strong><br><br>'+
        'Votre choix est sauvegardé automatiquement pour toute la durée de votre session.',
      c:['Ouvrir le sélecteur de thème','Visite guidée Thème']
    },

    /* ══════════════════════════════════════════════════════════
       8. ADMINISTRATION & SUPERVISION TECH (RÔLE BIGBOSS)
       ══════════════════════════════════════════════════════════ */
    { id:'admin_tech',
      kx:[/\badmin\b/i, /administration/i, /référentiel/i, /\bpool\b/i, /\bmetrics\b/i,
          /\bthreads\b/i, /\blenteur\b/i, /file d.?attente/i, /utilisateurs actifs/i,
          /\bsession\b/i, /\bdiagnostic\b/i, /\bbigboss\b/i, /gestion utilisateurs/i,
          /gestion organismes/i, /performance/i, /\blent\b/i, /saturation/i, /surchargé/i],
      a:'reply',
      r:'Pour les profils administrateurs (<strong>BIGBOSS</strong>), le menu d\'administration permet de superviser la plateforme :<br>'+
        '• <strong>Référentiel</strong> : gestion des organismes, utilisateurs, secteurs, directions et fichiers<br>'+
        '• <strong>Pool Metrics</strong> : surveillance temps réel des exécuteurs asynchrones (threads upload/mail et file d\'attente). <em>À vérifier en priorité en cas de lenteur !</em><br>'+
        '• <strong>Utilisateurs actifs</strong> : liste des sessions HTTP en cours pour le diagnostic',
      c:['Visite guidée Admin'],
      rolesRequired: ['BIGBOSS']
    },

    /* ══════════════════════════════════════════════════════════
       9. DÉCONNEXION & SÉCURITÉ
       ══════════════════════════════════════════════════════════ */
    { id:'logout_security',
      kx:[/déconnexion/i, /\bquitter\b/i, /déconnecter/i, /\blogout\b/i, /fermer.{0,10}session/i,
          /\bsécurité\b/i, /quitter.{0,10}poste/i, /\bsortir\b/i, /se déconnecter/i,
          /\bexit\b/i, /sign.?out/i, /quitter.{0,10}portail/i, /fermer.{0,10}compte/i,
          /clôturer.{0,10}session/i, /session expirée/i, /timeout/i, /inactivité/i, /reconnexion/i],
      a:'reply',
      r:'Pour fermer votre session de manière entièrement sécurisée, deux options s\'offrent à vous :<br>'+
        '• Le <strong style="color:rgba(248,113,113,.9)">bouton rouge Déconnexion</strong> situé tout en bas du menu latéral gauche<br>'+
        '• Le lien de déconnexion dans votre menu Profil en haut à droite<br><br>'+
        '<strong>Rappel de sécurité :</strong> Pensez toujours à vous déconnecter avant de quitter votre poste de travail.',
      c:['Accéder au profil']
    },

    /* ══════════════════════════════════════════════════════════
       10. FORMAT FICHIER / TAILLE / CONTRAINTES TECHNIQUES
       ══════════════════════════════════════════════════════════ */
    { id:'file_format',
      kx:[/format.{0,10}fichier/i, /format.{0,10}accepté/i, /\bextension\b/i, /\bxlsx\b/i,
          /\bcsv\b/i, /\bexcel\b/i, /type.{0,10}fichier/i, /taille.{0,10}maximale/i,
          /\b50 ?mo\b/i],
      a:'reply',
      r:'Le portail accepte les formats :<br>'+
        '• <strong>.xlsx</strong> — Excel (recommandé)<br>'+
        '• <strong>.csv</strong> — Valeurs séparées par virgule<br>'+
        '• <strong>.pdf</strong> — pour certains rapports<br>'+
        'Taille maximale : <strong>50 Mo</strong> par fichier. Le fichier doit correspondre exactement au modèle officiel.',
      c:['Télécharger le modèle','Aller à la page Upload'],
      rolesRequired: ['UPLOAD','EDITCOMPLEMENT']
    },

    /* ══════════════════════════════════════════════════════════
       11. ERREUR GÉNÉRALE / BUG TECHNIQUE
       ══════════════════════════════════════════════════════════ */
    { id:'general_error',
      kx:[/\berreur\b/i, /\bbug\b/i, /\bproblème\b/i, /ne fonctionne pas/i, /\bbloqué\b/i,
          /page blanche/i, /chargement infini/i],
      a:'reply',
      r:'En cas d\'erreur :<br>'+
        '1. <strong>Rafraîchissez</strong> la page (F5)<br>'+
        '2. Videz le <strong>cache</strong> navigateur (Ctrl+Maj+Suppr)<br>'+
        '3. Réessayez avec un autre <strong>navigateur</strong><br>'+
        '4. Si le problème persiste → contactez l\'administrateur avec une capture d\'écran : '+
        '<a href="mailto:belattar@bank-of-algeria.dz" style="color:var(--cp-gold)">belattar@bank-of-algeria.dz</a>',
      c:['Contacter l\'admin','OK, merci !']
    },

    /* ══════════════════════════════════════════════════════════
       12. RÔLE / PERMISSIONS / DROITS D'ACCÈS
       ══════════════════════════════════════════════════════════ */
    { id:'roles_permissions',
      kx:[/\brôle\b/i, /\bpermission\b/i, /\bdroit\b/i, /\baccès\b/i, /que puis-?je faire/i,
          /mes droits/i, /\bautorisé\b/i, /autorisation/i],
      a:'dynamic', /* resolved at runtime via buildRoleSummary() */
      c:['OK, merci !']
    },

    /* ══════════════════════════════════════════════════════════
       13. AIDE GÉNÉRALE
       ══════════════════════════════════════════════════════════ */
    { id:'help_general',
      kx:[/^aide$/i, /\bhelp\b/i, /\bassistance\b/i, /\bsupport\b/i, /que faire/i,
          /^comment$/i, /besoin d.?aide/i, /pas compris/i, /^bonjour/i, /^salut/i,
          /^bonsoir/i, /menu/i, /navigation/i, /sidebar/i, /barre latérale/i,
          /où trouver/i],
      a:'reply',
      r:'Bonjour ! Je suis l\'assistant du <strong>Portail Banque d\'Algérie</strong>.<br>'+
        'Je peux vous aider sur : dépôt et téléversement de fichiers, récupération de PDF, consultation de l\'agenda, gestion du profil et mot de passe, navigation et thèmes.<br>'+
        'Que souhaitez-vous faire ?',
      c:null /* resolved dynamically via buildDefaultChips() */
    }
  ];

  /* ─────────────────────────────────────────
   * 3b. EXTERNAL KB — companion-data.json
   *    The embedded KB (above) is the zero-risk fallback. At startup we fetch
   *    the external dictionary (when deployed) and MERGE it: entries with the
   *    same `id` override the embedded text; new ids are appended. Patterns in
   *    JSON are plain strings → converted to RegExp here.
   * ───────────────────────────────────────── */
  function mergeExternalKB (payload) {
    if (!payload || !payload.kb || !payload.kb.length) return;
    var cfg = payload._meta || {};
    if (cfg.version) CFG.JSON_KB_LOADED = cfg.version;
    payload.kb.forEach(function (ext) {
      if (!ext || !ext.id) return;
      /* convert string patterns to RegExp (the engine expects RegExp objects) */
      if (ext.kx) {
        for (var i = 0; i < ext.kx.length; i++) {
          var p = ext.kx[i];
          ext.kx[i] = p instanceof RegExp ? p : new RegExp(p, 'i');
        }
      }
      if (ext.k) { /* tolerate `k` alias used in addKB docs */
        ext.kx = ext.k;
        for (var j = 0; j < ext.k.length; j++) {
          var q = ext.k[j];
          ext.k[j] = q instanceof RegExp ? q : new RegExp(q, 'i');
        }
      }
      var idx = -1;
      for (var n = 0; n < KB.length; n++) {
        if (KB[n].id === ext.id) { idx = n; break; }
      }
      if (idx !== -1) {
        KB[idx] = ext;
      } else {
        KB.push(ext);
      }
    });
    /* Fresh role-aware chip set now that the dictionary is richer */
    buildDefaultChips();
    /* Give the strip/chat a subtle nudge so the user sees the extra helpers. */
    try { if (UI.msgs && UI.bubble) updateStripArrows(); } catch (e) { /* ignore */ }
  }

  function loadExternalKB () {
    var urls = [];
    try { urls = CFG.JSON_KB_URLS(); } catch (e) { urls = [CFG.CTX + '/js/' + CFG.JSON_KB]; }
    if (!urls.length) urls = [CFG.CTX + '/js/' + CFG.JSON_KB];
    function tryNext (i) {
      if (i >= urls.length) return;
      var u = urls[i];
      /* same-origin fetch — 100% offline, no CDN */
      W.fetch(u, { method: 'GET', credentials: 'same-origin' })
        .then(function (res) {
          if (!res.ok) throw new Error('HTTP ' + res.status);
          return res.json();
        })
        .then(function (data) { mergeExternalKB(data); })
        .catch(function () { tryNext(i + 1); });
    }
    tryNext(0);
  }
  /* ─────────────────────────────────────────
   * 4. ACTION ROUTER
   *    Every navigation shortcut is role-gated: a profile that cannot upload
   *    is never sent to the upload page — it gets an explanation instead.
   * ───────────────────────────────────────── */
  /* capability required per action (undefined → allowed for everyone) */
  var ACTION_CAP = {
    upload      : 'upload',
    download    : 'download',
    downloadCanevas: 'downloadCanevas',
    agenda      : 'agenda',
    poolMetrics : 'admin',
    activeUsers : 'admin',
    profil      : undefined,
    theme       : undefined,
    password    : undefined,
    logout      : undefined
  };

  function gateAction (name, fallbackChips) {
    var cap = ACTION_CAP[name];
    if (cap && !can(cap)) {
      addBotMessage(
        name === 'upload'
          ? 'Désolé, votre profil <strong>' + roleLabel() + '</strong> n\'a pas le droit de <strong>téléverser</strong> des fichiers.<br>Vous pouvez en revanche consulter et télécharger les fichiers depuis l\'agenda.'
          : 'Cette action n\'est pas disponible pour votre profil <strong>' + roleLabel() + '</strong>.',
        fallbackChips || DEFAULT_CHIPS
      );
      return true; /* blocked */
    }
    return false; /* allowed */
  }

  var ACTIONS = {
    upload   : function () {
      if (gateAction('upload', ['Aller à l\'agenda', 'Modifier mon profil', 'Aide'])) return;
      nav('/user/fileUploadTabView');
    },
    download : function () { nav('/user/downloadFiles'); },
    downloadCanevas: function () {
      if (gateAction('downloadCanevas', ['Aller à l\'agenda', 'Modifier mon profil', 'Aide'])) return;
      nav('/user/downloadFiles');
    },
    agenda   : function () { nav('/user/agenda4all'); },
    poolMetrics: function () {
      if (gateAction('poolMetrics')) return;
      nav('/admin/poolMetrics');
    },
    activeUsers: function () {
      if (gateAction('activeUsers')) return;
      nav('/admin/activeUsers');
    },
    profil   : function () {
      var el = qs('.tour-profile-menu > a, li.dropdown.user > a');
      if (el) el.click();
    },
    theme    : function () {
      var el = qs('.tour-theme-switcher .skin-switcher-btn, .skin-switcher-btn');
      if (el) el.click();
    },
    password : function () { nav('/user/changeUserPassword'); },
    logout   : function () { W.location.href = CFG.CTX + '/logout'; }
  };

  /* nav(): used ONLY by chatbot chips/KB answers to navigate.
     NEVER sets PENDING_KEY — tours use startTour()/navigateFirst instead. */
  function nav (path) {
    var normalPath = path.replace(/^\//, '').replace(/\.xhtml$/, '');
    /* Robust current-page check: compare last path segment */
    var curSegs  = W.location.pathname.replace(/\.xhtml$/, '').split('/');
    var normSegs = normalPath.split('/');
    var lastNorm = normSegs[normSegs.length - 1];
    var onPage   = curSegs.some(function (s) { return s === lastNorm; });
    if (onPage) {
      addBotMessage('Vous êtes déjà sur cette page.', ['OK, merci !']);
      return;
    }
    addBotMessage('Redirection en cours…', []);
    var targetUrl = (CFG.CTX || '') + '/' + normalPath + '.xhtml';
    setTimeout(function () { W.location.href = targetUrl; }, 700);
  }

  /* ─────────────────────────────────────────
   * 5. ANSWER FINDER  (no auto-tour on plain Q)
   * ───────────────────────────────────────── */
  /* ─────────────────────────────────────────
   * Role summary builder for the "roles_permissions" KB entry
   * (a:'dynamic') — computed at answer time, not baked into KB.
   * ───────────────────────────────────────── */
  function buildRoleSummary () {
    var lines = ['Votre rôle actuel : <strong>' + roleLabel() + '</strong><br>Vos accès :<br>'];
    if (can('upload'))     lines.push('✅ Déposer des fichiers<br>');
    lines.push('✅ Télécharger des fichiers<br>');
    if (can('agenda'))     lines.push('✅ Consulter l\'agenda<br>');
    if (can('validate'))   lines.push('✅ Valider des dépôts<br>');
    if (can('selectBank')) lines.push('✅ Filtrer par banque<br>');
    if (can('admin'))      lines.push('✅ Administration complète<br>');
    lines.push('<br>Contactez l\'administrateur pour modifier vos droits : ' +
      '<a href="mailto:belattar@bank-of-algeria.dz" style="color:var(--cp-gold)">belattar@bank-of-algeria.dz</a>');
    return lines.join('');
  }

  /* ─────────────────────────────────────────
   * KB entry → is it usable for the CURRENT role?
   * rolesRequired === undefined  → available to everyone
   * rolesRequired === [...]      → at least one role must be true
   * ───────────────────────────────────────── */
  function kbEntryAllowed (entry) {
    if (!entry.rolesRequired) return true;
    return entry.rolesRequired.some(function (r) { return ROLES[r]; });
  }

  /* ─────────────────────────────────────────
   * findAnswer — priority order:
   *   1. Explicit tour-launch phrases
   *   2. Navigation / action shortcuts (exact chip phrasing)
   *   3. Control tokens (close, thanks, show tours)
   *   4. KB regex scan — role-filtered, most-specific-match wins
   *   5. Fallback
   * ───────────────────────────────────────── */
  /* ─────────────────────────────────────────
   * Accent-folding normalizer.
   * Users frequently type without accents on a banking intranet
   * (keyboard layouts, habit, speed). We fold both the user's input
   * AND the KB patterns to the same unaccented space so "deposer",
   * "déposer", "DÉPOSER" all match identically. This is far more
   * robust than trying to enumerate every accent variant by hand.
   * ───────────────────────────────────────── */
  function foldAccents (str) {
    return str.normalize ? str.normalize('NFD').replace(/[\u0300-\u036f]/g, '') : str;
  }

  /* Memoized accent-folded regex cache.
     KB patterns are defined once with proper French accents (readable,
     maintainable). This converts each pattern's source to its
     accent-folded equivalent on first use only, then reuses it forever
     — no repeated string work on every keystroke/query. */
  var _foldedRegexCache = new WeakMap ? new WeakMap() : null;
  var _foldedRegexFallback = {}; /* fallback map keyed by source+flags if WeakMap unsupported */

  function getFoldedRegex (rx) {
    if (_foldedRegexCache && _foldedRegexCache.has(rx)) return _foldedRegexCache.get(rx);
    var key = rx.source + '|' + rx.flags;
    if (!_foldedRegexCache && _foldedRegexFallback[key]) return _foldedRegexFallback[key];

    var folded = new RegExp(foldAccents(rx.source), rx.flags);
    if (_foldedRegexCache) _foldedRegexCache.set(rx, folded);
    else _foldedRegexFallback[key] = folded;
    return folded;
  }

  function findAnswer (text) {
    var lo = foldAccents(text.toLowerCase().trim());

    /* 1 — Explicit tour intent (must say "visite"/"guide"/"tour" + topic).
       Patterns below are intentionally unaccented since `lo` is folded. */
    if (/lancer.*visite.*upload|visite.*upload|guide.*upload|tour.*upload/.test(lo))      return { type:'tour', id:'upload' };
    if (/lancer.*visite.*agenda|visite.*agenda|guide.*agenda/.test(lo))                   return { type:'tour', id:'agenda' };
    if (/lancer.*visite.*admin|visite.*admin/.test(lo))                                   return { type:'tour', id:'admin' };
    if (/lancer.*visite.*profil|visite.*profil|guide.*profil/.test(lo))                   return { type:'tour', id:'profile' };
    if (/lancer.*visite.*theme|visite.*theme/.test(lo))                                   return { type:'tour', id:'theme' };
    if (/lancer.*visite.*valid|visite.*valid/.test(lo))                                   return { type:'tour', id:'validate' };
    if (/lancer.*visite.*telecharg|visite.*download/.test(lo))                            return { type:'tour', id:'download' };
    if (/lancer.*visite.*accueil|visite.*accueil/.test(lo))                               return { type:'tour', id:'welcome' };
    if (/^(visite|tour|guide|guidee|toutes les visites)$/.test(lo))                       return { type:'tours' };

    /* 2 — Navigation / action shortcuts (chip-triggered, exact phrasing)
       Every shortcut is role-gated: if the capability is missing the router
       replies with the right explanation instead of navigating. */
    if (/^aller.*upload|^ouvrir.*upload|^page upload$/.test(lo))
      return { type:'action', fn:'upload' };
    if (/^aller.*agenda|^ouvrir.*agenda|^voir.*agenda$/.test(lo))    return { type:'action', fn:'agenda' };
    if (/^aller.*(canevas|modèle|modele|téléchargement)|^voir les modèles/.test(lo))
      return { type:'action', fn:'downloadCanevas' };
    if (/^aller.*pool|pool metrics/.test(lo))                        return { type:'action', fn:'poolMetrics' };
    if (/^aller.*profil|acceder.*profil|ouvrir.*profil/.test(lo))    return { type:'action', fn:'profil' };
    if (/^ouvrir.*theme|selecteur.*theme/.test(lo))                  return { type:'action', fn:'theme' };
    if (/^deconnecter$|^logout$/.test(lo))                           return { type:'action', fn:'logout' };

    /* 2b — Animated in-chat demos (premium alternative to a video):
       « montre-moi comment déposer », « lancer la démo »…
       `lo` is accent-folded, so "démo" tests as "demo". */
    var demoWords = /^(lancer|voir|rejouer|montre|montrer|demarrer|faire).*(demo)/i.test(lo);
    var uploadCtx = /upload|depos|televers/.test(lo) || /^lancer la demo$/.test(lo) ||
                    /^la demo$/.test(lo) || /demo\s*(de |depot|depos|televers)/.test(lo);
    if (demoWords && uploadCtx) return { type:'demo', id:'upload' };

    /* 3 — Control tokens */
    if (/autre visite|choisir visite/.test(lo))  return { type:'tours' };
    if (/^fermer$/.test(lo))                     return { type:'close' };
    if (/^ok,? merci|^merci\b|^super\b|^parfait\b/.test(lo)) return { type:'thanks' };

    /* 4 — KB regex scan: role-filtered, most-specific match wins.
       "Specificity" = total matched-substring length across all regex
       hits for that entry, so an entry matching more/longer patterns
       in the user's text wins over a broad generic entry.
       Each pattern's source is accent-folded and cached on first use
       (via foldedRegexCache) so "déposer" in the KB still matches
       "deposer" typed by the user, with zero per-call overhead after
       the first scan. */
    var best = null, bestScore = 0;
    for (var i = 0; i < KB.length; i++) {
      var entry = KB[i];
      if (!kbEntryAllowed(entry)) continue; /* skip entries the role can't use */
      var score = 0;
      for (var j = 0; j < entry.kx.length; j++) {
        var foldedRx = getFoldedRegex(entry.kx[j]);
        var m = lo.match(foldedRx);
        if (m && m[0]) score += m[0].length;
      }
      if (score > bestScore) {
        bestScore = score;
        best = entry;
      }
    }
    if (best) return { type:'kb', entry: best };

    return { type:'fallback' };
  }

  /* ─────────────────────────────────────────
   * 6. QUERY HANDLER
   * ───────────────────────────────────────── */
  function handleQuery (text) {
    if (!text || !text.trim()) return;
    addUserMessage(text);
    var res = findAnswer(text);

    switch (res.type) {
      case 'tour':
        if (!tourAvailableForRole(res.id)) {
          addBotMessage('Cette visite n\'est pas disponible pour votre profil <strong>' + roleLabel() + '</strong>.', DEFAULT_CHIPS);
          return;
        }
        addBotMessage('Je lance la visite <strong>' + (ALL_TOURS[res.id] ? ALL_TOURS[res.id].title : res.id) + '</strong>…', []);
        setTimeout(function () { startTour(res.id); }, 1000);
        break;

      case 'action':
        if (ACTIONS[res.fn]) {
          /* role gating happens inside aggregate (gateAction) */
          ACTIONS[res.fn]();
        } else {
          addBotMessage('Action inconnue.', DEFAULT_CHIPS);
        }
        break;

      case 'demo':
        startDemo(res.id || 'upload');
        break;

      case 'tours':
        addBotMessage('Quelle visite souhaitez-vous faire ?', availableTourChips());
        break;

      case 'close':
        closeWindow();
        break;

      case 'thanks':
        addBotMessage('Avec plaisir ! N\'hésitez pas si vous avez d\'autres questions.', DEFAULT_CHIPS);
        break;

      case 'kb':
        var e = res.entry;
        if (e.a === 'navigate' || e.a === 'nav') {
          nav(e.url.replace(CFG.CTX, '').replace(/\.xhtml$/, ''));
        } else if (e.a === 'dynamic') {
          /* Computed at answer time (e.g. role/permissions summary) */
          addBotMessage(buildRoleSummary(), e.c || buildDefaultChips());
        } else {
          /* e.c === null means "use the role-aware default chip set" */
          addBotMessage(e.r, e.c || buildDefaultChips());
        }
        break;

      default:
        addBotMessage(
          'Je n\'ai pas trouvé de réponse précise à votre question.<br><em>Essayez de reformuler</em> ou choisissez ci-dessous :',
          DEFAULT_CHIPS
        );
    }
  }

  /* ─────────────────────────────────────────
   * 7. DEFAULT CHIPS (role-aware)
   * ───────────────────────────────────────── */
  var DEFAULT_CHIPS;

  function buildDefaultChips () {
    var chips = [];
    /* Upload-capable roles see deposit + canevas chips */
    if (can('upload')) {
      chips.push('Déposer un fichier');
      chips.push('Lancer la démo');
      chips.push('Télécharger un canevas vide');
    }
    /* Everyone with agenda access can browse/retrieve their PDFs */
    if (can('agenda')) {
      chips.push('Voir mes dépôts');
      chips.push('Récupérer un PDF');
    }
    /* Universal — works for every authenticated role */
    chips.push('Modifier mon profil');
    if (can('validate'))  chips.push('Valider des dépôts');
    if (can('admin'))     chips.push('Administration');
    chips.push('Aide');
    DEFAULT_CHIPS = chips;
    return chips;
  }

  function availableTourChips () {
    var chips = [];
    Object.keys(ALL_TOURS).forEach(function (id) {
      if (tourAvailableForRole(id)) {
        chips.push('Visite : ' + ALL_TOURS[id].title);
      }
    });
    return chips;
  }

  function tourAvailableForRole (id) {
    var t = ALL_TOURS[id];
    if (!t) return false;
    if (!t.roles) return true; /* null = everyone */
    return t.roles.some(function (r) { return ROLES[r]; });
  }

  /* ─────────────────────────────────────────
   * 8. CHIP HANDLER
   * ───────────────────────────────────────── */
  function handleChipClick (label) {
    /* Tour shortcuts */
    var tourMap = {
      'Visite : Bienvenue'            : 'welcome',
      'Visite : Déposer un fichier'   : 'upload',
      'Visite : Télécharger un fichier':'download',
      'Visite : Agenda des dépôts'    : 'agenda',
      'Visite : Valider des fichiers' : 'validate',
      'Visite : Administration'       : 'admin',
      'Visite : Profil & Mot de passe': 'profile',
      'Visite : Changer le thème'     : 'theme',
      'Visite guidée Upload'          : 'upload',
      'Visite guidée Agenda'          : 'agenda',
      'Visite guidée Validation'      : 'validate',
      'Visite guidée Admin'           : 'admin',
      'Visite guidée Profil'          : 'profile',
      'Visite guidée Thème'           : 'theme',
      'Visite guidée complète'        : null, /* show picker */
      'Visite guidée Téléchargement'  : 'download'
    };

    if (tourMap.hasOwnProperty(label)) {
      var tid = tourMap[label];
      addUserMessage(label);
      if (tid) { startTour(tid); }
      else { addBotMessage('Quelle visite ?', availableTourChips()); }
      return;
    }

    /* Action shortcuts */
    var actionMap = {
      'Aller à la page Upload'         : function () { addUserMessage(label); nav('/user/fileUploadTabView'); },
      'Aller à l\'agenda'              : function () { addUserMessage(label); nav('/user/agenda4all'); },
      'Voir mes dépôts'                : function () { addUserMessage(label); nav('/user/agenda4all'); },
      'Accéder au profil'              : function () { addUserMessage(label); ACTIONS.profil(); },
      'Modifier mon profil'            : function () { addUserMessage(label); ACTIONS.profil(); },
      'Modifier mot de passe'          : function () { addUserMessage(label); nav('/user/changeUserPassword'); },
      'Ouvrir le sélecteur de thème'   : function () { addUserMessage(label); ACTIONS.theme(); },
      'Aller à Pool Metrics'           : function () { addUserMessage(label); nav('/admin/poolMetrics'); },
      'Déposer un fichier'             : function () { addUserMessage(label); handleQuery('comment déposer un fichier'); },
      'Récupérer un PDF'               : function () { addUserMessage(label); handleQuery('récupérer pdf'); },
      'Comment redéposer ?'            : function () { addUserMessage(label); handleQuery('redéposer'); },
      'Récupérer un PDF rejeté'        : function () { addUserMessage(label); handleQuery('récupérer pdf'); },
      'Comment choisir le bon rapport ?': function () { addUserMessage(label); handleQuery('catégorie rapport'); },
      'Télécharger le modèle'          : function () { addUserMessage(label); handleQuery('modèle'); },
      'Télécharger un canevas vide'    : function () { addUserMessage(label); ACTIONS.downloadCanevas(); },
      'Voir les modèles à télécharger' : function () { addUserMessage(label); ACTIONS.downloadCanevas(); },
      'Lancer la démo'                 : function () { addUserMessage(label); startDemo('upload'); },
      'Valider des dépôts'             : function () { addUserMessage(label); handleQuery('valider dépôt'); },
      'Filtrer par banque'             : function () { addUserMessage(label); handleQuery('filtrer banque'); },
      'Visite guidée Téléchargement'   : function () { addUserMessage(label); startTour('download'); },
      'Administration'                 : function () { addUserMessage(label); handleQuery('admin'); },
      'Contacter l\'admin'             : function () { addUserMessage(label); addBotMessage('Contactez l\'administrateur Portail BA :<br>📧 <a href=\'mailto:belattar@bank-of-algeria.dz\' style=\'color:var(--cp-gold)\'>belattar@bank-of-algeria.dz</a><br>Précisez votre nom, votre organisme et le problème rencontré.', ['OK, merci !']); },
      'OK, merci !'                    : function () { addUserMessage(label); addBotMessage('Avec plaisir !', buildDefaultChips()); },
      'Aide'                           : function () { addUserMessage(label); handleQuery('aide'); },
      'Fermer'                         : closeWindow,
      'Autre visite'                   : function () { addUserMessage(label); addBotMessage('Choisissez une visite :', availableTourChips()); }
    };

    if (actionMap[label]) { actionMap[label](); return; }

    /* Fallback: treat as query */
    handleQuery(label);
  }

  /* ─────────────────────────────────────────
   * 8b. ANIMATED IN-CHAT DEMO ENGINE
   *    Renders a miniature, self-animated re-enactment of a real workflow
   *    (upload, validation…) inside the companion — premium alternative to a
   *    video. Pure CSS transitions + JS timing = zero dependencies.
   * ───────────────────────────────────────── */
  var DEMO = {
    active : false,
    id     : null,
    timer  : null,
    gi     : 0
  };

  var DEMOS = {
    upload: {
      title: 'Déposer un fichier',
      tagline: 'Du secteur au glisser-déposer, exactement comme sur la vraie page.'
    }
  };

  /* The upload demo is assembled explicitly (it mimics the JSF page layout:
     a left tab rail like p:tabView orientation=left + the p:fileUpload modal). */
  function uploadDemoHTML () {
    return '' +
      '<div class="cp-demo-browser">' +
        '<div class="cp-demo-browbar"><i class="cp-dot r"></i><i class="cp-dot y"></i><i class="cp-dot g"></i><span>fileUploadTabView.xhtml</span></div>' +
        '<div class="cp-demo-screentabs">' +
          '<button class="cp-dm-tab is-active">📄 Rapport mensuel</button>' +
          '<button class="cp-dm-tab">💰 ALC</button>' +
          '<button class="cp-dm-tab">📊 ALU</button>' +
          '<button class="cp-dm-tab">🏦 Balance Paiement</button>' +
        '</div>' +
        '<div class="cp-demo-body">' +
          '<div class="cp-demo-list">' +
            '<div class="cp-dm-search">🔍 Rechercher…</div>' +
            '<div class="cp-dm-row"><span class="dm-file xlsx"></span><div class="dm-meta"><b>BME_2026_Mensuel.xlsx</b><small>Balance d\'échéancier — Janvier 2026</small></div></div>' +
            '<div class="cp-dm-row is-target"><span class="dm-file xlsx"></span><div class="dm-meta"><b>Rapport_Mensuel_Janvier.xlsx</b><small>Déclaration réglementaire mensuelle</small></div></div>' +
            '<div class="cp-dm-row"><span class="dm-file csv"></span><div class="dm-meta"><b>CSV_BME_142.csv</b><small>Extrait CSV normalisé</small></div></div>' +
            '<div class="cp-dm-row"><span class="dm-file pdf"></span><div class="dm-meta"><b>Migration_BME2.pdf</b><small>Annexe PDF</small></div></div>' +
          '</div>' +
          '<div class="cp-demo-dialog">' +
            '<div class="cp-dm-steps">' +
              '<span class="cp-dm-step"><i>1</i>Téléversement</span>' +
              '<span class="cp-dm-step"><i>2</i>Validation</span>' +
              '<span class="cp-dm-step"><i>3</i>Enregistrement</span>' +
              '<span class="cp-dm-step"><i>4</i>Génération PDF</span>' +
            '</div>' +
            '<div class="cp-dm-dialoghead"><span class="cp-dm-logo"></span><div><b>Rapport : Rapport_Mensuel_Janvier.xlsx</b><small>Marqué comme : Définitif</small></div></div>' +
            '<div class="cp-dm-drop"><span class="cp-dm-dropico">⬆</span><b>Glissez votre fichier ici</b><small>ou cliquez pour parcourir — max 50 Mo</small>' +
              '<div class="cp-dm-file"><span class="cp-dm-fileico">📄</span><div class="cp-dm-filecol"><b>Rapport_Mensuel_Janvier.xlsx</b><small>2.4 Mo</small></div><span class="cp-dm-tick">✓</span></div>' +
            '</div>' +
            '<div class="cp-dm-progress"><span style="width:0%" data-bar="1"></span></div>' +
            '<div class="cp-dm-actions"><span class="cp-dm-choose">Choisir</span><span class="cp-dm-send">Envoyer</span></div>' +
          '</div>' +
        '</div>' +
      '</div>';
  }

  function startDemo (id) {
    id = id || 'upload';
    if (!DEMOS[id]) { addBotMessage('Démo indisponible.', DEFAULT_CHIPS); return; }
    /* upload demo only for roles allowed to upload */
    if (id === 'upload' && !can('upload')) {
      addBotMessage('La démo de dépôt est réservée aux profils autorisés à <strong>téléverser</strong>.<br>Votre profil <strong>' + roleLabel() + '</strong> peut consulter l\'agenda.', ['Aller à l\'agenda', 'Modifier mon profil', 'Aide']);
      return;
    }

    openWindow();
    stopDemo();

    var stage = UI.demoStage;
    stage.classList.add('open');
    stage.innerHTML =
      '<div class="cp-demo-head">' +
        '<span class="cp-demo-playicon">▶</span>' +
        '<div class="cp-demo-title"><b>' + DEMOS[id].title + '</b><span>' + DEMOS[id].tagline + '</span></div>' +
        '<button class="cp-demo-close" data-cp-close="1" aria-label="Fermer">✕</button>' +
      '</div>' +
      '<div class="cp-demo-viewport" id="cp-demo-viewport">' + uploadDemoHTML() + '</div>' +
      '<div class="cp-demo-caption" id="cp-demo-caption"></div>' +
      '<div class="cp-demo-actions">' +
        '<button class="cp-btn" id="cp-demo-replay">↻ Rejouer</button>' +
        '<button class="cp-btn cp-btn-primary" id="cp-demo-goto">Ouvrir la vraie page →</button>' +
      '</div>';

    stage.querySelector('[data-cp-close="1"]').addEventListener('click', function () { stopDemo(); });
    stage.querySelector('#cp-demo-replay').addEventListener('click', function () { playUploadDemo(true); });
    stage.querySelector('#cp-demo-goto').addEventListener('click', function () {
      stopDemo();
      ACTIONS.upload();
    });

    DEMO.active = true;
    DEMO.id = id;
    DEMO._openedAt = Date.now(); /* guards the instant-close race */
    playUploadDemo(true);
  }

  function stopDemo () {
    DEMO.active = false;
    DEMO.id = null;
    if (DEMO.timer) { clearTimeout(DEMO.timer); DEMO.timer = null; }
    if (UI.demoStage) {
      UI.demoStage.classList.remove('open');
      UI.demoStage.innerHTML = '';
    }
  }

  var UPLOAD_DEMO_TIMELINE = [
    { cls:'cp-scr-tabs',     wait: 700,  text:'1. Choisissez le <b>secteur</b> à gauche : Rapport mensuel, ALC, ALU, Balance Paiement…' },
    { cls:'cp-scr-report',   wait: 1150, text:'2. La liste des rapports du secteur s\'affiche. <b>Cliquez sur le rapport</b> à déposer (ou utilisez la recherche).' },
    { cls:'cp-scr-dialog',   wait: 1400, text:'3. La <b>fenêtre de dépôt s\'ouvre automatiquement</b> avec les 4 étapes de traitement.' },
    { cls:'cp-scr-drop',     wait: 1400, text:'4. <b>Glissez votre fichier</b> dans la zone pointillée ou cliquez « Choisir ».' },
    { cls:'cp-scr-uploading',wait: 1800, text:'5. Le téléversement démarre (<b>asynchrone</b>). La progression s\'affiche en temps réel.' },
    { cls:'cp-scr-done',     wait: 1600, text:'6. Déposé ! Le <b>PDF de votre déclaration</b> sera disponible ici et dans l\'agenda. ✅' }
  ];

  function playUploadDemo (fresh) {
    var vp = D.getElementById('cp-demo-viewport');
    var cap = D.getElementById('cp-demo-caption');
    if (!vp) return;

    var steps = UPLOAD_DEMO_TIMELINE;

    /* cancel any in-flight chain */
    if (DEMO.timer) { clearTimeout(DEMO.timer); DEMO.timer = null; }

    /* reset to base state (tabs rail only) */
    vp.className = 'cp-demo-viewport cp-scr-tabs';
    vp.classList.remove('cp-scr-report','cp-scr-dialog','cp-scr-drop','cp-scr-uploading','cp-scr-done','cp-scr-finished');
    DEMO.gi = 0;
    if (cap) cap.innerHTML = steps[0].text;

    function next () {
      DEMO.gi++;
      if (DEMO.gi >= steps.length) {
        vp.classList.add('cp-scr-finished');
        if (window.PortailCompanion) burstConfetti();
        return;
      }
      var t = steps[DEMO.gi];
      /* progressive accumulation — each class reveals one more layer */
      vp.classList.add(t.cls);
      if (cap) cap.innerHTML = t.text;
      DEMO.timer = setTimeout(next, t.wait);
    }
    DEMO.timer = setTimeout(next, 800);
  }

  /* ─────────────────────────────────────────
   * 9. BEFORE-SHOW HOOKS
   * ───────────────────────────────────────── */
  var HOOKS = {
    expandFilesMenu: function () {
      var link = qs('.tour-upload-link, a[id$="linkUP3"]');
      if (!link) return;
      var li = link.closest ? link.closest('li.treeview') : null;
      if (!li) {
        var p = link.parentElement;
        while (p && !p.classList.contains('treeview')) p = p.parentElement;
        li = p;
      }
      if (li && !li.classList.contains('menu-open')) {
        li.classList.add('menu-open');
        var sub = li.querySelector('ul.treeview-menu');
        if (sub) sub.style.display = 'block';
      }
    },
    expandAdminMenu: function () {
      var li = qs('.tour-admin-menu, .sidebar-menu .treeview[data-label*="eferentiel"]');
      if (li && !li.classList.contains('menu-open')) {
        li.classList.add('menu-open');
        var sub = li.querySelector('ul.treeview-menu');
        if (sub) sub.style.display = 'block';
      }
    },
    expandStatsMenu: function () {
      var li = qs('.tour-stats-menu') || qs('.tour-historique-menu') || qs('.tour-stats-menu, li.treeview:has(.tour-agenda-link)');
      if (li && !li.classList.contains('menu-open')) {
        li.classList.add('menu-open');
        var sub = li.querySelector('ul.treeview-menu');
        if (sub) sub.style.display = 'block';
      }
    },
    openProfileDropdown: function () {
      var dd = qs('.tour-profile-menu, li.dropdown.user.user-menu');
      if (dd && !dd.classList.contains('open')) {
        dd.classList.add('open');
        setTimeout(function () { dd.classList.remove('open'); }, 5000);
      }
    },
    openThemeSwitcher: function () {
      var btn = qs('.tour-theme-switcher .skin-switcher-btn, .skin-switcher-btn');
      if (!btn) return;
      var li = btn.closest ? btn.closest('li') : null;
      var dd = li ? li.querySelector('.skin-switcher-dropdown, .dropdown-menu') : null;
      if (dd) {
        dd.style.display = 'block';
        /* FIX #2: register auto-close on tour end/next */
        if (!dd._cpAutoClose) {
          dd._cpAutoClose = true;
          /* Store ref so closeTour() can close it */
          window._cpThemeDropdown = dd;
        }
        /* FIX: breathe — auto-close after 4.5s so the dropdown never
           lingers over the NEXT step (e.g. the logout button). */
        if (dd._cpCloseT) clearTimeout(dd._cpCloseT);
        dd._cpCloseT = setTimeout(function () {
          if (dd.style) dd.style.display = 'none';
          if (window._cpThemeDropdown === dd) window._cpThemeDropdown = null;
        }, 4500);
      } else if (btn.click) {
        /* fallback: fire the button click to open native dropdown */
        var alreadyOpen = li && li.classList.contains('open');
        if (!alreadyOpen) btn.click();
        if (li) window._cpThemeDropdown = li;
        if (li && li._cpCloseT) clearTimeout(li._cpCloseT);
        if (li) li._cpCloseT = setTimeout(function () {
          if (li.classList) li.classList.remove('open');
          if (window._cpThemeDropdown === li) window._cpThemeDropdown = null;
        }, 4500);
      }
    },
    /* Upload tour step 3 — reveal the PrimeFaces upload dialog WITHOUT
       opening the OS file-picker (that would break the guided flow).
       The page auto-opens it after clicking a report (oncomplete in
       fileUploadTabView.xhtml); here we just show the client dialog. */
    openUploadDialogStep: function () {
      var dlg = D.getElementById('uploadNcstFileDialog');
      if (!dlg) return; /* nowhere to open → step gets skipped (skipIfMissing) */
      try {
        if (W.PF && W.PF('uploadFileWidget')) {
          /* ensure already-open dialog stays open for the remaining steps */
          if (!isVisible(dlg)) W.PF('uploadFileWidget').show();
        } else {
          dlg.style.display = 'block';
          dlg.style.visibility = 'visible';
        }
      } catch (e) {
        dlg.style.display = 'block';
        dlg.style.visibility = 'visible';
      }
      /* Put the spotlight on the dialog's content, not the invisible shell */
      var content = dlg.querySelector('.ui-dialog-content');
      if (content && content.id) dlg.setAttribute('data-cp-target', content.id);
    },
    /* Called by closeTour() and finishTour() to clean up open dropdowns */
    closeAllDropdowns: function () {
      /* FIX #2: close theme dropdown if left open by tour */
      if (window._cpThemeDropdown) {
        var dd = window._cpThemeDropdown;
        if (dd.style) dd.style.display = 'none';
        if (dd.classList) dd.classList.remove('open');
        window._cpThemeDropdown = null;
      }
      /* Also close profile dropdown */
      var prof = qs('.tour-profile-menu, li.dropdown.user.user-menu');
      if (prof) prof.classList.remove('open');
    }
  };

  /* ─────────────────────────────────────────
   * 10. STATE
   * ───────────────────────────────────────── */
  var STATE = {
    winOpen  : false,
    tourActive: false,
    tourId   : null,
    stepIndex: 0,
    steps    : []
  };

  /* ─────────────────────────────────────────
   * 11. STORAGE
   * ───────────────────────────────────────── */
  function ssGet (k)    { try { return sessionStorage.getItem(k); }    catch(e){ return null; } }
  function ssSet (k, v) { try { sessionStorage.setItem(k, v); }        catch(e){ /* noop */ } }
  function hasSeen ()        { return ssGet(CFG.STORAGE_KEY) === '1'; }
  function markSeen ()       { ssSet(CFG.STORAGE_KEY, '1'); }
  function isTourDone (id)   { var d = ssGet(CFG.TOUR_KEY)||''; return d.indexOf(id)!==-1; }
  function markTourDone (id) { var d = ssGet(CFG.TOUR_KEY)||''; if(d.indexOf(id)===-1) ssSet(CFG.TOUR_KEY, d+','+id); }

  /* ─────────────────────────────────────────
   * 12A. DOM HELPERS
   * ───────────────────────────────────────── */
  function qs (sel, ctx) { try { return (ctx||D).querySelector(sel); } catch(e){ return null; } }
  function clamp (v, lo, hi) { return Math.min(Math.max(v, lo), hi); }

  /* Element is actually rendered & visible (not display:none). */
  function isVisible (el) {
    if (!el) return false;
    if (!el.getClientRects || !el.getClientRects().length) return false;
    if (el.offsetWidth === 0 && el.offsetHeight === 0) return false;
    var st = W.getComputedStyle ? W.getComputedStyle(el) : null;
    if (st && st.visibility === 'hidden') return false;
    if (st && st.display === 'none') return false;
    return true;
  }

  /* element exists? (NOT visibility — a beforeShow hook may reveal
     elements inside collapsed submenus AFTER this check). */
  function resolveEl (step) {
    var el = qs(step.selector);
    if (!el && step.fallback) el = qs(step.fallback);
    return el;
  }

  /* Find the closest scrollable ancestor (e.g. the fixed sidebar whose
     overflow creates its own scroll area — page scrollTo can't reveal
     elements inside it). */
  function nearestScrollable (el) {
    var p = el.parentElement;
    while (p) {
      var st = W.getComputedStyle ? W.getComputedStyle(p) : null;
      var oy = st ? (st.overflowY || '') : '';
      if (/auto|scroll|overlay/i.test(oy) && p.scrollHeight > p.clientHeight + 2) return p;
      p = p.parentElement;
    }
    return null;
  }

  function scrollToEl (el) {
    if (!el) return;
    /* 1) scroll the real page */
    var top = el.getBoundingClientRect().top + W.scrollY - CFG.SCROLL_OFFSET;
    W.scrollTo({ top: Math.max(0, top), behavior: 'smooth' });
    /* 2) scroll the sidebar/parent container so the element is centered */
    var sc = nearestScrollable(el);
    if (sc && sc !== D.body && sc !== D.documentElement) {
      var r  = sc.getBoundingClientRect();
      var desired = el.getBoundingClientRect().top - r.top - sc.clientHeight/2 + el.offsetHeight/2;
      sc.scrollTop += desired;
    }
  }

  function getRect (el) {
    var r = el.getBoundingClientRect(), p = 8;
    return { top: r.top-p, left: r.left-p, width: r.width+p*2, height: r.height+p*2 };
  }

  /* Confetti celebration — fired on tour completion and demo finish.
     Pure CSS/DOM, tiny footprint, gold + blue palette. */
  var CONFETTI_COLORS = ['#E1CD5E','#A4741F','#002F5C','#3E66FB','#f6efbe','#7a93c8'];
  var _confettiT = null;
  function burstConfetti (count) {
    count = count || 26;
    var layer = UI.confetti;
    if (!layer) return;
    if (_confettiT) { clearTimeout(_confettiT); _confettiT = null; }
    layer.innerHTML = '';
    var Ww = W.innerWidth;
    for (var i = 0; i < count; i++) {
      var c = D.createElement('i');
      var size = 5 + Math.random() * 7;
      c.style.left = (((Ww / count) * i) + Math.random() * (Ww / count) * 0.6) + 'px';
      c.style.width  = size + 'px';
      c.style.height = size + 'px';
      c.style.background = CONFETTI_COLORS[i % CONFETTI_COLORS.length];
      c.style.animationDelay = (Math.random() * 0.7) + 's';
      c.style.animationDuration = (1.6 + Math.random() * 1.4) + 's';
      layer.appendChild(c);
    }
    layer.classList.add('burst');
    _confettiT = setTimeout(function () {
      layer.classList.remove('burst');
      layer.innerHTML = '';
    }, 3800);
  }

  /* Ghost hand — a subtle "tap here" cursor shown near the spotlighted
     element on interactive steps (step.ghost === true). */
  function ghostTap (el) {
    if (!UI.ghost || !el) return;
    var r = getRect(el);
    var handW = 34, handH = 34;
    var cx = r.left + r.width / 2;
    var cy = r.top + r.height / 2;
    UI.ghost.style.display = 'block';
    UI.ghost.style.left = (cx - handW / 2) + 'px';
    UI.ghost.style.top  = (cy - handH / 2) + 'px';
    var g = UI.ghost;
    /* restart tap animation */
    g.classList.remove('tap');
    g.offsetHeight; /* reflow */
    g.classList.add('tap');
  }
  function hideGhost () {
    if (UI.ghost) { UI.ghost.style.display = 'none'; UI.ghost.classList.remove('tap'); }
  }

  /* ─────────────────────────────────────────
   * 13. DOM REFS
   * ───────────────────────────────────────── */
  var UI = {};

  function logoImg (cls) {
    return '<img src="' + CFG.LOGO_PATH + '" class="' + cls + '" alt="BA" ' +
           'onerror="this.onerror=null;this.src=window.__cpLogoFb"/>';
  }

  function buildDOM () {
    UI.overlay = mk('div', 'cp-overlay');
    UI.overlay.setAttribute('aria-hidden','true');

    UI.hole = mk('div', 'cp-spotlight-hole');
    UI.hole.setAttribute('aria-hidden','true');

    UI.popover = mk('div', 'cp-popover');
    UI.popover.setAttribute('role','dialog');
    UI.popover.setAttribute('aria-label','Guide interactif');
    UI.popover.innerHTML =
      '<div class="cp-popover-step-indicator" id="cp-dots"></div>' +
      '<button class="cp-popover-close" id="cp-pop-close" aria-label="Fermer">✕</button>' +
      '<div class="cp-popover-title" id="cp-pop-title"></div>' +
      '<div class="cp-popover-body"  id="cp-pop-body"></div>' +
      '<div class="cp-popover-actions">' +
      '<span class="cp-popover-counter" id="cp-pop-ctr"></span>' +
      '<div class="cp-popover-btns">' +
      '<button class="cp-btn" id="cp-btn-prev">← Préc.</button>' +
      '<button class="cp-btn cp-btn-primary" id="cp-btn-next">Suivant →</button>' +
      '</div></div>';

    UI.bubble = mk('button', 'cp-bubble');
    UI.bubble.setAttribute('aria-label','Assistant Portail BA');
    UI.bubble.innerHTML =
      '<img src="' + CFG.LOGO_PATH + '" class="cp-bubble-logo" alt="BA" ' +
      'onerror="this.onerror=null;this.src=window.__cpLogoFb"/>';

    UI.badge = mk('div', 'cp-welcome-badge');
    UI.badge.setAttribute('aria-hidden','true');
    UI.badge.style.display = 'none';

    UI.window = mk('div', 'cp-window');
    UI.window.setAttribute('role','complementary');
    UI.window.innerHTML =
      '<div class="cp-header">' +
      '<div class="cp-header-avatar" aria-hidden="true">' + logoImg('cp-avatar-logo') + '</div>' +
      '<div class="cp-header-info">' +
      '<div class="cp-header-name">Assistant Portail BA</div>' +
      '<div class="cp-header-status"><span class="cp-status-dot"></span>En ligne — ' + roleLabel() + '</div>' +
      '</div>' +
      '<button class="cp-header-close" id="cp-win-close" aria-label="Fermer">✕</button>' +
      '<div class="cp-tour-progress-bar" id="cp-pbar" style="display:none">' +
      '<div class="cp-tour-progress-fill" id="cp-pfill" style="width:0%"></div></div>' +
      '</div>' +
      '<div class="cp-tour-strip-wrapper">' +
      '<button class="cp-strip-arrow cp-strip-arrow-l" id="cp-sarr-l" aria-label="Précédent">‹</button>' +
      '<div class="cp-tour-strip" id="cp-strip" role="navigation"></div>' +
      '<button class="cp-strip-arrow cp-strip-arrow-r" id="cp-sarr-r" aria-label="Suivant">›</button>' +
      '</div>' +
      '<div class="cp-messages" id="cp-messages" aria-live="polite"></div>' +
      '<div class="cp-footer">' +
      '<input class="cp-input" id="cp-input" type="text" placeholder="Poser une question…" maxlength="250"/>' +
      '<button class="cp-send" id="cp-send" aria-label="Envoyer">➤</button>' +
      '</div>';

    [UI.overlay, UI.hole, UI.popover, UI.bubble, UI.badge, UI.window]
      .forEach(function (el) { D.body.appendChild(el); });

    /* Cache inner refs */
    function g (id) { return D.getElementById(id); }
    UI.dots    = g('cp-dots');   UI.popTitle = g('cp-pop-title');
    UI.popBody = g('cp-pop-body'); UI.popCtr = g('cp-pop-ctr');
    UI.btnPrev = g('cp-btn-prev'); UI.btnNext = g('cp-btn-next');
    UI.popClose= g('cp-pop-close'); UI.winClose= g('cp-win-close');
    UI.strip   = g('cp-strip');  UI.sarrL = g('cp-sarr-l'); UI.sarrR = g('cp-sarr-r');
    UI.msgs    = g('cp-messages'); UI.input = g('cp-input'); UI.send = g('cp-send');
    UI.pbar    = g('cp-pbar');   UI.pfill = g('cp-pfill');

    /* Demo stage — animated in-chat walkthrough (premium alternative to video).
       Rendered lazily by startDemo(); this element is the container. */
    UI.demoStage = mk('div', 'cp-demo-stage');
    UI.demoStage.setAttribute('role','dialog');
    UI.demoStage.setAttribute('aria-label','Démo interactive');
    D.body.appendChild(UI.demoStage);

    /* Ghost hand cursor shown over spotlighted elements (guided clicks) */
    UI.ghost = mk('div', 'cp-ghost');
    UI.ghost.innerHTML = '<span class="cp-ghost-hand"></span><span class="cp-ghost-ring"></span>';
    D.body.appendChild(UI.ghost);
    UI.ghost.style.display = 'none';

    /* Confetti layer (tour completion celebration) */
    UI.confetti = mk('div', 'cp-confetti');
    D.body.appendChild(UI.confetti);
  }

  function mk (tag, cls) { var el = D.createElement(tag); el.className = cls; return el; }

  /* ─────────────────────────────────────────
   * 14. TOUR STRIP
   * ───────────────────────────────────────── */
  function buildStrip () {
    var html = '';
    Object.keys(ALL_TOURS).forEach(function (id) {
      if (!tourAvailableForRole(id)) return;
      var t = ALL_TOURS[id];
      var done = isTourDone(id) ? ' data-done="1"' : '';
      html += '<button class="cp-tour-pill" data-tour="' + id + '"' + done +
              ' aria-label="' + t.title + '">' + t.icon + '\u00a0' + t.title + '</button>';
    });
    UI.strip.innerHTML = html;
    UI.strip.querySelectorAll('.cp-tour-pill').forEach(function (p) {
      p.addEventListener('click', function () { startTour(this.getAttribute('data-tour')); });
    });
    updateStripArrows();
  }

  function updateStripArrows () {
    if (!UI.strip || !UI.sarrL || !UI.sarrR) return;
    var s = UI.strip;
    UI.sarrL.style.display = s.scrollLeft > 4 ? 'flex' : 'none';
    UI.sarrR.style.display = (s.scrollLeft + s.clientWidth < s.scrollWidth - 4) ? 'flex' : 'none';
  }

  /* ─────────────────────────────────────────
   * 15. SPOTLIGHT ENGINE
   * ───────────────────────────────────────── */
  function startTour (id) {
    var tour = ALL_TOURS[id];
    if (!tour) return;
    if (!tourAvailableForRole(id)) {
      addBotMessage('Cette visite n\'est pas disponible pour votre profil.', DEFAULT_CHIPS);
      return;
    }

    /* navigateFirst: redirect to the required page before running the tour.
       LOOP PREVENTION — three independent guards, ALL must pass to redirect:
         Guard A: cp_resuming === id  → we just came back from redirect, SKIP
         Guard B: onPage check        → already on the right page, SKIP
         Guard C: cp_pending_tour set → redirect already in flight, SKIP      */
    if (tour.navigateFirst) {
      /* Guard A: resumePending sets cp_resuming to this id */
      var resuming = ssGet('cp_resuming');
      if (resuming === id) {
        /* We are resuming after redirect — clear flag and continue the tour */
        ssSet('cp_resuming', '');
      } else {
        var path   = tour.navigateFirst;
        /* Normalize: remove leading slash and .xhtml for comparison */
        var normP  = path.replace(/^\//, '').replace(/\.xhtml$/, '');
        /* Split pathname into segments for robust comparison */
        var curSegs = W.location.pathname.replace(/\.xhtml$/, '').split('/');
        var onPage  = curSegs.some(function (seg) { return seg === normP || seg === normP.split('/').pop(); });
        /* Guard C: is a redirect already pending? */
        var alreadyPending = (ssGet(CFG.PENDING_KEY) || '') !== '';
        if (!onPage && !alreadyPending) {
          ssSet(CFG.PENDING_KEY, id);
          /* FIX: normP never has a leading slash (stripped above) —
             ALWAYS insert '/' between CTX and normP, no exceptions. */
          var targetUrl = CFG.CTX + '/' + normP + '.xhtml';
          W.location.href = targetUrl;
          return;
        }
      }
    }

    closeWindow();
    STATE.tourActive = true;
    STATE.tourId     = id;
    STATE.steps      = tour.steps.filter(function (s) {
      if (s.skipIfMissing && !resolveEl(s)) return false;
      return true;
    });
    STATE.stepIndex  = 0;

    UI.overlay.classList.add('active');
    UI.hole.style.display    = 'block';
    UI.popover.style.display = 'block';
    UI.overlay.onclick = function (e) { if (e.target === UI.overlay) closeTour(); };

    showStep(0);
  }

  function resumePending () {
    var id = ssGet(CFG.PENDING_KEY);
    if (!id || id === '') return;
    /* Clear PENDING immediately so no other init can re-trigger */
    ssSet(CFG.PENDING_KEY, '');
    /* Set a one-shot resuming flag so startTour skips navigateFirst */
    ssSet('cp_resuming', id);
    setTimeout(function () {
      startTour(id);
      /* Clear resuming flag after startTour has run */
      setTimeout(function () { ssSet('cp_resuming', ''); }, 500);
    }, 900);
  }

  function showStep (idx) {
    var steps = STATE.steps;
    if (idx < 0 || idx >= steps.length) return;
    STATE.stepIndex = idx;
    var step = steps[idx];

    if (step.beforeShow && HOOKS[step.beforeShow]) HOOKS[step.beforeShow]();

    setTimeout(function () {
      var el = resolveEl(step);
      /* Safety net: even allowHidden steps — if the hook didn't reveal the
         element, skip rather than draw the hole on an empty box. */
      if (!el || (el && !isVisible(el))) { skipStep(idx); return; }
      scrollToEl(el);
      setTimeout(function () {
        posHole(el);
        renderPopover(step, idx, steps.length, el);
        updateProgress(idx, steps.length);
        /* Ghost hand on interactive steps — "tap here" cue */
        if (step.ghost) {
          setTimeout(function () { ghostTap(el); }, 520);
        } else {
          hideGhost();
        }
      }, 280);
    }, step.delay || 0);
  }

  function posHole (el) {
    var r = getRect(el), S = UI.hole.style;
    S.top = r.top+'px'; S.left = r.left+'px';
    S.width = r.width+'px'; S.height = r.height+'px';
    /* Punch a crisp transparent hole through the dim overlay (CSS mask).
       The masked area stays at full brightness while the rest dims. */
    var cx = r.left + r.width/2, cy = r.top + r.height/2;
    var rad = Math.max(r.width, r.height) * 0.75;
    var ov = UI.overlay.style;
    ov.setProperty('--cp-hx', cx + 'px');
    ov.setProperty('--cp-hy', cy + 'px');
    ov.setProperty('--cp-hr', rad + 'px');
  }

  function renderPopover (step, idx, total, el) {
    var dh = '';
    for (var i = 0; i < total; i++) {
      var c = i===idx ? 'active' : i<idx ? 'done' : '';
      dh += '<span class="cp-step-dot '+c+'" data-step="'+i+'"></span>';
    }
    UI.dots.innerHTML = dh;
    UI.dots.querySelectorAll('.cp-step-dot').forEach(function (d) {
      d.addEventListener('click', function () { showStep(+this.getAttribute('data-step')); });
    });
    /* Replace #{ROLE} placeholder */
    UI.popTitle.textContent = step.title;
    UI.popBody.innerHTML    = (step.body || '').replace('#{ROLE}', roleLabel());
    UI.popCtr.textContent   = 'Étape ' + (idx+1) + ' / ' + total;
    UI.btnPrev.disabled     = (idx === 0);
    UI.btnNext.textContent  = (idx === total-1) ? 'Terminer ✓' : 'Suivant →';
    posPopover(el);
  }

  function posPopover (el) {
    var gap = CFG.POPOVER_GAP, pw = 340, ph = 220;
    var vw = W.innerWidth, vh = W.innerHeight;
    var r  = getRect(el);
    var L  = r.left + r.width + gap;
    var T  = r.top;
    if (L + pw > vw - 12) L = r.left - pw - gap;
    if (L < 12) L = clamp((vw-pw)/2, 12, vw-pw-12);
    T = clamp(T, 12, vh-ph-12);
    UI.popover.style.left = L+'px';
    UI.popover.style.top  = T+'px';
  }

  function skipStep (idx) {
    var next = idx + 1;
    if (next < STATE.steps.length) showStep(next); else finishTour();
  }

  function nextStep () {
    var next = STATE.stepIndex + 1;
    if (next >= STATE.steps.length) finishTour(); else showStep(next);
  }
  function prevStep () { if (STATE.stepIndex > 0) showStep(STATE.stepIndex - 1); }

  function closeTour () {
    STATE.tourActive = false;
    UI.overlay.classList.remove('active');
    UI.hole.style.display    = 'none';
    UI.popover.style.display = 'none';
    UI.overlay.onclick = null;
    resetProgress();
    hideGhost();
    /* FIX #2: close any dropdowns opened by hooks */
    if (HOOKS.closeAllDropdowns) HOOKS.closeAllDropdowns();
  }

  function finishTour () {
    markTourDone(STATE.tourId);
    closeTour();
    openWindow();
    var t = ALL_TOURS[STATE.tourId];
    addBotMessage('✅ Visite <strong>' + (t ? t.title : '') + '</strong> terminée ! Souhaitez-vous explorer autre chose ?',
      ['Autre visite', 'Aide', 'Fermer']);
    burstConfetti(22);
    buildStrip();
  }

  function updateProgress (idx, total) {
    UI.pbar.style.display = 'block';
    UI.pfill.style.width  = Math.round(((idx+1)/total)*100) + '%';
  }
  function resetProgress () { UI.pbar.style.display = 'none'; UI.pfill.style.width = '0%'; }

  function onScrollResize () {
    if (!STATE.tourActive) return;
    var s = STATE.steps[STATE.stepIndex];
    if (!s) return;
    var el = resolveEl(s);
    if (!el) return;
    posHole(el); posPopover(el);
  }

  /* ─────────────────────────────────────────
   * 16. COMPANION WINDOW
   * ───────────────────────────────────────── */
  function openWindow () {
    STATE.winOpen = true;
    UI.window.classList.add('open');
    UI.bubble.setAttribute('aria-expanded','true');
    hideBadge();
    setTimeout(function () { if (UI.input) UI.input.focus(); }, 350);
  }
  function closeWindow () {
    STATE.winOpen = false;
    UI.window.classList.remove('open');
    UI.bubble.setAttribute('aria-expanded','false');
  }
  function toggleWindow () { if (STATE.winOpen) closeWindow(); else openWindow(); }

  function hideBadge () {
    UI.badge.style.transition = 'opacity .3s';
    UI.badge.style.opacity = '0';
    setTimeout(function () { UI.badge.style.display = 'none'; }, 300);
  }

  /* ─────────────────────────────────────────
   * 17. CHAT MESSAGES
   * ───────────────────────────────────────── */
  function addBotMessage (html, chips) {
    var typing = mk('div','cp-typing');
    typing.innerHTML = '<span></span><span></span><span></span>';
    UI.msgs.appendChild(typing);
    scrollMsgs();
    setTimeout(function () {
      if (typing.parentNode) typing.parentNode.removeChild(typing);
      var msg = mk('div','cp-msg bot');
      msg.innerHTML = html;
      UI.msgs.appendChild(msg);
      if (chips && chips.length) {
        var wrap = mk('div','cp-chips');
        chips.forEach(function (lb) {
          var c = mk('button','cp-chip');
          c.textContent = lb;
          c.addEventListener('click', function () { handleChipClick(lb); });
          wrap.appendChild(c);
        });
        UI.msgs.appendChild(wrap);
      }
      scrollMsgs();
    }, 680);
  }

  function addUserMessage (text) {
    var msg = mk('div','cp-msg user');
    msg.textContent = text;
    UI.msgs.appendChild(msg);
    scrollMsgs();
  }

  function scrollMsgs () {
    setTimeout(function () { UI.msgs.scrollTop = UI.msgs.scrollHeight; }, 60);
  }

  /* ─────────────────────────────────────────
   * 18. WELCOME
   * ───────────────────────────────────────── */
  function firstVisitWelcome () {
    openWindow();
    var greeting = can('upload')
      ? 'Vous avez le droit de <strong>déposer des fichiers</strong>. Je peux vous guider pas à pas.'
      : can('validate')
      ? 'Vous avez accès à la <strong>validation des dépôts</strong>. L\'agenda des banques est votre outil principal.'
      : 'Vous pouvez <strong>consulter et télécharger</strong> les fichiers de votre organisme depuis l\'agenda.';

    addBotMessage(
      '👋 Bienvenue sur le <strong>Portail Banque d\'Algérie</strong> !<br>' +
      'Profil détecté : <strong>' + roleLabel() + '</strong><br>' + greeting,
      null
    );
    setTimeout(function () {
      addBotMessage('Que souhaitez-vous faire ?', DEFAULT_CHIPS);
    }, 1800);
    markSeen();
  }

  function returningBadge () {
    setTimeout(function () {
      if (!STATE.winOpen) {
        UI.badge.innerHTML = '💡 <strong>Besoin d\'aide ?</strong><br>Cliquez pour ouvrir l\'assistant.';
        UI.badge.style.display = 'block';
        UI.badge.style.opacity = '1';
        setTimeout(function () { if (!STATE.winOpen) hideBadge(); }, 6000);
      }
    }, CFG.FIRST_VISIT_DELAY);
  }

  /* ─────────────────────────────────────────
   * 19. EVENTS
   * ───────────────────────────────────────── */
  function sendMessage () {
    var v = UI.input.value.trim();
    if (!v) return;
    UI.input.value = '';
    handleQuery(v);
  }

  function bindEvents () {
    UI.bubble.addEventListener('click', toggleWindow);
    UI.winClose.addEventListener('click', closeWindow);
    UI.popClose.addEventListener('click', closeTour);
    UI.btnNext.addEventListener('click', nextStep);
    UI.btnPrev.addEventListener('click', prevStep);
    UI.send.addEventListener('click', sendMessage);
    UI.input.addEventListener('keydown', function (e) { if (e.key==='Enter') sendMessage(); });
    D.addEventListener('keydown', function (e) {
      if (e.key === 'Escape') {
        if (DEMO.active && UI.demoStage.classList.contains('open')) stopDemo();
        else if (STATE.tourActive) closeTour();
        else if (STATE.winOpen) closeWindow();
      }
    });
    D.addEventListener('click', function (e) {
      /* Close the demo stage only when clicking OUTSIDE it.
         Two guards prevent the "opens → instantly closes" bug:
         1) grace window — the click that JUST opened the demo still
            bubbles here (DEMO.active already true) and must be ignored;
         2) clicks originating inside the companion window (e.g. the
            "Lancer la démo" chip) must never close the stage. */
      if (DEMO.active && UI.demoStage && UI.demoStage.classList.contains('open') &&
          !e.target.closest('.cp-demo-stage') &&
          !e.target.closest('.cp-window') &&
          !e.target.closest('.cp-bubble')) {
        if (DEMO._openedAt && Date.now() - DEMO._openedAt < 450) return;
        stopDemo();
      }
    });
    UI.sarrL.addEventListener('click', function () { UI.strip.scrollBy({left:-140,behavior:'smooth'}); setTimeout(updateStripArrows,300); });
    UI.sarrR.addEventListener('click', function () { UI.strip.scrollBy({left:140,behavior:'smooth'}); setTimeout(updateStripArrows,300); });
    UI.strip.addEventListener('scroll', updateStripArrows, { passive:true });
    W.addEventListener('scroll', onScrollResize, { passive:true });
    W.addEventListener('resize', onScrollResize, { passive:true });
    /* PrimeFaces AJAX re-anchor */
    if (W.jQuery) jQuery(D).on('pfAjaxComplete', function () { if (STATE.tourActive) onScrollResize(); });
  }

  /* ─────────────────────────────────────────
   * 20. INIT
   * ───────────────────────────────────────── */
  function init () {
    detectRoles();
    buildDefaultChips();
    buildDOM();
    buildStrip();
    bindEvents();
    resumePending();

    /* Re-verify the logo by actually loading it; swaps in a validated
       URL or the inline SVG brand mark so the bubble is always correct. */
    ensureLogo();

    /* Fetch external companion-data.json (async, same-origin, zero-risk).
       When the dictionary loads, it overrides/extends the embedded KB
       and rebuilds the default chips so the user sees richer helpers. */
    loadExternalKB();

    if (!hasSeen()) {
      setTimeout(firstVisitWelcome, CFG.FIRST_VISIT_DELAY);
    } else {
      returningBadge();
    }
  }

  /* ─────────────────────────────────────────
   * 21. PUBLIC API
   * ───────────────────────────────────────── */
  W.PortailCompanion = {
    init       : init,
    startTour  : startTour,
    startDemo  : startDemo,
    open       : openWindow,
    close      : closeWindow,
    query      : handleQuery,
    roles      : ROLES,
    can        : can,
    roleLabel  : roleLabel,
    /* Extensible KB — add your own entries at runtime */
    addKB      : function (entry) { KB.push(entry); },
    /* Example: PortailCompanion.addKB({
         k:['mon mot clé','variante'],
         a:'reply',
         r:'Ma réponse HTML',
         c:['Chip 1','Chip 2']
       }); */
    addTour    : function (id, tour) { ALL_TOURS[id] = tour; buildStrip(); }
  };

  if (D.readyState === 'loading') {
    D.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }

}(window, document));
