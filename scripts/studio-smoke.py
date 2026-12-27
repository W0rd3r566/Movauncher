import re, subprocess as sp, time, xml.etree.ElementTree as ET
from pathlib import Path
out=Path('shots')
def adb(*args):
    return sp.check_output(['adb',*map(str,args)],timeout=30)
def shell(*args): return adb('shell',*args).decode().strip()
def shot(name):
    time.sleep(1.5)
    (out/(name+'.png')).write_bytes(adb('exec-out','screencap','-p'))
def select(text,click=True,required=True):
    for attempt in range(3):
        time.sleep(1)
        shell('uiautomator','dump','/sdcard/window.xml')
        data=adb('exec-out','cat','/sdcard/window.xml')
        (out/'last.xml').write_bytes(data)
        for n in ET.fromstring(data).iter('node'):
            if text in [n.get('text'),n.get('content-desc')]:
                x,y,r,b=map(int,re.findall(r'\d+',n.get('bounds')))
                if click: shell('input','tap',(x+r)//2,(y+b)//2)
                print('Found',text,flush=True)
                return True
    if required: raise AssertionError(text)
try:
    pkg='org.w0rd3r.movauncher'
    shell('am','start','-W','-n',pkg+'.debug/'+pkg+'.LauncherActivity')
    time.sleep(3)
    shot('01-welcome')
    select('Skip',required=False)
    select('Not now',required=False)
    shot('02-home')
    w,h=map(int,re.findall(r'(\d+)x(\d+)',shell('wm','size'))[-1])
    x,y=w//2,int(h*.72)
    shell('input','swipe',x,y,x,y,1000)
    shot('03-menu')
    select('Launcher')
    shot('04-settings')
    select('Appearance')
    shot('05-appearance')
    select('Style studio')
    shot('06-editor')
    select('Mint')
    shot('07-mint')
    select('Apply style')
    select('Style studio',click=False)
    shot('08-applied')
    shell('cmd','uimode','night','yes')
    shot('09-dark')
    select('Style studio')
    shot('10-dark-editor')
finally:
    shot('last')
    (out/'crashes.txt').write_bytes(adb('logcat','-b','crash','-d'))
