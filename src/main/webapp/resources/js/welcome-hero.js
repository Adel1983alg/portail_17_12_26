/* welcome-hero.js - bandeau de bienvenue + rappel mot de passe.
   L'apparition, le minuteur et la disparition sont 100 % CSS : ce fichier ne sert qu'a
   (1) sortir les elements du DOM parent pour les ancrer au viewport,
   (2) fermer a la demande, (3) enchainer le rappel mot de passe.
   Aucune boucle d'animation, aucun minuteur : si le JS echoue, la page reste utilisable. */
(function () {
    'use strict';

    function $(id) { return document.getElementById(id); }

    function revealPwd() {
        var n = $('pwdNotif');
        if (n) { n.classList.add('wb-now'); }
    }

    function dismiss() {
        var t = $('wbToast');
        if (!t || t.classList.contains('wb-gone')) { return; }
        t.classList.add('wb-gone');
    }

    function init() {
        var t = $('wbToast'), n = $('pwdNotif'), st = $('wbStack');
        /* position:fixed est relatif a un ancetre transforme/filtre : on ancre au <body> */
        if (st && st.parentNode !== document.body) { document.body.appendChild(st); }

        if (t) {
            t.addEventListener('animationend', function (e) {
                if (e.target === t && /Out$/.test(e.animationName)) {
                    revealPwd();
                    if (t.parentNode) { t.parentNode.removeChild(t); }
                }
            });
            document.addEventListener('keydown', function (e) {
                if (e.key === 'Escape') { dismiss(); }
            });
        }
    }

    if (document.readyState === 'loading') { document.addEventListener('DOMContentLoaded', init); }
    else { init(); }

    window.WBHero = { dismiss: dismiss };
    window.WBPwd = {
        dismiss: function () {
            var n = $('pwdNotif');
            if (!n) { return; }
            n.classList.add('wb-out');
            window.setTimeout(function () { n.style.display = 'none'; }, 380);
        }
    };
}());
