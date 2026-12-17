/* login-main.js — script inline de login.xhtml extrait (3 expressions EL remplacées par window.BA_CFG) */

        

        var ADM_LANG = (typeof window.ADM_LANG !== 'undefined') ? window.ADM_LANG : 'fr';

        function fmtN(n) {

            var loc = ADM_LANG === 'ar' ? 'ar-DZ' : (ADM_LANG === 'en' ? 'en-GB' : 'fr-FR');

            return (+n).toLocaleString(loc);

        }

        /* ─── FIX 1 — WebGL retiré (beam CSS pur, 3 divs animées, zéro GPU) ─── */

        /* ─── BOOT SEQUENCE (pure JS — no GSAP needed) ─── */

        document.addEventListener('DOMContentLoaded', function() {

            /* Initial hidden states */

            var ids = ['bg-orange-bottom','bg-darkorange-bottom','bg-orange-topleft'];

            document.getElementById('bg-orange-bottom').style.cssText    += ';transform:translate(-100%,100%);transition:transform 1.5s cubic-bezier(0.4,0,0.2,1)';

            document.getElementById('bg-darkorange-bottom').style.cssText += ';transform:translate(-100%,100%);transition:transform 1.5s 0.2s cubic-bezier(0.4,0,0.2,1)';

            document.getElementById('bg-orange-topleft').style.cssText    += ';transform:translateX(-100%);transition:transform 1.2s cubic-bezier(0.4,0,0.2,1)';

            var heroPill   = document.getElementById('hero-pill');

            var preTitle   = document.getElementById('pre-title');

            var titleText  = document.getElementById('title-text');

            if (heroPill) heroPill.style.cssText += ';opacity:0;transform:translateY(-20px);transition:opacity 0.8s 0.8s ease,transform 0.8s 0.8s ease';

            preTitle.style.cssText   += ';opacity:0;letter-spacing:0.5em;transition:opacity 1s 1.1s ease,letter-spacing 1s 1.1s ease';

            titleText.style.cssText  += ';opacity:0;transform:scale(1.1);filter:blur(10px);transition:opacity 1.5s 1.3s cubic-bezier(0.16,1,0.3,1),transform 1.5s 1.3s cubic-bezier(0.16,1,0.3,1),filter 1.5s 1.3s cubic-bezier(0.16,1,0.3,1)';

            /* Trigger on next frame */

            requestAnimationFrame(function() {

                setTimeout(function() {

                    document.getElementById('bg-orange-topleft').style.transform     = 'translateX(0)';

                    document.getElementById('bg-orange-bottom').style.transform      = 'translate(0,0)';

                    document.getElementById('bg-darkorange-bottom').style.transform  = 'translate(0,0)';

                    if (heroPill) { heroPill.style.opacity = '1'; heroPill.style.transform = 'translateY(0)'; }

                    preTitle.style.opacity     = '1';

                    preTitle.style.letterSpacing = '0.1em';

                    titleText.style.opacity    = '1';

                    titleText.style.transform  = 'scale(1)';

                    titleText.style.filter     = 'blur(0px)';

                }, 50);

            });

            /* Les compteurs du hero (micro-stats + console) sont visibles

               dès le chargement — contrairement à ceux de la carte login

               qui restent à l'intérieur du portail fermé, ils ne doivent

               PAS attendre l'ouverture du portail pour s'animer. */

            startHeroWidgets();

            /* Glow cards */

            document.querySelectorAll('.glow-card').forEach(function(card) {

                card.addEventListener('mousemove', function(e) {

                    var r = card.getBoundingClientRect();

                    card.style.setProperty('--mouse-x', (e.clientX - r.left) + 'px');

                    card.style.setProperty('--mouse-y', (e.clientY - r.top) + 'px');

                });

            });

            /* Scroll reveal */

            var obs = new IntersectionObserver(function(entries) {

                var delay = 0;

                entries.forEach(function(entry) {

                    if (entry.isIntersecting) {

                        setTimeout(function() { entry.target.classList.add('active'); }, delay);

                        delay += 100;

                        obs.unobserve(entry.target);

                    }

                });

            }, { threshold: 0.1, rootMargin: '0px 0px -50px 0px' });

            document.querySelectorAll('.reveal').forEach(function(el) { obs.observe(el); });

            /* ─── PARCOURS : déclenche la séquence (polygones + ligne) à l'arrivée ─── */

            (function() {

                var psec = document.getElementById('process-section');

                var psteps = psec ? psec.querySelector('.process-steps') : null;

                if (!psteps) return;

                var reduced = false, lp = false;

                try { reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches; } catch (e) {}

                lp = document.documentElement.className.indexOf('low-power') !== -1;

                function measure() {

                    var links = psteps.querySelectorAll('.process-link');

                    for (var i = 0; i < links.length; i++) links[i].style.setProperty('--w', links[i].offsetWidth + 'px');

                }

                function run() {

                    if (!reduced && !lp) measure();

                    psec.classList.add('is-run');

                }

                if (reduced || lp || !('IntersectionObserver' in window)) { run(); return; }

                var pObs = new IntersectionObserver(function(entries) {

                    for (var i = 0; i < entries.length; i++) {

                        if (entries[i].isIntersecting) { run(); pObs.unobserve(entries[i].target); }

                    }

                }, { threshold: 0.3, rootMargin: '0px 0px -60px 0px' });

                pObs.observe(psteps);

            }());

            /* ─── NAV SCROLL-SPY — basé sur la position (fiable dans les deux sens) ─── */

            var navLinks = document.querySelectorAll('.nav-link-item');

            var spySections = ['landing-page','stats-section','features-section','process-section','banks-section','login-section']

                .map(function(id) { return document.getElementById(id); })

                .filter(Boolean);

            if (navLinks.length && spySections.length) {

                var spyTick = false, spyLast = '';

                function spySetActive(id) {

                    navLinks.forEach(function(link) {

                        link.classList.toggle('nav-active', link.getAttribute('data-nav') === id);

                    });

                }

                function spyUpdate() {

                    spyTick = false;

                    var top = window.pageYOffset || document.documentElement.scrollTop || 0;

                    var marker = top + window.innerHeight * 0.66;

                    var current = spySections[0].id;

                    for (var i = 0; i < spySections.length; i++) {

                        if (top + spySections[i].getBoundingClientRect().top - (function (e) { var p = e.previousElementSibling; return p && p.classList && p.classList.contains('hx-gap') ? p.offsetHeight : 0; })(spySections[i]) <= marker) {

                            current = spySections[i].id;

                        }

                    }

                    if (top < 96) current = spySections[0].id;

                    if (current !== spyLast) { spyLast = current; spySetActive(current); }

                }

                window.addEventListener('scroll',

                    function() { if (!spyTick) { spyTick = true; requestAnimationFrame(spyUpdate); } },

                    { passive: true }

                );

                window.addEventListener('resize',

                    function() { if (!spyTick) { spyTick = true; requestAnimationFrame(spyUpdate); } },

                    { passive: true }

                );

                spyUpdate();

            }

        });

        /* ─── PORTAL OPEN EFFECT ─── */

        var portalOpened = false;

        function openPortal() {

            if (portalOpened) return;

            portalOpened = true;

            /* Single source of truth for the portal state.
               · irisMode() watches this class and eases --portal-p 0→1 in its
                 own rAF (one setProperty per frame, loop stopped when settled).
               · When that rAF is not running (prefers-reduced-motion /
                 low-power) the CSS rule "html.bm-portal-open #login-section
                 { --portal-p: 1 }" takes over, so the card is always reachable. */

            document.documentElement.classList.add('bm-portal-open');

            var trigger = document.getElementById('portal-trigger-area');

            var wrapper = document.getElementById('login-card-wrapper');

            /* Fade the trigger, then hand the hole over to the card */

            trigger.style.transition = 'all 0.5s ease';

            trigger.style.opacity = '0';

            trigger.style.transform = 'scale(1.2)';

            setTimeout(function() {

                trigger.classList.add('hidden-trigger');

                /* The iris + well already fade out with --portal-p, so the old
                   full-screen flash slab (position:fixed, z-index 50 — it used
                   to veil the whole page AND the fixed top nav) is redundant and
                   has been dropped. */

                wrapper.classList.add('portal-open');

                wrapper.style.pointerEvents = 'auto';

                /* Run animations */

                runLoginAnimations();

            }, 500);

        }

        function openPortalDirect(e) {
            if (e) e.preventDefault();
            var s = document.getElementById('login-section');
            if (s) s.scrollIntoView({ behavior: 'smooth', block: 'end' });
            setTimeout(function() {
                document.documentElement.classList.add('bm-portal-open');
                if (typeof openPortal === 'function') { try { openPortal(); } catch (err) {} }
            }, 160);
        }

        /* ════════════════════════════════════════════════════

           TOAST NOTIFICATIONS — futuristic, auto-dismiss

           ════════════════════════════════════════════════════ */

        var TOAST_META = {

            success: { icon: 'fa-circle-check',        label: (window.ADM_I18N && window.ADM_I18N.toastSuccess) || 'Succès' },

            warning: { icon: 'fa-triangle-exclamation', label: (window.ADM_I18N && window.ADM_I18N.toastWarning) || 'Attention' },

            error:   { icon: 'fa-circle-xmark',         label: (window.ADM_I18N && window.ADM_I18N.toastError) || 'Erreur' },

            danger:  { icon: 'fa-shield-halved',        label: (window.ADM_I18N && window.ADM_I18N.toastDanger) || 'Alerte' }

        };

        function showToast(type, title, message, durationMs) {
            var container = document.getElementById('toastContainer');
            if (!container) return;
            durationMs = durationMs || 7000;
            var meta = TOAST_META[type] || TOAST_META.warning;
            var A = '<svg viewBox="0 0 24 24" aria-hidden="true">', Z = '</svg>';
            var ICON = {
                success: A + '<circle cx="12" cy="12" r="9"/><path d="M8 12.5l3 3 5-6"/>' + Z,
                warning: A + '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>' + Z,
                error: A + '<circle cx="12" cy="12" r="9"/><path d="M9 9l6 6M15 9l-6 6"/>' + Z,
                danger: A + '<path d="M12 3l8 3v6c0 4.4-3.2 7.6-8 9-4.8-1.4-8-4.6-8-9V6z"/><path d="M12 8v5M12 16v.4"/>' + Z
            };
            function safe(t) {
                return String(t == null ? '' : t).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
                    .replace(/&lt;(\/?)(br|b|strong|em|i)\s*\/?&gt;/gi, '<$1$2>');
            }
            var toast = document.createElement('div');
            toast.className = 'toast toast-' + type;
            toast.setAttribute('role', (type === 'error' || type === 'danger') ? 'alert' : 'status');
            toast.innerHTML =
                '<div class="toast-icon">' + (ICON[type] || ICON.warning) + '</div>' +
                '<div class="toast-body">' +
                    '<div class="toast-title">' + safe(title || meta.label) + '</div>' +
                    '<div class="toast-msg">' + safe(message) + '</div>' +
                '</div>' +
                '<button type="button" class="toast-close" aria-label="' + safe((window.ADM_I18N && window.ADM_I18N.close) || 'Fermer') + '">\u2715</button>' +
                '<div class="toast-progress-track"><div class="toast-progress-fill" style="animation:toastShrink ' + durationMs + 'ms linear forwards;"></div></div>';
            while (container.children.length >= 3) container.removeChild(container.firstChild);
            container.appendChild(toast);
            requestAnimationFrame(function () { requestAnimationFrame(function () { toast.classList.add('toast-show'); }); });
            var dismissed = false, remaining = durationMs, started = Date.now(), fill = toast.querySelector('.toast-progress-fill');
            function dismiss() {
                if (dismissed) return;
                dismissed = true;
                toast.classList.remove('toast-show');
                toast.classList.add('toast-hide');
                setTimeout(function () { if (toast.parentNode) toast.parentNode.removeChild(toast); }, 520);
            }
            var timer = setTimeout(dismiss, remaining);
            toast.addEventListener('mouseenter', function () { clearTimeout(timer); remaining -= Date.now() - started; if (fill) fill.style.animationPlayState = 'paused'; });
            toast.addEventListener('mouseleave', function () { started = Date.now(); timer = setTimeout(dismiss, Math.max(900, remaining)); if (fill) fill.style.animationPlayState = 'running'; });
            toast.querySelector('.toast-close').addEventListener('click', function () { clearTimeout(timer); dismiss(); });
        }
        /* ─── SERVER ALERT BRIDGE ─── */

        (function initServerAlert() {

            var data = document.getElementById('server-alert-data');

            if (!data || data.getAttribute('data-show') !== 'true') return;

            var type    = data.getAttribute('data-type') || 'warning';

            var title   = data.getAttribute('data-title') || '';

            var message = data.getAttribute('data-message') || '';

            if (!message) return;

            /* Toast only — no auto-scroll, no auto-open of the portal.

               The user stays exactly where they are; the message comes to them. */

            showToast(type, title, message, 8000);

        }());

        /* ═══ MODE PERFORMANCE — FULL / BALANCED / LOW (basse ressource) ═══ */

        (function() {

            function mq(q) { try { return window.matchMedia && window.matchMedia(q).matches; } catch (e) { return false; } }

            var reduced = mq('(prefers-reduced-motion: reduce)');

            var mem  = (typeof navigator.deviceMemory === 'number') ? navigator.deviceMemory : null;

            var cores = (typeof navigator.hardwareConcurrency === 'number') ? navigator.hardwareConcurrency : null;

            var conn = null, saveData = false, effType = '';

            try { conn = navigator.connection || navigator.mozConnection || navigator.webkitConnection; } catch (e) {}

            if (conn) { if (typeof conn.saveData === 'boolean') saveData = conn.saveData; effType = conn.effectiveType || ''; }

            var lowHard  = (mem !== null && mem < 4) || (cores !== null && cores < 4);

            var legacy = false, weakGpu = false;
            try { legacy = !(window.CSS && CSS.supports && CSS.supports('position', 'sticky') && CSS.supports('overflow', 'clip') && CSS.supports('width', 'clamp(1px,2px,3px)') && CSS.supports('translate', '0 0') && CSS.supports('aspect-ratio', '1/1') && CSS.supports('--a', '0') && ('IntersectionObserver' in window)); } catch (e) { legacy = true; }
            try {
                var cvx = document.createElement('canvas'), glx = cvx.getContext('webgl') || cvx.getContext('experimental-webgl');
                if (!glx) weakGpu = true;
                else { var dbg = (/firefox/i.test(navigator.userAgent) ? null : glx.getExtension('WEBGL_debug_renderer_info')), rnm = dbg ? String(glx.getParameter(dbg.UNMASKED_RENDERER_WEBGL)) : ''; if (/swiftshader|llvmpipe|softpipe|software|basic render/i.test(rnm)) weakGpu = true; }
            } catch (e) { weakGpu = true; }
            var ultra = false;
            try { ultra = !(window.CSS && CSS.supports && CSS.supports('display', 'grid') && CSS.supports('--a', '0')); } catch (e) { ultra = true; }
            if (ultra) { try { document.documentElement.classList.add('bm-login-only'); } catch (e) {} }
            var low = reduced || lowHard || saveData || effType === '2g' || effType === 'slow-2g' || legacy || weakGpu || ultra;

            var balanced = !low && ((mem !== null && mem <= 8) || (cores !== null && cores <= 6) || effType === '3g');

            var level = low ? 'low' : (balanced ? 'balanced' : 'full');

            window.__perf = { level: level, hidden: false };

            window.__perfBase = level;

            try { document.documentElement.classList.add('perf-' + level); } catch (e) {}

            if (low) {

                try { document.documentElement.classList.add('low-power'); } catch (e) {}

                if (window.__dotsSync) window.__dotsSync();

            }

            document.addEventListener('visibilitychange', function() {

                window.__perf.hidden = document.hidden;

                if (window.__dotsSync) window.__dotsSync();

            });

            if (!reduced && low) {
                var shown = false;
                try { shown = sessionStorage.getItem('perf-notice') === '1'; } catch (e) {}
                if (!shown) {
                    try { sessionStorage.setItem('perf-notice', '1'); } catch (e) {}
                    var lg = String(document.documentElement.lang || 'fr').slice(0, 2); if (lg !== 'ar' && lg !== 'en') lg = 'fr';
                    var TX = {
                        fr: { c: 'Votre navigateur est trop ancien pour l\u2019affichage complet : seule la connexion est proposée, pour que vous puissiez accéder à votre espace en toute sécurité.', t: 'Affichage allégé activé', a: 'Pour que tout reste fluide sur cet appareil, nous avons simplifié les animations. Tout le contenu reste disponible.', b: 'Votre navigateur est un peu ancien : nous avons simplifié les animations pour que tout reste fluide. Pensez à le mettre à jour pour profiter de l\u2019expérience complète.', x: 'Fermer' },
                        en: { c: 'Your browser is too old for the full display: only the sign-in is offered so you can still reach your space securely.', t: 'Light display enabled', a: 'To keep everything smooth on this device, we simplified the animations. All content remains available.', b: 'Your browser is a little outdated: we simplified the animations to keep things smooth. Consider updating it for the full experience.', x: 'Close' },
                        ar: { c: 'متصفحك قديم جدًا للعرض الكامل: تم عرض تسجيل الدخول فقط لتتمكن من الوصول إلى فضائك بأمان.', t: 'تم تفعيل العرض الخفيف', a: 'للحفاظ على سلاسة التصفح على هذا الجهاز، قمنا بتبسيط الحركات. يبقى كل المحتوى متاحًا.', b: 'متصفحك قديم بعض الشيء: قمنا بتبسيط الحركات للحفاظ على السلاسة. يُنصح بتحديثه للاستمتاع بالتجربة الكاملة.', x: 'إغلاق' }
                    }[lg];
                    var nt = document.createElement('div');
                    nt.className = 'bm-lite-note'; nt.setAttribute('role', 'status'); nt.setAttribute('aria-live', 'polite');
                    if (lg === 'ar') nt.setAttribute('dir', 'rtl');
                    nt.innerHTML = '<span class="bm-ln-ico"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M13 2 4.5 13.5H11L10 22l8.5-11.5H12L13 2z"/></svg></span><span class="bm-ln-tx"><b></b><span></span></span><button type="button" class="bm-ln-x">\u2715</button>';
                    nt.querySelector('b').textContent = TX.t;
                    nt.querySelector('.bm-ln-tx > span').textContent = ultra ? TX.c : (legacy ? TX.b : TX.a);
                    nt.querySelector('.bm-ln-x').setAttribute('aria-label', TX.x);
                    var bye = function () { nt.classList.remove('on'); setTimeout(function () { if (nt.parentNode) nt.parentNode.removeChild(nt); }, 600); };
                    nt.querySelector('.bm-ln-x').addEventListener('click', bye);
                    document.body.appendChild(nt);
                    setTimeout(function () { nt.classList.add('on'); }, 1200);
                    setTimeout(bye, 13000);
                }
            }

        }());

        /* ═══ OUTILS DE TEST — isoler chaque effet pour mesurer son coût CPU ═══ */

        window.__fx = { starfield: true, aurora: true, orbs: true, beams: true, cursor: true, grid: true, bg: true, dots: true, smil: true, noise: true, scan: true };

        window.__netVisible = false;

        (function() {

            var svg = document.querySelector('.net-svg');

            if (!svg) return;

            var dots = svg.querySelectorAll('.net-pulse');

            if (!dots.length) return;

            var paths = [], lens = [], delays = [], RUN = 2800;

            for (var i = 0; i < dots.length; i++) {

                var p = svg.querySelector('#' + dots[i].getAttribute('data-path'));

                paths.push(p);

                lens.push(p ? p.getTotalLength() : 0);

                delays.push((parseFloat(dots[i].getAttribute('data-delay')) || 0) * 1000);
                dots[i].__b = dots[i].querySelector('.pk-b'); dots[i].__g = dots[i].querySelector('.pk-g'); dots[i].__t = dots[i].getAttribute('data-tint') || 'b';

                if (p && lens[i]) {

                    var s0 = p.getPointAtLength(0);

                    dots[i].setAttribute('transform', 'translate(' + s0.x.toFixed(2) + ' ' + s0.y.toFixed(2) + ')');

                }

            }

            var raf = 0, running = false, t0 = 0;

            function draw(now) {

                if (!running) return;

                if (!t0) t0 = now;

                var t = now - t0;

                for (var i = 0; i < dots.length; i++) {

                    if (!paths[i] || !lens[i]) continue;

                    var ph = (((t - delays[i]) % RUN) + RUN) % RUN / RUN;

                    var pt = paths[i].getPointAtLength(ph * lens[i]);

                    dots[i].setAttribute('transform', 'translate(' + pt.x.toFixed(2) + ' ' + pt.y.toFixed(2) + ')');
                    if (dots[i].__b && dots[i].__t === 'b') { var u = ph < 0.5 ? 1 : (ph > 0.72 ? 0 : (0.72 - ph) / 0.22); dots[i].__b.setAttribute('opacity', u.toFixed(2)); dots[i].__g.setAttribute('opacity', (1 - u).toFixed(2)); }

                }

                raf = requestAnimationFrame(draw);

            }

            function start() { if (!running) { running = true; t0 = 0; raf = requestAnimationFrame(draw); } }

            function stop() { if (running) { running = false; if (raf) cancelAnimationFrame(raf); raf = 0; } }

            window.__dotsSync = function() {

                var lp = document.documentElement.className.indexOf('low-power') !== -1;

                var on = !document.hidden && !lp && !(window.__fx && window.__fx.dots === false) && !!window.__netVisible;

                if (on) start(); else stop();

            };

            if ('IntersectionObserver' in window) {

                try {

                    new IntersectionObserver(function(entries) {

                        for (var k = 0; k < entries.length; k++) window.__netVisible = entries[k].isIntersecting;

                        window.__dotsSync();

                    }, { rootMargin: '150px 0px 150px 0px' }).observe(svg);

                } catch (e) {}

            }

            window.__dotsSync();

        }());

        window.__fxT = function(name, on) {

            if (!window.__fx || window.__fx[name] === undefined) return false;

            window.__fx[name] = !!on;

            var i, e, ids;

            function vis(sel, show) {

                var els = document.querySelectorAll(sel);

                for (var k = 0; k < els.length; k++) els[k].style.display = show ? '' : 'none';

            }

            switch (name) {

                case 'starfield': e = document.getElementById('starfield-canvas'); if (e) e.style.display = on ? '' : 'none'; break;

                case 'aurora': vis('.aurora-blob', on); break;

                case 'orbs': ids = ['orb1','orb2','orb3']; for (i = 0; i < ids.length; i++) { e = document.getElementById(ids[i]); if (e) e.style.display = on ? '' : 'none'; } break;

                case 'beams': vis('.beam-glow, .beam-smoke, #noodle-beams', on); break;

                case 'dots': window.__dotsSync(); break;

                case 'smil': window.__fx.dots = !!on; window.__dotsSync(); break;

                case 'noise': e = document.getElementById('noise-overlay'); if (e) e.style.display = on ? '' : 'none'; break;

                case 'scan': e = document.getElementById('scanlines'); if (e) e.style.display = on ? '' : 'none'; break;

                case 'cursor': e = document.getElementById('cursor-glow'); if (e) e.style.display = on ? '' : 'none'; break;

                case 'grid': vis('.grid-floor', on); break;

                case 'bg': ids = ['bg-orange-bottom','bg-darkorange-bottom','bg-orange-topleft']; for (i = 0; i < ids.length; i++) { e = document.getElementById(ids[i]); if (e) e.style.display = on ? '' : 'none'; } break;

            }

            if (document.documentElement && document.documentElement.className.indexOf('low-power') !== -1) window.__perf.level = 'low';

            return window.__fx;

        };

        /* ─── LOGIN ANIMATIONS (run after portal opens) ─── */

        function runLoginAnimations() {

            animateCounters();

            animateBars();

            animateFtBars();

            animateRing();

            initParallaxTilt();

            initCapsLock();

            /* BUG CORRIGÉ : le sparkline utilise canvas.parentElement.getBoundingClientRect()

               pour dimensionner le canvas. Si on l'appelle ici, en synchrone, la carte est

               ENCORE à son état pré-transition (transform: scale(0.3) rotateY(90deg) — voir

               #login-card-wrapper), donc la mesure récupérée est minuscule/déformée et le

               graphique se dessine cassé ou invisible. On attend la fin de la transition CSS

               du wrapper (1.2s, voir la règle "transition: all 1.2s ...") avant de dessiner. */

            setTimeout(drawSparkline, 1300);

        }

        /* Redessine le sparkline si la fenêtre est redimensionnée après ouverture du

           portail — évite un graphique figé/déformé après un resize (utile sur les

           petits écrans desktop évoqués précédemment). Debounced à 200ms. */

        var sparkResizeTimer;

        window.addEventListener('resize', function() {

            clearTimeout(sparkResizeTimer);

            sparkResizeTimer = setTimeout(function() {

                drawSparkline();

            }, 200);

        });

        /* If user scrolls directly to login (no portal click), auto-open after delay */

        var loginSection = document.getElementById('login-section');

        var autoObs = new IntersectionObserver(function(entries) {

            entries.forEach(function(entry) {

                if (entry.isIntersecting && !portalOpened) {

                    setTimeout(openPortal, 800);

                    autoObs.disconnect();

                }

            });

        }, { threshold: 0.3 });

        if (loginSection) autoObs.observe(loginSection);

        /* ─── SPARKLINE ─── */

        function drawSparkline() {
            var canvas = document.getElementById('sparkCanvas');
            if (!canvas) return;
            var raw = canvas.getAttribute('data-values') || '[0,0,0,0,0,0,0]', values;
            try { values = JSON.parse(raw); } catch (e) { values = [0,0,0,0,0,0,0]; }
            if (!values || !values.length) values = [0,0,0,0,0,0,0];
            if (values.length === 1) values = [values[0], values[0]];
            var wrap = canvas.parentElement, cs = window.getComputedStyle(wrap);
            var W = wrap.clientWidth - (parseFloat(cs.paddingLeft) || 0) - (parseFloat(cs.paddingRight) || 0);
            var H = wrap.clientHeight - (parseFloat(cs.paddingTop) || 0) - (parseFloat(cs.paddingBottom) || 0);
            if (W < 20 || H < 20) return;
            var dpr = Math.min(window.devicePixelRatio || 1, 2), ctx = canvas.getContext('2d');
            canvas.width = Math.round(W * dpr); canvas.height = Math.round(H * dpr);
            canvas.style.width = W + 'px'; canvas.style.height = H + 'px';
            ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
            ctx.clearRect(0, 0, W, H);
            var n = values.length, max = Math.max.apply(null, values); if (!(max > 0)) max = 1;
            var PT = 28, PB = 24, PS = 24, GH = H - PT - PB, step = (W - PS * 2) / (n - 1), i, g;
            var pts = values.map(function (v, k) { return { x: PS + k * step, y: PT + GH - (v / max) * GH }; });
            ctx.lineWidth = 1; ctx.strokeStyle = 'rgba(255,255,255,0.06)';
            for (g = 0; g < 4; g++) { var gy = Math.round(PT + GH * g / 3) + 0.5; ctx.beginPath(); ctx.moveTo(PS, gy); ctx.lineTo(W - PS, gy); ctx.stroke(); }
            ctx.setLineDash([2, 5]); ctx.strokeStyle = BAC('rgba(225,205,94,0.14)');
            pts.forEach(function (p) { ctx.beginPath(); ctx.moveTo(p.x, p.y); ctx.lineTo(p.x, PT + GH); ctx.stroke(); });
            ctx.setLineDash([]);
            function trace() {
                ctx.moveTo(pts[0].x, pts[0].y);
                for (var k = 1; k < pts.length; k++) {
                    var xc = (pts[k - 1].x + pts[k].x) / 2;
                    ctx.bezierCurveTo(xc, pts[k - 1].y, xc, pts[k].y, pts[k].x, pts[k].y);
                }
            }
            var fill = ctx.createLinearGradient(0, PT, 0, PT + GH);
            fill.addColorStop(0, BAC('rgba(225,205,94,0.42)')); fill.addColorStop(1, BAC('rgba(225,205,94,0)'));
            ctx.beginPath(); trace(); ctx.lineTo(pts[n - 1].x, PT + GH); ctx.lineTo(pts[0].x, PT + GH); ctx.closePath(); ctx.fillStyle = fill; ctx.fill();
            var stroke = ctx.createLinearGradient(PS, 0, W - PS, 0);
            stroke.addColorStop(0, BAC('rgba(120,190,255,0.95)')); stroke.addColorStop(1, BAC('rgba(243,220,134,1)'));
            ctx.beginPath(); trace(); ctx.strokeStyle = stroke; ctx.lineWidth = 2.4; ctx.lineJoin = 'round'; ctx.lineCap = 'round';
            ctx.shadowColor = BAC('rgba(225,205,94,0.55)'); ctx.shadowBlur = 12; ctx.stroke(); ctx.shadowBlur = 0; ctx.shadowColor = 'transparent';
            var labels = ((window.ADM_I18N && window.ADM_I18N.sparkDays) || 'J-6,J-5,J-4,J-3,J-2,J-1,Auj').split(',');
            var font = (ADM_LANG === 'ar' ? '10px Tahoma, "Segoe UI", sans-serif' : '10px Rajdhani, sans-serif');
            ctx.textAlign = 'center';
            pts.forEach(function (p, k) {
                var last = k === n - 1;
                if (last) { ctx.beginPath(); ctx.arc(p.x, p.y, 9, 0, Math.PI * 2); ctx.fillStyle = BAC('rgba(225,205,94,0.18)'); ctx.fill(); }
                ctx.beginPath(); ctx.arc(p.x, p.y, 4.6, 0, Math.PI * 2); ctx.fillStyle = BAC('#071326'); ctx.fill();
                ctx.lineWidth = 2; ctx.strokeStyle = last ? BAC('#f3dc86') : BAC('rgba(225,205,94,0.8)'); ctx.stroke();
                ctx.beginPath(); ctx.arc(p.x, p.y, 1.8, 0, Math.PI * 2); ctx.fillStyle = last ? BAC('#fff3b0') : BAC('rgba(225,205,94,0.9)'); ctx.fill();
                ctx.font = font;
                if (values[k] > 0) { ctx.fillStyle = last ? BAC('#f3dc86') : 'rgba(255,255,255,0.6)'; ctx.fillText(fmtN(values[k]), p.x, Math.max(12, p.y - 13)); }
                ctx.fillStyle = 'rgba(255,255,255,0.32)'; ctx.fillText(labels[k] || '', p.x, H - 5);
            });
            if (!canvas.__bmRo && window.ResizeObserver) {
                canvas.__bmRo = new ResizeObserver(function () {
                    if (canvas.__bmRaf) return;
                    canvas.__bmRaf = requestAnimationFrame(function () { canvas.__bmRaf = 0; drawSparkline(); });
                });
                canvas.__bmRo.observe(wrap);
            }
        }
        /* ─── V5 Navy/Gold : démarrage robuste des widgets héro/console ───
           Remplace l'ancien setTimeout(1900) : on initialise DÈS le chargement,
           avec un garde anti double-exécution (data-widgets) et un garde
           anti re-comptage (data-counted dans animateOne). Le sparkline est
           dessiné immédiatement car il vit désormais dans la console visible. */

        function startHeroWidgets() {

            var hero = document.querySelector('.hero-row');

            if (!hero) return;

            if (hero.getAttribute('data-widgets') === 'on') return;

            hero.setAttribute('data-widgets', 'on');

            var kick = function() {

                animateCounters(hero);

                animateBars();

                animateFtBars();

                animateRing();

                drawSparkline();

            };

            var heroWatch = new IntersectionObserver(function(entries) {

                entries.forEach(function(entry) {

                    if (entry.isIntersecting) {

                        heroWatch.disconnect();

                        setTimeout(kick, 120);

                    }

                });

            }, { threshold: 0.05 });

            if ('IntersectionObserver' in window) {

                heroWatch.observe(hero);

            }

            setTimeout(kick, 1300);

        }
        /* ─── RING ANIMATION ─── */

        function animateRing() {

            var circle = document.getElementById('ringFill');

            var pctEl  = document.getElementById('ringPct');

            if (!circle || !pctEl) return;

            var target = parseFloat(circle.getAttribute('data-pct')) || 0;

            var C = 113.1; var duration = 1600; var start = null;

            circle.style.strokeDasharray  = C;

            circle.style.strokeDashoffset = C;

            function step(ts) {

                if (!start) start = ts;

                var elapsed  = ts - start;

                var progress = Math.min(elapsed/duration, 1);

                var ease = 1 - Math.pow(1-progress, 3);

                var current = target * ease;

                circle.style.strokeDashoffset = (C - C * current/100).toFixed(2);

                pctEl.textContent = Math.round(current) + '%';

                if (progress < 1) requestAnimationFrame(step);

                else { circle.style.strokeDashoffset = (C - C * target/100).toFixed(2); pctEl.textContent = target.toFixed(1) + '%'; }

            }

            setTimeout(function() { requestAnimationFrame(step); }, 300);

        }

        /* ─── COUNT-UP ─── */

        function animateCounters(root) {

            var els = (root || document).querySelectorAll('.count-up');

            var DURATION = 2000;

            function animateOne(el) {

                if (el.getAttribute('data-counted') === '1') return;

                el.setAttribute('data-counted', '1');

                var target = parseInt(el.getAttribute('data-target'), 10);

                if (isNaN(target) || target <= 0) { el.textContent = '0'; return; }

                var startTime = null;

                function step(ts) {

                    if (!startTime) startTime = ts;

                    var elapsed  = ts - startTime;

                    var progress = Math.min(elapsed/DURATION, 1);

                    var ease = 1 - Math.pow(1-progress, 5);

                    el.textContent = fmtN(Math.round(target * ease));

                    if (progress < 1) requestAnimationFrame(step);

                    else el.textContent = fmtN(target);

                }

                requestAnimationFrame(step);

            }

            els.forEach(function(el, i) { setTimeout(function() { animateOne(el); }, i * 80); });

        }

        /* ─── BAR FILLS ─── */

        function animateBars() {

            var bars = document.querySelectorAll('.stat-card .bar-fill');

            bars.forEach(function(bar) {

                var pct = Math.min(100, Math.max(0, parseFloat(bar.getAttribute('data-pct')) || 0));

                setTimeout(function() { bar.style.width = pct + '%'; }, 600);

            });

        }

        /* ─── FILE TYPE BARS ─── */

        function animateFtBars() {

            var bars = document.querySelectorAll('.ft-bar.count-bar');

            bars.forEach(function(bar, i) {

                var pct = Math.min(100, Math.max(0, parseFloat(bar.getAttribute('data-pct')) || 0));

                setTimeout(function() { bar.style.width = pct + '%'; }, 800);

                var pctEl = document.getElementById('ftpct_' + i);

                if (pctEl) {

                    var start2 = null, dur = 1400;

                    setTimeout(function() {

                        requestAnimationFrame(function step(ts) {

                            if (!start2) start2 = ts;

                            var p = Math.min((ts-start2)/dur, 1);

                            var e = 1 - Math.pow(1-p, 3);

                            pctEl.textContent = Math.round(pct * e) + '%';

                            if (p < 1) requestAnimationFrame(step);

                            else pctEl.textContent = pct + '%';

                        });

                    }, 800);

                }

            });

        }

        /* ─── PARALLAX + TILT ─── */

        function initParallaxTilt() {

            var card = document.getElementById('loginCard');

            var o1   = document.getElementById('orb1');

            var o2   = document.getElementById('orb2');

            var o3   = document.getElementById('orb3');

            if (!card) return;

            var isFocused = false;

            var tiltReady = false;

            function enableTilt() { if (tiltReady) return; card.style.animation = 'none'; tiltReady = true; }

            setTimeout(enableTilt, 1050);

            function resetCard() {

                var sc = isFocused ? 1.020 : 1;

                card.style.transform = 'perspective(1100px) rotateY(0deg) rotateX(0deg) scale(' + sc + ')';

            }

            document.addEventListener('mousemove', function(e) {

                var dx = (e.clientX - window.innerWidth/2) / (window.innerWidth/2);

                var dy = (e.clientY - window.innerHeight/2) / (window.innerHeight/2);

                if (o1) o1.style.transform = 'translate(' + (dx*28) + 'px,' + (dy*22) + 'px)';

                if (o2) o2.style.transform = 'translate(' + (dx*-22) + 'px,' + (dy*-28) + 'px)';

                if (o3) o3.style.transform = 'translate(' + (dx*16) + 'px,' + (dy*-16) + 'px)';

            });

            card.addEventListener('mousemove', function(e) {

                if (!tiltReady) return;

                var r  = card.getBoundingClientRect();

                var cx = r.left + r.width/2; var cy = r.top + r.height/2;

                var tx = Math.max(-1.5, Math.min(1.5, (e.clientX-cx)/(r.width/2)));

                var ty = Math.max(-1.5, Math.min(1.5, (e.clientY-cy)/(r.height/2)));

                var sc = isFocused ? 1.020 : 1;

                card.style.transform = 'perspective(1100px) rotateY(' + (tx*10) + 'deg) rotateX(' + (-ty*8) + 'deg) scale(' + sc + ')';

            });

            card.addEventListener('mouseleave', resetCard);

            document.querySelectorAll('.my-input').forEach(function(inp) {

                inp.addEventListener('focus', function() { isFocused = true;  resetCard(); });

                inp.addEventListener('blur',  function() { isFocused = false; resetCard(); });

            });

        }

        /* ─── CAPS LOCK ─── */

        function initCapsLock() {

            var pairs = [['username','textu',true],['password','text',false],['j_captcha','textc',true]];

            pairs.forEach(function(pair) {

                var el   = document.getElementById(pair[0]);

                var warn = document.getElementById(pair[1]);

                if (!el || !warn) return;

                function update(e) {

                    var caps = e.getModifierState && e.getModifierState('CapsLock');

                    warn.style.display = caps ? 'flex' : 'none';

                    el.classList.toggle('caps-on', !!caps);

                }

                el.addEventListener('keyup', update);

                el.addEventListener('keydown', update);

            });

        }

        /* ─── LAZY COUNT-UP (banks section — triggers on scroll into view) ─── */

        (function initLazyCounters() {

            var lazyEls = document.querySelectorAll('.count-up-lazy');

            if (!lazyEls.length) return;

            var lazyObs = new IntersectionObserver(function(entries) {

                entries.forEach(function(entry) {

                    if (!entry.isIntersecting) return;

                    var el = entry.target;

                    var target = parseInt(el.getAttribute('data-target'), 10);

                    if (isNaN(target) || target <= 0) { el.textContent = '0'; return; }

                    var startTime = null;

                    var DURATION = 2200;

                    requestAnimationFrame(function step(ts) {

                        if (!startTime) startTime = ts;

                        var p = Math.min((ts - startTime) / DURATION, 1);

                        var ease = 1 - Math.pow(1 - p, 5);

                        el.textContent = fmtN(Math.round(target * ease));

                        if (p < 1) requestAnimationFrame(step);

                        else el.textContent = fmtN(target);

                    });

                    lazyObs.unobserve(el);

                });

            }, { threshold: 0.4 });

            lazyEls.forEach(function(el) { lazyObs.observe(el); });

        }());

        /* ─── BODY PADDING for fixed ticker ─── */

        (function fixTickerPadding() {

            var ticker = document.querySelector('.av-ticker');

            if (ticker) {

                document.body.style.paddingBottom = '44px';

            }

        }());

        /* ─── TICKER: ensure seamless scroll width ─── */

        (function fixTickerScroll() {

            var track = document.querySelector('.av-ticker-track');

            if (!track) return;

            /* Remove the padding-left offset — it breaks seamless 50% loop */

            track.style.paddingLeft = '0';

            /* Each inner must be identical width; pause on hover whole ticker */

            var ticker = document.querySelector('.av-ticker');

            if (ticker) {

                ticker.addEventListener('mouseenter', function() {

                    track.style.animationPlayState = 'paused';

                });

                ticker.addEventListener('mouseleave', function() {

                    track.style.animationPlayState = 'running';

                });

            }

        }());

        /* ─── GLOBAL HELPERS ─── */

        /* ─── SUPPORT POPOVER ─── */

        function toggleSupportPopover(e) {

            if (e) e.stopPropagation();

            var popover = document.getElementById('supportPopover');

            var backdrop = document.getElementById('supportBackdrop');

            if (!popover || !backdrop) return;

            if (popover.classList.contains('open')) { closeSupportPopover(); return; }

            popover.classList.add('open');

            backdrop.classList.add('open');

        }

        function closeSupportPopover() {

            var popover = document.getElementById('supportPopover');

            var backdrop = document.getElementById('supportBackdrop');

            if (popover) popover.classList.remove('open');

            if (backdrop) backdrop.classList.remove('open');

        }

        document.addEventListener('keydown', function(e) {

            if (e.key === 'Escape') closeSupportPopover();

        });

        /* Enter/Space activates the status node like a real button (a11y) */

        document.addEventListener('DOMContentLoaded', function() {

            var trigger = document.getElementById('statusNodeTrigger');

            if (trigger) {

                trigger.addEventListener('keydown', function(e) {

                    if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); toggleSupportPopover(e); }

                });

            }

        });

        function togglePwd() {

            var inp  = document.getElementById('password');

            var icon = document.getElementById('passEye');

            if (!inp || !icon) return;

            if (inp.type === 'password') { inp.type = 'text'; icon.className = 'fa fa-eye-slash'; }

            else { inp.type = 'password'; icon.className = 'fa fa-eye'; }

        }

        function showBar() {

            try { PF('statusDialog').show(); } catch(e) { console.warn('statusDialog introuvable', e); }

        }

        /* ════════════════════════════════════════════════════

           COUCHE D'AMPLIFICATION — 100% additive, chaque bloc est

           protégé (if (!el) return / try-catch) et ne modifie rien

           d'existant. Pour désactiver un effet, commentez son IIFE.

           ════════════════════════════════════════════════════ */

        document.addEventListener('DOMContentLoaded', function() {

            /* ── CHAMP D'ÉTOILES ── */

            (function() {

                var pl = window.__perf || { level: 'full', hidden: false };

                if (pl.level === 'low') return;

                if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;

                var cv = document.createElement('canvas');

                cv.id = 'starfield-canvas';

                document.body.insertBefore(cv, document.body.firstChild);

                var ctx = cv.getContext('2d');

                var N = pl.level === 'balanced' ? 70 : 130;

                var dprMax = pl.level === 'balanced' ? 1.5 : 2;

                var step = pl.level === 'balanced' ? 2 : 1, tick = 0;

                var stars = [], lastT = 0, ema = 0, throttled = false, hot = 0;

                var lpState = document.documentElement && document.documentElement.className.indexOf('low-power') !== -1;

                function resize() {

                    var dpr = Math.min(Math.max(window.devicePixelRatio || 1, 1), dprMax);

                    cv.width = Math.round(window.innerWidth * dpr);

                    cv.height = Math.round(window.innerHeight * dpr);

                    cv.style.width = window.innerWidth + 'px';

                    cv.style.height = window.innerHeight + 'px';

                }

                for (var i = 0; i < N; i++) {

                    stars.push({

                        x: Math.random(), y: Math.random(),

                        r: Math.random() * 1.4 + 0.3,

                        s: Math.random() * 0.00006 + 0.000015,

                        tw: Math.random() * Math.PI * 2,

                        gold: Math.random() < 0.3

                    });

                }

                function frame(t) {

                    var lpNow = document.documentElement && document.documentElement.className.indexOf('low-power') !== -1;

                    if (lpNow !== lpState) {

                        lpState = lpNow;

                        window.__perf.level = lpNow ? 'low' : (window.__perfBase || window.__perf.level);

                        if (window.__dotsSync) window.__dotsSync();

                    }

                    if (lpNow || (window.__fx && !window.__fx.starfield)) {

                        requestAnimationFrame(frame);

                        return;

                    }

                    if (lastT) {

                        var dt = Math.min(t - lastT, 250);

                        if (!pl.hidden) {

                            ema = ema ? ema * 0.92 + dt * 0.08 : dt;

                            if (!throttled && ema > 34) { throttled = true; step = 2; dprMax = 1; resize(); hot = 0; }

                            if (throttled) {

                                if (ema < 14) { hot++; if (hot > 60) { throttled = false; step = pl.level === 'balanced' ? 2 : 1; dprMax = pl.level === 'balanced' ? 1.5 : 2; resize(); hot = 0; } }

                                else { hot = 0; }

                            }

                        }

                    }

                    lastT = t;

                    tick++;

                    if (tick % step === 0 && !pl.hidden) {

                        ctx.clearRect(0, 0, cv.width, cv.height);

                        for (var i = 0; i < stars.length; i++) {

                            var st = stars[i];

                            st.y += st.s; if (st.y > 1) st.y = 0;

                            var a = 0.25 + 0.55 * Math.abs(Math.sin(t * 0.001 + st.tw));

                            ctx.beginPath();

                            ctx.arc(st.x * cv.width, st.y * cv.height, st.r, 0, Math.PI * 2);

                            ctx.fillStyle = st.gold ? BAC('rgba(225,205,94,') + a + ')' : 'rgba(255,255,255,' + (a * 0.8) + ')';

                            ctx.fill();

                        }

                    }

                    requestAnimationFrame(frame);

                }

                resize(); window.addEventListener('resize', resize);

                requestAnimationFrame(frame);

            }());

            /* ── HALOS AURORA ── */

            ['aurora-a','aurora-b','aurora-c'].forEach(function(cls) {

                var d = document.createElement('div');

                d.className = 'aurora-blob ' + cls;

                document.body.appendChild(d);

            });

            /* ── PARALLAX — profondeur au scroll (halos aurora + coins + canvas) ── */

            (function() {

                if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;

                var items = [];

                var blobs = document.querySelectorAll('.aurora-blob');

                var blobsF = [0.14, 0.19, 0.24];

                for (var i = 0; i < blobs.length; i++) items.push({ el: blobs[i], f: blobsF[i] });

                var ids = ['bg-orange-bottom', 'bg-darkorange-bottom', 'bg-orange-topleft'];

                var fac = [0.10, 0.08, 0.06];

                for (var j = 0; j < ids.length; j++) {

                    var e = document.getElementById(ids[j]);

                    if (e) items.push({ el: e, f: fac[j] });

                }

                if (!items.length) return;

                var ticking = false;

                function upd() {

                    var y = window.pageYOffset || document.documentElement.scrollTop || 0;

                    for (var k = 0; k < items.length; k++) {

                        items[k].el.style.translate = '0 ' + Math.round(y * items[k].f) + 'px';

                    }

                    ticking = false;

                }

                window.addEventListener('scroll', function() {

                    if (!ticking) { ticking = true; requestAnimationFrame(upd); }

                }, { passive: true });

                upd();

            }());

            /* ── HALO SUIVANT LE CURSEUR ── */

            (function() {

                var pl = window.__perf || { level: 'full', hidden: false };

                if (pl.level === 'low') return;

                if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;

                var g = document.createElement('div');

                g.id = 'cursor-glow';

                g.style.willChange = 'transform';

                document.body.appendChild(g);

                var tx = -500, ty = -500, cx = -500, cy = -500, shown = false, running = false;

                document.addEventListener('mousemove', function(e) {

                    tx = e.clientX; ty = e.clientY;

                    if (!shown) { g.style.opacity = '1'; shown = true; }

                    if (!running && !pl.hidden) { running = true; requestAnimationFrame(follow); }

                });

                document.addEventListener('mouseleave', function() { g.style.opacity = '0'; shown = false; });

                function follow() {

                    running = false;

                    if (pl.hidden) return;

                    cx += (tx - cx) * 0.08; cy += (ty - cy) * 0.08;

                    g.style.transform = 'translate(-50%,-50%) translate3d(' + cx + 'px,' + cy + 'px,0)';

                    if (Math.abs(cx - tx) > 0.5 || Math.abs(cy - ty) > 0.5) { running = true; requestAnimationFrame(follow); }

                }

            }());

            /* ── BARRE DE PROGRESSION DE SCROLL ── */

            (function() {

                var bar = document.createElement('div');

                bar.id = 'scroll-progress';

                document.body.appendChild(bar);

                function upd() {

                    var h = document.documentElement;

                    var max = h.scrollHeight - h.clientHeight;

                    bar.style.width = (max > 0 ? (h.scrollTop / max) * 100 : 0) + '%'; if (window.__bmTrace) window.__bmTrace(h.scrollTop + h.clientHeight * 0.55);

                }

                window.addEventListener('scroll', upd, { passive: true });

                upd();

            }());

            /* ── SOL EN PERSPECTIVE dans la section login ── */

            (function() {

                var sec = document.getElementById('login-section');

                if (!sec) return;

                var f = document.createElement('div');

                f.className = 'grid-floor';

                sec.insertBefore(f, sec.firstChild);

            }());

            /* ── ANNEAU HOLO + SCANLINE sur la carte login ── */

            (function() {

                var card = document.getElementById('loginCard');

                if (!card) return;

                if (getComputedStyle(card).position === 'static') card.style.position = 'relative';

                var beam = document.createElement('div');

                beam.className = 'holo-beam';

                card.insertBefore(beam, card.firstChild);

                var scan = document.createElement('div');

                scan.className = 'card-scan';

                card.appendChild(scan);

            }());

            /* ── BOUTONS PORTAIL MAGNÉTIQUES — additif, ne touche pas

                 au ring-spin/ripple existants, ajoute juste un léger

                 suivi du curseur qui s'annule en douceur au départ ── */

            document.querySelectorAll('.portal-btn').forEach(function(btn) {

                var strength = 18;

                btn.addEventListener('mousemove', function(e) {

                    var r = btn.getBoundingClientRect();

                    var dx = e.clientX - (r.left + r.width / 2);

                    var dy = e.clientY - (r.top + r.height / 2);

                    btn.style.transform = 'translate(' + (dx / r.width * strength) + 'px,' + (dy / r.height * strength) + 'px)';

                });

                btn.addEventListener('mouseleave', function() {

                    btn.style.transition = 'transform 0.5s cubic-bezier(0.16,1,0.3,1)';

                    btn.style.transform = 'translate(0,0)';

                    setTimeout(function() { btn.style.transition = ''; }, 500);

                });

            });

            /* ── CHIPS FLOTTANTS DÉPLAÇABLES — drag en transform pur, aucun saut possible ── */

            document.querySelectorAll('.console-chip').forEach(function(chip) {

                var dragging = false, sx = 0, sy = 0, sr = null;

                chip.addEventListener('pointerdown', function(e) {

                    if (e.pointerType === 'mouse' && e.button !== 0) return;

                    if (dragging) return;

                    dragging = true;

                    sx = e.clientX;

                    sy = e.clientY;

                    sr = chip.getBoundingClientRect();

                    chip.style.transition = 'none';

                    chip.style.cursor = 'grabbing';

                    chip.style.zIndex = '30';

                    if (chip.setPointerCapture) { try { chip.setPointerCapture(e.pointerId); } catch (err) {} }

                    e.preventDefault();

                });

                chip.addEventListener('pointermove', function(e) {

                    if (!dragging || !sr) return;

                    var wrap = chip.closest('.stats-console-wrap');

                    var wr = wrap ? wrap.getBoundingClientRect()
                               : { left: 0, top: 0, right: window.innerWidth, bottom: window.innerHeight };

                    var bw = chip.offsetWidth, bh = chip.offsetHeight;

                    var tx = sr.left + (e.clientX - sx);

                    var ty = sr.top + (e.clientY - sy);

                    tx = Math.max(wr.left + 10, Math.min(wr.right - bw - 10, tx));

                    ty = Math.max(wr.top + 10, Math.min(wr.bottom - bh - 10, ty));

                    /* --drag-x / --drag-y (et non style.transform) : voir le commentaire
                       équivalent dans initFloatingIslands — le trou des stats compose
                       ces deux variables en tête de son transform. */
                    chip.style.setProperty('--drag-x', (tx - sr.left) + 'px');

                    chip.style.setProperty('--drag-y', (ty - sr.top) + 'px');

                });

                function stopDrag() {

                    if (!dragging) return;

                    dragging = false;

                    sr = null;

                    chip.style.cursor = 'grab';

                    chip.style.zIndex = '';

                }

                chip.addEventListener('pointerup', stopDrag);

                chip.addEventListener('pointercancel', stopDrag);

                chip.addEventListener('lostpointercapture', stopDrag);

            });

            /* ── BANQUES : chute d'arrivée quand la grille entre à l'écran ── */

            (function() {

                var grid = document.querySelector('.banks-grid');

                if (!grid || typeof IntersectionObserver === 'undefined') return;

                var io = new IntersectionObserver(function(entries) {

                    entries.forEach(function(en) {

                        if (en.isIntersecting && !grid.classList.contains('banks-in')) {

                            grid.classList.add('banks-in');

                            io.disconnect();

                        }

                    });

                }, { threshold: 0.25 });

                io.observe(grid);

            }());

            /* ── EFFET DE DÉCODAGE sur le pré-titre ── */

            (function() {

                var el = document.getElementById('pre-title');

                if (!el) return;

                var original = el.textContent;

                var chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789#$%&';

                setTimeout(function() {

                    el.classList.add('decoding');

                    var frame = 0, total = 26;

                    var iv = setInterval(function() {

                        frame++;

                        var out = '';

                        for (var i = 0; i < original.length; i++) {

                            var reveal = (frame / total) * original.length;

                            out += i < reveal ? original[i] : (original[i] === ' ' ? ' ' : chars[Math.floor(Math.random() * chars.length)]);

                        }

                        el.textContent = out;

                        if (frame >= total) {

                            clearInterval(iv);

                            el.textContent = original;

                            el.classList.remove('decoding');

                        }

                    }, 40);

                }, 1400);

            }());

            /* ── RIPPLE AU CLIC sur le bouton de connexion ── */

            (function() {

                var btn = document.getElementById('submit');

                if (!btn) return;

                btn.addEventListener('click', function(e) {

                    var r = btn.getBoundingClientRect();

                    var rip = document.createElement('span');

                    rip.className = 'btn-ripple';

                    var size = Math.max(r.width, r.height) * 0.6;

                    rip.style.width = rip.style.height = size + 'px';

                    rip.style.left = (e.clientX - r.left - size / 2) + 'px';

                    rip.style.top  = (e.clientY - r.top  - size / 2) + 'px';

                    btn.appendChild(rip);

                    setTimeout(function() { rip.remove(); }, 750);

                });

            }());

            /* ── ÎLES FLOTTANTES : déplacement libre + clic → plonge et réapparaît plus bas ── */

            (function initFloatingIslands() {

                if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;

                if (!window.matchMedia('(hover: hover) and (pointer: fine)').matches) return;

                var row = document.querySelector('.hero-micro-row');

                if (!row) return;

                var islands = row.querySelectorAll('.island');

                if (!islands.length) return;

                islands.forEach(function(is) {

                    var dragging = false, moved = false, dx = 0, dy = 0, sx = 0, sy = 0;

                    is.addEventListener('pointerdown', function(e) {

                        if (e.target.closest('a')) return;

                        dragging = true; moved = false;

                        sx = e.clientX - dx; sy = e.clientY - dy;

                        is.classList.add('dragging');

                        is.setPointerCapture(e.pointerId);

                    });

                    is.addEventListener('pointermove', function(e) {

                        if (!dragging) return;

                        var nx = e.clientX - sx, ny = e.clientY - sy;

                        if (Math.abs(nx - dx) + Math.abs(ny - dy) > 3) moved = true;

                        var pr = row.getBoundingClientRect();

                        var limX = Math.min(pr.width * 0.5, 240), limY = Math.min(pr.height * 0.5, 130);

                        nx = Math.max(-limX, Math.min(limX, nx));

                        ny = Math.max(-limY, Math.min(limY, ny));

                    dx = nx; dy = ny;

                    /* --drag-x / --drag-y (et non style.transform) : le trou des stats
                       compose ce décalage EN TÊTE de son propre transform via ces deux
                       variables. Écrire style.transform ici écraserait le trou — et
                       définitivement, puisque le drag ne remet jamais transform à zéro. */
                    is.style.setProperty('--drag-x', dx + 'px');

                    is.style.setProperty('--drag-y', dy + 'px');

                    });

                    function endDrag() {

                        if (!dragging) return;

                        dragging = false;

                        is.classList.remove('dragging');

                        if (!moved) {

                            is.animate([

                                { transform: 'translate3d(0,2px,0) scale(0.98)' },

                                { transform: 'translate3d(0,0,0) scale(1.02)' },

                                { transform: 'translate3d(0,0,0) scale(1)' }

                            ], { duration: 320, easing: 'ease-out' });

                        }

                    }

                    is.addEventListener('pointerup', endDrag);

                    is.addEventListener('pointercancel', endDrag);

                });

            }());

            /* ── COMPTEURS : lancés dès que la zone devient visible (sans attendre l'ouverture du portail) ── */

            (function initViewportCounters() {

                if (!('IntersectionObserver' in window)) return;

                var els = document.querySelectorAll('.count-up');

                if (!els.length) return;

                var obs = new IntersectionObserver(function(entries) {

                    entries.forEach(function(entry) {

                        if (!entry.isIntersecting) return;

                        animateCounters(entry.target.parentElement || entry.target);

                        obs.unobserve(entry.target);

                    });

                }, { threshold: 0.35 });

                els.forEach(function(el) { obs.observe(el); });

            }());

            /* ── NAV : capsule qui se resserre légèrement au scroll ── */

            (function() {

                var nav = document.getElementById('top-nav');

                if (!nav) return;

                window.addEventListener('scroll', function() {

                    nav.style.padding = window.scrollY > 40 ? '8px 20px' : '14px 20px';

                }, { passive: true });

            }());

        });

        /* ────────────────────────────────────────────────────────────
           JIGSAW (deux zones) : board serveur t00 vierge + plat-dock #jpTray + SWITCH JigSaw/Texte
           Porté fidèlement de login_13_09_26_OK_landing_before_console_NAV_BAR.xhtml
           (BA_Jigsaw) et de login.xhtml (BA_Captcha). Corrections apportées :
           - hidden visé -> #j_captcha_hidden (le input texte garde l'id j_captcha)
           - suppression des lignes `fill.style...` (variable indéfinie -> ReferenceError)
           - CONTEXT_PATH via window.BA_CFG.ctx (au lieu de /portailBA)
           - verrouillage : pilule rouge « Trop de tentatives » + lien « Besoin
             d'aide ? » -> toggleSupportPopover (#supportPopover présent dans la page)
           - la pièce repose dans #jpTray (sous le board) ; tag « Votre pièce » en
             badge coin haut-droit du plat ; la cue (« Glissez le sceau vers la
             découpe ») remplace la flèche et disparaît dès le premier déplacement
           - micro-drag (<14 px) ramène la pièce au plat sans vérification ──── */

        window.BA_Jigsaw = (function () {
            var CONTEXT_PATH = (window.BA_CFG && window.BA_CFG.ctx) || (function () { try { var el = document.querySelector('script[src*="javax.faces.resource"],link[href*="javax.faces.resource"]'); var u = new URL(el.src || el.href, location.href), i = u.pathname.indexOf('/javax.faces.resource'); return i >= 0 ? u.pathname.slice(0, i) : ''; } catch (e) { return ''; } })();
            var NUDGE = 4;      // px par pression de flèche
            var NUDGE_FAST = 16; // px avec Shift

            var arena, board, tray, cue, piece, pieceImg, msg, hidden, bgImg, overlay;
            var pieceW = 104, pieceH = 104;
            var x = 0, y = 0, dragging = false;
            var startX = 0, startY = 0, pieceStartX = 0, pieceStartY = 0, verified = false;
            var bgLoadedAt = 0;

            function init() {
                arena    = document.getElementById('jpArena');
                board    = document.getElementById('jpBoard');
                tray     = document.getElementById('jpTray');
                cue      = document.getElementById('jpCue');
                piece    = document.getElementById('jpPiece');
                pieceImg = piece ? piece.querySelector('img') : null;
                msg      = document.getElementById('jpMsg');
                hidden   = document.getElementById('j_captcha_hidden');
                bgImg    = document.getElementById('jpBg');
                overlay  = document.getElementById('jpOverlay');
                if (!piece) return;

                if (pieceImg.complete) { measure(); }
                else { pieceImg.addEventListener('load', measure); }

                // Accessibilité clavier : la pièce est focusable et déplaçable aux flèches
                piece.setAttribute('tabindex', '0');
                piece.setAttribute('role', 'slider');
                piece.setAttribute('aria-label', window.ADM_I18N.captchaPieceAria);

                piece.addEventListener('pointerdown', onDown);
                piece.addEventListener('keydown', onKeyDown);

                bgLoadedAt = Date.now();
                if (bgImg) {
                    bgImg.addEventListener('load', function () { bgLoadedAt = Date.now(); });
                }
            }

            function homePosition() {
                var arenaW  = arena.clientWidth  || 380;
                var trayTop = tray ? tray.offsetTop : 170;
                var trayH   = tray ? (tray.offsetHeight || 114) : 114;
                x = Math.round((arenaW  - pieceW) / 2);
                y = Math.round(trayTop + (trayH - pieceH) / 2);
                piece.style.left = x + 'px';
                piece.style.top  = y + 'px';
            }

            function measure() {
                if (!pieceImg) return;
                pieceW = pieceImg.naturalWidth  || 104;
                pieceH = pieceImg.naturalHeight || 104;
                piece.style.width  = pieceW + 'px';
                piece.style.height = pieceH + 'px';
                homePosition();
            }

            function clampPos() {
                var arenaW = arena.clientWidth  || 380;
                var arenaH = arena.clientHeight || 284;
                x = Math.max(0, Math.min(arenaW - pieceW, x));
                y = Math.max(0, Math.min(arenaH - pieceH, y));
                piece.style.left = x + 'px';
                piece.style.top  = y + 'px';
            }

            function showOverlay(state) {
                if (!overlay) return;
                overlay.classList.remove('is-ok', 'is-fail', 'is-visible');
                void overlay.offsetWidth;
                overlay.classList.add('is-visible', state === 'ok' ? 'is-ok' : 'is-fail');
            }
            function hideOverlay() {
                if (!overlay) return;
                overlay.classList.remove('is-visible', 'is-ok', 'is-fail');
            }

            // --- Messages de statut "pilule" (icône + texte), bien plus lisibles
            //     qu'un simple libellé rouge. Partagés entre drag, clavier et locked.
            var MSG_ICONS = {
                ok: '<svg viewBox="0 0 24 24" width="12" height="12" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M20 6L9 17l-5-5"/></svg>',
                fail: '<svg viewBox="0 0 24 24" width="12" height="12" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" aria-hidden="true"><path d="M18 6L6 18M6 6l12 12"/></svg>',
                locked: '<svg viewBox="0 0 24 24" width="12" height="12" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 9v4"/><path d="M12 17h.01"/><path d="M10.3 3.9L1.8 18a2 2 0 0 0 1.7 3h17a2 2 0 0 0 1.7-3L13.7 3.9a2 2 0 0 0-3.4 0z"/></svg>',
                hint: '<svg viewBox="0 0 24 24" width="12" height="12" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M9.6 3.9a6 6 0 0 1 8.5 8.5L9 21.7"/><path d="M14.5 3a6 6 0 0 1 5.1 8.7L6 21.7"/></svg>'
            };
            function setMsg(kind, html) {
                if (!msg) return;
                msg.className = 'jp__status jp-status-' + (kind || 'hint');
                msg.innerHTML = (MSG_ICONS[kind || 'hint'] || '') + '<span>' + html + '</span>';
            }

            function reset() {
                if (!bgImg) return;
                // 'retry=1' : ce n'est PAS un vrai rechargement de page, le compteur
                // de tentatives côté serveur n'est pas remis à zéro ici.
                bgImg.src = CONTEXT_PATH + '/jigsaw-bg?retry=1&_=' + Math.random();
                verified = false;
                piece.classList.remove('is-ok', 'is-fail');
                piece.classList.add('jp__piece--hint');
                hideOverlay();
                if (cue) cue.classList.remove('jp__cue--gone');
                homePosition();
                if (msg) { msg.className = 'jp__status'; msg.innerHTML = ''; }
                if (hidden) hidden.value = '';
            }

            function onDown(e) {
                if (verified) return;
                piece.classList.remove('jp__piece--hint');
                if (cue) cue.classList.add('jp__cue--gone');
                dragging = true;
                startX = e.clientX; startY = e.clientY;
                pieceStartX = x; pieceStartY = y;
                piece.classList.add('jp__piece--dragging');
                try { piece.setPointerCapture(e.pointerId); } catch (err) { /* ignore */ }
                window.addEventListener('pointermove', onMove);
                window.addEventListener('pointerup', onUp);
                e.preventDefault();
            }

            function onMove(e) {
                if (!dragging) return;
                var arenaW = arena.clientWidth  || 380;
                var arenaH = arena.clientHeight || 284;
                x = Math.max(0, Math.min(arenaW - pieceW, pieceStartX + (e.clientX - startX)));
                y = Math.max(0, Math.min(arenaH - pieceH, pieceStartY + (e.clientY - startY)));
                piece.style.left = x + 'px';
                piece.style.top  = y + 'px';
            }

            function onUp(e) {
                if (!dragging) return;
                dragging = false;
                piece.classList.remove('jp__piece--dragging');
                window.removeEventListener('pointermove', onMove);
                window.removeEventListener('pointerup', onUp);
                // Petit clic / micro-geste (< 14 px) : on ramène la pièce au plat
                // sans soumettre, pour ne pas consommer inutilement une tentative.
                if (Math.abs(e.clientX - startX) + Math.abs(e.clientY - startY) < 14) {
                    homePosition();
                    return;
                }
                submitPosition();
            }

            function onKeyDown(e) {
                if (verified) return;
                var step = e.shiftKey ? NUDGE_FAST : NUDGE;
                var moved = true;
                switch (e.key) {
                    case 'ArrowLeft':  x -= step; break;
                    case 'ArrowRight': x += step; break;
                    case 'ArrowUp':    y -= step; break;
                    case 'ArrowDown':  y += step; break;
                    case 'Enter':
                    case ' ':
                        submitPosition();
                        e.preventDefault();
                        return;
                    default:
                        moved = false;
                }
                if (moved) {
                    piece.classList.remove('jp__piece--hint');
                    if (cue) cue.classList.add('jp__cue--gone');
                    clampPos();
                    e.preventDefault();
                }
            }

            function submitPosition() {
                piece.classList.remove('jp__piece--hint');
                if (cue) cue.classList.add('jp__cue--gone');
                var candidateX = Math.round(x - board.offsetLeft);
                var candidateY = Math.round(y - board.offsetTop);
                if (hidden) hidden.value = candidateX + ',' + candidateY;
                verify(candidateX, candidateY);
            }

            function verify(candidateX, candidateY) {
                var elapsed = Date.now() - bgLoadedAt;
                var params = new URLSearchParams();
                params.append('x', candidateX);
                params.append('y', candidateY);
                params.append('elapsed', elapsed); // indicatif côté serveur, heuristique uniquement

                fetch(CONTEXT_PATH + '/jigsaw-verify', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                    body: params
                })
                .then(function (r) { return r.json(); })
                .then(function (data) {
                    if (data.valid) {
                        verified = true;
                        piece.classList.add('is-ok');
                        showOverlay('ok');
                        setMsg('ok', window.ADM_I18N.captchaOk);
                    } else if (data.locked) {
                        piece.classList.add('is-fail');
                        showOverlay('fail');
                        setMsg('locked',
                            window.ADM_I18N.captchaLocked + ' <a href="#" onclick="toggleSupportPopover(event);return false;" ' +
                            'class="jp-status-link">' + window.ADM_I18N.captchaHelp + '</a>');
                    } else {
                        piece.classList.add('is-fail');
                        showOverlay('fail');
                        setMsg('fail', window.ADM_I18N.captchaFail);
                        setTimeout(reset, 1000);
                    }
                })
                .catch(function (err) {
                    console.error('Jigsaw verify error:', err);
                    setMsg('fail', window.ADM_I18N.captchaError);
                });
            }

            function isVerified() {
                return verified === true;
            }

            return { init: init, reset: reset, resetBg: reset, fresh: reset, isVerified: isVerified };
        }());

        window.BA_Captcha = (function () {

            var CONTEXT_PATH = (window.BA_CFG && window.BA_CFG.ctx) || (function () { try { var el = document.querySelector('script[src*="javax.faces.resource"],link[href*="javax.faces.resource"]'); var u = new URL(el.src || el.href, location.href), i = u.pathname.indexOf('/javax.faces.resource'); return i >= 0 ? u.pathname.slice(0, i) : ''; } catch (e) { return ''; } })();
            var MODE = 'jigsaw';

            function $(id) { return document.getElementById(id); }

            function showBar() {
                try { PF('statusDialog').show(); } catch (e) { console.warn('statusDialog introuvable', e); }
            }

            function set(mode) {
                if (mode !== 'text') mode = 'jigsaw';
                if (MODE === mode) return;
                MODE = mode;
                if (mode === 'jigsaw') {
                    try { if (window.BA_Jigsaw) BA_Jigsaw.fresh(); } catch (e) { console.warn('BA_Jigsaw.fresh err', e); }
                } else {
                    refreshText();
                }
                sync();
            }

            function refreshText() {
                var im = $('im');
                if (im) im.src = CONTEXT_PATH + '/captchas?' + Math.random();
                return false;
            }

            function sync() {
                var jig = (MODE === 'jigsaw');
                var sw  = $('capSwitch');
                var zj  = $('capZoneJigsaw');
                var zt  = $('capZoneText');
                var oJ  = $('capOptJigsaw');
                var oT  = $('capOptText');
                var note = $('capModeNote');
                var txt = $('j_captcha');
                var hid = $('j_captcha_hidden');

                if (sw) sw.setAttribute('data-mode', MODE);
                if (zj) zj.classList.toggle('cap-zone-hidden', !jig);
                if (zt) zt.classList.toggle('cap-zone-hidden', jig);
                if (oJ) oJ.classList.toggle('cap-on', jig);
                if (oT) oT.classList.toggle('cap-on', !jig);
                if (note) {
                    note.textContent = jig ? window.ADM_I18N.captchaModeJigsaw : window.ADM_I18N.captchaModeText;
                }
                if (txt) {
                    if (jig) {
                        txt.setAttribute('disabled', 'disabled');
                        txt.setAttribute('aria-disabled', 'true');
                        txt.classList.add('ui-state-disabled');
                        txt.removeAttribute('name');
                        txt.value = '';
                    } else {
                        txt.removeAttribute('disabled');
                        txt.setAttribute('aria-disabled', 'false');
                        txt.classList.remove('ui-state-disabled');
                        txt.setAttribute('name', 'j_captcha');
                    }
                }
                if (hid) {
                    if (jig) { hid.setAttribute('name', 'j_captcha'); hid.value = ''; }
                    else { hid.removeAttribute('name'); hid.value = ''; }
                }
            }

            function flashHint(zoneId) {
                var zone = $(zoneId);
                if (zone) {
                    zone.classList.remove('cap-board-shake');
                    void zone.offsetWidth;
                    zone.classList.add('cap-board-shake');
                }
            }

            function beforeSubmit() {
                try {
                    if (MODE === 'jigsaw') {
                        if (window.BA_Jigsaw && !BA_Jigsaw.isVerified()) {
                            flashHint('capZoneJigsaw');
                            return false;
                        }
                    } else {
                        var txt = $('j_captcha');
                        if (!txt || !txt.value || !String(txt.value).trim()) {
                            flashHint('capZoneText');
                            if (txt) txt.focus();
                            return false;
                        }
                    }
                    showBar();
                    return true;
                } catch (err) {
                    console.warn('BA_Captcha.beforeSubmit catch:', err);
                    showBar();
                    return true;
                }
            }

            function init() {
                sync();
                try { if (window.BA_Jigsaw) BA_Jigsaw.init(); } catch (e) { console.warn('BA_Jigsaw.init err', e); }
            }

            return { init: init, set: set, refreshText: refreshText, beforeSubmit: beforeSubmit };
        }());

        (function () {
            function boot() {
                try { if (window.BA_Captcha) BA_Captcha.init(); } catch (e) { console.warn('BA_Captcha.init err', e); }
            }
            if (document.readyState === 'loading') {
                document.addEventListener('DOMContentLoaded', boot);
            } else {
                boot();
            }
        }());

        /* ═══════════════════════════════════════════════════
           AURA.BUILD — MOTEUR VANILLA (rAF + CSS vars)
           ═══════════════════════════════════════════════════ */

        window.BM_Build = (function () {

            var RED = false, LOW = false;

            try { RED = window.matchMedia('(prefers-reduced-motion: reduce)').matches; } catch (e) { RED = false; }

            LOW = (document.documentElement.className || '').indexOf('low-power') !== -1;

            function id(s) { return document.getElementById(s); }

            /* ── 01 / HERO : SUPPRIMÉ.
               heroMode() pilotait --fx-t vers 0.5 / 6 (perspective 1200px,
               rotate3d, clip-path, transition 0.95s) via une boucle rAF de 1500 ms.
               Le décor est réduit à UN éclat spéculaire .hero-specular / .bm-fx-lite
               animé en CSS pure : aucune écriture JS par frame, aucun rAF, aucun
               WebGL, une seule couche. Le hero n'a donc plus AUCUN mode JS. ── */

            /* ── 02 / RÉSEAU : lignes fines + hub BA labellisé ── */

            function netMode() {

                var wrap = document.querySelector('.net-wrap');

                if (!wrap || RED || LOW) return;

                wrap.classList.add('bm-net');

                var sec = wrap.querySelector('.net-sec');

                if (sec && !sec.querySelector('.net-v4-beam-a')) {

                    var a = document.createElement('i'); a.className = 'net-v4-beam net-v4-beam-a';

                    var b = document.createElement('i'); b.className = 'net-v4-beam net-v4-beam-b';

                    sec.appendChild(a); sec.appendChild(b);

                }

            }

            /* ── 04 / BARRE VERTICALE 01..n + compteur "01 / N" + fil ── */

            function railMode() {

                if (RED || LOW) return;

                if (window.innerWidth < 1120) return;

                /* Ordre + libellés lus sur les liens de la nav (a[data-nav]) :
                   N = nombre de ces liens ⇒ compteur "01 / N" et rail toujours
                   alignés sur la top-nav, sans table de sections en dur. */
                var navs = document.querySelectorAll('a[data-nav]');

                var order = [], labels = {};

                for (var i = 0; i < navs.length; i++) {

                    var nid = navs[i].getAttribute('data-nav');

                    if (!nid || order.indexOf(nid) !== -1) continue;

                    var sp = navs[i].querySelector('span');

                    order.push(nid);

                    labels[nid] = sp ? sp.textContent.replace(/\s+/g, ' ').trim() : nid;

                }

                if (!order.length) return;

                var total = order.length;

                var rail = document.createElement('nav');

                rail.className = 'bm-rail';

                rail.setAttribute('aria-label', 'Section');

                var line = document.createElement('div');

                line.className = 'bm-rail-line';

                line.innerHTML = '<span class="bm-rail-fill"></span>';

                document.body.appendChild(line);

                document.body.appendChild(rail);

                function pad(n) { return (n < 10 ? '0' : '') + n; }

                /* Compteur "01 / N" — premier enfant du rail, N compté en JS. */
                var count = document.createElement('span');

                count.className = 'bm-rail-count';

                count.setAttribute('aria-hidden', 'true');

                count.innerHTML = '<b>' + pad(1) + '</b><i>/</i><em>' + pad(total) + '</em>';

                rail.appendChild(count);

                var countCur = count.querySelector('b');

                for (var k = 0; k < order.length; k++) {

                    var a = document.createElement('a');

                    a.href = '#' + order[k];

                    a.className = 'bm-rail-item';

                    a.title = labels[order[k]] || order[k];

                    a.innerHTML = '<span class="bm-rail-num">' + pad(k + 1) + '</span>' +

                                  '<span class="bm-rail-name">' + labels[order[k]] + '</span>';

                    rail.appendChild(a);

                }

                var items = rail.querySelectorAll('.bm-rail-item');

                var fill = line.querySelector('.bm-rail-fill');

                /* Compteur animé : le chiffre courant enchaîne (tween ease-out)
                   vers l'index de la section active — changement fluide au scroll,
                   sans à-coup et sans write par frame inutile (une seule rAF). */
                var cShown = 1, cTo = 1, cFrom = 1, cT0 = 0, cRaf = 0, cDur = 420;

                function nowMs() { return (window.performance && window.performance.now) ? window.performance.now() : Date.now(); }

                function countStep() {

                    var t = Math.min(1, (nowMs() - cT0) / cDur);

                    var e = 1 - Math.pow(1 - t, 3);

                    cShown = Math.round(cFrom + (cTo - cFrom) * e);

                    countCur.textContent = pad(cShown);

                    if (t < 1) { cRaf = requestAnimationFrame(countStep); }

                    else { cShown = cTo; countCur.textContent = pad(cShown); cRaf = 0; }

                }

                function countTo(n) {

                    if (n === cTo || !countCur) return;

                    cFrom = cShown; cTo = n; cT0 = nowMs();

                    if (!cRaf) cRaf = requestAnimationFrame(countStep);

                }

                function tick() {

                    var y = window.pageYOffset || document.documentElement.scrollTop || 0;

                    var vh = window.innerHeight || 1;

                    var dh = Math.max(1, (document.documentElement.scrollHeight || 1) - vh);

                    if (fill) fill.style.setProperty('--bm-prog', Math.min(1, Math.max(0, y / dh)).toFixed(4));
                    rail.style.setProperty('--p', Math.min(1, Math.max(0, y / dh)).toFixed(4));

                    var marker = y + vh * 0.66;

                    var cur = order[0], idx = 0;

                    for (var i = 0; i < order.length; i++) {

                        var el = id(order[i]);

                        if (el && (y + el.getBoundingClientRect().top - (function (e) { var p = e.previousElementSibling; return p && p.classList && p.classList.contains('hx-gap') ? p.offsetHeight : 0; })(el)) <= marker) { cur = order[i]; idx = i; }

                    }

                    if (y < 96) { cur = order[0]; idx = 0; }

                    for (var c = 0; c < items.length; c++) {

                        items[c].classList.toggle('bm-cur', items[c].getAttribute('href') === '#' + cur);

                    }

                    countTo(idx + 1);

                    /* Fil calé sur la hauteur RÉELLE du rail (bloc compact,
                       centré verticalement comme la nav bar) : plus de 17vh
                       arbitraire, le trait épouse exactement le contenu. */
                    var rr = rail.getBoundingClientRect();

                    if (rr && rr.height) {

                        line.style.top = rr.top + 'px';

                        line.style.height = rr.height + 'px';

                        line.style.bottom = 'auto';

                    }

                }

                var busy = false;

                function onScroll() {

                    if (!busy) { busy = true; requestAnimationFrame(function () { busy = false; tick(); }); }

                }

                window.addEventListener('scroll', onScroll, { passive: true });

                window.addEventListener('resize', onScroll, { passive: true });

                tick();

            }

            /* ── 06b / PARCOURS_OPÉRATIONNEL : manège (roue + cabines, hub central) ── */

            function wheelMode() {

                if (RED || LOW) return;

                var mq = null;

                try { mq = window.matchMedia('(min-width: 900px)'); } catch (e) {}

                if (!mq || !mq.matches) return;

                var psec = id('process-section');

                var box = psec ? psec.querySelector('.process-steps') : null;

                if (!box || box.querySelector('.bm-cabin')) return;

                var steps = [];

                var kids = box.children;

                for (var i = 0; i < kids.length; i++) {

                    if (kids[i] && kids[i].classList && kids[i].classList.contains('process-step')) steps.push(kids[i]);

                }

                if (!steps.length) return;

                psec.classList.add('bm-wheel');

                var stage = document.createElement('div');

                stage.className = 'bm-wheel-stage';

                for (var s = 0; s < steps.length; s++) {

                    var cab = document.createElement('div'); cab.className = 'bm-cabin';

                    /* --ci doit être porté par .bm-cabin : .bm-cabin (rayon) et .bm-rigid
                       (contre-rotation) lisent var(--ci) alors qu'ils sont des ANCÊTRES de
                       .process-step. Les propriétés personnalisées n'héritent que vers le bas :
                       posé sur .process-step, --ci ne leur parvenait jamais, leurs transform
                       devenaient invalides (transform:none) et les 4 cabines se superposaient
                       exactement au même point. */
                    cab.style.setProperty('--ci', s);

                    steps[s].style.setProperty('--ci', s);

                    var rig = document.createElement('div'); rig.className = 'bm-rigid';

                    var ctr = document.createElement('div'); ctr.className = 'bm-counter';

                    ctr.appendChild(steps[s]); rig.appendChild(ctr); cab.appendChild(rig); stage.appendChild(cab);
                            (function(i,cab){
                                steps[i].addEventListener('click', function(){
                                    var w = document.getElementById('process-section');
                                    if (!w) return; if (bmFocus(i, cab, w)) return;
                                    w.classList.remove('bm-wheel-focus-0','bm-wheel-focus-1','bm-wheel-focus-2','bm-wheel-focus-3');
                                    w.classList.add('bm-wheel-focus-'+i);
                                    w.querySelectorAll('.bm-cabin').forEach(function(cc){ cc.classList.remove('bm-focus'); });
                                    cab.classList.add('bm-focus');
                                }, {passive:true});
                            })(s,cab);

                }

                var rails = document.createElement('div');

                rails.className = 'bm-rails';

                var axle = document.createElement('div');

                axle.className = 'bm-axle';

                axle.innerHTML = '<i class="fas fa-gears bm-axle-icon" aria-hidden="true"></i>' +

                    '<span class="bm-axle-lbl">' + ((window.BA_CFG && window.BA_CFG.hub) || '') + '</span>' +

                    '<span class="bm-axle-badges"><i></i><i></i><i></i></span>';

                box.appendChild(rails);

                box.appendChild(axle);

                box.appendChild(stage);

                if (document.documentElement.dir === 'rtl' || (document.documentElement.lang || '').indexOf('ar') !== -1) {

                    stage.style.animationDirection = 'reverse';

                    var ctrs = stage.querySelectorAll('.bm-counter');

                    for (var c = 0; c < ctrs.length; c++) ctrs[c].style.animationDirection = 'reverse';

                }

                box.addEventListener('mouseenter', function () { psec.classList.add('bm-wheel-paused'); }, { passive: true });

                box.addEventListener('mouseleave', function () { psec.classList.remove('bm-wheel-paused'); }, { passive: true });

            }

            /* ── 03 / LOGIN : le trou (iris) + la sortie du contenu.
               Réécriture du vortex .bm-vault : 10 dalles .bm-vault- de 820px
               (triangles pleins rgba(0,34,74,.55) débordant du gateway) +
               .bm-vault-disc (triple décalage left/top + translate + marges).
               Ces DALLES recouvraient la colonne de gauche et passaient derrière
               la carte : la section PARAISSAIT entrelacée au lieu d'émerger.

               Ici : un puits + 3 anneaux capillaires (tout en CSS), et UNE seule
               variable d'animation — --portal-p — easeée dans l'unique rAF ci-dessous
               (une écriture par frame, boucle arrêtée dès l'état stable).
               La dilation de l'iris au scroll est portée par --bm-sp, écrit par le
               composeur COMMUN (pattern LAST_OK des stats) : ce mode n'ajoute
               AUCUN listener de scroll/resize, et aucun WebGL. ── */

            function irisMode() {

                var gw = id('portal-gateway');

                var sec = id('login-section');

                var wrap = id('login-card-wrapper');

                if (!gw || !sec || !wrap || RED || LOW) return;

                var iris = document.createElement('div');

                iris.className = 'bm-iris';

                iris.setAttribute('aria-hidden', 'true');

                var well = document.createElement('i');

                well.className = 'bm-iris-well';

                iris.appendChild(well);

                var RINGS = [[1, '26s', '0s', 0.16], [0.78, '19s', '-6s', 0.22], [0.56, '13s', '-11s', 0.13]];

                for (var i = 0; i < RINGS.length; i++) {

                    var ring = document.createElement('i');

                    ring.className = 'bm-iris-ring';

                    ring.style.setProperty('--ir-r', RINGS[i][0]);

                    ring.style.setProperty('--ir-s', RINGS[i][1]);

                    ring.style.setProperty('--ir-dl', RINGS[i][2]);

                    ring.style.setProperty('--ir-a', RINGS[i][3]);

                    iris.appendChild(ring);

                }

                gw.insertBefore(iris, gw.firstChild);

                /* --portal-p est posé en inline dès le départ : la règle CSS
                   "html.bm-portal-open … { --portal-p: 1 }" ne peut alors pas
                   court-circuiter l'easing (et reste le filet si la boucle
                   s'arrête en cours de route). */

                var p = 0, raf = 0;

                sec.style.setProperty('--portal-p', '0.000');

                function target() { return document.documentElement.classList.contains('bm-portal-open') ? 1 : 0; }

                function frame() {

                    raf = 0;

                    var t = target(), d = t - p;

                    if (Math.abs(d) < 0.0015) {

                        if (p !== t) { p = t; sec.style.setProperty('--portal-p', p.toFixed(3)); }

                        return;

                    }

                    p += d * 0.14;

                    sec.style.setProperty('--portal-p', p.toFixed(3));

                    raf = requestAnimationFrame(frame);

                }

                function kick() { if (!raf && p !== target()) raf = requestAnimationFrame(frame); }

                var mo = new MutationObserver(kick);

                mo.observe(document.documentElement, { attributes: true, attributeFilter: ['class'] });

                kick();

            }

            /* ── 05 / STATS : le TROU est intégralement en CSS.
                   .bm-collection / .bm-collection-stage (sticky 460vh) / .bm-vortex /
                   .bm-orbit restent SUPPRIMÉS (CSS + JS + markup) : ils reparentaient les
                   .island et .stats-console-wrap dans une scène en positionnement absolu,
                   ce qui décentrait la console (haut/gauche/droite/bas perdus) et cassait
                   le pinning. Il n'y a donc AUCUN mode JS pour cette section : composer()
                   écrit --bm-sp sur #stats-section, et le CSS en dérive --p par tranche
                   (--sd : 0, .045 … .765, un pas de 0.045 par carte) pour les 3 îles,
                   la console, ses 4 chips, les 3 stat-card et les ft-card.
                   Le même --bm-sp pilote aussi .stats-stage (--open) : le conteneur
                   s'ouvre (léger tilt rotateX/rotateZ + échelle 0.93 → 1) pendant la
                   sortie séquentielle des cartes.
                   --p = f(--bm-sp) ⇒ strictement monotone, la remontée rejoue le descend.
                   Pas de WebGL, 0 write JS par frame pour cette section. */

            /* ── 07 / COMPOSITION (rAF) : --bm-sp par section ── */

            /* 'stats-section' alimente le trou des stats ci-dessus, 'login-section'
               alimente l'iris : aucune de ces deux sections n'a besoin de son propre
               listener de scroll. Une seule écriture par section et par frame.
               (--bm-q et --hs, qui n'étaient plus consommés par aucune règle, sont
               retirés : deux setProperty inutiles par section et par frame.) */

            var CQ = ['stats-section', 'process-section', 'features-section', 'banks-section', 'login-section'];

            var cqEls = [];

            for (var q = 0; q < CQ.length; q++) { var e0 = id(CQ[q]); if (e0) cqEls.push(e0); }

            function composer() {

                if (RED) return;

                var ticking = false;

                function step() {

                    ticking = false;

                    if (bmOff) return;

                    var vh = window.innerHeight || 1;

                    for (var i = 0; i < cqEls.length; i++) {

                        var el = cqEls[i], r = el.getBoundingClientRect(), h = r.height || vh;

                        var p = ((vh * 0.5) - r.top) / h + 0.5;

                        p = Math.max(0, Math.min(1, p));

                        el.style.setProperty('--bm-sp', p.toFixed(3)); if (bmPre[el.id]) bmPre[el.id](el, r, vh); if (bmHooks[el.id]) bmHooks[el.id](el, r, vh);

                    }

                }

                function onScroll() { if (!ticking) { ticking = true; requestAnimationFrame(step); } }

                window.addEventListener('scroll', onScroll, { passive: true });

                window.addEventListener('resize', onScroll, { passive: true });

                onScroll();

            }

                        /* ═══ 08 / V5 — trou des stats (progression écran), parcours séquentiel, garde-fou FPS ═══ */
            var bmHooks = {}, bmOff = false;
            function holeMode() {
                if (RED || LOW) return;
                var sec = id('stats-section');
                var stage = sec ? sec.querySelector('.stats-stage') : null;
                var row = sec ? sec.querySelector('.hero-micro-row') : null;
                if (!stage || !row) return;
                var hole = document.createElement('div');
                hole.className = 'bm-hole'; hole.setAttribute('aria-hidden', 'true');
                stage.insertBefore(hole, stage.firstChild);
                var SEL = '.island, .sparkline-canvas-wrap, .console-chip, .stat-card, .ft-card';
                var secH = 1, last = '', ready = false, raf = 0;
                function centerOf(el) {
                    var x = 0, y = 0, n = el;
                    while (n && n !== stage) { x += n.offsetLeft; y += n.offsetTop; n = n.offsetParent; }
                    return n === stage ? { x: x + el.offsetWidth / 2, y: y + el.offsetHeight / 2 } : null;
                }
                function write(r, vh) {
                    var hp = (vh * 0.95 - r.top) / secH;
                    if (bmPinned['stats-section']) hp = bmPinP['stats-section'] || 0;
                    hp = Math.max(-0.3, Math.min(3, hp));
                    var v = hp.toFixed(3);
                    if (v !== last) { last = v; sec.style.setProperty('--hp', v); }
                }
                function measure() {
                    raf = 0;
                    var vh = window.innerHeight || 1;
                    var H = centerOf(sec.querySelector('.island-2') || row);
                    if (!H) return;
                    secH = sec.offsetHeight || 1;
                    var stW = stage.offsetWidth || 1;
                    hole.style.left = H.x.toFixed(0) + 'px';
                    hole.style.top = H.y.toFixed(0) + 'px';
                    var cards = stage.querySelectorAll(SEL), mn = 9, mx = 0, list = [];
                    for (var i = 0; i < cards.length; i++) {
                        var c = centerOf(cards[i]);
                        if (!c) continue;
                        var sd = c.y / secH + (c.x / stW) * 0.045; list.push({ el: cards[i], sd: sd, y: c.y, x: c.x });
                        cards[i].style.setProperty('--sd', sd.toFixed(4));
                        cards[i].style.setProperty('--spx', (H.x - c.x).toFixed(0) + 'px');
                        cards[i].style.setProperty('--spy', (H.y - c.y).toFixed(0) + 'px');
                        if (sd < mn) mn = sd; if (sd > mx) mx = sd;
                    }
                    if (bmPinned['stats-section'] && list.length) {
                        var G = function (e) { return e.classList.contains('island') ? 0 : e.classList.contains('sparkline-canvas-wrap') ? 1 : e.classList.contains('stat-card') ? 2 : e.classList.contains('ft-card') ? 3 : 4; };
                        list.sort(function (A, B) { return (G(A.el) - G(B.el)) || (Math.abs(A.y - B.y) > 12 ? A.y - B.y : A.x - B.x); });
                        mn = 9; mx = 0;
                        for (var k = 0; k < list.length; k++) {
                            var q = 0.03 + (list.length > 1 ? k / (list.length - 1) : 0) * 0.67;
                            list[k].el.style.setProperty('--sd', q.toFixed(4));
                            if (q < mn) mn = q; if (q > mx) mx = q;
                        }

                        var labs = sec.querySelectorAll('.section-label, .ft-header, .console-head');
                        for (var li = 0; li < labs.length; li++) {
                            var best = 9;
                            for (var lj = 0; lj < list.length; lj++) {
                                if ((labs[li].compareDocumentPosition(list[lj].el) & 4) && parseFloat(list[lj].el.style.getPropertyValue('--sd')) < best) best = parseFloat(list[lj].el.style.getPropertyValue('--sd'));
                            }
                            labs[li].style.setProperty('--sd', (best < 9 ? Math.max(0, best - 0.025) : 0).toFixed(4));
                        }
                    }
                    var sk = Math.max(2.4, Math.min(8, secH / (0.34 * vh))); if (bmPinned['stats-section']) sk = 4.4;
                    sec.style.setProperty('--sk', sk.toFixed(2));
                    sec.style.setProperty('--hs0', mn.toFixed(3));
                    sec.style.setProperty('--hs1', (mx + 1 / sk).toFixed(3));
                    ready = true;
                    write(sec.getBoundingClientRect(), vh);
                    sec.classList.add('bm-hole-on');
                }
                function queue() { if (!raf) raf = requestAnimationFrame(measure); }
                bmHooks['stats-section'] = function (el, r, vh) { if (ready) write(r, vh); };
                queue();
                window.addEventListener('load', queue);
                window.addEventListener('resize', queue, { passive: true });
                try { if (document.fonts && document.fonts.ready) document.fonts.ready.then(queue); } catch (e) {}
                try { if (window.ResizeObserver) new ResizeObserver(queue).observe(stage); } catch (e) {}
            }
            function seqMode() {
                if (RED || LOW) return;
                var psec = id('process-section');
                var box = psec ? psec.querySelector('.process-steps') : null;
                if (!box) return;
                var steps = box.querySelectorAll('.process-step');
                if (!steps.length) return;
                psec.classList.add('bm-seq');
                if (psec.__bmSeq) { bmHooks['process-section'] = psec.__bmSeq; return; }
                var last = '';
                bmHooks['process-section'] = function (el, r, vh) {
                    var br = box.getBoundingClientRect();
                    var D = Math.max(0.35 * vh, Math.min(0.8 * vh, br.height));
                    var vp = Math.max(-0.2, Math.min(1.5, (vh * 0.92 - br.top) / D));
                    if (bmPinned['process-section']) vp = Math.max(-0.2, Math.min(1.5, ((bmPinP['process-section'] || 0) - 0.24) / 0.52));
                    var v = vp.toFixed(3);
                    if (v !== last) { last = v; el.style.setProperty('--vp', v); }
                };
                psec.__bmSeq = bmHooks['process-section'];
                function setActive(n) {
                    var on = n >= 0 && !steps[n].classList.contains('is-active');
                    for (var i = 0; i < steps.length; i++) {
                        var a = on && i === n;
                        if (a) steps[i].classList.add('is-active'); else steps[i].classList.remove('is-active');
                        steps[i].setAttribute('aria-pressed', a ? 'true' : 'false');
                    }
                    if (on) box.classList.add('has-active'); else box.classList.remove('has-active');
                }
                for (var s = 0; s < steps.length; s++) {
                    (function (i) {
                        steps[i].setAttribute('tabindex', '0');
                        steps[i].setAttribute('role', 'button');
                        steps[i].setAttribute('aria-pressed', 'false');
                        steps[i].addEventListener('click', function () { setActive(i); });
                        steps[i].addEventListener('keydown', function (e) {
                            var k = e.key;
                            if (k === 'Enter' || k === ' ' || k === 'Spacebar') { e.preventDefault(); setActive(i); }
                            else if (k === 'Escape') { setActive(-1); }
                        });
                    })(s);
                }
            }
                        /* roue conservée : on branche seulement la progression écran (--vp) qui fait sortir les cabines */
            function processBuild() {
                if (RED || LOW) return;
                var psec = id('process-section');
                if (!psec) return;
                if (!psec.classList.contains('bm-wheel')) { seqMode(); return; }
                var box = psec.querySelector('.process-steps');
                if (!box) return;
                psec.classList.add('bm-build');
                var last = '';
                bmHooks['process-section'] = function (el, r, vh) {
                    var br = box.getBoundingClientRect();
                    var D = Math.max(0.35 * vh, Math.min(0.8 * vh, br.height));
                    var vp = Math.max(-0.2, Math.min(1.5, (vh * 0.92 - br.top) / D));
                    if (bmPinned['process-section']) vp = Math.max(-0.2, Math.min(1.5, ((bmPinP['process-section'] || 0) - 0.24) / 0.52));
                    var v = vp.toFixed(3);
                    if (v !== last) { last = v; el.style.setProperty('--vp', v); }
                };
            }
                        /* ═══ 09 / V6 — pin des sections Stats & Parcours + focus de la roue ═══ */
            var bmPre = {}, bmPinP = {}, bmPinned = {}, bmPinMeta = {};
            function c01(x) { return x < 0 ? 0 : (x > 1 ? 1 : x); }
            function sstp(x) { x = c01(x); return x * x * (3 - 2 * x); }
            function pinMode() {
                if (RED || LOW) return;
                try { if (!(window.CSS && CSS.supports && CSS.supports('position', 'sticky') && CSS.supports('overflow', 'clip'))) return; } catch (e) { return; }
                var T = 76;
                function setup(sec, stage, cfg) {
                    var P = { padT: 0, D: 0, pan: 0, hdy: 0, ty: '' }, raf = 0;
                    for (var n = sec.parentElement; n && n !== document.body && n !== document.documentElement; n = n.parentElement) {
                        var cs0 = getComputedStyle(n);
                        if (cs0.overflowX === 'hidden' || cs0.overflowY === 'hidden') n.style.setProperty('overflow', 'clip');
                    }
                    sec.classList.add('bm-pin'); stage.classList.add('bm-pin-stage');
                    bmPinned[sec.id] = true; bmPinMeta[sec.id] = P;
                    function measure() {
                        raf = 0;
                        var vh = window.innerHeight || 1;
                        sec.style.minHeight = '';
                        var cs = getComputedStyle(sec);
                        P.padT = parseFloat(cs.paddingTop) || 0;
                        var padB = parseFloat(cs.paddingBottom) || 0;
                        var nat = sec.offsetHeight, stageH = stage.offsetHeight;
                        P.D = Math.round(cfg.dist * vh * (window.innerWidth < 700 ? 0.8 : 1));
                        P.pan = Math.max(0, T + stageH - vh + 24);
                        var mh = nat + P.D;
                        if (cs.boxSizing !== 'border-box') mh -= (P.padT + padB);
                        sec.style.minHeight = mh + 'px';
                        if (cfg.hdr) {
                            var dy = (vh / 2 - T) - (cfg.hdr.offsetTop + cfg.hdr.offsetHeight / 2);
                            P.hdy = Math.max(0, Math.min(vh * 0.5, dy));
                        }
                        if (cfg.onMeasure) cfg.onMeasure(P, vh);
                    }
                    function queue() { if (!raf) raf = requestAnimationFrame(measure); }
                    measure();
                    window.addEventListener('load', queue);
                    window.addEventListener('resize', queue, { passive: true });
                    try { if (window.ResizeObserver) new ResizeObserver(queue).observe(stage); } catch (e) {}
                    bmPre[sec.id] = function (el, r, vh) {
                        if (!P.D) return;
                        var top = r.top + P.padT;
                        var p = c01((T - top) / P.D);
                        var a = c01((vh - top) / Math.max(1, vh - T));
                        bmPinP[sec.id] = p;
                        var ty = (cfg.panFn ? cfg.panFn(p, P) : -P.pan * sstp((p - cfg.pan0) / (cfg.pan1 - cfg.pan0))).toFixed(1);
                        if (ty !== P.ty) { P.ty = ty; stage.style.translate = '0px ' + ty + 'px'; }
                        el.style.setProperty('--bm-sp', (0.55 * a + 0.45 * p).toFixed(3));
                        if (cfg.hdr) {
                            var e = sstp((p - 0.10) / 0.16);
                            cfg.hdr.style.translate = '0px ' + (P.hdy * (1 - e)).toFixed(1) + 'px';
                            cfg.hdr.style.scale = (1 + 0.12 * (1 - e)).toFixed(3);
                        }
                        if (cfg.frame) cfg.frame(p, P, vh);
                    };
                }
                var ss = id('stats-section'), st = ss ? ss.querySelector('.stats-stage') : null;
                if (ss && st) setup(ss, st, { dist: 2.8, pan0: 0.30, pan1: 0.95 });
                var ps = id('process-section');
                if (ps && !ps.querySelector('.bm-pin-wrap')) {
                    var hdr = ps.querySelector('.process-header');
                    var wrap = document.createElement('div');
                    wrap.className = 'bm-pin-wrap';
                    while (ps.firstChild) wrap.appendChild(ps.firstChild);
                    ps.appendChild(wrap);
                    setup(ps, wrap, { dist: 2.6, pan0: 0.28, pan1: 0.92, hdr: hdr });
                }
                var fs = id('features-section');
                var fgrid = fs ? fs.querySelector('div[style*="repeat(12"]') : null;
                if (fs && fgrid && !fs.querySelector('.bm-pin-wrap')) {
                    var fh = fs.firstElementChild;
                    var fw = document.createElement('div');
                    fw.className = 'bm-pin-wrap';
                    while (fs.firstChild) fw.appendChild(fs.firstChild);
                    fs.appendChild(fw);
                    fh.classList.add('bm-feat-head');
                    var fcards = [].slice.call(fgrid.children);
                    var ITEMS = 'h3, p, .feat-ico-sm, .feat-ico-md, .feat-dropzone, .feat-file-row, .feat-progress, .feat-done, .feat-tag, .feat-live, .feat-trace-row, .feat-trace-ft, .feat-flow-node, .feat-flow-line-v, .feat-flow-link, .feat-branch, .feat-pdf-label, .feat-pdf, .feat-mail, .feat-agenda-head, .feat-day, .ev, .feat-legend span';
                    fcards.forEach(function (card, ci) {
                        card.setAttribute('data-card', ci);
                        var list = [].slice.call(card.querySelectorAll(ITEMS));
                        var ico = card.querySelector('i.fa-cloud-upload-alt');
                        if (ico && ico.parentNode && list.indexOf(ico.parentNode) < 0) list.push(ico.parentNode);
                        list.sort(function (a, b) { return (a.compareDocumentPosition(b) & 4) ? -1 : 1; });
                        list.forEach(function (el, i) { el.setAttribute('data-bi', ''); el.style.setProperty('--o', (i / Math.max(1, list.length)).toFixed(3)); });
                        var sp = document.createElement('i'); sp.className = 'bm-spot'; sp.setAttribute('aria-hidden', 'true'); card.insertBefore(sp, card.firstChild);
                        var ix = document.createElement('span'); ix.className = 'bm-idx'; ix.setAttribute('aria-hidden', 'true'); ix.textContent = '0' + (ci + 1); card.appendChild(ix);
                        card.addEventListener('pointermove', function (e) {
                            var r = card.getBoundingClientRect();
                            card.style.setProperty('--mx', (e.clientX - r.left).toFixed(0) + 'px'); card.style.setProperty('--my', (e.clientY - r.top).toFixed(0) + 'px');
                        }, { passive: true });
                    });
                    fs.classList.add('bm-feat');
                    var S0 = 0.27, DUR = 0.21, GAP = 0.15, lastCp = [];
                    setup(fs, fw, {
                        dist: 3.4, pan0: 0.3, pan1: 0.95, hdr: fh,
                        onMeasure: function (P, vh) {
                            var keys = [[0.10, 0]];
                            fcards.forEach(function (c, i) {
                                var off = c.offsetTop + c.offsetHeight / 2;
                                keys.push([S0 + i * GAP + DUR * 0.55, Math.max(0, Math.min(P.pan, T + off - vh * 0.6))]);
                            });
                            P.keys = keys;
                        },
                        panFn: function (p, P) {
                            var k = P.keys || [[0, 0]];
                            if (p <= k[0][0]) return -k[0][1];
                            for (var i = 1; i < k.length; i++) {
                                if (p <= k[i][0]) { var a = k[i - 1], b = k[i]; return -(a[1] + (b[1] - a[1]) * sstp((p - a[0]) / (b[0] - a[0]))); }
                            }
                            return -k[k.length - 1][1];
                        },
                        frame: function (p) {
                            for (var i = 0; i < fcards.length; i++) {
                                var v = c01((p - (S0 + i * GAP)) / DUR).toFixed(3);
                                if (lastCp[i] !== v) { lastCp[i] = v; fcards[i].style.setProperty('--cp', v); }
                            }
                        }
                    });
                }
            }
            function bmFocus(i, cab, w) {
                var stage = w.querySelector('.bm-wheel-stage');
                if (!stage) return false;
                var cabs = w.querySelectorAll('.bm-cabin'), ctrs = w.querySelectorAll('.bm-counter'), j;
                function ang(el) {
                    var m = getComputedStyle(el).transform, v = m && m.match(/matrix\(([^)]+)\)/);
                    if (!v) return 0;
                    var q = v[1].split(',');
                    return Math.atan2(parseFloat(q[1]), parseFloat(q[0])) * 180 / Math.PI;
                }
                var th = ang(stage), was = cab.classList.contains('bm-focus');
                var rev = stage.style.animationDirection || '';
                stage.style.animation = 'none'; stage.style.transition = 'none';
                stage.style.transform = 'translate(-50%, -50%) rotate(' + th.toFixed(2) + 'deg)';
                for (j = 0; j < ctrs.length; j++) {
                    ctrs[j].style.animation = 'none'; ctrs[j].style.transition = 'none';
                    ctrs[j].style.transform = 'rotate(' + (-th).toFixed(2) + 'deg)';
                }
                void stage.offsetWidth;
                for (j = 0; j < cabs.length; j++) cabs[j].classList.remove('bm-focus');
                w.classList.remove('bm-wheel-focus-0', 'bm-wheel-focus-1', 'bm-wheel-focus-2', 'bm-wheel-focus-3');
                if (was) {
                    var d = ((th % 360) + 360) % 360, dl = '-' + (d / 360 * 70).toFixed(2) + 's';
                    stage.style.transition = ''; stage.style.transform = '';
                    stage.style.animation = 'bmSpin 70s linear infinite'; stage.style.animationDelay = dl;
                    if (rev) stage.style.animationDirection = rev;
                    for (j = 0; j < ctrs.length; j++) {
                        ctrs[j].style.transition = ''; ctrs[j].style.transform = '';
                        ctrs[j].style.animation = 'bmSpinRev 70s linear infinite'; ctrs[j].style.animationDelay = dl;
                        if (rev) ctrs[j].style.animationDirection = rev;
                    }
                    return true;
                }
                var base = -i * 90, target = base + 360 * Math.round((th - base) / 360);
                var tr = 'transform 1s cubic-bezier(.22,.61,.36,1)';
                stage.style.transition = tr; stage.style.transform = 'translate(-50%, -50%) rotate(' + target + 'deg)';
                for (j = 0; j < ctrs.length; j++) { ctrs[j].style.transition = tr; ctrs[j].style.transform = 'rotate(' + (-target) + 'deg)'; }
                cab.classList.add('bm-focus'); w.classList.add('bm-wheel-focus-' + i);
                return true;
            }
                        /* ═══ 10 / V7 — CONNEXION : séquence trou → texte de gauche → carte de droite (pilotée par le temps) ═══ */
            function loginStage() {
                if (RED || LOW) return;
                var sec = id('login-section'), gw = id('portal-gateway'), wrap = id('login-card-wrapper');
                if (!sec || !gw || !wrap) return;
                var split = wrap.querySelector('.login-split');
                var L = split ? split.children[0] : null, R = split ? split.children[1] : null;
                if (!L || !R) return;
                var hole = document.createElement('div');
                hole.className = 'bm-lhole'; hole.setAttribute('aria-hidden', 'true');
                gw.insertBefore(hole, gw.firstChild);
                sec.classList.add('bm-stage');
                var started = false;
                function cen(el) {
                    var x = 0, y = 0, n = el;
                    while (n && n !== gw) { x += n.offsetLeft; y += n.offsetTop; n = n.offsetParent; }
                    return n === gw ? { x: x + el.offsetWidth / 2, y: y + el.offsetHeight / 2 } : null;
                }
                function k01(x) { return x < 0 ? 0 : (x > 1 ? 1 : x); }
                function done() {
                    sec.style.setProperty('--lp', '1'); sec.style.setProperty('--rp', '1'); sec.style.setProperty('--lho', '0');
                    sec.classList.add('bm-stage-done');
                }
                function run() {
                    if (started) return;
                    started = true;
                    var c = cen(split), a = cen(L), b = cen(R);
                    if (!c || !a || !b) { done(); return; }
                    hole.style.left = c.x.toFixed(0) + 'px'; hole.style.top = c.y.toFixed(0) + 'px';
                    L.style.setProperty('--lx', (c.x - a.x).toFixed(0) + 'px'); L.style.setProperty('--ly', (c.y - a.y).toFixed(0) + 'px');
                    R.style.setProperty('--rx', (c.x - b.x).toFixed(0) + 'px'); R.style.setProperty('--ry', (c.y - b.y).toFixed(0) + 'px');
                    var T = 2700, t0 = 0;
                    function f(now) {
                        if (!t0) t0 = now;
                        var el = now - t0;
                        sec.style.setProperty('--lp', k01((el - 300) / 1100).toFixed(3));
                        sec.style.setProperty('--rp', k01((el - 950) / 1250).toFixed(3));
                        sec.style.setProperty('--lho', Math.min(k01(el / 450), k01((T - el) / 600)).toFixed(3));
                        sec.style.setProperty('--lt', k01(el / T).toFixed(3));
                        if (el < T) requestAnimationFrame(f); else done();
                    }
                    requestAnimationFrame(f);
                }
                function check() { if (wrap.classList.contains('portal-open')) run(); }
                try { new MutationObserver(check).observe(wrap, { attributes: true, attributeFilter: ['class'] }); } catch (e) { done(); return; }
                check();
            }
                        /* ═══ 11 / V9 — nav (lampe glissante + CTA) et enveloppe de contact ═══ */
            function navMode() {
                var box = document.querySelector('#top-nav .nav-links-modern');
                var cta = document.querySelector('#top-nav .nav-cta-pill');
                if (!box) return;
                var lamp = document.createElement('span');
                lamp.className = 'nav-lamp'; lamp.setAttribute('aria-hidden', 'true');
                box.insertBefore(lamp, box.firstChild);
                box.classList.add('nav-lamp-on');
                var lb = document.querySelector('.lang-bar');
                if (lb && !lb.querySelector('.lang-globe')) {
                    var gl = document.createElement('span');
                    gl.className = 'lang-globe'; gl.setAttribute('aria-hidden', 'true');
                    gl.innerHTML = '<svg viewBox="0 0 24 24" width="22" height="22"><defs><linearGradient id="bmGg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color=BAC("#fff3b8")/><stop offset=".55" stop-color=BAC("#e1cd5e")/><stop offset="1" stop-color=BAC("#9a7a22")/></linearGradient><radialGradient id="bmGf" cx=".35" cy=".3" r=".85"><stop offset="0" stop-color=BAC("#6fb4ff") stop-opacity=".55"/><stop offset=".6" stop-color=BAC("#12306a") stop-opacity=".35"/><stop offset="1" stop-color=BAC("#050d1e") stop-opacity=".5"/></radialGradient></defs>' +
                        '<circle cx="12" cy="12" r="8.6" fill="url(#bmGf)" stroke="url(#bmGg)" stroke-width="1.4"/>' +
                        '<g fill="none" stroke="url(#bmGg)" stroke-width=".95" stroke-linecap="round"><ellipse class="bm-mer" cx="12" cy="12" rx="4.4" ry="8.6"/><ellipse class="bm-mer bm-mer2" cx="12" cy="12" rx="4.4" ry="8.6"/><path d="M3.9 8.9h16.2M3.9 15.1h16.2" opacity=".85"/><path d="M12 3.4v17.2" opacity=".65"/></g>' +
                        '<circle cx="12" cy="12" r="10.9" fill="none" stroke=BAC("rgba(225,205,94,.4)") stroke-width=".55" stroke-dasharray="1.2 2.6"/>' +
                        '<g class="bm-orb"><circle cx="12" cy="1.1" r="1.2" fill=BAC("#fff6c8")/></g></svg>';
                    lb.insertBefore(gl, lb.firstChild);
                }
                var links = box.querySelectorAll('.nav-link-item'), hov = null;
                function place(el, dim) {
                    if (!el || !el.offsetWidth) { lamp.style.opacity = '0'; return; }
                    lamp.style.width = el.offsetWidth + 'px';
                    lamp.style.transform = 'translateX(' + el.offsetLeft + 'px)';
                    lamp.style.opacity = dim ? '.65' : '1';
                }
                function act() { return box.querySelector('.nav-link-item.nav-active:not([data-nav="login-section"])'); }
                function sync() {
                    place(hov || act(), !!hov);
                    var lg = box.querySelector('[data-nav="login-section"]');
                    if (cta && lg) cta.classList.toggle('nav-cta-active', lg.classList.contains('nav-active'));
                }
                for (var i = 0; i < links.length; i++) {
                    links[i].addEventListener('mouseenter', function () { hov = this; sync(); });
                    links[i].addEventListener('mouseleave', function () { hov = null; sync(); });
                }
                try { new MutationObserver(sync).observe(box, { attributes: true, attributeFilter: ['class'], subtree: true }); } catch (e) {}
                window.addEventListener('resize', sync, { passive: true });
                window.addEventListener('load', sync);
                setTimeout(sync, 300);
            }
            function mailMode() {
                var L = (function () { var g = String(window.ADM_LANG || document.documentElement.lang || 'fr').slice(0, 2); return g === 'ar' || g === 'en' ? g : 'fr'; })();
                var T = {
                    fr: { title: 'Écrire au support', sub: 'Un souci pour vous connecter ? Décrivez-le, l\u2019administrateur vous répond.', contact: 'Votre identifiant ou e-mail (facultatif)', msg: 'Votre message\u2026', attach: 'Joindre une image', shot: 'Capturer l\u2019écran', hint: 'ou collez une capture (Ctrl+V)', send: 'Sceller et envoyer', sending: 'Envoi\u2026', close: 'Fermer', rm: 'Retirer', big: 'Image trop lourde (8 Mo max).', okT: 'Message envoyé', ok: 'L\u2019administrateur a bien reçu votre demande.', fb: 'Envoi direct indisponible : votre messagerie s\u2019ouvre (joignez l\u2019image à la main).', cap: 'Capture impossible ici : collez une image (Ctrl+V) ou joignez un fichier.', subj: 'Support Portail BA' },
                    en: { title: 'Write to support', sub: 'Trouble signing in? Describe it and the administrator will reply.', contact: 'Your username or e-mail (optional)', msg: 'Your message\u2026', attach: 'Attach an image', shot: 'Capture screen', hint: 'or paste a screenshot (Ctrl+V)', send: 'Seal and send', sending: 'Sending\u2026', close: 'Close', rm: 'Remove', big: 'Image too large (8 MB max).', okT: 'Message sent', ok: 'The administrator has received your request.', fb: 'Direct sending unavailable: your mail app is opening (attach the image manually).', cap: 'Capture unavailable here: paste an image (Ctrl+V) or attach a file.', subj: 'Portail BA support' },
                    ar: { title: 'مراسلة الدعم', sub: 'هل تواجه مشكلة في تسجيل الدخول؟ صف المشكلة وسيردّ عليك المسؤول.', contact: 'معرّفك أو بريدك الإلكتروني (اختياري)', msg: 'رسالتك\u2026', attach: 'إرفاق صورة', shot: 'التقاط الشاشة', hint: 'أو الصق لقطة (Ctrl+V)', send: 'ختم وإرسال', sending: 'جارٍ الإرسال\u2026', close: 'إغلاق', rm: 'إزالة', big: 'الصورة كبيرة جدًا (8 م.ب كحد أقصى).', okT: 'تم إرسال الرسالة', ok: 'استلم المسؤول طلبك.', fb: 'الإرسال المباشر غير متاح: سيُفتح بريدك (أرفق الصورة يدويًا).', cap: 'التقاط الشاشة غير متاح هنا: الصق صورة (Ctrl+V) أو أرفق ملفًا.', subj: 'دعم بوابة BA' }
                }[L];
                var root = null, lcEl, st, ta, ci, sendB, prev, pimg, pname, fi, cnt, blob = null, busy = false, isOpen = false, mailTo = 'support@portailba.dz', lastFocus = null;
                var ICON_C = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 8V6a2 2 0 0 1 2-2h2M16 4h2a2 2 0 0 1 2 2v2M20 16v2a2 2 0 0 1-2 2h-2M8 20H6a2 2 0 0 1-2-2v-2"/><circle cx="12" cy="12" r="3"/></svg>';
                var ICON_A = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M21 12.5 12.7 20.8a5 5 0 0 1-7-7l8.6-8.6a3.4 3.4 0 0 1 4.8 4.8l-8.6 8.6a1.7 1.7 0 0 1-2.4-2.4l7.9-7.9"/></svg>';
                var ICON_S = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 11 21 3l-8 18-2.5-7.5L3 11z"/></svg>';
                function esc(x) { return String(x).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/"/g, '&quot;'); }
                function build() {
                    root = document.createElement('div');
                    root.className = 'bmm'; root.setAttribute('role', 'dialog'); root.setAttribute('aria-modal', 'true'); root.setAttribute('aria-label', T.title);
                    if (L === 'ar') root.setAttribute('dir', 'rtl');
                    root.innerHTML =
                        '<div class="bmm-stage"><div class="bmm-fly"><div class="bmm-env"><div class="bmm-back"></div>' +
                        '<div class="bmm-flap"><div class="bmm-ff"><svg viewBox="0 0 100 62" preserveAspectRatio="none" aria-hidden="true"><defs><linearGradient id="bmmFg" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color=BAC("#1a3d75")/><stop offset="1" stop-color=BAC("#0b1f40")/></linearGradient></defs><polygon points="0,0 100,0 50,62" fill="url(#bmmFg)"/><polyline points="0,0 50,62 100,0" fill="none" stroke=BAC("rgba(225,205,94,.75)") stroke-width="1.4" vector-effect="non-scaling-stroke"/></svg><span class="bmm-seal"><i></i>BA</span></div>' +
                        '<div class="bmm-fb"><svg viewBox="0 0 100 62" preserveAspectRatio="none" aria-hidden="true"><defs><pattern id="bmmLin" width="6" height="6" patternUnits="userSpaceOnUse" patternTransform="rotate(45)"><rect width="6" height="6" fill=BAC("#061226")/><path d="M0 3h6M3 0v6" stroke=BAC("rgba(225,205,94,.16)") stroke-width=".5"/></pattern></defs><polygon points="0,62 100,62 50,0" fill="url(#bmmLin)"/><polyline points="0,62 50,0 100,62" fill="none" stroke=BAC("rgba(225,205,94,.55)") stroke-width="1.2" vector-effect="non-scaling-stroke"/></svg></div></div>' +
                        '<div class="bmm-lw"><div class="bmm-letter"><div class="bmm-lc">' +
                        '<div class="bmm-h"><span class="bmm-mono">BA</span><b>' + esc(T.title) + '</b><button type="button" class="bmm-x" aria-label="' + esc(T.close) + '">\u2715</button></div>' +
                        '<p class="bmm-sub">' + esc(T.sub) + '</p>' +
                        '<input class="bmm-in" type="text" maxlength="120" autocomplete="off" placeholder="' + esc(T.contact) + '"/>' +
                        '<textarea class="bmm-ta" maxlength="2000" placeholder="' + esc(T.msg) + '"></textarea><div class="bmm-cnt">0 / 2000</div>' +
                        '<div class="bmm-row"><button type="button" class="bmm-btn bmm-at">' + ICON_A + esc(T.attach) + '</button><button type="button" class="bmm-btn bmm-cp">' + ICON_C + esc(T.shot) + '</button><span class="bmm-hint">' + esc(T.hint) + '</span></div>' +
                        '<div class="bmm-prev"><img alt=""/><span></span><button type="button" class="bmm-x bmm-rm" aria-label="' + esc(T.rm) + '">\u2715</button></div>' +
                        '<input class="bmm-file" type="file" accept="image/*" style="display:none"/>' +
                        '<button type="button" class="bmm-btn bmm-send" disabled="disabled">' + ICON_S + '<span>' + esc(T.send) + '</span></button>' +
                        '</div></div></div>' +
                        '<div class="bmm-pocket"><svg viewBox="0 0 100 100" preserveAspectRatio="none" aria-hidden="true"><defs><linearGradient id="bmmPg" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color=BAC("#14305e")/><stop offset="1" stop-color=BAC("#091a36")/></linearGradient></defs><polygon points="0,0 50,62 100,0 100,100 0,100" fill="url(#bmmPg)" stroke=BAC("rgba(225,205,94,.5)") stroke-width="1.2" vector-effect="non-scaling-stroke"/><polyline points="0,100 50,62 100,100" fill="none" stroke=BAC("rgba(225,205,94,.22)") stroke-width="1" vector-effect="non-scaling-stroke"/></svg>' +
                        '<div class="bmm-addr"><i></i><i></i><i></i></div>' +
                        '<svg class="bmm-pm" viewBox="0 0 100 100" aria-hidden="true"><defs><path id="bmmPmP" d="M50 50m-37 0a37 37 0 1 1 74 0a37 37 0 1 1-74 0"/></defs><circle cx="50" cy="50" r="46" fill="none" stroke=BAC("#e1cd5e") stroke-width="2"/><circle cx="50" cy="50" r="28" fill="none" stroke=BAC("#e1cd5e") stroke-width="1"/><text font-size="9.5" font-family="Rajdhani, sans-serif" font-weight="700" letter-spacing="3" fill=BAC("#e1cd5e")><textPath href="#bmmPmP">PORTAIL BA \u2022 SUPPORT \u2022</textPath></text><text x="50" y="56" text-anchor="middle" font-size="17" font-family="Playfair Display, serif" font-weight="700" fill=BAC("#e1cd5e")>BA</text></svg></div>' +
                        '</div></div></div>';
                    document.body.appendChild(root);
                    st = root.querySelector('.bmm-stage'); lcEl = root.querySelector('.bmm-lc'); ta = root.querySelector('.bmm-ta'); ci = root.querySelector('.bmm-in');
                    sendB = root.querySelector('.bmm-send'); prev = root.querySelector('.bmm-prev'); pimg = prev.querySelector('img'); pname = prev.querySelector('span');
                    fi = root.querySelector('.bmm-file'); cnt = root.querySelector('.bmm-cnt');
                    root.addEventListener('mousedown', function (e) { if (e.target === root) closeSeq(false); });
                    root.querySelector('.bmm-h .bmm-x').addEventListener('click', function () { closeSeq(false); });
                    root.querySelector('.bmm-at').addEventListener('click', function () { fi.click(); });
                    root.querySelector('.bmm-cp').addEventListener('click', capture);
                    root.querySelector('.bmm-rm').addEventListener('click', function () { setBlob(null); });
                    fi.addEventListener('change', function () { if (fi.files && fi.files[0]) fromFile(fi.files[0]); fi.value = ''; });
                    ta.addEventListener('input', refresh); ci.addEventListener('input', refresh);
                    root.addEventListener('paste', function (e) {
                        var it = (e.clipboardData && e.clipboardData.items) || [];
                        for (var i = 0; i < it.length; i++) if (it[i].type && it[i].type.indexOf('image/') === 0) { var f = it[i].getAsFile(); if (f) { e.preventDefault(); fromFile(f); return; } }
                    });
                    sendB.addEventListener('click', send);
                }
                function fit() {
                    if (!root || !st || !lcEl) return;
                    var envH = st.querySelector('.bmm-env').offsetHeight || 280;
                    var avail = window.innerHeight - 40 - envH * 0.45;
                    st.style.setProperty('--HL', Math.max(300, Math.min(Math.max(lcEl.offsetHeight, lcEl.scrollHeight) + 14, avail)).toFixed(0) + 'px');
                }
                function refresh() {
                    cnt.textContent = ta.value.length + ' / 2000';
                    if (!busy) sendB.disabled = !(ta.value.replace(/\s/g, '').length >= 5 || blob);
                }
                function setBlob(b, name) {
                    blob = b;
                    if (pimg.getAttribute('data-u')) { try { URL.revokeObjectURL(pimg.getAttribute('data-u')); } catch (e) {} }
                    if (b) { var u = URL.createObjectURL(b); pimg.src = u; pimg.setAttribute('data-u', u); pname.textContent = name || 'image.jpg'; prev.classList.add('on'); }
                    else { pimg.removeAttribute('src'); pimg.removeAttribute('data-u'); prev.classList.remove('on'); }
                    fit(); refresh();
                }
                function shrink(src, w, h, name) {
                    var m = 1600, k = Math.min(1, m / Math.max(w, h)), c = document.createElement('canvas');
                    c.width = Math.max(1, Math.round(w * k)); c.height = Math.max(1, Math.round(h * k));
                    var x = c.getContext('2d'); x.fillStyle = '#fff'; x.fillRect(0, 0, c.width, c.height); x.drawImage(src, 0, 0, c.width, c.height);
                    c.toBlob(function (b) { if (b) setBlob(b, name); }, 'image/jpeg', 0.85);
                }
                function toast(t, a, b) { try { if (typeof showToast === 'function') showToast(t, a, b, 6500); } catch (e) {} }
                function fromFile(f) {
                    if (!f || f.size > 8 * 1024 * 1024) { toast('warning', T.title, T.big); return; }
                    var u = URL.createObjectURL(f), im = new Image();
                    im.onload = function () { shrink(im, im.naturalWidth, im.naturalHeight, f.name || 'image.jpg'); URL.revokeObjectURL(u); };
                    im.onerror = function () { URL.revokeObjectURL(u); };
                    im.src = u;
                }
                function capture() {
                    var md = navigator.mediaDevices;
                    if (!md || !md.getDisplayMedia) { toast('warning', T.title, T.cap); return; }
                    root.classList.add('hide');
                    md.getDisplayMedia({ video: true, audio: false, preferCurrentTab: true }).then(function (stream) {
                        var v = document.createElement('video'); v.muted = true; v.srcObject = stream;
                        v.onloadedmetadata = function () {
                            v.play();
                            setTimeout(function () {
                                try { shrink(v, v.videoWidth, v.videoHeight, 'capture.jpg'); } catch (e) {}
                                stream.getTracks().forEach(function (t) { t.stop(); });
                                setTimeout(function () { root.classList.remove('hide'); }, 120);
                            }, 450);
                        };
                    }).catch(function () { root.classList.remove('hide'); toast('warning', T.title, T.cap); });
                }
                function open(addr) {
                    if (isOpen) return;
                    if (addr) mailTo = addr;
                    if (!root) build();
                    isOpen = true; busy = false; lastFocus = document.activeElement;
                    ta.value = ''; ci.value = ''; setBlob(null);
                    st.className = 'bmm-stage';
                    root.classList.add('on'); fit();
                    void root.offsetWidth;
                    root.classList.add('show');
                    setTimeout(function () { st.classList.add('s-flap'); }, 520);
                    setTimeout(function () { st.classList.add('s-flapz'); }, 1080);
                    setTimeout(function () { st.classList.add('s-rise'); }, 1180);
                    setTimeout(function () { fit(); st.classList.add('s-ready'); try { ta.focus(); } catch (e) {} }, 3000);
                }
                function closeSeq(sent) {
                    if (!isOpen || st.classList.contains('s-closing')) return;
                    st.classList.add('s-closing'); st.classList.remove('s-ready');
                    st.classList.remove('s-rise');
                    setTimeout(function () { st.classList.remove('s-flap'); }, 800);
                    setTimeout(function () { st.classList.remove('s-flapz'); }, 1400);
                    setTimeout(function () { st.classList.add('s-stamp'); }, 2050);
                    setTimeout(function () { st.classList.add(sent ? 's-fly' : 's-sink'); root.classList.remove('show'); }, 3500);
                    setTimeout(function () { root.classList.remove('on'); st.className = 'bmm-stage'; isOpen = false; busy = false; try { if (lastFocus && lastFocus.focus) lastFocus.focus(); } catch (e) {} }, sent ? 5300 : 4500);
                }
                function endpoint() {
                    if (window.BM_SUPPORT_ENDPOINT) return window.BM_SUPPORT_ENDPOINT;
                    var m = location.pathname.match(/^\/[^\/]+/);
                    return ((m && m[0].indexOf('.') < 0) ? m[0] : '') + '/api/support/contact';
                }
                function send() {
                    if (busy || sendB.disabled) return;
                    busy = true; sendB.disabled = true; sendB.querySelector('span').textContent = T.sending;
                    var msg = ta.value.trim(), who = ci.value.trim();
                    var fd = new FormData();
                    fd.append('message', msg); fd.append('contact', who); fd.append('page', location.href);
                    fd.append('lang', L); fd.append('userAgent', navigator.userAgent);
                    if (blob) fd.append('image', blob, 'capture.jpg');
                    var h = {}, c1 = document.querySelector('meta[name="_csrf"]'), c2 = document.querySelector('meta[name="_csrf_header"]');
                    if (c1 && c2) h[c2.getAttribute('content')] = c1.getAttribute('content');
                    function ok() { sendB.querySelector('span').textContent = T.send; closeSeq(true); toast('success', T.okT, T.ok); }
                    function fallback() {
                        var body = msg + (who ? '\n\n' + who : '') + '\n\n' + location.href;
                        sendB.querySelector('span').textContent = T.send;
                        toast('warning', T.title, T.fb);
                        closeSeq(true);
                        setTimeout(function () { window.location.href = 'mailto:' + mailTo + '?subject=' + encodeURIComponent(T.subj) + '&body=' + encodeURIComponent(body); }, 900);
                    }
                    try {
                        fetch(endpoint(), { method: 'POST', body: fd, headers: h, credentials: 'same-origin' })
                            .then(function (r) { if (!r.ok) throw new Error('http ' + r.status); ok(); })
                            .catch(fallback);
                    } catch (e) { fallback(); }
                }
                document.addEventListener('click', function (e) {
                    var a = e.target && e.target.closest ? e.target.closest('#supportPopover a.support-contact-row[href^="mailto:"]') : null;
                    if (!a) return;
                    e.preventDefault();
                    try { if (typeof closeSupportPopover === 'function') closeSupportPopover(); } catch (x) {}
                    open(a.getAttribute('href').replace(/^mailto:/, '').split('?')[0]);
                }, true);
                document.addEventListener('keydown', function (e) { if (isOpen && e.key === 'Escape') closeSeq(false); });
                window.addEventListener('resize', function () { if (isOpen) fit(); }, { passive: true });
                window.bmOpenMail = open;
            }
                        /* clic nav « Statistiques » / « Parcours » : on se place au début de la section et la séquence se joue seule
               (l'utilisateur reprend la main dès qu'il scrolle, touche une touche ou clique) */
            function pinPlay() {
                var T = 76, cur = null;
                function stop() { if (cur) { cur.stop = true; cur = null; } }
                ['wheel', 'touchstart', 'mousedown', 'keydown'].forEach(function (ev) { window.addEventListener(ev, stop, { passive: true }); });
                function eo(t) { return 1 - Math.pow(1 - t, 3); }
                function eio(t) { return t < .5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2; }
                function play(sid, dur) {
                    var sec = id(sid), P = bmPinMeta[sid];
                    if (!sec || !P || !P.D) return false;
                    stop();
                    var y0 = window.pageYOffset, y1 = sec.getBoundingClientRect().top + y0 + P.padT - T, y2 = y1 + P.D * 0.97;
                    var lead = Math.abs(y1 - y0) > 4 ? Math.min(1000, 300 + Math.abs(y1 - y0) / 5) : 0;
                    var tk = { stop: false }, t0 = 0; cur = tk;
                    function f(now) {
                        if (tk.stop) return;
                        if (!t0) t0 = now;
                        var e = now - t0, y;
                        if (e < lead) y = y0 + (y1 - y0) * eo(e / lead);
                        else y = y1 + (y2 - y1) * eio(Math.min(1, (e - lead) / dur));
                        window.scrollTo({ top: y, behavior: 'instant' });
                        if (e - lead < dur) requestAnimationFrame(f); else cur = null;
                    }
                    requestAnimationFrame(f);
                    return true;
                }
                document.addEventListener('click', function (e) {
                    var a = e.target && e.target.closest ? e.target.closest('a[href="#stats-section"], a[href="#process-section"], a[href="#features-section"]') : null;
                    if (!a) return;
                    var sid = a.getAttribute('href').slice(1);
                    if (play(sid, sid === 'stats-section' ? 4300 : (sid === 'features-section' ? 6200 : 3700))) { e.preventDefault(); e.stopPropagation(); }
                }, true);
            }
                        /* la roue n'a de sens qu'en ≥ 900px : on bascule à chaud (redimensionnement) vers la timeline, et inversement */
            function wheelResponsive() {
                if (RED || LOW) return;
                var mq = null;
                try { mq = window.matchMedia('(min-width: 900px)'); } catch (e) { return; }
                var psec = id('process-section'), box = psec ? psec.querySelector('.process-steps') : null;
                if (!box) return;
                var held = null;
                function clearFocus() {
                    psec.classList.remove('bm-wheel-focus-0', 'bm-wheel-focus-1', 'bm-wheel-focus-2', 'bm-wheel-focus-3');
                    var cs = psec.querySelectorAll('.bm-cabin');
                    for (var i = 0; i < cs.length; i++) cs[i].classList.remove('bm-focus');
                }
                function off() {
                    if (!psec.classList.contains('bm-wheel')) return;
                    var stage = box.querySelector('.bm-wheel-stage'), rails = box.querySelector('.bm-rails'), axle = box.querySelector('.bm-axle');
                    if (!stage) return;
                    var ctrs = [].slice.call(stage.querySelectorAll('.bm-counter')), steps = [];
                    for (var i = 0; i < ctrs.length; i++) { var st = ctrs[i].querySelector('.process-step'); if (st) steps.push(st); }
                    clearFocus();
                    stage.style.cssText = ''; for (i = 0; i < ctrs.length; i++) ctrs[i].style.cssText = '';
                    for (i = 0; i < steps.length; i++) box.appendChild(steps[i]);
                    held = { stage: stage, rails: rails, axle: axle, ctrs: ctrs };
                    [stage, rails, axle].forEach(function (n) { if (n && n.parentNode) n.parentNode.removeChild(n); });
                    psec.classList.remove('bm-wheel', 'bm-build', 'bm-wheel-paused');
                    processBuild();
                }
                function on() {
                    if (psec.classList.contains('bm-wheel')) return;
                    psec.classList.remove('bm-seq');
                    box.classList.remove('has-active');
                    var ss = box.querySelectorAll('.process-step');
                    for (var i = 0; i < ss.length; i++) ss[i].classList.remove('is-active');
                    if (held) {
                        var steps = [].slice.call(box.querySelectorAll(':scope > .process-step'));
                        for (i = 0; i < held.ctrs.length && i < steps.length; i++) held.ctrs[i].appendChild(steps[i]);
                        if (held.rails) box.appendChild(held.rails);
                        if (held.axle) box.appendChild(held.axle);
                        box.appendChild(held.stage);
                        psec.classList.add('bm-wheel');
                        held = null;
                    } else { wheelMode(); }
                    processBuild();
                }
                function sync() { if (mq.matches) on(); else off(); }
                try { if (mq.addEventListener) mq.addEventListener('change', sync); else if (mq.addListener) mq.addListener(sync); } catch (e) {}
                sync();
            }
                        /* ═══ 12 / V14 — titre : composition lettre par lettre ; réseau : relief 3D + respiration ═══ */
            function heroText() {
                if (RED || LOW) return;
                var de = document.documentElement;
                if (de.getAttribute('dir') === 'rtl' || /^ar/i.test(de.lang || '')) return;
                var h1 = id('title-text');
                var lines = h1 ? h1.querySelectorAll('.hero-l1, .hero-l2') : [];
                if (!h1 || !lines.length || h1.classList.contains('hero-split')) return;
                var p = document.querySelector('.hero-row > div:first-child > p');
                var seed = 11; function rnd() { seed = (seed * 16807) % 2147483647; return (seed - 1) / 2147483646; }
                h1.setAttribute('aria-label', [].map.call(lines, function (l) { return l.textContent.replace(/\s+/g, ' ').trim(); }).join(' '));
                var chars = [], idx = 0;
                [].forEach.call(lines, function (line) {
                    var txt = line.textContent; line.textContent = '';
                    txt.split(/(\s+)/).forEach(function (tok) {
                        if (!tok) return;
                        if (/^\s+$/.test(tok)) { line.appendChild(document.createTextNode(' ')); return; }
                        var w = document.createElement('span'); w.className = 'hw';
                        Array.from(tok).forEach(function (chr) {
                            var c = document.createElement('span');
                            c.className = 'ch'; c.setAttribute('aria-hidden', 'true'); c.textContent = chr;
                            c.style.setProperty('--i', idx);
                            c.style.setProperty('--dx', ((rnd() - 0.5) * 340).toFixed(0) + 'px');
                            c.style.setProperty('--dy', ((rnd() - 0.5) * 230 - 24).toFixed(0) + 'px');
                            c.style.setProperty('--r', ((rnd() - 0.5) * 120).toFixed(0) + 'deg');
                            c.style.setProperty('--s', (0.3 + rnd() * 1.6).toFixed(2));
                            c.style.setProperty('--d', (idx * 34 + rnd() * 150).toFixed(0) + 'ms');
                            w.appendChild(c); chars.push(c); idx++;
                        });
                        line.appendChild(w);
                    });
                });
                h1.classList.add('hero-split');
                if (p && !p.children.length) {
                    var t = p.textContent.replace(/\s+/g, ' ').trim(); p.textContent = '';
                    t.split(' ').forEach(function (wd, k) {
                        var sp = document.createElement('span'); sp.className = 'hw2'; sp.textContent = wd;
                        sp.style.setProperty('--d', (k * 36) + 'ms');
                        p.appendChild(sp); p.appendChild(document.createTextNode(' '));
                    });
                    p.classList.add('hero-words');
                }
                function bind() {
                    var col = h1.parentElement, R = 130, raf = 0, ex = -9999, ey = -9999;
                    try { if (!(window.matchMedia && matchMedia('(hover: hover)').matches)) return; } catch (e) { return; }
                    function frame() {
                        raf = 0;
                        var rects = [], k;
                        for (k = 0; k < chars.length; k++) rects.push(chars[k].getBoundingClientRect());
                        for (k = 0; k < chars.length; k++) {
                            var c = chars[k], r = rects[k];
                            var cx = r.left + r.width / 2 - (c._px || 0), cy = r.top + r.height / 2 - (c._py || 0);
                            var dx = cx - ex, dy = cy - ey, d = Math.sqrt(dx * dx + dy * dy) || 1;
                            var f = d < R ? Math.pow(1 - d / R, 2) : 0;
                            c._px = dx / d * f * 40; c._py = dy / d * f * 40;
                            c.style.setProperty('--px', c._px.toFixed(1) + 'px'); c.style.setProperty('--py', c._py.toFixed(1) + 'px');
                            c.style.setProperty('--pr', (dx / d * f * 22).toFixed(1) + 'deg');
                        }
                    }
                    col.addEventListener('pointermove', function (e) { ex = e.clientX; ey = e.clientY; if (!raf) raf = requestAnimationFrame(frame); }, { passive: true });
                    col.addEventListener('pointerleave', function () { ex = ey = -9999; if (!raf) raf = requestAnimationFrame(frame); });
                }
                function wave() { h1.classList.add('hero-wave'); setTimeout(function () { h1.classList.remove('hero-wave'); }, 2400); }
                setTimeout(function () {
                    h1.classList.add('hero-go');
                    setTimeout(function () { if (p) p.classList.add('hero-go'); }, 1000);
                    setTimeout(function () {
                        h1.classList.add('hero-live'); wave(); bind();
                        setInterval(function () { if (!document.hidden && h1.getBoundingClientRect().bottom > 0) wave(); }, 14000);
                    }, 2900);
                }, 1500);
            }
            function heroFx() {
                var vis = document.querySelector('.hero-visual'), wrap = vis ? vis.querySelector('.net-wrap') : null;
                if (!wrap) return;
                [['net-sec', 0.9], ['net-ba', 1.9]].forEach(function (c) {
                    var n = wrap.querySelector('.' + c[0]);
                    if (n && !n.querySelector('.net-ripple')) {
                        var r = document.createElement('i');
                        r.className = 'net-ripple'; r.setAttribute('aria-hidden', 'true'); r.style.animationDelay = c[1] + 's';
                        n.appendChild(r);
                    }
                });
                if (!wrap.querySelector('.net-slab')) {
                    ['net-floor', 'net-slab s2', 'net-slab s1'].forEach(function (c) { var el = document.createElement('i'); el.className = c; el.setAttribute('aria-hidden', 'true'); wrap.insertBefore(el, wrap.firstChild); });
                }
                if (!wrap.querySelector('.net-scan')) { var sc = document.createElement('i'); sc.className = 'net-scan'; sc.setAttribute('aria-hidden', 'true'); wrap.appendChild(sc); }
                if (RED || LOW) return;
                var hover = false, pxn = 0, pyn = 0, cx = 0, cy = 0, shown = false, last = '', loop = 0, lt0 = 0, liftDone = false;
                wrap.style.setProperty('--zk', '0');
                function setv(k, v) { wrap.style.setProperty(k, v); }
                function tick(now) {
                    loop = 0;
                    if (!shown || document.hidden) return;
                    if (!lt0) lt0 = now;
                    var lk = Math.min(1, (now - lt0) / 1700);
                    if (lk < 1) { var q = lk - 1; setv('--zk', (1 + 2.70158 * q * q * q + 1.70158 * q * q).toFixed(3)); } else if (!liftDone) { liftDone = true; setv('--zk', '1'); }
                    var tx = hover ? pxn : Math.sin(now / 2400) * 0.9, ty = hover ? pyn : Math.cos(now / 3100) * 0.7;
                    cx += (tx - cx) * 0.07; cy += (ty - cy) * 0.07;
                    var key = cx.toFixed(3) + ',' + cy.toFixed(3);
                    if (key !== last) {
                        last = key;
                        setv('--tx', cx.toFixed(3)); setv('--ty', cy.toFixed(3));
                        setv('--gx', (50 + cx * 38).toFixed(1) + '%'); setv('--gy', (50 + cy * 38).toFixed(1) + '%');
                    }
                    loop = requestAnimationFrame(tick);
                }
                function start() { if (!loop && shown && !document.hidden) loop = requestAnimationFrame(tick); }
                try { new IntersectionObserver(function (en) { shown = en[0].isIntersecting; start(); }, { threshold: 0.05 }).observe(vis); } catch (e) { shown = true; start(); }
                document.addEventListener('visibilitychange', start);
                vis.addEventListener('pointermove', function (e) {
                    if (e.pointerType === 'touch') return;
                    var r = vis.getBoundingClientRect();
                    pxn = Math.max(-1, Math.min(1, ((e.clientX - r.left) / r.width - 0.5) * 2));
                    pyn = Math.max(-1, Math.min(1, ((e.clientY - r.top) / r.height - 0.5) * 2));
                    hover = true;
                }, { passive: true });
                vis.addEventListener('pointerleave', function () { hover = false; });
            }
                        /* ═══ 13 / V16 — banques : projecteur qui suit le pointeur ═══ */
            function banksFx() {
                if (RED || LOW) return;
                var g = document.querySelector('#banks-section .banks-grid');
                if (!g) return;
                var raf = 0, st = null;
                g.addEventListener('pointermove', function (e) {
                    if (e.pointerType === 'touch') return;
                    var card = e.target && e.target.closest ? e.target.closest('.bank-logo-card') : null;
                    if (!card) return;
                    st = { c: card, x: e.clientX, y: e.clientY };
                    if (raf) return;
                    raf = requestAnimationFrame(function () {
                        raf = 0;
                        var r = st.c.getBoundingClientRect(), nx = (st.x - r.left) / r.width, ny = (st.y - r.top) / r.height;
                        st.c.style.setProperty('--mx', (nx * 100).toFixed(0) + '%'); st.c.style.setProperty('--my', (ny * 100).toFixed(0) + '%');
                        st.c.style.setProperty('--rx', ((nx - 0.5) * 2).toFixed(2)); st.c.style.setProperty('--ry', ((ny - 0.5) * 2).toFixed(2));
                    });
                }, { passive: true });
            }
                        /* ═══ 14 / V18 — profondeur au scroll, annonce des titres, projecteurs de cartes ═══ */
            var bmGhosts = [], bmHosts = [];
            function bmTp(h) {
                var r = h.getBoundingClientRect(), vh = window.innerHeight || 800;
                var p = (vh * 0.94 - r.top) / (vh * 0.46 + Math.min(r.height, 500) * 0.18);
                h.style.setProperty('--tp', Math.max(0, Math.min(1, p)).toFixed(3));
            }
            function depthFx() {
                if (RED || LOW) return;
                var d = document.createElement('div');
                d.className = 'bm-depth'; d.setAttribute('aria-hidden', 'true');
                d.innerHTML = '<i class="d1"></i><i class="d2"></i><i class="d3"></i><i class="d4"></i><b class="bm-beam"></b>';
                document.body.insertBefore(d, document.body.firstChild);
                var last = window.pageYOffset || 0, vel = 0, raf = 0, lt = 0;
                function loop(now) {
                    raf = 0;
                    var tn = now || (window.performance ? performance.now() : Date.now()), dt = lt ? Math.max(8, tn - lt) : 16; lt = tn;
                    var y = window.pageYOffset || 0, dy = y - last; last = y;
                    vel += ((dy / dt) * 16.7 - vel) * (1 - Math.exp(-dt / 110));
                    d.style.setProperty('--o1', (y * 0.025 % 140).toFixed(1)); d.style.setProperty('--o2', (y * 0.06 % 220).toFixed(1));
                    d.style.setProperty('--o3', (y * 0.12 % 520).toFixed(1)); d.style.setProperty('--o4', (y * 0.5 % 410).toFixed(1));
                    d.style.setProperty('--av', Math.min(40, Math.abs(vel)).toFixed(2));
                    var dh = Math.max(1, (document.documentElement.scrollHeight || 1) - (window.innerHeight || 1));
                    d.style.setProperty('--by', (Math.min(1, Math.max(0, y / dh)) * ((window.innerHeight || 800) - 90) + 40).toFixed(1));
                    for (var i = 0; i < bmGhosts.length; i++) bmGhosts[i].style.setProperty('--sy', y.toFixed(0));
                    for (i = 0; i < bmHosts.length; i++) bmTp(bmHosts[i]);
                    if (Math.abs(vel) > 0.05 || dy) raf = requestAnimationFrame(loop); else { lt = 0; d.style.setProperty('--av', '0'); }
                }
                window.addEventListener('scroll', function () { if (!raf) raf = requestAnimationFrame(loop); }, { passive: true });
                loop();
            }
            function titleFx() {
                if (RED || LOW) return;
                var navs = document.querySelectorAll('a[data-nav]'), order = [], labels = {}, i;
                for (i = 0; i < navs.length; i++) {
                    var nid = navs[i].getAttribute('data-nav');
                    if (!nid || order.indexOf(nid) !== -1) continue;
                    var sp = navs[i].querySelector('span');
                    order.push(nid); labels[nid] = sp ? sp.textContent.replace(/\s+/g, ' ').trim() : nid;
                }
                function pad(n) { return (n < 10 ? '0' : '') + n; }
                var find = {
                    'stats-section': function (s) { return s.querySelector('.stats-stage'); },
                    'process-section': function (s) { return s.querySelector('.process-header'); },
                    'features-section': function (s) { return s.querySelector('.bm-feat-head') || s.firstElementChild; },
                    'banks-section': function (s) { return s.querySelector('.banks-header'); },
                    'security-section': function (s) {
                        var h = document.createElement('div'); h.className = 'bm-sec-head'; s.insertBefore(h, s.firstChild); return h;
                    }
                };
                var io = null, hosts = [];
                try { io = new IntersectionObserver(function (en) { en.forEach(function (e) { if (e.isIntersecting) { e.target.classList.add('bm-kin'); io.unobserve(e.target); } }); }, { threshold: 0.12 }); } catch (e) {}
                order.forEach(function (sid, k) {
                    var sec = id(sid), fn = find[sid];
                    if (!sec || !fn) return;
                    var host = fn(sec);
                    if (!host || host.classList.contains('bm-th')) return;
                    host.classList.add('bm-th');
                    host.setAttribute('data-kick', pad(k + 1) + '  \u2014  ' + labels[sid]);
                    var g = document.createElement('div');
                    g.className = 'bm-ghost'; g.setAttribute('aria-hidden', 'true'); g.textContent = labels[sid];
                    host.appendChild(g); bmGhosts.push(g); bmHosts.push(host); hosts.push({ g: g, h: host });
                    if (io) io.observe(host); else host.classList.add('bm-kin');
                });
                function measure() {
                    var y = window.pageYOffset || 0;
                    hosts.forEach(function (o) { o.g.style.setProperty('--gt', (o.h.getBoundingClientRect().top + y).toFixed(0)); o.g.style.setProperty('--sy', y.toFixed(0)); bmTp(o.h); });
                }
                measure();
                window.addEventListener('load', measure);
                window.addEventListener('resize', measure, { passive: true });
                setTimeout(measure, 1200);
            }
            function spotFx() {
                if (RED || LOW) return;
                var cards = document.querySelectorAll('.security-card');
                for (var i = 0; i < cards.length; i++) {
                    (function (c) {
                        c.addEventListener('pointermove', function (e) {
                            if (e.pointerType === 'touch') return;
                            var r = c.getBoundingClientRect();
                            c.style.setProperty('--mx', (e.clientX - r.left).toFixed(0) + 'px'); c.style.setProperty('--my', (e.clientY - r.top).toFixed(0) + 'px');
                        }, { passive: true });
                        c.addEventListener('pointerleave', function () { c.style.setProperty('--mx', '-300px'); c.style.setProperty('--my', '-300px'); });
                    })(cards[i]);
                }
            }
                        /* ═══ 15 / V19 — statistiques : icônes et jauges ═══ */
            function statsFx() {
                var sec = id('stats-section');
                if (!sec) return;
                var A = '<svg viewBox="0 0 24 24" aria-hidden="true">', Z = '</svg>';
                var ICO = {
                    doc: A + '<path d="M7 3h7l4 4v14H7z"/><path d="M14 3v4h4"/><path d="M12 17v-6M9.5 13.5 12 11l2.5 2.5"/>' + Z,
                    db: A + '<ellipse cx="12" cy="6" rx="7" ry="3"/><path d="M5 6v6c0 1.7 3.1 3 7 3s7-1.3 7-3V6"/><path d="M5 12v6c0 1.7 3.1 3 7 3s7-1.3 7-3v-6"/>' + Z,
                    bank: A + '<path d="M3 9.5 12 4l9 5.5"/><path d="M5 10.5v7.5M9.5 10.5v7.5M14.5 10.5v7.5M19 10.5v7.5"/><path d="M3 20.5h18"/>' + Z,
                    ok: A + '<circle cx="12" cy="12" r="9"/><path d="M8 12.5l3 3 5-6"/>' + Z,
                    ko: A + '<circle cx="12" cy="12" r="9"/><path d="M9 9l6 6M15 9l-6 6"/>' + Z
                };
                function add(el, k) {
                    if (!el || el.querySelector('.bm-ico')) return;
                    var sp = document.createElement('span');
                    sp.className = 'bm-ico'; sp.setAttribute('aria-hidden', 'true'); sp.innerHTML = ICO[k];
                    el.insertBefore(sp, el.firstChild);
                }
                var isl = sec.querySelectorAll('.hero-micro-row .island');
                add(isl[0], 'doc'); add(isl[2], 'db');
                var sc = sec.querySelectorAll('.stat-row .stat-card');
                add(sc[0], 'bank'); add(sc[1], 'ok'); add(sc[2], 'ko');
                for (var i = 0; i < sc.length; i++) {
                    if (sc[i].querySelector('.bm-ring')) continue;
                    var b = sc[i].querySelector('.bar-fill'), pct = b ? parseFloat(b.getAttribute('data-pct')) : NaN;
                    if (isNaN(pct)) pct = i === 0 ? 100 : 0;
                    var r = document.createElement('span');
                    r.className = 'bm-ring'; r.setAttribute('aria-hidden', 'true');
                    r.style.setProperty('--pct', Math.max(0, Math.min(100, pct)).toFixed(1));
                    sc[i].appendChild(r);
                }
            }
            function safe(fn) { try { fn(); } catch (e) { if (window.console && window.console.warn) window.console.warn('BM', e); } }

            function boot() {

                setTimeout(function () {

                    safe(netMode); safe(railMode); safe(wheelMode); safe(processBuild); safe(wheelResponsive); safe(pinMode); safe(pinPlay); safe(irisMode); safe(loginStage); safe(navMode); safe(mailMode); safe(heroText); safe(heroFx); safe(banksFx); safe(statsFx); safe(depthFx); safe(titleFx); safe(spotFx); safe(holeMode); safe(composer);

                }, 40);

            }

            if (document.readyState === 'loading') {

                document.addEventListener('DOMContentLoaded', boot);

            } else {

                boot();

            }

            return { wheel: wheelMode, compose: composer, vault: irisMode };

        }());

        

