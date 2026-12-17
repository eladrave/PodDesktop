package com.eladrave.poddesk;

/** View pixels and RFB pixels share this transform, including letterbox margins. */
final class Viewport {
 final int width,height;
 private int vw,vh;
 private float fit,scale,left,top;
 float zoom=1;
 Viewport(int width,int height){
  if(width<=0||height<=0)throw new IllegalArgumentException("Desktop dimensions unavailable");
  this.width=width;this.height=height;
 }
 float left(){return left;}
 float top(){return top;}
 float right(){return left+width*scale;}
 float bottom(){return top+height*scale;}
 boolean contains(float x,float y){return x>=left&&x<right()&&y>=top&&y<bottom();}
 private static float clamp(float value,float lo,float hi){return Math.max(lo,Math.min(value,hi));}
 int x(float value){return (int)clamp((value-left)/scale,0,width-1);}
 int y(float value){return (int)clamp((value-top)/scale,0,height-1);}
 private static float bound(float offset,float size,int view){
  return size<=view?(view-size)/2:clamp(offset,view-size,0);
 }
 private void place(float x,float y){
  left=bound(x,width*scale,vw);
  top=bound(y,height*scale,vh);
 }
 void resize(int w,int h){
  if(w<=0||h<=0)return;
  float cx=scale>0?(vw*.5f-left)/scale:width*.5f;
  float cy=scale>0?(vh*.5f-top)/scale:height*.5f;
  vw=w;vh=h;
  fit=Math.min((float)w/width,(float)h/height);
  scale=fit*zoom;
  place(w*.5f-cx*scale,h*.5f-cy*scale);
 }
 void change(float fromX,float fromY,float toX,float toY,float ratio){
  if(scale<=0||!(ratio>0)||!Float.isFinite(ratio))return;
  float x=(fromX-left)/scale,y=(fromY-top)/scale;
  zoom=clamp(zoom*ratio,1,8);
  scale=fit*zoom;
  place(toX-x*scale,toY-y*scale);
 }
 void toggle(){
  change(vw*.5f,vh*.5f,vw*.5f,vh*.5f,zoom>1?0.1f:2);
 }
}
