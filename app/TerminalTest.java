package com.eladrave.poddesk;
import java.net.*;
import java.util.Arrays;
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
    int remaining; boolean typed;
    public void init(Viewport view){int w=view.width,h=view.height;remaining=w*h;}
    public void put(int x,int y,int w,int h,byte[] p){
     // Drain the initial full frame before typing. Disconnect only after
     // the server paints a response, so pending client input is not dropped.
     if(typed)throw new Sent();
     remaining-=w*h;
     if(remaining>0)return;
     typed=true;
     if(first){
      keys.text("p",true);keys.text("po",true);keys.text("pod",false);
     }else{
      keys.text(" desktoxx",false);keys.delete(2,0);keys.text("p\n",false);
     }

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
  throw new AssertionError("Unexpected terminal input: "+(Files.exists(dir.resolve("result"))?Arrays.toString(Files.readAllBytes(dir.resolve("result"))):"no line"));
 }
}
