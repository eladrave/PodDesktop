package com.eladrave.poddesk;
import java.io.*;
public class ProtocolTest {
 public static void main(String[] args)throws Exception{
  ByteArrayOutputStream fixture=new ByteArrayOutputStream(),sent=new ByteArrayOutputStream();
  DataOutputStream f=new DataOutputStream(fixture);
  f.writeBytes("RFB 003.008\n");f.writeByte(1);f.writeByte(1);f.writeInt(0);
  f.writeShort(1440);f.writeShort(810);f.write(new byte[16]);f.writeInt(0);
  f.writeInt(1);f.writeShort(2);f.writeShort(5);f.writeShort(1);f.writeShort(1);f.writeInt(0);f.writeShort(248);
  Rfb r=new Rfb(new ByteArrayInputStream(fixture.toByteArray()),sent);
  boolean[] seen={false};
  try{r.run(new Rfb.Display(){
   public void init(Viewport view){int w=view.width,h=view.height;if(w!=1440||h!=810)throw new AssertionError();
    view.resize(690,1304);
    if(!(view.right()>view.left()&&view.bottom()>view.top())||
      !Float.isFinite(view.bottom())||!view.contains(345,652))throw new AssertionError("blank first frame");
    view.toggle();
    if(view.zoom!=2||Math.abs(view.x(345)-720)>1||Math.abs(view.y(652)-405)>1)
      throw new AssertionError("wrong zoom center after handshake");
   }
   public void put(int x,int y,int w,int h,byte[] p){
    if(x!=2||y!=5||w!=1||h!=1||p[0]!=0||(p[1]&255)!=248)throw new AssertionError();
    seen[0]=true;
   }
  });}catch(EOFException expected){}
  r.pointer(5,6,1);r.key(97,true);r.key(97,false);
  byte[] a=sent.toByteArray();
  if(!seen[0]||a.length!=84||a[62]!=5||a[63]!=1||a[68]!=4||a[69]!=1||a[75]!=97||a[77]!=0)throw new AssertionError();
  System.out.println("RFB protocol test passed");
 }
}
