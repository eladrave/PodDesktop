package com.eladrave.poddesk;
import android.app.*;
import android.os.Bundle;
import android.net.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
public class Main extends Activity {
 File dir,root;TextView log;Button retry;LinearLayout panel;
 volatile LocalSocket sock;volatile boolean closing;
 static final Object SESSION_LOCK=new Object();
 StringBuilder tail=new StringBuilder();
 public void onCreate(Bundle b){
  super.onCreate(b);dir=getFilesDir();root=new File(dir,"ubuntu");
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(48,30,48,30);panel.setBackgroundColor(0xff101b30);
  TextView title=new TextView(this);title.setText("Pod Desktop Plus 0.6   /   Ubuntu 24.04");title.setTextSize(25);title.setTextColor(0xff65e6c6);panel.addView(title);
  TextView hint=new TextView(this);hint.setText("First launch downloads Ubuntu and XFCE. Keep this window open on Wi-Fi.\nTap Keyboard to type. Use Session to hide or shut down Ubuntu.");hint.setTextSize(16);panel.addView(hint);
  log=new TextView(this);log.setTypeface(android.graphics.Typeface.MONOSPACE);log.setGravity(Gravity.BOTTOM);log.setTextSize(13);log.setTextColor(0xffdbe8ff);
  panel.addView(log,new LinearLayout.LayoutParams(-1,0,1));
  retry=new Button(this);retry.setText("Start again");retry.setOnClickListener(v->start());panel.addView(retry);
  setContentView(panel);start();
 }
 void start(){retry.setVisibility(View.GONE);new Thread(()->{synchronized(SESSION_LOCK){if(!closing)runDesktop();}}).start();}
 void line(String l){
  if(l.length()>300)l=l.substring(0,300);
  synchronized(tail){
   tail.append(l).append('\n');if(tail.length()>3200)tail.delete(0,tail.length()-3000);
   String s=tail.toString();runOnUiThread(()->log.setText(s));
  }
 }
 void write(File f,String s)throws Exception{Files.write(f.toPath(),s.getBytes("UTF-8"));}
 void setup()throws Exception{
  if(!Arrays.asList(android.os.Build.SUPPORTED_ABIS).contains("arm64-v8a"))throw new IOException("Requires ARM64 Android");
  File stamp=new File(dir,"installed1");
  if(!stamp.exists()){
   if(dir.getUsableSpace()<3500000000L)throw new IOException("Free at least 3.5 GB to start");
   File z=new File(dir,"support.zip"),t=new File(dir,"base.gz");
   line("1 / 4   Downloading and checking UserLAnd support tools");
   Root.fetch(z,"https://github.com/CypherpunkArmory/UserLAnd-Assets-Support/releases/download/v1.4.36/arm64-v8a-assets.zip",Root.UL);
   Root.support(z,dir);z.delete();
   line("2 / 4   Downloading and checking Ubuntu Base ARM64");
   Root.fetch(t,"https://cdimage.ubuntu.com/ubuntu-base/releases/24.04/release/ubuntu-base-24.04.5-base-arm64.tar.gz",Root.BASE);
   line("3 / 4   Extracting Ubuntu");
   Root.unpack(t,getAssets().open("index"),root);t.delete();
   write(new File(root,"etc/hosts"),"127.0.0.1 localhost ubuntu localhost.localdomain\n::1 localhost\n");
   stamp.createNewFile();
  }
  ConnectivityManager cm=getSystemService(ConnectivityManager.class);
  LinkProperties lp=cm.getLinkProperties(cm.getActiveNetwork());
  String dns="";
  if(lp!=null)for(java.net.InetAddress a:lp.getDnsServers())if(!a.isLinkLocalAddress())dns+="nameserver "+a.getHostAddress()+"\n";
  if(dns.isEmpty()&&!new File(root,"var/lib/pod-ready-v1").exists())throw new IOException("No DNS servers available. Check Wi-Fi and retry.");
  if(!dns.isEmpty())write(new File(root,"etc/resolv.conf"),dns);
  try(InputStream s=getAssets().open("start.sh")){Files.copy(s,new File(root,"pod.sh").toPath(),StandardCopyOption.REPLACE_EXISTING);}
 }
 File alt(){return new File(dir,"runtime105");}
 ProcessBuilder guest(int mode,String script){
   File bin=(mode%2==1)?alt():dir;
   ProcessBuilder pb=new ProcessBuilder(bin+"/proot","--kill-on-exit","--link2symlink","--sysvipc","-0","-r",root.toString(),"-w","/","-b","/dev","-b","/proc","-b","/sys","-b",root+"/tmp:/dev/shm","-b",dir+"/stat8:/proc/stat","-b",dir+"/uptime:/proc/uptime","/usr/bin/env","-i","HOME=/root","USER=root","LOGNAME=root","TERM=xterm-256color","PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin","/bin/bash",script);
   pb.directory(dir);pb.redirectErrorStream(true);Map<String,String> env=pb.environment();
   env.put("LD_LIBRARY_PATH",bin.toString());env.put("PROOT_LOADER",bin+"/loader");env.put("PROOT_TMP_DIR",dir.toString());env.put("HOME",dir.toString());

   if(mode>=2)env.put("PROOT_NO_SECCOMP","1");
   if(mode>=4){pb.command().remove("--sysvipc");pb.command().remove("--link2symlink");}
   return pb;
 }
 int choose()throws Exception{
  android.content.SharedPreferences prefs=getSharedPreferences("compat2",0);
  int saved=prefs.getInt("mode",-1);
  boolean unavailable=false;
  String summary="";
  for(int i=-1;i<6&&!closing;i++){
   int mode=i<0?saved:i;
   if(mode<0||(i>=0&&i==saved))continue;
   if(mode%2==1&&!new File(alt(),"ready").exists()){
    if(unavailable)continue;
    line("Checking alternate PRoot download");
    try{Compat.install(alt());}catch(Exception e){unavailable=true;line("Download failed: "+e);summary+=" download failed";continue;}
   }
   line("Filesystem test "+mode+" / "+(mode%2==0?"UserLAnd":"Termux"));
   File logFile=new File(dir,"check.log");
   Process test=null;
   try{
    test=guest(mode,"/probe.sh").redirectOutput(logFile).start();
    if(!test.waitFor(25,java.util.concurrent.TimeUnit.SECONDS)){test.destroyForcibly();line("Probe timed out");summary+=" "+mode+":timeout";continue;}
    String report=new String(Files.readAllBytes(logFile.toPath()),"UTF-8");
    if(test.exitValue()==0&&report.contains("POD_CHECK_OK")&&!report.contains("Function not implemented")){
     line("Filesystem test passed in mode "+mode);
     prefs.edit().putInt("mode",mode).apply();return mode;
    }
    summary+=" "+mode+":"+test.exitValue();
    line(report.substring(Math.max(0,report.length()-350)));
   }catch(IOException e){line(e.toString());summary+=" "+mode+":error";}
   finally{if(test!=null&&test.isAlive())test.destroyForcibly();}
  }
  throw new IOException("No working mode."+summary+" Android "+android.os.Build.VERSION.SDK_INT+" kernel "+System.getProperty("os.version"));
 }
 LocalSocket connect(File session)throws IOException{
  LocalSocket client=new LocalSocket();
  try{
   client.connect(new LocalSocketAddress(new File(session,"rfb").getPath(),LocalSocketAddress.Namespace.FILESYSTEM));
   return client;
  }catch(IOException e){client.close();throw e;}
 }
 void stopSession(File session,Process p){
  if(session!=null&&session.isDirectory()){
   try{new File(session,"stop").createNewFile();}catch(IOException ignored){}
  }
  if(p==null)return;
  try{
   if(!p.waitFor(5,java.util.concurrent.TimeUnit.SECONDS)){
    p.destroy();
    if(!p.waitFor(2,java.util.concurrent.TimeUnit.SECONDS))p.destroyForcibly();
   }
  }catch(InterruptedException e){Thread.currentThread().interrupt();p.destroy();}
 }
 void runDesktop(){
  Screen screen=null;Process p=null;File session=null;
  android.content.SharedPreferences state=getSharedPreferences("desktop3",0);
  try{
   String last=state.getString("active","");
   if(last.matches("pod-[a-f0-9]{12}")){
    File old=new File(root,"tmp/"+last);
    if(new File(old,"ready").exists()&&!new File(old,"stop").exists()){
     try{
      sock=connect(old);
      session=old;
      line("Reconnecting to desktop");
     }catch(IOException stale){line("Previous display unavailable. Starting a new one.");}
    }
   }
   if(sock==null){
    setup();if(closing)return;
    line("4 / 4   Starting PRoot and checking XFCE packages");
    for(String name:new String[]{"probe","display"}){
     try(InputStream input=getAssets().open(name+".sh")){
      Files.copy(input,new File(root,name.equals("probe")?"probe.sh":"pod-display.sh").toPath(),StandardCopyOption.REPLACE_EXISTING);
     }
    }
    int mode=choose();
    if(closing)return;
    String id="pod-"+UUID.randomUUID().toString().replace("-","").substring(0,12);
    session=new File(root,"tmp/"+id);
    if(!session.mkdir())throw new IOException("Cannot create display directory");
    android.system.Os.chmod(session.getPath(),0700);
    state.edit().putString("active",id).commit();
    ProcessBuilder pb=guest(mode,"/pod.sh");
    pb.command().add("/tmp/"+id);
    p=pb.start();p.getOutputStream().close();
    InputStream output=p.getInputStream();
    Thread reader=new Thread(()->{try(BufferedReader r=new BufferedReader(new InputStreamReader(output))){String s;while((s=r.readLine())!=null)line(s);}catch(IOException ignored){}});reader.start();
    int errors=0;
    while(!closing&&p.isAlive()){
     if(!new File(session,"ready").exists()){Thread.sleep(250);continue;}
     try{sock=connect(session);break;}
     catch(IOException e){if(++errors>=15)throw e;Thread.sleep(300);}
    }
    if(closing)return;
    if(sock==null){reader.join(1000);throw new IOException("Ubuntu exited with status "+p.waitFor());}
   }
   if(closing)return;
   Rfb r=new Rfb(sock.getInputStream(),sock.getOutputStream());
   screen=new Screen(this,r);r.run(screen);
  }catch(Exception e){if(!closing)line("Session ended. "+e);}
  finally{
   if(screen!=null)screen.send.shutdownNow();
   if(sock!=null)try{sock.close();}catch(Exception ignored){}sock=null;
   stopSession(session,p);
   if(session!=null)state.edit().remove("active").commit();

   if(!closing)runOnUiThread(()->{desktopClosed();setContentView(panel);retry.setVisibility(View.VISIBLE);});
  }
 }
 boolean live,visible,serviceStarted;
 void desktopReady(){live=true;keepAlive();}
 void keepAlive(){
  if(!live||!visible||serviceStarted||closing)return;
  try{
   startForegroundService(new android.content.Intent(this,DesktopService.class));
   serviceStarted=true;
  }catch(RuntimeException e){
   Toast.makeText(this,"Android limited background operation. Save work before leaving.",Toast.LENGTH_LONG).show();
  }
 }
 void desktopClosed(){
  live=false;
  if(serviceStarted)stopService(new android.content.Intent(this,DesktopService.class));
  serviceStarted=false;
 }
 protected void onResume(){super.onResume();visible=true;keepAlive();}
 protected void onPause(){visible=false;super.onPause();}
 void sessionMenu(){
  new AlertDialog.Builder(this).setTitle("Ubuntu session")
   .setMessage("Keep running leaves windows open while Android allows. Shut down closes all apps and ends running commands. Save work first.")
   .setPositiveButton("Keep running",(d,i)->moveTaskToBack(true))
   .setNeutralButton("Shut down",(d,i)->confirmShutdown())
   .setNegativeButton("Cancel",null).show();
 }
 void confirmShutdown(){
  new AlertDialog.Builder(this).setTitle("Shut down Ubuntu?")
   .setMessage("Unsaved work will be lost. Installed software and saved files stay on this device.")
   .setPositiveButton("Shut down",(d,i)->finish()).setNegativeButton("Cancel",null).show();
 }
 public void onBackPressed(){if(live)sessionMenu();else confirmShutdown();}
 protected void onDestroy(){
  closing=true;desktopClosed();
  LocalSocket client=sock;
  if(client!=null)new Thread(()->{
   try{client.shutdownInput();}catch(IOException ignored){}
   try{client.close();}catch(IOException ignored){}
  }).start();
  super.onDestroy();
 }
}
