package com.eladrave.poddesk;
import java.net.*;
import java.io.*;
import java.nio.channels.*;
import java.nio.file.*;

// Send a partial line, reconnect through RFB and complete it in the same terminal.
public class TerminalTest {
 static class Sent extends RuntimeException {}
 static void type(Path path,boolean first)throws Exception{
  try(SocketChannel s=SocketChannel.open(UnixDomainSocketAddress.of(path))){
   Rfb r=new Rfb(Channels.newInputStream(s),Channels.newOutputStream(s));
   Keys keys=new Keys((symbol,down)->{
    try{r.key(symbol,down);}catch(IOException e){throw new UncheckedIOException(e);}
   });
   r.run(new Rfb.Display(){
    public void init(int w,int h){}
    public void put(int x,int y,int w,int h,byte[] p){
     if(first){
      keys.text("p",true);keys.text("po",true);keys.text("pod",false);
     }else{
      keys.text(" desktoxx",false);keys.delete(2,0);keys.text("p\n",false);
     }
     throw new Sent();
    }
   });
  }catch(Sent sent){Thread.sleep(300);}
 }
 public static void main(String[] args)throws Exception{
  Path dir=Paths.get(args[0]);
  type(dir.resolve("rfb"),true);
  type(dir.resolve("rfb"),false);
  for(int i=0;i<40;i++){
   if(Files.exists(dir.resolve("result"))&&Files.readString(dir.resolve("result")).equals("pod desktop")){
    System.out.println("Terminal retained partial input across VNC reconnect");return;
   }
   Thread.sleep(100);
  }
  throw new AssertionError("Terminal did not receive the expected line");
 }
}
