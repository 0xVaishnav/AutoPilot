package com.autopilot.smart;
import android.content.*; import org.json.*; import java.util.*; import java.text.*;
final class Store {
 static final String[] TRIGGERS={"Manual only","Daily time","Battery below or equal","Battery above or equal","Charger connected","Charger disconnected","Screen on","Screen off","Wi-Fi connected","Wi-Fi disconnected"};
 static final String[] CONDITIONS={"Always","Charging","Not charging","Wi-Fi connected","Wi-Fi disconnected","Screen on","Screen off","Battery at least","Battery at most"};
 static final String[] ACTIONS={"Show notification","Media volume %","Ring volume %","Brightness %","Do Not Disturb on","Do Not Disturb off","Vibrate ms","Delay seconds"};
 static SharedPreferences p(Context c){return c.getSharedPreferences("autopilot",0);}
 static JSONArray arr(String s){try{return new JSONArray(s);}catch(Exception e){return new JSONArray();}}
 static JSONArray rules(Context c){return arr(p(c).getString("rules","[]"));}
 static void save(Context c,JSONArray a){p(c).edit().putString("rules",a.toString()).apply();}
 static JSONObject obj(Object... a){JSONObject j=new JSONObject();try{for(int i=0;i<a.length;i+=2)j.put((String)a[i],a[i+1]);}catch(Exception e){throw new IllegalArgumentException(e);}return j;}
 static JSONObject copy(JSONObject j){try{return new JSONObject(j.toString());}catch(Exception e){throw new IllegalArgumentException(e);}}
 static JSONObject rule(String name,int trig,String val,JSONArray acts){return obj("id",UUID.randomUUID().toString(),"name",name,"enabled",true,"trigger",trig,"value",val,"days",127,"condition",0,"condition2",0,"conditionValue","50","conditionValue2","50","actions",acts);}
 static JSONArray actions(Object... a){JSONArray j=new JSONArray();for(int i=0;i<a.length;i+=2)j.put(obj("type",a[i],"value",a[i+1]));return j;}
 static synchronized void log(Context c,String s){JSONArray a=arr(p(c).getString("log","[]"));JSONArray b=new JSONArray();b.put(new SimpleDateFormat("dd MMM HH:mm:ss",Locale.getDefault()).format(new Date())+"  •  "+s);for(int i=0;i<Math.min(299,a.length());i++)b.put(a.optString(i));p(c).edit().putString("log",b.toString()).apply();}
 static boolean enabled(Context c){return p(c).getBoolean("engine",false);}
 static int num(String s,int lo,int hi){int n=Integer.parseInt(s.trim());if(n<lo||n>hi)throw new IllegalArgumentException("Enter "+lo+"–"+hi);return n;}
 static String validate(JSONObject r){try{if(r.optString("name").trim().isEmpty())return "Enter a rule name";int t=r.optInt("trigger",-1);if(t<0||t>=TRIGGERS.length)return "Invalid trigger";String v=r.optString("value");if(t==1&&!v.matches("([01][0-9]|2[0-3]):[0-5][0-9]"))return "Use time HH:mm (24-hour)";if(t==2||t==3)num(v,0,100);if(r.optInt("days",0)<1||r.optInt("days")>127)return "Select at least one weekday";for(int i=0;i<2;i++){String suffix=i==0?"":"2";int k=r.optInt("condition"+suffix,0);if(k<0||k>=CONDITIONS.length)return "Invalid condition";if(k>=7)num(r.optString("conditionValue"+suffix),0,100);}JSONArray a=r.optJSONArray("actions");if(a==null||a.length()==0||a.length()>30)return "Add 1–30 actions";for(int i=0;i<a.length();i++){JSONObject x=a.getJSONObject(i);int k=x.optInt("type",-1);String av=x.optString("value");if(k<0||k>=ACTIONS.length)return "Invalid action";if(k>=1&&k<=3)num(av,0,100);if(k==6)num(av,1,10000);if(k==7)num(av,1,3600);if(k==0&&av.trim().isEmpty())return "Enter notification text";}return null;}catch(Exception e){return "Invalid value: "+e.getMessage();}}
 static String summary(JSONObject r){int t=r.optInt("trigger");String s=TRIGGERS[t];if(t>=1&&t<=3)s+=" "+r.optString("value")+(t==1?"":"%");JSONArray a=r.optJSONArray("actions");return s+"  →  "+(a==null?0:a.length())+" action(s)";}
}