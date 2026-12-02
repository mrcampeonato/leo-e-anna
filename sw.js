// Léo e Anna — sempre busca a versão mais nova; usa o que está guardado só sem internet
const CACHE='leoanna-v17';
const SHELL=['./','index.html','manifest.webmanifest','icon-192.png','icon-512.png','treinos.json'];
self.addEventListener('install',e=>{e.waitUntil(caches.open(CACHE).then(c=>c.addAll(SHELL.map(u=>new Request(u,{cache:'reload'})))));self.skipWaiting()});
self.addEventListener('activate',e=>{e.waitUntil(caches.keys().then(ks=>Promise.all(ks.filter(k=>k!==CACHE).map(k=>caches.delete(k)))).then(()=>self.clients.claim()))});
self.addEventListener('fetch',e=>{
  const u=new URL(e.request.url);
  if(e.request.method!=='GET'||u.origin!==location.origin)return;
  if(e.request.mode==='navigate'&&!/\/leo-e-anna\/(index\.html)?$/.test(u.pathname))return; // outras páginas (ex.: /apk) não passam pelo app
  const dataFile=['treinos.json','cargas.json'].find(f=>u.pathname.endsWith(f));
  const key=dataFile?dataFile:(e.request.mode==='navigate'?'index.html':e.request);
  const req=e.request.mode==='navigate'?new Request(u.href,{cache:'no-cache',credentials:'same-origin'}):new Request(e.request,{cache:'no-cache'});
  e.respondWith(fetch(req).then(r=>{if(r.ok){const cp=r.clone();caches.open(CACHE).then(c=>c.put(key,cp))}return r})
    .catch(()=>caches.match(key).then(m=>m||caches.match('index.html'))));
});
