(function () {
    'use strict';

    /* Duree d'affichage : SOURCE UNIQUE. Elle est poussee dans le CSS (--wb-dur) au demarrage,
       la barre de progression et le minuteur restent donc toujours synchronises. */
    var DURATION = 6000;

    var REDUCED = !!(window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches);

    /* ── PARTICULES (or / teal du portail — aucun orange) ─────────────── */
    var COLORS = ['212,175,55', '46,204,143', '240,220,120', '255,255,255'];

    function launchParticles(canvas, container) {
        if (!canvas || !canvas.getContext || REDUCED) { return { stop: function () {}, burst: function () {} }; }
        var ctx   = canvas.getContext('2d');
        var W = 0, H = 0, alive = true;
        var mouse = { x: -999, y: -999 };
        var pts = [], sparks = [];

        function resize() {
            var dpr = Math.min(window.devicePixelRatio || 1, 2);   /* net sur ecrans HiDPI */
            W = container.offsetWidth;
            H = container.offsetHeight;
            canvas.width  = Math.round(W * dpr);
            canvas.height = Math.round(H * dpr);
            ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
        }
        resize();
        window.addEventListener('resize', resize);

        function onMove(e) {
            var r = canvas.getBoundingClientRect();
            mouse.x = e.clientX - r.left;
            mouse.y = e.clientY - r.top;
        }
        function onLeave() { mouse.x = mouse.y = -999; }
        container.addEventListener('mousemove', onMove);
        container.addEventListener('mouseleave', onLeave);

        function P() { this.init(true); }
        P.prototype.init = function (first) {
            this.x  = Math.random() * W;
            this.y  = first ? Math.random() * H : H + Math.random() * 30;
            this.r  = Math.random() * 1.7 + 0.5;
            this.vy = -(Math.random() * 0.45 + 0.18);
            this.vx = (Math.random() - 0.5) * 0.22;
            this.o  = first ? Math.random() * 0.3 : 0;
            this.fi = Math.random() * 0.01 + 0.003;
            this.c  = COLORS[Math.random() < 0.46 ? 0 : (Math.random() < 0.8 ? 1 : 2)];
        };
        P.prototype.step = function () {
            /* leger recul devant le curseur */
            var dx = this.x - mouse.x, dy = this.y - mouse.y, d2 = dx * dx + dy * dy;
            if (d2 < 6400 && d2 > 0.01) {
                var d = Math.sqrt(d2), f = (80 - d) / 80 * 0.9;
                this.x += dx / d * f;
                this.y += dy / d * f;
            }
            this.y += this.vy;
            this.x += this.vx;
            this.o  = Math.min(this.o + this.fi, 0.5);
            if (this.y < -8) { this.init(false); }
        };
        P.prototype.draw = function () {
            ctx.beginPath();
            ctx.arc(this.x, this.y, this.r * 3.4, 0, 6.283);          /* halo */
            ctx.fillStyle = 'rgba(' + this.c + ',' + (this.o * 0.14) + ')';
            ctx.fill();
            ctx.beginPath();
            ctx.arc(this.x, this.y, this.r, 0, 6.283);                /* coeur */
            ctx.fillStyle = 'rgba(' + this.c + ',' + this.o + ')';
            ctx.fill();
        };

        for (var i = 0; i < 56; i++) { pts.push(new P()); }

        /* etincelles (burst au pop du badge ✓) */
        function Spark(x, y) {
            var a = Math.random() * 6.283, s = Math.random() * 2.6 + 0.8;
            this.x = x; this.y = y;
            this.vx = Math.cos(a) * s; this.vy = Math.sin(a) * s - 0.6;
            this.r = Math.random() * 1.6 + 0.7;
            this.life = 1; this.decay = Math.random() * 0.016 + 0.014;
            this.c = COLORS[Math.floor(Math.random() * COLORS.length)];
        }

        function burst(x, y, n) {
            for (var k = 0; k < n; k++) { sparks.push(new Spark(x, y)); }
        }

        (function loop() {
            if (!alive) { return; }
            ctx.clearRect(0, 0, W, H);

            /* fins filets entre particules proches */
            ctx.lineWidth = 0.6;
            for (var a = 0; a < pts.length; a++) {
                for (var b = a + 1; b < pts.length; b++) {
                    var dx = pts[a].x - pts[b].x, dy = pts[a].y - pts[b].y, d2 = dx * dx + dy * dy;
                    if (d2 < 4900) {
                        var al = (1 - d2 / 4900) * 0.10 * Math.min(pts[a].o, pts[b].o) * 2;
                        ctx.strokeStyle = 'rgba(212,175,55,' + al + ')';
                        ctx.beginPath(); ctx.moveTo(pts[a].x, pts[a].y); ctx.lineTo(pts[b].x, pts[b].y); ctx.stroke();
                    }
                }
            }
            for (var j = 0; j < pts.length; j++) { pts[j].step(); pts[j].draw(); }

            for (var s = sparks.length - 1; s >= 0; s--) {
                var sp = sparks[s];
                sp.x += sp.vx; sp.y += sp.vy; sp.vy += 0.045; sp.vx *= 0.985; sp.life -= sp.decay;
                if (sp.life <= 0) { sparks.splice(s, 1); continue; }
                ctx.beginPath();
                ctx.arc(sp.x, sp.y, sp.r, 0, 6.283);
                ctx.fillStyle = 'rgba(' + sp.c + ',' + (sp.life * 0.9) + ')';
                ctx.fill();
            }
            requestAnimationFrame(loop);
        }());

        return {
            burst: burst,
            stop: function () {
                alive = false;
                window.removeEventListener('resize', resize);
                container.removeEventListener('mousemove', onMove);
                container.removeEventListener('mouseleave', onLeave);
            }
        };
    }

    /* ── TYPEWRITER ──────────────────────────────────────────────────── */
    function typewrite(el, text, instant) {
        var sep   = text.indexOf(', ');
        var chars = text.split('');
        var ns    = null;
        var cur   = document.createElement('span');
        cur.className = 'wb-cursor';
        el.innerHTML  = '';
        el.setAttribute('aria-label', text);
        el.appendChild(cur);
        var i = 0;

        function tick() {
            if (i >= chars.length) {
                window.setTimeout(function () { if (cur.parentNode) { cur.parentNode.removeChild(cur); } }, 700);
                return;
            }
            var ch = chars[i];
            if (sep >= 0 && i === sep + 2 && !ns) {
                ns = document.createElement('span');
                ns.className = 'wb-name-hl';
                el.insertBefore(ns, cur);
            }
            if (ns && i >= sep + 2) {
                ns.textContent += ch;
            } else {
                el.insertBefore(document.createTextNode(ch), cur);
            }
            i++;
            if (instant) { tick(); return; }
            window.setTimeout(tick, i <= sep + 1 ? 65 : 48);
        }
        tick();
    }

    /* ── ETAT ────────────────────────────────────────────────────────── */
    var fx = null, timer = null, closing = false;
    var startAt = 0, remaining = DURATION;

    function showPwdNotif() {
        var n = document.getElementById('pwdNotif');
        if (n) { requestAnimationFrame(function () { n.classList.add('wb-visible'); }); }
    }

    function onKey(e) {
        if (e.key === 'Escape' || e.keyCode === 27) { dismiss(); }
    }

    function dismiss() {
        var ov = document.getElementById('wbOverlay');
        if (!ov || closing || ov.style.display === 'none') { return; }
        closing = true;                                   /* evite le double appel (bouton + minuteur) */
        clearTimeout(timer);
        document.removeEventListener('keydown', onKey);
        ov.classList.add('wb-leaving');
        window.setTimeout(function () {
            ov.style.display = 'none';
            if (fx) { fx.stop(); }
            showPwdNotif();
        }, 480);
    }

    /* ── INIT ────────────────────────────────────────────────────────── */
    function init() {
        var ov = document.getElementById('wbOverlay');
        if (!ov) { showPwdNotif(); return; }

        var greeting = ov.getAttribute('data-greeting') || '';
        var titleEl  = document.getElementById('wbTitle');
        var bar      = document.getElementById('wbBar');
        var modal    = ov.querySelector('.wb-modal');
        var canvas   = document.getElementById('wbCanvas');
        var btn      = ov.querySelector('.wb-dismiss-btn');

        ov.style.setProperty('--wb-dur', (DURATION / 1000) + 's');   /* barre = minuteur */

        requestAnimationFrame(function () { ov.classList.add('wb-visible'); });

        window.setTimeout(function () {
            if (closing) { return; }
            fx = launchParticles(canvas, modal);
        }, 380);

        /* etincelles quand le badge ✓ apparait */
        window.setTimeout(function () {
            var badge = ov.querySelector('.wb-check-badge');
            if (closing || !fx || !badge || !canvas) { return; }
            var b = badge.getBoundingClientRect(), c = canvas.getBoundingClientRect();
            fx.burst(b.left - c.left + b.width / 2, b.top - c.top + b.height / 2, 26);
        }, 1050);

        if (titleEl && greeting) {
            if (REDUCED) { typewrite(titleEl, greeting, true); }
            else { window.setTimeout(function () { typewrite(titleEl, greeting, false); }, 680); }
        }

        /* focus clavier sur le bouton quand il apparait */
        window.setTimeout(function () {
            if (!closing && btn) { try { btn.focus({ preventScroll: true }); } catch (e) { btn.focus(); } }
        }, 2300);

        document.addEventListener('keydown', onKey);

        /* minuteur reellement synchronise avec la barre (pause / reprise) */
        startAt   = Date.now();
        remaining = DURATION;
        timer = window.setTimeout(dismiss, remaining);

        modal.addEventListener('mouseenter', function () {
            if (closing) { return; }
            clearTimeout(timer);
            remaining = Math.max(remaining - (Date.now() - startAt), 0);
            if (bar) { bar.style.animationPlayState = 'paused'; }
        });
        modal.addEventListener('mouseleave', function () {
            if (closing) { return; }
            if (bar) { bar.style.animationPlayState = 'running'; }
            startAt   = Date.now();
            remaining = Math.max(remaining, 1800);        /* laisse au moins ~2 s apres le survol */
            timer = window.setTimeout(dismiss, remaining);
        });
    }

    if (document.readyState === 'loading') { document.addEventListener('DOMContentLoaded', init); }
    else { init(); }

    window.WBHero = { dismiss: dismiss };

    window.WBPwd = {
        dismiss: function () {
            var n = document.getElementById('pwdNotif');
            if (!n) { return; }
            n.classList.remove('wb-visible');                 /* la transition CSS gere la sortie */
            window.setTimeout(function () { n.style.display = 'none'; }, 480);
        }
    };
}());
