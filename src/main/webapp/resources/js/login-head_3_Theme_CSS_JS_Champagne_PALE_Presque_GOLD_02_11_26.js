/* BAC : couleur canvas/JS adaptée au thème Luxury */
window.BAC=function(c){var m=window.BAC.m;return(m[c]&&document.documentElement.classList.contains('theme-lux'))?m[c]:c;};
window.BAC.m={"rgba(225,205,94,0.14)": "rgba(218,200,165,0.14)", "rgba(225,205,94,0.42)": "rgba(218,200,165,0.42)", "rgba(225,205,94,0)": "rgba(218,200,165,0)", "rgba(120,190,255,0.95)": "rgba(214,195,155,0.95)", "rgba(243,220,134,1)": "rgba(232,220,198,1)", "rgba(225,205,94,0.55)": "rgba(218,200,165,0.55)", "rgba(225,205,94,0.18)": "rgba(218,200,165,0.18)", "#071326": "#0a0a09", "#f3dc86": "#e8dcc6", "rgba(225,205,94,0.8)": "rgba(218,200,165,0.8)", "#fff3b0": "#f4efe4", "rgba(225,205,94,0.9)": "rgba(218,200,165,0.9)", "#fff3b8": "#f5f0e6", "#e1cd5e": "#dac8a5", "#9a7a22": "#bc9b5a", "#6fb4ff": "#d4bf96", "#12306a": "#1c1b18", "#050d1e": "#080707", "rgba(225,205,94,.4)": "rgba(218,200,165,.4)", "#fff6c8": "#f5f0e6", "#1a3d75": "#201f1c", "#0b1f40": "#11100f", "rgba(225,205,94,.75)": "rgba(218,200,165,.75)", "#061226": "#0a0909", "rgba(225,205,94,.16)": "rgba(218,200,165,.16)", "rgba(225,205,94,.55)": "rgba(218,200,165,.55)", "#14305e": "#191817", "#091a36": "#0e0d0c", "rgba(225,205,94,.5)": "rgba(218,200,165,.5)", "rgba(225,205,94,.22)": "rgba(218,200,165,.22)", "rgba(225,205,94,": "rgba(218,200,165,", "#f5e0a6": "#efe8d9", "#7fb4ff": "#d8c5a0"};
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
        