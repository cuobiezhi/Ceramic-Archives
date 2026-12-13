const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict');
const src=fs.readFileSync(process.argv[2]||'app/src/main/assets/index.html','utf8').split('<script>')[1].split('</script>')[0];
const els={},header={},node=id=>els[id]||=( {value:'',innerHTML:''} );let rows=[],bars=[];
const ctx={document:{documentElement:{dataset:{},style:{setProperty(){}}},getElementById:node,querySelector:s=>s==='body>header'?header:null,querySelectorAll:s=>s==='.stage'?rows:[],addEventListener(){}},localStorage:{getItem(k){return this[k]},setItem(k,v){this[k]=v}},window:{scrollTo(){},addEventListener(){},Native:{bars(){}}},Native:{bars:(...a)=>bars.push(a)},matchMedia:()=>({matches:false,addListener(){}}),assert,confirm:()=>true};
vm.createContext(ctx);const run=s=>vm.runInContext(s,ctx);
run(src);assert.ok(!src.includes('body>header'));assert.deepEqual(bars.at(-1),[true,false]);run("pref('mode','深色')");assert.deepEqual(bars.at(-1),[true,true]);run("immersive=false;theme()");assert.deepEqual(bars.at(-1),[false,true]);
run("db={mud:{M01:{泥胎颜色:'深色'}},glaze:{W01:{色调:'蓝'}},fire:{},tiles:{'M01-W01-F01':{createdAt:5,名称:'B'},'M02-W02-F02':{createdAt:10,名称:'A'},'M01-W01-F01-A':{}}};render()");
assert.ok(els.items.innerHTML.indexOf('M02-W02-F02')<els.items.innerHTML.indexOf('M01-W01-F01'));assert.match(els.items.innerHTML,/--clay:#634C4A;--coat:#647FBA/);
run("view.mud='M01';view.glaze='W01';view.fire='F01';filter()");assert.equal(els.resultCount.textContent,'2 条');run("view.sort='za';filter()");assert.ok(els.items.innerHTML.indexOf('data-key="M01-W01-F01-A"')<els.items.innerHTML.indexOf('data-key="M01-W01-F01"'));
assert.equal(run("appBack()"),false);run("go('backup')");assert.match(els.main.innerHTML,/沉浸式状态栏/);assert.equal(run("appBack()"),true);assert.ok(!src.includes('body>header'));
assert.match(run("control('名称','t',{})"),/type="text"/);assert.match(run("control('备注','t',{})"),/textarea/);
rows=[[60,550],[30,550],[60,25]].map(a=>({children:a.map(valueAsNumber=>({lastChild:{valueAsNumber}}))}));run("draw()");assert.match(els.plot.innerHTML,/累计时间 · 小时/);assert.match(els.plot.innerHTML,/温度 · ℃/);assert.match(els.schedule.innerHTML,/2小时<wbr>30分钟/);assert.doesNotMatch(els.plot.innerHTML,/NaN/);console.log('PASS: appearance, home/back, facets, sorting, swatches, compact fields, firing chart');
let night=true;ctx.window.Native.nightMode=()=>night;
run("pref('mode','跟随系统')");assert.equal(run('document.documentElement.dataset.dark'),true);
const before=run("cover('M01-W01-F01',{})");night=false;run('theme()');assert.equal(run('document.documentElement.dataset.dark'),false);
run("pref('accent','珊瑚橙');pref('mode','浅色')");night=true;run('theme()');assert.equal(run('document.documentElement.dataset.dark'),false);
assert.equal(run("cover('M01-W01-F01',{})"),before);console.log('PASS: Android night mode, manual override and invariant specimen colors');

run("remember('mud',{品牌:'景德镇陶泥',类型:'高白泥'})");assert.equal(run("hints('mud','品牌','景德')[0]"),'景德镇陶泥');assert.equal(run("recordView('glaze',{来源:'旧品牌'}).品牌"),'旧品牌');
run("selection.add('M01-W01-F01');manage(true)");run("askUser=(s,yes)=>{if(confirm(s))yes()}");ctx.confirm=()=>false;run("eraseTiles()");assert.ok(run("db.tiles['M01-W01-F01']"));ctx.confirm=()=>true;run("selection.add('M01-W01-F01-A');eraseTiles()");assert.equal(run("Object.keys(db.tiles).length"),1);
assert.match(src,/glaze:\/\^\[A-Z\]/);assert.ok(!src.includes('<label>重点色'));console.log('PASS: suggestions, legacy fields, confirmed batch deletion, fixed palette and glaze prefixes');

assert.equal(run("flowLabel('强')"),"流动性强");
assert.equal(run("usableCurve([{minutes:30,temp:950}])"),true);
assert.equal(run("view.tone='蓝';matchesFacet('M01-W01-F01')"),true);
assert.equal(run("view.tone='青';matchesFacet('M01-W01-F01')"),false);
// Reference firing schedule: explicit room cooling differs from a numeric 40.
rows=[[120,150],[60,150],[240,550],[150,900],[10,900],[210,1230],[20,1230],[840,40]].map(([minutes,temp],i)=>({children:[{lastChild:{valueAsNumber:minutes}},{lastChild:{valueAsNumber:temp}},{getAttribute:()=>String(i===7)}]}))
run('draw()')
assert.match(els.schedule.innerHTML,/1 ↑.*2 →.*8 ↓.*室温.*14小时.*27小时<wbr>30分钟/)
assert.match(els.plot.innerHTML,/ C.*550℃.*900℃.*1230℃.*室温/)
assert.doesNotMatch(els.plot.innerHTML,/>\d+\.\d+<|NaN/)
assert.match(run('stage(840,40,true)'),/aria-pressed="true"/)
rows[7].children.pop()
run('draw()')
assert.doesNotMatch(els.plot.innerHTML,/ C|室温/)
console.log('PASS: integer axes, directions, temperature labels and room cooling')

assert.equal(run('hourText(150)'),'2小时30分钟')
assert.equal(run('hourText(120)'),'2小时')
assert.equal(run('hourText(10)'),'10分钟')
run('english=true;draw()')
assert.match(els.schedule.innerHTML,/2h30m.*27h30m/)
assert.equal(run('hourText(150)'),'2h30m')
assert.equal(run('hourText(10)'),'10m')
run('english=false')
console.log('PASS: 2小时30分钟 / 2h30m, 2小时 / 10m')

for(const arrow of ['↑','↓','→']){
 const mark=run("stageMark(10,'"+arrow+"')")
 assert.match(mark,/class="stage-index">10<\/span>/)
 assert.match(mark,/class="stage-arrow".*viewBox="0 0 20 20"/)
}
console.log('PASS: separate indexed columns with equal arrows')
