from playwright.sync_api import sync_playwright
import os
from pathlib import Path
root=Path(__file__).resolve().parents[1]/'src/main/resources/static'
with sync_playwright() as p:
    b=p.chromium.launch(executable_path=os.environ.get('CHROMIUM_PATH'),headless=True,args=['--no-sandbox','--disable-dev-shm-usage'])
    page=b.new_page(viewport={'width':390,'height':844});errors=[];page.on('pageerror',lambda e:errors.append(str(e)))
    html=(root/'index.html').read_text().replace('<link rel="stylesheet" href="/styles.css?v=2">','').replace('<script defer src="/app.js?v=2"></script>','')
    page.set_content(html);page.add_style_tag(content=(root/'styles.css').read_text())
    page.evaluate('''() => {
      Object.defineProperty(window,'localStorage',{value:{getItem:()=>null,setItem:()=>{}}});
      if(!crypto.randomUUID)crypto.randomUUID=()=>String(Math.random()).slice(2);
      window.rows=[{id:1,address:'Näidismaja 1, Tartu',apartment:'12',kind:'COLD_WATER',unit:'m³',reference:'CW12',previous:124,value:null,status:'MISSING',source:null},{id:2,address:'Näidismaja 1, Tartu',apartment:'12',kind:'HOT_WATER',unit:'m³',reference:'HW12',previous:86,value:null,status:'MISSING',source:null}];
      window.fetch=async(path,options={})=>{const json=v=>new Response(JSON.stringify(v),{status:200,headers:{'Content-Type':'application/json'}});if(path==='/api/csrf')return json({token:'mock'});if(path==='/api/me')return json({email:'resident@example.test',role:'RESIDENT',period:'2026-11-01'});if(path.startsWith('/api/meters?'))return json(window.rows);if(path.includes('/reading')||path.includes('/correct')){rows[0].value=Number(JSON.parse(options.body).value);rows[0].status='PENDING';return new Response(null,{status:204});}if(path.includes('/withdraw')){rows[0].value=null;rows[0].status='MISSING';return new Response(null,{status:204});}return new Response(null,{status:404});};
    }''')
    page.add_script_tag(content=(root/'app.js').read_text());page.get_by_role('button',name='Submit reading').first.wait_for(timeout=5000)
    page.get_by_role('textbox',name='Current reading (m³)').first.fill('130');page.get_by_role('button',name='Submit reading').first.click();page.get_by_role('button',name='Edit reading').click();page.get_by_role('dialog').get_by_role('textbox',name='Current reading (m³)').fill('135');page.get_by_role('button',name='Save reading').click();page.get_by_text('135 m³',exact=True).wait_for();page.wait_for_timeout(3700);assert page.locator('#notice').inner_text()==''
    page.get_by_role('button',name='Remove reading').click();page.get_by_role('dialog').get_by_role('button',name='Remove reading').click();page.get_by_role('button',name='Submit reading').first.wait_for()
    page.get_by_role('combobox',name='Choose month').select_option('2026-10');page.get_by_text('Previous months are for viewing only').wait_for();assert page.get_by_role('button',name='Submit reading').count()==0
    page.get_by_role('button',name='Eesti').click();page.get_by_text('Varasemate kuude näite saab ainult vaadata').wait_for();assert not errors,errors
    print('MOCKED DOM PASS: submit/edit/withdraw/toast/month/Estonian');b.close()
