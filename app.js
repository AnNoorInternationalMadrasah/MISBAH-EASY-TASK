const $=id=>document.getElementById(id), read=k=>JSON.parse(localStorage.getItem(k)||'[]'), write=(k,v)=>localStorage.setItem(k,JSON.stringify(v));
let soundOn=localStorage.getItem('soundOn')!=='false', ringtone=localStorage.getItem('ringtone')||'';
function beep(){if(!soundOn)return;try{let c=new(window.AudioContext||window.webkitAudioContext)(),o=c.createOscillator(),g=c.createGain();o.connect(g);g.connect(c.destination);o.frequency.value=620;g.gain.value=.025;o.start();o.stop(c.currentTime+.055)}catch(e){}}
function toggleSound(){soundOn=!soundOn;localStorage.setItem('soundOn',soundOn);$('soundBtn').textContent=soundOn?'🔊 Sound ON':'🔇 Sound OFF'}
function show(id){document.querySelectorAll('.panel').forEach(x=>x.classList.add('hidden'));$(id).classList.remove('hidden');beep();if(id==='calendar')renderCalendar()}
function chooseTone(){if(window.AndroidApp)AndroidApp.chooseRingtone();else alert('ফোনের অ্যাপের মধ্যে এই সুবিধা পাওয়া যাবে')}
window.onRingtonePicked=u=>{ringtone=u;localStorage.setItem('ringtone',u);$('toneLabel').textContent='কাস্টম রিংটোন নির্বাচিত';beep()}
function addTask(){let name=$('taskName').value.trim(),dt=$('taskDate').value;if(!name||!dt)return alert('কাজের নাম ও তারিখ/সময় দিন');let at=new Date(dt).getTime();if(!Number.isFinite(at))return;let t={id:String(Date.now()),name,date:dt,time:at,note:$('taskNote').value,done:false,ringtone};let a=read('tasks');a.push(t);write('tasks',a);if(window.AndroidApp)AndroidApp.scheduleTask(t.id,t.name,t.note,t.time,t.ringtone||'');$('taskName').value='';$('taskNote').value='';render();beep()}
function esc(s){return String(s||'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]))}
function render(){$('taskList').innerHTML=read('tasks').map(t=>`<div class="item"><b>${esc(t.name)}</b> ${t.done?'✓':''}<br>${esc(t.date)}<br>${esc(t.note)}<br><button onclick="delTask('${t.id}')">Delete</button><button onclick="markDone('${t.id}')">Done</button></div>`).join('');$('noteList').innerHTML=read('notes').map(n=>`<div class="item"><b>${esc(n.title)}</b><p>${esc(n.body)}</p><button onclick="del('notes','${n.id}')">Delete</button></div>`).join('');$('savedFiles').innerHTML=read('htmlFiles').map(f=>`<div class="item">${esc(f.name)} <button onclick="loadFile('${f.id}')">Edit</button><button onclick="del('htmlFiles','${f.id}')">Delete</button></div>`).join('')}
function delTask(id){if(window.AndroidApp)AndroidApp.cancelTask(id);write('tasks',read('tasks').filter(x=>x.id!==id));render()}
function markDone(id){let a=read('tasks').map(t=>t.id===id?{...t,done:!t.done}:t);write('tasks',a);let updated=a.find(t=>t.id===id);if(updated&&window.AndroidApp){if(updated.done)AndroidApp.cancelTask(id);else if(updated.time>Date.now())AndroidApp.scheduleTask(updated.id,updated.name,updated.note||'',updated.time,updated.ringtone||'')}render()}
function del(k,id){write(k,read(k).filter(x=>String(x.id)!==String(id)));render()}
function clearAll(k){if(!confirm('সবগুলো মুছে ফেলবেন?'))return;if(k==='tasks'&&window.AndroidApp)read('tasks').forEach(t=>AndroidApp.cancelTask(t.id));write(k,[]);render()}
function addNote(){let title=$('noteTitle').value.trim(),body=$('noteBody').value;if(!title&&!body)return;let a=read('notes');a.push({id:String(Date.now()),title,body});write('notes',a);$('noteTitle').value='';$('noteBody').value='';render();beep()}
function previewCode(){$('preview').innerHTML=$('htmlCode').value}
function saveCode(){let a=read('htmlFiles');a.push({id:String(Date.now()),name:$('fileName').value||'untitled.html',code:$('htmlCode').value});write('htmlFiles',a);render()}
function loadFile(id){let f=read('htmlFiles').find(x=>x.id===id);if(f){$('fileName').value=f.name;$('htmlCode').value=f.code;show('editor')}}
function setTheme(t){let m={emerald:['#061c18','#0b3028','#12c76a','#f4fff8'],blue:['#07172c','#102e52','#48a5ff','#f4f9ff'],purple:['#21102e','#3c2052','#c084fc','#fff7ff'],red:['#2b1010','#4a2020','#fb7185','#fff5f5'],gold:['#241b08','#453515','#fbbf24','#fffbea'],teal:['#062321','#0d3d3a','#2dd4bf','#effffc'],dark:['#080808','#202020','#bdbdbd','#ffffff']};let v=m[t];['--bg','--card','--accent','--fg'].forEach((k,i)=>document.documentElement.style.setProperty(k,v[i]));localStorage.setItem('theme',t)}
function setLang(v){localStorage.setItem('lang',v);document.documentElement.dir=['ar','ur','fa'].includes(v)?'rtl':'ltr';alert('ভাষা ও লেখার দিক সংরক্ষিত হয়েছে। এই build-এ সব ভাষার পূর্ণ অনুবাদ নেই।')}
function backup(){let data={tasks:read('tasks'),notes:read('notes'),htmlFiles:read('htmlFiles')},b=new Blob([JSON.stringify(data,null,2)],{type:'application/json'}),a=document.createElement('a');a.href=URL.createObjectURL(b);a.download='MISBAH_EASY_TASK_BACKUP.json';a.click();URL.revokeObjectURL(a.href)}
function restoreBackup(e){let f=e.target.files[0];if(!f)return;let r=new FileReader();r.onload=()=>{try{let d=JSON.parse(r.result);['tasks','notes','htmlFiles'].forEach(k=>{if(Array.isArray(d[k]))write(k,d[k])});if(window.AndroidApp){read('tasks').forEach(t=>{if(!t.done&&t.time>Date.now())AndroidApp.scheduleTask(t.id,t.name,t.note||'',t.time,t.ringtone||'')})}render();alert('Backup restored ও রিমাইন্ডার পুনরায় সেট হয়েছে')}catch(x){alert('Backup file ঠিক নয়')}};r.readAsText(f)}
function shareApp(){if(window.AndroidApp)AndroidApp.shareInstalledApk();else if(navigator.share)navigator.share({title:'MISBAH EASY TASK',text:'MISBAH EASY TASK — DEVELOPER WITH 💝 HM Abu Sayed Misbah'});else alert('Share সুবিধা পাওয়া যায়নি')}
const holidays={
'2027-01-24':'শব-ই-বরাত (চাঁদ দেখা সাপেক্ষে)',
'2027-02-21':'শহীদ দিবস ও আন্তর্জাতিক মাতৃভাষা দিবস',
'2027-03-07':'শব-ই-কদর (চাঁদ দেখা সাপেক্ষে)',
'2027-03-08':'ঈদুল ফিতরের ছুটি',
'2027-03-09':'ঈদুল ফিতরের ছুটি',
'2027-03-10':'ঈদুল ফিতর',
'2027-03-11':'ঈদুল ফিতরের ছুটি',
'2027-03-12':'ঈদুল ফিতরের ছুটি',
'2027-03-26':'স্বাধীনতা ও জাতীয় দিবস',
'2027-04-14':'বাংলা নববর্ষ',
'2027-05-01':'মে দিবস',
'2027-05-15':'ঈদুল আজহার ছুটি',
'2027-05-16':'ঈদুল আজহার ছুটি',
'2027-05-17':'ঈদুল আজহা',
'2027-05-18':'ঈদুল আজহার ছুটি',
'2027-05-19':'ঈদুল আজহার ছুটি',
'2027-05-20':'ঈদুল আজহার ছুটি / বুদ্ধ পূর্ণিমা',
'2027-06-16':'আশুরা (চাঁদ দেখা সাপেক্ষে)',
'2027-08-05':'জুলাই গণ-অভ্যুত্থান দিবস',
'2027-08-15':'ঈদে মিলাদুন্নবী (চাঁদ দেখা সাপেক্ষে)',
'2027-08-25':'জন্মাষ্টমী',
'2027-10-09':'দুর্গাপূজা (নবমী)',
'2027-10-10':'দুর্গাপূজা (বিজয়া দশমী)',
'2027-11-07':'জাতীয় বিপ্লব ও সংহতি দিবস',
'2027-12-16':'বিজয় দিবস',
'2027-12-25':'বড়দিন'
};
function renderCalendar(){let y=+$('calYear').value,m=+$('calMonth').value||0,first=new Date(y,m,1).getDay(),count=new Date(y,m+1,0).getDate(),names=['রবি','সোম','মঙ্গল','বুধ','বৃহঃ','শুক্র','শনি'];$('calendarGrid').innerHTML=names.map(n=>`<div class="day">${n}</div>`).join('');for(let i=0;i<first;i++)$('calendarGrid').innerHTML+='<div></div>';for(let d=1;d<=count;d++){let key=`${y}-${String(m+1).padStart(2,'0')}-${String(d).padStart(2,'0')}`,h=holidays[key];$('calendarGrid').innerHTML+=`<div class="day ${h?'holiday':''} ${(new Date(y,m,d).getDay()===5||new Date(y,m,d).getDay()===6)?'weekend':''}" onclick="showHoliday('${key}')">${d}${h?'•':''}</div>`}}
function showHoliday(k){$('holidayInfo').textContent=holidays[k]||'এই তারিখের জন্য তালিকাভুক্ত সরকারি ছুটি নেই। স্কুল/মাদ্রাসার নিজস্ব ছুটি আলাদা হতে পারে।'}
window.addEventListener('load',()=>{let months=['জানুয়ারি','ফেব্রুয়ারি','মার্চ','এপ্রিল','মে','জুন','জুলাই','আগস্ট','সেপ্টেম্বর','অক্টোবর','নভেম্বর','ডিসেম্বর'];$('calMonth').innerHTML=months.map((m,i)=>`<option value="${i}">${m}</option>`).join('');$('calMonth').value=new Date().getMonth();render();let t=localStorage.getItem('theme');if(t)setTheme(t);let l=localStorage.getItem('lang');if(l){$('lang').value=l;document.documentElement.dir=['ar','ur','fa'].includes(l)?'rtl':'ltr'}$('toneLabel').textContent=ringtone?'কাস্টম রিংটোন নির্বাচিত':'ডিফল্ট টোন';setTimeout(()=>$('splash')?.remove(),2500)});
