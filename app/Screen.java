package com.eladrave.poddesk;
import android.graphics.*;
import android.view.inputmethod.*;
import android.text.InputType;
import android.widget.*;
import android.view.*;
import java.util.concurrent.*;
import java.io.*;
class Screen extends View implements Rfb.Display {
 final Main main;final Rfb r;Bitmap frame;RectF area=new RectF();Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG);
 int[] colors;final ExecutorService send=Executors.newSingleThreadExecutor();
 final Keys keys;
 Button control;
 Screen(Main m,Rfb r){
  super(m);main=m;this.r=r;setFocusableInTouchMode(true);
  keys=new Keys(this::sendKey);
 }
 void sendKey(int symbol,boolean down){
  if(send.isShutdown())return;
  try{send.execute(()->{try{r.key(symbol,down);}catch(IOException ignored){}});}
  catch(RejectedExecutionException ignored){}
 }
 void updateControl(){
  if(control!=null)control.setTextColor(keys.control()?0xff64e9c6:0xffe5edf8);
 }
 int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
 Button button(LinearLayout row,String name,OnClickListener action){
  Button b=new Button(main);
  b.setAllCaps(false);b.setText(name);b.setTextSize(14);b.setSingleLine();
  b.setTextColor(0xffe5edf8);b.setMinWidth(0);b.setMinimumWidth(dp(46));
  b.setPadding(dp(9),0,dp(9),0);b.setFocusable(false);
  b.setBackgroundResource(android.R.drawable.list_selector_background);
  b.setOnClickListener(action);row.addView(b,new LinearLayout.LayoutParams(-2,dp(46)));
  return b;
 }
 void special(LinearLayout row,String label,int sym){
  button(row,label,v->{keys.key(sym);updateControl();});
 }
 void postDisplay(){main.runOnUiThread(()->{
  if(main.closing||send.isShutdown())return;
  LinearLayout column=new LinearLayout(main);column.setOrientation(LinearLayout.VERTICAL);
  column.setBackgroundColor(0xff070d16);
  column.addView(this,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout bar=new LinearLayout(main);bar.setBackgroundColor(0xff142237);
  button(bar,"Keyboard",v->{
   requestFocus();
   post(()->main.getSystemService(InputMethodManager.class).showSoftInput(this,0));
  }).setTextColor(0xff64e9c6);
  HorizontalScrollView scroll=new HorizontalScrollView(main);
  LinearLayout row=new LinearLayout(main);scroll.addView(row);
  bar.addView(scroll,new LinearLayout.LayoutParams(0,dp(46),1));
  control=button(row,"Ctrl",v->{keys.armControl(!keys.control());updateControl();});
  special(row,"Tab",0xff09);special(row,"Esc",0xff1b);
  special(row,"↑",0xff52);special(row,"↓",0xff54);
  special(row,"←",0xff51);special(row,"→",0xff53);
  special(row,"Enter",0xff0d);special(row,"Del",0xffff);
  button(bar,"Session",v->main.sessionMenu());
  column.addView(bar);
  main.setContentView(column);requestFocus();main.desktopReady();
 });}
 @Override public boolean onCheckIsTextEditor(){return true;}
 @Override public InputConnection onCreateInputConnection(EditorInfo info){
  info.inputType=InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
    |InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS|InputType.TYPE_TEXT_FLAG_MULTI_LINE;
  info.imeOptions=EditorInfo.IME_FLAG_NO_EXTRACT_UI|EditorInfo.IME_FLAG_NO_FULLSCREEN
    |EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING|EditorInfo.IME_ACTION_NONE;
  info.initialSelStart=info.initialSelEnd=0;
  keys.finish();
  return new BaseInputConnection(this,false){
   public boolean commitText(CharSequence s,int cursor){keys.text(s,false);updateControl();return true;}
   public boolean setComposingText(CharSequence s,int cursor){keys.text(s,true);updateControl();return true;}
   public boolean finishComposingText(){keys.finish();return true;}
   public boolean deleteSurroundingText(int before,int after){keys.delete(before,after);updateControl();return true;}
   public boolean deleteSurroundingTextInCodePoints(int before,int after){return deleteSurroundingText(before,after);}
   public boolean performEditorAction(int action){keys.key(0xff0d);updateControl();return true;}
   public boolean sendKeyEvent(KeyEvent e){return Screen.this.dispatchKeyEvent(e);}
  };
 }
 public void init(int w,int h){
  frame=Bitmap.createBitmap(w,h,Bitmap.Config.RGB_565);colors=new int[w*h];
  postDisplay();
 }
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
  if(send.isShutdown()||area.isEmpty())return true;
  if(e.getActionMasked()==MotionEvent.ACTION_DOWN)keys.finish();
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
  if(e.getAction()==KeyEvent.ACTION_MULTIPLE&&e.getCharacters()!=null){
   keys.text(e.getCharacters(),false);updateControl();return true;
  }
  int k=sym(e);if(k<=0)return super.dispatchKeyEvent(e);boolean down=e.getAction()==0;
  if(down&&keys.control()){keys.key(k);updateControl();return true;}
  keys.finish();
  sendKey(k,down);
  return true;
 }
}
