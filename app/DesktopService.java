package com.eladrave.poddesk;
import android.app.*;
import android.content.Intent;
import android.os.IBinder;

public class DesktopService extends Service {
 public IBinder onBind(Intent intent){return null;}
 public int onStartCommand(Intent intent,int flags,int id){
  String channel="desktop";
  getSystemService(NotificationManager.class).createNotificationChannel(
    new NotificationChannel(channel,"Ubuntu session",NotificationManager.IMPORTANCE_LOW));
  PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,Main.class)
    .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP),
    PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  Notification note=new Notification.Builder(this,channel)
    .setSmallIcon(android.R.drawable.ic_menu_view)
    .setContentTitle("Ubuntu desktop is running")
    .setContentText("Tap to return. Use Session to shut down.")
    .setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).build();
  startForeground(40,note);
  return START_NOT_STICKY;
 }
}
