package com.eladrave.poddesk;

/** Delay the desktop button until a tap or drag is unambiguous. */
final class Touch {
 interface Pointer {void send(int x,int y,int buttons);}
 final Viewport view;
 final Pointer target;
 final float slop;
 private enum Mode {IDLE, TAP, PAN, DRAG, PINCH, IGNORE}
 private Mode mode=Mode.IDLE;
 private float startX,startY,lastX,lastY,span;
 Touch(Viewport v,float threshold,Pointer p){view=v;slop=threshold;target=p;}
 void pointer(float x,float y,int mask){target.send(view.x(x),view.y(y),mask);}
 void cancel(){
  if(mode==Mode.DRAG)pointer(lastX,lastY,0);
  mode=Mode.IDLE;
 }
 void down(float x,float y){
  cancel();
  startX=lastX=x;startY=lastY=y;
  mode=Mode.TAP;
 }
 private void drag(){
  mode=Mode.DRAG;
  pointer(startX,startY,1);
 }
 boolean hold(){
  if(mode!=Mode.TAP||view.zoom<=1||!view.contains(startX,startY))return false;
  drag();return true;
 }
 void move(float x,float y){
  if(mode==Mode.TAP){
   if(Math.hypot(x-startX,y-startY)<=slop)return;
   if(view.zoom>1)mode=Mode.PAN;
   else if(view.contains(startX,startY))drag();
   else mode=Mode.IGNORE;
  }
  if(mode==Mode.PAN)view.change(lastX,lastY,x,y,1);
  if(mode==Mode.DRAG)pointer(x,y,1);
  lastX=x;lastY=y;
 }
 void up(float x,float y){
  if(mode==Mode.TAP&&view.contains(startX,startY)){
   pointer(startX,startY,1);pointer(startX,startY,0);
  }else if(mode==Mode.DRAG)pointer(x,y,0);
  mode=Mode.IDLE;
 }
 void pair(float x1,float y1,float x2,float y2,boolean begin){
  float x=(x1+x2)*.5f,y=(y1+y2)*.5f;
  float distance=(float)Math.hypot(x1-x2,y1-y2);
  if(begin||mode!=Mode.PINCH){cancel();mode=Mode.PINCH;}
  else view.change(lastX,lastY,x,y,span>slop&&distance>slop?distance/span:1);
  lastX=x;lastY=y;span=distance;
 }
 void lifted(){
  // Ignore the remaining finger until a fresh down. Never click at pinch end.
  cancel();mode=Mode.IGNORE;
 }
}
