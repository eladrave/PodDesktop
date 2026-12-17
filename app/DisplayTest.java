package com.eladrave.poddesk;
import java.net.*;
import java.nio.channels.*;
public class DisplayTest {
 public static void main(String[] args)throws Exception {
  try(SocketChannel s=SocketChannel.open(UnixDomainSocketAddress.of(args[0]))){
   Rfb r=new Rfb(Channels.newInputStream(s),Channels.newOutputStream(s));
   r.run(new Rfb.Display(){
    public void init(Viewport view){int w=view.width,h=view.height;if(w!=1440||h!=810)throw new AssertionError();}
    public void put(int x,int y,int w,int h,byte[] p){
     if(w!=1440||h!=810||p[0]!=0||(p[1]&255)!=248)throw new AssertionError(w+" "+h+" "+p[0]+" "+p[1]);
     try{r.pointer(5,5,0);r.key(97,true);r.key(97,false);}catch(Exception e){throw new AssertionError(e);}
     System.out.println("RFB red screen test passed");System.exit(0);
    }
   });
  }
 }
}
