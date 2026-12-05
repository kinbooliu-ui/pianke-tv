"""Relocate pinned jsoup bytecode to avoid OEM boot-classpath collisions.
Usage: python3 relocate_jsoup.py input.jar output.jar
Preserves the upstream licence; rewrites UTF8 constants, including descriptors.
"""
import sys, struct, zipfile
old=b'org/jsoup'; new=b'com/hongguotv/internal/html'
def replace(b):
    return b.replace(old,new).replace(b'org.jsoup',b'com.hongguotv.internal.html')
def clazz(b):
    count=struct.unpack_from('>H',b,8)[0]; out=bytearray(b[:10]); p=10; i=1
    sizes={3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}
    while i<count:
        tag=b[p]; out.append(tag); p+=1
        if tag==1:
            n=struct.unpack_from('>H',b,p)[0]; p+=2; s=replace(b[p:p+n]); p+=n
            out.extend(struct.pack('>H',len(s))); out.extend(s)
        else:
            n=sizes[tag]; out.extend(b[p:p+n]); p+=n
            if tag in (5,6): i+=1
        i+=1
    out.extend(b[p:]); return bytes(out)
with zipfile.ZipFile(sys.argv[1]) as source, zipfile.ZipFile(sys.argv[2],'w',zipfile.ZIP_DEFLATED) as target:
    for f in source.infolist():
        if f.filename.startswith('META-INF/versions/') or f.filename=='module-info.class': continue
        name=replace(f.filename.encode()).decode(); data=source.read(f)
        if name.endswith('.class'): data=clazz(data)
        elif name.startswith('META-INF/services/'): data=replace(data)
        target.writestr(name,data)
