// Léo e Anna — funciona offline; treinos sempre buscados da rede primeiro
const CACHE='leoanna-v3';
const SHELL=['./','index.html','manifest.webmanifest','icon-192.png','icon-512.png','treinos.json'];
self.addEventListener('install',e=>{e.waitUntil(caches.open(CACHE).then(c=>c.addAll(SHELL)));self.skipWaiting()});
self.addEventListener('activate',e=>{e.waitUntil(caches.keys().then(ks=>Promise.all(ks.filter(k=>k!==CACHE).map(k=>caches.delete(k)))).then(()=>self.clients.claim()))});
self.addEventListener('fetch',e=>{
  const u=new URL(e.request.url);
  if(e.request.method!=='GET'||u.origin!==location.origin)return;
  // rede primeiro (treino e app sempre atualizados); cache só sem internet
  e.respondWith(fetch(e.request).then(r=>{if(r.ok){const k=u.pathname.endsWith('treinos.json')?'treinos.json':e.request;const cp=r.clone();caches.open(CACHE).then(c=>c.put(k,cp))}return r})
    .catch(()=>caches.match(u.pathname.endsWith('treinos.json')?'treinos.json':e.request).then(m=>m||caches.match('index.html'))));
});
