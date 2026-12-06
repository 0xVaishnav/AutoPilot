package com.autopilot.smart;
import java.net.*;
final class Relay {
 static URL validate(String address) throws Exception {
   URI uri=new URI(address.trim());
   String scheme=uri.getScheme(), host=uri.getHost();
   if(!"http".equalsIgnoreCase(scheme)&&!"https".equalsIgnoreCase(scheme))throw new IllegalArgumentException("Use an HTTP or HTTPS OFF URL");
   if(host==null||uri.getUserInfo()!=null||uri.getFragment()!=null||!host.matches("[0-9]{1,3}(\\.[0-9]{1,3}){3}"))throw new IllegalArgumentException("Use the plug's private IPv4 address; no embedded credentials");
   String[] oct=host.split("\\.");int[] ip=new int[4];for(int i=0;i<4;i++){ip[i]=Integer.parseInt(oct[i]);if(ip[i]>255||!Integer.toString(ip[i]).equals(oct[i]))throw new IllegalArgumentException("Invalid IP address");}
   if(!(ip[0]==10||ip[0]==192&&ip[1]==168||ip[0]==172&&ip[1]>=16&&ip[1]<=31))throw new IllegalArgumentException("Only private local network IPs are supported");
   if(uri.getPort()==0||uri.getPort()>65535)throw new IllegalArgumentException("Invalid port");
   if(uri.getRawPath()==null||uri.getRawPath().isEmpty()||uri.getRawPath().equals("/"))throw new IllegalArgumentException("Enter the complete OFF command URL");
   return uri.toURL();
 }
 static void off(String address) throws Exception {
   HttpURLConnection c=(HttpURLConnection)validate(address).openConnection(Proxy.NO_PROXY);
   try{c.setInstanceFollowRedirects(false);c.setRequestMethod("GET");c.setUseCaches(false);c.setConnectTimeout(5000);c.setReadTimeout(5000);int status=c.getResponseCode();if(status<200||status>=300)throw new Exception("Plug returned HTTP "+status);}
   finally{c.disconnect();}
 }
}