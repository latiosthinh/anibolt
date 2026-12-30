// Dependency-free checks for AniBolt's copy of CineBolt's screens: anime data, the bridge to the native player,
// watch history coming back from the player, and assets kept in sync. Run after scripts/sync-ui.cjs.
const vm = require('node:vm');
const fs = require('node:fs');
const assert = require('node:assert/strict');
const nodes = new Map();
function node() {return {value:'',innerHTML:'',textContent:'',hidden:false,inert:false,style:{setProperty(){}},dataset:{},classList:{add(){},remove(){},contains(){return false;},toggle(){}},setAttribute(){},addEventListener(){},querySelector(){return node();},querySelectorAll(){return [];},focus(){},append(){},removeAttribute(){},load(){},pause(){},getBoundingClientRect(){return {top:0,left:0,right:0,bottom:0,width:0,height:0};},scrollIntoView(){},closest(){return null;}};}
const storage = new Map();
const played = [];
const context = vm.createContext({console,URL,AbortController,setTimeout,clearTimeout,requestAnimationFrame:fn=>setTimeout(fn,0),location:{hostname:'localhost',protocol:'http:',search:''},
  window:{scrollTo(){},addEventListener(){},innerWidth:960,innerHeight:540,AniBolt:{play:(...a)=>played.push(a),showKeyboard(){}}},
  document:{getElementById(id){if(!nodes.has(id))nodes.set(id,node());return nodes.get(id);},createElement:node,body:node(),documentElement:node(),querySelectorAll(){return [];},addEventListener(){}},
  localStorage:{getItem:k=>storage.get(k),setItem:(k,v)=>storage.set(k,v)},fetch:async()=>({ok:true,json:async()=>({metas:[]})})});
context.window.document = context.document;
vm.runInContext(fs.readFileSync('ui/app.js','utf8').replace(/openTab\(1\);\s*$/,''),context);
vm.runInContext(fs.readFileSync('ui/player.js','utf8'),context);
const run = code => { vm.runInContext('apiCache.clear()',context); return vm.runInContext(code,context); };
(async()=>{
  // Home asks AniBolt's backend for anime shelves only, never CineBolt's film sources.
  let calls=[];context.fetch=async url=>{calls.push(url);return {ok:true,json:async()=>({metas:[]})};};
  await run('openTab(1)');
  assert(calls.length>0,'home loads shelves');
  for(const id of ['hh-updated','hh-curated','hh-genre-tu-tien'])assert(calls.some(u=>u.includes(id)),'home asks '+id);
  assert(!calls.some(u=>/kkphim|phim4k|nguonc|k20/.test(u)),'no film sources');
  // Search goes to the anime catalogue.
  calls=[];run("$('searchInput').value='tiên nghịch'");await run('search()');
  assert(calls.length>0&&calls.every(u=>u.includes('hh-updated')&&u.includes('search=')),'search asks the anime catalogue');
  // Playing hands the series to the native player with the episode number from the stream id.
  played.length=0;
  run("playMovie({id:'tien-nghich',type:'series',t:'Tiên Nghịch',poster:'p.jpg',streamId:'tien-nghich:1:7'})");
  assert.deepEqual(played[0],['tien-nghich',7,'Tiên Nghịch','p.jpg']);
  run("playMovie({id:'tien-nghich',type:'series',t:'Tiên Nghịch'})");
  assert.equal(played[1][1],0,'no episode means continue');
  // What the native player recorded comes back as "Xem tiếp" and progress.
  run("window.aniBoltHistory([{slug:'mu-than',title:'Mục Thần Ký',poster:'p.jpg',episode:12,pos:600,dur:1200,at:5}])");
  assert.equal(JSON.parse(storage.get('anibolt.watched'))['series:mu-than'].id,'mu-than:1:12');
  assert.equal(JSON.parse(storage.get('anibolt.progress'))['mu-than:1:12'].t,600);
  assert.equal(JSON.parse(storage.get('anibolt.history'))['series:mu-than'].at,5);
  run("window.aniBoltHistory('nonsense');window.aniBoltHistory([{slug:1,episode:2},{slug:'x',episode:0}])");
  const w=JSON.parse(storage.get('anibolt.watched'));assert(!('series:x' in w)&&!('series:1' in w),'bad entries ignored');
  // No CineBolt storage keys, bridge or film sources are left in the screens (comments may mention CineBolt).
  for(const name of ['app.js','player.js','index.html']){
    const src=fs.readFileSync('ui/'+name,'utf8');
    assert(!/['"`]cinebolt\.|window\.CineBolt|cineBoltOk|['"`]kkphim/.test(src),name+' still uses CineBolt keys, bridge or sources');
  }
  assert(/AniBolt/.test(fs.readFileSync('ui/index.html','utf8')));
  assert(/#f15a24/i.test(fs.readFileSync('ui/tv.css','utf8')));
  // Hero art layers the (often 404ing) background over the poster so a broken background falls back to the poster.
  const ls=run("artStyle({t:'x',background:'https://a/bg.jpg',poster:'https://a/poster.jpg'})");
  assert(ls.includes('url("https://a/bg.jpg")')&&ls.includes('url("https://a/poster.jpg")'),'landscape layers background and poster');
  assert(ls.indexOf('https://a/bg.jpg')<ls.indexOf('https://a/poster.jpg'),'landscape background before poster');
  const ps=run("artStyle({t:'x',background:'https://a/bg.jpg',poster:'https://a/poster.jpg'},true)");
  assert(ps.includes('url("https://a/poster.jpg")')&&!ps.includes('https://a/bg.jpg'),'portrait uses the poster only');
  const pb=run("artStyle({t:'x',background:'https://a/bg.jpg'},true)");
  assert(pb.includes('url("https://a/bg.jpg")'),'portrait without a poster uses the background');
  const same=run("artStyle({t:'x',background:'https://a/bg.jpg',poster:'https://a/bg.jpg'})");
  assert.equal(same.split('url(').length,2,'duplicate url rendered once');
  const unsafe=run("artStyle({t:'x',background:'javascript:alert(1)',poster:'https://a/p.jpg'})");
  assert(unsafe.includes('https://a/p.jpg')&&!unsafe.includes('javascript:'),'unsafe url dropped');
  const none=run("artStyle({t:'x'})");
  assert(none.includes('radial-gradient')&&!none.includes('url('),'generated art when no image');
  // Removing from "Xem tiếp" also tells the native app to drop its watch history, and still clears local state without a bridge.
  const removed=[];context.window.AniBolt.removeHistory=(...a)=>removed.push(a);
  run("window.aniBoltHistory([{slug:'mu-than',title:'Mục Thần Ký',episode:12,pos:600,dur:1200,at:5},{slug:'tien-nghich',title:'Tiên Nghịch',episode:3,pos:100,dur:1200,at:6}])");
  assert.equal(run("removeContinue({id:'mu-than',type:'series',t:'Mục Thần Ký'})"),true,'removeContinue returns true');
  assert.deepEqual(removed,[['mu-than']],'native history removed once with slug');
  const hist=JSON.parse(storage.get('anibolt.history'));
  assert(!('series:mu-than' in hist)&&('series:tien-nghich' in hist),'series:mu-than gone, tien-nghich kept');
  assert(!Object.keys(JSON.parse(storage.get('anibolt.progress'))).some(id=>id==='mu-than'||id.startsWith('mu-than:')),'mu-than progress gone');
  assert(!('series:mu-than' in JSON.parse(storage.get('anibolt.watched'))),'mu-than watched gone');
  delete context.window.AniBolt.removeHistory;
  run("window.aniBoltHistory([{slug:'mu-than',title:'Mục Thần Ký',episode:12,pos:600,dur:1200,at:5}])");
  assert.equal(run("removeContinue({id:'mu-than',type:'series',t:'Mục Thần Ký'})"),true,'works without bridge method');
  assert(!('series:mu-than' in JSON.parse(storage.get('anibolt.history'))),'clears storage without bridge');
  context.window.AniBolt.removeHistory=()=>{throw new Error('boom');};
  run("window.aniBoltHistory([{slug:'mu-than',title:'Mục Thần Ký',episode:12,pos:600,dur:1200,at:5}])");
  assert.equal(run("removeContinue({id:'mu-than',type:'series',t:'Mục Thần Ký'})"),true,'throwing bridge does not break removal');
  assert(!('series:mu-than' in JSON.parse(storage.get('anibolt.history'))),'throwing bridge still clears storage');
  context.window.AniBolt.removeHistory=(...a)=>removed.push(a);
  run("window.aniBoltHistory([{slug:'mu-than',title:'Mục Thần Ký',episode:12,pos:600,dur:1200,at:5}])");
  assert('series:mu-than' in JSON.parse(storage.get('anibolt.history')),'history re-added after removal');
  // Donate QR tab renders the QR image and donate quote without network calls.
  calls=[]; await run('openTab(6)');
  assert.equal(calls.length, 0, 'donate tab makes no network calls');
  assert(nodes.get('shelves').innerHTML.includes('donate-qr.jpg'), 'donate tab renders QR');
  assert(nodes.get('shelves').innerHTML.includes('donate-quote'), 'donate tab renders quote');
  // The app ships exactly what is in ui/.
  for(const name of ['app.js','index.html','player.js','tv.css','responsive.css','adaptive.js','logo.svg'])
    assert.equal(fs.readFileSync('ui/'+name,'utf8'),fs.readFileSync('app/src/main/assets/web/'+name,'utf8'),name+' out of sync');
  assert(fs.readFileSync('ui/donate-qr.jpg').equals(fs.readFileSync('app/src/main/assets/web/donate-qr.jpg')),'donate-qr.jpg out of sync');
  console.log('PASS');
})().catch(e=>{console.error(e);process.exit(1);});
