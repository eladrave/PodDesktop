package com.eladrave.poddesk;
import java.util.*;
public class KeysTest {
 public static void main(String[] args){
  List<Integer> events=new ArrayList<>();
  Keys k=new Keys((key,down)->events.add(down?key:-key));
  k.text("p",true);k.text("px",true);k.text("pwd",true);k.text("pwd",false);
  k.text("\r\n\t",false);k.armControl(true);k.text("c",false);k.text("א",false);
  k.delete(1,1);
  List<Integer> want=new ArrayList<>();
  for(int sym:new int[]{'p','x',0xff08,'w','d',0xff0d,0xff09}){want.add(sym);want.add(-sym);}
  want.addAll(Arrays.asList(0xffe3,99,-99,-0xffe3));
  for(int sym:new int[]{0x010005d0,0xff08,0xffff}){want.add(sym);want.add(-sym);}
  if(!events.equals(want)||k.control())throw new AssertionError(events);
  System.out.println("Composition, corrections, Ctrl, Unicode, Return, Tab and deletion passed");
 }
}
