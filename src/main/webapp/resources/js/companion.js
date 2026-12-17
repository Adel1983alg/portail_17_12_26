/**
 * ═══════════════════════════════════════════════════════════════════
 *  PORTAIL BA — COMPANION v5.3  (Navy / Gold Premium · FR / EN / AR)
 *
 *  • Dictionnaires externes : companion-data.json (FR, base) +
 *    companion-data.en.json / companion-data.ar.json (surcouches).
 *  • Langue : <meta name="cp-lang"> > window.CP_LANG > langue du navigateur.
 *  • Page détectée par le DOM (et non par l'URL) : URL réécrites .ba OK.
 *  • Anti-boucle de navigation. Icônes SVG. Aucune dépendance externe.
 * ═══════════════════════════════════════════════════════════════════ */
(function (W, D) {
  'use strict';
  if (W.PortailCompanion && W.PortailCompanion.__v5) { return; }

  var VERSION = '5.3';
  var KEYS = {
    seen: 'cp_seen_v5', tours: 'cp_done_tours', pendTour: 'cp_pending_tour', pendAct: 'cp_pending_act',
    roles: 'cp_roles_v5', resuming: 'cp_resuming', welcomeTs: 'cp_last_welcome', nav: 'cp_nav_guard', pendOn: 'cp_pending_on'
  };

  /* ───────────── helpers ───────────── */
  function ssGet (k) { try { return W.sessionStorage.getItem(k); } catch (e) { return null; } }
  function ssSet (k, v) { try { W.sessionStorage.setItem(k, v); } catch (e) { /* noop */ } }
  function lsGet (k) { try { return W.localStorage.getItem(k); } catch (e) { return null; } }
  function lsSet (k, v) { try { W.localStorage.setItem(k, v); } catch (e) { /* noop */ } }
  function qs (sel, ctx) { try { return (ctx || D).querySelector(sel); } catch (e) { return null; } }
  function qsa (sel, ctx) { try { return Array.prototype.slice.call((ctx || D).querySelectorAll(sel)); } catch (e) { return []; } }
  function mk (tag, cls, html) { var el = D.createElement(tag); if (cls) el.className = cls; if (html != null) el.innerHTML = html; return el; }
  function clamp (v, lo, hi) { return Math.min(Math.max(v, lo), hi); }
  function escRx (s) { return String(s).replace(/[.*+?^\x24{}()|[\]\\]/g, '\\$&'); }
  function esc (s) { return String(s == null ? '' : s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;'); }
  function txt (el) { return el ? String(el.textContent || '').replace(/\s+/g, ' ').trim() : ''; }
  function reduced () { try { return W.matchMedia && W.matchMedia('(prefers-reduced-motion: reduce)').matches; } catch (e) { return false; } }
  function isVisible (el) {
    if (!el || !el.getClientRects || !el.getClientRects().length) return false;
    if (el.offsetWidth === 0 && el.offsetHeight === 0) return false;
    var st = W.getComputedStyle ? W.getComputedStyle(el) : null;
    return !(st && (st.visibility === 'hidden' || st.display === 'none'));
  }
  function setInput (el, val) {
    if (!el) return;
    el.value = val;
    ['input', 'keyup', 'change'].forEach(function (n) {
      var ev; try { ev = new Event(n, { bubbles: true }); } catch (e) { ev = D.createEvent('Event'); ev.initEvent(n, true, true); }
      el.dispatchEvent(ev);
    });
  }

  /* ───────────── i18n : textes par défaut (FR) + surcouches JSON ───────────── */
  var DEF = {"ui": {"name": "Assistant Portail BA", "online": "En ligne", "placeholder": "Posez votre question…", "ariaBubble": "Ouvrir l'assistant Portail BA", "ariaWindow": "Assistant Portail BA", "ariaClose": "Fermer", "ariaSend": "Envoyer", "ariaPrev": "Précédent", "ariaNext": "Suivant", "ariaStrip": "Visites guidées", "ariaDemo": "Démo interactive", "ariaTour": "Guide interactif", "ariaInput": "Votre question", "next": "Suivant", "prev": "Préc.", "finish": "Terminer", "replay": "Rejouer", "openPage": "Ouvrir la vraie page", "tourPrefix": "Visite : ", "helpBadgeTitle": "Besoin d'un coup de main ?", "helpBadgeSub": "Je peux vous guider ou agir à votre place.", "returnBadgeTitle": "Besoin d'aide ?", "returnBadgeSub": "Cliquez pour ouvrir l'assistant.", "welcomeFallback": "Bienvenue sur le <strong>Portail Banque d'Algérie</strong>.<br>Profil détecté : <strong>{{role}}</strong>.", "whatToDo": "Que souhaitez-vous faire ?", "userDefault": "Utilisateur", "chipOther": "Autre visite", "chipHelp": "Aide", "chipClose": "Fermer", "roles": {"BIGBOSS": "Administrateur", "VALIDER_FILES": "Valideur", "UPLOAD": "Déposant", "METIER": "Métier", "CONSULTDGE": "Consultation DGE", "CONSULTDGIG": "Consultation DGIG", "CONSULTBP": "Consultation BP", "CONSULTFILES": "Consultation fichiers", "CONSULT": "Consultant", "EDITCOMPLEMENT": "Compléments", "MANAGER_BANK": "Responsable banque", "BANK_MANAGER": "Responsable banque", "ADD_BP": "Balance de paiement", "ADD_EVENTS": "Événements"}, "months": ["janvier", "février", "mars", "avril", "mai", "juin", "juillet", "août", "septembre", "octobre", "novembre", "décembre"], "routes": {"upload": "Téléverser", "agenda": "Fichiers téléversés", "download": "Télécharger", "password": "Changer mot de passe", "home": "Accueil", "avis": "Avis", "bp": "Transactions banque", "bankManager": "Gestion banque"}, "goThere": "Y aller", "cardsAria": "Actions rapides", "sugAria": "Suggestions", "pause": "Pause", "play": "Lecture", "prevStep": "Étape précédente", "nextStep": "Étape suivante"}, "msg": {"denyUpload": "Votre profil <strong>{{role}}</strong> ne permet pas de <strong>téléverser</strong> des fichiers. Vous pouvez consulter et télécharger depuis l'<strong>historique des téléversements</strong>.", "denyGeneric": "Cette page n'est pas disponible pour votre profil <strong>{{role}}</strong>.", "unknownPage": "Je ne connais pas cette page.", "alreadyHere": "Vous êtes déjà sur la page <strong>%label%</strong>.", "goingTo": "Je vous emmène vers <strong>%label%</strong>…", "needPage": "Cette action se fait sur la page <strong>%label%</strong> : je vous y emmène, puis je continue.", "tourNeedPage": "Cette visite se déroule sur la page <strong>%label%</strong> : je vous y emmène…", "loopGuard": "J'ai détecté plusieurs changements de page successifs : je m'arrête pour éviter une boucle. Utilisez le menu de gauche, puis redemandez-moi.", "mailOpen": ":ico-mail: J'ouvre la <strong>messagerie BA</strong>.", "mailNA": "La messagerie n'est pas disponible sur cette page.", "chatOpen": ":ico-chat: Le <strong>chat</strong> est ouvert.", "chatNA": "Le chat n'est pas activé pour votre compte.", "profilOpen": "Voici votre <strong>menu personnel</strong> : <em>Changer mot de passe</em> et <em>Déconnexion</em> s'y trouvent.", "profilNA": "Cliquez sur votre nom en haut à droite pour ouvrir le menu personnel.", "themeOpen": ":ico-palette: La <strong>palette de thèmes</strong> est ouverte — dites-moi lequel vous voulez (ex. « thème sombre »).", "themeNA": "Le sélecteur de thème n'est pas disponible ici.", "themeApplied": "Thème <strong>%name%</strong> appliqué.", "themeAsk": "Quel thème souhaitez-vous ?", "logoutBye": "Déconnexion en cours… à bientôt.", "topDone": "Retour en haut de la page.", "upNoField": "Le champ de recherche de rapports n'est pas disponible.", "upSearching": "Je cherche « <strong>%term%</strong> » dans les rapports. Cliquez sur le résultat voulu pour ouvrir le dépôt.", "upCursor": "J'ai placé le curseur dans la <strong>recherche</strong>. Tapez le nom ou le code du rapport <small>(raccourci : touche <kbd>/</kbd>)</small>.", "upSecAsk": "Quel <strong>secteur</strong> ?", "upSecOpen": "Secteur <strong>%name%</strong> ouvert. Cliquez maintenant sur le <strong>rapport</strong> à déposer.", "upRepFound": "Voici <strong>%name%</strong> (secteur %sector%). <strong>Cliquez dessus</strong> : la fenêtre de dépôt s'ouvre.", "upRepSecOpen": "Le secteur <strong>%sector%</strong> est ouvert ; repérez « %name% » dans la liste.", "upListHead": "Rapports du secteur <strong>%sector%</strong> (%n%) :", "upListMore": "… et %n% autres (utilisez la recherche par code ou par nom).", "upListNone": "Je ne trouve pas la liste des rapports sur cette page.", "upListTip": "<br>Dites « cherche <em>nom ou code</em> » pour aller directement au rapport.", "chipOpenSector": "Ouvrir ce secteur", "agNotInternal": "Votre profil voit <strong>directement ses propres dépôts</strong> : pas besoin de choisir une banque. Utilisez la recherche, l'année et le mois.", "agFiltered": "J'ai filtré les banques avec « <strong>%term%</strong> ». Cliquez sur la carte voulue.", "agPickHint": "Cliquez sur la <strong>carte de la banque</strong> à consulter (ou tapez son nom dans la recherche des banques).", "agBankDone": "Banque <strong>%name%</strong> sélectionnée. Je charge ses rapports : choisissez ensuite l'année / le mois ou cherchez un code.", "agYearAsk": "Quelle <strong>année</strong> ?", "agNeedBank": "Choisissez d'abord une <strong>banque</strong> : la recherche, l'année et le mois se débloquent ensuite.", "agYearDone": "Année <strong>%year%</strong> affichée.", "agMonthAsk": "Quel <strong>mois</strong> ?", "agMonthDone": "Mois de <strong>%month%</strong> affiché.", "agSearchNA": "La barre de recherche n'est pas disponible.", "agSearching": "Je cherche « <strong>%term%</strong> » (code ou nom). Utilisez les flèches précédent / suivant pour passer d'un résultat à l'autre.", "agSearchCursor": "Tapez un <strong>code</strong> ou un <strong>nom de fichier</strong> dans la barre de recherche.", "agAllShown": "Tous les états sont de nouveau affichés.", "agColorAsk": "Quelle couleur ?", "agOnly": "Je n'affiche que les rapports <strong>%label%</strong>.", "agRedNote": " Rappel : un rapport rouge ne peut pas être téléchargé.", "agColor.blue": "bleus (téléversés)", "agColor.green": "verts (traités)", "agColor.red": "rouges (rejetés)", "chip.blue": "Rapports bleus", "chip.green": "Rapports verts", "chip.red": "Rapports rouges", "chip.all": "Tout afficher", "calNotReady": "Le calendrier n'est pas encore prêt.", "calNext": "Mois suivant affiché.", "calPrev": "Mois précédent affiché.", "calToday": "Retour au mois en cours.", "thanks": "Avec plaisir ! Je reste là si besoin.", "thanksShort": "Avec plaisir !", "suggestHead": "Je n'ai pas de réponse exacte, mais ces sujets pourraient vous aider :", "fallback": "Je n'ai pas bien compris. <em>Essayez avec d'autres mots</em> (ex. « déposer un rapport », « couleur des pastilles », « mot de passe ») ou choisissez :", "noTourRole": "Cette visite n'est pas disponible pour votre profil <strong>{{role}}</strong>.", "noTourSteps": "Rien à montrer ici pour votre profil.", "whichTour": "Quelle visite souhaitez-vous faire ?", "tourDone": "Visite <strong>%title%</strong> terminée. Souhaitez-vous explorer autre chose ?", "demoNA": "Démo indisponible.", "demoDenied": "Cette démo n'est pas disponible pour votre profil <strong>{{role}}</strong>.", "unknownAction": "Action inconnue.", "rsHead": "Votre profil : <strong>{{role}}</strong>.<br>Ce que vous pouvez faire :", "rsUpload": "Téléverser des rapports", "rsCanevas": "Télécharger les canevas officiels", "rsAgendaInt": "Consulter l'historique des téléversements <strong>banque par banque</strong>", "rsAgendaUp": "Suivre vos dépôts dans l'historique des téléversements", "rsValidate": "Changer l'état d'un rapport (valider / rejeter) et enregistrer", "rsAdmin": "Administrer le référentiel et superviser la plateforme", "rsBp": "Gérer les transactions de balance de paiement", "rsCommon": "Écrire des messages (messagerie BA) et changer de thème", "rsRights": "Pour modifier vos droits : <a href=\"mailto:{{email}}\">{{email}}</a>", "dm.upTitle": "Déposer un fichier", "dm.upTag": "Les étapes d'un dépôt, pas à pas.", "dm.upPage": "Téléversement de fichier", "dm.agTitle": "Consulter l'historique des téléversements", "dm.agTag": "Banque, recherche, pastilles et téléchargement.", "dm.agPage": "Historique des téléversements", "dm.sec1": "Supervision bancaire", "dm.sec2": "Fréquence mensuelle", "dm.sec3": "Fréquence trimestrielle", "dm.sec4": "Balance de paiement", "dm.reports": "%n% rapports", "dm.search": "Rechercher parmi 24 rapports — par nom ou par code…", "dm.dlgTitle": "Téléversement d'un rapport", "dm.status": "Statut", "dm.def": "Définitif", "dm.dropTitle": "Glissez votre fichier ici", "dm.dropSub": "ou « Choisir »", "dm.choose": "Choisir", "dm.send": "Envoyer", "dm.cancel": "Annuler", "dm.received": "Fichier reçu · e-mail de notification envoyé", "dm.agSearch": "Code ou nom du fichier…", "dm.mJan": "Janv", "dm.mFeb": "Févr", "dm.blue": "Rapport bleu", "dm.green": "Rapport vert", "dm.red": "Rapport rouge", "dm.download": "Télécharger", "dm.unavailable": "Indisponible", "dm.up1": "Choisissez le <b>secteur</b> : chaque carte est un secteur (ex. Supervision bancaire, Supervision – fréquence mensuelle…) avec son nombre de rapports.", "dm.up2": "Les <b>rapports du secteur actif</b> s'affichent juste sous les cartes. Cliquez sur le rapport à déposer, ou utilisez la <b>recherche</b> par nom ou par code.", "dm.up3": "La <b>fenêtre de dépôt</b> s'ouvre : vérifiez le rapport et, si on vous le demande, le statut.", "dm.up4": "<b>Glissez votre fichier</b> dans la zone en pointillés, ou cliquez « Choisir ».", "dm.up5": "Cliquez <b>Envoyer</b> : le traitement est <b>asynchrone</b>, la progression s'affiche.", "dm.up6": "Votre fichier est <b>reçu</b> et un <b>e-mail de notification</b> est envoyé. Selon le rapport, un <b>PDF</b> peut être généré (accusé de succès, PDF de rejet, ou conversion du XML en PDF) ; d'autres rapports n'en ont pas. Un PDF se télécharge depuis l'<b>Historique des téléversements</b> (menu Historique).", "dm.ag1": "<b>Cliquez sur la carte de la banque</b> : les rôles internes choisissent toujours une banque d'abord.", "dm.ag2": "La barre se débloque : cherchez un <b>code</b> ou un <b>nom</b>, choisissez l'<b>année</b> et le <b>mois</b>.", "dm.ag2b": "Cherchez un <b>code</b> ou un <b>nom</b>, choisissez l'<b>année</b> et le <b>mois</b>.", "dm.ag3": "Les rapports apparaissent en pastilles <b style=\"color:#7fb0ff\">bleues</b>, <b style=\"color:#6fe0a0\">vertes</b> ou <b style=\"color:#ff8d8d\">rouges</b>.", "dm.ag4": "<b>Cliquez une pastille</b> : la fiche détail s'ouvre.", "dm.ag5": "<b>Bleu / vert</b> : téléchargement possible. <b>Rouge</b> : téléchargement indisponible.", "dm.secT": "Supervision", "dm.sectorHead": "Rapports du secteur", "dm.freq": "Trimestriel", "dm.rep1": "Avoirs chez les correspondants", "dm.rep2": "Allocation de change", "dm.rep3": "Répartition des avoirs CCP", "miniHint": "<span class=\"cp-note\">Menu réduit : passez la souris (hover) sur l'icône pour afficher le sous-menu.</span>", "readonlyNote": "<span class=\"cp-note\">La pastille d'état est <strong>informative</strong> pour votre rôle : seul le <strong>valideur</strong> peut modifier l'état (cliquer dessus ne fait rien).</span>", "dm.hTitle": "Consulter les fichiers téléversés", "dm.hTag": "Banque, recherche, pastilles et téléchargement.", "dm.hTagV": "Du choix de la banque à la validation.", "dm.hPage": "Historique › Fichiers téléversés", "dm.optional": "facultatif", "dm.assoc": "Fichier associé", "dm.state": "État", "dm.descPh": "Description…", "dm.motif": "Motif : format non conforme au canevas", "dm.save": "Save", "dm.notif": "Notification envoyée : BA + utilisateurs de la banque", "dm.h1": "<b>Choisissez la banque</b> (obligatoire) : cliquez sa carte, ses derniers dépôts s'affichent.", "dm.h2": "Pour aller plus vite (<b>facultatif</b>) : cherchez par <b>code</b> ou <b>nom</b>, ou choisissez l'<b>année</b> et le <b>mois</b>.", "dm.h3": "Les rapports apparaissent en pastilles <b style=\"color:#7fb0ff\">bleues</b>, <b style=\"color:#6fe0a0\">vertes</b> ou <b style=\"color:#ff8d8d\">rouges</b>.", "dm.h4": "<b>Cliquez la pastille</b> du rapport : un dialogue affiche ses détails.", "dm.h4ro": " La pastille d'état est informative pour votre rôle : seul le valideur peut la modifier.", "dm.h5": "<b>Télécharger</b> : possible pour le bleu et le vert, <b>jamais pour le rouge</b> (personne). Les <b>fichiers associés</b> se téléchargent aussi.", "dm.h6": "<b>Cliquez la pastille de couleur</b> du dialogue pour changer l'état : bleu → vert (traité) → rouge (rejeté) → bleu.", "dm.h7": "<b>Rejet</b> : saisissez le <b>motif</b> dans la description. Si vous remettez à bleu ou à vert un rapport déjà rejeté, <b>supprimez ou modifiez</b> la description.", "dm.h8": "Cliquez <b>Save</b> : le calendrier se met à jour et une <b>notification</b> part en interne (BA) et vers les utilisateurs de la banque qui ont téléversé le rapport.", "bankReq": " : seul le choix de la banque est obligatoire.", "ownBank": " Vous êtes rattaché à une banque : <strong>vous voyez directement vos propres téléversements</strong>, sans carte de banque à choisir.", "dm.fdState": "Etat", "dm.fdName": "Nom Fichier", "dm.fdCode": "Codification", "dm.fdDate": "Date Upload", "dm.fdDesc": "Description", "dm.fdDl": "Télécharger", "dm.fdRel": "Fichiers associés", "dm.fdMore": "Autres informations selon le rapport…", "dm.fdOk": "Téléversé avec succès", "dm.fdRules": "Règle de téléchargement"}};
  var I18N = { ui: {}, msg: {}, tours: {} };
  var LANG = 'fr';
  function interp (s, vars) { return String(s).replace(/%(\w+)%/g, function (m, k) { return vars && vars[k] != null ? vars[k] : m; }); }
  function T (key, vars) {
    var s = I18N.msg[key]; if (s == null) s = DEF.msg[key];
    return s == null ? key : interp(s, vars);
  }
  function U (key) {
    var v = I18N.ui[key]; if (v == null) v = DEF.ui[key];
    return v == null ? '' : v;
  }
  function roleName (r) { var o = I18N.ui.roles || {}; return o[r] || (DEF.ui.roles || {})[r] || r; }
  function monthNames () { return I18N.ui.months || DEF.ui.months; }
  function routeLabel (key, r) { var o = I18N.ui.routes || {}; return o[key] || (DEF.ui.routes || {})[key] || (r && r.label) || key; }
  /* pastille de langue de la barre du haut (FR / EN / AR) : si une seule est affichée, c'est la langue courante */
  function langChip () {
    var seen = {};
    qsa('.sh-lang, header *, .main-header *, .sh-bar *').forEach(function (e) {
      if (e.children.length === 0) { var t = txt(e).toLowerCase(); if (/^(fr|en|ar)$/.test(t)) seen[t] = 1; }
    });
    var k = Object.keys(seen); return k.length === 1 ? k[0] : '';
  }
  function detectLang () {
    var m = qs('meta[name="cp-lang"]'), l = (m && m.getAttribute('content')) || W.CP_LANG || langChip() ||
      (W.navigator && (W.navigator.language || W.navigator.userLanguage)) || 'fr';
    l = String(l).toLowerCase().slice(0, 2);
    return /^(fr|en|ar)$/.test(l) ? l : 'fr';
  }
  /* menu latéral réduit (rail d'icônes) ? */
  function isMiniSidebar () {
    var sb = qs('.main-sidebar'), w = sb ? sb.getBoundingClientRect().width : 0;
    return (w > 0 && w < 160) || !!(D.body && /(^|\s)sidebar-collapse(\s|$)/.test(D.body.className || ''));
  }

  /* ───────────── icônes SVG (remplacent les emojis) ───────────── */
  var ICONS = {
    x: '<path d="M18 6L6 18M6 6l12 12"/>',
    send: '<path d="M22 2L11 13"/><path d="M22 2l-7 20-4-9-9-4 20-7z"/>',
    play: '<path d="M7 4.5v15l12-7.5z"/>',
    replay: '<path d="M3 12a9 9 0 1 0 3-6.7L3 8"/><path d="M3 3v5h5"/>',
    chevL: '<path d="M15 18l-6-6 6-6"/>', chevR: '<path d="M9 18l6-6-6-6"/>',
    search: '<circle cx="11" cy="11" r="7"/><path d="M21 21l-4.3-4.3"/>',
    upload: '<path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><path d="M17 8l-5-5-5 5"/><path d="M12 3v12"/>',
    download: '<path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><path d="M7 10l5 5 5-5"/><path d="M12 15V3"/>',
    calendar: '<rect x="3" y="4" width="18" height="18" rx="2"/><path d="M16 2v4M8 2v4M3 10h18"/>',
    checkCircle: '<circle cx="12" cy="12" r="10"/><path d="M8 12l3 3 5-6"/>',
    check: '<path d="M20 6L9 17l-5-5"/>',
    sliders: '<path d="M4 21v-7M4 10V3M12 21v-9M12 8V3M20 21v-5M20 12V3M1 14h6M9 8h6M17 16h6"/>',
    user: '<path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/>',
    palette: '<circle cx="13.5" cy="6.5" r="1"/><circle cx="17.5" cy="10.5" r="1"/><circle cx="8.5" cy="7.5" r="1"/><circle cx="6.5" cy="12.5" r="1"/><path d="M12 2a10 10 0 1 0 0 20c1.1 0 2-.9 2-2 0-.5-.2-1-.5-1.3-.3-.4-.5-.8-.5-1.3 0-1.1.9-2 2-2H18a4 4 0 0 0 4-4c0-5-4.5-9-10-9z"/>',
    mail: '<rect x="2" y="4" width="20" height="16" rx="2"/><path d="M22 7l-10 6L2 7"/>',
    chat: '<path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>',
    landmark: '<path d="M3 22h18M6 18v-7M10 18v-7M14 18v-7M18 18v-7M12 2L3 8h18z"/>',
    file: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6"/>',
    bulb: '<path d="M9 18h6M10 22h4"/><path d="M12 2a7 7 0 0 0-4 12.7c.6.5 1 1.3 1 2.3h6c0-1 .4-1.8 1-2.3A7 7 0 0 0 12 2z"/>',
    logout: '<path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4M16 17l5-5-5-5M21 12H9"/>',
    clock: '<circle cx="12" cy="12" r="10"/><path d="M12 6v6l4 2"/>',
    pause: '<rect x="6" y="5" width="4" height="14" rx="1.2"/><rect x="14" y="5" width="4" height="14" rx="1.2"/>'
  };
  var ICON_FILL = { play: 1, pause: 1 };
  function ico (name, cls, size) {
    var p = ICONS[name]; if (!p) return '';
    var f = ICON_FILL[name], s = size ? ' width="' + size + '" height="' + size + '"' : '';
    return '<svg class="cp-ico ' + (cls || '') + '" viewBox="0 0 24 24"' + s + (f ? ' fill="currentColor" stroke="none"' : ' fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"') + ' aria-hidden="true">' + p + '</svg>';
  }

  /* ───────────── contexte : chemin d'application & page courante ───────────── */
  function detectCtx () {
    var list = qsa('script[src],link[href]'), i, u, m;
    for (i = 0; i < list.length; i++) {
      u = list[i].getAttribute('src') || list[i].getAttribute('href') || '';
      m = u.match(/^((?:https?:)?\/\/[^\/]+)?([^?#]*?)\/javax\.faces\.resource\//);
      if (m) return m[2] || '';
    }
    var lo = qs('a[href*="/logout"]');
    if (lo) {
      var h = (lo.getAttribute('href') || '').split('?')[0], mm = h.match(/^(?:https?:\/\/[^\/]+)?(.*)\/logout/);
      if (mm) return mm[1] || '';
    }
    var seg = (W.location.pathname.match(/^\/([^\/]+)\//) || [])[1];
    if (seg && !/^(user|admin|bank|index|login|resources)$/i.test(seg) && !/\.(xhtml|jsf|faces|ba)$/i.test(seg)) return '/' + seg;
    return '';
  }
  var CTX = '';
  /* La page est reconnue par son CONTENU : les URL réécrites (UploadFiles.ba…) ne trompent plus l'assistant. */
  function pageKey () {
    if (qs('#fuSearch, #uploadNcstFileDialog, .fu-hero, #tabViewId')) return 'fileuploadtabview';
    if (qs('#schedule, .ba-hero, .ba-orgs, .ba-bar')) return 'agenda4all';
    var p = (W.location.pathname.split('/').pop() || '').replace(/\.(xhtml|jsf|faces|ba)$/i, '').toLowerCase();
    /* URL réécrites de l'application : Welcome.ba (accueil), Agenda.ba (historique), UploadFiles.ba (téléversement) */
    var ALIAS = { agenda: 'agenda4all', uploadfiles: 'fileuploadtabview', index: 'welcome' };
    return ALIAS[p] || p;
  }
  var PAGE = '';

  /* ───────────── anti-boucle de navigation ───────────── */
  function navGuard () {
    var now = Date.now(), arr = [];
    try { arr = JSON.parse(ssGet(KEYS.nav) || '[]'); } catch (e) { arr = []; }
    arr = arr.filter(function (t) { return now - t < 20000; });
    if (arr.length >= 3) return false;
    arr.push(now); ssSet(KEYS.nav, JSON.stringify(arr));
    return true;
  }

  /* ───────────── logo (image de l'organisation) ───────────── */
  var LOGO_SVG_FALLBACK = 'data:image/svg+xml;charset=utf-8,' + encodeURIComponent(
    '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64"><defs><linearGradient id="g" x1="0" y1="0" x2="1" y2="1">' +
    '<stop offset="0" stop-color="#F7EBB0"/><stop offset=".5" stop-color="#E1CD5E"/><stop offset="1" stop-color="#A4741F"/></linearGradient></defs>' +
    '<circle cx="32" cy="32" r="29" fill="#04122B" stroke="url(#g)" stroke-width="3"/>' +
    '<rect x="21" y="21" width="22" height="22" rx="4" fill="none" stroke="url(#g)" stroke-width="3"/>' +
    '<rect x="21" y="21" width="22" height="22" rx="4" fill="none" stroke="url(#g)" stroke-width="3" transform="rotate(45 32 32)"/>' +
    '<circle cx="32" cy="32" r="4" fill="url(#g)"/></svg>');
  W.__cpLogoFb = LOGO_SVG_FALLBACK;
  var _logo = null;
  var SET = { contactEmail: 'belattar@bank-of-algeria.dz', maxMo: 50, formats: '.xlsx, .csv, .pdf', minScore: 6, logo: '', logoFile: '',
    idle: { peekMs: 14000, nudgeMs: 32000, repeatMs: 75000, maxNudges: 3 }, autoOpen: true, sparkles: true };

  function swapFile (u, name) { return u.replace(/([^\/?#]+)\.(png|jpe?g|svg|webp|gif)((?:\.xhtml)?(?:[?#].*)?)$/i, name + '$3'); }
  function resourceVariants (p) {
    if (/^(https?:)?\/\//.test(p) || p.charAt(0) === '/') return [p];
    var parts = p.split('/'), lib = parts.shift(), name = parts.join('/');
    return [CTX + '/javax.faces.resource/' + name + '.xhtml?ln=' + lib, CTX + '/javax.faces.resource/' + name + '?ln=' + lib, CTX + '/resources/' + p];
  }
  /* Ordre : <meta cp-logo-url> › window.CP_LOGO_URL › settings.logo › settings.logoFile (même dossier que logo_full) › logo détecté dans la page */
  function logoCandidates () {
    var out = [], seen = {}, base = [];
    function add (u) { if (u && !seen[u]) { seen[u] = 1; out.push(u); } }
    var meta = qs('meta[name="cp-logo-url"]'); if (meta) add(meta.getAttribute('content'));
    if (W.CP_LOGO_URL) add(W.CP_LOGO_URL);
    if (SET.logo) resourceVariants(SET.logo).forEach(add);
    qsa('img.logo, img[src*="logo_full"], img[src*="IMG/logo"]').forEach(function (im) {
      if (/(^|\s)cp-/.test(im.className || '')) return;
      base.push(im.currentSrc || im.src);
    });
    base.push(CTX + '/javax.faces.resource/IMG/logo_full.png.xhtml?ln=images', CTX + '/javax.faces.resource/IMG/logo_full.png?ln=images',
      CTX + '/javax.faces.resource/images/IMG/logo_full.png.xhtml', CTX + '/resources/images/IMG/logo_full.png');
    if (SET.logoFile) base.forEach(function (u) { add(swapFile(u, SET.logoFile)); });
    base.forEach(add); add(LOGO_SVG_FALLBACK);
    return out;
  }
  function logoUrl () { return _logo || logoCandidates()[0]; }
  function applyLogo (url) { qsa('img.cp-bubble-logo, img.cp-avatar-logo').forEach(function (i) { i.src = url; }); }
  function ensureLogo () {
    var c = logoCandidates(), i = 0;
    (function next () {
      if (i >= c.length) return;
      var u = c[i++], im = new Image();
      im.onload = function () { if (im.naturalWidth > 4) { _logo = u; applyLogo(u); } else next(); };
      im.onerror = next;
      im.src = u;
    })();
  }

  /* ───────────── rôles (Spring Security) ───────────── */
  var ROLE_NAMES = ['BIGBOSS', 'UPLOAD', 'EDITCOMPLEMENT', 'CONSULT', 'METIER', 'VALIDER_FILES', 'MANAGER_BANK',
    'BANK_MANAGER', 'CONSULTDGE', 'CONSULTDGIG', 'CONSULTFILES', 'ADD_BP', 'CONSULTBP', 'ADD_EVENTS'];
  var ROLES = {};
  ROLE_NAMES.forEach(function (r) { ROLES[r] = false; });
  var INTERNAL_ROLES = ['VALIDER_FILES', 'CONSULTBP', 'CONSULTDGE', 'CONSULTDGIG', 'CONSULTFILES', 'METIER'];
  var AGENDA_ROLES = ['CONSULTDGE', 'CONSULTDGIG', 'UPLOAD', 'EDITCOMPLEMENT', 'CONSULTBP', 'MANAGER_BANK', 'VALIDER_FILES', 'CONSULTFILES', 'METIER'];
  var FILES_ROLES = ['UPLOAD', 'EDITCOMPLEMENT', 'CONSULT'];
  var ROLE_ORDER = ['BIGBOSS', 'VALIDER_FILES', 'UPLOAD', 'METIER', 'CONSULTDGE', 'CONSULTDGIG', 'CONSULTBP',
    'CONSULTFILES', 'CONSULT', 'EDITCOMPLEMENT', 'MANAGER_BANK', 'BANK_MANAGER', 'ADD_BP', 'ADD_EVENTS'];
  var USER = '';
  function anyRole (list) { return list.some(function (r) { return ROLES[r]; }); }

  function detectRoles () {
    ROLE_NAMES.forEach(function (r) { ROLES[r] = false; });
    var u = qs('[id$="us99"]'); USER = u ? (u.value || '') : '';
    var marks = qsa('[data-cp-role]');
    if (marks.length) {
      marks.forEach(function (m) { var n = (m.getAttribute('data-cp-role') || '').toUpperCase(); if (ROLES.hasOwnProperty(n)) ROLES[n] = true; });
      ssSet(KEYS.roles, JSON.stringify({ u: USER, r: ROLES }));
      return;
    }
    var cache = null;
    try { cache = JSON.parse(ssGet(KEYS.roles) || 'null'); } catch (e) { cache = null; }
    if (cache && cache.r && (!USER || !cache.u || cache.u === USER)) {
      Object.keys(cache.r).forEach(function (k) { if (ROLES.hasOwnProperty(k)) ROLES[k] = !!cache.r[k]; });
      return;
    }
    if (routeLink('poolMetrics') || routeLink('listOrganisme')) ROLES.BIGBOSS = true;
    if (routeLink('upload')) ROLES.UPLOAD = true;
  }
  function agendaMode () {
    if (qs('.ba-orgs')) return 'internal';
    if (qs('.ba-hero')) return 'upload';
    return anyRole(INTERNAL_ROLES) && !ROLES.UPLOAD ? 'internal' : 'upload';
  }
  function can (cap) {
    switch (cap) {
      case 'upload': return ROLES.UPLOAD;
      case 'files': case 'downloadCanevas': case 'download': return anyRole(FILES_ROLES);
      case 'agenda': return anyRole(AGENDA_ROLES) || !!routeLink('agenda');
      case 'internal': case 'selectBank': return anyRole(INTERNAL_ROLES);
      case 'validate': return ROLES.VALIDER_FILES;
      case 'admin': return ROLES.BIGBOSS;
      case 'bp': return ROLES.ADD_BP;
      case 'bankManager': return ROLES.BANK_MANAGER;
      default: return true;
    }
  }
  function roleLabel () {
    for (var i = 0; i < ROLE_ORDER.length; i++) if (ROLES[ROLE_ORDER[i]]) return roleName(ROLE_ORDER[i]);
    return U('userDefault');
  }
  function roleGroup () {
    if (ROLES.BIGBOSS) return 'admin';
    if (ROLES.UPLOAD) return 'upload';
    if (anyRole(INTERNAL_ROLES)) return 'internal';
    return 'default';
  }

  /* ═════════════════════════════════════════════════════════════
   *  MOTEUR DE LANGUE  (FR · EN · AR)
   *  Normalisation accents/casse/apostrophes + arabe (hamza, ya, ta
   *  marbuta, tashkeel), racines légères, synonymes, expressions,
   *  tolérance d'une faute de frappe.
   * ═════════════════════════════════════════════════════════════ */
  function foldAccents (s) {
    s = String(s == null ? '' : s);
    try { return s.normalize('NFD').replace(/[\u0300-\u036f]/g, ''); } catch (e) { return s; }
  }
  function norm (s) {
    return foldAccents(String(s == null ? '' : s).toLowerCase()).replace(/œ/g, 'oe').replace(/æ/g, 'ae')
      .replace(/[\u064B-\u065F\u0670\u0640]/g, '')                       /* tashkeel + tatweel */
      .replace(/[أإآٱ]/g, 'ا').replace(/ى/g, 'ي').replace(/ة/g, 'ه')     /* alef / ya / ta marbuta */
      .replace(/[’'`´‘]/g, ' ').replace(/[^a-z0-9\u0600-\u06ff\s]/g, ' ').replace(/\s+/g, ' ').trim();
  }
  var SUF = /(issements|issement|ations|ation|ements|ement|ments|ment|euses|euse|eurs|eur|ances|ance|ences|ence|ions|ion|aient|ait|ant|ent|ees|ee|ing|ed|es|er|ez|ir|s|x|e)$/;
  function stem (w) {
    if (/[\u0600-\u06ff]/.test(w)) {                                      /* arabe : préfixes/suffixes courants */
      var a = w.replace(/^(وال|بال|كال|فال|لل|ال)/, '').replace(/(ات|ون|ين|ها|هم|ه)$/, '');
      return a.length >= 2 ? a : w;
    }
    if (w.length < 4 || /[^a-z0-9]/.test(w)) return w;
    var r = w.replace(SUF, '');
    return r.length >= 3 ? r : w;
  }
  var STOP_DEFAULT = ['le', 'la', 'les', 'l', 'un', 'une', 'des', 'du', 'de', 'd', 'et', 'ou', 'a', 'au', 'aux', 'en', 'je', 'j', 'tu',
    'il', 'elle', 'on', 'nous', 'vous', 'mon', 'ma', 'mes', 'ton', 'ta', 'tes', 'son', 'sa', 'ses', 'ce', 'cet', 'cette', 'ces', 'pour',
    'par', 'sur', 'dans', 'que', 'qui', 'quoi', 'est', 'sont', 'etre', 'suis', 'me', 'm', 'moi', 'te', 'se', 's', 'y', 'ne', 'n', 'pas',
    'plus', 'si', 'svp', 'stp', 'plait', 'peux', 'peut', 'veux', 'voudrais', 'souhaite', 'besoin',
    'faut', 'faire', 'fait', 'dois', 'doit', 'comment', 'quand', 'alors', 'donc', 'car', 'mais', 'avec', 'sans', 'entre', 'vers', 'chez'];
  var STOP = {}, SYNMAP = {}, PHR = [];

  function setStop (list) { STOP = {}; addStop(list || STOP_DEFAULT); }
  function addStop (list) { (list || []).forEach(function (w) { STOP[norm(w)] = 1; }); }
  setStop();

  function canon (t) { var s = stem(t); return SYNMAP[s] || s; }
  function tokenize (text) {
    var n = norm(text), i, out = [], parts;
    for (i = 0; i < PHR.length; i++) n = n.replace(PHR[i][0], PHR[i][1]);
    parts = n.split(' ');
    for (i = 0; i < parts.length; i++) {
      var t = parts[i];
      if (!t || STOP[t]) continue;
      if (t.length < 2 && !/[\u0600-\u06ff]/.test(t)) continue;
      out.push(canon(t));
    }
    return out;
  }
  function lev (a, b, max) {
    if (Math.abs(a.length - b.length) > max) return max + 1;
    var prev = [], cur, i, j, c, rowMin;
    for (j = 0; j <= b.length; j++) prev[j] = j;
    for (i = 1; i <= a.length; i++) {
      cur = [i]; rowMin = i;
      for (j = 1; j <= b.length; j++) {
        c = a.charCodeAt(i - 1) === b.charCodeAt(j - 1) ? 0 : 1;
        cur[j] = Math.min(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + c);
        if (cur[j] < rowMin) rowMin = cur[j];
      }
      if (rowMin > max) return max + 1;
      prev = cur;
    }
    return prev[b.length];
  }
  /* Les motifs sont normalisés comme le texte : accents FR, formes arabes. */
  function foldPattern (src) {
    return foldAccents(src).replace(/[\u064B-\u065F\u0670\u0640]/g, '').replace(/[أإآٱ]/g, 'ا').replace(/ى/g, 'ي').replace(/ة/g, 'ه');
  }
  function toRx (p) {
    try { return new RegExp(foldPattern(p instanceof RegExp ? p.source : String(p)), 'i'); }
    catch (e) { if (W.console) console.warn('[Companion] motif ignoré (regex invalide) :', p); return null; }
  }
  function compileList (list) { return (list || []).map(toRx).filter(Boolean); }

  /* ═════════════════════════════════════════════════════════════
   *  DICTIONNAIRE  (tout vient du JSON ; mini-secours ci-dessous)
   * ═════════════════════════════════════════════════════════════ */
  var KB = [], INTENTS = [];
  var ROUTES = {
    upload: { path: '/user/fileUploadTabView', cap: 'upload', label: 'Téléverser' },
    agenda: { path: '/user/agenda4all', cap: 'agenda', label: 'Agenda' },
    download: { path: '/user/downloadFiles', cap: 'files', label: 'Téléchargements' },
    password: { path: '/user/changeUserPassword', label: 'Mot de passe' },
    home: { path: '/index', label: 'Accueil' }
  };
  /* Liens de menu : les URL peuvent être réécrites (UploadFiles.ba…) ; on retrouve aussi par id / motifs alternatifs. */
  var ROUTE_ALT = {
    upload: ['[id$="linkUP3"]', 'a[href*="UploadFiles" i]'],
    download: ['[id$="linkDown"]', 'a[href*="DownloadFiles" i]'],
    agenda: ['a[href*="Agenda.ba" i]', 'a[href*="/agenda" i]']
  };
  var CHIPACT = { 'Fermer': 'close', 'Autre visite': 'tours' };
  var HINTS = {}, GREET = {}, CTXCHIPS = {}, DEFCHIPS = [], CARDS = {};
  var DICT = { loaded: false, version: null, url: null, overlay: null, diag: [], entries: 0 };

  var FALLBACK = {
    version: 'secours',
    kb: [
      { id: 'help_general', kw: ['aide', 'bonjour', 'salut', 'menu'], kx: ['^aide$', '^bonjour', '^salut', '^bonsoir'],
        r: "Bonjour ! Je suis l'assistant du <strong>Portail Banque d'Algérie</strong>. Le dictionnaire détaillé n'est pas chargé (voir la console : <code>PortailCompanion.diag()</code>), mais je peux encore vous guider avec les <strong>visites</strong> et ouvrir les pages." },
      { id: 'general_error', kw: ['erreur', 'bug', 'probleme'],
        r: 'En cas d\'erreur : rafraîchissez (F5), videz le cache, puis contactez <a href="mailto:{{email}}">{{email}}</a> avec une capture d\'écran.' },
      { id: 'profile_password', kw: ['password', 'profil'],
        r: 'Cliquez sur votre nom en haut à droite : le menu propose <strong>Changer mot de passe</strong> et <strong>Déconnexion</strong>.' }
    ],
    intents: []
  };

  function fill (html) {
    return String(html == null ? '' : html)
      .replace(/\{\{role\}\}/g, roleLabel()).replace(/\{\{user\}\}/g, esc(USER || ''))
      .replace(/\{\{email\}\}/g, SET.contactEmail).replace(/\{\{maxMo\}\}/g, SET.maxMo).replace(/\{\{formats\}\}/g, SET.formats)
      .replace(/\{\{miniHint\}\}/g, function () { return isMiniSidebar() ? T('miniHint') : ''; })
      .replace(/\{\{bankReq\}\}/g, function () { return agendaMode() === 'internal' ? T('bankReq') : '.'; })
      .replace(/\{\{ownBank\}\}/g, function () { return agendaMode() === 'internal' ? '' : T('ownBank'); })
      .replace(/\{\{readonlyNote\}\}/g, function () { return can('validate') ? '' : T('readonlyNote'); })
      .replace(/:ico-([a-zA-Z]+):/g, function (m, n) { return ICONS[n] ? ico(n, 'cp-ico-inline') : ''; });
  }
  function compileEntry (e) {
    e.kxc = compileList(e.kx || e.k);
    e.kwc = (e.kw || []).map(function (s) { var t = tokenize(s); return t.length ? t : null; }).filter(Boolean);
    return e;
  }
  function upsert (list, e) {
    for (var i = 0; i < list.length; i++) if (list[i].id === e.id) { list[i] = e; return; }
    list.push(e);
  }
  function union (a, b) { var seen = {}, out = []; (a || []).concat(b || []).forEach(function (x) { var k = String(x); if (!seen[k]) { seen[k] = 1; out.push(x); } }); return out; }
  function mergeObj (dst, src) { Object.keys(src || {}).forEach(function (k) { dst[k] = src[k]; }); }

  function rebuildLang (d, overlay) {
    if (d.stopwords) { if (overlay) addStop(d.stopwords); else setStop(d.stopwords); }
    if (d.synonyms) {
      Object.keys(d.synonyms).forEach(function (key) {
        var base = stem(norm(key));
        SYNMAP[base] = base;
        (d.synonyms[key] || []).forEach(function (v) {
          var nv = norm(v);
          if (nv && nv.indexOf(' ') === -1) SYNMAP[stem(nv)] = base;
        });
      });
    }
    if (d.phrases) {
      Object.keys(d.phrases).forEach(function (p) {
        var np = norm(p); if (!np) return;
        PHR.push([new RegExp('(^| )' + escRx(np) + '(?= |$)', 'g'), '$1' + norm(d.phrases[p])]);
      });
      PHR.sort(function (a, b) { return b[0].source.length - a[0].source.length; });
    }
  }
  function mergeEntry (e) {
    var old = null, i;
    for (i = 0; i < KB.length; i++) if (KB[i].id === e.id) old = KB[i];
    if (!old) { upsert(KB, compileEntry(e)); return; }
    var m = {}; mergeObj(m, old); mergeObj(m, e);
    m.kw = union(old.kw, e.kw); m.kx = union(old.kx || old.k, e.kx);
    m.c = (e.c !== undefined) ? e.c : old.c;
    upsert(KB, compileEntry(m));
  }
  function recompileAll () {
    KB.forEach(function (e) { e.kwc = (e.kw || []).map(function (x) { var t = tokenize(x); return t.length ? t : null; }).filter(Boolean); });
  }

  function applyDictionary (d, overlay) {
    if (!d || typeof d !== 'object') return false;
    rebuildLang(d, overlay);
    if (d.settings) {
      var s = d.settings;
      if (s.contactEmail) SET.contactEmail = s.contactEmail;
      if (s.limits) { if (s.limits.maxMo) SET.maxMo = s.limits.maxMo; if (s.limits.formats) SET.formats = s.limits.formats; }
      if (s.idle) mergeObj(SET.idle, s.idle);
      if (s.minScore) SET.minScore = s.minScore;
      if (s.autoOpen === false) SET.autoOpen = false;
      if (s.sparkles === false) SET.sparkles = false;
      if (typeof s.logo === 'string' && s.logo) SET.logo = s.logo;
      if (typeof s.logoFile === 'string' && s.logoFile) SET.logoFile = s.logoFile;
    }
    if (d.ui) mergeObj(I18N.ui, d.ui);
    if (d.msg) mergeObj(I18N.msg, d.msg);
    if (d.tours) Object.keys(d.tours).forEach(function (id) { I18N.tours[id] = I18N.tours[id] || {}; mergeObj(I18N.tours[id], d.tours[id]); });
    if (d.routes) mergeObj(ROUTES, d.routes);
    if (d.chipActions) mergeObj(CHIPACT, d.chipActions);
    if (d.pageHints) mergeObj(HINTS, d.pageHints);
    if (d.greetings) mergeObj(GREET, d.greetings);
    if (d.cards) mergeObj(CARDS, d.cards);
    if (d.skins) mergeObj(SKINS, d.skins);
    if (d.contextChips) mergeObj(CTXCHIPS, d.contextChips);
    if (d.defaultChips) DEFCHIPS = d.defaultChips;
    (d.kb || []).forEach(function (e) { if (e && e.id) { if (overlay) mergeEntry(e); else upsert(KB, compileEntry(e)); } });
    (d.intents || []).forEach(function (e) {
      if (!e || !e.id) return;
      var old = INTENTS.filter(function (x) { return x.id === e.id; })[0];
      if (old) { old.kx = union(old.kx, e.kx); old.kxc = compileList(old.kx); if (e['do']) old['do'] = e['do']; if (e.p != null) old.p = e.p; if (e.q != null) old.q = e.q; }
      else { e.kxc = compileList(e.kx); INTENTS.push(e); }
    });
    DICT.entries = KB.length;
    return true;
  }

  /* ── localisation des JSON ── */
  function kbUrls () {
    var urls = [], seen = {};
    function add (u) { if (u && !seen[u]) { seen[u] = 1; urls.push(u); } }
    var meta = qs('meta[name="cp-kb-url"]');
    if (meta) add(meta.getAttribute('content'));
    if (W.CP_KB_URL) add(W.CP_KB_URL);
    qsa('script[src]').forEach(function (s) {          /* dérivé de NOTRE <script> : on garde le suffixe JSF (.xhtml, ?ln=…) */
      var src = s.getAttribute('src') || '';
      if (/companion(\.min)?\.js/.test(src)) {
        add(s.src.replace(/companion(\.min)?\.js/, 'companion-data.json'));
        add(s.src.replace(/companion(\.min)?\.js(\.[a-z]+)?/, 'companion-data.json'));
      }
    });
    add(CTX + '/javax.faces.resource/js/companion-data.json.xhtml');
    add(CTX + '/javax.faces.resource/companion-data.json.xhtml?ln=js');
    add(CTX + '/javax.faces.resource/js/companion-data.json.jsf');
    add(CTX + '/javax.faces.resource/js/companion-data.json');
    add(CTX + '/resources/js/companion-data.json');
    add(CTX + '/js/companion-data.json');
    return urls;
  }
  function fetchText (url, cb) {
    var done = false;
    function end (st, tx) { if (!done) { done = true; cb(st, tx); } }
    try {
      var x = new XMLHttpRequest();
      x.open('GET', url, true); x.timeout = 7000;
      x.onreadystatechange = function () { if (x.readyState === 4) end(x.status, x.responseText || ''); };
      x.ontimeout = function () { end(0, ''); }; x.onerror = function () { end(0, ''); };
      x.send();
    } catch (e) { end(0, ''); }
  }
  function parseDict (txt) {
    txt = String(txt || '').replace(/^\uFEFF/, '').trim();
    if (!txt) throw new Error('réponse vide');
    if (txt.charAt(0) !== '{') throw new Error("ce n'est pas du JSON (page HTML ? 404 ou redirection login)");
    var d = JSON.parse(txt);
    if (!d || (!d.kb && !d.intents && !d.ui)) throw new Error('JSON sans clé « kb »');
    return d;
  }

  var _dictWaiters = [], _dictFinished = false;
  function dictFinished (ok) {
    _dictFinished = true; recompileAll();
    if (!ok && W.console) {
      console.warn('[Companion] Dictionnaire companion-data.json introuvable → mode secours.\n' +
        'Solution : placer les fichiers à côté de companion.js (resources/js/) ou ajouter dans le template :\n' +
        '<meta name="cp-kb-url" content="#' + '{resource[\'js/companion-data.json\']}"/>\nEssais :', DICT.diag);
    }
    var w = _dictWaiters; _dictWaiters = [];
    w.forEach(function (f) { try { f(ok); } catch (e) { /* noop */ } });
  }
  function whenDict (cb, maxMs) {
    if (_dictFinished) { cb(DICT.loaded); return; }
    var fired = false;
    function once (ok) { if (!fired) { fired = true; cb(ok); } }
    _dictWaiters.push(once);
    setTimeout(function () { once(DICT.loaded); }, maxMs || 3500);
  }
  function loadOverlay (baseUrl) {
    var u = baseUrl.replace('companion-data.json', 'companion-data.' + LANG + '.json');
    if (u === baseUrl) { dictFinished(true); return; }
    fetchText(u, function (st, tx) {
      if (st >= 200 && st < 300) {
        try { applyDictionary(parseDict(tx), true); DICT.overlay = u; }
        catch (e) { DICT.diag.push({ url: u, status: st, error: String(e.message || e) }); }
      } else { DICT.diag.push({ url: u, status: st, error: 'HTTP ' + st + ' (langue ' + LANG + ' : le français sera utilisé)' }); }
      if (W.console && console.info) console.info('[Companion] langue ' + LANG + ' : ' + (DICT.overlay ? 'chargée ← ' + u : 'surcouche absente → français'));
      dictFinished(true);
    });
  }
  function loadDictionary () {
    var inl = qs('#cp-kb-inline');
    if (inl) {
      try { applyDictionary(parseDict(inl.textContent)); DICT.loaded = true; DICT.url = '(inline)'; dictFinished(true); return; }
      catch (e) { DICT.diag.push({ url: '(inline)', error: String(e.message || e) }); }
    }
    var urls = kbUrls(), i = 0;
    (function next () {
      if (i >= urls.length) { applyDictionary(FALLBACK); dictFinished(false); return; }
      var u = urls[i++];
      fetchText(u, function (st, tx) {
        if (st < 200 || st >= 300) { DICT.diag.push({ url: u, status: st, error: 'HTTP ' + st }); next(); return; }
        try {
          var d = parseDict(tx);
          applyDictionary(d);
          DICT.loaded = true; DICT.url = u; DICT.version = d.version || null;
          if (W.console && console.info) console.info('[Companion] Dictionnaire chargé v' + (d.version || '?') + ' — ' + KB.length + ' entrées ← ' + u);
          if (LANG !== 'fr') loadOverlay(u); else dictFinished(true);
        } catch (e) { DICT.diag.push({ url: u, status: st, error: String(e.message || e) }); next(); }
      });
    })();
  }

  /* ═════════════════════════════════════════════════════════════
   *  RECHERCHE DE RÉPONSE
   * ═════════════════════════════════════════════════════════════ */
  function scoreEntry (e, lo, qt, qset) {
    var s = 0, i, j, k, m, kmax = 0, ksum = 0;
    for (i = 0; i < (e.kxc || []).length; i++) {                 /* meilleur motif plein tarif, les autres à 30 % */
      m = lo.match(e.kxc[i]);
      if (m && m[0]) { var kl = m[0].length + 3; ksum += kl; if (kl > kmax) kmax = kl; }
    }
    s += kmax + 0.3 * (ksum - kmax);
    for (i = 0; i < (e.kwc || []).length; i++) {
      var ph = e.kwc[i], all = true, sum = 0;
      for (j = 0; j < ph.length; j++) {
        var t = ph[j];
        if (qset[t]) { sum += t.length; continue; }
        var hit = false;
        if (t.length >= 5) { for (k = 0; k < qt.length; k++) { if (qt[k].length >= 5 && lev(t, qt[k], 1) <= 1) { hit = true; break; } } }
        if (hit) { sum += t.length * 0.6; continue; }
        all = false; break;
      }
      if (all) s += sum * 2 + (ph.length > 1 ? 3 : 0);
    }
    if (s > 0) { s *= (e.w || 1); if (e.pages && e.pages.indexOf(PAGE) > -1) s *= 1.25; }
    return s;
  }
  function entryAllowed (e) {
    if (!e.rolesRequired || !e.rolesRequired.length) return true;
    return e.rolesRequired.some(function (r) { return ROLES[r]; });
  }
  function isQuestion (lo) {
    return /^(comment|pourquoi|qu est|quel|quelle|quels|quelles|c est quoi|que signifie|signification|explique|expliquer|expliquez|a quoi|est ce|qui peut|puis je|peut on|peux tu|dis moi|how|what|why|can i|could i|كيف|لماذا|ماذا|هل|ما هي|ما هو)/.test(lo);
  }
  function rankKB (text) {
    var lo = norm(text), qt = tokenize(text), qset = {}, ranked = [], i;
    qt.forEach(function (t) { qset[t] = 1; });
    for (i = 0; i < KB.length; i++) {
      if (!entryAllowed(KB[i])) continue;
      var s = scoreEntry(KB[i], lo, qt, qset);
      if (s > 0) ranked.push({ e: KB[i], s: s });
    }
    ranked.sort(function (a, b) { return b.s - a.s; });
    return ranked;
  }
  /* journal des questions sans réponse : sert à enrichir le dictionnaire (PortailCompanion.unanswered()) */
  function logUnanswered (text, kind) {
    try {
      var a = JSON.parse(lsGet('cp_unanswered') || '[]');
      a.push({ q: String(text).slice(0, 160), k: kind, l: LANG, p: PAGE, r: roleGroup(), t: Date.now() });
      if (a.length > 100) a = a.slice(-100);
      lsSet('cp_unanswered', JSON.stringify(a));
    } catch (e) { /* noop */ }
  }
  function findAnswer (text) {
    var lo = norm(text);
    if (!lo) return { type: 'fallback' };
    if (/^(merci( beaucoup| bien)?|ok( merci)?|okay|d accord|dac|super|parfait|top|genial|bravo|cool|nickel|thanks|thank you|thx|great|perfect|choukran|shukran|شكرا|شكرا جزيلا|حسنا)$/.test(lo)) return { type: 'thanks' };
    if (/^(fermer|ferme|fermer l assistant|close|اغلاق|اغلق)$/.test(lo)) return { type: 'close' };

    var qm = isQuestion(lo), bi = null, bs = 0, i, j, m, sc;
    for (i = 0; i < INTENTS.length; i++) {
      var it = INTENTS[i];
      if (qm && !it.q) continue;
      for (j = 0; j < it.kxc.length; j++) {
        m = lo.match(it.kxc[j]);
        if (m && m[0]) { sc = m[0].length + (it.p || 0); if (sc > bs) { bs = sc; bi = it; } }
      }
    }
    if (bi) return { type: 'intent', intent: bi };

    var ranked = rankKB(text);
    if (ranked.length && ranked[0].s >= SET.minScore) return { type: 'kb', entry: ranked[0].e, alt: ranked.slice(1, 3) };
    if (ranked.length) return { type: 'suggest', list: ranked.slice(0, 3).map(function (r) { return r.e; }) };
    return { type: 'fallback' };
  }

  /* ═════════════════════════════════════════════════════════════
   *  ÉTAT & MESSAGES
   * ═════════════════════════════════════════════════════════════ */
  var UI = {};
  var STATE = { winOpen: false, tourActive: false, tourId: null, stepIndex: 0, steps: [], dir: 1, openedDialog: false };
  var DEMO = { active: false, id: null, timer: null, gi: 0 };
  var RESUMED = false;

  function scrollMsgs () { setTimeout(function () { if (UI.msgs) UI.msgs.scrollTop = UI.msgs.scrollHeight; }, 60); }
  /* une action « go:<page> » vers la page où l'on se trouve déjà n'est jamais proposée */
  function redundantAction (label, act) {
    var d = act || (label != null ? CHIPACT[label] : '') || '';
    if (/^go:/.test(d)) { var k = d.slice(3); return !!(ROUTES[k] && isOnRoute(k)); }
    return false;
  }
  function makeChips (chips) {
    var wrap = mk('div', 'cp-chips'), n = 0;
    chips.forEach(function (c) {
      var label = typeof c === 'string' ? c : c.t, act = typeof c === 'string' ? null : c['do'];
      if (redundantAction(label, act)) return;
      var b = mk('button', 'cp-chip'); b.type = 'button'; b.textContent = label;
      b.addEventListener('click', function () { handleChip(label, act); });
      wrap.appendChild(b); n++;
    });
    return n ? wrap : null;
  }
  function addBotMessage (html, chips) {
    if (!UI.msgs) return;
    var typing = mk('div', 'cp-typing', '<span></span><span></span><span></span>');
    UI.msgs.appendChild(typing); scrollMsgs();
    setTimeout(function () {
      if (typing.parentNode) typing.parentNode.removeChild(typing);
      if (html) UI.msgs.appendChild(mk('div', 'cp-msg bot', fill(html)));
      if (chips && chips.length) { var cw = makeChips(chips); if (cw) UI.msgs.appendChild(cw); }
      scrollMsgs();
    }, 520);
  }
  function addUserMessage (text) {
    if (!UI.msgs) return;
    var m = mk('div', 'cp-msg user'); m.textContent = text; UI.msgs.appendChild(m); scrollMsgs();
  }
  function say (html, chips) { addBotMessage(html, chips === undefined ? ctxChips() : chips); }

  /* ═════════════════════════════════════════════════════════════
   *  PUCES selon page + rôle
   * ═════════════════════════════════════════════════════════════ */
  function ctxKey () {
    if (PAGE === 'fileuploadtabview') return 'upload';
    if (PAGE === 'agenda4all') return 'agenda:' + agendaMode();
    if (PAGE === 'downloadfiles') return 'download';
    if (PAGE === 'welcome') return 'welcome';
    return 'default:' + roleGroup();
  }
  function ctxChips () {
    var set = CTXCHIPS[ctxKey()] || CTXCHIPS['default'] || null;
    if (!(set && set.length)) return defaultChips();
    return set.map(function (c) {
      if (typeof c === 'string') return c;
      var cap = c.cap, neg = cap && cap.charAt(0) === '!', ok = !cap || (neg ? !can(cap.slice(1)) : can(cap));
      return ok ? c.t : null;
    }).filter(Boolean);
  }
  function defaultChips () {
    var out = [];
    if (DEFCHIPS.length) {
      DEFCHIPS.forEach(function (c) {
        var t = typeof c === 'string' ? c : c.t, cap = typeof c === 'string' ? null : c.cap;
        if (!cap || can(cap)) out.push(t);
      });
      return out;
    }
    out.push(U('chipHelp'));
    return out;
  }

  /* ═════════════════════════════════════════════════════════════
   *  NAVIGATION (liens de menu robustes, URL réécrites, anti-boucle)
   * ═════════════════════════════════════════════════════════════ */
  function routeSeg (r) { return r.path.split('/').pop().toLowerCase().replace(/\.(xhtml|ba)$/, ''); }
  function routeSelectors (key) {
    var r = ROUTES[key], out = (ROUTE_ALT[key] || []).concat((r && r.alt) || []);
    if (r) { var seg = r.path.split('/').pop().replace(/\.(xhtml|ba)$/, ''); out.push('a[href*="' + seg + '" i]'); }
    return out;
  }
  /* lien du menu latéral pour une route (en priorité dans la barre latérale) */
  function routeLink (key) {
    var sels = routeSelectors(key), i, a;
    for (i = 0; i < sels.length; i++) {
      a = qs('.sidebar-menu ' + sels[i]) || qs('.main-sidebar ' + sels[i]) || qs(sels[i]);
      if (a) return a.tagName === 'A' ? a : (a.closest ? (a.closest('a') || qs('a', a) || a) : a);
    }
    return null;
  }
  function routeUrl (key) {
    var r = ROUTES[key], a = routeLink(key), h = a && a.getAttribute ? a.getAttribute('href') : '';
    if (a && a.href && h && h !== '#' && h.indexOf('javascript') !== 0) return a.href;
    return CTX + r.path.replace(/\.xhtml$/, '') + '.xhtml';
  }
  function rl (key) { return routeLabel(key, ROUTES[key]); }
  function deny (r) { say(r && r.cap === 'upload' ? T('denyUpload') : T('denyGeneric')); }
  function guardStop () { ssSet(KEYS.pendAct, ''); ssSet(KEYS.pendTour, ''); say(T('loopGuard')); }
  function isOnRoute (key) { return PAGE === routeSeg(ROUTES[key]); }

  function goRoute (key) {
    var r = ROUTES[key];
    if (!r) { say(T('unknownPage')); return; }
    if (r.cap && !can(r.cap)) { deny(r); return; }
    if (isOnRoute(key)) { say(T('alreadyHere', { label: rl(key) })); return; }
    if (!navGuard()) { guardStop(); return; }
    addBotMessage(T('goingTo', { label: rl(key) }), []);
    setTimeout(function () { W.location.href = routeUrl(key); }, 750);
  }
  /* true si on est déjà sur la page ; sinon planifie l'action puis navigue (une seule fois) */
  function needPage (key, fn, text) {
    var r = ROUTES[key];
    if (RESUMED || isOnRoute(key)) return true;
    if (r.cap && !can(r.cap)) { deny(r); return false; }
    if (!navGuard()) { guardStop(); return false; }
    ssSet(KEYS.pendAct, JSON.stringify({ fn: fn, text: text || '' }));
    addBotMessage(T('needPage', { label: rl(key) }), []);
    setTimeout(function () { W.location.href = routeUrl(key); }, 850);
    return false;
  }
  function resumePendingAct () {
    var raw = ssGet(KEYS.pendAct);
    if (!raw) return;
    ssSet(KEYS.pendAct, '');
    var p; try { p = JSON.parse(raw); } catch (e) { return; }
    if (!p || !ACT[p.fn]) return;
    setTimeout(function () {
      openWindow(); RESUMED = true;
      try { ACT[p.fn](p.text || '', true); } finally { setTimeout(function () { RESUMED = false; }, 4000); }
    }, 1300);
  }

  /* ═════════════════════════════════════════════════════════════
   *  ENTITÉS (banque, année, mois, couleur, terme)  FR · EN · AR
   * ═════════════════════════════════════════════════════════════ */
  var MONTHS = [['janv', 'janvier', 'jan', 'january', 'جانفي', 'يناير'], ['fev', 'fevr', 'fevrier', 'feb', 'february', 'فيفري', 'فبراير'],
    ['mars', 'mar', 'march', 'مارس'], ['avr', 'avril', 'apr', 'april', 'أفريل', 'افريل', 'ابريل'], ['mai', 'may', 'ماي', 'مايو'],
    ['juin', 'jun', 'june', 'جوان', 'يونيو'], ['juil', 'juillet', 'jul', 'july', 'جويلية', 'يوليو'], ['aout', 'aug', 'august', 'أوت', 'اوت', 'اغسطس'],
    ['sept', 'septembre', 'sep', 'september', 'سبتمبر'], ['oct', 'octobre', 'october', 'أكتوبر', 'اكتوبر'], ['nov', 'novembre', 'november', 'نوفمبر'],
    ['dec', 'decembre', 'december', 'ديسمبر']].map(function (a) { return a.map(norm); });
  var GENERIC = {};
  ('ouvr ouvrir ouvre aller va affich afficher montr montrer select selectionn chois choisi cherch chercher recherch rechercher trouv trouver ' +
   'banqu organism rapport fichier secteur onglet categor annee mois code nom libelle filtr filtrer mett mettre voir svp plait ' +
   'liste lister toutes tous tout lance lancer donne donner veux voudrais cliqu cliquer clique sur dans pour moi la le les l un une du des de d ' +
   'agenda calendrier depot depos pastill couleur theme ' +
   'open show search find select choose go bank report file sector year month code name filter display view list the my please ' +
   'افتح اعرض ابحث بحث بنك تقرير ملف قطاع سنه شهر رمز اسم اختر اذهب جد اوجد قائمه').split(' ').forEach(function (w) { var n = norm(w); GENERIC[n] = 1; GENERIC[stem(n)] = 1; });

  function monthOf (lo) {
    var parts = lo.split(' '), i, m;
    for (i = 0; i < parts.length; i++) for (m = 0; m < 12; m++) if (MONTHS[m].indexOf(parts[i]) > -1) return m + 1;
    return 0;
  }
  function colorOf (lo) {
    if (/\b(rouge|rouges|red|rejet\w*|refus\w*|rejected)\b|احمر|حمراء|مرفوض/.test(lo)) return 'red';
    if (/\b(vert|verts|verte|vertes|green|trait\w*|valid\w*|accept\w*|processed)\b|اخضر|خضراء|معالج/.test(lo)) return 'green';
    if (/\b(bleu|bleus|bleue|blue|attente|televers\w*|uploaded)\b|ازرق|زرقاء/.test(lo)) return 'blue';
    return '';
  }
  function yearOf (lo) { var m = lo.match(/\b(19|20)\d\d\b/); return m ? m[0] : ''; }
  function keywords (text) {
    return String(text || '').split(/\s+/).map(function (w) { return { raw: w.replace(/^[\s"'«»(]+|[\s"'«»),.;:!?؟،]+$/g, ''), n: norm(w) }; })
      .filter(function (o) { return o.n && !STOP[o.n] && !GENERIC[o.n] && !GENERIC[stem(o.n)] && o.n.length > 1 && !/^(19|20)\d\d$/.test(o.n) && !monthOf(o.n); });
  }
  function searchTerm (text) { return keywords(text).map(function (o) { return o.raw; }).join(' ').trim(); }
  function bestMatch (items, text, namesOf) {
    var kw = keywords(text).map(function (o) { return o.n; }), best = null, bs = 0;
    if (!kw.length) return null;
    items.forEach(function (it) {
      var hay = ' ' + namesOf(it).map(norm).join(' ') + ' ', sc = 0;
      kw.forEach(function (k) { if (hay.indexOf(k) > -1) sc += k.length; });
      if (sc > bs) { bs = sc; best = it; }
    });
    return bs >= 2 ? best : null;
  }
  function flash (el) {
    if (!el) return;
    try { el.scrollIntoView({ block: 'center', behavior: reduced() ? 'auto' : 'smooth' }); } catch (e) { /* noop */ }
    el.classList.add('cp-flash');
    setTimeout(function () { el.classList.remove('cp-flash'); }, 3200);
  }
  function clickEl (el) { if (el && el.click) { el.click(); return true; } return false; }
  function schedCal () { try { return W.PF && W.PF('myschedule') && W.PF('myschedule').calendar; } catch (e) { return null; } }
  function idxRows () {
    return qsa('.fu-idx').map(function (n) { return { tab: +n.getAttribute('data-tab'), name: txt(qs('.x-name', n)), code: txt(qs('.x-code', n)), nat: txt(qs('.x-nat', n)) }; });
  }
  function sectorsOf (rows) {
    var seen = {}, out = [];
    rows.forEach(function (r) { if (!seen[r.tab]) { seen[r.tab] = 1; out.push({ tab: r.tab, name: r.nat }); } });
    return out;
  }
  function selectTab (idx) {
    try { W.PF('tabNat').select(idx); } catch (e) { clickEl(qs('#tabViewId .ui-tabs-nav li:nth-child(' + (idx + 1) + ') a')); }
  }

  /* ═════════════════════════════════════════════════════════════
   *  ACTIONS (exécutées pour l'utilisateur)
   * ═════════════════════════════════════════════════════════════ */
  var ACT = {
    mail: function () {
      if (W.BAMail && W.BAMail.open) { W.BAMail.open(); say(T('mailOpen')); }
      else if (clickEl(qs('.sh-mail'))) say(T('mailOpen'));
      else say(T('mailNA'));
    },
    chat: function () { if (clickEl(qs('.sh-chat'))) say(T('chatOpen')); else say(T('chatNA')); },
    profil: function () { if (clickEl(qs('.sh-user-btn, li.user-menu > a'))) say(T('profilOpen')); else say(T('profilNA')); },
    theme: function () { if (clickEl(qs('.skin-switcher-btn'))) say(T('themeOpen')); else say(T('themeNA')); },
    setTheme: function (text) {
      var items = qsa('.sw-item');
      if (!items.length) { say(T('themeNA')); return; }
      var lo = norm(text), best = null, bs = 0;
      items.forEach(function (it) {
        var nm = norm(txt(qs('.sw-item-name', it) || it)), sc = 0;
        if (nm && lo.indexOf(nm) > -1) sc += 8;
        nm.split(' ').forEach(function (t) { if (t.length > 2 && lo.indexOf(t) > -1) sc += t.length; });
        if (sc > bs) { bs = sc; best = it; }
      });
      if (best && bs >= 3) { var label = txt(qs('.sw-item-name', best) || best); best.click(); say(T('themeApplied', { name: esc(label) })); }
      else say(T('themeAsk'), items.map(function (it) { var n = txt(qs('.sw-item-name', it) || it); return { t: n, 'do': 'act:setTheme:' + n }; }));
    },
    logout: function () {
      lsSet(KEYS.welcomeTs, ''); ssSet(KEYS.seen, '');
      addBotMessage(T('logoutBye'), []);
      setTimeout(function () { var a = qs('a[href*="logout"]'); W.location.href = a && a.href ? a.href : CTX + '/logout'; }, 700);
    },
    top: function () { W.scrollTo({ top: 0, behavior: reduced() ? 'auto' : 'smooth' }); say(T('topDone')); },
    search: function (text) {
      if (PAGE === 'fileuploadtabview') return ACT.uploadSearch(text);
      if (PAGE === 'agenda4all') return ACT.agendaSearch(text);
      return can('upload') ? ACT.uploadSearch(text) : ACT.agendaSearch(text);
    },
    report: function (text) {
      if (PAGE === 'agenda4all' || !can('upload')) return ACT.agendaSearch(text);
      return ACT.uploadReport(text);
    },

    /* ── page Téléversement ── */
    uploadSearch: function (text) {
      if (!needPage('upload', 'uploadSearch', text)) return;
      var inp = qs('#fuSearchInput'), term = searchTerm(text);
      if (!inp) { say(T('upNoField')); return; }
      flash(qs('#fuSearch')); inp.focus();
      if (term) { setInput(inp, term); say(T('upSearching', { term: esc(term) })); } else say(T('upCursor'));
    },
    uploadSector: function (text) {
      if (!needPage('upload', 'uploadSector', text)) return;
      var secs = sectorsOf(idxRows()), pick = bestMatch(secs, text, function (s) { return [s.name]; });
      if (!pick) { say(T('upSecAsk'), secs.slice(0, 8).map(function (s) { return { t: s.name, 'do': 'act:uploadSector:' + s.name }; })); return; }
      selectTab(pick.tab);
      setTimeout(function () { flash(qs('.fu-reports-head') || qs('#tabViewId .ui-tabs-panels')); }, 900);
      say(T('upSecOpen', { name: esc(pick.name) }));
    },
    uploadReport: function (text) {
      if (!needPage('upload', 'uploadReport', text)) return;
      var pick = bestMatch(idxRows(), text, function (r) { return [r.name, r.code]; });
      if (!pick) { ACT.uploadSearch(text); return; }
      selectTab(pick.tab);
      var tries = 0, want = norm(pick.name);
      (function poll () {
        var item = qsa('#tabViewId .ui-selectlistbox-item').filter(function (li) { return norm(li.textContent).indexOf(want) > -1; })[0];
        if (item) { flash(item); say(T('upRepFound', { name: esc(pick.name), sector: esc(pick.nat) })); }
        else if (++tries < 10) setTimeout(poll, 400);
        else say(T('upRepSecOpen', { name: esc(pick.name), sector: esc(pick.nat) }));
      })();
    },
    /* « je ne me souviens plus des rapports de ce secteur » → énumération textuelle */
    uploadList: function (text) {
      if (!needPage('upload', 'uploadList', text)) return;
      var rows = idxRows();
      if (!rows.length) { say(T('upListNone')); return; }
      var secs = sectorsOf(rows), pick = bestMatch(secs, text, function (s) { return [s.name]; });
      if (!pick) { say(T('upSecAsk'), secs.slice(0, 8).map(function (s) { return { t: s.name, 'do': 'act:uploadList:' + s.name }; })); return; }
      var list = rows.filter(function (r) { return r.tab === pick.tab; }), max = 14;
      var html = T('upListHead', { sector: esc(pick.name), n: list.length }) + '<ul class="cp-list">' +
        list.slice(0, max).map(function (r) { return '<li><strong>' + esc(r.name) + '</strong>' + (r.code ? ' <small>(' + esc(r.code) + ')</small>' : '') + '</li>'; }).join('') + '</ul>' +
        (list.length > max ? T('upListMore', { n: list.length - max }) : '') + T('upListTip');
      say(html, [{ t: T('chipOpenSector'), 'do': 'act:uploadSector:' + pick.name }, ctxChips()[0]].filter(Boolean));
    },

    /* ── page Agenda ── */
    agendaBank: function (text) {
      if (!needPage('agenda', 'agendaBank', text)) return;
      if (agendaMode() !== 'internal') { say(T('agNotInternal')); return; }
      var cards = qsa('.ba-org-card');
      var pick = bestMatch(cards, text, function (c) { return [c.getAttribute('data-name') || '', c.getAttribute('data-code') || '']; });
      if (!pick) {
        var inp = qs('.ba-orgs-search input'), term = searchTerm(text);
        if (inp && term) { setInput(inp, term); flash(qs('.ba-orgs')); say(T('agFiltered', { term: esc(term) })); }
        else { flash(qs('.ba-orgs')); say(T('agPickHint')); }
        return;
      }
      pick.click(); flash(pick);
      say(T('agBankDone', { name: esc(pick.getAttribute('data-name') || '') }));
    },
    agendaYear: function (text) {
      if (!needPage('agenda', 'agendaYear', text)) return;
      var y = yearOf(norm(text)), m = monthOf(norm(text));
      if (!y && !m) { say(T('agYearAsk'), qsa('.ba-y').map(function (b) { var v = b.getAttribute('data-year'); return { t: v, 'do': 'act:agendaYear:' + v }; })); return; }
      if (agendaMode() === 'internal' && !qs('.ba-org-card.is-active')) { flash(qs('.ba-orgs')); say(T('agNeedBank')); return; }
      if (y) {
        var b = qs('.ba-y[data-year="' + y + '"]');
        if (b) b.click(); else { var cal = schedCal(); if (cal) cal.gotoDate(new Date(+y, m ? m - 1 : 0, 1)); }
      }
      if (m) setTimeout(function () { ACT.agendaMonth(text, true); }, y ? 450 : 0);
      else say(T('agYearDone', { year: y }));
    },
    agendaMonth: function (text, inner) {
      if (!inner && !needPage('agenda', 'agendaMonth', text)) return;
      var lo = norm(text), m = monthOf(lo);
      if (!m) { say(T('agMonthAsk'), monthNames().map(function (n) { return { t: n, 'do': 'act:agendaMonth:' + n }; })); return; }
      if (!inner && agendaMode() === 'internal' && !qs('.ba-org-card.is-active')) { flash(qs('.ba-orgs')); say(T('agNeedBank')); return; }
      var hit = qsa('.ba-months *').filter(function (n) {
        var dm = n.getAttribute && (n.getAttribute('data-m') || n.getAttribute('data-month'));
        if (dm && +dm === m) return true;
        var t = norm(n.textContent || '');
        return n.children.length === 0 && t && MONTHS[m - 1].some(function (a) { return a.length >= 3 && t.indexOf(a.slice(0, 3)) === 0; });
      })[0];
      if (hit) hit.click();
      else {
        var y = yearOf(lo) || txt(qs('.ba-y.is-active, .ba-y.is-on')) || new Date().getFullYear(), cal = schedCal();
        if (cal) cal.gotoDate(new Date(+y, m - 1, 1));
      }
      say(T('agMonthDone', { month: monthNames()[m - 1] }));
    },
    agendaSearch: function (text) {
      if (!needPage('agenda', 'agendaSearch', text)) return;
      if (agendaMode() === 'internal' && !qs('.ba-org-card.is-active')) { flash(qs('.ba-orgs')); say(T('agNeedBank')); return; }
      var inp = qs('.ba-s input'), term = searchTerm(text);
      if (!inp) { say(T('agSearchNA')); return; }
      flash(qs('.ba-bar')); inp.focus();
      if (term) { setInput(inp, term); say(T('agSearching', { term: esc(term) })); } else say(T('agSearchCursor'));
    },
    agendaFilter: function (text) {
      if (!needPage('agenda', 'agendaFilter', text)) return;
      var lo = norm(text);
      if (/(tout|toutes|tous|reinit|annul|enlev|supprim|show all|reset|clear|عرض الكل|الغاء)/.test(lo) && !colorOf(lo)) { clickEl(qs('.ba-lg-all')); say(T('agAllShown')); return; }
      var c = colorOf(lo);
      if (!c) { say(T('agColorAsk'), [{ t: T('chip.blue'), 'do': 'act:agendaFilter:bleu' }, { t: T('chip.green'), 'do': 'act:agendaFilter:vert' }, { t: T('chip.red'), 'do': 'act:agendaFilter:rouge' }, { t: T('chip.all'), 'do': 'act:agendaFilter:tout' }]); return; }
      ['blue', 'green', 'red'].forEach(function (k) {
        var b = qs('.ba-lg-' + k); if (!b) return;
        if (b.classList.contains('is-on') !== (k === c)) b.click();
      });
      flash(qs('.ba-legend'));
      say(T('agOnly', { label: T('agColor.' + c) }) + (c === 'red' ? T('agRedNote') : ''));
    },
    agendaNav: function (text) {
      if (!needPage('agenda', 'agendaNav', text)) return;
      var cal = schedCal(), lo = norm(text);
      if (!cal) { say(T('calNotReady')); return; }
      if (/(suivant|prochain|next|apres|التالي|القادم)/.test(lo)) { cal.next(); say(T('calNext')); }
      else if (/(precedent|avant|prev|dernier|السابق)/.test(lo)) { cal.prev(); say(T('calPrev')); }
      else { cal.today(); say(T('calToday')); }
    }
  };

  /* ═════════════════════════════════════════════════════════════
   *  EXÉCUTEUR « do »  (go: act: tour: demo: kb: ask: say:)
   * ═════════════════════════════════════════════════════════════ */
  function runDo (str, text) {
    if (!str) return;
    var p = str.split(':'), kind = p[0], arg = p.slice(1).join(':');
    switch (kind) {
      case 'go': goRoute(arg); break;
      case 'tour': startTour(arg); break;
      case 'tours': addBotMessage(T('whichTour'), availableTourChips()); break;
      case 'demo': startDemo(arg === 'auto' ? autoDemoId() : arg); break;
      case 'close': closeWindow(); break;
      case 'kb':
        var e = KB.filter(function (k) { return k.id === arg; })[0];
        if (e && !entryAllowed(e)) {                       /* rôle sans droit : on explique au lieu de montrer une procédure inutilisable */
          e = e.id === 'file_validation' ? KB.filter(function (k) { return k.id === 'internal_readonly'; })[0] : null;
          if (!e) { say(T('denyGeneric')); break; }
        }
        if (e) showEntry(e);
        break;
      case 'ask': handleQuery(arg, true); break;
      case 'say': say(arg); break;
      case 'act':
        var i = arg.indexOf(':'), fn = i > -1 ? arg.slice(0, i) : arg, a = i > -1 ? arg.slice(i + 1) : '';
        if (ACT[fn]) ACT[fn](a || text || ''); else say(T('unknownAction'));
        break;
      default: handleQuery(str, true);
    }
  }
  function autoDemoId () { return PAGE === 'fileuploadtabview' ? 'upload' : (PAGE === 'agenda4all' || !can('upload') ? 'history' : 'upload'); }

  function handleChip (label, act) {
    addUserMessage(label);
    var d = act || CHIPACT[label];
    if (d === 'say:') { say(T('thanksShort')); return; }
    if (d && /^say:Avec plaisir/.test(d)) { say(T('thanksShort')); return; }
    if (d) { runDo(d, label); return; }
    handleQuery(label, true);
  }
  function showEntry (e) {
    if (e.a === 'dynamic') { addBotMessage(buildRoleSummary(), e.c || ctxChips()); return; }
    if (e.a === 'nav' || e.a === 'navigate') { runDo(e['do'] || ('go:' + (e.route || 'home'))); return; }
    if (e.a === 'demo') { addBotMessage(e.r || '', []); setTimeout(function () { startDemo(e.d === 'auto' || !e.d ? autoDemoId() : e.d); }, 700); return; }
    addBotMessage(e.r || '', (e.c && e.c.length) ? e.c : ctxChips());
  }
  function buildRoleSummary () {
    var L = [T('rsHead') + '<ul class="cp-list">'];
    if (can('upload')) L.push('<li>' + T('rsUpload') + '</li>');
    if (can('files')) L.push('<li>' + T('rsCanevas') + '</li>');
    if (can('agenda')) L.push('<li>' + (can('internal') ? T('rsAgendaInt') : T('rsAgendaUp')) + '</li>');
    if (can('validate')) L.push('<li>' + T('rsValidate') + '</li>');
    if (can('admin')) L.push('<li>' + T('rsAdmin') + '</li>');
    if (can('bp')) L.push('<li>' + T('rsBp') + '</li>');
    L.push('<li>' + T('rsCommon') + '</li></ul>', T('rsRights'));
    return L.join('');
  }

  /* ═════════════════════════════════════════════════════════════
   *  TRAITEMENT D'UNE QUESTION
   * ═════════════════════════════════════════════════════════════ */
  function handleQuery (text, silent) {
    if (!text || !String(text).trim()) return;
    if (!silent) addUserMessage(text);
    var res = findAnswer(text);
    switch (res.type) {
      case 'thanks': addBotMessage(T('thanks'), ctxChips()); break;
      case 'close': closeWindow(); break;
      case 'intent': runDo(res.intent['do'], text); break;
      case 'kb': showEntry(res.entry); break;
      case 'suggest':
        logUnanswered(text, 'suggest');
        addBotMessage(T('suggestHead'), res.list.map(function (e) { return { t: e.t || e.id, 'do': 'kb:' + e.id }; }).concat([U('chipHelp')]));
        break;
      default: logUnanswered(text, 'fallback'); addBotMessage(T('fallback'), ctxChips());
    }
  }

  /* ═════════════════════════════════════════════════════════════
   *  VISITES GUIDÉES — structure seulement (textes dans le JSON)
   *  key      : clé du texte dans « tours.<id>.<key> » = [titre, corps]
   *  menu     : {route, as:'group'|'item', alt} → lien du menu latéral
   *  selector : liste séparée par des virgules, PAR ORDRE DE PRIORITÉ
   *             (le premier élément VISIBLE gagne)
   *  when     : étape conditionnelle (rôle / mode)
   *  before   : crochet d'ouverture (openProfile, openTheme, openUpload)
   *  inDialog : élément à l'intérieur de la fenêtre de dépôt
   *  center   : explication sans élément ciblé
   * ═════════════════════════════════════════════════════════════ */
  function isInternalAgenda () { return agendaMode() === 'internal'; }
  function hasEvents () { return qsa('.fc-event, .fc-daygrid-event').some(isVisible); }
  function noEvents () { return !hasEvents(); }
  /* ajoute onPage:<route> à une liste d'étapes (étapes qui n'existent QUE sur la page cible) */
  function onp (route, steps) { return steps.map(function (s) { var c = {}; mergeObj(c, s); c.onPage = route; return c; }); }
  /* guidage dans le menu vers « Historique › Fichiers téléversés » (menu étendu OU réduit) */
  function histGo () {
    return [
      { key: 'goHist', from: 'history', menu: { route: 'agenda', as: 'group' }, offPage: 'agenda', when: function () { return !isMiniSidebar(); } },
      { key: 'goHistLink', from: 'history', menu: { route: 'agenda', as: 'item' }, offPage: 'agenda', goOnNext: 'agenda', dedupe: true, when: function () { return !isMiniSidebar(); } },
      { key: 'goHistMini', from: 'history', menu: { route: 'agenda', as: 'group' }, offPage: 'agenda', goOnNext: 'agenda', when: function () { return isMiniSidebar(); } }
    ];
  }
  function downGo () {
    return [
      { key: 'goDown', from: 'download', menu: { route: 'download', as: 'group' }, offPage: 'download', when: function () { return !isMiniSidebar(); } },
      { key: 'goDownLink', from: 'download', menu: { route: 'download', as: 'item' }, offPage: 'download', goOnNext: 'download', dedupe: true, when: function () { return !isMiniSidebar(); } },
      { key: 'goDownMini', from: 'download', menu: { route: 'download', as: 'group' }, offPage: 'download', goOnNext: 'download', when: function () { return isMiniSidebar(); } }
    ];
  }
  function uploadGo () {
    return [
      { key: 'goFiles', from: 'upload', menu: { route: 'upload', as: 'group' }, offPage: 'upload', when: function () { return !isMiniSidebar(); } },
      { key: 'goUpload', from: 'upload', menu: { route: 'upload', as: 'item' }, offPage: 'upload', goOnNext: 'upload', dedupe: true, when: function () { return !isMiniSidebar(); } },
      { key: 'goUploadMini', from: 'upload', menu: { route: 'upload', as: 'group' }, offPage: 'upload', goOnNext: 'upload', when: function () { return isMiniSidebar(); } }
    ];
  }

  var ALL_TOURS = {
    welcome: { icon: 'landmark', roles: null, steps: [
      { key: 'brand', selector: '#lab2, .sh-brand, .main-header .logo, .navbar-brand' },
      { key: 'sidebar', selector: '.sidebar-menu, .main-sidebar' },
      { key: 'filesGroup', menu: { route: 'upload', alt: 'download', as: 'group' }, when: function () { return can('files'); } },
      { key: 'upLink', menu: { route: 'upload', as: 'item' }, dedupe: true, when: function () { return can('upload') && !isMiniSidebar(); } },
      { key: 'downLink', menu: { route: 'download', as: 'item' }, dedupe: true, when: function () { return can('files') && !isMiniSidebar(); } },
      { key: 'agendaGroup', menu: { route: 'agenda', as: 'group' }, when: function () { return can('agenda'); } },
      { key: 'agendaLink', menu: { route: 'agenda', as: 'item' }, dedupe: true, when: function () { return can('agenda') && !isMiniSidebar(); } },
      { key: 'adminGroup', menu: { route: 'listOrganisme', as: 'group' }, when: function () { return can('admin'); } },
      { key: 'mail', selector: '.sh-mail' },
      { key: 'chat', selector: '.sh-chat' },
      { key: 'theme', selector: '.skin-switcher-btn, .skin-switcher-wrapper', before: 'openTheme' },
      { key: 'profile', selector: '.sh-user-btn, li.user-menu', before: 'openProfile' },
      { key: 'logout', selector: '.tour-logout-sidebar a, .menu-logout-link, .sidebar-menu a[href*="logout"], .main-sidebar a[href*="logout"]' }
    ] },

    upload: { icon: 'upload', roles: ['UPLOAD'], needs: 'upload', steps: uploadGo().concat(onp('upload', [
      { key: 'hero', selector: '.fu-hero, .fu-sectors' },
      { key: 'search', selector: '#fuSearch' },
      { key: 'sectors', selector: '#tabViewId .ui-tabs-nav, .ui-tabs-left .ui-tabs-nav, .ui-tabview', ghost: true },
      { key: 'reportsHead', selector: '.fu-reports-head, #tabViewId .ui-tabs-panels' },
      { key: 'list', selector: '#tabViewId .ui-selectonelistbox, #tabViewId .ui-selectlistbox-listcontainer, #advanced', ghost: true },
      { key: 'dialog', selector: '#uploadNcstFileDialog', before: 'openUpload', delay: 450 },
      { key: 'selected', selector: '#uploadNcstFileDialog #pan, #pan', inDialog: true },
      { key: 'defprov', selector: '#outPanel1', inDialog: true },
      { key: 'file', selector: '#fileUpId1', inDialog: true, ghost: true },
      { key: 'send', selector: '#fileUpId1 .ui-fileupload-upload, .ui-fileupload-buttonbar .ui-fileupload-upload', inDialog: true, ghost: true },
      { key: 'result', center: true }
    ])) },

    /* canevas vides : seulement pour les rôles qui ont « Opérations sur les fichiers » ; guidage menu puis page */
    download: { icon: 'download', roles: null, cap: 'files', needs: 'download', steps: downGo().concat(onp('download', [
      { key: 'page', center: true }
    ])) },

    /* Historique › Fichiers téléversés (ancien « agenda ») */
    history: { icon: 'clock', roles: null, cap: 'agenda', needs: 'agenda', steps: histGo().concat(onp('agenda', [
      { key: 'hero', selector: '.ba-hero' },
      { key: 'banks', selector: '.ba-orgs', when: isInternalAgenda, ghost: true },
      { key: 'banksSearch', selector: '.ba-orgs-search, .ba-orgs-nav', when: isInternalAgenda },
      { key: 'bar', selector: '.ba-bar' },
      { key: 'legend', selector: '.ba-legend' },
      { key: 'calendar', selector: '.fc-toolbar, .fc-header-toolbar', fallback: '#schedule' },
      { key: 'event', selector: '.fc-event, .fc-daygrid-event', ghost: true, when: hasEvents },
      { key: 'noEvent', selector: '#schedule .fc-view-harness, #schedule .fc-view-container, #schedule', when: noEvents },
      { key: 'detail', center: true }
    ])) },

    /* télécharger un rapport déjà téléversé (tous les rôles qui voient l'historique) */
    getReport: { icon: 'download', roles: null, cap: 'agenda', needs: 'agenda', steps: histGo().concat(onp('agenda', [
      { key: 'banks', from: 'history', selector: '.ba-orgs', when: isInternalAgenda, ghost: true },
      { key: 'bar', from: 'history', selector: '.ba-bar' },
      { key: 'event', from: 'history', selector: '.fc-event, .fc-daygrid-event', ghost: true, when: hasEvents },
      { key: 'noEvent', from: 'history', selector: '#schedule .fc-view-harness, #schedule .fc-view-container, #schedule', when: noEvents },
      { key: 'dl', center: true }
    ])) },

    validate: { icon: 'checkCircle', roles: ['VALIDER_FILES'], needs: 'agenda', steps: histGo().concat(onp('agenda', [
      { key: 'banks', from: 'history', selector: '.ba-orgs', ghost: true },
      { key: 'find', selector: '.ba-bar' },
      { key: 'dialog', center: true },
      { key: 'state', center: true },
      { key: 'motif', center: true },
      { key: 'save', center: true }
    ])) },

    admin: { icon: 'sliders', roles: ['BIGBOSS'], steps: [
      { key: 'group', menu: { route: 'listOrganisme', as: 'group' } },
      { key: 'pool', menu: { route: 'poolMetrics', as: 'item' } },
      { key: 'params', menu: { route: 'paramTools', as: 'item' } },
      { key: 'history', menu: { route: 'historique', as: 'item' } },
      { key: 'mail', menu: { route: 'mailAll', as: 'item' } }
    ] },

    profile: { icon: 'user', roles: null, steps: [
      { key: 'menu', selector: '.sh-user-btn, li.user-menu', before: 'openProfile' },
      { key: 'change', selector: '.ug-btn-change, a[href*="changeUserPassword" i]', before: 'openProfile' },
      { key: 'logout', selector: '.ug-btn-logout, .ug-menu a[href*="logout"]', before: 'openProfile' }
    ] },

    theme: { icon: 'palette', roles: null, steps: [
      { key: 'btn', selector: '.skin-switcher-btn', before: 'openTheme' },
      { key: 'list', selector: '#skinDropdown, .skin-switcher-dropdown', before: 'openTheme' }
    ] },

    mail: { icon: 'mail', roles: null, steps: [
      { key: 'icon', selector: '.sh-mail' }
    ] }
  };

  function tourTitle (id) { return (I18N.tours[id] && I18N.tours[id]._t) || id; }
  function stepText (tourId, s) {
    var t = (I18N.tours[s.from || tourId] || {})[s.key];
    return t ? { t: t[0], b: t[1] } : { t: tourTitle(tourId), b: '' };
  }
  function tourAvailableForRole (id) {
    var t = ALL_TOURS[id]; if (!t) return false;
    if (t.cap && !can(t.cap)) return false;
    if (!t.roles) return true;
    return t.roles.some(function (r) { return ROLES[r]; });
  }
  function availableTourChips () {
    var c = [];
    Object.keys(ALL_TOURS).forEach(function (id) {
      if (tourAvailableForRole(id) && (id !== 'mail' || qs('.sh-mail'))) c.push({ t: U('tourPrefix') + tourTitle(id), 'do': 'tour:' + id });
    });
    return c;
  }
  function isTourDone (id) { return (ssGet(KEYS.tours) || '').split(',').indexOf(id) > -1; }
  function markTourDone (id) { var d = (ssGet(KEYS.tours) || '').split(',').filter(Boolean); if (d.indexOf(id) === -1) { d.push(id); ssSet(KEYS.tours, d.join(',')); } }

  /* ── menus : ouverture / fermeture propres ── */
  var OPENED = [];
  function menuA (m) { return routeLink(m.route) || (m.alt ? routeLink(m.alt) : null); }
  function expandMenu (a) {
    var li = a && a.closest ? (a.closest('li.treeview') || null) : null;
    if (!li) return;
    var sub = qs('ul.treeview-menu', li), rec = { li: li, hadOpen: li.classList.contains('menu-open'), sub: sub, subStyle: sub ? sub.style.display : '' };
    li.classList.add('menu-open', 'cp-force-open');
    if (sub) sub.style.display = 'block';
    if (isMiniSidebar()) { ['mouseover', 'mouseenter'].forEach(function (n) { try { li.dispatchEvent(new MouseEvent(n, { bubbles: true })); } catch (e) { /* noop */ } }); }
    OPENED.push(rec);
  }
  function collapseOpened () {
    OPENED.forEach(function (r) {
      r.li.classList.remove('cp-force-open');
      if (!r.hadOpen) r.li.classList.remove('menu-open');
      if (r.sub) r.sub.style.display = r.subStyle;
    });
    OPENED = [];
  }
  var HOOKS = {
    openProfile: function () { var dd = qs('li.user-menu'); if (dd && !dd.classList.contains('open')) { dd.classList.add('open'); HOOKS._prof = dd; } },
    openTheme: function () {
      var btn = qs('.skin-switcher-btn'), li = btn && btn.closest ? btn.closest('li') : null, dd = li ? qs('.skin-switcher-dropdown', li) : null;
      if (dd) { dd.style.display = 'block'; HOOKS._theme = dd; }
    },
    openUpload: function () {
      var dlg = D.getElementById('uploadNcstFileDialog');
      if (!dlg) return;
      try { if (W.PF && W.PF('uploadFileWidget') && !isVisible(dlg)) { W.PF('uploadFileWidget').show(); STATE.openedDialog = true; } }
      catch (e) { dlg.style.display = 'block'; }
    },
    closeAll: function () {
      if (HOOKS._prof) { HOOKS._prof.classList.remove('open'); HOOKS._prof = null; }
      if (HOOKS._theme) { HOOKS._theme.style.display = ''; HOOKS._theme = null; }
      if (STATE.openedDialog) { try { W.PF('uploadFileWidget').hide(); } catch (e) { /* noop */ } STATE.openedDialog = false; }
      collapseOpened();
    }
  };

  /* ═════════════════════════════════════════════════════════════
   *  RÉSOLUTION D'ÉLÉMENTS (priorité des sélecteurs + visibilité)
   * ═════════════════════════════════════════════════════════════ */
  function firstVisible (list) {
    var parts = String(list || '').split(','), i, j, first = null;
    for (i = 0; i < parts.length; i++) {
      var sel = parts[i].trim(); if (!sel) continue;
      var els = qsa(sel);
      for (j = 0; j < els.length; j++) if (isVisible(els[j])) return els[j];
      if (!first && els.length) first = els[0];
    }
    return first;
  }
  function resolveEl (s) {
    var el = null;
    if (s.find) { try { el = s.find(); } catch (e) { el = null; } }
    if (!el && s.menu) {
      var a = menuA(s.menu);
      if (a) el = s.menu.as === 'group' ? (a.closest('li.treeview') || a.closest('li') || a) : (a.closest('li') || a);
    }
    if (!el && s.selector) el = firstVisible(s.selector);
    if (!el && s.fallback) el = firstVisible(s.fallback);
    return el;
  }
  /* étape disponible ? (évite les étapes « fantômes » et le compteur trompeur) */
  function stepAvailable (s) {
    if (s.when && !s.when()) return false;
    if (s.center) return true;
    if (s.menu) return !!menuA(s.menu);
    if (s.inDialog) return !!D.getElementById('uploadNcstFileDialog') && !!qs(s.selector);
    if (s.before) return !!qs(s.selector);
    var el = resolveEl(s);
    return !!el && isVisible(el);
  }
  function getRect (el) { var r = el.getBoundingClientRect(), p = 8; return { top: r.top - p, left: r.left - p, width: r.width + p * 2, height: r.height + p * 2 }; }

  /* ═════════════════════════════════════════════════════════════
   *  MOTEUR SPOTLIGHT
   * ═════════════════════════════════════════════════════════════ */
  function startTour (id, force) {
    var tour = ALL_TOURS[id];
    if (!tour) return;
    if (!tourAvailableForRole(id)) { say(T('noTourRole')); return; }
    var needs = tour.needs, onPageNow = !needs || !!force || isOnRoute(needs);
    closeWindow();
    var last = null, lastCopy = null, steps = [];
    tour.steps.forEach(function (s) {
      if (s.offPage && onPageNow) return;                 /* guidage de menu : seulement hors de la page cible */
      if (s.onPage && !onPageNow) return;                 /* étapes de la page : seulement sur la page cible */
      if (!stepAvailable(s)) return;
      var el = s.center ? null : resolveEl(s);
      if (s.dedupe && !s.center && el && el === last) { if (s.goOnNext && lastCopy) lastCopy.goOnNext = s.goOnNext; return; }
      var c = {}; mergeObj(c, s); steps.push(c); lastCopy = c; if (!s.center) last = el;
    });
    if (!steps.length) {
      if (needs && !onPageNow) {                          /* pas de lien de menu repérable : navigation directe (une seule fois) */
        var r = ROUTES[needs];
        openWindow();
        if (r.cap && !can(r.cap)) { deny(r); return; }
        if (!navGuard()) { guardStop(); return; }
        ssSet(KEYS.pendTour, id); ssSet(KEYS.pendOn, '1');
        addBotMessage(T('tourNeedPage', { label: rl(needs) }), []);
        setTimeout(function () { W.location.href = routeUrl(needs); }, 800);
        return;
      }
      openWindow(); say(T('noTourSteps')); return;
    }
    STATE.steps = steps;
    STATE.tourActive = true; STATE.tourId = id; STATE.stepIndex = 0; STATE.dir = 1;
    UI.overlay.classList.add('active');
    UI.popover.style.display = 'block';
    UI.overlay.onclick = function (e) { if (e.target === UI.overlay) closeTour(); };
    D.body.classList.add('cp-touring');
    showStep(0);
  }
  function resumePending () {
    var id = ssGet(KEYS.pendTour);
    if (!id) return;
    var force = ssGet(KEYS.pendOn) === '1';                 /* on vient d'être emmené sur la page cible : ne pas la re-vérifier par l'URL */
    ssSet(KEYS.pendTour, ''); ssSet(KEYS.pendOn, '');
    setTimeout(function () { startTour(id, force); }, 1100);
  }
  function showStep (idx) {
    var steps = STATE.steps;
    if (idx < 0 || idx >= steps.length) return;
    STATE.stepIndex = idx;
    var s = steps[idx];
    if (s.menu) expandMenu(menuA(s.menu));
    if (s.before && HOOKS[s.before]) HOOKS[s.before]();
    setTimeout(function () {
      if (!STATE.tourActive) return;
      if (s.center) { centerStep(s, idx); return; }
      var el = resolveEl(s);
      if (el && !isVisible(el) && s.menu) {                      /* sous-menu en flyout non affiché → on montre l'icône du groupe */
        var a = menuA(s.menu), g = a && a.closest ? a.closest('li.treeview') : null, trig = g && g.firstElementChild;
        if (trig && isVisible(trig)) el = trig;
      }
      if (!el || !isVisible(el)) { skipStep(idx); return; }
      UI.overlay.classList.remove('is-center');
      try { el.scrollIntoView({ block: 'center', inline: 'nearest' }); } catch (e) { /* noop */ }
      setTimeout(function () {
        if (!STATE.tourActive) return;
        UI.hole.style.display = 'block';
        posHole(el); renderPopover(s, idx, steps.length); posPopover(el);
        updateProgress(idx, steps.length);
        if (s.ghost) setTimeout(function () { ghostTap(el); }, 520); else hideGhost();
      }, 200);
    }, (s.delay || (s.menu ? 280 : 0)) + 60);
  }
  function centerStep (s, idx) {
    UI.hole.style.display = 'none'; hideGhost(); UI.overlay.classList.add('is-center');
    renderPopover(s, idx, STATE.steps.length);
    UI.popover.style.left = Math.max(12, (W.innerWidth - UI.popover.offsetWidth) / 2) + 'px';
    UI.popover.style.top = Math.max(12, (W.innerHeight - UI.popover.offsetHeight) / 2) + 'px';
    updateProgress(idx, STATE.steps.length);
  }
  function posHole (el) {
    var r = getRect(el), S = UI.hole.style;
    S.top = r.top + 'px'; S.left = r.left + 'px'; S.width = r.width + 'px'; S.height = r.height + 'px';
  }
  function renderPopover (s, idx, total) {
    var dh = '', i, tx = stepText(STATE.tourId, s);
    for (i = 0; i < total; i++) dh += '<span class="cp-step-dot ' + (i === idx ? 'active' : i < idx ? 'done' : '') + '" data-step="' + i + '"></span>';
    UI.dots.innerHTML = dh;
    qsa('.cp-step-dot', UI.dots).forEach(function (d) { d.addEventListener('click', function () { var n = +this.getAttribute('data-step'); STATE.dir = n >= STATE.stepIndex ? 1 : -1; showStep(n); }); });
    UI.popTitle.textContent = tx.t;
    var body = fill(tx.b || '');
    if (!isInternalAgenda()) body = body.replace(/<span class="cp-note" data-int="1">[\s\S]*?<\/span>/, '');
    UI.popBody.innerHTML = body;
    UI.popCtr.textContent = (idx + 1) + ' / ' + total;
    UI.btnPrev.disabled = idx === 0;
    UI.btnNext.textContent = s.goOnNext ? U('goThere') : (idx === total - 1 ? U('finish') : U('next'));
    UI.btnPrev.textContent = U('prev');
  }
  function posPopover (el) {
    var gap = 18, pw = UI.popover.offsetWidth || 372, ph = UI.popover.offsetHeight || 220, vw = W.innerWidth, vh = W.innerHeight;
    var r = getRect(el), L, Tp;
    if (r.left + r.width + gap + pw <= vw - 12) { L = r.left + r.width + gap; Tp = r.top; }
    else if (r.left - gap - pw >= 12) { L = r.left - gap - pw; Tp = r.top; }
    else if (r.top + r.height + gap + ph <= vh - 12) { L = r.left; Tp = r.top + r.height + gap; }
    else if (r.top - gap - ph >= 12) { L = r.left; Tp = r.top - gap - ph; }
    else { L = (vw - pw) / 2; Tp = vh - ph - 16; }
    UI.popover.style.left = clamp(L, 12, Math.max(12, vw - pw - 12)) + 'px';
    UI.popover.style.top = clamp(Tp, 12, Math.max(12, vh - ph - 12)) + 'px';
  }
  function skipStep (idx) {
    var n = idx + STATE.dir;
    if (n >= 0 && n < STATE.steps.length) showStep(n); else if (STATE.dir > 0) finishTour(); else showStep(idx + 1);
  }
  function goAndResume (route) {
    var id = STATE.tourId, r = ROUTES[route];
    closeTour();
    if (r.cap && !can(r.cap)) { openWindow(); deny(r); return; }
    if (!navGuard()) { openWindow(); guardStop(); return; }
    ssSet(KEYS.pendTour, id); ssSet(KEYS.pendOn, '1');     /* la visite reprend toute seule sur la page */
    W.location.href = routeUrl(route);
  }
  function nextStep () {
    var cur = STATE.steps[STATE.stepIndex];
    if (cur && cur.goOnNext) { goAndResume(cur.goOnNext); return; }
    STATE.dir = 1; var n = STATE.stepIndex + 1; if (n >= STATE.steps.length) finishTour(); else showStep(n); }
  function prevStep () { STATE.dir = -1; if (STATE.stepIndex > 0) showStep(STATE.stepIndex - 1); }
  function closeTour () {
    STATE.tourActive = false;
    UI.overlay.classList.remove('active', 'is-center'); UI.overlay.onclick = null;
    UI.hole.style.display = 'none'; UI.popover.style.display = 'none';
    D.body.classList.remove('cp-touring');
    resetProgress(); hideGhost(); HOOKS.closeAll();
  }
  function finishTour () {
    if (!STATE.tourActive) return;                          /* idempotent : jamais deux messages de fin */
    var id = STATE.tourId; markTourDone(id); closeTour(); openWindow();
    addBotMessage(T('tourDone', { title: tourTitle(id) }), [U('chipOther'), U('chipHelp'), U('chipClose')]);
    buildStrip();
  }
  function updateProgress (idx, total) { UI.pbar.style.display = 'block'; UI.pfill.style.width = Math.round(((idx + 1) / total) * 100) + '%'; }
  function resetProgress () { if (UI.pbar) { UI.pbar.style.display = 'none'; UI.pfill.style.width = '0%'; } }
  function onScrollResize () {
    if (!STATE.tourActive) return;
    var s = STATE.steps[STATE.stepIndex]; if (!s || s.center) return;
    var el = resolveEl(s); if (!el || !isVisible(el)) return;
    posHole(el); posPopover(el);
  }
  function ghostTap (el) {
    if (!UI.ghost || !el) return;
    var r = getRect(el);
    UI.ghost.style.display = 'block';
    UI.ghost.style.left = (r.left + r.width / 2 - 17) + 'px'; UI.ghost.style.top = (r.top + r.height / 2 - 17) + 'px';
    UI.ghost.classList.remove('tap'); void UI.ghost.offsetHeight; UI.ghost.classList.add('tap');
  }
  function hideGhost () { if (UI.ghost) { UI.ghost.style.display = 'none'; UI.ghost.classList.remove('tap'); } }

  /* ═════════════════════════════════════════════════════════════
   *  DÉMOS ANIMÉES — recalées sur la vraie page (cartes secteurs,
   *  recherche, cartes de rapports, fenêtre de dépôt)
   * ═════════════════════════════════════════════════════════════ */
  function byId (id) { return D.getElementById(id); }
  function browbar (label) { return '<div class="cp-demo-browbar"><span>' + esc(label) + '</span></div>'; }

  function uploadDemoHTML () {
    function rep (name, target) {
      return '<div class="cp-dm-rep' + (target ? ' is-target' : '') + '"><span class="dm-file">XLSX</span><div class="dm-meta"><b>' + esc(name) + '</b><small>' + esc(T('dm.freq')) + '</small></div></div>';
    }
    return '<div class="cp-demo-browser">' + browbar(T('dm.upPage')) +
      '<div class="cp-demo-body">' +
        '<div class="cp-dm-searchbar">' + ico('search') + '<span>' + esc(T('dm.search')) + '</span><kbd>/</kbd></div>' +
        '<div class="cp-dm-cards">' +
          '<div class="cp-dm-sec is-active"><span class="cp-dm-secico">' + ico('landmark') + '</span><div class="cp-dm-sectx"><b>' + esc(T('dm.sec1')) + '</b></div><em>3</em></div>' +
          '<div class="cp-dm-sec"><span class="cp-dm-secico">' + ico('calendar') + '</span><div class="cp-dm-sectx"><b>' + esc(T('dm.secT')) + '</b><small>' + esc(T('dm.sec2')) + '</small></div><em>3</em></div>' +
          '<div class="cp-dm-sec"><span class="cp-dm-secico">' + ico('calendar') + '</span><div class="cp-dm-sectx"><b>' + esc(T('dm.secT')) + '</b><small>' + esc(T('dm.sec3')) + '</small></div><em>6</em></div>' +
        '</div>' +
        '<div class="cp-dm-sechead"><span class="cp-dm-pill">' + esc(T('dm.sectorHead')) + '</span><b>' + esc(T('dm.sec1')) + '</b><i></i><em>3</em></div>' +
        '<div class="cp-dm-reports">' + rep(T('dm.rep1'), false) + rep(T('dm.rep2'), true) + rep(T('dm.rep3'), false) + '</div>' +
        '<div class="cp-demo-dialog">' +
          '<div class="cp-dm-dialoghead"><span class="cp-dm-logo"></span><div><b>' + esc(T('dm.dlgTitle')) + '</b><small>' + esc(T('dm.rep2')) + '</small></div></div>' +
          '<div class="cp-dm-kv"><span>' + esc(T('dm.status')) + '</span><em>' + esc(T('dm.def')) + '</em></div>' +
          '<div class="cp-dm-drop"><span class="cp-dm-dropico">' + ico('upload') + '</span><b>' + esc(T('dm.dropTitle')) + '</b><small>' + esc(T('dm.dropSub')) + '</small>' +
            '<div class="cp-dm-file"><span class="cp-dm-fileico">' + ico('file') + '</span><div class="cp-dm-filecol"><b>' + esc(T('dm.rep2')) + '.xlsx</b><small>2,4 MB</small></div><span class="cp-dm-tick">' + ico('check') + '</span></div></div>' +
          '<div class="cp-dm-progress"><span></span></div>' +
          '<div class="cp-dm-actions"><span class="cp-dm-choose">' + esc(T('dm.choose')) + '</span><span class="cp-dm-send">' + esc(T('dm.send')) + '</span><span>' + esc(T('dm.cancel')) + '</span></div>' +
          '<div class="cp-dm-received">' + ico('check') + '<span>' + esc(T('dm.received')) + '</span></div>' +
        '</div>' +
      '</div></div>';
  }

  /* Historique › Fichiers téléversés : barre, calendrier et dialogue « File Details » (structure du vrai dialogue) */
  function historyDemoHTML (internal, validator) {
    var banks = internal ? '<div class="cp-ag-banks"><div class="cp-ag-bank">BNA</div><div class="cp-ag-bank is-pick">BEA</div><div class="cp-ag-bank">CPA</div><div class="cp-ag-bank">BADR</div></div>' : '';
    var dl = ico('download', '', 11);
    function lab (k) { return '<label>' + esc(T(k)) + ' :</label>'; }
    return '<div class="cp-demo-browser' + (internal ? '' : ' cp-no-banks') + '">' + browbar(T('dm.hPage')) +
      '<div class="cp-ag">' + banks +
        '<div class="cp-ag-bar"><span class="cp-ag-s">' + ico('search', '', 12) + esc(T('dm.agSearch')) + '</span><span class="cp-ag-y">2025</span><span class="cp-ag-y is-on">2026</span><span class="cp-ag-m">' + esc(T('dm.mJan')) + '</span><span class="cp-ag-m is-on">' + esc(T('dm.mFeb')) + '</span><span class="cp-ag-opt">' + esc(T('dm.optional')) + '</span></div>' +
        '<div class="cp-ag-cal">' +
          '<div class="cp-ag-day"></div><div class="cp-ag-day"><i class="p-b">XLSX</i></div><div class="cp-ag-day"></div><div class="cp-ag-day"><i class="p-g">XLSX</i></div>' +
          '<div class="cp-ag-day"></div><div class="cp-ag-day"><i class="p-r">XLSX</i></div><div class="cp-ag-day"></div><div class="cp-ag-day"><i class="p-b is-open">XLSX</i></div>' +
        '</div>' +
        '<div class="cp-fd">' +
          '<div class="cp-fd-head"><b>File Details</b><span class="cp-fd-x">' + ico('x', '', 11) + '</span></div>' +
          '<div class="cp-fd-body">' +
            '<div class="cp-fd-row">' + lab('dm.fdState') + '<span class="cp-fd-dot"></span></div>' +
            '<div class="cp-fd-row">' + lab('dm.fdName') + '<span class="cp-fd-input">Rapport_Mensuel_Janvier.xlsx</span></div>' +
            '<div class="cp-fd-row">' + lab('dm.fdCode') + '<span class="cp-fd-input">BEA_RM_2026_01.xlsx</span></div>' +
            '<div class="cp-fd-row">' + lab('dm.fdDate') + '<span class="cp-fd-input">12/02/2026 10:24</span></div>' +
            '<div class="cp-fd-row cp-fd-hint"><label></label><span>' + esc(T('dm.fdMore')) + '</span></div>' +
            '<div class="cp-fd-row">' + lab('dm.fdDesc') + '<span class="cp-fd-area"><i class="a-ok">' + esc(T('dm.fdOk')) + '</i><i class="a-rej">' + esc(T('dm.motif')) + '</i></span></div>' +
            '<div class="cp-fd-row">' + lab('dm.fdDl') + '<span class="cp-fd-dl">' + dl + esc(T('dm.fdDl')) + '</span></div>' +
            '<div class="cp-fd-related"><b>' + esc(T('dm.fdRel')) + ' :</b><span>' + ico('file', '', 11) + 'Annexe_01.xlsx' + dl + '</span></div>' +
            '<div class="cp-fd-rules"><span class="ok"><i class="cp-ag-dot b"></i>' + esc(T('dm.blue')) + dl + '</span><span class="ok"><i class="cp-ag-dot g"></i>' + esc(T('dm.green')) + dl + '</span><span class="no"><i class="cp-ag-dot r"></i>' + esc(T('dm.red')) + ' · ' + esc(T('dm.unavailable')) + '</span></div>' +
            (validator ? '<div class="cp-fd-foot"><span class="cp-fd-save">' + esc(T('dm.save')) + '</span></div>' : '') +
          '</div>' +
          '<div class="cp-fd-toast">' + ico('check', '', 12) + '<span>' + esc(T('dm.notif')) + '</span></div>' +
        '</div>' +
      '</div></div>';
  }

  function demoDef (id) {
    if (id === 'upload') return {
      title: T('dm.upTitle'), tagline: T('dm.upTag'), cap: 'upload', route: 'upload', html: uploadDemoHTML,
      timeline: function () { return [
        { cls: 'cp-scr-tabs', wait: 3600, target: '.cp-dm-sec.is-active', text: '1. ' + T('dm.up1') },
        { cls: 'cp-scr-report', wait: 4200, target: '.cp-dm-rep.is-target', pdelay: 300, text: '2. ' + T('dm.up2') },
        { cls: 'cp-scr-dialog', wait: 3600, target: '.cp-dm-dialoghead', pdelay: 750, text: '3. ' + T('dm.up3') },
        { cls: 'cp-scr-drop', wait: 3600, target: '.cp-dm-drop', pdelay: 300, text: '4. ' + T('dm.up4') },
        { cls: 'cp-scr-uploading', wait: 4200, target: '.cp-dm-send', pdelay: 300, text: '5. ' + T('dm.up5') },
        { cls: 'cp-scr-done', wait: 1000, target: '.cp-dm-received', pdelay: 500, text: '6. ' + T('dm.up6') }
      ]; }
    };
    if (id === 'history') {
      var internal = agendaMode() === 'internal', validator = can('validate');
      return {
        title: T('dm.hTitle'), tagline: validator ? T('dm.hTagV') : T('dm.hTag'), cap: 'agenda', route: 'agenda',
        html: function () { return historyDemoHTML(internal, validator); },
        timeline: function () {
          var t = [], n = 1;
          function add (cls, wait, target, pdelay, text) { t.push({ cls: cls, wait: wait, target: target, pdelay: pdelay, text: (n++) + '. ' + text }); }
          if (internal) add('cp-scr-banks', 3800, '.cp-ag-bank.is-pick', 300, T('dm.h1'));
          add('cp-scr-bar', 3800, '.cp-ag-s', 300, T('dm.h2'));
          add('cp-scr-cal', 3600, '.cp-ag-day i.p-b', 300, T('dm.h3'));
          add('cp-scr-detail', 4200, '.cp-ag-day i.is-open', 150, T('dm.h4') + (validator ? '' : T('dm.h4ro')));
          add('cp-scr-dl', validator ? 4400 : 1000, '.cp-fd-dl', 800, T('dm.h5'));
          if (validator) {                                        /* étapes réservées au valideur */
            add('cp-scr-state', 4400, '.cp-fd-dot', 400, T('dm.h6'));
            add('cp-scr-motif', 4800, '.cp-fd-area', 400, T('dm.h7'));
            add('cp-scr-save', 1000, '.cp-fd-save', 400, T('dm.h8'));
          }
          return t;
        }
      };
    }
    return null;
  }

  /* ── lecteur de démo : pause / lecture, étape précédente / suivante, points cliquables ── */
  function startDemo (id) {
    id = id || autoDemoId();
    if (id === 'agenda') id = 'history';
    var d = demoDef(id);
    if (!d) { say(T('demoNA')); return; }
    if (!can(d.cap)) { openWindow(); say(T('demoDenied')); return; }
    openWindow(); stopDemo();
    var st = UI.demoStage; st.classList.add('open');
    var showOpen = !isOnRoute(d.route);                    /* inutile de proposer « la vraie page » quand on y est déjà */
    st.innerHTML =
      '<div class="cp-demo-head"><span class="cp-demo-playicon">' + ico('play', '', 14) + '</span><div class="cp-demo-title"><b>' + esc(d.title) + '</b><span>' + esc(d.tagline) + '</span></div>' +
      '<button class="cp-demo-close" data-cp-close="1" aria-label="' + esc(U('ariaClose')) + '">' + ico('x', '', 15) + '</button></div>' +
      '<div class="cp-demo-viewport" id="cp-demo-viewport">' + d.html() + '</div>' +
      '<div class="cp-demo-caption" id="cp-demo-caption"></div>' +
      '<div class="cp-demo-ctl">' +
        '<button class="cp-ctl" id="cp-d-prev" type="button" aria-label="' + esc(U('prevStep')) + '">' + ico('chevL', '', 16) + '</button>' +
        '<button class="cp-ctl cp-ctl-main" id="cp-d-pp" type="button"></button>' +
        '<button class="cp-ctl" id="cp-d-next" type="button" aria-label="' + esc(U('nextStep')) + '">' + ico('chevR', '', 16) + '</button>' +
        '<div class="cp-demo-dots" id="cp-d-dots"></div>' +
        '<button class="cp-ctl" id="cp-d-replay" type="button" aria-label="' + esc(U('replay')) + '" title="' + esc(U('replay')) + '">' + ico('replay', '', 15) + '</button>' +
      '</div>' +
      (showOpen ? '<div class="cp-demo-actions"><button class="cp-btn cp-btn-primary" id="cp-demo-goto" type="button">' + esc(U('openPage')) + '</button></div>' : '');
    qs('[data-cp-close="1"]', st).addEventListener('click', stopDemo);
    qs('#cp-d-prev', st).addEventListener('click', function () { demoStep(DEMO.gi - 1); });
    qs('#cp-d-next', st).addEventListener('click', function () { demoStep(DEMO.gi + 1); });
    qs('#cp-d-pp', st).addEventListener('click', toggleDemoPause);
    qs('#cp-d-replay', st).addEventListener('click', function () { DEMO.paused = false; demoStep(0); });
    var go = qs('#cp-demo-goto', st); if (go) go.addEventListener('click', function () { var r = d.route; stopDemo(); goRoute(r); });
    DEMO.active = true; DEMO.id = id; DEMO._openedAt = Date.now(); DEMO.paused = false;
    DEMO.steps = d.timeline();
    var dots = '';
    DEMO.steps.forEach(function (s, i) { dots += '<button class="cp-demo-dot" type="button" data-i="' + i + '" aria-label="' + (i + 1) + '"></button>'; });
    qs('#cp-d-dots', st).innerHTML = dots;
    qsa('.cp-demo-dot', st).forEach(function (b) { b.addEventListener('click', function () { demoStep(+this.getAttribute('data-i')); }); });
    demoStep(0);
  }
  function stopDemo () {
    DEMO.active = false; DEMO.id = null; DEMO.steps = [];
    if (DEMO.timer) { clearTimeout(DEMO.timer); DEMO.timer = null; }
    if (UI.demoStage) { UI.demoStage.classList.remove('open'); UI.demoStage.innerHTML = ''; }
  }
  function pointTo (vp, sel) {
    var el = sel ? qs(sel, vp) : null; if (!el) return;
    var vr = vp.getBoundingClientRect(), r = el.getBoundingClientRect();
    vp.style.setProperty('--px', Math.round(r.left - vr.left + r.width / 2 - 4) + 'px');
    vp.style.setProperty('--py', Math.round(r.top - vr.top + r.height / 2 - 3) + 'px');
  }
  function demoPpIcon () {
    var b = byId('cp-d-pp'); if (!b) return;
    var playing = !DEMO.paused && DEMO.gi < DEMO.steps.length - 1;
    b.innerHTML = ico(playing ? 'pause' : 'play', '', 16);
    b.setAttribute('aria-label', playing ? U('pause') : U('play')); b.title = playing ? U('pause') : U('play');
  }
  function demoStep (i) {
    var vp = byId('cp-demo-viewport'), cap = byId('cp-demo-caption'), steps = DEMO.steps;
    if (!vp || !steps.length) return;
    clearTimeout(DEMO.timer); DEMO.timer = null;
    i = clamp(i, 0, steps.length - 1); DEMO.gi = i;
    vp.className = 'cp-demo-viewport cp-demo-' + DEMO.id;
    for (var k = 0; k <= i; k++) vp.classList.add(steps[k].cls);
    cap.innerHTML = steps[i].text;
    qsa('.cp-demo-dot', UI.demoStage).forEach(function (b, n) { b.classList.toggle('is-on', n === i); b.classList.toggle('is-done', n < i); });
    var t = steps[i];
    setTimeout(function () { if (DEMO.active && DEMO.gi === i) pointTo(vp, t.target); }, t.pdelay || 200);
    if (!DEMO.paused && i < steps.length - 1) DEMO.timer = setTimeout(function () { demoStep(i + 1); }, t.wait);
    demoPpIcon();
  }
  function toggleDemoPause () {
    if (!DEMO.active) return;
    if (DEMO.gi >= DEMO.steps.length - 1) { DEMO.paused = false; demoStep(0); return; }   /* fin de démo : « lecture » = rejouer */
    DEMO.paused = !DEMO.paused;
    if (DEMO.paused) { clearTimeout(DEMO.timer); DEMO.timer = null; demoPpIcon(); }
    else demoStep(DEMO.gi + 1);
  }

  /* ═════════════════════════════════════════════════════════════
   *  INTERFACE (icônes SVG)
   * ═════════════════════════════════════════════════════════════ */
  function logoImg (cls) { return '<img src="' + logoUrl() + '" class="' + cls + '" alt="BA" onerror="this.onerror=null;this.src=window.__cpLogoFb"/>'; }

  function buildDOM () {
    UI.overlay = mk('div', 'cp-overlay'); UI.overlay.setAttribute('aria-hidden', 'true');
    UI.hole = mk('div', 'cp-spotlight-hole'); UI.hole.setAttribute('aria-hidden', 'true');
    UI.popover = mk('div', 'cp-popover'); UI.popover.setAttribute('role', 'dialog');
    UI.popover.innerHTML =
      '<div class="cp-popover-step-indicator" id="cp-dots"></div>' +
      '<button class="cp-popover-close" id="cp-pop-close" type="button">' + ico('x', '', 15) + '</button>' +
      '<div class="cp-popover-title" id="cp-pop-title"></div><div class="cp-popover-body" id="cp-pop-body"></div>' +
      '<div class="cp-popover-actions"><span class="cp-popover-counter" id="cp-pop-ctr"></span>' +
      '<div class="cp-popover-btns"><button class="cp-btn" id="cp-btn-prev" type="button"></button><button class="cp-btn cp-btn-primary" id="cp-btn-next" type="button"></button></div></div>';

    UI.bubble = mk('button', 'cp-bubble'); UI.bubble.type = 'button'; UI.bubble.setAttribute('aria-expanded', 'false');
    UI.bubble.innerHTML =
      '<span class="cp-bubble-halo"></span><span class="cp-bubble-ring"></span>' +
      '<span class="cp-bubble-core">' + logoImg('cp-bubble-logo') + '<span class="cp-bubble-shine"></span></span>' +
      '<span class="cp-bubble-orbit"><i></i></span><span class="cp-bubble-ping"></span><span class="cp-bubble-live"></span><span class="cp-sparkles"></span>';

    UI.badge = mk('div', 'cp-welcome-badge'); UI.badge.setAttribute('role', 'status');

    UI.window = mk('div', 'cp-window'); UI.window.setAttribute('role', 'complementary');
    UI.window.innerHTML =
      '<div class="cp-header">' +
        '<div class="cp-header-avatar" aria-hidden="true"><span class="cp-av-ring"></span><span class="cp-av-core">' + logoImg('cp-avatar-logo') + '</span></div>' +
        '<div class="cp-header-info"><div class="cp-header-name" id="cp-hname"></div>' +
        '<div class="cp-header-status"><span class="cp-status-dot"></span><span id="cp-honline"></span><span class="cp-role-badge"></span></div></div>' +
        '<button class="cp-header-close" id="cp-win-close" type="button">' + ico('x', '', 15) + '</button>' +
        '<div class="cp-tour-progress-bar" id="cp-pbar" style="display:none"><div class="cp-tour-progress-fill" id="cp-pfill" style="width:0%"></div></div>' +
      '</div>' +
      '<div class="cp-tour-strip-wrapper"><button class="cp-strip-arrow cp-strip-arrow-l" id="cp-sarr-l" type="button">' + ico('chevL', '', 16) + '</button>' +
      '<div class="cp-tour-strip" id="cp-strip" role="navigation"></div>' +
      '<button class="cp-strip-arrow cp-strip-arrow-r" id="cp-sarr-r" type="button">' + ico('chevR', '', 16) + '</button></div>' +
      '<div class="cp-messages" id="cp-messages" aria-live="polite"></div>' +
      '<div class="cp-suggest" id="cp-suggest"></div>' +
      '<div class="cp-footer"><input class="cp-input" id="cp-input" type="text" maxlength="250" autocomplete="off"/>' +
      '<button class="cp-send" id="cp-send" type="button">' + ico('send', '', 17) + '</button></div>';

    [UI.overlay, UI.hole, UI.popover, UI.bubble, UI.badge, UI.window].forEach(function (el) { D.body.appendChild(el); });
    function g (id) { return D.getElementById(id); }
    UI.dots = g('cp-dots'); UI.popTitle = g('cp-pop-title'); UI.popBody = g('cp-pop-body'); UI.popCtr = g('cp-pop-ctr');
    UI.btnPrev = g('cp-btn-prev'); UI.btnNext = g('cp-btn-next'); UI.popClose = g('cp-pop-close'); UI.winClose = g('cp-win-close');
    UI.strip = g('cp-strip'); UI.sarrL = g('cp-sarr-l'); UI.sarrR = g('cp-sarr-r');
    UI.msgs = g('cp-messages'); UI.suggest = g('cp-suggest'); UI.input = g('cp-input'); UI.send = g('cp-send'); UI.pbar = g('cp-pbar'); UI.pfill = g('cp-pfill');
    UI.hname = g('cp-hname'); UI.honline = g('cp-honline');
    UI.sparkles = qs('.cp-sparkles', UI.bubble);
    UI.demoStage = mk('div', 'cp-demo-stage'); UI.demoStage.setAttribute('role', 'dialog');
    D.body.appendChild(UI.demoStage);
    UI.ghost = mk('div', 'cp-ghost', '<span class="cp-ghost-hand"></span><span class="cp-ghost-ring"></span>');
    UI.ghost.style.display = 'none'; D.body.appendChild(UI.ghost);
    applyUi();
  }
  /* textes de l'interface dans la langue courante ; sens d'écriture */
  function applyUi () {
    if (!UI.window) return;
    var rtl = LANG === 'ar';
    [UI.window, UI.popover, UI.badge, UI.demoStage].forEach(function (el) { el.setAttribute('dir', rtl ? 'rtl' : 'ltr'); el.setAttribute('lang', LANG); });
    UI.window.classList.toggle('cp-rtl', rtl);
    UI.bubble.setAttribute('aria-label', U('ariaBubble'));
    UI.window.setAttribute('aria-label', U('ariaWindow')); UI.popover.setAttribute('aria-label', U('ariaTour')); UI.demoStage.setAttribute('aria-label', U('ariaDemo'));
    UI.hname.textContent = U('name'); UI.honline.textContent = U('online');
    UI.input.placeholder = U('placeholder'); UI.input.setAttribute('aria-label', U('ariaInput'));
    UI.send.setAttribute('aria-label', U('ariaSend')); UI.winClose.setAttribute('aria-label', U('ariaClose')); UI.popClose.setAttribute('aria-label', U('ariaClose'));
    UI.strip.setAttribute('aria-label', U('ariaStrip'));
    if (UI.suggest) UI.suggest.setAttribute('aria-label', U('sugAria'));
    UI.sarrL.setAttribute('aria-label', U('ariaPrev')); UI.sarrR.setAttribute('aria-label', U('ariaNext'));
    UI.btnPrev.textContent = U('prev'); UI.btnNext.textContent = U('next');
    buildStrip();
  }

  function buildStrip () {
    if (!UI.strip) return;
    var h = '';
    Object.keys(ALL_TOURS).forEach(function (id) {
      if (!tourAvailableForRole(id) || (id === 'mail' && !qs('.sh-mail'))) return;
      var t = ALL_TOURS[id];
      h += '<button class="cp-tour-pill" type="button" data-tour="' + id + '"' + (isTourDone(id) ? ' data-done="1"' : '') + '>' + ico(t.icon, 'cp-pill-ico', 14) + '<span>' + esc(tourTitle(id)) + '</span></button>';
    });
    UI.strip.innerHTML = h;
    qsa('.cp-tour-pill', UI.strip).forEach(function (p) { p.addEventListener('click', function () { startTour(this.getAttribute('data-tour')); }); });
    var rb = qs('.cp-role-badge', UI.window); if (rb) rb.textContent = roleLabel();
    updateStripArrows();
  }
  function updateStripArrows () {
    if (!UI.strip) return;
    var s = UI.strip, sl = Math.abs(s.scrollLeft), rtl = LANG === 'ar';
    var moreStart = sl > 4, moreEnd = (sl + s.clientWidth < s.scrollWidth - 4);
    UI.sarrL.style.display = (rtl ? moreEnd : moreStart) ? 'flex' : 'none';
    UI.sarrR.style.display = (rtl ? moreStart : moreEnd) ? 'flex' : 'none';
  }

  /* ── fenêtre ── */
  function openWindow () {
    STATE.winOpen = true; UI.window.classList.add('open'); UI.bubble.classList.add('is-open');
    UI.bubble.setAttribute('aria-expanded', 'true'); hideBadge();
    setTimeout(function () { if (UI.input && !reduced()) try { UI.input.focus({ preventScroll: true }); } catch (e) { /* noop */ } }, 350);
  }
  function closeWindow () {
    STATE.winOpen = false; UI.window.classList.remove('open'); UI.bubble.classList.remove('is-open');
    UI.bubble.setAttribute('aria-expanded', 'false');
  }
  function toggleWindow () { if (STATE.winOpen) closeWindow(); else openWindow(); }

  var _badgeT = null;
  function showBadge (html, ms) {
    if (STATE.winOpen) return;
    UI.badge.innerHTML = '<button class="cp-badge-x" type="button" aria-label="' + esc(U('ariaClose')) + '">' + ico('x', '', 13) + '</button><div class="cp-badge-txt">' + fill(html) + '</div>';
    UI.badge.classList.add('show');
    var x = qs('.cp-badge-x', UI.badge); if (x) x.addEventListener('click', function (e) { e.stopPropagation(); hideBadge(); });
    clearTimeout(_badgeT); _badgeT = setTimeout(hideBadge, ms || 9000);
  }
  function hideBadge () { clearTimeout(_badgeT); if (UI.badge) UI.badge.classList.remove('show'); }

  /* ═════════════════════════════════════════════════════════════
   *  VIE DU MÉDAILLON : étincelles, regard, sursaut d'inactivité
   * ═════════════════════════════════════════════════════════════ */
  function sparkle () {
    if (reduced() || !SET.sparkles || !UI.sparkles) return;
    UI.sparkles.innerHTML = '';
    for (var i = 0; i < 12; i++) { var s = D.createElement('i'); s.style.setProperty('--a', (i * 30 + Math.random() * 18) + 'deg'); s.style.setProperty('--d', (34 + Math.random() * 22) + 'px'); UI.sparkles.appendChild(s); }
    UI.sparkles.classList.remove('go'); void UI.sparkles.offsetWidth; UI.sparkles.classList.add('go');
  }
  function animClass (cls, ms) {
    UI.bubble.classList.remove(cls); void UI.bubble.offsetWidth; UI.bubble.classList.add(cls);
    setTimeout(function () { UI.bubble.classList.remove(cls); }, ms);
  }
  function contextHint () {
    var h = HINTS[PAGE];
    if (h && typeof h === 'object') {
      if (PAGE === 'fileuploadtabview' && isVisible(qs('#uploadNcstFileDialog'))) return h.dialog || h['default'] || '';
      if (PAGE === 'welcome') return h[roleGroup() === 'upload' ? 'upload' : 'default'] || h['default'] || '';
      if (PAGE === 'agenda4all') return h[agendaMode()] || h['default'] || '';
      return h['default'] || '';
    }
    return (typeof h === 'string' ? h : (typeof HINTS['default'] === 'string' ? HINTS['default'] : '')) || '';
  }
  var IDLE = { last: Date.now(), peeked: false, nudges: 0, lastNudge: 0 };
  function touch () { IDLE.last = Date.now(); IDLE.peeked = false; }
  function nudge () {
    IDLE.nudges++; IDLE.lastNudge = Date.now();
    animClass('cp-nudge', 2000); sparkle();
    var hint = contextHint();
    showBadge('<strong>' + esc(U('helpBadgeTitle')) + '</strong><br>' + (hint || esc(U('helpBadgeSub'))), 10000);
  }
  function peek () { animClass('cp-peek', 1300); }
  function idleTick () {
    if (D.hidden || STATE.winOpen || STATE.tourActive || DEMO.active) return;
    var now = Date.now(), idle = now - IDLE.last, c = SET.idle;
    if (idle >= c.nudgeMs && IDLE.nudges < c.maxNudges && now - IDLE.lastNudge >= c.repeatMs) nudge();
    else if (idle >= c.peekMs && idle < c.nudgeMs && !IDLE.peeked) { IDLE.peeked = true; peek(); }
  }
  var _tiltRaf = 0;
  function onMouseMove (e) {
    touch();
    if (reduced() || _tiltRaf) return;
    _tiltRaf = W.requestAnimationFrame(function () {
      _tiltRaf = 0;
      var r = UI.bubble.getBoundingClientRect(), dx = e.clientX - (r.left + r.width / 2), dy = e.clientY - (r.top + r.height / 2), dist = Math.sqrt(dx * dx + dy * dy);
      if (dist < 340) { UI.bubble.style.setProperty('--cp-tx', clamp(dx / 38, -5, 5).toFixed(1) + 'px'); UI.bubble.style.setProperty('--cp-ty', clamp(dy / 38, -5, 5).toFixed(1) + 'px'); }
      else { UI.bubble.style.setProperty('--cp-tx', '0px'); UI.bubble.style.setProperty('--cp-ty', '0px'); }
    });
  }

  /* ═════════════════════════════════════════════════════════════
   *  ACCUEIL APRÈS AUTHENTIFICATION
   * ═════════════════════════════════════════════════════════════ */
  function navType () { try { var n = W.performance.getEntriesByType('navigation')[0]; return n ? n.type : ''; } catch (e) { return ''; } }
  function isFreshLogin () {
    var nt = navType();
    if (nt === 'reload' || nt === 'back_forward') return false;
    if (/login|j_spring_security|authenticate|signin|connexion/i.test(D.referrer || '')) return true;
    if (ssGet(KEYS.seen) === 'u:' + USER) return false;
    var ls = lsGet(KEYS.welcomeTs);
    if (ls) { var p = ls.split('|'); if (p[0] === USER && Date.now() - (+p[1]) < 8 * 3600 * 1000) return false; }
    return true;
  }
  function markWelcomed () { ssSet(KEYS.seen, 'u:' + USER); lsSet(KEYS.welcomeTs, USER + '|' + Date.now()); }
  function welcome () {
    animClass('cp-hello', 1600); sparkle(); openWindow();
    addBotMessage(GREET[roleGroup()] || GREET['default'] || U('welcomeFallback'), null);
    var hint = contextHint();
    if (hint) setTimeout(function () { addBotMessage(ico('bulb', 'cp-ico-inline') + ' ' + hint, null); }, 950);
    setTimeout(function () {
      var cards = cardsForRole();
      if (cards.length) { addBotMessage(U('whatToDo'), null); setTimeout(function () { addCards(cards); setTimeout(function () { addBotMessage('', [U('chipHelp')]); }, 100); }, 700); }
      else addBotMessage(U('whatToDo'), ctxChips());
    }, hint ? 1900 : 1250);
    markWelcomed();
  }
  function returningBadge () {
    setTimeout(function () { if (!STATE.winOpen && !STATE.tourActive) showBadge('<strong>' + esc(U('returnBadgeTitle')) + '</strong><br>' + esc(U('returnBadgeSub')), 6000); }, 1800);
  }

  /* ═════════════════════════════════════════════════════════════
   *  ÉVÉNEMENTS
   * ═════════════════════════════════════════════════════════════ */
  /* suggestions en direct pendant la frappe (titres des meilleures entrées du dictionnaire) */
  var _sugT = 0;
  function updateSuggest () {
    if (!UI.suggest) return;
    var v = UI.input.value.trim();
    UI.suggest.innerHTML = ''; UI.suggest.classList.remove('show');
    if (v.length < 3) return;
    var r = rankKB(v).filter(function (x) { return x.s >= 3; }).slice(0, 3);
    if (!r.length) return;
    r.forEach(function (x) {
      var b = mk('button', 'cp-sug'); b.type = 'button';
      b.innerHTML = ico('search', '', 12) + '<span>' + esc(x.e.t || x.e.id) + '</span>';
      b.addEventListener('click', function () { UI.input.value = ''; hideSuggest(); handleChip(x.e.t || x.e.id, 'kb:' + x.e.id); });
      UI.suggest.appendChild(b);
    });
    UI.suggest.classList.add('show');
  }
  function hideSuggest () { if (UI.suggest) { UI.suggest.innerHTML = ''; UI.suggest.classList.remove('show'); } }
  /* cartes d'actions rapides (accueil) */
  function addCards (cards) {
    if (!UI.msgs || !cards || !cards.length) return;
    var wrap = mk('div', 'cp-cards'); wrap.setAttribute('aria-label', U('cardsAria'));
    cards.forEach(function (c) {
      var b = mk('button', 'cp-card'); b.type = 'button';
      b.innerHTML = '<span class="cp-card-ico">' + ico(c.i || 'bulb', '', 18) + '</span><span class="cp-card-tx"><b>' + esc(c.t) + '</b><small>' + esc(c.d || '') + '</small></span>';
      b.addEventListener('click', function () { handleChip(c.t, c['do']); });
      wrap.appendChild(b);
    });
    UI.msgs.appendChild(wrap); scrollMsgs();
  }
  function cardsForRole () {
    var list = CARDS[roleGroup()] || CARDS['default'] || [];
    return list.filter(function (c) { return (!c.cap || can(c.cap)) && !redundantAction(null, c['do']); }).slice(0, 4);
  }
  function sendMessage () {
    hideSuggest(); var v = UI.input.value.trim(); if (!v) return; UI.input.value = ''; handleQuery(v); }
  function bindEvents () {
    UI.bubble.addEventListener('click', toggleWindow);
    UI.badge.addEventListener('click', function () { openWindow(); });
    UI.winClose.addEventListener('click', closeWindow);
    UI.popClose.addEventListener('click', closeTour);
    UI.btnNext.addEventListener('click', nextStep);
    UI.btnPrev.addEventListener('click', prevStep);
    UI.send.addEventListener('click', sendMessage);
    UI.input.addEventListener('keydown', function (e) { if (e.key === 'Enter') sendMessage(); });
    UI.input.addEventListener('input', function () { clearTimeout(_sugT); _sugT = setTimeout(updateSuggest, 170); });
    D.addEventListener('keydown', function (e) {
      touch();
      var rtl = LANG === 'ar', tg = e.target && e.target.tagName;
      if (DEMO.active && tg !== 'INPUT' && tg !== 'TEXTAREA') {
        if (e.key === ' ') { e.preventDefault(); toggleDemoPause(); return; }
        if (e.key === 'ArrowRight') { demoStep(DEMO.gi + (rtl ? -1 : 1)); return; }
        if (e.key === 'ArrowLeft') { demoStep(DEMO.gi + (rtl ? 1 : -1)); return; }
      }
      if (e.key === 'Escape') { if (DEMO.active) stopDemo(); else if (STATE.tourActive) closeTour(); else if (STATE.winOpen) closeWindow(); }
      else if (STATE.tourActive && e.key === (rtl ? 'ArrowLeft' : 'ArrowRight')) nextStep();
      else if (STATE.tourActive && e.key === (rtl ? 'ArrowRight' : 'ArrowLeft')) prevStep();
    });
    D.addEventListener('click', function (e) {
      var t = e.target;
      if (t && t.closest) {
        if (t.closest('a[href*="logout"]')) { lsSet(KEYS.welcomeTs, ''); ssSet(KEYS.seen, ''); }
        if (DEMO.active && UI.demoStage.classList.contains('open') && !t.closest('.cp-demo-stage') && !t.closest('.cp-window') && !t.closest('.cp-bubble')) {
          if (DEMO._openedAt && Date.now() - DEMO._openedAt < 450) return;
          stopDemo();
        }
      }
    }, true);
    UI.sarrL.addEventListener('click', function () { UI.strip.scrollBy({ left: -140, behavior: 'smooth' }); setTimeout(updateStripArrows, 300); });
    UI.sarrR.addEventListener('click', function () { UI.strip.scrollBy({ left: 140, behavior: 'smooth' }); setTimeout(updateStripArrows, 300); });
    UI.strip.addEventListener('scroll', updateStripArrows, { passive: true });
    W.addEventListener('scroll', function () { touch(); onScrollResize(); }, { passive: true });
    W.addEventListener('resize', onScrollResize, { passive: true });
    D.addEventListener('mousemove', onMouseMove, { passive: true });
    ['mousedown', 'touchstart', 'wheel'].forEach(function (n) { D.addEventListener(n, touch, { passive: true }); });
    if (W.jQuery) W.jQuery(D).on('pfAjaxComplete', function () { if (STATE.tourActive) onScrollResize(); });
  }


  /* ═════════════════════════════════════════════════════════════
   *  THÈME : l'assistant reprend la palette du thème actif du portail
   *  (classe « skin-xxx » sur <body> posée par applySkinJS). Les thèmes
   *  marine/or (taupe, prestige, royal, gold-navy, navy-gold…) gardent la
   *  palette par défaut ; les autres ont leur palette. Extensible via le JSON
   *  (clé « skins ») ou PortailCompanion.setSkin('skin-xxx').
   * ═════════════════════════════════════════════════════════════ */
  var SKINS = {
    'skin-blue':   { n: ['#020D24', '#04193C', '#072A5E', '#0B3E8A', '#1253B5'], a: ['#EAF4FF', '#C9E2FF', '#8EC2FF', '#5AA0F2', '#3A7BCB', '#245596'], g: '#57A2FF' },
    'skin-dark':   { n: ['#07090C', '#0C0F14', '#12171E', '#1B222C', '#262F3B'], a: ['#F7F2E4', '#E9E0C6', '#D3C390', '#B49E5E', '#8E7B3E', '#5F5128'], g: '#8EA6C9' },
    'skin-teal':   { n: ['#021310', '#04201C', '#06312B', '#0A463D', '#0E5E52'], a: ['#E8FCF2', '#C6F3DE', '#92E0BF', '#5CC6A0', '#34A57F', '#1F7A5C'], g: '#3EC9A7' },
    'skin-purple': { n: ['#0E0418', '#170826', '#230D38', '#361655', '#4A2072'], a: ['#FAEFFF', '#EED7FF', '#D9B3F8', '#BC84E8', '#9758CB', '#6C339E'], g: '#A66BFF' },
    'skin-red':    { n: ['#1A0409', '#290710', '#3D0B1A', '#591222', '#771A30'], a: ['#FFF3EC', '#FFE0D0', '#F7BFA6', '#E69A7E', '#C47055', '#92493A'], g: '#FF6B81' }
  };
  var SKIN_N = ['--cp-navy-950', '--cp-navy-900', '--cp-navy-800', '--cp-navy-700', '--cp-navy-600'];
  var SKIN_A = ['--cp-gold-100', '--cp-gold-200', '--cp-gold-300', '--cp-gold-400', '--cp-gold-500', '--cp-gold-700'];
  var SKIN_X = ['--cp-blue-glow', '--cp-gold-rgb', '--cp-n950-rgb', '--cp-n900-rgb', '--cp-glow-rgb'];
  var _skinKey = null;
  function detectSkin () {
    if (W.CP_SKIN) return String(W.CP_SKIN).toLowerCase();
    var s = [D.body && D.body.className, D.documentElement.className, D.body && D.body.getAttribute('data-skin'), D.documentElement.getAttribute('data-skin'), D.documentElement.getAttribute('data-theme')].join(' ');
    var m = s.match(/skin-[a-z0-9-]+/i);
    return m ? m[0].toLowerCase() : '';
  }
  function hexRgb (h) { h = String(h).replace('#', ''); return parseInt(h.slice(0, 2), 16) + ' ' + parseInt(h.slice(2, 4), 16) + ' ' + parseInt(h.slice(4, 6), 16); }
  function applySkin () {
    var k = detectSkin();
    if (k === _skinKey) return;
    _skinKey = k;
    var st = D.documentElement.style, p = SKINS[k];
    SKIN_N.concat(SKIN_A, SKIN_X).forEach(function (n) { st.removeProperty(n); });
    if (!p) return;                                          /* thème marine/or : palette par défaut */
    p.n.forEach(function (v, i) { st.setProperty(SKIN_N[i], v); });
    p.a.forEach(function (v, i) { st.setProperty(SKIN_A[i], v); });
    st.setProperty('--cp-blue-glow', p.g); st.setProperty('--cp-gold-rgb', hexRgb(p.a[2]));
    st.setProperty('--cp-n950-rgb', hexRgb(p.n[0])); st.setProperty('--cp-n900-rgb', hexRgb(p.n[1])); st.setProperty('--cp-glow-rgb', hexRgb(p.g));
  }
  function watchSkin () {
    try {
      var mo = new W.MutationObserver(function () { applySkin(); });
      [D.body, D.documentElement].forEach(function (t) { if (t) mo.observe(t, { attributes: true, attributeFilter: ['class', 'data-skin', 'data-theme'] }); });
    } catch (e) { /* noop */ }
  }
  /* ═════════════════════════════════════════════════════════════
   *  INIT
   * ═════════════════════════════════════════════════════════════ */
  var _inited = false;
  function init () {
    if (_inited) return; _inited = true;
    CTX = detectCtx(); PAGE = pageKey(); LANG = detectLang();
    detectRoles(); applySkin(); watchSkin(); buildDOM(); bindEvents(); ensureLogo();
    var hadPending = !!(ssGet(KEYS.pendTour) || ssGet(KEYS.pendAct));
    resumePending(); resumePendingAct();
    loadDictionary();
    setInterval(idleTick, 2000);
    W.addEventListener('load', function () { PAGE = pageKey(); detectRoles(); applySkin(); buildStrip(); });
    whenDict(function () {
      applyUi(); ensureLogo();
      if (hadPending) return;
      if (SET.autoOpen && isFreshLogin()) setTimeout(welcome, 600); else returningBadge();
    }, 3500);
  }

  /* ═════════════════════════════════════════════════════════════
   *  API PUBLIQUE
   * ═════════════════════════════════════════════════════════════ */
  W.PortailCompanion = {
    __v5: true, version: VERSION,
    init: init, open: function () { openWindow(); }, close: function () { closeWindow(); },
    query: function (t) { openWindow(); handleQuery(t); },
    startTour: startTour, startDemo: startDemo, roles: ROLES, can: can, roleLabel: roleLabel,
    lang: function () { return LANG; },
    setSkin: function (k) { W.CP_SKIN = k; _skinKey = null; applySkin(); },
    skin: function () { return _skinKey; },
    unanswered: function () {
      var a = []; try { a = JSON.parse(lsGet('cp_unanswered') || '[]'); } catch (e) { a = []; }
      if (W.console && console.table) console.table(a);
      return a;
    },
    clearUnanswered: function () { lsSet('cp_unanswered', '[]'); },
    setLogo: function (u) { SET.logo = u; _logo = null; ensureLogo(); },
    addKB: function (e) { if (e && e.id) upsert(KB, compileEntry(e)); },
    loadKB: function (obj, overlay) { var ok = applyDictionary(obj, overlay); recompileAll(); return ok; },
    addTour: function (id, t) { ALL_TOURS[id] = t; buildStrip(); },
    nudge: nudge, welcome: welcome,
    diag: function () {
      var info = { version: VERSION, lang: LANG, ctx: CTX, page: PAGE, user: USER, role: roleLabel(), roles: ROLES,
        dictionary: { loaded: DICT.loaded, url: DICT.url, overlay: DICT.overlay, version: DICT.version, entries: KB.length, intents: INTENTS.length }, tried: DICT.diag };
      if (W.console) console.log('[Companion] diagnostic', info);
      return info;
    }
  };

  if (D.readyState === 'loading') D.addEventListener('DOMContentLoaded', init); else init();

}(window, document));
