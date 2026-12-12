const fs=require('node:fs'),os=require('node:os'),path=require('node:path'),{execFileSync}=require('node:child_process'),{pathToFileURL}=require('node:url')
const root=fs.mkdtempSync(path.join(os.tmpdir(),'tile-qa-'))
const source=fs.readFileSync('app/src/main/assets/index.html','utf8')
async function suite(){
 const check=(ok,name)=>{if(!ok)throw Error(name)}
 const wait=()=>new Promise(r=>setTimeout(r,20))
 try{
 db={mud:{M01:{名称:'陶泥'},M02:{}},glaze:{K01:{色调:'青'}},fire:{F01:{stages:[{minutes:60,temp:400}]}},tiles:{'M01-K01-F01':{photoIds:['test'],备注:'保留'},'M01-K01-F01-A':{},'M01-W00-F01':{},'M02-K01-F01':{}}}
 render();await wait()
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
 document.title='QA_OK'
 }catch(e){document.title='FAIL '+e.message;document.body.textContent=e.stack}
}
const p=path.join(root,'check.html')
fs.writeFileSync(p,source.replace('</body>',()=>'<script>('+suite.toString()+')()</script></body>'))
const result=execFileSync(process.env.CHROME_BIN||'google-chrome',['--headless=new','--disable-gpu','--no-first-run','--hide-scrollbars','--user-data-dir='+path.join(root,'profile'),'--window-size=390,844','--virtual-time-budget=4500','--dump-dom',pathToFileURL(p).href],{encoding:'utf8',timeout:45000,stdio:['ignore','pipe','pipe']})
if(!result.includes('<title>QA_OK</title>'))throw Error(result.match(/<title>.*?<\/title>/)?.[0]||'No result')
console.log('PASS tap, swipe, guards, cancel, collision, reserved ID, 3 renames, suffix, photos, filters')
