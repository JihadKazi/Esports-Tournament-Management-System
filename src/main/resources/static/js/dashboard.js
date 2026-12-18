document.addEventListener('DOMContentLoaded',()=>{
  const menu=document.getElementById('mobileMenu'), sidebar=document.getElementById('sidebar');
  menu?.addEventListener('click',()=>sidebar.classList.toggle('open'));
  document.querySelectorAll('.side-nav a').forEach(link=>link.addEventListener('click',()=>{document.querySelectorAll('.side-nav a').forEach(a=>a.classList.remove('active'));link.classList.add('active');sidebar.classList.remove('open')}));
  const search=document.getElementById('teamSearch');
  search?.addEventListener('input',()=>{const q=search.value.toLowerCase().trim();document.querySelectorAll('.team-row').forEach(row=>row.style.display=row.innerText.toLowerCase().includes(q)?'':'none')});
  document.querySelector('.notice-close')?.addEventListener('click',e=>e.currentTarget.closest('.notice').remove());
  document.querySelectorAll('.delete-form').forEach(form=>form.addEventListener('submit',e=>{if(!confirm('Delete this team registration? This action cannot be undone.'))e.preventDefault()}));
  const today=document.getElementById('todayLabel'); if(today){const d=new Date();today.textContent=d.toLocaleDateString('en-US',{weekday:'short',month:'short',day:'numeric',year:'numeric'}).toUpperCase()}
  const sections=[...document.querySelectorAll('main section[id]')];const links=[...document.querySelectorAll('.side-nav a')];
  const observer=new IntersectionObserver(entries=>entries.forEach(entry=>{if(entry.isIntersecting){links.forEach(a=>a.classList.toggle('active',a.getAttribute('href')==='#'+entry.target.id))}}),{rootMargin:'-25% 0px -65% 0px'});sections.forEach(s=>observer.observe(s));
  document.querySelectorAll('form').forEach(form=>form.addEventListener('submit',()=>{const btn=form.querySelector('button[type="submit"],button:not([type])');if(btn && !form.classList.contains('delete-form')){btn.dataset.original=btn.innerHTML;btn.innerHTML='Processing…';btn.style.opacity='.75'}}));
});