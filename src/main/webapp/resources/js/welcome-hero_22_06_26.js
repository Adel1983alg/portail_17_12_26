(function () {
    'use strict';

    // var DURATION = 8000;  ms — doit correspondre à --wb-dur: 8s
    var DURATION = 6000;  /* était 8000 — doit correspondre à --wb-dur en ms */
    /* ── PARTICULES ────────────────────────────────────────── */
    function launchParticles(canvas, container) {
        if (!canvas || !canvas.getContext) return function () {};
        var ctx = canvas.getContext('2d');
        var W = 0, H = 0, alive = true;

        function resize() {
            W = canvas.width  = container.offsetWidth;
            H = canvas.height = container.offsetHeight;
        }
        resize();
        window.addEventListener('resize', resize);

        function P() { this.init(); }
        P.prototype.init = function () {
            this.x  = Math.random() * W;
            this.y  = H + Math.random() * 30;
            this.r  = Math.random() * 1.7 + 0.4;
            this.vy = -(Math.random() * 0.45 + 0.18);
            this.vx = (Math.random() - 0.5) * 0.22;
            this.o  = 0;
            this.fi = Math.random() * 0.01 + 0.003;
            this.c  = Math.random() > 0.5 ? '212,175,55' : '46,204,143';
        };
        P.prototype.step = function () {
            this.y += this.vy;
            this.x += this.vx;
            this.o  = Math.min(this.o + this.fi, 0.48);
            if (this.y < -8) this.init();
        };
        P.prototype.draw = function () {
            ctx.beginPath();
            ctx.arc(this.x, this.y, this.r, 0, 6.283);
            ctx.fillStyle = 'rgba(' + this.c + ',' + this.o + ')';
            ctx.fill();
        };

        var pts = [];
        for (var i = 0; i < 50; i++) { pts.push(new P()); }

        (function loop() {
            if (!alive) return;
            ctx.clearRect(0, 0, W, H);
            for (var j = 0; j < pts.length; j++) { pts[j].step(); pts[j].draw(); }
            requestAnimationFrame(loop);
        }());

        return function () {
            alive = false;
            window.removeEventListener('resize', resize);
        };
    }

    /* ── TYPEWRITER ────────────────────────────────────────── */
    function typewrite(el, text) {
        var sep   = text.indexOf(', ');
        var chars = text.split('');
        var ns    = null;
        var cur   = document.createElement('span');
        cur.className = 'wb-cursor';
        el.innerHTML  = '';
        el.appendChild(cur);
        var i = 0;

        function tick() {
            if (i >= chars.length) {
                window.setTimeout(function () { cur.remove(); }, 700);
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
            window.setTimeout(tick, i <= sep + 1 ? 65 : 48);
        }
        tick();
    }

    /* ── DISMISS + AFFICHAGE NOTIF MOT DE PASSE ────────────── */
    var stopParticles, timer;

    function showPwdNotif() {
        var n = document.getElementById('pwdNotif');
        if (n) requestAnimationFrame(function () { n.classList.add('wb-visible'); });
    }

    function dismiss() {
        clearTimeout(timer);
        var ov = document.getElementById('wbOverlay');
        if (!ov || ov.style.display === 'none') return;
        ov.classList.add('wb-leaving');
        window.setTimeout(function () {
            ov.style.display = 'none';
            if (stopParticles) stopParticles();
            showPwdNotif();
        }, 480);
    }

    /* ── INIT ──────────────────────────────────────────────── */
    function init() {
        var ov = document.getElementById('wbOverlay');
        if (!ov) { showPwdNotif(); return; }

        var greeting = ov.getAttribute('data-greeting') || '';
        var titleEl  = document.getElementById('wbTitle');
        var bar      = document.getElementById('wbBar');
        var modal    = ov.querySelector('.wb-modal');
        var canvas   = document.getElementById('wbCanvas');

        requestAnimationFrame(function () { ov.classList.add('wb-visible'); });

        window.setTimeout(function () {
            stopParticles = launchParticles(canvas, modal);
        }, 380);

        if (titleEl && greeting) {
            window.setTimeout(function () { typewrite(titleEl, greeting); }, 680);
        }

        timer = window.setTimeout(dismiss, DURATION);

        modal.addEventListener('mouseenter', function () {  // ete ov et non modal
            clearTimeout(timer);
            if (bar) bar.style.animationPlayState = 'paused';
        });
        modal.addEventListener('mouseleave', function () { // ete ov et non modal
            if (bar) bar.style.animationPlayState = 'running';
            timer = window.setTimeout(dismiss, 2000); /* était 3000 */
        });
    }

    document.addEventListener('DOMContentLoaded', init);
    window.WBHero = { dismiss: dismiss };
    
    window.WBPwd = {
    dismiss: function () {
        var n = document.getElementById('pwdNotif');
        if (!n) return;
        n.style.transition = 'opacity .35s ease, transform .35s ease';
        n.style.opacity    = '0';
        n.style.transform  = 'translateY(8px)';
        window.setTimeout(function () { n.style.display = 'none'; }, 380);
        }
    };
}());