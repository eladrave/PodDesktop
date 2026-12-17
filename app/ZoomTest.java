package com.eladrave.poddesk;
import java.util.*;

public class ZoomTest {
 static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
 static void near(float a,float b){check(Math.abs(a-b)<.01f,a+" vs "+b);}
 public static void main(String[] args){
  Viewport v=new Viewport(1440,810);
  v.resize(1440,810);
  List<String> events=new ArrayList<>();
  Touch t=new Touch(v,8,(x,y,b)->events.add(x+","+y+":"+b));
  t.down(300,300);
  t.pair(300,300,500,300,true);
  t.pair(200,300,600,300,false);
  near(v.zoom,2);near(v.left(),-400);near(v.top(),-300);
  t.pair(240,320,640,320,false);
  near(v.left(),-360);near(v.top(),-280);
  t.lifted();t.move(550,300);t.up(550,300);
  check(events.isEmpty(),"pinch generated a click");
  t.down(440,320);t.up(441,320);
  check(events.equals(Arrays.asList("400,300:1","400,300:0")),"zoomed tap "+events);
  events.clear();
  t.down(500,300);t.move(300,200);t.up(300,200);
  check(events.isEmpty(),"pan generated an event");
  near(v.left(),-560);near(v.top(),-380);
  t.down(440,320);check(t.hold(),"hold failed");t.move(460,340);t.cancel();
  check(events.equals(Arrays.asList("500,350:1","510,360:1","510,360:0")),"drag "+events);
  events.clear();
  v.resize(1440,600);
  near(v.x(720),640);near(v.y(300),392);
  v.toggle();near(v.zoom,1);
  v.resize(1440,810);near(v.left(),0);near(v.top(),0);
  t.down(20,30);t.move(30,40);t.up(50,60);
  check(events.equals(Arrays.asList("20,30:1","30,40:1","50,60:0")),"normal drag");
  v.resize(720,1400);
  near(v.top(),497.5f);
  events.clear();t.down(5,30);t.up(5,30);check(events.isEmpty(),"margin click");
  v.change(360,700,360,700,50);near(v.zoom,8);
  v.change(0,0,9000,9000,1);
  near(v.left(),0);near(v.top(),0);
  v.change(0,0,-9000,-9000,1);near(v.right(),720);near(v.bottom(),1400);
  check(v.x(719)==1439&&v.y(1399)==809,"bottom right unreachable");
  v.toggle();near(v.zoom,1);v.toggle();near(v.zoom,2);
  Random random=new Random(7);
  for(int n=0;n<10000;n++){
   int w=300+random.nextInt(2400),h=300+random.nextInt(2400);
   v.resize(w,h);
   v.change(w/2f,h/2f,random.nextFloat()*w,random.nextFloat()*h,.2f+2*random.nextFloat());
   check(v.zoom>=1&&v.zoom<=8,"range");
   if(v.right()-v.left()>w+.01)check(v.left()<=.01&&v.right()>=w-.01,"x bounds");
   else near(v.left()+v.right(),w);
   if(v.bottom()-v.top()>h+.01)check(v.top()<=.01&&v.bottom()>=h-.01,"y bounds");
   else near(v.top()+v.bottom(),h);
   int x=random.nextInt(1440),y=random.nextInt(810);
   check(v.x(v.left()+(x+.5f)*(v.right()-v.left())/1440)==x,"x transform");
   check(v.y(v.top()+(y+.5f)*(v.bottom()-v.top())/810)==y,"y transform");
  }
  System.out.println("Pinch, pan, tap, drag, cancel, fit, resize and 10000 transform checks passed");
 }
}
