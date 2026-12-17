package com.eladrave.poddesk;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.PixelCopy;
import java.io.*;

// Test APK only. Exercise Main, RFB negotiation and the real Android view without PRoot.
public class FrameActivity extends Main {
 private final Handler ui=new Handler(Looper.getMainLooper());
 private Screen display;
 @Override void desktopReady(){} // No Ubuntu service for the fixture.
 @Override void start(){
  new Thread(()->{
   try{
    ByteArrayOutputStream source=new ByteArrayOutputStream();
    DataOutputStream f=new DataOutputStream(source);
    f.writeBytes("RFB 003.008\n");f.writeByte(1);f.writeByte(1);f.writeInt(0);
    f.writeShort(1440);f.writeShort(810);f.write(new byte[16]);f.writeInt(0);
    f.writeInt(1);f.writeInt(0);f.writeShort(1440);f.writeShort(810);f.writeInt(0);
    byte[] line=new byte[2880];
    for(int x=0;x<1440;x++){
     if(x<360)line[2*x]=31;
     else line[2*x+1]=(byte)248;
    }
    for(int y=0;y<810;y++)f.write(line);
    Rfb r=new Rfb(new ByteArrayInputStream(source.toByteArray()),new ByteArrayOutputStream());
    display=new Screen(this,r);
    try{r.run(display);}catch(EOFException end){ui.postDelayed(()->verify(false),1200);}
   }catch(Exception e){Log.e("PodFrame","FAILED",e);}
  }).start();
 }
 void verify(boolean zoomed){
  int[] pos=new int[2];display.getLocationInWindow(pos);
  Bitmap capture=Bitmap.createBitmap(getWindow().getDecorView().getWidth(),getWindow().getDecorView().getHeight(),Bitmap.Config.ARGB_8888);
  PixelCopy.request(getWindow(),capture,status->{
   int y=pos[1]+display.getHeight()/2;
   int mid=capture.getPixel(pos[0]+display.getWidth()/2,y);
   int side=capture.getPixel(pos[0]+display.getWidth()/8,y);
   if(status!=PixelCopy.SUCCESS||Color.red(mid)<200||(zoomed?Color.red(side):Color.blue(side))<200){
    Log.e("PodFrame","FAILED zoom="+zoomed+" status="+status+" pixels="+Integer.toHexString(mid)+" "+Integer.toHexString(side));
   }else if(!zoomed){
    display.fitButton.performClick();
    ui.postDelayed(()->verify(true),600);
   }else Log.i("PodFrame","FIRST_FRAME_AND_ZOOM_PASS");
   capture.recycle();
  },ui);
 }
}
