const fs=require('node:fs'),os=require('node:os'),path=require('node:path'),{execFileSync}=require('node:child_process'),{pathToFileURL}=require('node:url')
const root=fs.mkdtempSync(path.join(os.tmpdir(),'tile-qa-'))
const source=fs.readFileSync('app/src/main/assets/index.html','utf8')
async function suite(){
 const check=(ok,n)=>{if(!ok)throw Error(n)}
 try{
 db={mud:{M01:{名称:'高白泥'}},glaze:{K01:{名称:'乳白釉',色调:'白'},K02:{名称:'海蓝釉',色调:'蓝'},K03:{名称:'透明釉',色调:'透明'}},fire:{F01:{}},tiles:{}};go('batch');
 function set(id,v){const s=$(id);s.value=v;s.dispatchEvent(new Event('change',{bubbles:true}))}
 check($('stackGlaze').disabled,'empty')
 set('g','W00');check($('stackGlaze').disabled,'W00')
 set('g','K01');addGlaze(true);set('layer-0-1','K02')
 addGlaze(true);set('layer-0-2','K03')
 addGlaze();set('layer-1-0','K02')
 addGlaze(true);set('layer-1-1','K01')
 addGlaze();set('layer-2-0','K01')
 addGlaze(true);dropGlaze(2,1)
 check(glazes().join(',')==='K01+K02+K03,K02+K01,K01','batch '+glazes())
 create();dismiss();stopSlide()
 const key='M01-K01+K02+K03-F01'
 check(db.tiles[key]&&Object.keys(db.tiles).length===3,'create')
 view.glaze='K02';view.tone='透明';check(matchesFacet(key)&&!matchesFacet('M01-K01-F01'),'filter')
 view.glaze=view.tone=''
 edit(key);check(document.querySelector('.stack-note').textContent.includes('K02 海蓝釉'),'summary')
 const def=$('f'+fields.tiles.indexOf('缺陷'))
 check(def&&def.nextElementSibling.id==='defectHelp','defect')
 def.value='针孔';$('save').click();check(db.tiles[key].缺陷==='针孔','save')
 go('glaze');stopSlide();edit('K02');$('key').value='K08';$('save').click();popup.querySelector('.primary').click()
 const updated=key.replace('K02','K08')
 check(db.tiles[updated]?.缺陷==='针孔'&&db.tiles['M01-K08+K01-F01'],'rename')
 check((await backupDocument()).tiles[updated],'backup')
 let out;saveFile=v=>out=v;csv();check(out.includes('K01 → K08 → K03'),'csv')
 go('batch');set('g','K01');create();dismiss();check(Object.keys(db.tiles).length===3,'duplicate')
 document.title='QA_OK'
 }catch(e){document.title='FAIL '+e.message}
}
const p=path.join(root,'check.html')
fs.writeFileSync(p,source.replace('</body>',()=>'<script>('+suite.toString()+')()</script></body>'))
const result=execFileSync(process.env.CHROME_BIN||'google-chrome',['--headless=new','--disable-gpu','--no-first-run','--hide-scrollbars','--user-data-dir='+path.join(root,'profile'),'--window-size=390,844','--virtual-time-budget=4500','--dump-dom',pathToFileURL(p).href],{encoding:'utf8',timeout:45000,stdio:['ignore','pipe','pipe']})
console.log(result.match(/<title>.*?<\/title>/)?.[0]);if(!result.includes('<title>QA_OK</title>'))process.exitCode=1;else console.log('PASS W00, separate and stacked tiles, order, remove, duplicate, filters, defects, rename, JSON, CSV')
