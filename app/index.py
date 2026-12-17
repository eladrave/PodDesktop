import tarfile,hashlib,sys
src=sys.argv[1]
assert hashlib.file_digest(open(src,'rb'),'sha256').hexdigest()=='a91d5a93010193712d346d761372b7c9db6dfcf093893161c64ca107f05914f2'
with tarfile.open(src,'r|gz') as t:
 for m in t:
  assert not m.name.startswith('/') and '..' not in m.name.split('/') and '\t' not in m.name
  k='d' if m.isdir() else 'f' if m.isfile() else 's' if m.issym() else 'h' if m.islnk() else None
  assert k
  print(k,m.offset_data,m.size,m.mode&511,m.name,m.linkname,sep='\t')
