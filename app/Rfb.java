package com.eladrave.poddesk;
import java.io.*;
class Rfb {
 interface Display {void init(Viewport viewport);void put(int x,int y,int w,int h,byte[] pixels);}
 final DataInputStream in;final DataOutputStream out;
 private int w,h;
 Rfb(InputStream i,OutputStream o){in=new DataInputStream(new BufferedInputStream(i,65536));out=new DataOutputStream(o);}
 synchronized void request(int delta)throws IOException{
  out.writeByte(3);out.writeByte(delta);out.writeInt(0);out.writeShort(w);out.writeShort(h);out.flush();
 }
 synchronized void pointer(int x,int y,int buttons)throws IOException{
  out.writeByte(5);out.writeByte(buttons);out.writeShort(x);out.writeShort(y);out.flush();
 }
 synchronized void key(int sym,boolean down)throws IOException{
  out.writeByte(4);out.writeByte(down?1:0);out.writeShort(0);out.writeInt(sym);out.flush();
 }
 void skip(int n)throws IOException{
  if(n<0||n>16777216)throw new IOException("Invalid length");
  while(n>0){int k=in.skipBytes(n);if(k==0)throw new EOFException();n-=k;}
 }
 void run(Display d)throws IOException{
  byte[] ver=new byte[12];in.readFully(ver);
  if(!new String(ver,"ASCII").equals("RFB 003.008\n"))throw new IOException("Expected RFB 3.8");
  out.write(ver);out.flush();
  int count=in.readUnsignedByte();boolean ok=false;
  for(int j=0;j<count;j++)if(in.readUnsignedByte()==1)ok=true;
  if(!ok)throw new IOException("Private socket handshake rejected");
  out.writeByte(1);out.flush();if(in.readInt()!=0)throw new IOException("VNC rejected");
  out.writeByte(1);out.flush();w=in.readUnsignedShort();h=in.readUnsignedShort();
  if(w<1||h<1||w>4096||h>4096)throw new IOException("Invalid dimensions");
  skip(16);skip(in.readInt());
  out.write(new byte[]{0,0,0,0,16,16,0,1,0,31,0,63,0,31,11,5,0,0,0,0});
  out.write(new byte[]{2,0,0,1,0,0,0,0});request(0);
  d.init(new Viewport(w,h));byte[] buf=new byte[w*h*2];
  while(true){
   int type=in.readUnsignedByte();
   if(type==2)continue;
   if(type==3){skip(3);skip(in.readInt());continue;}
   if(type!=0)throw new IOException("Unexpected VNC message "+type);
   skip(1);int n=in.readUnsignedShort();
   while(n-->0){
    int x=in.readUnsignedShort(),y=in.readUnsignedShort(),a=in.readUnsignedShort(),b=in.readUnsignedShort();
    if(in.readInt()!=0||x+a>w||y+b>h)throw new IOException("Invalid framebuffer rectangle");
    in.readFully(buf,0,a*b*2);if(a*b>0)d.put(x,y,a,b,buf);
   }
   request(1);
  }
 }
}
