from pathlib import Path
import json,re,math,xml.etree.ElementTree as ET
import cairosvg
from PIL import Image,ImageDraw,ImageFont
P=Path(__file__).resolve().parents[2]; S=P/'source/svg'; D=P/'android_overlay/app/src/main/res/drawable'; D.mkdir(parents=True,exist_ok=True)
# Each entry is (closed silhouette paths for active fill, detail paths, points represented as circles)
I={}
def add(n,body='',lines='',dots=[]): I[n]=(body,lines,dots)
add('Map','M3.5 6 L9 3.8 L15 6 L20.5 3.8 V18 L15 20.2 L9 18 L3.5 20.2 Z','M9 4 V18 M15 6 V20','')
add('Drop','M12 3 C15.8 3 18 5.7 18 9 C18 12.8 14.3 15.4 12 17 C9.7 15.4 6 12.8 6 9 C6 5.7 8.2 3 12 3 Z','M6 18 C3.2 19 5.8 21 12 21 C18.2 21 20.8 19 18 18',[(12,9,1.6)])
add('Pick','M8 10 L12 7.5 L16 10 L12 12.5 Z','M12 3 V6 M9.5 5.5 L12 3 L14.5 5.5 M12 12.5 V16 M6 17 C3 18.2 5 20.5 12 20.5 C19 20.5 21 18.2 18 17')
add('Spaces','M3.5 8 L12 3.5 L20.5 8 L12 12.5 Z','M3.5 12 L12 16.5 L20.5 12 M3.5 16 L12 20.5 L20.5 16')
add('Friends','M8 4.2 A3.5 3.5 0 1 1 8 11.2 A3.5 3.5 0 1 1 8 4.2 Z M16.5 7 A3 3 0 1 1 16.5 13 A3 3 0 1 1 16.5 7 Z','M2.8 19 V17.5 C2.8 13.4 13.2 13.4 13.2 17.5 V19 M15.5 15 C18.9 14.3 21.2 16.1 21.2 19')
add('Chat','M4 5.5 Q4 3.5 7 3.5 H17 Q20.5 3.5 20.5 7 V13.5 Q20.5 17 17 17 H10 L5 20 V16.5 Q3.5 16 3.5 13.5 Z','',[(8,10.3,1),(12,10.3,1),(16,10.3,1)])
add('Library','M6 8 H18 Q20.5 8 20.5 10.5 V19 Q20.5 21 18 21 H6 Q3.5 21 3.5 19 V10.5 Q3.5 8 6 8 Z','M6 5 V4 Q6 3 8 3 H16 Q18 3 18 4 V5 M9 13 H15')
add('Search','M10 3.5 A6.5 6.5 0 1 1 10 16.5 A6.5 6.5 0 1 1 10 3.5 Z','M15 15 L21 21')
add('Settings','M12 3 L14 5.7 L17.5 5.4 L18.7 8.7 L21 12 L18.7 15.3 L17.5 18.6 L14 18.3 L12 21 L10 18.3 L6.5 18.6 L5.3 15.3 L3 12 L5.3 8.7 L6.5 5.4 L10 5.7 Z','M12 8.5 A3.5 3.5 0 1 1 12 15.5 A3.5 3.5 0 1 1 12 8.5 Z')
add('Profile','M12 3.5 A4 4 0 1 1 12 11.5 A4 4 0 1 1 12 3.5 Z M4 20 V18 C4 12.7 20 12.7 20 18 V20 Z')
add('Notifications','M5 16 Q7.2 13.5 7.2 8.5 Q7.2 4 12 3.5 Q16.8 4 16.8 8.5 Q16.8 13.5 19 16 Z','M9.5 19 Q12 22 14.5 19')
add('Camera','M4 7 H8 L9.5 4 H14.5 L16 7 H20 Q21 7 21 9 V18 Q21 20 19 20 H5 Q3 20 3 18 V9 Q3 7 4 7 Z','M12 9 A3.7 3.7 0 1 1 12 16.4 A3.7 3.7 0 1 1 12 9 Z',[(18,9.5,.8)])
add('Photo','M5 4 H19 Q21 4 21 6 V18 Q21 20 19 20 H5 Q3 20 3 18 V6 Q3 4 5 4 Z','M3 16 L8.5 10.5 L12.5 14.5 L15.5 11.5 L21 17',[(16.5,8,1.4)])
add('Video','M5 4 H19 Q21 4 21 6 V18 Q21 20 19 20 H5 Q3 20 3 18 V6 Q3 4 5 4 Z','M10 8 L16 12 L10 16 Z')
add('Audio','M9 5 A3 3 0 0 1 15 5 V12 A3 3 0 0 1 9 12 Z','M5.5 11.5 V12 A6.5 6.5 0 0 0 18.5 12 V11.5 M12 18.5 V21 M9 21 H15')
add('File','M6 3 H14 L20 9 V19 Q20 21 18 21 H6 Q4 21 4 19 V5 Q4 3 6 3 Z','M14 3 V9 H20 M8 13 H16 M8 16 H14')
add('Music','M9 7 V18 M9 7 L19 4 V15','M9 10 L19 7 M9 17 C6 15 3.5 17 3.5 19 C3.5 21 9 21 9 18 M19 14 C16 12 13.5 14 13.5 16 C13.5 18 19 18 19 15')
add('Link','','M9.5 8 L12.8 4.7 A4.3 4.3 0 0 1 18.9 10.8 L15.8 14 M14.5 16 L11.2 19.3 A4.3 4.3 0 0 1 5.1 13.2 L8.2 10 M8.8 15.2 L15.2 8.8')
add('Capsule','M5.6 11.7 L11.7 5.6 A4.8 4.8 0 0 1 18.4 12.3 L12.3 18.4 A4.8 4.8 0 0 1 5.6 11.7 Z','M9 8.3 L15.7 15 M14.2 6.8 Q17.2 6.4 17.4 9.3')
add('Location','M12 6.3 A5.7 5.7 0 1 1 12 17.7 A5.7 5.7 0 1 1 12 6.3 Z','M12 2.5 V6 M12 18 V21.5 M2.5 12 H6 M18 12 H21.5',[(12,12,1.6)])
add('Compass','M12 3 A9 9 0 1 1 12 21 A9 9 0 1 1 12 3 Z','M8 16 L10.4 10.4 L16 8 L13.6 13.6 Z')
add('Radar','M12 3 A9 9 0 1 1 12 21 A9 9 0 1 1 12 3 Z','M12 7 A5 5 0 1 0 17 12 M12 12 L19 5',[(12,12,1),(16,15,1)])
add('Refresh','','M19.5 8 A8 8 0 1 0 20 15 M20 3.5 V8.5 H15')
add('Share','M17.5 3 A2.5 2.5 0 1 1 17.5 8 A2.5 2.5 0 1 1 17.5 3 Z M6.5 9.5 A2.5 2.5 0 1 1 6.5 14.5 A2.5 2.5 0 1 1 6.5 9.5 Z M17.5 16 A2.5 2.5 0 1 1 17.5 21 A2.5 2.5 0 1 1 17.5 16 Z','M8.8 10.5 L15.3 6.7 M8.8 13.5 L15.3 17.3')
add('Copy','M9 8 H19 Q21 8 21 10 V19 Q21 21 19 21 H9 Q7 21 7 19 V10 Q7 8 9 8 Z','M16 5 V4 Q16 3 14 3 H5 Q3 3 3 5 V15 Q3 17 5 17')
add('Move','','M12 3 V21 M3 12 H21 M9 6 L12 3 L15 6 M9 18 L12 21 L15 18 M6 9 L3 12 L6 15 M18 9 L21 12 L18 15')
add('Lock','M6 10 H18 Q20 10 20 12 V19 Q20 21 18 21 H6 Q4 21 4 19 V12 Q4 10 6 10 Z','M8 10 V7 A4 4 0 0 1 16 7 V10 M12 15 V17',[(12,14.5,.8)])
add('Unlock','M6 10 H18 Q20 10 20 12 V19 Q20 21 18 21 H6 Q4 21 4 19 V12 Q4 10 6 10 Z','M8 10 V7 A4 4 0 0 1 16 7 M12 15 V17',[(12,14.5,.8)])
add('Ghost','M5 12 Q5 4 12 4 Q19 4 19 12 V20 L15.5 17.5 L12 20 L8.5 17.5 L5 20 Z','',[(9.5,11.5,1),(14.5,11.5,1)])
add('Layers','M3 8 L12 3.5 L21 8 L12 12.5 Z','M3 12 L12 16.5 L21 12 M3 16 L12 20.5 L21 16')
add('Filter','','M3.5 6 H20.5 M6 12 H18 M9 18 H15',[(8,6,1.6),(15,12,1.6),(11,18,1.6)])
add('Calendar','M5 5 H19 Q21 5 21 7 V19 Q21 21 19 21 H5 Q3 21 3 19 V7 Q3 5 5 5 Z','M7 3 V7 M17 3 V7 M3 10 H21',[(8,14,1),(12,14,1),(16,14,1),(8,17.5,1),(12,17.5,1)])
add('Clock','M12 3 A9 9 0 1 1 12 21 A9 9 0 1 1 12 3 Z','M12 6.5 V12 L15.5 14')
add('Close','','M5.5 5.5 L18.5 18.5 M18.5 5.5 L5.5 18.5')
add('Back','','M14.5 5 L7.5 12 L14.5 19 M7.5 12 H21')
add('Plus','','M12 4.5 V19.5 M4.5 12 H19.5')
add('Minus','','M4.5 12 H19.5')
add('More','','',[(5,12,1.5),(12,12,1.5),(19,12,1.5)])
add('Download','','M12 3 V15 M7 10 L12 15 L17 10 M4 16 V19 Q4 21 6 21 H18 Q20 21 20 19 V16')
add('Upload','','M12 15 V3 M7 8 L12 3 L17 8 M4 16 V19 Q4 21 6 21 H18 Q20 21 20 19 V16')
add('Check','','M4.5 12.5 L9.5 17 L19.5 7')
add('Warning','M10.5 4 Q12 2 13.5 4 L21 17.5 Q22.5 20 19.5 20 H4.5 Q1.5 20 3 17.5 Z','M12 9 V13.5',[(12,16.8,.9)])
add('Edit','M4 15.5 L15.5 4 Q16.5 3 17.5 4 L20 6.5 Q21 7.5 20 8.5 L8.5 20 L3.5 20.5 Z','M13.5 6 L18 10.5 M4 15.5 L8.5 20')
add('Delete','M6 7 H18 L17 19 Q17 21 15 21 H9 Q7 21 7 19 Z','M3.5 7 H20.5 M9 7 V4 Q9 3 10.5 3 H13.5 Q15 3 15 4 V7 M10 11 V17 M14 11 V17')
add('Report','M5 5 Q8 2.5 12 5 Q16 7.5 20 4 V15 Q16 18 12 15.5 Q8 13 5 15 Z','M5 3 V21')
add('Block','M12 3 A9 9 0 1 1 12 21 A9 9 0 1 1 12 3 Z','M5.6 5.6 L18.4 18.4')
add('Visibility','M2.5 12 Q6 5 12 5 Q18 5 21.5 12 Q18 19 12 19 Q6 19 2.5 12 Z','M12 8.5 A3.5 3.5 0 1 1 12 15.5 A3.5 3.5 0 1 1 12 8.5 Z')
add('History','','M4 6 V11 H9 M4 11 A8.5 8.5 0 1 1 7 18.5 M12 7 V12 L15.5 14')
add('Globe','M12 3 A9 9 0 1 1 12 21 A9 9 0 1 1 12 3 Z','M3 12 H21 M12 3 C6 8 6 16 12 21 C18 16 18 8 12 3')
add('Send','M3 4 L21 12 L3 20 L6.5 12 Z','M6.5 12 H21')
add('Grid','M4 4 H10 V10 H4 Z M14 4 H20 V10 H14 Z M4 14 H10 V20 H4 Z M14 14 H20 V20 H14 Z')
add('List','','M9 6 H21 M9 12 H21 M9 18 H21',[(4,6,1.2),(4,12,1.2),(4,18,1.2)])
# supplemental icons for every feature and status, not just current enum
add('Heart','M12 20 L4.5 12.5 C-1 6 6.8 1.8 12 7 C17.2 1.8 25 6 19.5 12.5 Z')
add('Star','M12 3 L14.8 9 L21 9.7 L16.3 14 L17.7 20.5 L12 17 L6.3 20.5 L7.7 14 L3 9.7 L9.2 9 Z')
add('Flame','M12 3 Q19 10 19.5 14.5 Q20 21 12 21 Q4 21 4.5 14.5 Q5 10 9 7 Q8 12 12 12 Q14 8 12 3 Z')
add('Pdf','M6 3 H14 L20 9 V19 Q20 21 18 21 H6 Q4 21 4 19 V5 Q4 3 6 3 Z','M14 3 V9 H20 M7.5 17 L9 13 L11 17 M8 15.5 H10.5 M13 13 V17 H15 Q17 17 17 15 Q17 13 15 13 Z')
add('Zip','M6 3 H14 L20 9 V19 Q20 21 18 21 H6 Q4 21 4 19 V5 Q4 3 6 3 Z','M14 3 V9 H20 M9 3 V5 M10.5 6.5 V8 M9 9 V11 M10.5 12 V13.5 M8.5 15 H12 V18 H8.5 Z')
add('ChevronRight','','M9 5 L16 12 L9 19')
add('ChevronDown','','M5 9 L12 16 L19 9')
add('Offline','M4.5 7 Q12 1.5 19.5 7','M3 3 L21 21 M7 10 Q12 6.5 17 10 M9.5 14 Q12 12 14.5 14',[(12,18,1.4)])
add('EyeOff','','M3 3 L21 21 M9 6 Q16 3 21.5 12 Q20 15 17.5 16.5 M5.5 7.5 Q4 9 2.5 12 Q7 20 15 18 M10 9 Q14 8 15 12')
add('Pin','M12 3 C17 3 20 6.2 20 10.2 C20 15.2 12 21 12 21 C12 21 4 15.2 4 10.2 C4 6.2 7 3 12 3 Z','',[(12,10,2.2)])
add('Battery','M4 7 H18 Q20 7 20 9 V15 Q20 17 18 17 H4 Q2.5 17 2.5 15 V9 Q2.5 7 4 7 Z','M20 10 H22 V14 H20 M6 10 H15 V14 H6 Z')
add('Speed','M4 17 A8 8 0 1 1 20 17 Z','M12 14 L16 8 M6 12 L7.5 12 M12 6 V7.5 M18 12 H19',[(12,14,1)])
add('BellOff','','M3 3 L21 21 M7 7 Q7 3.5 12 3.5 Q17 3.5 17 9 Q17 13 19 16 M5 16 H14 M10 19 Q12 21 14 19')
add('Volume','M3 9 H7 L12 5 V19 L7 15 H3 Z','M15 9 Q19 12 15 15 M18 5 Q25 12 18 19')
add('Mute','M3 9 H7 L12 5 V19 L7 15 H3 Z','M16 9 L21 15 M21 9 L16 15')
add('Play','M7 4 L21 12 L7 20 Z')
add('Pause','M6 4 H10 V20 H6 Z M14 4 H18 V20 H14 Z')
add('Stop','M6 6 H18 V18 H6 Z')
add('Menu','','M4 6 H20 M4 12 H20 M4 18 H20')
add('PersonAdd','M9 3.5 A4 4 0 1 1 9 11.5 A4 4 0 1 1 9 3.5 Z','M2.5 20 V18 Q2.5 13 15.5 13 V20 M18 7 V13 M15 10 H21')
add('Info','M12 3 A9 9 0 1 1 12 21 A9 9 0 1 1 12 3 Z','M12 11 V16',[(12,7.5,1)])
add('Help','M12 3 A9 9 0 1 1 12 21 A9 9 0 1 1 12 3 Z','M9 9 Q9 6 12 6 Q15 6 15 9 Q15 11 12 12 V13.5',[(12,17,1)])
add('Sort','','M7 4 V20 M3.5 7.5 L7 4 L10.5 7.5 M14 7 H21 M14 12 H19 M14 17 H17')
add('Logout','','M10 4 H5 Q3 4 3 6 V18 Q3 20 5 20 H10 M9 12 H21 M17 8 L21 12 L17 16')
add('SettingsSliders','','M5 3 V21 M12 3 V21 M19 3 V21',[(5,8,1.7),(12,16,1.7),(19,10,1.7)])
add('BrandMark','M3 8 L15 3 L21 7 L9 12 Z M3 15 L15 10 L21 14 L9 19 Z','',[(18.5,3.5,1.4)])
# vector XML: all shapes individually, with true alpha; no filled background.
NS='http://schemas.android.com/apk/res/android'; ET.register_namespace('android',NS)
def circle(x,y,r): return f'M{x-r} {y} A{r} {r} 0 1 0 {x+r} {y} A{r} {r} 0 1 0 {x-r} {y} Z'
def write(n,body,lines,dots,active):
 if not isinstance(dots,list): dots=[]
 k=re.sub(r'(?<!^)(?=[A-Z])','_',n).lower(); name='layer4_'+k+('_active' if active else '')
 els=[]
 for kind,d in [('body',body),('line',lines)]:
  if d: els.append((d,'#1C2234' if active and kind=='body' else 'none',.15 if active and kind=='body' else 0,1.95 if active else 1.8))
 for x,y,r in dots: els.append((circle(x,y,r),'#1C2234',1,0))
 svg='<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24">'+''.join(f'<path d="{d}" fill="{fill}" fill-opacity="{op}" stroke="'+('none' if sw==0 else '#1C2234')+f'" stroke-width="{sw}" stroke-linecap="round" stroke-linejoin="round"/>' for d,fill,op,sw in els)+'</svg>'
 (S/(name+'.svg')).write_text(svg)
 v=ET.Element('vector',{f'{{{NS}}}width':'24dp',f'{{{NS}}}height':'24dp',f'{{{NS}}}viewportWidth':'24',f'{{{NS}}}viewportHeight':'24'})
 for d,fill,op,sw in els:
  a={f'{{{NS}}}pathData':d,f'{{{NS}}}fillColor':'#FF000000' if fill!='none' else '#00000000',f'{{{NS}}}fillAlpha':str(op)}
  if sw: a.update({f'{{{NS}}}strokeColor':'#FF000000',f'{{{NS}}}strokeWidth':str(sw),f'{{{NS}}}strokeLineCap':'round',f'{{{NS}}}strokeLineJoin':'round'})
  ET.SubElement(v,'path',a)
 ET.indent(v); ET.ElementTree(v).write(D/(name+'.xml'),encoding='utf-8',xml_declaration=True)
 return name
mapping={}
for n,(b,l,d) in I.items(): mapping[n]=[write(n,b,l,d,False),write(n,b,l,d,True)]
# logo with vector geometry, light/dark monochrome and colored.
logo_paths=[('M3 8 L15 3 L21 7 L9 12 Z','#3055FF'),('M3 15 L15 10 L21 14 L9 19 Z','#33D3EC'),(circle(18.7,3.3,1.75),'#FF5B85')]
for mode in ['color','black','white']:
 fill={'black':'#121218','white':'#FFFFFF'}.get(mode)
 svg='<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24">'+''.join(f'<path d="{d}" fill="{fill or c}" stroke-linejoin="round"/>' for d,c in logo_paths)+'</svg>'
 (S/f'layer4_logo_{mode}.svg').write_text(svg)
 cairosvg.svg2png(bytestring=svg.encode(),write_to=str(P/'android_overlay/app/src/main/res/drawable-nodpi'/f'layer4_logo_{mode}.png'),output_width=512,output_height=512)
# Wordmark: actual original geometric letters outlined as paths, no font dependencies.
word='M32 4 H35 V17 H43 V20 H32 Z M47 20 L53 4 H57 L63 20 H59.7 L58.4 16 H51.6 L50.3 20 Z M52.7 13 H57.3 L55 6.7 Z M64 4 H67.6 L72 11 L76.4 4 H80 L73.6 14 V20 H70.4 V14 Z M83 4 H95 V7 H86 V10.5 H94 V13.5 H86 V17 H95 V20 H83 Z M99 4 H107 Q113 4 113 9 Q113 12.5 109.4 13.3 L114 20 H110 L105.8 14 H102 V20 H99 Z M102 7 V11 H107 Q110 11 110 9 Q110 7 107 7 Z'
for mode in ['color','black','white']:
 f={'black':'#121218','white':'#FFFFFF','color':'#121218'}[mode]
 svg='<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 118 24">'+''.join(f'<path d="{d}" fill="{c if mode=="color" else f}"/>' for d,c in logo_paths)+f'<path d="{word}" fill="{f}" fill-rule="evenodd"/></svg>'
 (S/f'layer4_wordmark_{mode}.svg').write_text(svg)
 cairosvg.svg2png(bytestring=svg.encode(),write_to=str(P/'android_overlay/app/src/main/res/drawable-nodpi'/f'layer4_wordmark_{mode}.png'),output_width=1180,output_height=240)
(P/'docs/icon_map.json').write_text(json.dumps(mapping,ensure_ascii=False,indent=2))
# sheet for QA
cols=9;cellw=124;cellh=100; rows=math.ceil(len(I)/cols)
img=Image.new('RGB',(cols*cellw,rows*cellh+70),'#F5F7FA'); dr=ImageDraw.Draw(img)
font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',13); bold=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',24)
dr.text((24,20),'LAYER / utility icon system',font=bold,fill='#16192A')
import io
for i,(n,vals) in enumerate(mapping.items()):
 x=(i%cols)*cellw;y=70+(i//cols)*cellh
 for j,v in enumerate(vals):
  icon=Image.open(io.BytesIO(cairosvg.svg2png(url=str(S/(v+'.svg')),output_width=38,output_height=38))).convert('RGBA');img.paste(icon,(x+23+j*42,y+6),icon)
 dr.text((x+cellw/2,y+55),n,font=font,fill='#303445',anchor='mt')
img.save(P/'preview/utility_icons.png')
print('icon pairs',len(I))
