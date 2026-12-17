/* mail-composer.js — l'enveloppe BA
   ──────────────────────────────────────────────────────────────────────
   Usage :   BAMail.open();        (déjà branché sur l'icône courrier de top-bar.xhtml)

   CONFIGURATION (avant ou après le chargement, ex. dans un <script> de la page) :
     BAMail.config.recipients = [ {value:'support', label:'Support Portail BA'} , ... ];
     BAMail.config.send = function (payload) { return Promise };   // ← VOTRE ENVOI
         payload = { to, subject, message, attachments:[{name,type,size,dataUrl}] }
         → résoudre = « envoyé » ; rejeter (Error) = l'enveloppe se rouvre avec le message d'erreur.

   Tant que config.send n'est pas défini, le composeur tourne en MODE DÉMO :
   toute l'animation joue, un bandeau « démo » est affiché et RIEN n'est envoyé.

   Exemple de branchement PrimeFaces (remoteCommand + bean existant) :
     <h:form><p:remoteCommand name="baMailSend" actionListener="#{mailFeedbackMB.send}"
              oncomplete="BAMail._done(args)"/></h:form>
     BAMail.config.send = function (p) {
       return new Promise(function (ok, ko) {
         BAMail._done = function (a) { a && a.ok === 'true' ? ok() : ko(new Error((a && a.msg) || 'Échec de l\'envoi')); };
         baMailSend([{ name: 'payload', value: JSON.stringify(p) }]);
       });
     };
   (côté bean : PrimeFaces.current().ajax().addCallbackParam("ok", true) ; "msg" en cas d'erreur)

   La capture d'écran (getDisplayMedia) exige HTTPS ou localhost. En HTTP simple, le bouton
   explique la solution de repli (Win+Maj+S puis Ctrl+V dans la carte : le collage d'image
   fonctionne partout). Aucune dépendance externe. */
(function (global) {
  'use strict';

  var CFG = {
    recipients: [{ value: 'support', label: 'Support — Portail BA' }],
    maxFiles: 5,
    maxFileMB: 5,
    send: null            /* null = mode démo */
  };

  var T = { enter: 650, crack: 600, open: 1050, compose: 950, insert1: 850, insert2: 900, close: 1000, stamp: 1000, hold: 700, fly: 950 };
  if (global.matchMedia && global.matchMedia('(prefers-reduced-motion: reduce)').matches) {
    for (var k in T) { T[k] = 40; }
  }

  var root, stage, card, files = [], busy = false, ready = false, lastFocus = null;

  function wait(ms) { return new Promise(function (r) { setTimeout(r, ms); }); }
  function esc(s) { return String(s).replace(/[&<>"]/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]; }); }
  function $(s, r) { return (r || document).querySelector(s); }

  /* ═══ DÉFINITIONS SVG PARTAGÉES (une seule fois) ═══════════════════ */
  function holes(n, r, hr) {
    var out = '';
    for (var i = 0; i < n; i++) {
      var a = (i / n) * Math.PI * 2;
      out += '<circle cx="' + (60 + Math.cos(a) * r).toFixed(2) + '" cy="' + (60 + Math.sin(a) * r).toFixed(2) + '" r="' + hr + '"/>';
    }
    return out;
  }
  var DEFS =
    '<svg xmlns="http://www.w3.org/2000/svg" width="0" height="0" style="position:absolute;width:0;height:0;overflow:hidden" aria-hidden="true" focusable="false"><defs>' +
    /* papier */
    '<linearGradient id="bmPaperV" x1="0" y1="0" x2="0" y2="1"><stop offset="0" style="stop-color:var(--bm-p1)"/><stop offset="1" style="stop-color:var(--bm-p3)"/></linearGradient>' +
    '<linearGradient id="bmPaperL" x1="0" y1="0" x2="1" y2="1"><stop offset="0" style="stop-color:var(--bm-p1)"/><stop offset=".55" style="stop-color:var(--bm-p2)"/><stop offset="1" style="stop-color:var(--bm-p3)"/></linearGradient>' +
    '<linearGradient id="bmPaperR" x1="1" y1="0" x2="0" y2="1"><stop offset="0" style="stop-color:var(--bm-p1)"/><stop offset=".55" style="stop-color:var(--bm-p2)"/><stop offset="1" style="stop-color:var(--bm-p3)"/></linearGradient>' +
    '<linearGradient id="bmPaperB" x1="0" y1="1" x2="0" y2="0"><stop offset="0" style="stop-color:var(--bm-p2)"/><stop offset="1" style="stop-color:var(--bm-p1)"/></linearGradient>' +
    '<linearGradient id="bmFoil" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#FFF1B5"/><stop offset=".5" stop-color="#E1CD5E"/><stop offset="1" stop-color="#B8923A"/></linearGradient>' +
    /* doublure « enveloppe de sécurité » : treillis losangé */
    '<pattern id="bmLiner" width="16" height="16" patternUnits="userSpaceOnUse" patternTransform="rotate(45)">' +
    '<rect width="16" height="16" style="fill:var(--bm-liner-bg)"/><path d="M0 8h16M8 0v16" style="stroke:var(--bm-liner)" stroke-width="1"/>' +
    '<circle cx="8" cy="8" r="1.7" style="fill:var(--bm-liner)"/><circle cx="0" cy="0" r="1.2" style="fill:var(--bm-liner)"/><circle cx="16" cy="0" r="1.2" style="fill:var(--bm-liner)"/>' +
    '<circle cx="0" cy="16" r="1.2" style="fill:var(--bm-liner)"/><circle cx="16" cy="16" r="1.2" style="fill:var(--bm-liner)"/></pattern>' +
    '<filter id="bmGrain" x="0" y="0" width="100%" height="100%"><feTurbulence type="fractalNoise" baseFrequency=".9" numOctaves="2" seed="5"/>' +
    '<feColorMatrix values="0 0 0 0 .3  0 0 0 0 .22  0 0 0 0 .1  0 0 0 .11 0"/></filter>' +
    '<clipPath id="bmRound"><rect width="620" height="400" rx="16"/></clipPath>' +
    /* cire */
    '<filter id="bmWaxEdge" x="-20%" y="-20%" width="140%" height="140%"><feTurbulence type="fractalNoise" baseFrequency=".035" numOctaves="3" seed="9" result="t"/>' +
    '<feDisplacementMap in="SourceGraphic" in2="t" scale="10" xChannelSelector="R" yChannelSelector="G"/></filter>' +
    '<radialGradient id="bmWaxG" cx=".36" cy=".3" r=".85"><stop offset="0" style="stop-color:var(--bm-seal-a)"/><stop offset=".5" style="stop-color:var(--bm-seal-b)"/><stop offset="1" style="stop-color:var(--bm-seal-c)"/></radialGradient>' +
    '<radialGradient id="bmSpec" cx=".3" cy=".22" r=".5"><stop offset="0" stop-color="#fff" stop-opacity=".65"/><stop offset="1" stop-color="#fff" stop-opacity="0"/></radialGradient>' +
    '<path id="bmSealArc" d="M31 60a29 29 0 1 1 58 0a29 29 0 1 1 -58 0"/>' +
    '<path id="bmStampTop" d="M25 60a35 35 0 0 1 70 0"/><path id="bmStampBot" d="M16 60a44 44 0 0 0 88 0"/>' +
    '</defs>' +

    /* ── SCEAU BA ─────────────────────────────────────────────── */
    '<symbol id="bm-seal-art" viewBox="0 0 120 120">' +
    '<g filter="url(#bmWaxEdge)"><circle cx="60" cy="60" r="47" fill="url(#bmWaxG)"/>' +
    '<circle cx="24" cy="93" r="9" fill="url(#bmWaxG)"/><circle cx="99" cy="90" r="7" fill="url(#bmWaxG)"/><circle cx="96" cy="24" r="6" fill="url(#bmWaxG)"/></g>' +
    '<circle cx="60" cy="60" r="37" fill="none" style="stroke:var(--bm-seal-lo)" stroke-width="2" transform="translate(.9 .9)"/>' +
    '<circle cx="60" cy="60" r="37" fill="none" style="stroke:var(--bm-seal-hi)" stroke-width="1.6" transform="translate(-.8 -.8)"/>' +
    '<text font-family="Segoe UI,Arial,sans-serif" font-size="6.1" font-weight="700" letter-spacing="1.2" style="fill:var(--bm-seal-lo)" transform="translate(.6 .6)"><textPath href="#bmSealArc" startOffset="0" textLength="176" lengthAdjust="spacing">BANQUE D\'ALGÉRIE ✦ BANK OF ALGERIA ✦</textPath></text>' +
    '<text font-family="Segoe UI,Arial,sans-serif" font-size="6.1" font-weight="700" letter-spacing="1.2" style="fill:var(--bm-seal-ink)"><textPath href="#bmSealArc" startOffset="0" textLength="176" lengthAdjust="spacing">BANQUE D\'ALGÉRIE ✦ BANK OF ALGERIA ✦</textPath></text>' +
    '<text x="60" y="71.5" text-anchor="middle" font-family="Palatino Linotype,Georgia,serif" font-size="33" font-weight="800" letter-spacing="-1" style="fill:var(--bm-seal-lo)" transform="translate(1 1)">BA</text>' +
    '<text x="60" y="71.5" text-anchor="middle" font-family="Palatino Linotype,Georgia,serif" font-size="33" font-weight="800" letter-spacing="-1" style="fill:var(--bm-seal-hi)" transform="translate(-.7 -.7)">BA</text>' +
    '<text x="60" y="71.5" text-anchor="middle" font-family="Palatino Linotype,Georgia,serif" font-size="33" font-weight="800" letter-spacing="-1" style="fill:var(--bm-seal-ink)">BA</text>' +
    '<ellipse cx="42" cy="34" rx="26" ry="15" fill="url(#bmSpec)" transform="rotate(-28 42 34)"/>' +
    '</symbol>' +

    /* ── TIMBRE ROND BA (bord perforé) ─────────────────────────── */
    '<symbol id="bm-stamp-art" viewBox="0 0 120 120">' +
    '<circle cx="60" cy="60" r="58" fill="url(#bmFoil)"/>' +
    '<g style="fill:var(--bm-card)">' + holes(46, 58.2, 2.7) + '</g>' +
    '<circle cx="60" cy="60" r="53" fill="none" stroke="#fff" stroke-opacity=".55" stroke-width="1"/>' +
    '<circle cx="60" cy="60" r="51" fill="#0B2A52"/>' +
    '<circle cx="60" cy="60" r="51" fill="url(#bmSpec)" opacity=".5"/>' +
    '<circle cx="60" cy="60" r="47" fill="none" stroke="#E1CD5E" stroke-width="1" stroke-opacity=".85"/>' +
    '<circle cx="60" cy="60" r="27" fill="none" stroke="#E1CD5E" stroke-width=".8" stroke-opacity=".6"/>' +
    '<text font-family="Segoe UI,Arial,sans-serif" font-size="8.2" font-weight="800" fill="#F4DE7B" letter-spacing="1.8"><textPath href="#bmStampTop" startOffset="50%" text-anchor="middle">BANQUE D\'ALGÉRIE</textPath></text>' +
    '<text font-family="Segoe UI,Arial,sans-serif" font-size="7" font-weight="700" fill="#F4DE7B" letter-spacing="2.2"><textPath href="#bmStampBot" startOffset="50%" text-anchor="middle">PORTAIL · 1962</textPath></text>' +
    '<text x="60" y="68.5" text-anchor="middle" font-family="Palatino Linotype,Georgia,serif" font-size="27" font-weight="800" letter-spacing="-.5" fill="url(#bmFoil)">BA</text>' +
    '<text x="60" y="82" text-anchor="middle" font-family="Tahoma,Arial,sans-serif" font-size="8.6" font-weight="700" fill="#F4DE7B">بنك الجزائر</text>' +
    '<g transform="translate(60 40)" fill="none" stroke="#F4DE7B" stroke-width="1.1" stroke-linejoin="round"><rect x="-5" y="-5" width="10" height="10" rx="1"/><rect x="-5" y="-5" width="10" height="10" rx="1" transform="rotate(45)"/></g>' +
    '</symbol>' +
    '</svg>';

  /* ═══ ENVELOPPE (SVG) ═════════════════════════════════════════════ */
  var ENV_BACK =
    '<svg class="bm-part bm-back" width="620" height="400" viewBox="0 0 620 400"><g clip-path="url(#bmRound)">' +
    '<rect width="620" height="400" fill="url(#bmPaperV)"/><rect width="620" height="400" fill="url(#bmLiner)"/>' +
    '<rect width="620" height="400" filter="url(#bmGrain)"/></g>' +
    '<rect x=".75" y=".75" width="618.5" height="398.5" rx="16" fill="none" style="stroke:var(--bm-edge)" stroke-opacity=".7" stroke-width="1.5"/></svg>';

  var ENV_FRONT =
    '<svg class="bm-part bm-front" width="620" height="400" viewBox="0 0 620 400"><g clip-path="url(#bmRound)">' +
    '<polygon points="0,0 310,226 0,400" fill="url(#bmPaperL)"/>' +
    '<polygon points="620,0 310,226 620,400" fill="url(#bmPaperR)"/>' +
    '<polygon points="0,400 310,226 620,400" fill="url(#bmPaperB)"/>' +
    '<g filter="url(#bmGrain)"><rect width="620" height="400"/></g>' +
    /* plis : ombre + lumière */
    '<g fill="none" stroke-linejoin="round">' +
    '<path d="M0 0 310 226 620 0" stroke="rgba(40,26,6,.22)" stroke-width="3.4" transform="translate(0 2.5)"/>' +
    '<path d="M0 400 310 226 620 400" stroke="rgba(40,26,6,.16)" stroke-width="3" transform="translate(0 -2)"/>' +
    '<path d="M0 0 310 226 620 0" stroke="rgba(255,255,255,.6)" stroke-width="1.3"/>' +
    '<path d="M0 400 310 226 620 400" stroke="rgba(255,255,255,.5)" stroke-width="1.1"/>' +
    '<path d="M0 0 310 226 620 0" style="stroke:var(--bm-edge)" stroke-opacity=".75" stroke-width="1" transform="translate(0 -1.8)"/>' +
    '</g>' +
    /* liseré de sécurité en bas + mention */
    '<rect x="14" y="372" width="592" height="14" rx="3" fill="url(#bmLiner)" opacity=".55"/>' +
    '<text x="310" y="382.6" text-anchor="middle" font-family="Segoe UI,Arial,sans-serif" font-size="7.4" font-weight="800" letter-spacing="3.2" style="fill:var(--bm-edge)">PORTAIL BANQUE D\'ALGÉRIE  ·  CORRESPONDANCE  ·  BANK OF ALGERIA</text>' +
    '</g>' +
    '<path d="M.75 0 V384 Q.75 399.25 16 399.25 H604 Q619.25 399.25 619.25 384 V0" fill="none" style="stroke:var(--bm-edge)" stroke-opacity=".8" stroke-width="1.5"/></svg>';

  var FLAP_OUT =
    '<svg width="620" height="236" viewBox="0 0 620 236">' +
    '<defs><linearGradient id="bmFlapG" x1="0" y1="0" x2="0" y2="1"><stop offset="0" style="stop-color:var(--bm-p1)"/><stop offset="1" style="stop-color:var(--bm-p2)"/></linearGradient>' +
    '<clipPath id="bmFlapClip"><path d="M0 0 H620 L322 230 Q310 240 298 230 Z"/></clipPath></defs>' +
    '<g clip-path="url(#bmFlapClip)"><rect width="620" height="236" fill="url(#bmFlapG)"/><rect width="620" height="236" filter="url(#bmGrain)"/>' +
    '<path d="M18 0 L310 206 L602 0" fill="none" style="stroke:var(--bm-edge)" stroke-opacity=".55" stroke-width="1" stroke-dasharray="2 5" stroke-linecap="round"/>' +
    '<path d="M0 0 H620 L322 230 Q310 240 298 230 Z" fill="none" stroke="rgba(255,255,255,.55)" stroke-width="2"/></g>' +
    '<path d="M0 .8 H620 L322 230 Q310 240 298 230 Z" fill="none" style="stroke:var(--bm-edge)" stroke-opacity=".85" stroke-width="1.6" stroke-linejoin="round"/></svg>';

  var FLAP_IN =
    '<svg width="620" height="236" viewBox="0 0 620 236">' +
    '<clipPath id="bmFlapClip2"><path d="M0 0 H620 L322 230 Q310 240 298 230 Z"/></clipPath>' +
    '<g clip-path="url(#bmFlapClip2)"><rect width="620" height="236" fill="url(#bmLiner)"/>' +
    '<rect width="620" height="236" fill="url(#bmFlapG)" opacity=".28"/><rect width="620" height="236" filter="url(#bmGrain)"/></g>' +
    '<path d="M0 .8 H620 L322 230 Q310 240 298 230 Z" fill="none" style="stroke:var(--bm-edge)" stroke-opacity=".9" stroke-width="1.6" stroke-linejoin="round"/></svg>';

  /* ═══ CARTE ═══════════════════════════════════════════════════════ */
  var ICO = {
    cam: '<svg viewBox="0 0 24 24"><path d="M4 8.5A2 2 0 016 6.5h1.6l1.2-1.8a1 1 0 01.8-.4h4.8a1 1 0 01.8.4l1.2 1.8H18a2 2 0 012 2V17a2 2 0 01-2 2H6a2 2 0 01-2-2z"/><circle cx="12" cy="12.6" r="3.3"/></svg>',
    clip: '<svg viewBox="0 0 24 24"><path d="m20 11.5-7.6 7.6a4.6 4.6 0 01-6.5-6.5l8-8a3 3 0 014.2 4.2l-8 8a1.4 1.4 0 01-2-2l7.3-7.3"/></svg>',
    x: '<svg viewBox="0 0 24 24"><path d="M6 6l12 12M18 6 6 18"/></svg>',
    seal: '<svg viewBox="0 0 24 24"><path d="M5 12.5l4.5 4.5L19 7.5"/></svg>',
    ok: '<svg viewBox="0 0 24 24"><path d="m5 12.5 4.5 4.5L19 7.5"/></svg>'
  };
  var EMBLEM =
    '<svg viewBox="0 0 44 44"><circle cx="22" cy="22" r="20" fill="none" stroke="#C9A13E" stroke-width="1" stroke-dasharray="1.6 3"/>' +
    '<rect x="11.5" y="11.5" width="21" height="21" rx="3" fill="none" stroke="#0C4283" stroke-width="2"/>' +
    '<rect x="11.5" y="11.5" width="21" height="21" rx="3" fill="none" stroke="#C9A13E" stroke-width="2" transform="rotate(45 22 22)"/>' +
    '<circle cx="22" cy="22" r="3.4" fill="#C9A13E"/></svg>';

  function postmark(dateTxt) {
    var waves = '';
    for (var i = 0; i < 5; i++) {
      waves += '<path d="M52 ' + (34 + i * 6) + ' q 6 -5 12 0 t 12 0 t 12 0 t 12 0" fill="none" stroke="#0B2A52" stroke-width="1.5" stroke-linecap="round"/>';
    }
    return '<svg viewBox="0 0 130 84"><circle cx="40" cy="42" r="35" fill="none" stroke="#0B2A52" stroke-width="1.8"/>' +
      '<circle cx="40" cy="42" r="27.5" fill="none" stroke="#0B2A52" stroke-width="1"/>' +
      '<path id="bmPmArc" d="M13 42a27 27 0 0 1 54 0" fill="none"/>' +
      '<text font-family="Segoe UI,Arial,sans-serif" font-size="7" font-weight="800" fill="#0B2A52" letter-spacing="1.4"><textPath href="#bmPmArc" startOffset="50%" text-anchor="middle">PORTAIL BA</textPath></text>' +
      '<text x="40" y="45" text-anchor="middle" font-family="Segoe UI,Arial,sans-serif" font-size="8" font-weight="800" fill="#0B2A52">' + esc(dateTxt) + '</text>' +
      '<text x="40" y="57" text-anchor="middle" font-family="Segoe UI,Arial,sans-serif" font-size="6" font-weight="700" fill="#0B2A52" letter-spacing="1.6">ALGER · DZ</text>' + waves + '</svg>';
  }

  function senderName() {
    var el = $('.ug-name') || $('.user-menu .hidden-xs');
    var n = el ? (el.textContent || '').trim() : '';
    return n || 'Utilisateur du portail';
  }

  /* ═══ CONSTRUCTION ════════════════════════════════════════════════ */
  function build() {
    var name = senderName();
    var date = new Date().toLocaleDateString('fr-FR', { day: '2-digit', month: 'short', year: 'numeric' }).replace('.', '').toUpperCase();
    var opts = CFG.recipients.map(function (r) { return '<option value="' + esc(r.value) + '">' + esc(r.label) + '</option>'; }).join('');

    root = document.createElement('div');
    root.className = 'bm-root';
    root.setAttribute('data-state', 'pre');
    root.innerHTML = DEFS +      /* les défs vivent DANS .bm-root pour hériter des variables --bm-* */
      '<div class="bm-backdrop"></div>' +
      '<button type="button" class="bm-x" data-act="cancel" aria-label="Fermer">' + ICO.x + '</button>' +
      '<div class="bm-stage"><div class="bm-fly">' + ENV_BACK +
          '<div class="bm-card" role="dialog" aria-modal="true" aria-labelledby="bm-title">' +
            '<div class="bm-paper"><div class="bm-frame"></div>' +
              '<header class="bm-head"><span class="bm-emblem">' + EMBLEM + '</span>' +
                '<div><div class="bm-org">Portail Banque d\'Algérie</div><h2 class="bm-title" id="bm-title">Nouveau message</h2></div></header>' +
              '<div class="bm-postmark" aria-hidden="true">' + postmark(date) + '</div>' +
              '<div class="bm-stamp" aria-hidden="true"><svg viewBox="0 0 120 120"><use href="#bm-stamp-art"/></svg></div>' +
              '<div class="bm-orn" aria-hidden="true"><i></i></div>' +
              '<div class="bm-row"><span class="lbl">De</span><div class="bm-from"><b class="bm-av">' + esc(name.charAt(0).toUpperCase()) + '</b><span>' + esc(name) + '</span></div></div>' +
              '<label class="bm-row"><span class="lbl">À</span><select id="bm-to">' + opts + '</select></label>' +
              '<label class="bm-row"><span class="lbl">Objet</span><input id="bm-subject" type="text" maxlength="120" placeholder="Objet de votre message" autocomplete="off"></label>' +
              '<div class="bm-msg"><textarea id="bm-body" maxlength="4000" placeholder="Écrivez votre message…"></textarea></div>' +
              '<div class="bm-attach">' +
                '<button type="button" class="bm-btn-chip" data-act="shot">' + ICO.cam + 'Capture d\'écran</button>' +
                '<button type="button" class="bm-btn-chip" data-act="file">' + ICO.clip + 'Joindre un fichier</button>' +
                '<input type="file" id="bm-file" multiple hidden accept="image/*,.pdf,.doc,.docx,.xls,.xlsx,.csv,.txt,.xml,.zip">' +
                '<div class="bm-files" id="bm-files"></div></div>' +
              '<div class="bm-error" id="bm-error" role="alert"></div>' +
              '<footer class="bm-foot"><span class="bm-hint">Astuce : collez une image avec Ctrl + V</span>' +
                '<button type="button" class="bm-ghost" data-act="cancel">Annuler</button>' +
                '<button type="button" class="bm-send" data-act="send"><span class="ico">' + ICO.seal + '</span>Sceller &amp; envoyer</button></footer>' +
            '</div></div>' +
          ENV_FRONT +
          '<div class="bm-part bm-flapw"><div class="bm-flap"><div class="bm-face out">' + FLAP_OUT + '</div><div class="bm-face in">' + FLAP_IN + '</div>' +
            '<div class="bm-seal"><div class="half l"><svg viewBox="0 0 120 120"><use href="#bm-seal-art"/></svg></div>' +
            '<div class="half r"><svg viewBox="0 0 120 120"><use href="#bm-seal-art"/></svg></div></div></div></div>' +
      '</div></div>' +
      '<div class="bm-busy"><i></i>Envoi en cours…</div>' +
      (typeof CFG.send === 'function' ? '' : '<div class="bm-demo">Mode démo — aucun envoi réel</div>');
    document.body.appendChild(root);
    stage = $('.bm-stage', root);
    card = $('.bm-card', root);
    fit();

    root.addEventListener('click', onClick);
    $('#bm-file', root).addEventListener('change', function (e) { addFiles(e.target.files); e.target.value = ''; });
    card.addEventListener('paste', onPaste);
    card.addEventListener('dragover', function (e) { e.preventDefault(); });
    card.addEventListener('drop', function (e) { e.preventDefault(); if (e.dataTransfer && e.dataTransfer.files) { addFiles(e.dataTransfer.files); } });
  }

  function fit() {
    if (!root) { return; }
    var k = Math.min(1, (window.innerWidth - 20) / 640, (window.innerHeight - 20) / 660);
    root.style.setProperty('--bm-k', k.toFixed(3));
  }
  window.addEventListener('resize', fit);

  /* ═══ SÉQUENCEUR ══════════════════════════════════════════════════ */
  function go(state, ms) { root.setAttribute('data-state', state); return wait(ms); }

  function open() {
    if (root) { return; }
    lastFocus = document.activeElement;
    files = []; busy = false; ready = false;
    build();
    document.addEventListener('keydown', onKey, true);
    void root.offsetWidth;
    root.classList.add('is-in');
    go('closed', T.enter)
      .then(function () { return go('cracking', T.crack); })
      .then(function () { return go('open', T.open); })
      .then(function () { return go('compose', T.compose); })
      .then(function () { ready = true; var s = $('#bm-subject', root); if (s) { s.focus(); } });
  }

  function dirty() { return !!($('#bm-subject', root).value.trim() || $('#bm-body', root).value.trim() || files.length); }

  /* la carte rentre, le rabat se referme, le sceau est frappé — pour l'envoi ET pour l'annulation */
  function fold() {
    return go('insert1', T.insert1)
      .then(function () { return go('insert2', T.insert2); })
      .then(function () { return go('closing', T.close); })
      .then(function () { return go('sealed', T.stamp); });
  }

  function cancel(force) {
    if (!root || busy || !ready) { return; }
    if (!force && dirty() && !global.confirm('Abandonner ce message ?')) { return; }
    ready = false; busy = true;
    if (document.activeElement && document.activeElement.blur) { document.activeElement.blur(); }
    fold().then(function () { return wait(420); })
      .then(function () { return go('leave', 560); })
      .then(destroy);
  }

  function destroy() {
    document.removeEventListener('keydown', onKey, true);
    if (root && root.parentNode) { root.parentNode.removeChild(root); }
    root = stage = card = null;
    if (lastFocus && lastFocus.focus) { try { lastFocus.focus(); } catch (e) { } }
  }

  function showError(msg) {
    var e = $('#bm-error', root);
    e.textContent = msg || '';
    e.classList.toggle('show', !!msg);
  }

  function collect() {
    return {
      to: $('#bm-to', root).value,
      subject: $('#bm-subject', root).value.trim(),
      message: $('#bm-body', root).value.trim(),
      attachments: files.map(function (f) { return { name: f.name, type: f.type, size: f.size, dataUrl: f.dataUrl }; })
    };
  }

  function seal() {
    if (!ready || busy) { return; }
    var p = collect();
    if (!p.subject && !p.message && !p.attachments.length) { showError('Écrivez un message ou joignez un document avant de sceller.'); $('#bm-body', root).focus(); return; }
    if (!p.subject) { showError('Ajoutez un objet à votre message.'); $('#bm-subject', root).focus(); return; }
    showError('');
    busy = true; ready = false;
    if (document.activeElement && document.activeElement.blur) { document.activeElement.blur(); }

    var demo = typeof CFG.send !== 'function';
    var result = new Promise(function (res) {
      (demo ? wait(900).then(function () { return null; }) : Promise.resolve().then(function () { return CFG.send(p); }))
        .then(function () { res({ ok: true }); }, function (e) { res({ ok: false, e: e }); });
    });

    fold()
      .then(function () { root.classList.add('is-busy'); return result; })
      .then(function (r) {
        root.classList.remove('is-busy');
        if (r.ok) {
          return wait(T.hold).then(function () { return go('sent', T.fly); }).then(function () {
            toast(demo ? 'Mode démo : message scellé, rien n\'a été envoyé' : 'Message scellé et envoyé');
            destroy();
          });
        }
        /* échec : l'enveloppe se rouvre, la carte ressort, le message est conservé */
        return go('open', T.open).then(function () { return go('compose', T.compose); }).then(function () {
          busy = false; ready = true;
          showError((r.e && r.e.message) || 'L\'envoi a échoué. Votre message est conservé, vous pouvez réessayer.');
        });
      });
  }

  function toast(msg) {
    var t = document.createElement('div');
    t.className = 'bm-toast';
    t.innerHTML = '<span class="ok">' + ICO.ok + '</span>' + esc(msg);
    document.body.appendChild(t);
    void t.offsetWidth; t.classList.add('show');
    setTimeout(function () { t.classList.remove('show'); setTimeout(function () { if (t.parentNode) { t.parentNode.removeChild(t); } }, 500); }, 3600);
  }

  /* ═══ PIÈCES JOINTES ══════════════════════════════════════════════ */
  function fmt(n) { return n > 1048576 ? (n / 1048576).toFixed(1) + ' Mo' : Math.max(1, Math.round(n / 1024)) + ' Ko'; }
  function addBlob(name, type, size, dataUrl) {
    if (files.length >= CFG.maxFiles) { showError('Maximum ' + CFG.maxFiles + ' pièces jointes.'); return; }
    if (size > CFG.maxFileMB * 1048576) { showError(name + ' dépasse ' + CFG.maxFileMB + ' Mo (' + fmt(size) + ').'); return; }
    showError('');
    files.push({ name: name, type: type, size: size, dataUrl: dataUrl });
    renderFiles();
  }
  function addFiles(list) {
    Array.prototype.forEach.call(list || [], function (f) {
      var rd = new FileReader();
      rd.onload = function () { addBlob(f.name || 'image.png', f.type, f.size, rd.result); };
      rd.readAsDataURL(f);
    });
  }
  function renderFiles() {
    var box = $('#bm-files', root); if (!box) { return; }
    box.innerHTML = '';
    files.forEach(function (f, i) {
      var d = document.createElement('div'); d.className = 'bm-file'; d.title = f.name + ' — ' + fmt(f.size);
      d.innerHTML = (/^image\//.test(f.type) ? '<img alt="" src="' + f.dataUrl + '">' : '<span class="ext">' + esc((f.name.split('.').pop() || 'fic').slice(0, 4)) + '</span>') +
        '<button type="button" aria-label="Retirer" data-rm="' + i + '">×</button>';
      box.appendChild(d);
    });
  }
  function onPaste(e) {
    var items = (e.clipboardData && e.clipboardData.items) || [];
    for (var i = 0; i < items.length; i++) {
      if (items[i].kind === 'file' && /^image\//.test(items[i].type)) {
        var f = items[i].getAsFile();
        if (f) { e.preventDefault(); var n = 'capture-' + stamp() + '.png'; var rd = new FileReader(); (function (ff, nn) { rd.onload = function () { addBlob(nn, ff.type, ff.size, rd.result); }; rd.readAsDataURL(ff); })(f, n); }
      }
    }
  }
  function stamp() { var d = new Date(), p = function (x) { return (x < 10 ? '0' : '') + x; }; return d.getFullYear() + p(d.getMonth() + 1) + p(d.getDate()) + '-' + p(d.getHours()) + p(d.getMinutes()) + p(d.getSeconds()); }

  function capture() {
    var md = navigator.mediaDevices;
    if (!md || !md.getDisplayMedia) {
      showError('Capture directe indisponible (HTTPS requis). Faites Win + Maj + S, sélectionnez la zone, puis collez-la ici avec Ctrl + V.');
      return;
    }
    showError('');
    root.classList.add('is-hidden');           /* la carte ne doit pas apparaître sur la capture */
    var stream;
    md.getDisplayMedia({ video: true, audio: false, preferCurrentTab: true }).then(function (s) {
      stream = s;
      var v = document.createElement('video'); v.muted = true; v.playsInline = true; v.srcObject = s;
      return v.play().then(function () { return wait(500); }).then(function () {
        var c = document.createElement('canvas'), w = v.videoWidth, h = v.videoHeight, sc = Math.min(1, 1600 / w);
        c.width = Math.round(w * sc); c.height = Math.round(h * sc);
        c.getContext('2d').drawImage(v, 0, 0, c.width, c.height);
        var url = c.toDataURL('image/jpeg', .86);
        addBlob('capture-' + stamp() + '.jpg', 'image/jpeg', Math.round(url.length * 0.75), url);
      });
    }).catch(function (err) {
      if (err && err.name !== 'NotAllowedError' && err.name !== 'AbortError') { showError('Capture impossible : ' + (err.message || err.name)); }
    }).then(function () {
      if (stream) { stream.getTracks().forEach(function (t) { t.stop(); }); }
      if (root) { root.classList.remove('is-hidden'); }
    });
  }

  /* ═══ ÉVÉNEMENTS ══════════════════════════════════════════════════ */
  function onClick(e) {
    var rm = e.target.closest && e.target.closest('[data-rm]');
    if (rm) { files.splice(+rm.getAttribute('data-rm'), 1); renderFiles(); return; }
    var b = e.target.closest && e.target.closest('[data-act]');
    if (!b || !ready) { return; }
    var a = b.getAttribute('data-act');
    if (a === 'send') { seal(); }
    else if (a === 'cancel') { cancel(false); }
    else if (a === 'file') { $('#bm-file', root).click(); }
    else if (a === 'shot') { capture(); }
  }
  function onKey(e) {
    if (!root) { return; }
    if (e.key === 'Escape') { e.preventDefault(); e.stopPropagation(); cancel(false); return; }
    if (e.key === 'Enter' && (e.ctrlKey || e.metaKey) && ready) { e.preventDefault(); seal(); return; }
    if (e.key === 'Tab' && ready) {
      var f = Array.prototype.filter.call(card.querySelectorAll('button, input:not([hidden]), select, textarea'), function (x) { return !x.disabled; });
      f.push($('.bm-x', root));
      if (!f.length) { return; }
      var first = f[0], last = f[f.length - 1];
      if (!card.contains(document.activeElement) && document.activeElement !== last) { first.focus(); e.preventDefault(); }
      else if (e.shiftKey && document.activeElement === first) { last.focus(); e.preventDefault(); }
      else if (!e.shiftKey && document.activeElement === last) { first.focus(); e.preventDefault(); }
    }
  }

  global.BAMail = { open: open, config: CFG, _done: function () { } };
})(window);
