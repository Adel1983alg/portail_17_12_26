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
    /* CTX = first URL path segment, e.g. /portailBA (auto-detected) */
    CTX : (function () {
      try { var m = W.location.pathname.match(/^(\/[^\/]+)/); return m ? m[1] : ''; }
      catch (e) { return ''; }
    }()),
    /* LOGO PATH — FIX #1:
       Strategy 1 (most reliable): find a <h:graphicImage> already rendered
         by JSF on this page — its src already has the correct full URL
         including context root, library mapping and version hash.
       Strategy 2 (fallback): build it manually from CTX.
       JSF renders <h:graphicImage library="images" name="IMG/t0.png"/> as:
         /portailBA/javax.faces.resource/IMG/t0.png?ln=images
       Note: library="images" maps to ln=images and the name is IMG/t0.png
       (NOT images/IMG/t0.png — the library prefix is NOT in the path). */
    get LOGO_PATH () {
      /* Strategy 1: steal src from any rendered graphicImage on the page */
      var imgs = document.querySelectorAll('img[src*="t0.png"], img[src*="IMG/t0"]');
      if (imgs && imgs.length) {
        for (var i = 0; i < imgs.length; i++) {
          var s = imgs[i].getAttribute('src') || imgs[i].src || '';
          if (s && s.indexOf('t0') !== -1) return s;
        }
      }
      /* Strategy 2: manual build — JSF maps library="images" to ?ln=images
         and the path is: {ctx}/javax.faces.resource/{name}?ln={library}
         name = IMG/t0.png, library = images */
      return this.CTX + '/javax.faces.resource/IMG/t0.png?ln=images';
    }
  };

  /* ─────────────────────────────────────────
   * 1. ROLE DETECTION
   *    Reads DOM rendered by Spring Security tags.
   *    Falls back to sessionStorage cache across pages.
   * ───────────────────────────────────────── */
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
    /* Heuristic 1: look for role-specific menu items rendered by Spring Security */
    if (D.querySelector('.tour-admin-menu, a[href*="poolMetrics"], a[href*="listOrganisme"]')) {
      ROLES.BIGBOSS = true;
    }
    if (D.querySelector('.tour-upload-link, a[id$="linkUP3"]')) {
      ROLES.UPLOAD = true;
    }
    if (D.querySelector('.tour-agenda-link, a[href*="agenda4all"]')) {
      /* shared by several roles — refine below */
      ROLES.CONSULT = true;
    }
    if (D.querySelector('a[href*="transactionBanque"]')) {
      ROLES.ADD_BP = true;
    }
    if (D.querySelector('.tour-pool-link, a[href*="poolMetrics"]')) {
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
          /* FIX #4: detail the stats/agenda menu */
          selector   : '.tour-stats-menu, li.treeview:has(.tour-agenda-link)',
          fallback   : '.sidebar-menu li.treeview:nth-child(2)',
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
          /* FIX #3: logout button in sidebar */
          selector   : '.sidebar-menu > li:last-child > a, .sidebar-menu li.tour-logout-sidebar a, a[href*="logout"].ui-link',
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
          selector : '#tabViewId .ui-tabs-nav, .ui-tabview-nav',
          fallback : '.ui-tabview',
          title    : 'Étape 1 — Catégorie du rapport',
          body     : 'Sélectionnez l\'onglet correspondant au type de document à déposer (Rapport mensuel, ALC, ALU, Balance Paiement…)',
          delay    : 400
        },
        {
          selector : '.ui-selectlistbox, #advanced, .ui-selectlistbox-list',
          fallback : 'form .ui-panel:first-of-type',
          title    : 'Étape 2 — Choisir le rapport',
          body     : 'Sélectionnez le nom exact du rapport. Utilisez le filtre pour trouver rapidement. La fenêtre de dépôt s\'ouvrira automatiquement.'
        },
        {
          selector : '.ui-fileupload-content, .ui-fileupload',
          fallback : 'form .ui-panel',
          title    : 'Étape 3 — Glisser-déposer',
          body     : 'Faites glisser votre fichier ici, ou cliquez sur <em>Choisir</em> pour parcourir votre poste de travail. Formats : xlsx, csv.'
        },
        {
          selector : '.ui-fileupload-buttonbar .ui-fileupload-upload, button.ui-fileupload-upload',
          fallback : '.ui-fileupload-buttonbar',
          title    : 'Étape 4 — Envoyer',
          body     : 'Cliquez pour lancer le téléversement. Le traitement est <strong>asynchrone</strong> — vous serez notifié du résultat.'
        },
        {
          selector : '#pdfDownloadPanel, #pdfDownloadPanelFsWrapper, .ui-panel[id*="pdf"]',
          fallback : '.layout-main-content .ui-panel:last-of-type',
          title    : 'Étape 5 — Télécharger votre PDF',
          body     : 'Le PDF de votre déclaration apparaît ici après traitement. Téléchargez-le ou retrouvez-le dans l\'Agenda.',
          delay    : 200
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
          selector : '.tour-agenda-link, a[href*="agenda4all"]',
          title    : 'Accéder à l\'agenda de validation',
          body     : 'En tant que valideur, vous accédez à l\'agenda de toutes les banques et pouvez traiter les dépôts en attente.'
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
   * 4. ACTION ROUTER
   * ───────────────────────────────────────── */
  var ACTIONS = {
    upload   : function () { nav('/user/fileUploadTabView'); },
    download : function () { nav('/user/downloadFiles'); },
    agenda   : function () { nav('/user/agenda4all'); },
    poolMetrics: function () { nav('/admin/poolMetrics'); },
    activeUsers: function () { nav('/admin/activeUsers'); },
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

    /* 2 — Navigation / action shortcuts (chip-triggered, exact phrasing) */
    if (/^aller.*upload|^ouvrir.*upload|^page upload$/.test(lo))     return { type:'action', fn:'upload' };
    if (/^aller.*agenda|^ouvrir.*agenda|^voir.*agenda$/.test(lo))    return { type:'action', fn:'agenda' };
    if (/^aller.*pool|pool metrics/.test(lo))                        return { type:'action', fn:'poolMetrics' };
    if (/^aller.*profil|acceder.*profil|ouvrir.*profil/.test(lo))    return { type:'action', fn:'profil' };
    if (/^ouvrir.*theme|selecteur.*theme/.test(lo))                  return { type:'action', fn:'theme' };
    if (/^deconnecter$|^logout$/.test(lo))                           return { type:'action', fn:'logout' };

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
        if (ACTIONS[res.fn]) ACTIONS[res.fn]();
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
      'Télécharger un canevas vide'    : function () { addUserMessage(label); handleQuery('télécharger canevas'); },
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
      var li = qs('.tour-stats-menu');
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
      } else if (btn.click) {
        /* fallback: fire the button click to open native dropdown */
        var alreadyOpen = li && li.classList.contains('open');
        if (!alreadyOpen) btn.click();
        if (li) window._cpThemeDropdown = li;
      }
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
   * 12. DOM HELPERS
   * ───────────────────────────────────────── */
  function qs (sel, ctx) { try { return (ctx||D).querySelector(sel); } catch(e){ return null; } }
  function clamp (v, lo, hi) { return Math.min(Math.max(v, lo), hi); }

  function resolveEl (step) {
    var el = qs(step.selector);
    if (!el && step.fallback) el = qs(step.fallback);
    return el;
  }

  function scrollToEl (el) {
    if (!el) return;
    var top = el.getBoundingClientRect().top + W.scrollY - CFG.SCROLL_OFFSET;
    W.scrollTo({ top: Math.max(0, top), behavior: 'smooth' });
  }

  function getRect (el) {
    var r = el.getBoundingClientRect(), p = 8;
    return { top: r.top-p, left: r.left-p, width: r.width+p*2, height: r.height+p*2 };
  }

  /* ─────────────────────────────────────────
   * 13. DOM REFS
   * ───────────────────────────────────────── */
  var UI = {};

  function logoImg (cls) {
    return '<img src="' + CFG.LOGO_PATH + '" class="' + cls + '" alt="BA" ' +
           'onerror="this.style.display=\'none\';var s=this.nextSibling;if(s)s.style.display=\'flex\'"/>' +
           '<span style="display:none;align-items:center;justify-content:center;width:100%;height:100%;font-size:11px;font-weight:700;color:var(--cp-blue)">BA</span>';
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
      'onerror="this.style.display=\'none\';this.nextElementSibling.style.display=\'block\'"/>' +
      '<span class="cp-bubble-icon" style="display:none">⚓</span>';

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
      if (!el) { skipStep(idx); return; }
      scrollToEl(el);
      setTimeout(function () {
        posHole(el);
        renderPopover(step, idx, steps.length, el);
        updateProgress(idx, steps.length);
      }, 280);
    }, step.delay || 0);
  }

  function posHole (el) {
    var r = getRect(el), S = UI.hole.style;
    S.top = r.top+'px'; S.left = r.left+'px';
    S.width = r.width+'px'; S.height = r.height+'px';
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
      if (e.key === 'Escape') { if (STATE.tourActive) closeTour(); else if (STATE.winOpen) closeWindow(); }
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
