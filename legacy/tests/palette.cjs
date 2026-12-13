const fs=require('node:fs'),os=require('node:os'),path=require('node:path'),{execFileSync}=require('node:child_process'),{pathToFileURL}=require('node:url')
const root=fs.mkdtempSync(path.join(os.tmpdir(),'tile-qa-'))
const source=fs.readFileSync('app/src/main/assets/index.html','utf8').replace(/const reduced=.*\n/,'const reduced=()=>false;\n')
async function suite(){
function legacy(k,v){let [m,g]=k.split('-'),body=({'浅色':'#EAD9C6','中性':'#BF9179','深色':'#634C4A'})[db.mud[m]?.泥胎颜色]||'#D2B8A5',tone=v.色调||db.glaze[g]?.色调,glaze=g==='W00'?body:Object.hasOwn(tones,tone)?tones[tone]:'#e8e5df';return '<span class="specimen" aria-hidden="true" style="--clay:'+body+';--coat:'+glaze+'"><span>'+esc(g)+'</span></span>'}
 window.onerror=(m,url,l)=>{document.title='ERR '+m+' '+l};const check=(ok,name)=>{if(!ok)throw Error(name)}
 const wait=()=>new Promise(r=>setTimeout(r,20))
 try{
 db={mud:{M01:{名称:'陶泥'},M02:{}},glaze:{K01:{色调:'青'}},fire:{F01:{stages:[{minutes:60,temp:400}]}},tiles:{'M01-K01-F01':{photoIds:['test'],备注:'保留'},'M01-K01-F01-A':{},'M01-W00-F01':{},'M02-K01-F01':{}}}
 render();await wait()
 const send=(name,x)=>$('main').dispatchEvent(new PointerEvent(name,{bubbles:true,pointerId:9,isPrimary:true,clientX:x,clientY:320,button:0}))
 send('pointerdown',300);send('pointermove',105)
 check(slide?.extra&&$('main').style.transform&&Number(getComputedStyle($('nav').children[1]).opacity)>.65,'mid '+document.title+' '+!!slide+' '+!!swipe+' '+reduced())
 send('pointerup',105);check(page==='mud','commit');stopSlide()
 send('pointerdown',140);send('pointermove',168)
 check(slide?.to===0&&slide.extra.querySelector('.tile-card'),'right preview')
 send('pointermove',108);check(slide?.to===2&&document.querySelectorAll('.neighbor').length===1,'reverse')
 send('pointerup',108);check(page==='mud'&&!slide.drag,'snap back')
 stopSlide();go('tiles');stopSlide()
 for(const t of ['花','透明']){
  const stage=document.createElement('div')
  stage.innerHTML=tileCard('M01-K01-F01',{色调:t,光泽:'蜡光',流动性:'强',表面质感:'很长的表面质感'.repeat(8)},0)
  stage.style.width='280px';document.body.append(stage)
  const row=stage.querySelector('.tile-tags')
  check(row.scrollWidth>row.clientWidth&&getComputedStyle(row).textOverflow==='ellipsis'&&row.offsetHeight<=38,'overflow')
  check(stage.querySelector('.specimen').classList.contains('translucent')===(t==='透明'),'glaze class')
  stage.remove()
 }

 const swipeTest=(dx,dy=0)=>{
  const el=document.querySelector('main')
  for(const [name,x,y] of [['pointerdown',0,0],['pointermove',dx,dy],['pointerup',dx,dy]])el.dispatchEvent(new PointerEvent(name,{bubbles:true,pointerId:9,pointerType:'touch',isPrimary:true,clientX:190+x,clientY:260+y,button:0}))
 }
 check(getComputedStyle(document.querySelector('nav button')).webkitTapHighlightColor==='rgba(0, 0, 0, 0)','tap')
 swipeTest(110);check(page==='tiles','edge')
 swipeTest(-120,160);check(page==='tiles','vertical')
 manage(true);swipeTest(-120);check(page==='tiles','manage');manage(false)
 for(const dest of ['mud','glaze','fire','backup']){swipeTest(-110);check(page===dest,dest)}
 swipeTest(-110);check(page==='backup','last')
 swipeTest(110);check(page==='fire','reverse')
 const before=JSON.stringify(db)
 go('mud');edit('M01');swipeTest(-100);check(page==='mud'&&editing,'edit guard')
 $('key').value='M02';$('save').click();check(popup&&!popup.querySelector('button:not(.primary)'),'duplicate');dismiss()
 $('key').value='M03';$('f0').value='测试';$('save').click();check(popup.textContent.includes('3 块'),'count')
 popup.querySelector('button').click();check(JSON.stringify(db)===before,'cancel')
 db.tiles['M03-K01-F01']={};$('save').click();check(popup.textContent.includes('M03-K01-F01')&&!!db.mud.M01,'tile conflict');dismiss();delete db.tiles['M03-K01-F01']
 for(const [kind,oldId,newId] of [['mud','M01','M03'],['glaze','K01','K12V02'],['fire','F01','F08']]){
  go(kind);edit(oldId);await wait()
  view[kind]=oldId
  if(kind==='glaze'){$('key').value='W00';$('save').click();check(!!popup&&!db.glaze.W00,'reserved');dismiss()}
  $('key').value=newId.toLowerCase();$('save').click();popup.querySelector('.primary').click()
  check(!db[kind][oldId]&&db[kind][newId]&&view[kind]===newId,kind+' rename')
 }
 const rows=JSON.parse(localStorage.getItem('glaze-v1')).tiles
 check(rows['M03-K12V02-F08'].photoIds[0]==='test'&&rows['M03-K12V02-F08'].备注==='保留','data')
 check(rows['M03-K12V02-F08-A']&&rows['M03-W00-F08']&&rows['M02-K12V02-F08']&&Object.keys(rows).length===4,'links')
 go('batch');swipeTest(110);check(page==='batch','batch guard')

 const dockStyle=()=>[$('nav'),...$('nav').querySelectorAll('button,.navicon')].map(el=>{const c=getComputedStyle(el);return [c.backgroundColor,c.color,c.opacity,c.borderColor,c.boxShadow].join()}).join()
 pref('mode','深色')
 for(const kind of ['tiles','mud','glaze','fire']){
  go(kind);stopSlide();const expected=dockStyle()
  edit(Object.keys(db[kind])[0]);check(dockStyle()===expected,'dark dock '+kind);render()
 }
 for(const m of ['深色','浅色']){
  pref('mode',m);go('batch');const css=getComputedStyle(document.querySelector('.create-tiles'))

  const black='rgb(41, 43, 45)',white='rgb(255, 255, 255)'
  check(css.backgroundColor===(m==='深色'?white:black)&&css.color===(m==='深色'?black:white),'button '+m)
  function bar(){
    check(getComputedStyle($('nav')).backgroundColor===black,'solid nav')
    for(const btn of $('nav').children)check(getComputedStyle(btn).backgroundColor==='rgba(0, 0, 0, 0)','nav button')
  }
  bar()
  for(const k of mainTabs){go(k);stopSlide();bar();if(k!=='backup'){edit(Object.keys(db[k])[0]);bar();render()}}
  go('glaze');stopSlide();edit()
  const chip=getComputedStyle(document.querySelector('[data-tone="花"]'))
  const stage=document.createElement('div');stage.innerHTML=cover('M01-K01-F01',{色调:'花'});document.body.append(stage)
  const coat=getComputedStyle(stage.firstChild,':before')
  check(chip.backgroundColor==='rgb(239, 240, 246)'&&coat.backgroundColor===chip.backgroundColor&&chip.backgroundImage===coat.backgroundImage&&decodeURIComponent(chip.backgroundImage).split('<circle').length===5,'flower')

  check(decodeURIComponent(chip.backgroundImage).match(/#[A-F0-9]{6}/g).join() === '#EE5E37,#4558C8,#DFF37D,#D9B8F3','order');check(['D9B8F3','DFF37D','4558C8','EE5E37'].every(c=>decodeURIComponent(chip.backgroundImage).includes('#'+c)),'colors')
  check(getComputedStyle(document.querySelector('h1')).userSelect==='none'&&getComputedStyle($('key')).userSelect==='text','selection')
  const focus=m==='深色'?'rgb(239, 240, 246)':'rgb(69, 88, 200)'
  document.documentElement.classList.add('keyboard')
  $('key').focus();check(getComputedStyle($('key')).outlineColor===focus,'input focus '+m)
  const btn=document.querySelector('[data-tone="花"]')
  btn.dispatchEvent(new KeyboardEvent('keydown',{key:'Tab',bubbles:true}));btn.focus()
  check(getComputedStyle(btn).outlineColor===focus,'button focus '+m)
  const compare=q=>getComputedStyle(document.querySelector(q))
  const legend=compare('.palette legend'),label=compare('.form-sheet label')
  check(legend.fontSize===label.fontSize&&legend.fontWeight===label.fontWeight,'legend')
  const whiteChip=compare('[data-tone="白"]'),clear=compare('[data-tone="透明"]')
  check(chip.backgroundSize==='auto 54%'&&chip.backgroundPosition==='50% 50%'&&chip.paddingBottom===whiteChip.paddingBottom&&chip.justifyContent===whiteChip.justifyContent&&chip.borderRadius==='22px','layout')
  check(clear.minHeight==='56px'&&clear.backgroundColor.match(/[0-9.]+/g).map(v=>Math.round(+v*255)).join() === '224,213,206','mix '+clear.backgroundColor)
  const bases=new Set()
  for(const clay of ['浅色','中性','深色']){
   db.mud.M01={泥胎颜色:clay}
   stage.innerHTML=cover('M01-K02-F01',{色调:'透明'})
   const style=getComputedStyle(stage.firstChild,':before')
   check(style.backgroundImage.includes('repeating-conic')&&style.maskImage.includes('0.4')&&style.maskImage.includes('0.75')&&style.maskImage.includes('right'),'checker')
   check(style.backgroundColor===getComputedStyle(stage.firstChild).backgroundColor,'matched clay');bases.add(style.backgroundColor)
  }
  check(bases.size===3,'clay')
  stage.remove();render();go('backup');stopSlide()
  const img=document.querySelector('.about-tile img')
  check(!decodeURIComponent(img.src).includes('M29 0H71')&&getComputedStyle(img).backgroundColor===(m==='深色'?black:white),'about')

 }
 const fixed=new Date(2026,0,2,3,4,5)
 check(backupName(fixed)==='Ceramic-Archives-backup-20260102030405.json'&&backupName(fixed).endsWith('030405-01.json'),'stamp')
 db.tiles={};let saved;saveFile=(data,name,type)=>{saved=name;JSON.parse(data)}
 await exportJson();check(/^Ceramic-Archives-backup-\d{14}\.json$/.test(saved),'json')
 document.title='QA_OK'
 }catch(e){document.title='FAIL '+e.message;document.body.textContent=e.stack}
}
const p=path.join(root,'check.html')
fs.writeFileSync(p,source.replace('</body>',()=>'<script>('+suite.toString()+')()</script></body>'))
const result=execFileSync(process.env.CHROME_BIN||'google-chrome',['--headless=new','--disable-gpu','--no-first-run','--hide-scrollbars','--user-data-dir='+path.join(root,'profile'),'--window-size=390,844','--virtual-time-budget=4500','--dump-dom',pathToFileURL(p).href],{encoding:'utf8',timeout:45000,stdio:['ignore','pipe','pipe']})
console.log(result.match(/<title>.*?<\/title>/)?.[0]);if(!result.includes('<title>QA_OK</title>'))throw Error(result.match(/<title>.*?<\/title>/)?.[0]||'No result')
console.log('PASS drag, focus, reverse, snap back, orange-right blue-bottom green-left purple-top paint order, 40-75% fade, palette layout, centered flower, 60% neutral, dated JSON, selection, three matched clay bases, keyboard and input focus, about, solid docks, themed create, single-line ellipsis, guards')
