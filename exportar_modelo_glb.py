import struct,json,io,sys,os,numpy as np
from PIL import Image
d=open(sys.argv[1],'rb').read()
jl,_=struct.unpack('<I4s',d[12:20]); j=json.loads(d[20:20+jl]); bo=20+jl+8
bv=j['bufferViews']; acc=j['accessors']
CT={5126:'<f4',5123:'<u2',5125:'<u4',5121:'u1',5120:'i1',5122:'<i2'}; NC={'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4,'MAT4':16}
def arr(i):
    a=acc[i]; v=bv[a['bufferView']]; n=NC[a['type']]; dt=np.dtype(CT[a['componentType']])
    o=bo+v.get('byteOffset',0)+a.get('byteOffset',0)
    if v.get('byteStride') and v['byteStride']!=dt.itemsize*n:
        raw=np.frombuffer(d,dtype='u1',count=v['byteStride']*a['count'],offset=o).reshape(a['count'],v['byteStride'])[:,:dt.itemsize*n].copy()
        return raw.view(dt).reshape(a['count'],n)
    return np.frombuffer(d,dtype=dt,count=a['count']*n,offset=o).reshape(a['count'],n).copy()
pr=j['meshes'][0]['primitives'][0]; at=pr['attributes']
pos,uv,nor=arr(at['POSITION']),arr(at['TEXCOORD_0']),arr(at['NORMAL'])
jt=arr(at['JOINTS_0']).astype(np.uint8); wt=arr(at['WEIGHTS_0']).astype(np.float32)
idx=arr(pr['indices']).reshape(-1).astype(np.uint16)
sk=j['skins'][0]; joints=sk['joints']; nid2j={n:i for i,n in enumerate(joints)}
ibm=arr(sk['inverseBindMatrices']).reshape(-1,16)
parent={}
for n,nd in enumerate(j['nodes']):
    for c in nd.get('children',[]): parent[c]=n
out=bytearray()
out+=struct.pack('<iiii',len(pos),len(idx),len(joints),len(j['animations']))
out+=np.hstack([pos,uv,nor,wt]).astype('<f4').tobytes()+jt.astype('u1').tobytes()+idx.astype('<u2').tobytes()
for i,n in enumerate(joints):
    nd=j['nodes'][n]
    out+=struct.pack('<i',nid2j.get(parent.get(n),-1))+struct.pack('<3f',*nd.get('translation',[0,0,0]))+struct.pack('<4f',*nd.get('rotation',[0,0,0,1]))+struct.pack('<3f',*nd.get('scale',[1,1,1]))+ibm[i].astype('<f4').tobytes()
for a in j['animations']:
    nm=a['name'].encode(); out+=struct.pack('<i',len(nm))+nm
    chs=[c for c in a['channels'] if c['target']['node'] in nid2j]
    out+=struct.pack('<fi',max(acc[s['input']]['max'][0] for s in a['samplers']),len(chs))
    for c in chs:
        s=a['samplers'][c['sampler']]; t=arr(s['input']).reshape(-1); v=arr(s['output'])
        out+=struct.pack('<iii',nid2j[c['target']['node']],{'translation':0,'rotation':1,'scale':2}[c['target']['path']],len(t))+t.astype('<f4').tobytes()+v.astype('<f4').tobytes()
open(sys.argv[2],'wb').write(out); print(len(out)//1024,'KB',[a['name'] for a in j['animations']])
