package com.eladrave.poddesk;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.zip.*;
class Root {
 static final String BASE="a91d5a93010193712d346d761372b7c9db6dfcf093893161c64ca107f05914f2", UL="19ecf68e74d10ff318d1be6f0ac17e4178233c2368f0440074db9ad95bc67c1d";
 static void fetch(File f,String url,String hash)throws Exception{
  MessageDigest md=MessageDigest.getInstance("SHA-256");
  URLConnection c=URI.create(url).toURL().openConnection();c.setConnectTimeout(25000);c.setReadTimeout(60000);
  try(InputStream s=new DigestInputStream(c.getInputStream(),md)){Files.copy(s,f.toPath(),StandardCopyOption.REPLACE_EXISTING);}
  if(!String.format("%064x",new java.math.BigInteger(1,md.digest())).equals(hash))throw new IOException("Download checksum mismatch: "+f.getName());
 }
 static void unpack(File base,InputStream index,File root)throws Exception{
  root.mkdirs();
  List<String[]> links=new ArrayList<>();
  try(BufferedReader r=new BufferedReader(new InputStreamReader(index,"UTF-8"));DataInputStream in=new DataInputStream(new GZIPInputStream(new FileInputStream(base),65536))){
   String l;long pos=0;byte[] b=new byte[65536];
   while((l=r.readLine())!=null){
    String[] a=l.split("\t",-1);File f=new File(root,a[4]);
    if(a[0].equals("d")){f.mkdirs();continue;}
    if(!a[0].equals("f")){links.add(a);continue;}
    long off=Long.parseLong(a[1]);int size=Integer.parseInt(a[2]);
    while(pos<off){long k=in.skip(off-pos);if(k<=0)throw new EOFException();pos+=k;}
    f.getParentFile().mkdirs();
    try(OutputStream out=new FileOutputStream(f)){
     while(size>0){int n=Math.min(b.length,size);in.readFully(b,0,n);out.write(b,0,n);pos+=n;size-=n;}
    }
    if((Integer.parseInt(a[3])&73)!=0&&!f.setExecutable(true,true))throw new IOException("chmod "+f);
   }
   for(String[] a:links){
    Path p=new File(root,a[4]).toPath();Files.deleteIfExists(p);
    if(a[0].equals("s"))Files.createSymbolicLink(p,Paths.get(a[5]));
    else Files.copy(new File(root,a[5]).toPath(),p);
   }
  }
 }
 static void support(File archive,File dir)throws Exception{
  try(ZipFile z=new ZipFile(archive)){
   for(String name:new String[]{"proot","loader","libtalloc.so.2","stat8","uptime"}){
    File f=new File(dir,name);
    try(InputStream in=z.getInputStream(z.getEntry(name))){Files.copy(in,f.toPath(),StandardCopyOption.REPLACE_EXISTING);}
    if(!f.setExecutable(true,true))throw new IOException("chmod "+f);
   }
  }
 }
}
