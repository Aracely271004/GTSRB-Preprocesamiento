"""python check.py fixtures_android directorio_con_probe_y_run"""
from pathlib import Path
import hashlib,json,sys,statistics
import cv2 as cv
import numpy as np

root,folder=map(Path,sys.argv[1:])
run=json.loads((folder/'run.json').read_text())
base=json.loads((folder.parent/'../android_092/normal.json').read_text())
print(cv.__version__,cv.ipp.getIppVersion(),run.pop('init_ms'))
def compare(a,b):
    delta=np.abs(a.astype(float)-b)
    return (int(np.count_nonzero(delta)),float(delta.max()))

def resize(rgb,x,y):
    return cv.resize(rgb,(x,y),interpolation=cv.INTER_CUBIC)

def rounded(rgb,x,y):
    return resize(rgb.astype('f'),x,y).round().clip(0,255).astype('uint8')

for name,rows in run.items():
    ref=root/'referencias'/Path(name).stem
    targets=json.loads(ref.with_suffix('.json').read_text())['detecciones']
    tensors=np.load(ref.with_suffix('.npz'))['clasificador_entrada']
    assert len(rows)==30
    print(name,statistics.mean(r['total'] for r in rows),statistics.mean(r['det'] for r in rows))
    for r,old in zip(rows,base[name],strict=True):
        assert len(r['boxes'])==len(targets)
        assert [b['box'] for b in r['boxes']]==[b['box'] for b in old['boxes']]
    for i,t in enumerate(targets):
        loc=folder/'probe'/name/str(i+1)
        def read(file):
            return np.fromfile(loc/file,dtype='u1').reshape(-1,3)
        crop=cv.imread(str(root/t['recorte']))[:,:,::-1].copy()
        pad=cv.imread(str(root/t['roi_48x48']))[:,:,::-1].copy()
        h,w=crop.shape[:2]
        x,y=round(w*48/max(h,w)),round(h*48/max(h,w))
        small=pad[(48-y)//2:(48-y)//2+y,(48-x)//2:(48-x)//2+x]
        actual=read('resize.rgb').reshape(y,x,3)
        print('ROI',i,w,h,'crop',compare(read('crop.rgb'),crop.reshape(-1,3)),
              'resize',compare(actual,small),'pad',compare(read('pad.rgb'),pad.reshape(-1,3)))
        if max(w,h)<48:
            for ipp in [True,False]:
                cv.ipp.setUseIPP(ipp)
                print('IPP',ipp,'uint8 vs device',compare(resize(crop,x,y),actual),
                      'float vs fixture',compare(rounded(crop,x,y),small))
        data=np.fromfile(loc/'tensor.f32','<f4').reshape(3,48,48)
        rgb=read('pad.rgb').reshape(48,48,3)
        normalized=(rgb.astype('f')/255-np.float32([.339805,.310865,.322538]))/np.float32([.273966,.26329,.27145])
        print('normalization',compare(data,normalized.transpose(2,0,1)),'tensor',compare(data,tensors[i]))
        for r in rows:
            b=r['boxes'][i]
            assert b['rgb48']==hashlib.sha256(rgb.tobytes()).hexdigest()
            assert b['class']==t['class_id'] and b['accepted']==t['aceptada']
print('synthetic')
for h,w in [(13,17),(31,31),(8,11)]:
    for pattern in ['noise','edge']:
        a=np.random.default_rng(42).integers(0,256,(h,w,3),dtype='uint8')
        if pattern=='edge':
            a[:,:w//2]=0
            a[:,w//2:]=255
        cv.ipp.setUseIPP(True)
        ref=resize(a,48,48)
        cv.ipp.setUseIPP(False)
        f=resize(a.astype('f'),48,48)
        print(h,w,pattern,compare(resize(a,48,48),ref),compare(rounded(a,48,48),ref),f.min(),f.max())
# For enlargement, test the half-pixel mapping against aligned corners.
def interpolate(source, dst, centered):
    def axis(n):
        axis=np.arange(dst)
        u=(axis+.5)*n/dst-.5 if centered else axis*(n-1)/(dst-1)
        indices=np.floor(u).astype(int)[:,None]+np.arange(-1,3)
        t=np.abs(indices-u[:,None])
        weights=np.where(t<=1,1.25*t**3-2.25*t**2+1,-.75*t**3+3.75*t**2-6*t+3)
        matrix=np.zeros((dst,n))
        np.add.at(matrix,(axis[:,None],indices.clip(0,n-1)),weights)
        return matrix
    return axis(source.shape[0])@source@axis(source.shape[1]).T

cv.ipp.setUseIPP(True)
a=np.random.default_rng(42).integers(0,256,(13,17),dtype='uint8')
ref=resize(a,48,48)
for centered in [True,False]:
    values=interpolate(a,48,centered)
    print('half_pixel',centered,'nearest',compare(values.round().clip(0,255),ref),
          'truncate',compare(np.trunc(values).clip(0,255),ref))
