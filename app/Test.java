package com.eladrave.poddesk;
import java.io.*;
public class Test {
 public static void main(String[] a)throws Exception{
 File d=new File("testroot");Root.unpack(new File("base.tgz"),new FileInputStream("app/assets/index"),d);Root.support(new File("ul.zip"),d);
 for(String f:new String[]{"bin/bash","usr/bin/apt-get","proot","loader"})if(!new File(d,f).canExecute())throw new IOException(f);
 }
}
