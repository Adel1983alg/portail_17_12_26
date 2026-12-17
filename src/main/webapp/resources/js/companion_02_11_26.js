/**
 * ═══════════════════════════════════════════════════════════════════
 *  PORTAIL BA — COMPANION v5.0  (Navy / Gold Premium)
 *
 *  • Dictionnaire 100 % externe : companion-data.json (le JS ne garde
 *    qu'un mini-secours pour ne jamais être muet si le JSON est absent).
 *  • Chargement JSON robuste (suffixe .xhtml JSF, <meta>, inline, diag).
 *  • Moteur de langue : accents, fautes de frappe, synonymes, racines.
 *  • Rôles lus sur les marqueurs Spring Security [data-cp-role].
 *  • Actions réelles : navigation, recherche, secteur, banque, année,
 *    mois, filtre couleur, thème, messagerie, chat, profil…
 *  • Médaillon animé + « sursaut » après inactivité + ouverture auto
 *    juste après l'authentification.
 *  100 % hors-ligne : zéro CDN.
 * ═══════════════════════════════════════════════════════════════════ */
(function (W, D) {
  'use strict';
  if (W.PortailCompanion && W.PortailCompanion.__v5) { return; }

  var VERSION = '5.0';
  var KEYS = {
    seen: 'cp_seen_v5', tours: 'cp_done_tours', pendTour: 'cp_pending_tour',
    pendAct: 'cp_pending_act', roles: 'cp_roles_v5', resuming: 'cp_resuming',
    welcomeTs: 'cp_last_welcome'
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

  /* ───────────── contexte (chemin d'application) ───────────── */
  function detectCtx () {
    var list = qsa('script[src],link[href]'), i, u, m;
    for (i = 0; i < list.length; i++) {
      u = list[i].getAttribute('src') || list[i].getAttribute('href') || '';
      m = u.match(/^((?:https?:)?\/\/[^\/]+)?([^?#]*?)\/javax\.faces\.resource\//);
      if (m) return m[2] || '';
    }
    var lo = qs('a[href*="/logout"]');
    if (lo) {
      var h = (lo.getAttribute('href') || '').split('?')[0];
      var mm = h.match(/^(?:https?:\/\/[^\/]+)?(.*)\/logout/);
      if (mm) return mm[1] || '';
    }
    var seg = (W.location.pathname.match(/^\/([^\/]+)\//) || [])[1];
    if (seg && !/^(user|admin|bank|index|login|resources)$/i.test(seg) && !/\.(xhtml|jsf|faces)$/i.test(seg)) return '/' + seg;
    return '';
  }
  var CTX = '';
  function pageKey () {
    var p = (W.location.pathname.split('/').pop() || '');
    return p.replace(/\.(xhtml|jsf|faces|ba)$/i, '').toLowerCase();
  }
  var PAGE = pageKey();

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

  function logoCandidates () {
    var out = [], seen = {};
    function add (u) { if (u && !seen[u]) { seen[u] = 1; out.push(u); } }
    qsa('img.logo, img[src*="logo_full"], img[src*="IMG/logo"]').forEach(function (im) {
      if (/(^|\s)cp-/.test(im.className || '')) return;
      add(im.currentSrc || im.src);
    });
    add(CTX + '/javax.faces.resource/IMG/logo_full.png.xhtml?ln=images');
    add(CTX + '/javax.faces.resource/IMG/logo_full.png?ln=images');
    add(CTX + '/javax.faces.resource/images/IMG/logo_full.png.xhtml');
    add(CTX + '/resources/images/IMG/logo_full.png');
    add(LOGO_SVG_FALLBACK);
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
  /* listes identiques à celles des pages JSF (sec:authorize) */
  var INTERNAL_ROLES = ['VALIDER_FILES', 'CONSULTBP', 'CONSULTDGE', 'CONSULTDGIG', 'CONSULTFILES', 'METIER'];
  var AGENDA_ROLES = ['CONSULTDGE', 'CONSULTDGIG', 'UPLOAD', 'EDITCOMPLEMENT', 'CONSULTBP', 'MANAGER_BANK', 'VALIDER_FILES', 'CONSULTFILES', 'METIER'];
  var FILES_ROLES = ['UPLOAD', 'EDITCOMPLEMENT', 'CONSULT'];
  var ROLE_LABELS = {
    BIGBOSS: 'Administrateur', VALIDER_FILES: 'Valideur', UPLOAD: 'Déposant', METIER: 'Métier',
    CONSULTDGE: 'Consultation DGE', CONSULTDGIG: 'Consultation DGIG', CONSULTBP: 'Consultation BP',
    CONSULTFILES: 'Consultation fichiers', CONSULT: 'Consultant', EDITCOMPLEMENT: 'Compléments',
    MANAGER_BANK: 'Responsable banque', BANK_MANAGER: 'Responsable banque', ADD_BP: 'Balance de paiement',
    ADD_EVENTS: 'Événements'
  };
  var ROLE_ORDER = ['BIGBOSS', 'VALIDER_FILES', 'UPLOAD', 'METIER', 'CONSULTDGE', 'CONSULTDGIG', 'CONSULTBP',
    'CONSULTFILES', 'CONSULT', 'EDITCOMPLEMENT', 'MANAGER_BANK', 'BANK_MANAGER', 'ADD_BP', 'ADD_EVENTS'];
  var USER = '';

  function anyRole (list) { return list.some(function (r) { return ROLES[r]; }); }

  function detectRoles () {
    ROLE_NAMES.forEach(function (r) { ROLES[r] = false; });
    var u = qs('[id$="us99"]'); USER = u ? (u.value || '') : '';
    var marks = qsa('[data-cp-role]');
    if (marks.length) {                      /* source de vérité */
      marks.forEach(function (m) {
        var n = (m.getAttribute('data-cp-role') || '').toUpperCase();
        if (ROLES.hasOwnProperty(n)) ROLES[n] = true;
      });
      ssSet(KEYS.roles, JSON.stringify({ u: USER, r: ROLES }));
      return;
    }
    var cache = null;                        /* pages sans top-bar : cache de la même personne */
    try { cache = JSON.parse(ssGet(KEYS.roles) || 'null'); } catch (e) { cache = null; }
    if (cache && cache.r && (!USER || !cache.u || cache.u === USER)) {
      Object.keys(cache.r).forEach(function (k) { if (ROLES.hasOwnProperty(k)) ROLES[k] = !!cache.r[k]; });
      return;
    }
    /* dernier recours : déduction par le menu */
    if (qs('a[href*="poolMetrics"], a[href*="listOrganisme"]')) ROLES.BIGBOSS = true;
    if (qs('a[href*="fileUploadTabView"]')) ROLES.UPLOAD = true;
  }

  function agendaMode () {                   /* 'internal' = cartes banques, 'upload' = ses propres dépôts */
    if (qs('.ba-orgs')) return 'internal';
    if (qs('.ba-hero')) return 'upload';
    return anyRole(INTERNAL_ROLES) && !ROLES.UPLOAD ? 'internal' : 'upload';
  }

  function can (cap) {
    switch (cap) {
      case 'upload': return ROLES.UPLOAD;
      case 'files': case 'downloadCanevas': case 'download': return anyRole(FILES_ROLES);
      case 'agenda': return anyRole(AGENDA_ROLES) || !!qs('a[href*="agenda4all"]');
      case 'internal': case 'selectBank': return anyRole(INTERNAL_ROLES);
      case 'validate': return ROLES.VALIDER_FILES;
      case 'admin': return ROLES.BIGBOSS;
      case 'bp': return ROLES.ADD_BP;
      case 'bankManager': return ROLES.BANK_MANAGER;
      default: return true;
    }
  }
  function roleLabel () {
    for (var i = 0; i < ROLE_ORDER.length; i++) if (ROLES[ROLE_ORDER[i]]) return ROLE_LABELS[ROLE_ORDER[i]];
    return 'Utilisateur';
  }
  function roleGroup () {
    if (ROLES.BIGBOSS) return 'admin';
    if (ROLES.UPLOAD) return 'upload';
    if (anyRole(INTERNAL_ROLES)) return 'internal';
    return 'default';
  }

  /* ═════════════════════════════════════════════════════════════
   *  MOTEUR DE LANGUE
   *  Normalisation accents/casse/apostrophes, racines légères,
   *  groupes de synonymes (JSON), expressions, tolérance 1 faute.
   * ═════════════════════════════════════════════════════════════ */
  function foldAccents (s) {
    s = String(s == null ? '' : s);
    try { return s.normalize('NFD').replace(/[\u0300-\u036f]/g, ''); } catch (e) { return s; }
  }
  function norm (s) {
    return foldAccents(String(s == null ? '' : s).toLowerCase()).replace(/œ/g, 'oe').replace(/æ/g, 'ae')
      .replace(/[’'`´‘]/g, ' ').replace(/[^a-z0-9\u0600-\u06ff\s]/g, ' ').replace(/\s+/g, ' ').trim();
  }
  var SUF = /(issements|issement|ations|ation|ements|ement|ments|ment|euses|euse|eurs|eur|ances|ance|ences|ence|ions|ion|aient|ait|ant|ent|ees|ee|es|er|ez|ir|s|x|e)$/;
  function stem (w) {
    if (w.length < 4 || /[^a-z0-9]/.test(w)) return w;
    var r = w.replace(SUF, '');
    return r.length >= 3 ? r : w;
  }
  var STOP_DEFAULT = ['le', 'la', 'les', 'l', 'un', 'une', 'des', 'du', 'de', 'd', 'et', 'ou', 'a', 'au', 'aux', 'en', 'je', 'j', 'tu',
    'il', 'elle', 'on', 'nous', 'vous', 'mon', 'ma', 'mes', 'ton', 'ta', 'tes', 'son', 'sa', 'ses', 'ce', 'cet', 'cette', 'ces', 'pour',
    'par', 'sur', 'dans', 'que', 'qui', 'quoi', 'est', 'sont', 'etre', 'suis', 'me', 'm', 'moi', 'te', 'se', 's', 'y', 'ne', 'n', 'pas',
    'plus', 'si', 'svp', 'stp', 'plait', 'the', 'of', 'to', 'is', 'my', 'it', 'peux', 'peut', 'veux', 'voudrais', 'souhaite', 'besoin',
    'faut', 'faire', 'fait', 'dois', 'doit', 'comment', 'quand', 'alors', 'donc', 'car', 'mais', 'avec', 'sans', 'entre', 'vers', 'chez'];
  var STOP = {}, SYNMAP = {}, PHR = [];

  function setStop (list) { STOP = {}; (list || STOP_DEFAULT).forEach(function (w) { STOP[norm(w)] = 1; }); }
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
  function foldRx (rx) {
    try { return new RegExp(foldAccents(rx.source), 'i'); } catch (e) { return null; }
  }
  function toRx (p) {
    if (p instanceof RegExp) return foldRx(p);
    try { return new RegExp(foldAccents(String(p)), 'i'); }
    catch (e) { if (W.console) console.warn('[Companion] motif ignoré (regex invalide) :', p); return null; }
  }
  function compileList (list) { return (list || []).map(toRx).filter(Boolean); }

  /* ═════════════════════════════════════════════════════════════
   *  DICTIONNAIRE  (tout vient du JSON ; mini-secours ci-dessous)
   * ═════════════════════════════════════════════════════════════ */
  var KB = [], INTENTS = [];
  var SET = { contactEmail: 'belattar@bank-of-algeria.dz', maxMo: 50, formats: '.xlsx, .csv, .pdf', minScore: 6,
    idle: { peekMs: 14000, nudgeMs: 32000, repeatMs: 75000, maxNudges: 3 }, autoOpen: true };
  var ROUTES = {
    upload: { path: '/user/fileUploadTabView', cap: 'upload', label: 'Téléverser' },
    agenda: { path: '/user/agenda4all', cap: 'agenda', label: 'Agenda' },
    download: { path: '/user/downloadFiles', cap: 'files', label: 'Téléchargements' },
    password: { path: '/user/changeUserPassword', label: 'Mot de passe' },
    home: { path: '/index', label: 'Accueil' }
  };
  var CHIPACT = {
    'Aller à la page Upload': 'go:upload', "Aller à l'agenda": 'go:agenda', 'Voir mes dépôts': 'go:agenda',
    'Modifier mon profil': 'act:profil', 'Accéder au profil': 'act:profil', 'Modifier mot de passe': 'go:password',
    'Lancer la démo': 'demo:auto', 'Visite guidée complète': 'tours', 'Autre visite': 'tours', 'Fermer': 'close'
  };
  var HINTS = {}, GREET = {}, CTXCHIPS = {}, DEFCHIPS = [];

  var DICT = { loaded: false, version: null, url: null, diag: [], entries: 0 };
  var FALLBACK = {
    version: 'secours',
    kb: [
      { id: 'help_general', kw: ['aide', 'bonjour', 'salut', 'menu'],
        kx: ['^aide$', '^bonjour', '^salut', '^bonsoir'],
        r: "Bonjour ! Je suis l'assistant du <strong>Portail Banque d'Algérie</strong>. Le dictionnaire détaillé n'est pas chargé (voir la console : <code>PortailCompanion.diag()</code>), mais je peux encore vous guider avec les <strong>visites</strong> et ouvrir les pages." },
      { id: 'general_error', kw: ['erreur', 'bug', 'probleme'],
        r: "En cas d'erreur : rafraîchissez (F5), videz le cache, puis contactez <a href=\"mailto:{{email}}\">{{email}}</a> avec une capture d'écran." },
      { id: 'profile_password', kw: ['password', 'profil'],
        r: 'Cliquez sur votre nom en haut à droite : le menu propose <strong>Changer mot de passe</strong> et <strong>Déconnexion</strong>.' }
    ],
    intents: []
  };

  function fill (html) {
    return String(html == null ? '' : html)
      .replace(/\{\{role\}\}/g, roleLabel())
      .replace(/\{\{user\}\}/g, USER || '')
      .replace(/\{\{email\}\}/g, SET.contactEmail)
      .replace(/\{\{maxMo\}\}/g, SET.maxMo)
      .replace(/\{\{formats\}\}/g, SET.formats);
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
  function rebuildLang (d) {
    if (d.stopwords) setStop(d.stopwords);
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
  function mergeObj (dst, src) { Object.keys(src || {}).forEach(function (k) { dst[k] = src[k]; }); }

  function applyDictionary (d) {
    if (!d || typeof d !== 'object') return false;
    rebuildLang(d);                         /* langue d'abord : les kw en dépendent */
    if (d.settings) {
      var s = d.settings;
      if (s.contactEmail) SET.contactEmail = s.contactEmail;
      if (s.limits) { if (s.limits.maxMo) SET.maxMo = s.limits.maxMo; if (s.limits.formats) SET.formats = s.limits.formats; }
      if (s.idle) mergeObj(SET.idle, s.idle);
      if (s.minScore) SET.minScore = s.minScore;
      if (s.autoOpen === false) SET.autoOpen = false;
    }
    if (d.routes) mergeObj(ROUTES, d.routes);
    if (d.chipActions) mergeObj(CHIPACT, d.chipActions);
    if (d.pageHints) mergeObj(HINTS, d.pageHints);
    if (d.greetings) mergeObj(GREET, d.greetings);
    if (d.contextChips) mergeObj(CTXCHIPS, d.contextChips);
    if (d.defaultChips) DEFCHIPS = d.defaultChips;
    (d.kb || []).forEach(function (e) { if (e && e.id) { upsert(KB, compileEntry(e)); } });
    (d.intents || []).forEach(function (e) {
      if (e && e.id) { e.kxc = compileList(e.kx); upsert(INTENTS, e); }
    });
    /* les entrées déjà compilées avant l'arrivée des synonymes sont recompilées */
    KB.forEach(function (e) {
      e.kwc = (e.kw || []).map(function (x) { var t = tokenize(x); return t.length ? t : null; }).filter(Boolean);
    });
    DICT.entries = KB.length;
    return true;
  }

  /* ── localisation du JSON ── */
  function kbUrls () {
    var urls = [], seen = {};
    function add (u) { if (u && !seen[u]) { seen[u] = 1; urls.push(u); } }
    var meta = qs('meta[name="cp-kb-url"]');
    if (meta) add(meta.getAttribute('content'));
    if (W.CP_KB_URL) add(W.CP_KB_URL);
    /* 1) Dérivé de NOTRE propre <script> : on garde le suffixe JSF (.xhtml, ?ln=…) */
    qsa('script[src]').forEach(function (s) {
      var src = s.getAttribute('src') || '';
      if (/companion(\.min)?\.js/.test(src)) {
        add(s.src.replace(/companion(\.min)?\.js/, 'companion-data.json'));
        add(s.src.replace(/companion(\.min)?\.js(\.[a-z]+)?/, 'companion-data.json'));
      }
    });
    /* 2) Emplacements usuels */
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
      x.open('GET', url, true);
      x.timeout = 7000;
      x.onreadystatechange = function () { if (x.readyState === 4) end(x.status, x.responseText || ''); };
      x.ontimeout = function () { end(0, ''); };
      x.onerror = function () { end(0, ''); };
      x.send();
    } catch (e) { end(0, ''); }
  }
  function parseDict (txt) {
    txt = String(txt || '').replace(/^\uFEFF/, '').trim();
    if (!txt) throw new Error('réponse vide');
    if (txt.charAt(0) !== '{') throw new Error('ce n\'est pas du JSON (page HTML ? 404 ou redirection login)');
    var d = JSON.parse(txt);
    if (!d || (!d.kb && !d.intents)) throw new Error('JSON sans clé « kb »');
    return d;
  }

  var _dictWaiters = [], _dictFinished = false;
  function dictFinished (ok) {
    _dictFinished = true;
    if (!ok && W.console) {
      console.warn('[Companion] Dictionnaire companion-data.json introuvable → mode secours.\n' +
        'Solution : placer le fichier à côté de companion.js (resources/js/) ou ajouter dans le template :\n' +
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
    setTimeout(function () { once(DICT.loaded); }, maxMs || 2500);
  }
  function loadDictionary () {
    /* variante « inline » : <script type="application/json" id="cp-kb-inline"> */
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
          dictFinished(true);
        } catch (e) { DICT.diag.push({ url: u, status: st, error: String(e.message || e) }); next(); }
      });
    })();
  }

  /* ═════════════════════════════════════════════════════════════
   *  RECHERCHE DE RÉPONSE
   * ═════════════════════════════════════════════════════════════ */
  function scoreEntry (e, lo, qt, qset) {
    var s = 0, i, j, k, m;
    var kmax = 0, ksum = 0;                 /* meilleur motif plein tarif, les autres à 30 % (anti-doublons) */
    for (i = 0; i < (e.kxc || []).length; i++) {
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
        if (t.length >= 5) {
          for (k = 0; k < qt.length; k++) { if (qt[k].length >= 5 && lev(t, qt[k], 1) <= 1) { hit = true; break; } }
        }
        if (hit) { sum += t.length * 0.6; continue; }
        all = false; break;
      }
      if (all) s += sum * 2 + (ph.length > 1 ? 3 : 0);
    }
    if (s > 0) {
      s *= (e.w || 1);
      if (e.pages && e.pages.indexOf(PAGE) > -1) s *= 1.25;
    }
    return s;
  }
  function entryAllowed (e) {
    if (!e.rolesRequired || !e.rolesRequired.length) return true;
    return e.rolesRequired.some(function (r) { return ROLES[r]; });
  }
  function isQuestion (lo) {
    return /^(comment|pourquoi|qu est|quel|quelle|quels|quelles|c est quoi|que signifie|signification|explique|expliquer|expliquez|a quoi|est ce|qui peut|puis je|peut on|peux tu|dis moi|how|what|why)\b/.test(lo);
  }
  function findAnswer (text) {
    var lo = norm(text);
    if (!lo) return { type: 'fallback' };
    if (/^(merci( beaucoup| bien)?|ok( merci)?|okay|d accord|dac|super|parfait|top|genial|bravo|cool|nickel|thanks|thank you|choukran|shukran)$/.test(lo)) return { type: 'thanks' };
    if (/^(fermer|ferme|fermer l assistant|close)$/.test(lo)) return { type: 'close' };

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

    var qt = tokenize(text), qset = {};
    qt.forEach(function (t) { qset[t] = 1; });
    var ranked = [];
    for (i = 0; i < KB.length; i++) {
      if (!entryAllowed(KB[i])) continue;
      var s = scoreEntry(KB[i], lo, qt, qset);
      if (s > 0) ranked.push({ e: KB[i], s: s });
    }
    ranked.sort(function (a, b) { return b.s - a.s; });
    if (ranked.length && ranked[0].s >= SET.minScore) return { type: 'kb', entry: ranked[0].e, alt: ranked.slice(1, 3) };
    if (ranked.length) return { type: 'suggest', list: ranked.slice(0, 3).map(function (r) { return r.e; }) };
    return { type: 'fallback' };
  }

  /* ═════════════════════════════════════════════════════════════
   *  ÉTAT & MESSAGES (déclarés ici car utilisés par les actions)
   * ═════════════════════════════════════════════════════════════ */
  var UI = {};
  var STATE = { winOpen: false, tourActive: false, tourId: null, stepIndex: 0, steps: [], dir: 1, openedDialog: false };
  var DEMO = { active: false, id: null, timer: null, gi: 0 };

  function scrollMsgs () { setTimeout(function () { if (UI.msgs) UI.msgs.scrollTop = UI.msgs.scrollHeight; }, 60); }

  function makeChips (chips) {
    var wrap = mk('div', 'cp-chips');
    chips.forEach(function (c) {
      var label = typeof c === 'string' ? c : c.t, act = typeof c === 'string' ? null : c['do'];
      var b = mk('button', 'cp-chip'); b.type = 'button'; b.textContent = label;
      b.addEventListener('click', function () { handleChip(label, act); });
      wrap.appendChild(b);
    });
    return wrap;
  }
  function addBotMessage (html, chips) {
    if (!UI.msgs) return;
    var typing = mk('div', 'cp-typing', '<span></span><span></span><span></span>');
    UI.msgs.appendChild(typing); scrollMsgs();
    setTimeout(function () {
      if (typing.parentNode) typing.parentNode.removeChild(typing);
      UI.msgs.appendChild(mk('div', 'cp-msg bot', fill(html)));
      if (chips && chips.length) UI.msgs.appendChild(makeChips(chips));
      scrollMsgs();
    }, 520);
  }
  function addUserMessage (text) {
    if (!UI.msgs) return;
    var m = mk('div', 'cp-msg user'); m.textContent = text; UI.msgs.appendChild(m); scrollMsgs();
  }
  function say (html, chips) { addBotMessage(html, chips === undefined ? ctxChips() : chips); }

  /* ═════════════════════════════════════════════════════════════
   *  PUCES (chips) selon page + rôle
   * ═════════════════════════════════════════════════════════════ */
  function ctxKey () {
    if (PAGE === 'fileuploadtabview') return 'upload';
    if (PAGE === 'agenda4all') return 'agenda:' + agendaMode();
    if (PAGE === 'downloadfiles') return 'download';
    return 'default:' + roleGroup();
  }
  function ctxChips () {
    var set = CTXCHIPS[ctxKey()] || CTXCHIPS['default'] || null;
    if (set && set.length) return set.slice();
    return defaultChips();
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
    if (can('upload')) out.push('Déposer un fichier', 'Lancer la démo');
    if (can('agenda')) out.push('Voir mes dépôts');
    out.push('Modifier mon profil', 'Aide');
    return out;
  }

  /* ═════════════════════════════════════════════════════════════
   *  NAVIGATION
   * ═════════════════════════════════════════════════════════════ */
  function routeSeg (r) { return r.path.split('/').pop().toLowerCase().replace(/\.xhtml$/, ''); }
  function routeUrl (r) {
    var seg = r.path.split('/').pop().replace(/\.xhtml$/, '');
    var a = qs('a[href*="/' + seg + '"]:not([href^="mailto"])') || qs('a[href*="' + seg + '"]:not([href^="mailto"])');
    if (a && a.href && a.getAttribute('href') !== '#') return a.href;
    return CTX + r.path.replace(/\.xhtml$/, '') + '.xhtml';
  }
  function deny (r) {
    say(r && r.cap === 'upload'
      ? 'Votre profil <strong>{{role}}</strong> ne permet pas de <strong>téléverser</strong> des fichiers. Vous pouvez consulter et télécharger depuis l\'<strong>agenda</strong>.'
      : 'Cette page n\'est pas disponible pour votre profil <strong>{{role}}</strong>.');
  }
  function goRoute (key) {
    var r = ROUTES[key];
    if (!r) { say('Je ne connais pas cette page.'); return; }
    if (r.cap && !can(r.cap)) { deny(r); return; }
    if (PAGE === routeSeg(r)) { say('Vous êtes déjà sur la page <strong>' + (r.label || '') + '</strong>.'); return; }
    addBotMessage('Je vous emmène vers <strong>' + (r.label || key) + '</strong>…', []);
    setTimeout(function () { W.location.href = routeUrl(r); }, 750);
  }
  /* true si on est déjà sur la page ; sinon planifie l'action après navigation */
  function needPage (key, fn, text) {
    var r = ROUTES[key];
    if (PAGE === routeSeg(r)) return true;
    if (r.cap && !can(r.cap)) { deny(r); return false; }
    ssSet(KEYS.pendAct, JSON.stringify({ fn: fn, text: text || '' }));
    addBotMessage('Cette action se fait sur la page <strong>' + r.label + '</strong> : je vous y emmène, puis je continue.', []);
    setTimeout(function () { W.location.href = routeUrl(r); }, 850);
    return false;
  }
  function resumePendingAct () {
    var raw = ssGet(KEYS.pendAct);
    if (!raw) return;
    ssSet(KEYS.pendAct, '');
    var p; try { p = JSON.parse(raw); } catch (e) { return; }
    if (!p || !ACT[p.fn]) return;
    setTimeout(function () { openWindow(); ACT[p.fn](p.text || '', true); }, 1300);
  }

  /* ═════════════════════════════════════════════════════════════
   *  EXTRACTION D'ENTITÉS (banque, année, mois, couleur, terme)
   * ═════════════════════════════════════════════════════════════ */
  var MONTHS = [['janv', 'janvier', 'jan', 'january'], ['fev', 'fevr', 'fevrier', 'feb', 'february'], ['mars', 'mar', 'march'],
    ['avr', 'avril', 'apr', 'april'], ['mai', 'may'], ['juin', 'jun', 'june'], ['juil', 'juillet', 'jul', 'july'],
    ['aout', 'aug', 'august'], ['sept', 'septembre', 'sep', 'september'], ['oct', 'octobre', 'october'],
    ['nov', 'novembre', 'november'], ['dec', 'decembre', 'december']];
  var MONTH_FR = ['janvier', 'février', 'mars', 'avril', 'mai', 'juin', 'juillet', 'août', 'septembre', 'octobre', 'novembre', 'décembre'];
  var GENERIC = {};
  ('ouvr ouvrir ouvre aller va affich afficher montr montrer select selectionn chois choisi cherch chercher recherch rechercher trouv trouver ' +
   'banqu organism rapport fichier secteur onglet categor annee mois code nom libelle filtr filtrer mett mettre voir svp plait ' +
   'liste lister toutes tous tout lance lancer donne donner veux voudrais cliqu cliquer clique sur dans pour moi la le les l un une du des de d ' +
   'agenda calendrier depot depos pastill couleur theme').split(' ').forEach(function (w) { GENERIC[w] = 1; GENERIC[stem(w)] = 1; });

  function monthOf (lo) {
    var parts = lo.split(' '), i, m;
    for (i = 0; i < parts.length; i++) for (m = 0; m < 12; m++) if (MONTHS[m].indexOf(parts[i]) > -1) return m + 1;
    return 0;
  }
  function colorOf (lo) {
    if (/\b(rouge|rouges|red|rejet\w*|refus\w*)\b/.test(lo)) return 'red';
    if (/\b(vert|verts|verte|vertes|green|trait\w*|valid\w*|accept\w*)\b/.test(lo)) return 'green';
    if (/\b(bleu|bleus|bleue|blue|attente|televers\w*)\b/.test(lo)) return 'blue';
    return '';
  }
  function yearOf (lo) { var m = lo.match(/\b(19|20)\d\d\b/); return m ? m[0] : ''; }
  function keywords (text) {
    return String(text || '').split(/\s+/).map(function (w) { return { raw: w.replace(/^[\s"'«»(]+|[\s"'«»),.;:!?]+$/g, ''), n: norm(w) }; })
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

  /* ═════════════════════════════════════════════════════════════
   *  ACTIONS (exécutées pour l'utilisateur)
   * ═════════════════════════════════════════════════════════════ */
  var ACT = {
    mail: function () {
      if (W.BAMail && W.BAMail.open) { W.BAMail.open(); say('J\'ouvre la <strong>messagerie BA</strong> ✉️'); }
      else if (clickEl(qs('.sh-mail'))) say('J\'ouvre la <strong>messagerie BA</strong> ✉️');
      else say('La messagerie n\'est pas disponible sur cette page.');
    },
    chat: function () {
      var a = qs('.sh-chat');
      if (a) { a.click(); say('Le <strong>chat</strong> est ouvert 💬'); }
      else say('Le chat n\'est pas activé pour votre compte.');
    },
    profil: function () {
      if (clickEl(qs('.sh-user-btn, li.user-menu > a'))) say('Voici votre <strong>menu personnel</strong> : <em>Changer mot de passe</em> et <em>Déconnexion</em> s\'y trouvent.');
      else say('Cliquez sur votre nom en haut à droite pour ouvrir le menu personnel.');
    },
    theme: function () {
      if (clickEl(qs('.skin-switcher-btn'))) say('La <strong>palette de thèmes</strong> est ouverte 🎨 — dites-moi lequel vous voulez (ex. « thème sombre »).');
      else say('Le sélecteur de thème n\'est pas disponible ici.');
    },
    setTheme: function (text) {
      var items = qsa('.sw-item');
      if (!items.length) { say('Le sélecteur de thème n\'est pas disponible ici.'); return; }
      var lo = norm(text), best = null, bs = 0;
      items.forEach(function (it) {
        var nm = norm((qs('.sw-item-name', it) || it).textContent), sc = 0;
        if (nm && lo.indexOf(nm) > -1) sc += 8;
        nm.split(' ').forEach(function (t) { if (t.length > 2 && lo.indexOf(t) > -1) sc += t.length; });
        if (sc > bs) { bs = sc; best = it; }
      });
      if (best && bs >= 3) {
        var label = (qs('.sw-item-name', best) || best).textContent;
        best.click(); say('Thème <strong>' + label + '</strong> appliqué ✨');
      } else {
        var chips = items.map(function (it) { var n = (qs('.sw-item-name', it) || it).textContent; return { t: n, 'do': 'act:setTheme:' + n }; });
        say('Quel thème souhaitez-vous ?', chips);
      }
    },
    logout: function () {
      lsSet(KEYS.welcomeTs, ''); ssSet(KEYS.seen, '');
      addBotMessage('Déconnexion en cours… à bientôt 👋', []);
      setTimeout(function () { W.location.href = CTX + '/logout'; }, 700);
    },
    top: function () { W.scrollTo({ top: 0, behavior: reduced() ? 'auto' : 'smooth' }); say('Retour en haut de la page ⬆️'); },


    /* dispatch selon la page / le rôle */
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
    uploadSearch: function (text, resumed) {
      if (!needPage('upload', 'uploadSearch', text)) return;
      var inp = qs('#fuSearchInput'), term = searchTerm(text);
      if (!inp) { say('Le champ de recherche de rapports n\'est pas disponible.'); return; }
      flash(qs('#fuSearch')); inp.focus();
      if (term) { setInput(inp, term); say('Je cherche « <strong>' + term + '</strong> » dans les rapports. Cliquez sur le résultat voulu pour ouvrir le dépôt.'); }
      else say('J\'ai placé le curseur dans la <strong>recherche</strong>. Tapez le nom ou le code du rapport <small>(raccourci : touche <kbd>/</kbd>)</small>.');
    },
    uploadSector: function (text) {
      if (!needPage('upload', 'uploadSector', text)) return;
      var idx = qsa('.fu-idx'), seen = {}, secs = [];
      idx.forEach(function (n) {
        var tab = n.getAttribute('data-tab'), nat = (qs('.x-nat', n) || {}).textContent || '';
        if (!seen[tab]) { seen[tab] = 1; secs.push({ tab: +tab, name: nat }); }
      });
      var pick = bestMatch(secs, text, function (s) { return [s.name]; });
      if (!pick) {
        say('Quel <strong>secteur</strong> ?', secs.slice(0, 8).map(function (s) { return { t: s.name, 'do': 'act:uploadSector:' + s.name }; }));
        return;
      }
      try { W.PF('tabNat').select(pick.tab); } catch (e) { clickEl(qs('#tabViewId .ui-tabs-nav li:nth-child(' + (pick.tab + 1) + ') a')); }
      setTimeout(function () { flash(qs('.fu-reports-head') || qs('#tabViewId .ui-tabs-panels')); }, 900);
      say('Secteur <strong>' + pick.name + '</strong> ouvert. Cliquez maintenant sur le <strong>rapport</strong> à déposer.');
    },
    uploadReport: function (text) {
      if (!needPage('upload', 'uploadReport', text)) return;
      var rows = qsa('.fu-idx').map(function (n) {
        return { tab: +n.getAttribute('data-tab'), name: (qs('.x-name', n) || {}).textContent || '', code: (qs('.x-code', n) || {}).textContent || '', nat: (qs('.x-nat', n) || {}).textContent || '' };
      });
      var pick = bestMatch(rows, text, function (r) { return [r.name, r.code]; });
      if (!pick) { ACT.uploadSearch(text); return; }
      try { W.PF('tabNat').select(pick.tab); } catch (e) { clickEl(qs('#tabViewId .ui-tabs-nav li:nth-child(' + (pick.tab + 1) + ') a')); }
      var tries = 0, want = norm(pick.name);
      (function poll () {
        var item = qsa('#tabViewId .ui-selectlistbox-item').filter(function (li) { return norm(li.textContent).indexOf(want) > -1; })[0];
        if (item) { flash(item); say('Voici <strong>' + pick.name + '</strong> (secteur ' + pick.nat + '). <strong>Cliquez dessus</strong> : la fenêtre de dépôt s\'ouvre.'); }
        else if (++tries < 10) setTimeout(poll, 400);
        else say('Le secteur <strong>' + pick.nat + '</strong> est ouvert ; repérez « ' + pick.name + ' » dans la liste.');
      })();
    },

    /* ── page Agenda ── */
    agendaBank: function (text) {
      if (!needPage('agenda', 'agendaBank', text)) return;
      if (agendaMode() !== 'internal') { say('Votre profil voit <strong>directement ses propres dépôts</strong> — pas besoin de choisir une banque. Utilisez la recherche, l\'année et le mois.'); return; }
      var cards = qsa('.ba-org-card');
      var pick = bestMatch(cards, text, function (c) { return [c.getAttribute('data-name') || '', c.getAttribute('data-code') || '']; });
      if (!pick) {
        var inp = qs('.ba-orgs-search input'), term = searchTerm(text);
        if (inp && term) { setInput(inp, term); flash(qs('.ba-orgs')); say('J\'ai filtré les banques avec « <strong>' + term + '</strong> ». Cliquez sur la carte voulue.'); }
        else { flash(qs('.ba-orgs')); say('Cliquez sur la <strong>carte de la banque</strong> à consulter (ou tapez son nom dans la recherche des banques).'); }
        return;
      }
      pick.click(); flash(pick);
      say('Banque <strong>' + (pick.getAttribute('data-name') || '') + '</strong> sélectionnée. Je charge ses rapports — choisissez ensuite l\'année / le mois ou cherchez un code.');
    },
    agendaYear: function (text) {
      if (!needPage('agenda', 'agendaYear', text)) return;
      var y = yearOf(norm(text)), m = monthOf(norm(text));
      if (!y && !m) {
        var ys = qsa('.ba-y').map(function (b) { return b.getAttribute('data-year'); });
        say('Quelle <strong>année</strong> ?', ys.map(function (v) { return { t: v, 'do': 'act:agendaYear:' + v }; }));
        return;
      }
      if (agendaMode() === 'internal' && !qs('.ba-org-card.is-active')) { flash(qs('.ba-orgs')); say('Choisissez d\'abord une <strong>banque</strong> : l\'année et le mois se débloquent ensuite.'); return; }
      if (y) {
        var b = qs('.ba-y[data-year="' + y + '"]');
        if (b) b.click(); else { var cal = schedCal(); if (cal) cal.gotoDate(new Date(+y, m ? m - 1 : 0, 1)); }
      }
      if (m) setTimeout(function () { ACT.agendaMonth(text, true); }, y ? 450 : 0);
      else say('Année <strong>' + y + '</strong> affichée 📅');
    },
    agendaMonth: function (text, inner) {
      if (!inner && !needPage('agenda', 'agendaMonth', text)) return;
      var lo = norm(text), m = monthOf(lo);
      if (!m) { say('Quel <strong>mois</strong> ?', MONTH_FR.map(function (n) { return { t: n, 'do': 'act:agendaMonth:' + n }; })); return; }
      if (!inner && agendaMode() === 'internal' && !qs('.ba-org-card.is-active')) { flash(qs('.ba-orgs')); say('Choisissez d\'abord une <strong>banque</strong>.'); return; }
      var hit = qsa('.ba-months *').filter(function (n) {
        var dm = n.getAttribute && (n.getAttribute('data-m') || n.getAttribute('data-month'));
        if (dm && +dm === m) return true;
        var t = norm(n.textContent || '');
        return n.children.length === 0 && t && MONTHS[m - 1].some(function (a) { return t.indexOf(a.slice(0, 3)) === 0; });
      })[0];
      if (hit) hit.click();
      else {
        var y = yearOf(lo) || (qs('.ba-y.is-active, .ba-y.is-on') || {}).textContent || new Date().getFullYear(), cal = schedCal();
        if (cal) cal.gotoDate(new Date(+y, m - 1, 1));
      }
      say('Mois de <strong>' + MONTH_FR[m - 1] + '</strong> affiché 🗓️');
    },
    agendaSearch: function (text) {
      if (!needPage('agenda', 'agendaSearch', text)) return;
      if (agendaMode() === 'internal' && !qs('.ba-org-card.is-active')) { flash(qs('.ba-orgs')); say('Choisissez d\'abord une <strong>banque</strong> : la recherche par code ou nom se débloque ensuite.'); return; }
      var inp = qs('.ba-s input'), term = searchTerm(text);
      if (!inp) { say('La barre de recherche n\'est pas disponible.'); return; }
      flash(qs('.ba-bar')); inp.focus();
      if (term) { setInput(inp, term); say('Je cherche « <strong>' + term + '</strong> » (code ou nom). Utilisez les flèches ‹ › pour passer d\'un résultat à l\'autre.'); }
      else say('Tapez un <strong>code</strong> ou un <strong>nom de fichier</strong> dans la barre de recherche.');
    },
    agendaFilter: function (text) {
      if (!needPage('agenda', 'agendaFilter', text)) return;
      var lo = norm(text);
      if (/(tout|toutes|tous|reinit|annul|enlev|supprim)/.test(lo) && !colorOf(lo)) {
        clickEl(qs('.ba-lg-all')); say('Tous les états sont de nouveau affichés.'); return;
      }
      var c = colorOf(lo);
      if (!c) { say('Quelle couleur ?', [{ t: 'Rapports bleus', 'do': 'act:agendaFilter:bleu' }, { t: 'Rapports verts', 'do': 'act:agendaFilter:vert' }, { t: 'Rapports rouges', 'do': 'act:agendaFilter:rouge' }, { t: 'Tout afficher', 'do': 'act:agendaFilter:tout' }]); return; }
      ['blue', 'green', 'red'].forEach(function (k) {
        var b = qs('.ba-lg-' + k); if (!b) return;
        var on = b.classList.contains('is-on');
        if (on !== (k === c)) b.click();
      });
      flash(qs('.ba-legend'));
      say('Je n\'affiche que les rapports <strong>' + { blue: 'bleus (téléversés)', green: 'verts (traités)', red: 'rouges (rejetés)' }[c] + '</strong>.' + (c === 'red' ? ' Rappel : un rapport rouge ne peut pas être téléchargé.' : ''));
    },
    agendaNav: function (text) {
      if (!needPage('agenda', 'agendaNav', text)) return;
      var cal = schedCal(), lo = norm(text);
      if (!cal) { say('Le calendrier n\'est pas prêt.'); return; }
      if (/(suivant|prochain|next|apres)/.test(lo)) { cal.next(); say('Mois suivant ➡️'); }
      else if (/(precedent|avant|prev|dernier)/.test(lo)) { cal.prev(); say('Mois précédent ⬅️'); }
      else { cal.today(); say('Retour au mois en cours 📍'); }
    }
  };

  /* ═════════════════════════════════════════════════════════════
   *  EXÉCUTEUR « do »  (go:… act:… tour:… demo:… kb:… ask:… say:…)
   * ═════════════════════════════════════════════════════════════ */
  function runDo (str, text) {
    if (!str) return;
    var p = str.split(':'), kind = p[0], arg = p.slice(1).join(':');
    switch (kind) {
      case 'go': goRoute(arg); break;
      case 'tour': startTour(arg); break;
      case 'tours': addBotMessage('Quelle visite souhaitez-vous faire ?', availableTourChips()); break;
      case 'demo': startDemo(arg === 'auto' ? autoDemoId() : arg); break;
      case 'close': closeWindow(); break;
      case 'kb': var e = KB.filter(function (k) { return k.id === arg; })[0]; if (e) showEntry(e); break;
      case 'ask': handleQuery(arg, true); break;
      case 'say': say(arg); break;
      case 'act':
        var i = arg.indexOf(':'), fn = i > -1 ? arg.slice(0, i) : arg, a = i > -1 ? arg.slice(i + 1) : '';
        if (ACT[fn]) ACT[fn](a || text || '');
        else say('Action inconnue.');
        break;
      default: handleQuery(str, true);
    }
  }
  function autoDemoId () { return PAGE === 'agenda4all' || !can('upload') ? 'agenda' : 'upload'; }

  function handleChip (label, act) {
    addUserMessage(label);
    var d = act || CHIPACT[label];
    if (d) { runDo(d, label); return; }
    var m = label.match(/^Visite\s*(?:guidée)?\s*:?\s*(.+)$/i);
    if (m) {
      var key = norm(m[1]), id = null;
      Object.keys(ALL_TOURS).forEach(function (k) { if (norm(ALL_TOURS[k].title).indexOf(key) > -1 || key.indexOf(norm(ALL_TOURS[k].title)) > -1 || key.indexOf(k) > -1) id = id || k; });
      if (id) { startTour(id); return; }
    }
    handleQuery(label, true);
  }

  function showEntry (e) {
    if (e.a === 'dynamic') { addBotMessage(buildRoleSummary(), e.c || ctxChips()); return; }
    if (e.a === 'nav' || e.a === 'navigate') { runDo(e['do'] || ('go:' + (e.route || 'home'))); return; }
    if (e.a === 'demo') { addBotMessage(e.r || 'Voici la démo animée :', []); setTimeout(function () { startDemo(e.d === 'auto' || !e.d ? autoDemoId() : e.d); }, 700); return; }
    addBotMessage(e.r || '', (e.c && e.c.length) ? e.c : ctxChips());
  }

  function buildRoleSummary () {
    var L = ['Votre profil : <strong>{{role}}</strong>.<br>Ce que vous pouvez faire :<ul class="cp-list">'];
    if (can('upload')) L.push('<li>Téléverser des rapports</li>');
    if (can('files')) L.push('<li>Télécharger les canevas officiels</li>');
    if (can('agenda')) L.push(can('internal') ? '<li>Consulter l\'agenda <strong>banque par banque</strong></li>' : '<li>Suivre vos dépôts dans l\'agenda</li>');
    if (can('validate')) L.push('<li>Changer l\'état d\'un rapport (valider / rejeter) et enregistrer</li>');
    if (can('admin')) L.push('<li>Administrer le référentiel et superviser la plateforme</li>');
    if (can('bp')) L.push('<li>Gérer les transactions de balance de paiement</li>');
    L.push('<li>Écrire des messages (messagerie BA) et changer de thème</li></ul>');
    L.push('Pour modifier vos droits : <a href="mailto:{{email}}">{{email}}</a>');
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
      case 'thanks': addBotMessage('Avec plaisir ! Je reste là si besoin 😊', ctxChips()); break;
      case 'close': closeWindow(); break;
      case 'intent': runDo(res.intent['do'], text); break;
      case 'kb': showEntry(res.entry); break;
      case 'suggest':
        addBotMessage('Je n\'ai pas de réponse exacte, mais ces sujets pourraient vous aider :',
          res.list.map(function (e) { return { t: e.t || e.id, 'do': 'kb:' + e.id }; }).concat(['Aide']));
        break;
      default:
        addBotMessage('Je n\'ai pas bien compris. <em>Essayez avec d\'autres mots</em> (ex. « déposer un rapport », « couleur des pastilles », « mot de passe ») ou choisissez :', ctxChips());
    }
  }

  /* ═════════════════════════════════════════════════════════════
   *  VISITES GUIDÉES
   *  Sélecteurs recalés sur vos pages réelles (menu.xhtml, top-bar,
   *  fileUploadTabView.xhtml, agenda4all.xhtml).
   *  step.find()   : résolution programmatique
   *  step.when()   : étape conditionnelle (rôle / mode)
   *  step.expand   : lien de menu dont on déplie le <li.treeview>
   *  step.center   : explication sans élément (fenêtre centrée)
   * ═════════════════════════════════════════════════════════════ */
  function tv (sel) { var a = qs(sel); return a && a.closest ? a.closest('li.treeview') : null; }
  function isInternalAgenda () { return agendaMode() === 'internal'; }

  var ALL_TOURS = {
    welcome: {
      id: 'welcome', title: 'Bienvenue', icon: '🏛️', roles: null,
      steps: [
        { selector: '.sh-brand, .main-header .logo, .navbar-brand', title: 'Portail Banque d\'Algérie',
          body: 'Bienvenue ! Ce portail gère les <strong>déclarations réglementaires</strong> échangées avec la Banque d\'Algérie. Je suis votre assistant : je vous guide et je peux <strong>agir à votre place</strong>.' },
        { selector: 'ul.sidebar-menu, .main-sidebar', title: 'Menu de navigation',
          body: 'Le menu latéral s\'adapte à votre profil <strong>{{role}}</strong> : vous ne voyez que ce qui vous est autorisé.' },
        { find: function () { return tv('a[href*="fileUploadTabView"]') || tv('a[href*="downloadFiles"]'); }, expand: 'a[href*="fileUploadTabView"], a[href*="downloadFiles"]',
          when: function () { return can('files'); }, title: 'Opérations sur les fichiers',
          body: '<strong>Téléverser</strong> pour déposer un rapport rempli, <strong>Télécharger</strong> pour récupérer les <em>canevas vides</em> officiels.' },
        { find: function () { return tv('a[href*="agenda4all"]'); }, expand: 'a[href*="agenda4all"]',
          when: function () { return can('agenda'); }, title: 'Agenda des rapports',
          body: 'Un <strong>calendrier</strong> où chaque rapport est une pastille <span class="cp-dot-b">bleue</span>, <span class="cp-dot-g">verte</span> ou <span class="cp-dot-r">rouge</span>. Cliquez une pastille pour voir le détail et télécharger.' },
        { find: function () { return tv('a[href*="listOrganisme"]'); }, expand: 'a[href*="listOrganisme"]',
          when: function () { return can('admin'); }, title: 'Référentiel (administration)',
          body: 'Organismes, utilisateurs, fichiers, secteurs, directions, envois, <strong>Pool Metrics</strong> et paramètres techniques.' },
        { selector: '.sh-mail', skipIfMissing: true, title: 'Messagerie BA',
          body: 'L\'enveloppe ouvre la <strong>messagerie</strong> du portail pour écrire un message. Un badge indique les nouveautés.' },
        { selector: '.sh-chat', skipIfMissing: true, title: 'Chat', body: 'Discutez en direct avec les autres utilisateurs connectés.' },
        { selector: '.skin-switcher-btn, .skin-switcher-wrapper', before: 'openTheme', title: 'Thèmes',
          body: 'Changez l\'apparence du portail (dont <strong>Navy &amp; Gold</strong> et <strong>Gold &amp; Navy</strong>). Votre choix est mémorisé.' },
        { selector: '.sh-user-btn, li.user-menu', before: 'openProfile', title: 'Votre profil',
          body: 'Votre nom ouvre le menu personnel : <strong>Changer mot de passe</strong> et <strong>Déconnexion</strong>.' },
        { selector: '.tour-logout-sidebar a, .menu-logout-link', skipIfMissing: true, title: 'Déconnexion',
          body: 'Ce bouton ferme votre session en toute sécurité. Pensez à vous déconnecter avant de quitter votre poste.' }
      ]
    },

    upload: {
      id: 'upload', title: 'Déposer un fichier', icon: '📤', roles: ['UPLOAD'], navigateFirst: 'upload',
      steps: [
        { selector: '.fu-hero', fallback: '.fu-sectors', title: 'Espace de téléversement',
          body: 'Trois gestes : <strong>① secteur</strong> → <strong>② rapport</strong> → <strong>③ fichier</strong>.' },
        { selector: '#fuSearch', skipIfMissing: true, title: 'Recherche rapide',
          body: 'Tapez le <strong>nom</strong> ou le <strong>code</strong> d\'un rapport : les résultats s\'affichent aussitôt. Raccourci clavier : touche <kbd>/</kbd>.' },
        { selector: '#tabViewId .ui-tabs-nav, .ui-tabs-left .ui-tabs-nav', fallback: '.ui-tabview', title: 'Étape 1 — Le secteur',
          body: 'À gauche, chaque <strong>carte</strong> est un secteur (Rapport mensuel, ALC, ALU, Balance Paiement…) avec son <strong>nombre de rapports</strong>. Cliquez sur celui qui vous concerne.', ghost: true },
        { selector: '.fu-reports-head', fallback: '#tabViewId .ui-tabs-panels', title: 'Rapports du secteur',
          body: 'Ici s\'affichent les rapports du <strong>secteur actif</strong>.' },
        { selector: '#tabViewId .ui-selectonelistbox, #tabViewId .ui-selectlistbox-listcontainer, #advanced', title: 'Étape 2 — Cliquer sur le rapport',
          body: 'Chaque ligne indique le <strong>type</strong> de fichier, le <strong>nom</strong> et un badge d\'<strong>échéancier</strong>. Utilisez le filtre de la liste si besoin, puis <strong>cliquez sur le rapport exact</strong>.<br><span class="cp-note">Au clic, la fenêtre de dépôt s\'ouvre et le <strong>sélecteur de fichiers</strong> de votre poste peut s\'ouvrir tout seul : c\'est normal.</span>', ghost: true },
        { selector: '#uploadNcstFileDialog', before: 'openUpload', delay: 450, skipIfMissing: true, title: 'Étape 3 — La fenêtre de dépôt',
          body: 'Voici la fenêtre <strong>« Téléversement d\'un rapport »</strong>. La visite l\'ouvre sans toucher à vos fichiers.' },
        { selector: '#uploadNcstFileDialog #pan, #pan', skipIfMissing: true, title: 'Rapport sélectionné',
          body: 'Vérifiez le <strong>rapport sélectionné</strong> et la <strong>codification</strong> du fichier qui sera enregistré.' },
        { selector: '#outPanel1', skipIfMissing: true, title: 'Définitif ou provisoire',
          body: 'Pour certains rapports, choisissez si le dépôt est <strong>définitif</strong> ou <strong>provisoire</strong>. Le statut provisoire n\'est toléré <strong>qu\'une seule fois</strong> par date d\'arrêté.' },
        { selector: '#fileUpId1', skipIfMissing: true, title: 'Étape 4 — Choisir le fichier',
          body: '<strong>Glissez-déposez</strong> votre fichier ou cliquez sur <em>Choisir</em>. Un seul fichier à la fois ; formats : <code>{{formats}}</code> (max <strong>{{maxMo}} Mo</strong>).', ghost: true },
        { selector: '#fileUpId1 .ui-fileupload-upload, .ui-fileupload-buttonbar .ui-fileupload-upload', skipIfMissing: true, title: 'Étape 5 — Envoyer',
          body: 'Cliquez sur <strong>Envoyer</strong>. Le traitement est <strong>asynchrone</strong> : la progression s\'affiche. Pour l\'ALC, une fenêtre peut demander de <strong>confirmer les correspondances</strong>.', ghost: true },
        { selector: '#pdfDownloadPanelFs, #pdfDownloadPanel', skipIfMissing: true, title: 'Étape 6 — Le PDF',
          body: 'Après traitement, le <strong>PDF de votre déclaration</strong> est proposé ici (ALC : <em>PDF ALC</em> et <em>PDF IRRÉGULARITÉS</em>). Vous le retrouverez aussi dans l\'<strong>Agenda</strong>.' }
      ]
    },

    download: {
      id: 'download', title: 'Télécharger un canevas', icon: '📥', roles: null,
      steps: [
        { find: function () { return tv('a[href*="downloadFiles"]'); }, expand: 'a[href*="downloadFiles"]', when: function () { return can('files'); },
          title: 'Opérations sur les fichiers', body: 'Ouvrez ce menu pour accéder aux <strong>modèles officiels</strong>.' },
        { selector: 'a[href*="downloadFiles"]', expand: 'a[href*="downloadFiles"]', when: function () { return can('files'); },
          title: 'Télécharger', body: 'Récupérez ici les <strong>canevas vides</strong> à remplir au niveau de votre banque avant de les téléverser.' },
        { center: true, when: function () { return !can('files'); }, title: 'Téléchargement des rapports',
          body: 'Pour télécharger un rapport déjà déposé, ouvrez l\'<strong>Agenda</strong>, cliquez la pastille puis <strong>Télécharger</strong> (rapports bleus ou verts).' }
      ]
    },

    agenda: {
      id: 'agenda', title: 'Agenda des rapports', icon: '📅', roles: null, navigateFirst: 'agenda',
      steps: [
        { selector: '.ba-hero', title: 'Agenda des rapports',
          body: 'Suivez chaque rapport <strong>jour après jour</strong> : où il en est, son détail, son téléchargement.' },
        { selector: '.ba-orgs', when: isInternalAgenda, title: 'Étape 1 — Choisir une banque',
          body: 'Vos rôles sont <strong>internes à la BA</strong> : vous consultez ce que les banques ont téléversé. <strong>Cliquez d\'abord sur la carte de la banque</strong> que vous gérez ; ses derniers dépôts s\'affichent.', ghost: true },
        { selector: '.ba-orgs-search, .ba-orgs-nav', when: isInternalAgenda, skipIfMissing: true, title: 'Trouver une banque',
          body: 'Beaucoup de banques ? Tapez son nom dans <strong>Rechercher une banque…</strong> ou faites défiler avec les flèches.' },
        { selector: '.ba-bar', title: 'Chercher, année, mois',
          body: 'Cherchez par <strong>code</strong> ou <strong>nom / libellé</strong> du fichier, puis choisissez l\'<strong>année</strong> et le <strong>mois</strong>.<span class="cp-note" data-int="1"> Cette barre se débloque <strong>après le clic sur une carte banque</strong>.</span>' },
        { selector: '.ba-s', skipIfMissing: true, title: 'Recherche de fichier',
          body: 'Tapez un code ou un nom : les résultats sont mis en évidence dans le calendrier. Les flèches ‹ › passent d\'un résultat à l\'autre.' },
        { selector: '.ba-legend', title: 'Légende & filtres',
          body: '<span class="cp-dot-b">Bleu</span> téléversé · <span class="cp-dot-g">Vert</span> traité · <span class="cp-dot-r">Rouge</span> rejeté. Cliquez une couleur pour <strong>filtrer</strong>, <em>Tout afficher</em> pour réinitialiser.' },
        { selector: '#schedule, .fc-toolbar', fallback: '.ba-ag', title: 'Le calendrier', body: 'Naviguez de mois en mois avec les flèches du calendrier.' },
        { selector: '.fc-event, .fc-daygrid-event', skipIfMissing: true, title: 'Une pastille = un rapport',
          body: 'Cliquez une pastille pour ouvrir sa <strong>fiche détail</strong>.', ghost: true },
        { center: true, title: 'La fiche détail & le téléchargement',
          body: 'La fiche montre l\'<strong>état</strong>, le nom, la codification, les dates et montants. Bouton <strong>Télécharger</strong> : disponible pour les rapports <span class="cp-dot-b">bleus</span> et <span class="cp-dot-g">verts</span>, <strong>indisponible</strong> pour les <span class="cp-dot-r">rouges</span>. S\'il y en a, les <em>fichiers associés</em> sont listés dessous.' }
      ]
    },

    validate: {
      id: 'validate', title: 'Valider des rapports', icon: '✅', roles: ['VALIDER_FILES'], navigateFirst: 'agenda',
      steps: [
        { selector: '.ba-orgs', title: 'Choisir la banque', body: 'Cliquez sur la <strong>carte de la banque</strong> dont vous traitez les dépôts.', ghost: true },
        { selector: '.ba-legend', title: 'Repérer les rapports à traiter', body: 'Filtrez sur le <span class="cp-dot-b">bleu</span> : ce sont les rapports téléversés, <strong>en attente de traitement</strong>.' },
        { selector: '.fc-event, .fc-daygrid-event', skipIfMissing: true, title: 'Ouvrir un rapport', body: 'Cliquez la pastille pour ouvrir la fiche détail.' },
        { center: true, title: 'Changer l\'état puis enregistrer',
          body: 'Dans la fiche, cliquez sur la <strong>pastille d\'état</strong> : elle passe <span class="cp-dot-b">bleu</span> → <span class="cp-dot-g">vert (traité)</span> → <span class="cp-dot-r">rouge (rejeté)</span> → bleu. Complétez la description si besoin, puis cliquez <strong>Save</strong> : le calendrier se met à jour.' }
      ]
    },

    admin: {
      id: 'admin', title: 'Administration', icon: '⚙️', roles: ['BIGBOSS'],
      steps: [
        { find: function () { return tv('a[href*="listOrganisme"]'); }, expand: 'a[href*="listOrganisme"]', title: 'Référentiel',
          body: 'Organismes, utilisateurs, fichiers, secteurs, directions, statistiques, envois, téléchargements, <strong>Pool Metrics</strong>, <strong>Param Tools</strong>.' },
        { selector: 'a[href*="poolMetrics"]', expand: 'a[href*="poolMetrics"]', skipIfMissing: true, title: 'Pool Metrics',
          body: 'Surveillance temps réel des exécuteurs asynchrones (upload / mail). <strong>À vérifier en premier</strong> en cas de lenteur.' },
        { selector: 'a[href*="paramTools"]', expand: 'a[href*="paramTools"]', skipIfMissing: true, title: 'Param Tools', body: 'Paramétrage technique de la plateforme.' },
        { find: function () { return tv('a[href*="historique_1"]'); }, expand: 'a[href*="historique_1"]', skipIfMissing: true, title: 'Historique', body: 'Historique des opérations.' },
        { find: function () { return tv('a[href*="admin/Mail"]'); }, expand: 'a[href*="admin/Mail"]', skipIfMissing: true, title: 'Mail', body: 'Envoi de messages : général, par utilisateur, par organisme, par fichier.' }
      ]
    },

    profile: {
      id: 'profile', title: 'Profil & mot de passe', icon: '👤', roles: null,
      steps: [
        { selector: '.sh-user-btn, li.user-menu', before: 'openProfile', title: 'Votre menu personnel', body: 'Cliquez sur votre nom pour l\'ouvrir.' },
        { selector: '.ug-btn-change, a[href*="changeUserPassword"]', before: 'openProfile', skipIfMissing: true, title: 'Changer le mot de passe',
          body: 'Choisissez un mot de passe fort (8 à 20 caractères : minuscule, majuscule, chiffre, symbole).' },
        { selector: '.ug-btn-logout, .ug-menu a[href*="logout"]', before: 'openProfile', skipIfMissing: true, title: 'Déconnexion', body: 'Ferme votre session de façon sécurisée.' }
      ]
    },

    theme: {
      id: 'theme', title: 'Changer le thème', icon: '🎨', roles: null,
      steps: [
        { selector: '.skin-switcher-btn', before: 'openTheme', title: 'Sélecteur de thème', body: 'Cliquez ici pour ouvrir la palette.' },
        { selector: '#skinDropdown, .skin-switcher-dropdown', before: 'openTheme', skipIfMissing: true, title: 'Thèmes disponibles',
          body: 'Taupe, Gold &amp; Navy, <strong>Navy &amp; Gold</strong>, Sombre, Néon Glass… Vous pouvez aussi me dire « mets le thème sombre ».' }
      ]
    },

    mail: {
      id: 'mail', title: 'Messagerie BA', icon: '✉️', roles: null,
      steps: [
        { selector: '.sh-mail', skipIfMissing: true, title: 'L\'enveloppe', body: 'Cliquez pour <strong>écrire un message</strong>. Le badge indique les messages en attente.' }
      ]
    }
  };

  function tourAvailableForRole (id) {
    var t = ALL_TOURS[id]; if (!t) return false;
    if (!t.roles) return true;
    return t.roles.some(function (r) { return ROLES[r]; });
  }
  function availableTourChips () {
    var c = [];
    Object.keys(ALL_TOURS).forEach(function (id) { if (tourAvailableForRole(id) && (id !== 'mail' || qs('.sh-mail'))) c.push({ t: 'Visite : ' + ALL_TOURS[id].title, 'do': 'tour:' + id }); });
    return c;
  }
  function isTourDone (id) { return (ssGet(KEYS.tours) || '').split(',').indexOf(id) > -1; }
  function markTourDone (id) { var d = (ssGet(KEYS.tours) || '').split(',').filter(Boolean); if (d.indexOf(id) === -1) { d.push(id); ssSet(KEYS.tours, d.join(',')); } }

  /* ── crochets d'ouverture ── */
  function expandMenu (sel) {
    var a = qs(sel), li = a && a.closest ? a.closest('li.treeview') : null;
    if (li && !li.classList.contains('menu-open')) {
      li.classList.add('menu-open');
      var sub = qs('ul.treeview-menu', li); if (sub) sub.style.display = 'block';
    }
  }
  var HOOKS = {
    openProfile: function () {
      var dd = qs('li.user-menu');
      if (dd && !dd.classList.contains('open')) { dd.classList.add('open'); HOOKS._prof = dd; }
    },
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
    }
  };

  /* ═════════════════════════════════════════════════════════════
   *  MOTEUR SPOTLIGHT
   * ═════════════════════════════════════════════════════════════ */
  function resolveEl (s) {
    var el = null;
    if (s.find) { try { el = s.find(); } catch (e) { el = null; } }
    if (!el && s.selector) el = qs(s.selector);
    if (!el && s.fallback) el = qs(s.fallback);
    return el;
  }
  function getRect (el) { var r = el.getBoundingClientRect(), p = 8; return { top: r.top - p, left: r.left - p, width: r.width + p * 2, height: r.height + p * 2 }; }

  function startTour (id) {
    var tour = ALL_TOURS[id];
    if (!tour) return;
    if (!tourAvailableForRole(id)) { say('Cette visite n\'est pas disponible pour votre profil <strong>{{role}}</strong>.'); return; }
    if (tour.navigateFirst) {
      var r = ROUTES[tour.navigateFirst];
      if (ssGet(KEYS.resuming) === id) ssSet(KEYS.resuming, '');
      else if (r && PAGE !== routeSeg(r)) {
        if (r.cap && !can(r.cap)) { deny(r); return; }
        ssSet(KEYS.pendTour, id);
        addBotMessage('Cette visite se déroule sur la page <strong>' + r.label + '</strong> : je vous y emmène…', []);
        setTimeout(function () { W.location.href = routeUrl(r); }, 800);
        return;
      }
    }
    closeWindow();
    STATE.steps = tour.steps.filter(function (s) {
      if (s.when && !s.when()) return false;
      if (s.skipIfMissing && !s.center && !resolveEl(s)) return false;
      return true;
    });
    if (!STATE.steps.length) { openWindow(); say('Rien à montrer ici pour votre profil.'); return; }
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
    ssSet(KEYS.pendTour, ''); ssSet(KEYS.resuming, id);
    setTimeout(function () { startTour(id); setTimeout(function () { ssSet(KEYS.resuming, ''); }, 600); }, 1100);
  }
  function showStep (idx) {
    var steps = STATE.steps;
    if (idx < 0 || idx >= steps.length) return;
    STATE.stepIndex = idx;
    var s = steps[idx];
    if (s.expand) expandMenu(s.expand);
    if (s.before && HOOKS[s.before]) HOOKS[s.before]();
    setTimeout(function () {
      if (!STATE.tourActive) return;
      if (s.center) { centerStep(s, idx); return; }
      var el = resolveEl(s);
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
    }, (s.delay || 0) + 60);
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
    var dh = '';
    for (var i = 0; i < total; i++) dh += '<span class="cp-step-dot ' + (i === idx ? 'active' : i < idx ? 'done' : '') + '" data-step="' + i + '"></span>';
    UI.dots.innerHTML = dh;
    qsa('.cp-step-dot', UI.dots).forEach(function (d) { d.addEventListener('click', function () { STATE.dir = +this.getAttribute('data-step') >= STATE.stepIndex ? 1 : -1; showStep(+this.getAttribute('data-step')); }); });
    UI.popTitle.textContent = s.title;
    var body = fill(s.body || '');
    if (!isInternalAgenda()) body = body.replace(/<span class="cp-note" data-int="1">[\s\S]*?<\/span>/, '');
    UI.popBody.innerHTML = body;
    UI.popCtr.textContent = (idx + 1) + ' / ' + total;
    UI.btnPrev.disabled = idx === 0;
    UI.btnNext.textContent = idx === total - 1 ? 'Terminer ✓' : 'Suivant';
  }
  function posPopover (el) {
    var gap = 18, pw = UI.popover.offsetWidth || 360, ph = UI.popover.offsetHeight || 220, vw = W.innerWidth, vh = W.innerHeight;
    var r = getRect(el), L, T;
    if (r.left + r.width + gap + pw <= vw - 12) { L = r.left + r.width + gap; T = r.top; }          /* à droite */
    else if (r.left - gap - pw >= 12) { L = r.left - gap - pw; T = r.top; }                            /* à gauche */
    else if (r.top + r.height + gap + ph <= vh - 12) { L = r.left; T = r.top + r.height + gap; }      /* dessous */
    else if (r.top - gap - ph >= 12) { L = r.left; T = r.top - gap - ph; }                             /* dessus */
    else { L = (vw - pw) / 2; T = vh - ph - 16; }                                                      /* repli */
    UI.popover.style.left = clamp(L, 12, Math.max(12, vw - pw - 12)) + 'px';
    UI.popover.style.top = clamp(T, 12, Math.max(12, vh - ph - 12)) + 'px';
  }
  function skipStep (idx) {
    var n = idx + STATE.dir;
    if (n >= 0 && n < STATE.steps.length) showStep(n); else if (STATE.dir > 0) finishTour(); else showStep(idx + 1);
  }
  function nextStep () { STATE.dir = 1; var n = STATE.stepIndex + 1; if (n >= STATE.steps.length) finishTour(); else showStep(n); }
  function prevStep () { STATE.dir = -1; if (STATE.stepIndex > 0) showStep(STATE.stepIndex - 1); }
  function closeTour () {
    STATE.tourActive = false;
    UI.overlay.classList.remove('active', 'is-center'); UI.overlay.onclick = null;
    UI.hole.style.display = 'none'; UI.popover.style.display = 'none';
    D.body.classList.remove('cp-touring');
    resetProgress(); hideGhost(); HOOKS.closeAll();
  }
  function finishTour () {
    var id = STATE.tourId; markTourDone(id); closeTour(); openWindow();
    addBotMessage('Visite <strong>' + (ALL_TOURS[id] ? ALL_TOURS[id].title : '') + '</strong> terminée ✅ Souhaitez-vous explorer autre chose ?', ['Autre visite', 'Aide', 'Fermer']);
    burstConfetti(22); buildStrip();
  }
  function updateProgress (idx, total) { UI.pbar.style.display = 'block'; UI.pfill.style.width = Math.round(((idx + 1) / total) * 100) + '%'; }
  function resetProgress () { if (UI.pbar) { UI.pbar.style.display = 'none'; UI.pfill.style.width = '0%'; } }
  function onScrollResize () {
    if (!STATE.tourActive) return;
    var s = STATE.steps[STATE.stepIndex]; if (!s || s.center) return;
    var el = resolveEl(s); if (!el) return;
    posHole(el); posPopover(el);
  }

  /* main fantôme + confettis */
  function ghostTap (el) {
    if (!UI.ghost || !el) return;
    var r = getRect(el);
    UI.ghost.style.display = 'block';
    UI.ghost.style.left = (r.left + r.width / 2 - 17) + 'px'; UI.ghost.style.top = (r.top + r.height / 2 - 17) + 'px';
    UI.ghost.classList.remove('tap'); void UI.ghost.offsetHeight; UI.ghost.classList.add('tap');
  }
  function hideGhost () { if (UI.ghost) { UI.ghost.style.display = 'none'; UI.ghost.classList.remove('tap'); } }
  var CONFETTI = ['#F7EBB0', '#E1CD5E', '#C9A13E', '#3E66FB', '#7A93C8', '#FFFFFF'], _confT = null;
  function burstConfetti (n) {
    if (reduced() || !UI.confetti) return;
    n = n || 26;
    var L = UI.confetti; if (_confT) clearTimeout(_confT);
    L.innerHTML = '';
    for (var i = 0; i < n; i++) {
      var c = D.createElement('i'), size = 5 + Math.random() * 7;
      c.style.left = (W.innerWidth / n * i + Math.random() * W.innerWidth / n * 0.6) + 'px';
      c.style.width = size + 'px'; c.style.height = size + 'px';
      c.style.background = CONFETTI[i % CONFETTI.length];
      c.style.animationDelay = (Math.random() * 0.7) + 's'; c.style.animationDuration = (1.6 + Math.random() * 1.4) + 's';
      L.appendChild(c);
    }
    L.classList.add('burst');
    _confT = setTimeout(function () { L.classList.remove('burst'); L.innerHTML = ''; }, 3800);
  }

  /* ═════════════════════════════════════════════════════════════
   *  DÉMOS ANIMÉES (dans le chat) — upload & agenda
   * ═════════════════════════════════════════════════════════════ */
  function byId (id) { return D.getElementById(id); }

  function uploadDemoHTML () {
    return '<div class="cp-demo-browser">' +
      '<div class="cp-demo-browbar"><i class="cp-dot r"></i><i class="cp-dot y"></i><i class="cp-dot g"></i><span>fileUploadTabView.xhtml</span></div>' +
      '<div class="cp-demo-body">' +
        '<div class="cp-demo-rail">' +
          '<div class="cp-dm-sec is-active"><b>Rapport mensuel</b><small>12 rapports</small></div>' +
          '<div class="cp-dm-sec"><b>ALC</b><small>4 rapports</small></div>' +
          '<div class="cp-dm-sec"><b>ALU</b><small>3 rapports</small></div>' +
          '<div class="cp-dm-sec"><b>Balance Paiement</b><small>6 rapports</small></div>' +
        '</div>' +
        '<div class="cp-demo-list">' +
          '<div class="cp-dm-search">Rechercher un rapport…</div>' +
          '<div class="cp-dm-row"><span class="dm-file xlsx"></span><div class="dm-meta"><b>Situation_Mensuelle_A</b><small>Mensuel</small></div></div>' +
          '<div class="cp-dm-row is-target"><span class="dm-file xlsx"></span><div class="dm-meta"><b>Rapport_Mensuel_Janvier</b><small>Mensuel</small></div></div>' +
          '<div class="cp-dm-row"><span class="dm-file csv"></span><div class="dm-meta"><b>Extrait_CSV_142</b><small>Trimestriel</small></div></div>' +
        '</div>' +
        '<div class="cp-demo-dialog">' +
          '<div class="cp-dm-dialoghead"><span class="cp-dm-logo"></span><div><b>Téléversement d\'un rapport</b><small>Rapport_Mensuel_Janvier</small></div></div>' +
          '<div class="cp-dm-kv"><span>Statut</span><em>Définitif</em></div>' +
          '<div class="cp-dm-drop"><span class="cp-dm-dropico">⬆</span><b>Glissez votre fichier ici</b><small>ou « Choisir »</small>' +
            '<div class="cp-dm-file"><span class="cp-dm-fileico">📄</span><div class="cp-dm-filecol"><b>Rapport_Mensuel_Janvier.xlsx</b><small>2,4 Mo</small></div><span class="cp-dm-tick">✓</span></div></div>' +
          '<div class="cp-dm-progress"><span data-bar="1"></span></div>' +
          '<div class="cp-dm-actions"><span class="cp-dm-choose">Choisir</span><span class="cp-dm-send">Envoyer</span></div>' +
          '<div class="cp-dm-pdf">📄 PDF de la déclaration prêt</div>' +
        '</div>' +
      '</div></div>';
  }
  function agendaDemoHTML (internal) {
    var banks = internal ?
      '<div class="cp-ag-banks"><div class="cp-ag-bank">BNA</div><div class="cp-ag-bank is-pick">BEA</div><div class="cp-ag-bank">CPA</div><div class="cp-ag-bank">BADR</div></div>' : '';
    return '<div class="cp-demo-browser' + (internal ? '' : ' cp-no-banks') + '">' +
      '<div class="cp-demo-browbar"><i class="cp-dot r"></i><i class="cp-dot y"></i><i class="cp-dot g"></i><span>agenda4all.xhtml</span></div>' +
      '<div class="cp-ag">' + banks +
        '<div class="cp-ag-bar"><span class="cp-ag-s">🔍 Code ou nom du fichier…</span><span class="cp-ag-y">2025</span><span class="cp-ag-y is-on">2026</span><span class="cp-ag-m">Janv</span><span class="cp-ag-m is-on">Févr</span></div>' +
        '<div class="cp-ag-cal">' +
          '<div class="cp-ag-day"></div><div class="cp-ag-day"><i class="p-b">Mensuel</i></div><div class="cp-ag-day"></div><div class="cp-ag-day"><i class="p-g">ALC</i></div>' +
          '<div class="cp-ag-day"></div><div class="cp-ag-day"><i class="p-r">ALU</i></div><div class="cp-ag-day"></div><div class="cp-ag-day"><i class="p-b is-open">Trim.</i></div>' +
        '</div>' +
        '<div class="cp-ag-detail"><div class="cp-ag-dh"><span class="cp-ag-dot"></span><b>File Details</b></div>' +
          '<div class="cp-ag-dl-row ok"><span class="cp-ag-dot b"></span>Rapport bleu<em>⬇ Télécharger</em></div>' +
          '<div class="cp-ag-dl-row ok"><span class="cp-ag-dot g"></span>Rapport vert<em>⬇ Télécharger</em></div>' +
          '<div class="cp-ag-dl-row no"><span class="cp-ag-dot r"></span>Rapport rouge<em>Indisponible</em></div>' +
        '</div>' +
      '</div></div>';
  }
  var DEMOS = {
    upload: {
      title: 'Déposer un fichier', tagline: 'Du secteur au PDF, exactement comme sur la vraie page.', cap: 'upload', route: 'upload', html: uploadDemoHTML,
      timeline: function () { return [
        { cls: 'cp-scr-tabs', wait: 700, text: '1. Choisissez le <b>secteur</b> à gauche : Rapport mensuel, ALC, ALU, Balance Paiement…' },
        { cls: 'cp-scr-report', wait: 1150, text: '2. <b>Cliquez sur le rapport</b> à déposer (ou utilisez la recherche rapide).' },
        { cls: 'cp-scr-dialog', wait: 1400, text: '3. La <b>fenêtre de dépôt</b> s\'ouvre : vérifiez le rapport et le statut.' },
        { cls: 'cp-scr-drop', wait: 1400, text: '4. <b>Glissez votre fichier</b> dans la zone pointillée ou cliquez « Choisir ».' },
        { cls: 'cp-scr-uploading', wait: 1800, text: '5. Cliquez <b>Envoyer</b> : le traitement est <b>asynchrone</b>, la progression s\'affiche.' },
        { cls: 'cp-scr-done', wait: 1600, text: '6. Terminé ! Le <b>PDF</b> est proposé, et retrouvable dans l\'agenda. ✅' }
      ]; }
    },
    agenda: {
      title: 'Consulter l\'agenda', tagline: 'Banque, recherche, pastilles et téléchargement.', cap: 'agenda', route: 'agenda',
      html: function () { return agendaDemoHTML(agendaMode() === 'internal'); },
      timeline: function () {
        var t = [];
        if (agendaMode() === 'internal') t.push({ cls: 'cp-scr-banks', wait: 1300, text: '1. <b>Cliquez sur la carte de la banque</b> : les rôles internes choisissent toujours une banque d\'abord.' });
        t.push({ cls: 'cp-scr-bar', wait: 1300, text: (t.length ? '2' : '1') + '. La barre se débloque : cherchez un <b>code</b> ou un <b>nom</b>, choisissez l\'<b>année</b> et le <b>mois</b>.' });
        t.push({ cls: 'cp-scr-cal', wait: 1400, text: (t.length + 1) + '. Les rapports apparaissent en pastilles <b style="color:#7fb0ff">bleues</b>, <b style="color:#6fe0a0">vertes</b> ou <b style="color:#ff8d8d">rouges</b>.' });
        t.push({ cls: 'cp-scr-detail', wait: 1500, text: (t.length + 1) + '. <b>Cliquez une pastille</b> : la fiche détail s\'ouvre.' });
        t.push({ cls: 'cp-scr-dl', wait: 1800, text: (t.length + 1) + '. <b>Bleu / vert</b> : téléchargement possible. <b>Rouge</b> : téléchargement indisponible.' });
        return t;
      }
    }
  };

  function startDemo (id) {
    id = id || autoDemoId();
    var d = DEMOS[id];
    if (!d) { say('Démo indisponible.'); return; }
    if (!can(d.cap)) { openWindow(); say('Cette démo n\'est pas disponible pour votre profil <strong>{{role}}</strong>.'); return; }
    openWindow(); stopDemo();
    var st = UI.demoStage; st.classList.add('open');
    st.innerHTML =
      '<div class="cp-demo-head"><span class="cp-demo-playicon">▶</span><div class="cp-demo-title"><b>' + d.title + '</b><span>' + d.tagline + '</span></div>' +
      '<button class="cp-demo-close" data-cp-close="1" aria-label="Fermer">✕</button></div>' +
      '<div class="cp-demo-viewport" id="cp-demo-viewport">' + d.html() + '</div>' +
      '<div class="cp-demo-caption" id="cp-demo-caption"></div>' +
      '<div class="cp-demo-actions"><button class="cp-btn" id="cp-demo-replay">↻ Rejouer</button>' +
      '<button class="cp-btn cp-btn-primary" id="cp-demo-goto">Ouvrir la vraie page</button></div>';
    qs('[data-cp-close="1"]', st).addEventListener('click', stopDemo);
    qs('#cp-demo-replay', st).addEventListener('click', function () { playDemo(true); });
    qs('#cp-demo-goto', st).addEventListener('click', function () { var r = d.route; stopDemo(); goRoute(r); });
    DEMO.active = true; DEMO.id = id; DEMO._openedAt = Date.now();
    playDemo(true);
  }
  function stopDemo () {
    DEMO.active = false; DEMO.id = null;
    if (DEMO.timer) { clearTimeout(DEMO.timer); DEMO.timer = null; }
    if (UI.demoStage) { UI.demoStage.classList.remove('open'); UI.demoStage.innerHTML = ''; }
  }
  function playDemo () {
    var d = DEMOS[DEMO.id], vp = byId('cp-demo-viewport'), cap = byId('cp-demo-caption');
    if (!d || !vp) return;
    var steps = d.timeline();
    if (DEMO.timer) clearTimeout(DEMO.timer);
    vp.className = 'cp-demo-viewport cp-demo-' + DEMO.id;
    DEMO.gi = 0; cap.innerHTML = steps[0].text; vp.classList.add(steps[0].cls);
    DEMO.timer = setTimeout(function next () {
      DEMO.gi++;
      if (DEMO.gi >= steps.length) { vp.classList.add('cp-scr-finished'); burstConfetti(18); return; }
      var t = steps[DEMO.gi]; vp.classList.add(t.cls); cap.innerHTML = t.text;
      DEMO.timer = setTimeout(next, t.wait);
    }, steps[0].wait + 400);
  }

  /* ═════════════════════════════════════════════════════════════
   *  INTERFACE
   * ═════════════════════════════════════════════════════════════ */
  var ICON_X = '<svg viewBox="0 0 24 24" width="15" height="15" aria-hidden="true"><path d="M6 6l12 12M18 6L6 18" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"/></svg>';
  var ICON_SEND = '<svg viewBox="0 0 24 24" width="17" height="17" aria-hidden="true"><path d="M4 12.5L20 4l-5.5 16-3-6.5L4 12.5z" fill="currentColor"/></svg>';

  function logoImg (cls) { return '<img src="' + logoUrl() + '" class="' + cls + '" alt="BA" onerror="this.onerror=null;this.src=window.__cpLogoFb"/>'; }

  function buildDOM () {
    UI.overlay = mk('div', 'cp-overlay'); UI.overlay.setAttribute('aria-hidden', 'true');
    UI.hole = mk('div', 'cp-spotlight-hole'); UI.hole.setAttribute('aria-hidden', 'true');
    UI.popover = mk('div', 'cp-popover');
    UI.popover.setAttribute('role', 'dialog'); UI.popover.setAttribute('aria-label', 'Guide interactif');
    UI.popover.innerHTML =
      '<div class="cp-popover-step-indicator" id="cp-dots"></div>' +
      '<button class="cp-popover-close" id="cp-pop-close" aria-label="Fermer">' + ICON_X + '</button>' +
      '<div class="cp-popover-title" id="cp-pop-title"></div><div class="cp-popover-body" id="cp-pop-body"></div>' +
      '<div class="cp-popover-actions"><span class="cp-popover-counter" id="cp-pop-ctr"></span>' +
      '<div class="cp-popover-btns"><button class="cp-btn" id="cp-btn-prev">Préc.</button><button class="cp-btn cp-btn-primary" id="cp-btn-next">Suivant</button></div></div>';

    UI.bubble = mk('button', 'cp-bubble');
    UI.bubble.type = 'button'; UI.bubble.setAttribute('aria-label', 'Ouvrir l\'assistant Portail BA'); UI.bubble.setAttribute('aria-expanded', 'false');
    UI.bubble.innerHTML =
      '<span class="cp-bubble-halo"></span><span class="cp-bubble-ring"></span>' +
      '<span class="cp-bubble-core">' + logoImg('cp-bubble-logo') + '<span class="cp-bubble-shine"></span></span>' +
      '<span class="cp-bubble-orbit"><i></i></span><span class="cp-bubble-ping"></span><span class="cp-bubble-live"></span><span class="cp-sparkles"></span>';

    UI.badge = mk('div', 'cp-welcome-badge'); UI.badge.setAttribute('role', 'status');

    UI.window = mk('div', 'cp-window');
    UI.window.setAttribute('role', 'complementary'); UI.window.setAttribute('aria-label', 'Assistant Portail BA');
    UI.window.innerHTML =
      '<div class="cp-header">' +
        '<div class="cp-header-avatar" aria-hidden="true"><span class="cp-av-ring"></span><span class="cp-av-core">' + logoImg('cp-avatar-logo') + '</span></div>' +
        '<div class="cp-header-info"><div class="cp-header-name">Assistant Portail BA</div>' +
        '<div class="cp-header-status"><span class="cp-status-dot"></span><span>En ligne</span><span class="cp-role-badge">' + roleLabel() + '</span></div></div>' +
        '<button class="cp-header-close" id="cp-win-close" aria-label="Fermer l\'assistant">' + ICON_X + '</button>' +
        '<div class="cp-tour-progress-bar" id="cp-pbar" style="display:none"><div class="cp-tour-progress-fill" id="cp-pfill" style="width:0%"></div></div>' +
      '</div>' +
      '<div class="cp-tour-strip-wrapper"><button class="cp-strip-arrow cp-strip-arrow-l" id="cp-sarr-l" aria-label="Précédent">‹</button>' +
      '<div class="cp-tour-strip" id="cp-strip" role="navigation" aria-label="Visites guidées"></div>' +
      '<button class="cp-strip-arrow cp-strip-arrow-r" id="cp-sarr-r" aria-label="Suivant">›</button></div>' +
      '<div class="cp-messages" id="cp-messages" aria-live="polite"></div>' +
      '<div class="cp-footer"><input class="cp-input" id="cp-input" type="text" placeholder="Posez votre question…" maxlength="250" autocomplete="off" aria-label="Votre question"/>' +
      '<button class="cp-send" id="cp-send" aria-label="Envoyer">' + ICON_SEND + '</button></div>';

    [UI.overlay, UI.hole, UI.popover, UI.bubble, UI.badge, UI.window].forEach(function (el) { D.body.appendChild(el); });
    function g (id) { return D.getElementById(id); }
    UI.dots = g('cp-dots'); UI.popTitle = g('cp-pop-title'); UI.popBody = g('cp-pop-body'); UI.popCtr = g('cp-pop-ctr');
    UI.btnPrev = g('cp-btn-prev'); UI.btnNext = g('cp-btn-next'); UI.popClose = g('cp-pop-close'); UI.winClose = g('cp-win-close');
    UI.strip = g('cp-strip'); UI.sarrL = g('cp-sarr-l'); UI.sarrR = g('cp-sarr-r');
    UI.msgs = g('cp-messages'); UI.input = g('cp-input'); UI.send = g('cp-send'); UI.pbar = g('cp-pbar'); UI.pfill = g('cp-pfill');
    UI.sparkles = qs('.cp-sparkles', UI.bubble);
    UI.demoStage = mk('div', 'cp-demo-stage'); UI.demoStage.setAttribute('role', 'dialog'); UI.demoStage.setAttribute('aria-label', 'Démo interactive');
    D.body.appendChild(UI.demoStage);
    UI.ghost = mk('div', 'cp-ghost', '<span class="cp-ghost-hand"></span><span class="cp-ghost-ring"></span>');
    UI.ghost.style.display = 'none'; D.body.appendChild(UI.ghost);
    UI.confetti = mk('div', 'cp-confetti'); D.body.appendChild(UI.confetti);
  }

  function buildStrip () {
    if (!UI.strip) return;
    var h = '';
    Object.keys(ALL_TOURS).forEach(function (id) {
      if (!tourAvailableForRole(id) || (id === 'mail' && !qs('.sh-mail'))) return;
      var t = ALL_TOURS[id];
      h += '<button class="cp-tour-pill" type="button" data-tour="' + id + '"' + (isTourDone(id) ? ' data-done="1"' : '') + '>' + t.icon + '\u00a0' + t.title + '</button>';
    });
    UI.strip.innerHTML = h;
    qsa('.cp-tour-pill', UI.strip).forEach(function (p) { p.addEventListener('click', function () { startTour(this.getAttribute('data-tour')); }); });
    var rb = qs('.cp-role-badge', UI.window); if (rb) rb.textContent = roleLabel();
    updateStripArrows();
  }
  function updateStripArrows () {
    if (!UI.strip) return;
    var s = UI.strip;
    UI.sarrL.style.display = s.scrollLeft > 4 ? 'flex' : 'none';
    UI.sarrR.style.display = (s.scrollLeft + s.clientWidth < s.scrollWidth - 4) ? 'flex' : 'none';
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
    UI.badge.innerHTML = '<button class="cp-badge-x" type="button" aria-label="Masquer">' + ICON_X + '</button><div class="cp-badge-txt">' + fill(html) + '</div>';
    UI.badge.classList.add('show');
    var x = qs('.cp-badge-x', UI.badge); if (x) x.addEventListener('click', function (e) { e.stopPropagation(); hideBadge(); });
    clearTimeout(_badgeT); _badgeT = setTimeout(hideBadge, ms || 9000);
  }
  function hideBadge () { clearTimeout(_badgeT); if (UI.badge) UI.badge.classList.remove('show'); }

  /* ═════════════════════════════════════════════════════════════
   *  VIE DU MÉDAILLON : étincelles, regard, pointillé d'inactivité
   * ═════════════════════════════════════════════════════════════ */
  function sparkle () {
    if (reduced() || !UI.sparkles) return;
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
    showBadge('<strong>Besoin d\'un coup de main ?</strong>' + (hint ? '<br>' + hint : '<br>Je peux vous guider ou agir à votre place.'), 10000);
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
      var r = UI.bubble.getBoundingClientRect(), cx = r.left + r.width / 2, cy = r.top + r.height / 2;
      var dx = e.clientX - cx, dy = e.clientY - cy, dist = Math.sqrt(dx * dx + dy * dy);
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
    var g = GREET[roleGroup()] || GREET['default'] ||
      'Bienvenue sur le <strong>Portail Banque d\'Algérie</strong>.<br>Profil détecté : <strong>{{role}}</strong>.';
    addBotMessage(g, null);
    var hint = contextHint();
    if (hint) setTimeout(function () { addBotMessage('💡 ' + hint, null); }, 950);
    setTimeout(function () { addBotMessage('Que souhaitez-vous faire ?', ctxChips()); }, hint ? 1900 : 1250);
    markWelcomed();
  }
  function returningBadge () {
    setTimeout(function () { if (!STATE.winOpen && !STATE.tourActive) showBadge('<strong>Besoin d\'aide ?</strong><br>Cliquez pour ouvrir l\'assistant.', 6000); }, 1800);
  }

  /* ═════════════════════════════════════════════════════════════
   *  ÉVÉNEMENTS
   * ═════════════════════════════════════════════════════════════ */
  function sendMessage () {
    var v = UI.input.value.trim();
    if (!v) return;
    UI.input.value = ''; handleQuery(v);
  }
  function bindEvents () {
    UI.bubble.addEventListener('click', toggleWindow);
    UI.badge.addEventListener('click', function () { openWindow(); });
    UI.winClose.addEventListener('click', closeWindow);
    UI.popClose.addEventListener('click', closeTour);
    UI.btnNext.addEventListener('click', nextStep);
    UI.btnPrev.addEventListener('click', prevStep);
    UI.send.addEventListener('click', sendMessage);
    UI.input.addEventListener('keydown', function (e) { if (e.key === 'Enter') sendMessage(); });
    D.addEventListener('keydown', function (e) {
      touch();
      if (e.key === 'Escape') {
        if (DEMO.active) stopDemo(); else if (STATE.tourActive) closeTour(); else if (STATE.winOpen) closeWindow();
      } else if (STATE.tourActive && e.key === 'ArrowRight') nextStep();
      else if (STATE.tourActive && e.key === 'ArrowLeft') prevStep();
    });
    D.addEventListener('click', function (e) {
      var t = e.target;
      if (t && t.closest) {
        var lo = t.closest('a[href*="logout"]');
        if (lo) { lsSet(KEYS.welcomeTs, ''); ssSet(KEYS.seen, ''); }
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
   *  INIT
   * ═════════════════════════════════════════════════════════════ */
  var _inited = false;
  function init () {
    if (_inited) return; _inited = true;
    CTX = detectCtx(); PAGE = pageKey();
    detectRoles(); buildDOM(); buildStrip(); bindEvents(); ensureLogo();
    var hadPending = !!(ssGet(KEYS.pendTour) || ssGet(KEYS.pendAct));
    resumePending(); resumePendingAct();
    loadDictionary();
    setInterval(idleTick, 2000);
    W.addEventListener('load', function () { detectRoles(); buildStrip(); });
    whenDict(function () {
      buildStrip();
      if (hadPending) return;
      if (SET.autoOpen && isFreshLogin()) setTimeout(welcome, 600); else returningBadge();
    }, 2200);
  }

  /* ═════════════════════════════════════════════════════════════
   *  API PUBLIQUE
   * ═════════════════════════════════════════════════════════════ */
  W.PortailCompanion = {
    __v5: true, version: VERSION,
    init: init, open: function () { openWindow(); }, close: function () { closeWindow(); },
    query: function (t) { openWindow(); handleQuery(t); },
    startTour: startTour, startDemo: startDemo, roles: ROLES, can: can, roleLabel: roleLabel,
    addKB: function (e) { if (e && e.id) upsert(KB, compileEntry(e)); },
    loadKB: function (obj) { return applyDictionary(obj); },
    addTour: function (id, t) { ALL_TOURS[id] = t; buildStrip(); },
    nudge: nudge, welcome: welcome,
    diag: function () {
      var info = { version: VERSION, ctx: CTX, page: PAGE, user: USER, role: roleLabel(), roles: ROLES, dictionary: { loaded: DICT.loaded, url: DICT.url, version: DICT.version, entries: KB.length, intents: INTENTS.length }, tried: DICT.diag };
      if (W.console) { console.log('[Companion] diagnostic', info); }
      return info;
    }
  };

  if (D.readyState === 'loading') D.addEventListener('DOMContentLoaded', init); else init();

}(window, document));
