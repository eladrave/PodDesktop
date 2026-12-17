package com.eladrave.poddesk;
import java.io.*;
import org.tukaani.xz.SingleXZInputStream;
class Compat {
 static final String[][] packages={
 {"p/proot/proot_5.1.107.105_aarch64.deb","da329490a50b9708d3be17357013cb3cd1c20b84c1849b51d437cb19ea2b1439"},
 {"liba/libandroid-shmem/libandroid-shmem_0.7_aarch64.deb","0da3a24d558b93c92bcf8d611e0826a99ff96e396b148e6cdf33b47c47c57ff6"},
 {"libt/libtalloc/libtalloc_2.5.0_aarch64.deb","556591f43bb773ad8777e1a29522640866a55f95dab71914418b94a8c58ad5a7"}};
 // Offsets are specific to the three SHA-256 pinned ar/xz/tar archives above.
 static void install(File bin)throws Exception{
  bin.mkdirs();
  for(int i=0;i<3;i++){
   File f=new File(bin,"runtime.deb");
   Root.fetch(f,"https://packages.termux.dev/apt/termux-main/pool/main/"+packages[i][0],packages[i][1]);
   extract(f,i,bin);f.delete();
  }
  new File(bin,"ready").createNewFile();
 }
 static void extract(File f,int i,File bin)throws Exception{
  try(FileInputStream raw=new FileInputStream(f)){
   raw.getChannel().position(new int[]{612,560,592}[i]);
   try(DataInputStream in=new DataInputStream(new SingleXZInputStream(raw,65536))){
    if(i==0){part(in,4096,295928,bin,"proot");part(in,305664-4096-295928,18136,bin,"loader");}
    if(i==1)part(in,6656,14432,bin,"libandroid-shmem.so");
    if(i==2)part(in,73728,33592,bin,"libtalloc.so.2");
   }
  }
 }
 static void part(DataInputStream in,int skip,int length,File bin,String name)throws Exception{
  if(in.skipBytes(skip)!=skip)throw new EOFException(name);
  byte[] data=new byte[length];in.readFully(data);
  if(data[0]!=127||data[1]!=69||data[2]!=76||data[3]!=70)throw new IOException("Bad ELF "+name);
  File dest=new File(bin,name);
  try(FileOutputStream out=new FileOutputStream(dest)){out.write(data);}
  if(!dest.setExecutable(true,true))throw new IOException("chmod "+name);
 }
}
