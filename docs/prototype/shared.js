/* ============================================================
   慧医疗 · 通用交互工具
   所有页面在 </body> 之前引用 <script src="shared.js"></script>
   ============================================================ */
(function(){
  'use strict';

  /* ----------- 1. 顶部页面加载进度条 ----------- */
  function initPageProgress(){
    const bar=document.createElement('div');
    bar.className='page-progress';
    document.body.appendChild(bar);
    setTimeout(()=>bar.remove(),1700);
  }

  /* ----------- 2. 顶部导航 Tab 滑块 ----------- */
  function initNavSlider(){
    const tabs=document.querySelector('.nav-tabs');
    if(!tabs)return;
    const slider=document.createElement('div');
    slider.className='nav-slider';
    tabs.appendChild(slider);
    function move(active){
      if(!active)return;
      const r=active.getBoundingClientRect();
      const pr=tabs.getBoundingClientRect();
      slider.style.width=r.width+'px';
      slider.style.transform=`translateX(${r.left-pr.left}px)`;
    }
    const active=tabs.querySelector('.nav-tab.active')||tabs.querySelector('.nav-tab');
    if(active){
      requestAnimationFrame(()=>move(active));
      window.addEventListener('resize',()=>move(tabs.querySelector('.nav-tab.active')));
    }
  }

  /* ----------- 3. 全局工具提示：自动监听 [data-tip] ----------- */
  function initTooltips(){
    // 纯 CSS 已实现；这里仅做一次扫描标记
    document.querySelectorAll('[data-tip]').forEach(el=>{el.setAttribute('tabindex','0')});
  }

  /* ----------- 4. 涟漪效果：data-ripple 元素 ----------- */
  function initRipple(){
    document.addEventListener('click',e=>{
      const el=e.target.closest('[data-ripple],.btn-ripple');
      if(!el)return;
      const rect=el.getBoundingClientRect();
      const size=Math.max(rect.width,rect.height);
      const ripple=document.createElement('span');
      ripple.className='ripple';
      ripple.style.width=ripple.style.height=size+'px';
      ripple.style.left=(e.clientX-rect.left-size/2)+'px';
      ripple.style.top=(e.clientY-rect.top-size/2)+'px';
      el.appendChild(ripple);
      setTimeout(()=>ripple.remove(),650);
    });
  }

  /* ----------- 5. 数字滚动动画 ----------- */
  function easeOutCubic(t){return 1-Math.pow(1-t,3)}
  function animateNumber(el,target,duration,suffix){
    const start=parseFloat(el.textContent.replace(/[^0-9.-]/g,''))||0;
    const t0=performance.now();
    const dec=(String(target).split('.')[1]||'').length;
    function tick(now){
      const p=Math.min(1,(now-t0)/duration);
      const v=start+(target-start)*easeOutCubic(p);
      el.textContent=v.toFixed(dec)+(suffix||'');
      el.classList.add('kpi-flash');
      if(p<1)requestAnimationFrame(tick);
      else setTimeout(()=>el.classList.remove('kpi-flash'),400);
    }
    requestAnimationFrame(tick);
  }
  function initCounter(){
    const els=document.querySelectorAll('[data-counter]');
    if(!els.length||!('IntersectionObserver' in window)){
      els.forEach(el=>el.classList.add('kpi-flash'));
      return;
    }
    const obs=new IntersectionObserver(entries=>{
      entries.forEach(e=>{
        if(!e.isIntersecting)return;
        const el=e.target;
        const target=parseFloat(el.dataset.counter);
        const suffix=el.dataset.suffix||'';
        const dur=parseInt(el.dataset.dur)||1100;
        animateNumber(el,target,dur,suffix);
        obs.unobserve(el);
      });
    },{threshold:0.4});
    els.forEach(el=>obs.observe(el));
  }

  /* ----------- 6. 全局 toast 队列 ----------- */
  const toastStack=[];
  function showToast(msg,type){
    if(typeof msg!=='string'&&msg&&msg.outerHTML)msg=msg.outerHTML;
    const t=document.createElement('div');
    t.className='toast show'+(type?' toast-'+type:'');
    const icon=type==='error'?'✕':type==='warn'?'⚠':type==='info'?'ℹ':'✓';
    t.innerHTML=`<span class="toast-icon">${icon}</span><span>${msg}</span>`;
    document.body.appendChild(t);
    toastStack.push(t);
    // 限制最多 4 个同时显示
    while(toastStack.length>4)toastStack.shift().remove();
    setTimeout(()=>{t.classList.remove('show');setTimeout(()=>t.remove(),300)},2200);
  }
  window.showToast=showToast;

  /* ----------- 7. 快捷键浮窗 ----------- */
  function initKbdHint(){
    // 各页面可自定义快捷键列表：window.KBD_SHORTCUTS = [{keys,desc}]
    const list=(window.KBD_SHORTCUTS||[
      {keys:['1','2','3','4'],desc:'切换顶部导航'},
      {keys:['Alt','F'],desc:'打开全局搜索'},
      {keys:['Esc'],desc:'关闭弹窗'},
      {keys:['?'],desc:'显示/隐藏快捷键'},
      {keys:['S'],desc:'保存修改'},
      {keys:['G'],desc:'AI 生成 / 重新生成'}
    ]).slice(0,8);
    const html=`
      <button class="kbd-hint-toggle" id="kbdToggle" data-tip="快捷键 (?)" aria-label="快捷键">⌨</button>
      <div class="kbd-hint-panel" id="kbdPanel">
        <div class="kbd-hint-title">⌨ 键盘快捷键</div>
        <div class="kbd-list">
          ${list.map(s=>`<div class="kbd-row">
            <span>${s.desc}</span>
            <span>${s.keys.map(k=>`<kbd>${k}</kbd>`).join(' ')}</span>
          </div>`).join('')}
        </div>
      </div>`;
    const wrap=document.createElement('div');
    wrap.className='kbd-hint';
    wrap.innerHTML=html;
    document.body.appendChild(wrap);
    const toggle=document.getElementById('kbdToggle');
    const panel=document.getElementById('kbdPanel');
    let open=false;
    toggle.addEventListener('click',()=>{
      open=!open;
      panel.classList.toggle('open',open);
    });
    // 5 秒后自动展开一次
    setTimeout(()=>{
      if(!open){
        panel.classList.add('open');
        setTimeout(()=>panel.classList.remove('open'),2200);
      }
    },1500);
    document.addEventListener('click',e=>{
      if(open&&!wrap.contains(e.target)){
        open=false;panel.classList.remove('open');
      }
    });
  }

  /* ----------- 8. 全局搜索 ----------- */
  function initGlobalSearch(){
    // 收集页面内可跳转项
    const allItems=(window.SEARCH_ITEMS||[
      {icon:'🏠',title:'总览',desc:'系统演示与核心功能',href:'index.html'},
      {icon:'🧠',title:'AI 诊断',desc:'智能辅助诊断与透明化',href:'diagnosis.html'},
      {icon:'📄',title:'病历生成',desc:'AI 生成出院记录',href:'summary.html'},
      {icon:'🔖',title:'智能编码',desc:'ICD-10 自动编码',href:'coding.html'}
    ]).slice();

    const overlay=document.createElement('div');
    overlay.className='global-search';
    overlay.innerHTML=`
      <div class="global-search-box">
        <input type="text" class="global-search-input" placeholder="搜索功能、页面、动作…（Alt+F 打开）">
        <div class="global-search-list"></div>
      </div>`;
    document.body.appendChild(overlay);
    const input=overlay.querySelector('.global-search-input');
    const list=overlay.querySelector('.global-search-list');

    function render(q){
      const ql=(q||'').trim().toLowerCase();
      const filtered=ql?allItems.filter(i=>(i.title+i.desc).toLowerCase().includes(ql)):allItems;
      if(!filtered.length){
        list.innerHTML='<div class="global-search-empty">没有匹配的结果</div>';
        return;
      }
      list.innerHTML=filtered.map((i,idx)=>`
        <div class="global-search-item${idx===0?' active':''}" data-href="${i.href||''}" data-act="${i.action||''}">
          <div class="global-search-icon">${i.icon||'🔗'}</div>
          <div class="global-search-text">
            <div class="global-search-title">${i.title}</div>
            <div class="global-search-desc">${i.desc||''}</div>
          </div>
          <div class="global-search-shortcut"><kbd>↵</kbd></div>
        </div>`).join('');
    }
    function open(){
      overlay.classList.add('active');
      input.value='';
      render('');
      requestAnimationFrame(()=>input.focus());
    }
    function close(){
      overlay.classList.remove('active');
    }
    overlay.addEventListener('click',e=>{if(e.target===overlay)close()});

    let curIdx=0;
    input.addEventListener('input',()=>{curIdx=0;render(input.value)});
    input.addEventListener('keydown',e=>{
      const items=[...list.querySelectorAll('.global-search-item')];
      if(e.key==='ArrowDown'){curIdx=Math.min(items.length-1,curIdx+1);items.forEach((it,i)=>it.classList.toggle('active',i===curIdx));e.preventDefault()}
      else if(e.key==='ArrowUp'){curIdx=Math.max(0,curIdx-1);items.forEach((it,i)=>it.classList.toggle('active',i===curIdx));e.preventDefault()}
      else if(e.key==='Enter'){const it=items[curIdx];if(it)execItem(it);e.preventDefault()}
      else if(e.key==='Escape'){close();e.preventDefault()}
    });
    list.addEventListener('click',e=>{
      const it=e.target.closest('.global-search-item');
      if(it)execItem(it);
    });
    function execItem(it){
      const href=it.dataset.href;
      const act=it.dataset.act;
      if(act&&typeof window[act]==='function'){try{window[act]()}catch(_){}}
      if(href)setTimeout(()=>location.href=href,act?120:0);
      close();
    }

    window.openGlobalSearch=open;
    window.closeGlobalSearch=close;
  }

  /* ----------- 9. 全局键盘快捷键 ----------- */
  function initGlobalKeys(){
    let inInput=false;
    document.addEventListener('focusin',e=>{if(e.target.matches('input,textarea,[contenteditable]'))inInput=true});
    document.addEventListener('focusout',e=>{inInput=false});

    document.addEventListener('keydown',e=>{
      // Alt+F 全局搜索
      if(e.altKey&&(e.key==='f'||e.key==='F')){e.preventDefault();window.openGlobalSearch&&window.openGlobalSearch();return}
      // ? 显示/隐藏快捷键
      if(e.key==='?'&&!inInput){e.preventDefault();document.getElementById('kbdToggle')?.click();return}
      // ESC 关闭
      if(e.key==='Escape'){
        const gs=document.querySelector('.global-search.active');
        const mo=document.querySelector('.modal-overlay.active');
        const sl=document.querySelector('.sg-loading-overlay.active');
        if(gs){window.closeGlobalSearch&&window.closeGlobalSearch();e.preventDefault()}
        else if(mo){mo.classList.remove('active');e.preventDefault()}
        else if(sl){/* 加载中禁止 ESC 关闭 */}
        return;
      }
      // 数字 1-4 切换导航
      if(!e.altKey&&!e.ctrlKey&&!e.metaKey&&!inInput&&/^[1-4]$/.test(e.key)){
        const tabs=[...document.querySelectorAll('.nav-tab')];
        const idx=parseInt(e.key,10)-1;
        if(tabs[idx]){tabs[idx].click();return}
      }
      // Ctrl+S 保存
      if((e.ctrlKey||e.metaKey)&&(e.key==='s'||e.key==='S')){
        e.preventDefault();
        const saveBtn=document.getElementById('btnSave')||document.querySelector('[data-act="save"]');
        if(saveBtn){saveBtn.click();showToast('已触发保存');}
        return;
      }
      // G 键：AI 生成 / 重新生成
      if(!e.altKey&&!e.ctrlKey&&!e.metaKey&&!inInput&&(e.key==='g'||e.key==='G')){
        const g=document.getElementById('btnGenerate');
        if(g&&!g.disabled){g.click();return}
      }
    });
  }

  /* ----------- 10. 侧栏宽度拖拽（可选） ----------- */
  function initResize(){
    document.querySelectorAll('.med-side').forEach(side=>{
      const handle=document.createElement('div');
      handle.className='resize-handle';
      side.appendChild(handle);
      let startX=0,startW=0,resizing=false;
      handle.addEventListener('mousedown',e=>{
        resizing=true;
        startX=e.clientX;startW=side.offsetWidth;
        document.body.style.cursor='col-resize';
        document.body.style.userSelect='none';
        e.preventDefault();
      });
      document.addEventListener('mousemove',e=>{
        if(!resizing)return;
        const w=Math.max(280,Math.min(560,startW+(e.clientX-startX)));
        side.style.width=w+'px';
        const grid=side.parentElement;
        if(grid&&grid.classList.contains('med-grid')){
          grid.style.gridTemplateColumns=`${w}px 1fr`;
        }
        if(grid&&grid.classList.contains('dx-grid')){
          // 三栏布局：分别调整
        }
      });
      document.addEventListener('mouseup',()=>{
        if(!resizing)return;
        resizing=false;
        document.body.style.cursor='';
        document.body.style.userSelect='';
      });
    });
  }

  /* ----------- 11. AI 推理步骤自动播放 ----------- */
  window.playReasoningSteps=function(stepsEl,interval=900){
    if(!stepsEl)return;
    const steps=[...stepsEl.querySelectorAll('.reason-step')];
    steps.forEach(s=>s.classList.remove('playing'));
    let i=0;
    function next(){
      if(i>=steps.length)return;
      steps[i].classList.add('playing');
      setTimeout(()=>steps[i].classList.remove('playing'),interval-100);
      i++;
      if(i<steps.length)setTimeout(next,interval);
    }
    next();
  };

  /* ----------- 12. 折叠/展开 ----------- */
  window.toggleCollapsible=function(trigger){
    const target=document.querySelector(trigger.dataset.target);
    if(!target)return;
    const isCollapsed=target.classList.toggle('collapsed');
    trigger.classList.toggle('collapsed',isCollapsed);
  };

  /* ----------- 13. 防抖 ----------- */
  window.debounce=function(fn,wait){
    let t;
    return function(...args){
      clearTimeout(t);
      t=setTimeout(()=>fn.apply(this,args),wait);
    };
  };

  /* ----------- 初始化 ----------- */
  function init(){
    initPageProgress();
    initNavSlider();
    initTooltips();
    initRipple();
    initCounter();
    initKbdHint();
    initGlobalSearch();
    initGlobalKeys();
    initResize();
  }
  if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',init);
  else init();
})();
