const $ = id => document.getElementById(id);
let incidents = [], editing = null;
async function api(path='', options={}) {
  const response = await fetch('/incidents'+path, options);
  if (!response.ok) throw new Error('Request failed (HTTP '+response.status+')');
  return response.status===204 ? null : response.json();
}
function element(tag, text, className) { const e=document.createElement(tag); e.textContent=text; if(className)e.className=className; return e; }
function render(){
  $('total').textContent=incidents.length;
  $('open').textContent=incidents.filter(i=>i.status==='OPEN').length;
  $('high').textContent=incidents.filter(i=>i.status!=='RESOLVED'&&['HIGH','CRITICAL'].includes(i.severity)).length;
  $('resolved').textContent=incidents.filter(i=>i.status==='RESOLVED').length;
  const search=$('search').value.toLowerCase(); const filter=$('filter').value;
  const visible=incidents.filter(i=>(!filter||i.status===filter)&&[i.title,i.category,i.description,String(i.id)].some(v=>v.toLowerCase().includes(search)));
  $('count').textContent=visible.length+' incidents'; $('rows').replaceChildren();
  for(const i of visible){
    const row=document.createElement('tr'); const name=element('td',i.title); name.append(element('small','#'+i.id+' • '+new Date(i.createdAt).toLocaleDateString())); row.append(name);
    for(const v of [i.severity,i.status]){const cell=document.createElement('td');cell.append(element('span',v,'tag '+v));row.append(cell);}
    row.append(element('td',i.category)); const actions=document.createElement('td'); const edit=element('button','Edit','secondary edit');edit.onclick=()=>openEditor(i); const remove=element('button','Delete','delete');remove.onclick=async()=>{if(!confirm('Delete this incident?'))return;try{await api('/'+i.id,{method:'DELETE'});await load();}catch(e){showError(e);}};actions.append(edit,remove);row.append(actions);$('rows').append(row);
  }
  if(!visible.length){const row=document.createElement('tr');const cell=element('td','No incidents match your filters.');cell.colSpan=5;row.append(cell);$('rows').append(row);}
}
function showError(e){$('error').hidden=false;$('error').textContent=e.message;}
async function load(){try{incidents=await api();$('error').hidden=true;render();}catch(e){showError(e);}}
function openEditor(i){editing=i?.id??null;$('form').reset();$('formerror').textContent='';$('formtitle').textContent=i?'Edit incident #'+i.id:'New incident';if(i)for(const field of ['title','severity','status','category','description'])$('form').elements[field].value=i[field];$('editor').showModal();}
$('new').onclick=()=>openEditor();$('close').onclick=()=>$('editor').close();$('search').oninput=render;$('filter').onchange=render;
$('form').onsubmit=async e=>{e.preventDefault();const data=Object.fromEntries(new FormData(e.target));try{await api(editing===null?'':'/'+editing,{method:editing===null?'POST':'PUT',headers:{'Content-Type':'application/json'},body:JSON.stringify(data)});$('editor').close();await load();}catch(err){$('formerror').textContent=err.message;}};
load();
