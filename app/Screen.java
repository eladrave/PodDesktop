package com.eladrave.poddesk;
import android.graphics.*;
import android.view.*;
import java.util.concurrent.*;
import java.io.*;
class Screen extends View implements Rfb.Display {
 final Main main;final Rfb r;Bitmap frame;RectF area=new RectF();Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG);
 int[] colors;final ExecutorService send=Executors.newSingleThreadExecutor();
 Screen(Main m,Rfb r){super(m);main=m;this.r=r;setFocusableInTouchMode(true);}
 public void init(int w,int h){
  frame=Bitmap.createBitmap(w,h,Bitmap.Config.RGB_565);colors=new int[w*h];
  postDisplay();
 }
 void postDisplay(){main.runOnUiThread(()->{if(!main.closing){main.setContentView(this);requestFocus();}});}
 public void put(int x,int y,int w,int h,byte[] p){
  for(int i=0;i<w*h;i++){
   int v=(p[i*2]&255)|(p[i*2+1]<<8);
   colors[i]=0xff000000|((v&63488)<<8)|((v&2016)<<5)|((v&31)<<3);
  }
  synchronized(frame){frame.setPixels(colors,0,w,x,y,w,h);}
  postInvalidateOnAnimation();
 }
 protected void onDraw(Canvas c){
  float s=Math.min(getWidth()/(float)r.w,getHeight()/(float)r.h);
  float l=(getWidth()-s*r.w)/2,t=(getHeight()-s*r.h)/2;
  area.set(l,t,l+s*r.w,t+s*r.h);
  synchronized(frame){c.drawBitmap(frame,null,area,paint);}
 }
 boolean mouse(MotionEvent e){
  int x=Math.max(0,Math.min(r.w-1,(int)((e.getX()-area.left)*r.w/area.width())));
  int y=Math.max(0,Math.min(r.h-1,(int)((e.getY()-area.top)*r.h/area.height())));
  int a=e.getActionMasked(),b=e.getButtonState();
  int mask=a==MotionEvent.ACTION_SCROLL?(e.getAxisValue(MotionEvent.AXIS_VSCROLL)>0?8:16):
   a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL?0:(b&2)!=0?4:(b&4)!=0?2:(b&1)!=0||a==0||a==2?1:0;
  send.execute(()->{try{r.pointer(x,y,mask);if(mask>=8)r.pointer(x,y,0);}catch(IOException ignored){}});
  return true;
 }
 public boolean onTouchEvent(MotionEvent e){return mouse(e);}
 public boolean onGenericMotionEvent(MotionEvent e){return mouse(e);}
 public boolean onHoverEvent(MotionEvent e){return mouse(e);}
 int sym(KeyEvent e){
  int c=e.getKeyCode();
  if(c>=131&&c<=142)return 0xffbe+c-131;
  switch(c){
   case 19:return 0xff52;case 20:return 0xff54;case 21:return 0xff51;case 22:return 0xff53;
   case 66:case 160:return 0xff0d;case 67:return 0xff08;case 61:return 0xff09;
   case 111:return 0xff1b;case 112:return 0xffff;case 113:return 0xffe3;case 114:return 0xffe4;
   case 59:return 0xffe1;case 60:return 0xffe2;case 57:return 0xffe9;case 58:return 0xffea;
   case 122:return 0xff50;case 123:return 0xff57;case 92:return 0xff55;case 93:return 0xff56;
   default:return e.getUnicodeChar(e.getMetaState()&KeyEvent.META_SHIFT_ON);
  }
 }
 public boolean dispatchKeyEvent(KeyEvent e){
  int k=sym(e);if(k<=0)return super.dispatchKeyEvent(e);boolean down=e.getAction()==0;
  send.execute(()->{try{r.key(k,down);}catch(IOException ignored){}});
  return true;
 }
}
