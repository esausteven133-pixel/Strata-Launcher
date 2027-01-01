package com.stratalauncher;

import android.content.*;
import android.content.pm.PackageManager;
import android.location.*;
import android.os.*;
import java.net.*;
import java.io.*;
import java.util.*;
import org.json.JSONObject;

final class Weather implements LocationListener {
    final Context context;
    final SharedPreferences prefs;
    final LocationManager locations;
    final Handler main=new Handler(Looper.getMainLooper());
    final Runnable changed;
    boolean active, fetching;
    long lastRequest;
    Weather(Context c,Runnable changed){
        context=c.getApplicationContext();this.changed=changed;
        prefs=context.getSharedPreferences("style",0);
        locations=(LocationManager)context.getSystemService(Context.LOCATION_SERVICE);
    }
    boolean enabled(){return prefs.getBoolean("weatherEnabled",false);}
    void start(){
        stop();active=true;
        if(!enabled()||context.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED)return;
        refresh.run();
    }
    final Runnable refresh=new Runnable(){public void run(){
        if(!active||!enabled())return;
        if(System.currentTimeMillis()-prefs.getLong("weatherTime",0)>15*60*1000L){
            try{
                Location best=null;
                for(String provider:locations.getProviders(true)){
                    if(!provider.equals(LocationManager.NETWORK_PROVIDER)&&!provider.equals(LocationManager.GPS_PROVIDER))continue;
                    try{
                        Location last=locations.getLastKnownLocation(provider);
                        if(last!=null&&(best==null||last.getTime()>best.getTime()))best=last;
                        locations.requestLocationUpdates(provider,60000,100,Weather.this,Looper.getMainLooper());
                    }catch(SecurityException|IllegalArgumentException ignored){}
                }
                if(best!=null&&System.currentTimeMillis()-best.getTime()<60*60*1000L)onLocationChanged(best);
            }catch(SecurityException ignored){}
        }
        main.postDelayed(this,15*60*1000L);
    }};
    void stop(){
        active=false;main.removeCallbacks(refresh);
        try{locations.removeUpdates(this);}catch(SecurityException|IllegalArgumentException ignored){}
    }
    @Override public void onLocationChanged(Location l){
        if(!active||!enabled()||fetching||System.currentTimeMillis()-lastRequest<60000)return;
        if(System.currentTimeMillis()-prefs.getLong("weatherTime",0)<15*60*1000L)return;
        // Coarsen coordinates before sending them to the weather provider.
        double lat=Math.round(l.getLatitude()*100)/100.0, lon=Math.round(l.getLongitude()*100)/100.0;
        fetching=true;lastRequest=System.currentTimeMillis();
        new Thread(()->{
            try{
                URL url=new URL(String.format(Locale.US,"https://api.open-meteo.com/v1/forecast?latitude=%.2f&longitude=%.2f&current=temperature_2m,weather_code,is_day",lat,lon));
                HttpURLConnection conn=(HttpURLConnection)url.openConnection();
                conn.setConnectTimeout(10000);conn.setReadTimeout(10000);
                StringBuilder body=new StringBuilder();
                try(BufferedReader reader=new BufferedReader(new InputStreamReader(conn.getInputStream(),"UTF-8"))){
                    String line;while((line=reader.readLine())!=null)body.append(line);
                }finally{conn.disconnect();}
                JSONObject current=new JSONObject(body.toString()).getJSONObject("current");
                double temp=current.getDouble("temperature_2m");int code=current.getInt("weather_code"),day=current.getInt("is_day");
                String city="";
                try{
                    if(Geocoder.isPresent()){
                        List<Address> list=new Geocoder(context,new Locale("es","MX")).getFromLocation(lat,lon,1);
                        if(list!=null&&!list.isEmpty()){
                            Address a=list.get(0);city=a.getLocality();
                            if(city==null)city=a.getSubAdminArea();
                            if(city==null)city=a.getAdminArea();
                        }
                    }
                }catch(Exception ignored){}
                String condition=description(code,day==1)+" · "+Math.round(temp)+" °C";
                String place=city==null||city.isEmpty()?"Ubicación no disponible":city;
                main.post(()->{
                    fetching=false;
                    if(enabled()){
                        prefs.edit().putString("weatherCondition",condition).putString("weatherPlace",place)
                            .putLong("weatherTime",System.currentTimeMillis()).apply();
                        changed.run();
                    }
                });
            }catch(Exception e){main.post(()->{fetching=false;changed.run();});}
        },"weather").start();
    }
    String condition(){
        if(!enabled())return "Clima sin activar";
        if(System.currentTimeMillis()-prefs.getLong("weatherTime",0)>2*60*60*1000L)return "Clima no disponible";
        return prefs.getString("weatherCondition","Clima no disponible");
    }
    String place(){
        if(!enabled())return "Activa clima en el menú";
        if(System.currentTimeMillis()-prefs.getLong("weatherTime",0)>2*60*60*1000L)return "Ubicación pendiente";
        return prefs.getString("weatherPlace","Ubicación no disponible");
    }
    static String description(int code,boolean day){
        if(code==0)return day?"Soleado":"Despejado";
        if(code<=2)return "Parcialmente nublado";
        if(code==3)return "Nublado";
        if(code==45||code==48)return "Niebla";
        if(code>=95)return "Tormenta";
        if(code>=71&&code<=77||code==85||code==86)return "Nevando";
        if(code>=51&&code<=57)return "Llovizna";
        if(code>=61&&code<=67||code>=80&&code<=82)return "Lluvioso";
        return "Clima variable";
    }
    @Override public void onProviderEnabled(String p){}
    @Override public void onProviderDisabled(String p){}
    @Override public void onStatusChanged(String p,int s,Bundle b){}
}
