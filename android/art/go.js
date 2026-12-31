const {chromium}=require('playwright'),http=require('http'),fs=require('fs'),path=require('path');
const s=http.createServer((q,r)=>fs.readFile(path.join('/tmp/three',q.url.split('?')[0]),(e,d)=>{r.writeHead(e?404:200,{'content-type':/js$/.test(q.url)?'text/javascript':'text/html'});r.end(d)})).listen(8200);
(async()=>{const b=await chromium.launch({args:['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader']}),p=await b.newPage();p.on('console',m=>/rror/.test(m.text())&&console.log(m.text()));p.on('pageerror',e=>console.log(e.message));
await p.goto('http://localhost:8200/icons.html');await p.waitForFunction('window.ready',null,{timeout:60000});
for(const n of await p.evaluate('names')){const u=await p.evaluate(n=>draw(n),n);fs.writeFileSync(`out/${n}.png`,Buffer.from(u.split(',')[1],'base64'))}await b.close();s.close()})()
