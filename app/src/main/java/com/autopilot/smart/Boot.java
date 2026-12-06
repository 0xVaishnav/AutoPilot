package com.autopilot.smart;
import android.content.*;
public class Boot extends BroadcastReceiver {public void onReceive(Context c,Intent i){if(Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())&&Store.enabled(c)&&Store.p(c).getBoolean("boot",false)){try{c.startForegroundService(new Intent(c,Engine.class));}catch(Exception e){Store.log(c,"Boot start failed: "+e.getMessage());}}}}