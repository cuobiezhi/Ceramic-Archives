const fs=require('node:fs'),os=require('node:os'),path=require('node:path'),{execFileSync}=require('node:child_process'),{pathToFileURL}=require('node:url')
const root=fs.mkdtempSync(path.join(os.tmpdir(),'tile-qa-'))
const source=fs.readFileSync('app/src/main/assets/index.html','utf8')
async function suite(){
 const check=(ok,name)=>{if(!ok)throw Error(name)}
 try{
 db={mud:{M33:{},M09:{},M08:{}},glaze:{K09:{},B11:{},B02:{}},fire:{F99:{}},tiles:{}}
 for(const [tab,id] of [['mud','M10'],['fire','F100'],['glaze','B03']]){
  go(tab);document.querySelector('.new-record').click();check($('key').value===id,tab);render()
 }
 const b=document.querySelector('.new-record')
 const event=t=>b.dispatchEvent(new PointerEvent(t,{bubbles:true,isPrimary:true,button:0,pointerId:1}))
 event('pointerdown')
 await new Promise(r=>setTimeout(r,1300))
 check(!popup,'early')
 await new Promise(r=>setTimeout(r,200))
 check(popup?.open,'hold')
 event('pointerup')
 const letter=$('bulkLetter'),wheel=$('bulkWheel'),add=popup.querySelector('.primary'),preview=popup.querySelector('output')
 check(add.disabled,'blank')
 letter.value='a';letter.oninput()
 check(preview.textContent.includes('A01 – A02'),'fresh '+preview.textContent)
 letter.value='b';letter.oninput()
 wheel.dispatchEvent(new KeyboardEvent('keydown',{key:'End'}))
 check(preview.textContent.includes('B12 – B21'),'max '+preview.textContent+' '+wheel.scrollTop)
 add.click()
 check(Object.keys(db.glaze).length===13&&JSON.parse(localStorage['glaze-v1']).glaze.B21,'save')
 edit();check($('key').value==='B22','after')
 render();glazeDialog();popup.querySelector('button').click();check(!popup&&Object.keys(db.glaze).length===13,'cancel')
 check(document.title.includes('Ceramic Archive'),'brand')
 for(const n of ['花','透明']){
  edit('B02');const sw=document.querySelector('[data-tone="'+n+'"]')
  check(sw&&facets().includes(n),'palette '+n)
  sw.click();$('save').click();check(db.glaze.B02.色调===n,'save '+n)
  view.tone=n;check(matchesFacet('M01-B02-F01'),'facet '+n)
 }
 document.title='QA_OK'
 }catch(e){document.title='FAIL '+e.message}
}
const p=path.join(root,'check.html')
fs.writeFileSync(p,source.replace('</body>',()=>'<script>('+suite.toString()+')()</script></body>'))
const result=execFileSync(process.env.CHROME_BIN||'google-chrome',['--headless=new','--disable-gpu','--no-first-run','--hide-scrollbars','--user-data-dir='+path.join(root,'profile'),'--window-size=390,844','--virtual-time-budget=4500','--dump-dom',pathToFileURL(p).href],{encoding:'utf8',timeout:45000,stdio:['ignore','pipe','pipe']})
if(!result.includes('<title>QA_OK</title>'))throw Error(result.match(/<title>.*?<\/title>/)?.[0]||'No result')
console.log('PASS defaults, collision, hold 1.4s, A01-A02, B12-B21, save, next B22, cancel, brand, both tones and filters')
