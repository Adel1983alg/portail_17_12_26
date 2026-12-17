/* ── (1) THÈME AVANT LE PREMIER RENDU : même logique que login.js (setSkin), exécutée dans <head> → plus de flash du thème sombre ──
   (2) MASQUE DE CHARGEMENT : les parties construites en JS (nav, diagramme, rail) restent masquées jusqu'au démarrage ;
       filet de sécurité : levé de toute façon après 2,5 s, quoi qu'il arrive (le formulaire de connexion n'est JAMAIS concerné). */
(function(){var R=document.documentElement,m='dark';
try{var S=window.localStorage;m=S.getItem('ba-lux')==='1'?'lux':(S.getItem('ba-theme')||(window.matchMedia&&matchMedia('(prefers-color-scheme: light)').matches?'light':'dark'));}catch(e){}
if(m!=='light'&&m!=='lux')m='dark';var l=m==='light',x=m==='lux';
R.classList.toggle('theme-light',l);R.classList.toggle('theme-lux',x);R.setAttribute('data-theme',l?'light':'dark');R.setAttribute('data-skin',m);
R.classList.add('ba-pending');setTimeout(function(){R.classList.remove('ba-pending');},2500);})();
/* BAC : couleur canvas/JS adaptée au thème Luxury */
window.BAC=function(c){var m=window.BAC.m;return(m[c]&&document.documentElement.classList.contains('theme-lux'))?m[c]:c;};
window.BAC.m={"rgba(225,205,94,0.14)": "rgba(245,212,169,0.14)", "rgba(225,205,94,0.42)": "rgba(245,212,169,0.42)", "rgba(225,205,94,0)": "rgba(245,212,169,0)", "rgba(120,190,255,0.95)": "rgba(249,232,210,0.95)", "rgba(243,220,134,1)": "rgba(250,232,209,1)", "rgba(225,205,94,0.55)": "rgba(245,212,169,0.55)", "rgba(225,205,94,0.18)": "rgba(245,212,169,0.18)", "#071326": "#0a0908", "#f3dc86": "#fae8d1", "rgba(225,205,94,0.8)": "rgba(245,212,169,0.8)", "#fff3b0": "#fae8d1", "rgba(225,205,94,0.9)": "rgba(245,212,169,0.9)", "#fff3b8": "#fae8d1", "#e1cd5e": "#f5d4a9", "#9a7a22": "#ea9744", "#6fb4ff": "#f9e6cd", "#12306a": "#1b1917", "#050d1e": "#070707", "rgba(225,205,94,.4)": "rgba(245,212,169,.4)", "#fff6c8": "#fae8d1", "#1a3d75": "#1f1d1b", "#0b1f40": "#100f0e", "rgba(225,205,94,.75)": "rgba(245,212,169,.75)", "#061226": "#090908", "rgba(225,205,94,.16)": "rgba(245,212,169,.16)", "rgba(225,205,94,.55)": "rgba(245,212,169,.55)", "#14305e": "#181715", "#091a36": "#0d0d0c", "rgba(225,205,94,.5)": "rgba(245,212,169,.5)", "rgba(225,205,94,.22)": "rgba(245,212,169,.22)", "rgba(225,205,94,": "rgba(245,212,169,", "#f5e0a6": "#fae8d1", "#7fb4ff": "#f9e8d2"};
/* Fallback i18n — SERVICES : si une clé du bundle n'est pas encore définie
           côté serveur, JSF affiche le jeton brut (???clé???). On substitue alors
           un libellé par défaut (FR/EN/AR) pour ne jamais montrer de placeholder.
           Dès que les clés existent dans le bundle Java, ce fallback ne s'applique plus. */
        window.ADM_I18N_FALLBACK = {
            fr: {
                'landing.features.upload.mail': 'Notification e-mail envoyée',
                'landing.features.upload.pdf': 'PDF généré automatiquement',
                'landing.features.trace.session': 'Connexion utilisateur',
                'landing.features.trace.upload': 'Téléversement reçu',
                'landing.features.trace.auto': 'Validation automatique',
                'landing.features.trace.reject': 'Rejet avec PDF d\u2019anomalie',
                'landing.features.trace.mail': 'E-mail de décision envoyé',
                'landing.features.trace.secure': 'Flux chiffré de bout en bout',
                'landing.features.validation.reviewer': 'Agent valideur',
                'landing.features.validation.service': 'Service (auto)',
                'landing.features.validation.pdf': 'Aperçu du PDF de décision',
                'landing.features.validation.ok': 'Validée',
                'landing.features.validation.ko': 'Rejetée',
                'landing.features.validation.mail': 'E-mail de décision envoyé au déclarant',
                'landing.features.agenda.week': 'Semaine en cours',
                'landing.features.agenda.today': 'Aujourd\u2019hui',
                'landing.features.status.validated': 'Validée',
                'landing.features.status.pending': 'En validation',
                'landing.features.status.rejected': 'Rejetée',
                'landing.features.status.draft': 'Brouillon'
            },
            en: {
                'landing.features.upload.mail': 'Email notification sent',
                'landing.features.upload.pdf': 'PDF generated automatically',
                'landing.features.trace.session': 'User session connected',
                'landing.features.trace.upload': 'Upload received',
                'landing.features.trace.auto': 'Automatic validation',
                'landing.features.trace.reject': 'Rejection with anomaly PDF',
                'landing.features.trace.mail': 'Decision email sent',
                'landing.features.trace.secure': 'End-to-end encrypted stream',
                'landing.features.validation.reviewer': 'Reviewer',
                'landing.features.validation.service': 'Service (auto-check)',
                'landing.features.validation.pdf': 'Decision PDF preview',
                'landing.features.validation.ok': 'Validated',
                'landing.features.validation.ko': 'Rejected',
                'landing.features.validation.mail': 'Decision email sent to the submitter',
                'landing.features.agenda.week': 'Current week',
                'landing.features.agenda.today': 'Today',
                'landing.features.status.validated': 'Validated',
                'landing.features.status.pending': 'Under review',
                'landing.features.status.rejected': 'Rejected',
                'landing.features.status.draft': 'Draft'
            },
            ar: {
                'landing.features.upload.mail': 'تم إرسال إشعار بالبريد الإلكتروني',
                'landing.features.upload.pdf': 'تم إنشاء ملف PDF تلقائيًا',
                'landing.features.trace.session': 'اتصال المستخدم',
                'landing.features.trace.upload': 'استلام الإيداع',
                'landing.features.trace.auto': 'مصادقة تلقائية',
                'landing.features.trace.reject': 'رفض مع PDF بالملاحظات',
                'landing.features.trace.mail': 'إرسال بريد القرار',
                'landing.features.trace.secure': 'تدفق مشفّر بالكامل',
                'landing.features.validation.reviewer': 'الموظف المُصادِق',
                'landing.features.validation.service': 'الخدمة (تلقائي)',
                'landing.features.validation.pdf': 'معاينة PDF القرار',
                'landing.features.validation.ok': 'مقبولة',
                'landing.features.validation.ko': 'مرفوضة',
                'landing.features.validation.mail': 'إرسال بريد القرار إلى المُصرِّح',
                'landing.features.agenda.week': 'الأسبوع الجاري',
                'landing.features.agenda.today': 'اليوم',
                'landing.features.status.validated': 'مقبولة',
                'landing.features.status.pending': 'قيد المصادقة',
                'landing.features.status.rejected': 'مرفوضة',
                'landing.features.status.draft': 'مسودة'
            }
        };
        (function() {
            var lang = (window.ADM_LANG === 'en') ? 'en' : (window.ADM_LANG === 'ar' ? 'ar' : 'fr');
            var dict = window.ADM_I18N_FALLBACK[lang] || window.ADM_I18N_FALLBACK.fr;
            var RX = /\?{2,3}\s*(landing\.[A-Za-z0-9_.]+)\s*\?{2,3}/g;
            function fixText(node) {
                if (node.nodeType === 3) {
                    var s = node.nodeValue;
                    if (s && s.indexOf('?') !== -1 && s.indexOf('landing.') !== -1) {
                        node.nodeValue = s.replace(RX, function(m, k) { return dict[k] || m; });
                    }
                } else if (node.nodeType === 1) {
                    for (var i = 0; i < node.childNodes.length; i++) fixText(node.childNodes[i]);
                }
            }
            function run() {
                var sec = document.getElementById('features-section');
                if (sec) fixText(sec);
            }
            if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', run); else run();
        })();
        
/* ── FILET : si landing.js ou landing.css n'est pas chargé (fichier introuvable → /RES_NOT_FOUND dans les logs STS), la page reste utilisable,
   la console dit lequel manque, et la carte affiche un message calme. ── */
window.addEventListener('load',function(){setTimeout(function(){
  var R=document.documentElement,js=!!window.__BA_UI,css=false;
  try{css=getComputedStyle(R).getPropertyValue('--ba-ui-css').trim()==='1';}catch(e){}
  if(js&&css)return;
  R.classList.remove('ba-pending');R.classList.add('ba-safe');
  try{console.error('[portail] Fichier(s) d\u2019interface non charg\u00e9(s) : '+(js?'':'landing.js ')+(css?'':'landing.css ')+'\u2014 v\u00e9rifiez qu\u2019ils sont dans resources/js et resources/css et que les noms correspondent \u00e0 login.xhtml (voir aussi /RES_NOT_FOUND dans les logs).');}catch(e){}
  var f=document.getElementById('loginForm');if(!f||f.querySelector('.kt-note'))return;
  var L=(window.ADM_LANG||'fr').slice(0,2),T={fr:'Le formulaire de connexion est op\u00e9rationnel. Les animations et statistiques sont momentan\u00e9ment indisponibles ; en cas de besoin, contactez l\u2019administrateur.',en:'The sign-in form is working. Animations and statistics are temporarily unavailable; if needed, please contact the administrator.',ar:'\u0646\u0645\u0648\u0630\u062c \u062a\u0633\u062c\u064a\u0644 \u0627\u0644\u062f\u062e\u0648\u0644 \u064a\u0639\u0645\u0644 \u0628\u0634\u0643\u0644 \u0637\u0628\u064a\u0639\u064a. \u0627\u0644\u062d\u0631\u0643\u0627\u062a \u0648\u0627\u0644\u0625\u062d\u0635\u0627\u0621\u0627\u062a \u063a\u064a\u0631 \u0645\u062a\u0627\u062d\u0629 \u0645\u0624\u0642\u062a\u0627\u064b.'};
  var d=document.createElement('div');d.className='alert alert-orange kt-note';d.setAttribute('role','status');d.textContent=T[L]||T.fr;f.insertBefore(d,f.firstChild);
},3500);});
