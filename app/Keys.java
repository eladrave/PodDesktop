package com.eladrave.poddesk;

// Android input methods may replace an entire composing word on every keystroke.
final class Keys {
 interface Sink { void event(int symbol, boolean down); }
 private final Sink sink;
 private String composing="";
 private boolean ctrl;
 Keys(Sink sink){this.sink=sink;}
 synchronized void armControl(boolean value){ctrl=value;}
 synchronized boolean control(){return ctrl;}
 synchronized void finish(){composing="";}
 synchronized void key(int symbol){
  finish();
  tap(symbol);
 }
 private void tap(int symbol){
  boolean modified=ctrl;
  ctrl=false;
  if(modified)sink.event(0xffe3,true);
  sink.event(symbol,true);
  sink.event(symbol,false);
  if(modified)sink.event(0xffe3,false);
 }
 synchronized void delete(int before,int after){
  finish();
  for(int i=0;i<Math.min(4096,before);i++)tap(0xff08);
  for(int i=0;i<Math.min(4096,after);i++)tap(0xffff);
 }
 synchronized void text(CharSequence incoming,boolean pending){
  String next=incoming.toString().replace("\r\n","\n");
  int pos=0;
  while(pos<composing.length()&&pos<next.length()&&composing.codePointAt(pos)==next.codePointAt(pos))
   pos+=Character.charCount(next.codePointAt(pos));
  for(int i=composing.codePointCount(pos,composing.length());i>0;i--)tap(0xff08);
  while(pos<next.length()){
   int cp=next.codePointAt(pos);
   pos+=Character.charCount(cp);
   if(cp==10||cp==13)tap(0xff0d);
   else if(cp==9)tap(0xff09);
   else if(cp==8)tap(0xff08);
   else if(cp>=32&&cp!=127)tap(cp<=255?cp:0x01000000|cp);
  }
  composing=pending?next:"";
 }
}
