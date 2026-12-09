import React,{useState,useEffect,useCallback,useRef} from 'react';
import {createRoot} from 'react-dom/client';
import {request,authenticate,readDisplayIdentity} from './api.js';
import './styles.css';

function Login({onLogin}){
 const [error,setError]=useState(''),[busy,setBusy]=useState(false);
 async function submit(e){e.preventDefault();if(busy)return;const form=e.currentTarget;const data=new FormData(form);setBusy(true);setError('');
 try{if(location.protocol!=='https:'&&!['localhost','127.0.0.1','[::1]'].includes(location.hostname))throw Error('HTTPS obrigatorio');onLogin(await authenticate(String(data.get('username')).trim(),String(data.get('password'))));}
 catch(err){setError(err.status===401?'Usuario ou senha invalidos.':'Falha de autenticacao.');}finally{form.reset();setBusy(false);}}
 return <main className="login-screen"><section className="login-card"><div className="brand">LiterAlura</div><p>Enterprise V4.0 · Quarkus</p><h1>Acessar plataforma</h1><form onSubmit={submit}><label htmlFor="user">Usuario</label><input id="user" name="username" autoComplete="username" required maxLength={100}/><label htmlFor="pass">Senha</label><input id="pass" name="password" type="password" autoComplete="current-password" required maxLength={72}/>{error&&<p role="alert">{error}</p>}<button disabled={busy}>Entrar</button></form></section></main>;
}
function Catalog({kind,rows,authors,admin,call,reload}){
 const book=kind==='livros',root='/api/v1/'+kind;
 const [edit,setEdit]=useState(null),[error,setError]=useState(''),[busy,setBusy]=useState(false),[search,setSearch]=useState('');
 const [draft,setDraft]=useState({});
 const change=(key,value)=>setDraft(d=>({...d,[key]:value}));
 async function save(e){e.preventDefault();if(busy)return;setBusy(true);setError('');
 const body=book?{titulo:draft.titulo,anoPublicacao:Number(draft.anoPublicacao),autor:{id:Number(draft.autorId)}}:{nome:draft.nome,anoNascimento:Number(draft.anoNascimento),anoFalecimento:draft.anoFalecimento?Number(draft.anoFalecimento):null};
 try{await call(root+(edit?'/'+edit:''),{method:edit?'PUT':'POST',body});setDraft({});setEdit(null);await reload();}catch(err){setError('Falha HTTP '+(err.status??''));}finally{setBusy(false);}}
 async function remove(row){if(busy||!window.confirm('Excluir registro?'))return;setBusy(true);setError('');try{await call(root+'/'+row.id,{method:'DELETE'});await reload();}catch(err){setError(err.status===409?'Autor possui livros vinculados.':'Falha na exclusao.');}finally{setBusy(false);}}
 function begin(row){setEdit(row.id);setDraft({...row,autorId:row.autor?.id??''});}
 return <section className="panel"><h2>Catalogo de {kind}</h2><input aria-label="Pesquisar" value={search} onChange={e=>setSearch(e.target.value)}/>{error&&<p role="alert">{error}</p>}
 {admin&&<form className="catalog-form" onSubmit={save}>
 <label>{book?'Titulo':'Nome'}<input required minLength={2} maxLength={book?200:100} value={draft[book?'titulo':'nome']??''} onChange={e=>change(book?'titulo':'nome',e.target.value)}/></label>
 <label>{book?'Ano de publicacao':'Ano de nascimento'}<input type="number" required min={1000} max={new Date().getFullYear()} value={draft[book?'anoPublicacao':'anoNascimento']??''} onChange={e=>change(book?'anoPublicacao':'anoNascimento',e.target.value)}/></label>
 {book?<label htmlFor="book-author"><span id="book-author-label">Autor</span><select id="book-author" aria-labelledby="book-author-label" required value={draft.autorId??''} onChange={e=>change('autorId',e.target.value)}><option value="">Selecione</option>{authors.map(a=><option key={a.id} value={a.id}>{a.nome}</option>)}</select></label>:<label>Ano de falecimento<input type="number" min={1000} max={new Date().getFullYear()} value={draft.anoFalecimento??''} onChange={e=>change('anoFalecimento',e.target.value)}/></label>}
 <button disabled={busy}>{edit?'Salvar alteracao':'Cadastrar'}</button>{edit&&<button type="button" onClick={()=>{setEdit(null);setDraft({});}}>Cancelar</button>}</form>}
 <div className="table-wrap"><table><thead><tr><th>ID</th><th>{book?'Titulo':'Nome'}</th><th>Ano</th><th>{book?'Autor':'Falecimento'}</th>{admin&&<th>Acoes</th>}</tr></thead><tbody>{rows.filter(r=>JSON.stringify(r).toLowerCase().includes(search.toLowerCase())).map(r=><tr key={r.id}><td>{r.id}</td><td>{book?r.titulo:r.nome}</td><td>{book?r.anoPublicacao:r.anoNascimento}</td><td>{book?r.autor?.nome:r.anoFalecimento??'-'}</td>{admin&&<td className="actions"><button disabled={busy} onClick={()=>begin(r)}>Editar</button><button disabled={busy} onClick={()=>remove(r)}>Excluir</button></td>}</tr>)}</tbody></table></div></section>;
}
// Swagger runs in a sandboxed opaque-origin frame. Assets and spec are fetched
// with ADMIN Bearer credentials by the parent; no cookies, public asset bypass,
// token transfer, or external requests. Read-only interactive API calls use a
// validated postMessage bridge; the frame never receives the token.
function Docs({token,onLogout}){
 const ref=useRef(null),[html,setHtml]=useState(''),[error,setError]=useState('');
 useEffect(()=>{let active=true;const controller=new AbortController();
 async function load(){
  try{
   async function fetchDoc(path,accept){const r=await fetch(path,{headers:{Authorization:'Bearer '+token,Accept:accept},credentials:'omit',cache:'no-store',redirect:'error',signal:controller.signal});if(!r.ok)throw Object.assign(Error('Documentacao indisponivel'),{status:r.status});return r;}
   const [spec,js,css]=await Promise.all([fetchDoc('/q/openapi','application/json').then(r=>r.json()),fetchDoc('/q/swagger-ui/swagger-ui-bundle.js','application/javascript').then(r=>r.text()),fetchDoc('/q/swagger-ui/swagger-ui.css','text/css').then(r=>r.text())]);
   // No external references; only known local GET operations are enabled.
   spec.servers=[{url:location.origin}];
   const encoded=JSON.stringify(spec).replace(/</g,'\\u003c');
   const parentOrigin=JSON.stringify(location.origin);
   const bridge=`const pending=new Map();let seq=0;const parentOrigin=${parentOrigin};
   addEventListener('message',e=>{if(e.source!==parent||e.origin!==parentOrigin)return;const p=pending.get(e.data?.id);if(!p)return;pending.delete(e.data.id);e.data.error?p.reject(Error(e.data.error)):p.resolve(e.data.response);});
   function proxyFetch(req){return new Promise((resolve,reject)=>{const id=++seq;pending.set(id,{resolve,reject});parent.postMessage({type:'v40-doc-get',id,url:req.url,method:req.method},parentOrigin);setTimeout(()=>{if(pending.delete(id))reject(Error('Timeout'));},15000);});}
   SwaggerUIBundle({spec:${encoded},dom_id:'#swagger-ui',presets:[SwaggerUIBundle.presets.apis],supportedSubmitMethods:['get'],persistAuthorization:false,validatorUrl:null,requestInterceptor:r=>{const u=new URL(r.url,parentOrigin);if(u.origin!==parentOrigin||r.method.toUpperCase()!=='GET')throw Error('Blocked');return r;},userFetch:async(url,opts)=>{const r=await proxyFetch({url,method:opts?.method||'GET'});return new Response(r.body,{status:r.status,headers:{'Content-Type':'application/json'}});}});`;
   // userFetch support varies by Swagger version; use window.fetch bridge too.
   const shim=`const nativeFetch=window.fetch;window.fetch=async(input,opts={})=>{const url=typeof input==='string'?input:input.url;const r=await proxyFetch({url,method:opts.method||input.method||'GET'});return new Response(r.body,{status:r.status,headers:{'Content-Type':'application/json'}});};`;
   const script=bridge.replace('SwaggerUIBundle({',shim+'\\nSwaggerUIBundle({');
   const markup='<!doctype html><html><head><meta charset="utf-8"><meta http-equiv="Content-Security-Policy" content="default-src \'none\'; script-src \'unsafe-inline\'; style-src \'unsafe-inline\'; img-src data:; connect-src \'none\'"><style>'+css.replace(/<\/style/gi,'<\\/style')+'</style></head><body><div id="swagger-ui"></div><script>'+js.replace(/<\/script/gi,'<\\/script')+'</script><script>'+script.replace(/<\/script/gi,'<\\/script')+'</script></body></html>';
   if(active)setHtml(markup);
  }catch(err){if(active){if(err.status===401)onLogout();else setError('Documentacao indisponivel.');}}
 }
 async function handle(e){
  if(!active||e.source!==ref.current?.contentWindow||e.origin!=='null'||e.data?.type!=='v40-doc-get'||!Number.isSafeInteger(e.data.id))return;
  const source=e.source,id=e.data.id;
  try{const u=new URL(e.data.url,location.origin);if(u.origin!==location.origin||String(e.data.method).toUpperCase()!=='GET'||!/^\/api\/v1\/(?:autores|livros)(?:\/[1-9][0-9]*)?$|^\/api\/v1\/(?:status|monitoramento\/kafka)$/.test(u.pathname)||u.search||u.hash)throw Error('Blocked');
   const r=await fetch(u,{headers:{Authorization:'Bearer '+token,Accept:'application/json'},cache:'no-store',credentials:'omit',redirect:'error',signal:controller.signal});if(r.status===401){onLogout();return;}const body=await r.text();if(active)source.postMessage({id,response:{status:r.status,body}},'*');
  }catch{if(active)source.postMessage({id,error:'Operacao indisponivel'},'*');}
 }
 window.addEventListener('message',handle);load();return()=>{active=false;controller.abort();window.removeEventListener('message',handle);};
 },[token,onLogout]);
 return <section className="panel"><h2>Documentacao interativa</h2><p>Somente consultas GET. Operacoes de escrita pelo catalogo.</p>{error&&<p role="alert">{error}</p>}{html&&<iframe ref={ref} title="Swagger protegido" className="docs-frame" sandbox="allow-scripts" srcDoc={html}/>}</section>;
}
function Dashboard({session,onLogout}){
 const [page,setPage]=useState('Dashboard'),[books,setBooks]=useState([]),[authors,setAuthors]=useState([]),[events,setEvents]=useState([]),[health,setHealth]=useState('Verificando'),[error,setError]=useState('');
 const identity=readDisplayIdentity(session.token),admin=identity.roles?.includes('ROLE_ADMIN');
 const call=useCallback(async(path,opts={})=>{try{return await request(path,{...opts,token:session.token});}catch(err){if(err.status===401)onLogout();throw err;}},[session.token,onLogout]);
 const reload=useCallback(async()=>{try{const [b,a,h]=await Promise.all([call('/api/v1/livros'),call('/api/v1/autores'),request('/q/health/ready')]);setBooks(b);setAuthors(a);setHealth(h.status==='UP'?'Online':'Indisponivel');if(admin)setEvents(await call('/api/v1/monitoramento/kafka'));setError('');}catch{setError('Falha ao carregar dados.');}},[call,admin]);
 useEffect(()=>{reload();},[reload]);
 return <div className="layout"><aside className="sidebar"><div className="brand">LiterAlura</div><small>QUARKUS V4.0</small><nav>{['Dashboard','Livros','Autores',...(admin?['Kafka','Documentacao']:[])].map(x=><button key={x} onClick={()=>{setPage(x);if(x==='Kafka')reload();}}>{x}</button>)}<button onClick={onLogout}>Sair</button></nav></aside><main className="workspace"><header className="topbar"><h1>{page}</h1><div className="identity">{identity.username}<span className="badge">{admin?'ADMIN':'USER'}</span></div></header><button onClick={reload}>Atualizar dados</button>{error&&<p role="alert">{error}</p>}
 {page==='Dashboard'&&<div className="metrics"><article className="metric">Livros <strong>{books.length}</strong></article><article className="metric">Autores <strong>{authors.length}</strong></article><article className="metric">API Quarkus <strong>{health}</strong></article></div>}
 {['Dashboard','Livros','Autores'].includes(page)&&<Catalog key={page} kind={page==='Autores'?'autores':'livros'} rows={page==='Autores'?authors:books} authors={authors} admin={admin} call={call} reload={reload}/>}
 {admin&&page==='Kafka'&&<section className="panel"><h2>Monitoramento Kafka</h2><table><thead><tr><th>Livro</th><th>Status</th><th>Topico</th></tr></thead><tbody>{events.map(x=><tr key={x.id}><td>{x.titulo}</td><td>{x.status}</td><td>{x.topico}</td></tr>)}</tbody></table></section>}
 {admin&&page==='Documentacao'&&<Docs token={session.token} onLogout={onLogout}/>}</main></div>;
}
function App(){const [session,setSession]=useState(null);const logout=useCallback(()=>setSession(null),[]);useEffect(()=>{if(!session)return;const timer=setTimeout(logout,Math.max(0,session.expiresAt-Date.now()));return()=>clearTimeout(timer);},[session,logout]);return session?<Dashboard session={session} onLogout={logout}/>:<Login onLogin={a=>setSession({token:a.accessToken,expiresAt:Date.now()+a.expiresIn*1000})}/>;}
createRoot(document.getElementById('root')).render(<App/>);
