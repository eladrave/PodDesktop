package com.eladrave.poddesk;
import java.io.*;
import java.nio.file.*;
import java.util.*;
public class CompatTest {
 public static void main(String[] args)throws Exception{
  File target=new File("checks/bin");target.mkdirs();
  for(int i=0;i<3;i++)Compat.extract(new File("term",new File(Compat.packages[i][0]).getName()),i,target);
  for(String f:new String[]{"bin/proot","libexec/proot/loader","lib/libtalloc.so.2","lib/libandroid-shmem.so"}){
   File dest=new File(target,new File(f).getName());
   if(!dest.canExecute()||!Arrays.equals(Files.readAllBytes(dest.toPath()),Files.readAllBytes(Paths.get("term/data/data/com.termux/files/usr",f))))throw new AssertionError(f);
  }
  System.out.println("All 4 runtime files match dpkg-deb");
 }
}
