import math,json,struct,sys,os
from pathlib import Path
import numpy as np,trimesh,vtk
from vtk.util.numpy_support import numpy_to_vtk,numpy_to_vtkIdTypeArray,vtk_to_numpy
from PIL import Image,ImageDraw,ImageFont
from shapely.geometry import Polygon
from shapely.ops import triangulate
P=Path(__file__).resolve().parents[2]; A=P/'android_overlay/app/src/main/assets/layer'; D=P/'android_overlay/app/src/main/res/drawable-nodpi'; M=P/'source/models'
for p in [A/'motion',A/'models',M]:p.mkdir(parents=True,exist_ok=True)
MATS={'chrome':('#D6DBE5',1,.19),'steel':('#717B91',.9,.25),'ink':('#22283C',.45,.31),'blue':('#2859FF',.40,.22),'cyan':('#37D3F1',.36,.23),'purple':('#885EFF',.35,.27),'pink':('#FF478D',.32,.24),'red':('#FF4B54',.32,.23),'lime':('#B9EF43',.27,.27),'yellow':('#FFCD4D',.35,.23),'white':('#F7FAFF',.12,.28),'navy':('#17347C',.55,.24)}
def rgb(h):return tuple(int(h[i:i+2],16)/255 for i in [1,3,5])
def rot(axis,deg):return trimesh.transformations.rotation_matrix(math.radians(deg),axis)
def mesh(v,f):return trimesh.Trimesh(vertices=np.array(v),faces=np.array(f),process=True)
def tr(m,pos=(0,0,0),angle=None):
 if angle:m.apply_transform(rot(angle[0],angle[1]))
 m.apply_translation(pos);return m
def ell(rad=(1,1,1),pos=(0,0,0),angle=None):
 m=trimesh.creation.icosphere(subdivisions=3);m.apply_scale(rad);return tr(m,pos,angle)
def lathe(profile,n=64):
 v=[(rr*np.cos(t),y,rr*np.sin(t)) for rr,y in profile for t in np.linspace(0,2*np.pi,n,endpoint=False)];f=[]
 for i in range(len(profile)-1):
  for j in range(n):a=i*n+j;b=i*n+(j+1)%n;c=b+n;d=a+n;f.extend([(a,b,c),(a,c,d)])
 m=mesh(v,f);m.fix_normals();return m
def poly(outline,depth=.30,bevel=.10,pos=(0,0,0),angle=None):
 p=np.array(outline,dtype=float);n=len(p);ctr=p.mean(0);v=[];f=[]
 for z,s in [(-depth/2-bevel,.87),(-depth/2-bevel*.68,.95),(-depth/2,1),(depth/2,1),(depth/2+bevel*.68,.95),(depth/2+bevel,.87)]:
  for xy in ctr+(p-ctr)*s:v.append([*xy,z])
 for k in range(5):
  for j in range(n):a=k*n+j;b=k*n+(j+1)%n;c=b+n;d=a+n;f.extend([(a,b,c),(a,c,d)])
 for k in [0,5]:
  pp=np.array(v[k*n:(k+1)*n])[:,:2];po=Polygon(pp);lookup={tuple(x):i+k*n for i,x in enumerate(pp)}
  for t in triangulate(po):
   if not po.covers(t.representative_point()):continue
   try: inds=[lookup[tuple(c)] for c in list(t.exterior.coords)[:3]];f.append(tuple(inds if k else inds[::-1]))
   except KeyError:pass
 m=mesh(v,f);m.fix_normals();return tr(m,pos,angle)
def rr(w,h,r=.18,depth=.30,bevel=.075,pos=(0,0,0),angle=None):
 pts=[]
 for (cx,cy),start in [((w/2-r,h/2-r),0),((-w/2+r,h/2-r),90),((-w/2+r,-h/2+r),180),((w/2-r,-h/2+r),270)]:
  for t in np.linspace(math.radians(start),math.radians(start+90),10):pts.append((cx+r*math.cos(t),cy+r*math.sin(t)))
 return poly(pts,depth,bevel,pos,angle)
def tor(R=.7,r=.12,pos=(0,0,0),angle=None,start=0,end=360):
 n=64;q=16;full=end-start>=359.99;vs=[];fs=[];ts=np.linspace(math.radians(start),math.radians(end),n,endpoint=not full)
 for t in ts:
  for a in np.linspace(0,2*np.pi,q,endpoint=False):vs.append(((R+r*np.cos(a))*np.cos(t),(R+r*np.cos(a))*np.sin(t),r*np.sin(a)))
 for i in range(n if full else n-1):
  j=(i+1)%n
  for k in range(q):l=(k+1)%q;fs.extend([(i*q+k,j*q+k,j*q+l),(i*q+k,j*q+l,i*q+l)])
 if not full:
  for i in [0,n-1]:
   ce=len(vs);vs.append(tuple(np.mean(vs[i*q:(i+1)*q],0)))
   for k in range(q):fs.append((ce,i*q+k,i*q+(k+1)%q))
 m=mesh(vs,fs);m.fix_normals();return tr(m,pos,angle)
def rod(a,b,r=.08):
 a,b=np.array(a),np.array(b);m=trimesh.creation.cylinder(radius=r,height=np.linalg.norm(b-a),sections=24);m.apply_transform(trimesh.geometry.align_vectors([0,0,1],(b-a)/np.linalg.norm(b-a)));m.apply_translation((a+b)/2);return m
def disc(r=.6,h=.10,pos=(0,0,0)):return tr(trimesh.creation.cylinder(radius=r,height=h,sections=64),pos)
def C(m,mat,name,kind=''):return dict(mesh=m,mat=mat,name=name,kind=kind)
O={}
def put(n,p):O[n]=p
profile=[(.012,.86),(.12,.85),(.30,.76),(.43,.57),(.51,.26),(.59,.04),(.76,-.22),(.86,-.30),(.86,-.39),(.75,-.43),(.66,-.33),(.52,-.12),(.43,.15),(.35,.47),(.20,.66),(.012,.71)]
put('bell',[C(lathe(profile),'chrome','shell','bell'),C(tor(.19,.065,(0,.91,0),((0,1,0),22)),'blue','hanger','bell'),C(ell((.19,.19,.19),(0,-.38,.03)),'blue','clapper','clapper'),C(rod((0,.03,0),(0,-.36,.03),.065),'steel','clapper_rod','clapper'),C(tor(.80,.045,(0,-.35,0),((1,0,0),90)),'steel','lip','bell')])
put('drop',[C(ell((.55,.85,.47)),'blue','core'),C(tor(.83,.095,(0,-.10,0),((1,0,0),61)),'chrome','orbit','orbit'),C(ell((.25,.25,.105),(0,.15,.445)),'cyan','lens'),C(ell((.095,.095,.065),(.14,.41,.40)),'pink','signal')])
put('pick',[C(ell((.48,.59,.42),(0,.10,0)),'cyan','core'),C(tor(.83,.09,(0,-.43,0),((1,0,0),65)),'chrome','orbit','orbit'),C(poly([(-.36,.30),(0,.80),(.36,.30),(.16,.30),(.16,-.10),(-.16,-.10),(-.16,.30)],.12,.05,(0,.12,.4)),'blue','arrow')])
bubble=[(-.86,-.35),(-.95,-.12),(-.95,.30),(-.8,.53),(-.52,.64),(.58,.64),(.84,.52),(.95,.29),(.95,-.12),(.81,-.36),(.57,-.47),(-.14,-.47),(-.60,-.76),(-.55,-.43)]
put('chat',[C(poly(bubble,.33,.13),'pink','bubble')]+[C(ell((.105,.105,.075),(x,.09,.28)),'white',f'dot_{i}') for i,x in enumerate([-.38,0,.38])])
t=np.linspace(0,2*np.pi,96,endpoint=False);put('heart',[C(poly(np.c_[16*np.sin(t)**3,13*np.cos(t)-5*np.cos(2*t)-2*np.cos(3*t)-np.cos(4*t)]/18,.40,.23),'red','heart')])
put('star',[C(poly([(r*math.cos(a),r*math.sin(a)) for j,a in enumerate(np.linspace(np.pi/2,np.pi/2+2*np.pi,10,endpoint=False)) for r in [1.0 if j%2==0 else .47]],.25,.14),'yellow','star')])
flame=[(0,1),(.24,.62),(.42,.78),(.75,.35),(.84,-.05),(.70,-.48),(.36,-.80),(0,-.9),(-.40,-.75),(-.70,-.48),(-.82,-.05),(-.68,.29),(-.40,.63),(-.35,.17),(-.08,.37)]
put('flame',[C(poly(flame,.31,.13),'red','flame'),C(poly([(0,.35),(.27,-.10),(.33,-.42),(0,-.67),(-.33,-.42),(-.20,-.02)],.12,.07,(0,-.04,.25)),'yellow','inner')])
put('photo',[C(rr(1.72,1.5,.22,.22,.1),'chrome','frame'),C(rr(1.40,1.14,.12,.10,.04,(0,0,.19)),'cyan','glass'),C(poly([(-.66,-.48),(-.28,.12),(.05,-.20),(.35,.21),(.68,-.48)],.08,.025,(0,0,.27)),'blue','landscape'),C(ell((.13,.13,.045),(.34,.28,.28)),'yellow','sun')])
put('video',[C(rr(1.68,1.28,.27,.26,.12),'purple','screen'),C(poly([(-.23,-.38),(.46,0),(-.23,.38)],.18,.055,(0,0,.26)),'white','play')])
put('file',[C(poly([(-.66,-.88),(.66,-.88),(.66,.31),(.12,.90),(-.66,.90)],.24,.10),'chrome','sheet'),C(poly([(.12,.88),(.65,.32),(.12,.32)],.12,.03,(0,0,.22)),'cyan','fold','lid')]+[C(rr(.76,.10,.05,.035,.01,(-.03,y,.25)),'blue',f'line_{i}') for i,y in enumerate([.10,-.20,-.49])])
put('pdf',[C(rr(1.35,1.75,.18,.25,.09),'white','document'),C(rr(1.16,.48,.13,.12,.035,(0,-.45,.22)),'red','badge'),C(tor(.23,.055,(-.12,.28,.24),((0,0,1),45),start=10,end=310),'red','glyph'),C(rod((-.32,-.05,.23),(.37,.48,.23),.055),'red','stroke')])
put('zip',[C(rr(1.35,1.75,.19,.27,.10),'yellow','body')]+[C(rr(.22,.11,.04,.06,.02,((-.07 if i%2 else .07),.68-i*.17,.23)),'chrome',f'zip_{i}') for i in range(8)]+[C(tor(.17,.052,(0,-.68,.30)),'blue','pull','lid')])
put('package',[C(rr(1.57,1.10,.22,.66,.12,(0,-.26,0)),'blue','container'),C(rr(1.62,.32,.15,.66,.085,(0,.49,0)),'chrome','lid','lid'),C(rr(.46,.36,.11,.10,.045,(0,-.05,.49)),'cyan','seal')])
put('collection',[C(rr(1.45,1.12,.19,.60,.12,(-.13,-.27,0)),'purple','back'),C(rr(1.39,1.04,.19,.55,.11,(.12,.18,.24),((0,0,1),-12)),'blue','front'),C(rr(.46,.14,.07,.05,.015,(.15,.22,.62)),'chrome','handle')])
put('capsule',[C(ell((.58,.68,.53),(0,.37,0)),'chrome','cap','lid'),C(ell((.58,.65,.53),(0,-.37,0)),'purple','base'),C(tor(.54,.085,(0,0,0),((1,0,0),90)),'cyan','seal','orbit'),C(ell((.16,.16,.07),(0,.12,.54)),'lime','signal')])
put('music',[C(disc(.86,.16),'ink','vinyl','spin'),C(tor(.80,.045,(0,0,.10)),'chrome','rim','spin')]+[C(tor(r,.012,(0,0,.10)),'steel',f'groove_{i}','spin') for i,r in enumerate([.65,.58,.51,.44])]+[C(disc(.35,.055,(0,0,.13)),'cyan','label','spin'),C(disc(.09,.07,(0,0,.165)),'chrome','hub','spin'),C(ell((.06,.06,.03),(.18,.18,.18)),'pink','mark','spin')])
put('audio',[C(ell((.39,.59,.38),(0,.28,0)),'chrome','head'),C(tor(.47,.10,(0,.05,0),start=180,end=360),'blue','yoke'),C(rod((0,-.42,0),(0,-.77,0),.09),'chrome','stem'),C(rr(.89,.18,.09,.23,.035,(0,-.80,0)),'blue','base')]+[C(tor(.34-i*.012,.024,(0,.47-i*.18,0),((1,0,0),90)),'steel',f'grille_{i}') for i in range(3)])
put('camera',[C(rr(1.75,1.21,.22,.50,.10),'chrome','body'),C(rr(.62,.20,.10,.28,.04,(-.31,.65,0)),'blue','finder'),C(disc(.57,.23,(0,0,.38)),'steel','lens_base'),C(tor(.48,.09,(0,0,.53)),'chrome','lens_rim','spin'),C(ell((.38,.38,.14),(0,0,.56)),'blue','lens'),C(ell((.105,.105,.045),(.58,.34,.32)),'pink','lamp')])
put('friends',[C(ell((.39,.42,.39),(-.40,.34,0)),'blue','head_a'),C(ell((.43,.31,.30),(-.40,-.36,0)),'blue','body_a'),C(ell((.34,.37,.34),(.44,.22,.14)),'pink','head_b','partner'),C(ell((.38,.28,.30),(.44,-.41,.14)),'pink','body_b','partner')])
put('profile',[C(ell((.40,.42,.38),(0,.43,0)),'chrome','head'),C(ell((.78,.47,.39),(0,-.35,0)),'blue','body')])
put('map',[C(poly([(-.86,-.56),(-.33,-.39),(-.33,.76),(-.86,.54)],.18,.07),'cyan','panel_left'),C(poly([(-.32,-.39),(.34,-.61),(.34,.54),(-.32,.76)],.22,.07),'blue','panel_mid'),C(poly([(.34,-.61),(.86,-.39),(.86,.76),(.34,.54)],.18,.07),'cyan','panel_right'),C(ell((.22,.28,.19),(.22,.22,.25)),'pink','pin'),C(tor(.31,.035,(.22,-.04,.19),((1,0,0),30)),'chrome','ring','orbit')])
put('location',[C(tor(.67,.095),'blue','outer','orbit'),C(tor(.43,.055),'chrome','inner','orbit'),C(ell((.30,.30,.25)),'cyan','center')]+[C(rod((.72*math.cos(a),.72*math.sin(a),0),(.94*math.cos(a),.94*math.sin(a),0),.065),'chrome',f'axis_{i}','orbit') for i,a in enumerate(np.linspace(0,2*np.pi,4,endpoint=False))])
put('lock',[C(rr(1.30,.96,.25,.45,.12,(0,-.31,0)),'blue','body'),C(tor(.44,.11,(0,.31,0),start=0,end=180),'chrome','shackle','lid'),C(rod((-.44,.31,0),(-.44,.0,0),.11),'chrome','shackle_left','lid'),C(rod((.44,.31,0),(.44,.0,0),.11),'chrome','shackle_right','lid'),C(ell((.11,.15,.075),(0,-.25,.31)),'ink','keyhole')])
put('privacy',[C(ell((.57,.74,.42)),'steel','body'),C(tor(.86,.085,angle=((0,1,0),38)),'cyan','prism','orbit'),C(ell((.25,.16,.08),(0,.11,.42)),'ink','visor')])
put('search',[C(tor(.57,.12,(-.16,.17,0)),'chrome','lens_ring'),C(ell((.49,.49,.12),(-.16,.17,-.015)),'cyan','glass'),C(rod((.27,-.29,0),(.77,-.79,0),.14),'blue','handle')])
put('link',[C(tor(.46,.13,(-.34,.34,0),((0,1,0),28)),'chrome','ring_a','orbit'),C(tor(.46,.13,(.34,-.34,.10),((1,0,0),45)),'blue','ring_b','partner')])
put('success',[C(tor(.73,.10),'chrome','ring','orbit'),C(rod((-.36,-.02,.04),(-.09,-.29,.04),.12),'cyan','check_a'),C(rod((-.09,-.29,.04),(.42,.35,.04),.12),'cyan','check_b'),C(ell((.12,.12,.12),(-.09,-.29,.04)),'cyan','joint')])
put('error',[C(tor(.73,.10),'red','ring','orbit'),C(rod((-.30,-.30,0),(.30,.30,0),.12),'chrome','x_a'),C(rod((-.30,.30,0),(.30,-.30,0),.12),'chrome','x_b')])
put('logo',[C(rr(1.55,.42,.17,.33,.08,(0,.28,0),((0,0,1),19)),'blue','layer_a'),C(rr(1.55,.42,.17,.33,.08,(0,-.32,0),((0,0,1),19)),'cyan','layer_b','partner'),C(ell((.18,.18,.18),(.63,.65,.12)),'pink','dot','orbit')])
put('mascot',[C(ell((.64,.73,.47),(0,.12,0),((0,0,1),-12)),'chrome','shell'),C(ell((.49,.29,.18),(0,.24,.40),((0,0,1),-10)),'blue','visor'),C(tor(.70,.105,(0,-.09,0),((1,0,0),66)),'cyan','orbit','orbit'),C(ell((.13,.13,.12),(.44,.67,.12)),'pink','antenna','partner'),C(ell((.25,.18,.18),(-.36,-.60,0)),'navy','foot_a','partner'),C(ell((.25,.18,.18),(.32,-.62,0)),'navy','foot_b','partner'),C(rr(.41,.052,.026,.025,.01,(0,.26,.58),((0,0,1),-10)),'white','eye')])
# EGL renderer, isolated RGBA background; procedural studio reflection texture.
w=vtk.vtkEGLRenderWindow();w.SetOffScreenRendering(1);w.SetSize(384,384);w.SetAlphaBitPlanes(1);w.SetMultiSamples(4)
r=vtk.vtkRenderer();r.SetBackground(0,0,0);r.SetBackgroundAlpha(0);w.AddRenderer(r);r.AutomaticLightCreationOff()
h,ww=128,256;yy,xx=np.mgrid[0:h,0:ww];u=xx/ww;v=yy/h;im=np.full((h,ww,3),.14,np.float32)
for x,y,wx,wy,col in [(.11,.66,.115,.19,(.82,.85,.92)),(.59,.70,.095,.25,(.88,.88,.88)),(.42,.40,.038,.20,(.42,.49,.65)),(.84,.32,.07,.18,(.70,.73,.76)),(.28,.13,.45,.07,(.48,.48,.48))]:
 du=np.minimum(np.abs(u-x),1-np.abs(u-x));mask=np.exp(-((du/wx)**6+((v-y)/wy)**6));im+=mask[...,None]*np.array(col)
image=vtk.vtkImageData();image.SetDimensions(ww,h,1);arr=numpy_to_vtk(np.uint8(np.clip(im,0,1)*255).reshape(-1,3),deep=True);arr.SetNumberOfComponents(3);image.GetPointData().SetScalars(arr);tex=vtk.vtkTexture();tex.SetInputData(image);tex.InterpolateOn();tex.MipmapOn();r.SetEnvironmentTexture(tex,True);r.UseImageBasedLightingOn()
for pos,col,intens in [((-3,5,6),(1,.99,.97),2.5),((4,2,4),(.78,.86,1),1.6),((0,-3,4),(1,1,1),.7),((1,4,-5),(.70,.84,1),1.1)]:
 l=vtk.vtkLight();l.SetLightTypeToSceneLight();l.SetPosition(*pos);l.SetFocalPoint(0,0,0);l.SetColor(*col);l.SetIntensity(intens);r.AddLight(l)
cam=r.GetActiveCamera();cam.SetPosition(0,0,7);cam.SetFocalPoint(0,0,0);cam.SetViewUp(0,1,0);cam.ParallelProjectionOn();cam.SetParallelScale(1.13);cam.SetClippingRange(.1,20)
def normalize(parts):
 v=np.concatenate([x['mesh'].vertices for x in parts]);center=(v.max(0)+v.min(0))/2;rad=np.linalg.norm(v-center,axis=1).max()
 for p in parts:p['mesh'].apply_translation(-center);p['mesh'].apply_scale(.91/rad)
def q(axis,deg):
 a=np.array(axis,dtype=float);a/=np.linalg.norm(a);ang=np.deg2rad(deg)/2;return [*(a*np.sin(ang)),np.cos(ang)]
def make_glb(name,parts):
 sc=trimesh.Scene()
 for p in parts:
  mat=MATS[p['mat']];m=p['mesh'].copy();color=np.array([int(x*255) for x in rgb(mat[0])]+[255],dtype=np.uint8);m.visual=trimesh.visual.TextureVisuals(material=trimesh.visual.material.PBRMaterial(name=p['mat'],baseColorFactor=color,metallicFactor=mat[1],roughnessFactor=mat[2]));c=m.bounds.mean(0);m.apply_translation(-c);tm=np.eye(4);tm[:3,3]=c;sc.add_geometry(m,node_name=p['name'],geom_name=p['name'],transform=tm)
 raw=sc.export(file_type='glb');jl=struct.unpack_from('<I',raw,12)[0];j=json.loads(raw[20:20+jl]);bl=struct.unpack_from('<I',raw,20+jl)[0];b=bytearray(raw[28+jl:28+jl+bl]);root=j['scenes'][0]['nodes'][0];nn={n.get('name'):i for i,n in enumerate(j['nodes'])}
 def acc(data,typ):
  a=np.asarray(data,np.float32);b.extend(b'\0'*((-len(b))%4));off=len(b);raw=a.tobytes();b.extend(raw);vi=len(j['bufferViews']);j['bufferViews'].append({'buffer':0,'byteOffset':off,'byteLength':len(raw)});ai=len(j['accessors']);z={'bufferView':vi,'componentType':5126,'count':len(a),'type':typ};
  if typ=='SCALAR':z['min']=[float(a.min())];z['max']=[float(a.max())]
  j['accessors'].append(z);return ai
 tt=np.linspace(0,1.2,13);ta=acc(tt,'SCALAR');sam=[];ch=[]
 def channel(node,path,data,typ):
  ai=acc(data,typ);si=len(sam);sam.append({'input':ta,'output':ai,'interpolation':'LINEAR'});ch.append({'sampler':si,'target':{'node':node,'path':path}})
 for n in j['nodes']:
  if 'matrix' in n:tm=np.array(n.pop('matrix')).reshape((4,4)).T;n['translation']=tm[:3,3].tolist()
 channel(root,'rotation',[q([0,1,0],20*math.sin(t*2*np.pi/1.2)) for t in tt],'VEC4')
 for p in parts:
  kind=p['kind'];ni=nn[p['name']];pos=np.array(j['nodes'][ni].get('translation',[0,0,0]));
  if kind=='lid':channel(ni,'translation',[pos+[0,.13*(.5-.5*math.cos(t*2*np.pi/1.2)),0] for t in tt],'VEC3')
  elif kind=='spin':
   channel(ni,'rotation',[q([0,0,1],360*t/1.2) for t in tt],'VEC4')
   if name=='music':channel(ni,'translation',[rot([0,0,1],360*t/1.2)[:3,:3]@pos for t in tt],'VEC3')
  elif kind=='clapper':
   channel(ni,'rotation',[q([0,0,1],-20*math.sin(t*2*np.pi/1.2)) for t in tt],'VEC4');pivot=np.array([0,.30,0]);channel(ni,'translation',[pivot+rot([0,0,1],-20*math.sin(t*2*np.pi/1.2))[:3,:3]@(pos-pivot) for t in tt],'VEC3')
  elif kind=='partner':channel(ni,'translation',[pos+[0,.045*math.sin(t*2*np.pi/1.2+1),0] for t in tt],'VEC3')
  elif kind=='orbit':channel(ni,'rotation',[q([0,1,0],12*math.sin(t*2*np.pi/1.2+1)) for t in tt],'VEC4')
 j['animations']=[{'name':'interact_loop','samplers':sam,'channels':ch}];j['buffers'][0]['byteLength']=len(b);js=json.dumps(j,separators=(',',':')).encode();js+=b' '*((-len(js))%4);b+=b'\0'*((-len(b))%4);out=struct.pack('<4sII',b'glTF',2,12+8+len(js)+8+len(b))+struct.pack('<II',len(js),0x4e4f534a)+js+struct.pack('<II',len(b),0x004e4942)+b;(M/f'{name}.glb').write_bytes(out);(A/'models'/f'{name}.glb').write_bytes(out)
def actor(p):
 m=p['mesh'];v=np.array(m.vertices,dtype=np.float32);f=np.asarray(m.faces,dtype=np.int64);pts=vtk.vtkPoints();pts.SetData(numpy_to_vtk(v,deep=True));cells=vtk.vtkCellArray();off=np.arange(0,len(f)*3+1,3,dtype=np.int64);cells.SetData(numpy_to_vtkIdTypeArray(off,deep=True),numpy_to_vtkIdTypeArray(f.ravel(),deep=True));pd=vtk.vtkPolyData();pd.SetPoints(pts);pd.SetPolys(cells);norm=vtk.vtkPolyDataNormals();norm.SetInputData(pd);norm.ConsistencyOn();norm.AutoOrientNormalsOn();norm.SplittingOff();norm.ComputePointNormalsOn();norm.Update();mp=vtk.vtkPolyDataMapper();mp.SetInputConnection(norm.GetOutputPort());a=vtk.vtkActor();a.SetMapper(mp);pr=a.GetProperty();mat=MATS[p['mat']];pr.SetColor(*rgb(mat[0]));pr.SetInterpolationToPBR();pr.SetMetallic(mat[1]);pr.SetRoughness(mat[2]);return a

def capture(size,acts,parts,phase,name):
 w.SetSize(size,size);ang=2*np.pi*phase;base=rot((0,1,0),-15+17*np.sin(ang))@rot((1,0,0),12+6*np.cos(ang))@rot((0,0,1),-8+7*np.sin(ang+.45))
 if name=='bell':base=rot((0,1,0),-23+13*np.sin(ang))@rot((1,0,0),-13)@rot((0,0,1),12*np.sin(ang))
 for act,p in zip(acts,parts):
  kind=p['kind'];loc=np.eye(4);c=p['mesh'].bounds.mean(0)
  if kind=='lid':loc[:3,3]=[0,.13*(.5-.5*np.cos(ang)),0]
  if kind in ('clapper','orbit','spin'):
   ax=(0,0,1) if kind in ('clapper','spin') else (0,1,0);deg=(-20*np.sin(ang) if kind=='clapper' else (phase*360 if kind=='spin' else 12*np.sin(ang+1)));loc=rot(ax,deg); pivot=np.array([0,.30,0]) if kind=='clapper' else (np.zeros(3) if kind=='spin' and name=='music' else c);loc[:3,3]=pivot-loc[:3,:3]@pivot
  if kind=='partner':loc[:3,3]=[0,.045*np.sin(ang+1),0]
  mt=base@loc;vm=vtk.vtkMatrix4x4();vm.DeepCopy(mt.ravel());act.SetUserMatrix(vm)
 w.Render();f=vtk.vtkWindowToImageFilter();f.SetInput(w);f.SetInputBufferTypeToRGBA();f.ReadFrontBufferOff();f.Update();a=vtk_to_numpy(f.GetOutput().GetPointData().GetScalars()).reshape(size,size,4)[::-1].copy();alpha=a[:,:,3].astype(np.float32);mask=(alpha>0)&(alpha<255);a[mask,:3]=np.minimum(255,a[mask,:3].astype(np.float32)*255/alpha[mask,None]).astype(np.uint8);a[alpha==0,:3]=0;return Image.fromarray(a,'RGBA')
frames=24;cell=144;cols=6;rows=4;meta={}
for i,(name,parts) in enumerate(O.items()):
 normalize(parts);make_glb(name,parts);r.RemoveAllViewProps();acts=[actor(p) for p in parts];[r.AddActor(a) for a in acts];poster=capture(384,acts,parts,.04,name);poster.save(D/f'layer4_3d_{name}.png',optimize=True);atlas=Image.new('RGBA',(cols*cell,rows*cell));fs=[]
 for z in range(frames):
  im=capture(cell,acts,parts,z/frames,name);atlas.paste(im,((z%cols)*cell,(z//cols)*cell));fs.append(im)
 atlas.save(A/'motion'/f'{name}.webp',lossless=True,method=3);fs[0].save(P/'preview'/f'{name}.webp',save_all=True,append_images=fs[1:],duration=40,loop=0,lossless=True,method=2)
 meta[name]={'poster':f'layer4_3d_{name}','atlas':f'layer/motion/{name}.webp','model':f'layer/models/{name}.glb','frames':frames,'columns':cols,'rows':rows,'cellPx':cell,'durationMs':960,'animation':'interact_loop','parts':[p['name'] for p in parts]};print(f'{i+1}/{len(O)} {name}',flush=True)
 (A/'manifest.json').write_text(json.dumps(meta,indent=2));(P/'docs/3d_manifest.json').write_text(json.dumps(meta,indent=2))
for theme,bg,fg in [('light','#F5F7FA','#171C2C'),('dark','#121722','#F4F6FA')]:
 cw=172;ch=177;nc=6;nr=math.ceil(len(O)/nc);out=Image.new('RGB',(nc*cw,nr*ch+76),bg);dr=ImageDraw.Draw(out);font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',15);bold=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',26);dr.text((24,20),'LAYER / spatial objects',font=bold,fill=fg)
 for i,n in enumerate(O):
  x=i%nc*cw;y=76+i//nc*ch;im=Image.open(D/f'layer4_3d_{n}.png').convert('RGBA').resize((148,148),Image.Resampling.LANCZOS);out.paste(im,(x+12,y),im);dr.text((x+cw/2,y+146),n.upper(),font=font,fill=fg,anchor='mt')
 out.save(P/'preview'/f'objects_{theme}.png')
print('DONE',len(O),flush=True)
