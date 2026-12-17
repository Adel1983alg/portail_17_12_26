
(function(){
  'use strict';
  var root=document.documentElement,body=document.body;
  var LOW=/low-power|perf-low/.test(root.className),RED=false;try{RED=matchMedia('(prefers-reduced-motion: reduce)').matches;}catch(e){}
  /* ── thème : Sombre / Clair / Luxury (tuiles) — Luxury = ba-lux, Sombre/Clair = ba-theme ── */
  var apWrap=document.getElementById('ap-wrap'),apBtn=document.getElementById('ap-btn'),tiles=[].slice.call(document.querySelectorAll('.ap-tile'));
  function setSkin(m,save){
    if(m!=='light'&&m!=='lux')m='dark';
    var l=m==='light',x=m==='lux';
    root.classList.toggle('theme-light',l);root.classList.toggle('theme-lux',x);
    root.setAttribute('data-theme',l?'light':'dark');root.setAttribute('data-skin',m);
    tiles.forEach(function(t){var on=t.getAttribute('data-skin')===m;t.classList.toggle('on',on);t.setAttribute('aria-pressed',String(on));if(on){var c=document.getElementById('ap-cur'),n=t.querySelector('.ap-name');if(c&&n)c.textContent=n.textContent;}});
    if(save){try{if(x){localStorage.setItem('ba-lux','1');}else{localStorage.removeItem('ba-lux');localStorage.setItem('ba-theme',m);}}catch(e){}try{window.dispatchEvent(new Event('resize'));}catch(e){}}
  }
  var pref='dark';try{pref=localStorage.getItem('ba-lux')==='1'?'lux':(localStorage.getItem('ba-theme')||(matchMedia('(prefers-color-scheme: light)').matches?'light':'dark'));}catch(e){}
  setSkin(pref,false);
  tiles.forEach(function(t){t.addEventListener('click',function(){setSkin(t.getAttribute('data-skin'),true);});});
  function apOpen(o){if(!apWrap)return;apWrap.classList.toggle('open',o);apBtn.setAttribute('aria-expanded',String(o));}
  if(apBtn){
    apBtn.addEventListener('click',function(e){e.stopPropagation();apOpen(!apWrap.classList.contains('open'));});
    document.addEventListener('click',function(e){if(apWrap&&!apWrap.contains(e.target))apOpen(false);});
    document.addEventListener('keydown',function(e){if(e.key==='Escape'&&apWrap.classList.contains('open')){apOpen(false);apBtn.focus();}});
  }
  /* ── scroll global haut de gamme : inertie douce (désactivé : écran tactile, mode allégé, mouvement réduit, window.BA_SMOOTH=false) ── */
  (function(){
    var touch=false;try{touch=matchMedia('(pointer:coarse)').matches;}catch(e){}
    if(LOW||RED||touch||window.BA_SMOOTH===false)return;
    var tgt=window.pageYOffset,cur=tgt,raf=0,act=false;
    function maxY(){return Math.max(0,root.scrollHeight-window.innerHeight);}
    function inner(el){while(el&&el!==document.body&&el!==root){var s=getComputedStyle(el);if(/(auto|scroll)/.test(s.overflowY)&&el.scrollHeight>el.clientHeight+1)return true;el=el.parentElement;}return false;}
    function stop(){act=false;cancelAnimationFrame(raf);tgt=cur=window.pageYOffset;}
    function tick(){cur+=(tgt-cur)*.09;if(Math.abs(tgt-cur)<.5){cur=tgt;act=false;window.scrollTo({top:cur,behavior:'instant'});return;}window.scrollTo({top:cur,behavior:'instant'});raf=requestAnimationFrame(tick);}
    window.addEventListener('wheel',function(e){
      if(e.ctrlKey||e.defaultPrevented||inner(e.target)||(apWrap&&apWrap.contains(e.target)))return;
      e.preventDefault();if(!act){cur=tgt=window.pageYOffset;}
      var dy=e.deltaMode===1?e.deltaY*32:e.deltaY;tgt=Math.max(0,Math.min(maxY(),tgt+dy*.85));
      if(!act){act=true;raf=requestAnimationFrame(tick);}
    },{passive:false});
    ['keydown','mousedown','touchstart'].forEach(function(ev){window.addEventListener(ev,stop,{passive:true});});
    window.addEventListener('scroll',function(){if(!act){tgt=cur=window.pageYOffset;}},{passive:true});
  })();
  /* ── nav : cadre SVG à encoche courbe qui suit l'icône active / survolée ── */
  var inner=document.querySelector('#top-nav .top-nav-inner');
  if(inner){
    var links=[].slice.call(inner.querySelectorAll('.nav-link-item')),box=inner.querySelector('.nav-links-modern');
    var frame=inner.querySelector('.bm-frame'),shadow=inner.querySelector('.bm-frame-shadow'),line=inner.querySelector('.bm-frame-line'),hi=inner.querySelector('.bm-frame-hi'),svg=inner.querySelector('.bm-frame-svg');
    var M=30,B=70,R=26,W=0,pos=null,raf=0,hover=null,lastAct=-2,orb=inner.querySelector('.bm-orb');
    function path(x){var t=M,b=M+B,p='M'+R+' '+t;
      if(x!=null){x=Math.max(R+70,Math.min(W-R-70,x));p+=' H'+(x-66)+' C'+(x-38)+' '+t+' '+(x-48)+' '+(t+42)+' '+x+' '+(t+42)+' C'+(x+48)+' '+(t+42)+' '+(x+38)+' '+t+' '+(x+66)+' '+t;}
      return p+' H'+(W-R)+' Q'+W+' '+t+' '+W+' '+(t+R)+' V'+(b-R)+' Q'+W+' '+b+' '+(W-R)+' '+b+' H'+R+' Q0 '+b+' 0 '+(b-R)+' V'+(t+R)+' Q0 '+t+' '+R+' '+t+'Z';}
    function draw(x){pos=x;var d=path(x),cp='path("'+d+'")';frame.style.clipPath=cp;frame.style.webkitClipPath=cp;line.setAttribute('d',d);hi.setAttribute('d',d);
      if(x==null){inner.style.setProperty('--nx','-300px');}else inner.style.setProperty('--nx',Math.max(R+70,Math.min(W-R-70,x))+'px');}
    function centerOf(i){if(i<0||!links[i]||!links[i].offsetWidth)return null;var r=links[i].getBoundingClientRect(),b0=inner.getBoundingClientRect();return r.left+r.width/2-b0.left;}
    function activeIdx(){for(var i=0;i<links.length;i++)if(links[i].classList.contains('nav-active'))return i;return -1;}
    function go(animate){
      W=inner.getBoundingClientRect().width;svg.setAttribute('viewBox','0 0 '+W+' '+(M+B));
      var idx=hover!=null?hover:activeIdx(),tx=centerOf(idx);
      links.forEach(function(l,i){l.classList.toggle('bm-vis',i===idx);});
      if(orb)orb.style.opacity=tx==null?'0':'1';
      cancelAnimationFrame(raf);
      if(tx==null||pos==null||!animate||LOW||RED){draw(tx);return;}
      var s=pos,t0=performance.now();(function tick(n){var k=Math.min((n-t0)/520,1),e=1-Math.pow(1-k,4);draw(s+(tx-s)*e);if(k<1)raf=requestAnimationFrame(tick);})(t0);
    }
    links.forEach(function(l,i){l.addEventListener('pointerenter',function(e){if(e.pointerType==='mouse'){hover=i;go(true);}});});
    if(box)box.addEventListener('pointerleave',function(){if(hover!=null){hover=null;go(true);}});
    box&&box.addEventListener('click',function(){hover=null;});
    try{new MutationObserver(function(){var a=activeIdx();if(a!==lastAct){lastAct=a;go(true);}}).observe(box,{subtree:true,attributes:true,attributeFilter:['class']});}catch(e){}
    try{new ResizeObserver(function(){go(false);}).observe(inner);}catch(e){window.addEventListener('resize',function(){go(false);});}
    go(false);setTimeout(function(){go(false);},500);setTimeout(function(){go(false);},1600);
  }
  /* ── filigranes + tracé zigzag (conteneurs dédiés : AUCUNE modification des sections) ── */
  var tr=document.getElementById('bm-trace'),wm=document.getElementById('bm-wm');
  var SEC=[['landing-page',null],['stats-section','02'],['features-section','03'],['process-section','04'],['banks-section','05'],['login-section','06']],nodes=[],NS='http://www.w3.org/2000/svg';
  var lastH=0,lastW=0;
  function build(){
    if(!tr)return;var H=Math.max(root.scrollHeight,body.scrollHeight),W=root.clientWidth,sc=root.scrollTop||window.pageYOffset||0;
    if(tr.firstChild&&Math.abs(H-lastH)<4&&W===lastW){if(window.__bmTrace)window.__bmTrace(sc+root.clientHeight*.55);return;}
    lastH=H;lastW=W;
    root.style.setProperty('--doc-h',H+'px');var pts=[{x:W*.5,y:0}],wmHtml='';
    SEC.forEach(function(s,i){var el=document.getElementById(s[0]);if(!el)return;var top=el.getBoundingClientRect().top+sc;
      if(s[1]&&wm)wmHtml+='<i class="w" aria-hidden="true" style="top:'+Math.round(top+24)+'px;'+(i%2?'right':'left')+':2%">'+s[1]+'</i>';
      var y=top+(i?60:0);if(y<=pts[pts.length-1].y+40)return;pts.push({x:(pts.length%2)?W*.06:W*.94,y:y,id:s[0]});});
    if(wm)wm.innerHTML=wmHtml;
    pts.push({x:W*.5,y:H-40});var d='M'+pts[0].x+' '+pts[0].y;
    for(var i=1;i<pts.length;i++){var p=pts[i-1],q=pts[i],m=(p.y+q.y)/2;d+=' C'+p.x+' '+m+' '+q.x+' '+m+' '+q.x+' '+q.y;}
    tr.innerHTML='<svg width="'+W+'" height="'+H+'" viewBox="0 0 '+W+' '+H+'"><defs><linearGradient id="bmTg" gradientUnits="userSpaceOnUse" x1="0" y1="0" x2="0" y2="'+H+'"><stop offset="0" stop-color="'+BAC('#f5e0a6')+'"/><stop offset=".55" stop-color="'+BAC('#e1cd5e')+'"/><stop offset="1" stop-color="'+BAC('#7fb4ff')+'"/></linearGradient></defs><path class="base" d="'+d+'"/><g class="live-wrap"><path class="live" d="'+d+'"/></g></svg>';
    var sv=tr.firstChild;nodes=[];pts.forEach(function(p){if(!p.id)return;var c=document.createElementNS(NS,'circle');c.setAttribute('class','node');c.setAttribute('cx',p.x);c.setAttribute('cy',p.y);c.setAttribute('r',9);sv.appendChild(c);nodes.push({y:p.y,el:c});});
    window.__bmTrace(sc+root.clientHeight*.55);
  }
  var TT=[].slice.call(document.querySelectorAll('#stats-section h2,#features-section h2,.process-title,.banks-title,.hero-title-login'));
  if(!LOW&&!RED)TT.forEach(function(h,i){h.classList.add('bm-ttl');h.style.setProperty('--dir',i%2?'1':'-1');});
  function titles(){var vh=window.innerHeight||900,i,tr0=[],wr=[],ws=wm?wm.querySelectorAll('.w'):[];
    /* 1) LECTURES */
    if(!LOW&&!RED)for(i=0;i<TT.length;i++)tr0.push({t:TT[i].getBoundingClientRect().top,h:TT[i].offsetHeight});
    for(i=0;i<ws.length;i++){var r=ws[i].getBoundingClientRect();wr.push(r.top<vh*.85&&r.bottom>vh*.1);}
    /* 2) ÉCRITURES */
    if(!LOW&&!RED)for(i=0;i<TT.length;i++){var el=TT[i],b0=el.__bt==null?1:el.__bt,top0=tr0[i].t+(.6*(1-b0))*.6*tr0[i].h-(1-b0)*90,p=(vh*.98-top0)/(vh*.52);p=p<0?0:p>1?1:p;var e=p*p*(3-2*p);el.__bt=e;el.style.setProperty('--bt',e.toFixed(3));}
    for(i=0;i<ws.length;i++){var w=ws[i],v=wr[i];if(v&&!w.__v){w.__v=1;w.classList.add('lit');clearTimeout(w.__t);w.__t=setTimeout(function(x){return function(){x.classList.remove('lit');};}(w),1800);}else if(!v)w.__v=0;}}
  window.__bmTrace=function(ty){if(tr){tr.style.setProperty('--ty',ty+'px');for(var i=0;i<nodes.length;i++)nodes[i].el.classList.toggle('on',ty>=nodes[i].y);}};
  var t;function later(){clearTimeout(t);t=setTimeout(build,300);}
  window.addEventListener('load',function(){setTimeout(build,700);setTimeout(build,2500);});window.addEventListener('resize',later);
  try{new ResizeObserver(later).observe(body);}catch(e){}
  build();titles();var tq=0;window.addEventListener('scroll',function(){if(tq)return;tq=requestAnimationFrame(function(){tq=0;titles();});},{passive:true});window.addEventListener('resize',titles);
  /* ── mode allégé : message moderne (une seule fois par session) ── */
  function lowNotice(){
    if(!/low-power|perf-low/.test(root.className)||typeof window.showToast!=='function')return;
    try{if(sessionStorage.getItem('ba-lite'))return;sessionStorage.setItem('ba-lite','1');}catch(e){}
    var L=(root.getAttribute('lang')||'fr').slice(0,2),T={fr:['Mode allégé activé','Ressources limitées détectées : les animations sont désactivées pour garder la connexion fluide.'],en:['Lite mode on','Limited resources detected: animations are off to keep sign-in smooth.'],ar:['تم تفعيل الوضع الخفيف','تم رصد موارد محدودة: أُوقفت الحركات للحفاظ على سلاسة تسجيل الدخول.']}[L]||null;
    if(T)window.showToast('info',T[0],T[1],9000);
  }
  setTimeout(lowNotice,1800);
  /* ── pause des animations des sections hors écran (marge 300 px) — jamais #stats-section ni #login-section ── */
  (function(){
    if(!('IntersectionObserver' in window))return;
    var io=new IntersectionObserver(function(es){es.forEach(function(e){e.target.classList.toggle('bm-paused',!e.isIntersecting);});},{rootMargin:'300px 0px'});
    ['features-section','process-section','banks-section'].forEach(function(id){var el=document.getElementById(id);if(el)io.observe(el);});
  })();
})();

