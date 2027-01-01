package com.stratalauncher;



import android.service.notification.NotificationListenerService;

import android.media.session.*;

import android.media.MediaMetadata;

import android.graphics.Bitmap;

import android.app.PendingIntent;

import android.content.*;

import android.os.*;

import java.util.*;



public class MusicAccess extends NotificationListenerService {

    static String title="", artist="", app="";

    static MediaController current;

    static Runnable observer;

    static boolean connected=false;

    static Bitmap artwork;

    static String artKey="";

    static long duration=0,position=0,positionAt=0;

    static float speed=0;

    static boolean seekable=false;

    static long pendingSeek=-1, pendingUntil=0;

    static MediaSession.Token pendingToken;

    static long elapsed(){

        if(duration<=0)return 0;

        long value=position+(long)(Math.max(0,SystemClock.elapsedRealtime()-positionAt)*speed);

        return Math.max(0,Math.min(duration,value));

    }

    static final Handler seekHandler=new Handler(Looper.getMainLooper());

    static int seekGeneration;

    static Context application;

    static MusicAccess service;

    static void seek(long target){

        MediaController mc=current;if(mc==null||!seekable||duration<=0)return;

        long value=Math.max(0,Math.min(duration,target));

        int generation=++seekGeneration;

        MediaSession.Token token=mc.getSessionToken();

        String track=title;

        try{

            mc.getTransportControls().seekTo(value);

            long now=SystemClock.elapsedRealtime();

            pendingSeek=value;pendingUntil=now+1800;pendingToken=token;

            position=value;positionAt=now;

            if(observer!=null)observer.run();

            verifySeek(mc,token,track,value,now,generation,false);

        }catch(RuntimeException e){seekFailed();}

    }

    static void verifySeek(MediaController mc,MediaSession.Token token,String track,long value,

                           long sent,int generation,boolean retried){

        seekHandler.postDelayed(()->{

            if(generation!=seekGeneration||current==null||!token.equals(current.getSessionToken())||!track.equals(title))return;

            try{

                PlaybackState state=mc.getPlaybackState();

                if(state==null||state.getPosition()<0){seekFailed();return;}

                long now=SystemClock.elapsedRealtime();

                float rate=state.getState()==PlaybackState.STATE_PLAYING?state.getPlaybackSpeed():0;

                long actual=state.getPosition();

                if(state.getLastPositionUpdateTime()>0)

                    actual+=(long)(Math.max(0,now-state.getLastPositionUpdateTime())*rate);

                long expected=value+(long)(Math.max(0,now-sent)*rate);

                if(Math.abs(actual-expected)<2200){

                    pendingSeek=-1;pendingToken=null;return;

                }

                if(state.getState()==PlaybackState.STATE_BUFFERING||state.getState()==PlaybackState.STATE_CONNECTING){

                    if(!retried){verifySeek(mc,token,track,value,sent,generation,true);return;}

                    seekFailed();return;

                }

                if(!retried && (state.getActions() & PlaybackState.ACTION_SEEK_TO)!=0){

                    long retryValue=Math.min(duration,Math.max(0,expected));

                    mc.getTransportControls().seekTo(retryValue);

                    verifySeek(mc,token,track,retryValue,now,generation,true);

                }else seekFailed();

            }catch(RuntimeException e){seekFailed();}

        },1800);

    }

    static void seekFailed(){

        pendingSeek=-1;pendingToken=null;

        if(service!=null)service.publish();

        if(application!=null)android.widget.Toast.makeText(application,

            "El reproductor no confirm\u00f3 el cambio de tiempo",android.widget.Toast.LENGTH_SHORT).show();

        if(observer!=null)observer.run();

    }

    static void resetMedia(){

        seekGeneration++;artwork=null;artKey="";duration=0;position=0;positionAt=0;speed=0;seekable=false;pendingSeek=-1;pendingToken=null;

    }

    MediaSessionManager manager;

    ComponentName component;

    final Map<MediaSession.Token,MediaController> registered=new HashMap<>();

    final Handler main=new Handler(Looper.getMainLooper());

    final MediaController.Callback callback=new MediaController.Callback(){

        @Override public void onMetadataChanged(MediaMetadata m){publish();}

        @Override public void onPlaybackStateChanged(PlaybackState s){choose();}

        @Override public void onSessionDestroyed(){refresh();}

    };

    final MediaSessionManager.OnActiveSessionsChangedListener sessions=list->select(list);

    @Override public void onListenerConnected(){

        super.onListenerConnected();connected=true;application=getApplicationContext();service=this;

        component=new ComponentName(this,MusicAccess.class);

        manager=(MediaSessionManager)getSystemService(MEDIA_SESSION_SERVICE);

        try{manager.addOnActiveSessionsChangedListener(sessions,component,main);refresh();}

        catch(RuntimeException e){clear();}

    }

    void refresh(){

        if(manager==null||!connected)return;

        try{select(manager.getActiveSessions(component));}catch(RuntimeException e){clear();}

    }

    void choose(){refresh();}

    void select(List<MediaController> list){

        Set<MediaSession.Token> seen=new HashSet<>();

        if(list!=null)for(MediaController mc:list){

            MediaSession.Token token=mc.getSessionToken();seen.add(token);

            if(!registered.containsKey(token)){registered.put(token,mc);mc.registerCallback(callback,main);}

        }

        for(MediaSession.Token token:new ArrayList<>(registered.keySet()))if(!seen.contains(token)){

            registered.remove(token).unregisterCallback(callback);

        }

        // Android returns active sessions in priority order. Prefer the first

        // playing session even when another session exposes more metadata.

        MediaController best=null;

        if(list!=null)for(MediaController mc:list){

            PlaybackState s=mc.getPlaybackState();

            if(s!=null&&s.getState()==PlaybackState.STATE_PLAYING){best=mc;break;}

        }

        if(best==null&&current!=null&&list!=null){

            for(MediaController mc:list){

                if(!mc.getSessionToken().equals(current.getSessionToken()))continue;

                PlaybackState s=mc.getPlaybackState();

                if(s!=null&&(s.getState()==PlaybackState.STATE_BUFFERING||s.getState()==PlaybackState.STATE_CONNECTING)){best=mc;break;}

            }

        }

        if(best==null){current=null;title="";artist="";app="";resetMedia();if(observer!=null)observer.run();return;}

        current=best;

        publish();

    }

    static long readDuration(MediaMetadata m){

        if(m==null)return 0;

        long d=m.getLong(MediaMetadata.METADATA_KEY_DURATION);

        if(d>0)return d;

        try{

            android.media.MediaDescription desc=m.getDescription();

            Bundle extras=desc==null?null:desc.getExtras();

            if(extras!=null){

                d=extras.getLong(MediaMetadata.METADATA_KEY_DURATION,0);

                if(d<=0)d=extras.getLong("duration",0);

            }

        }catch(RuntimeException ignored){}

        return Math.max(0,d);

    }

    void publish(){

        if(current==null)return;

        MediaMetadata m=current.getMetadata();

        String t=m==null?"":m.getString(MediaMetadata.METADATA_KEY_TITLE);

        String a=m==null?"":m.getString(MediaMetadata.METADATA_KEY_ARTIST);

        title=t==null||t.isEmpty()?"Reproduciendo":t;

        artist=a==null?"":a;

        duration=readDuration(m);

        String key=current.getPackageName()+"|"+title+"|"+(m==null?"":m.getString(MediaMetadata.METADATA_KEY_ALBUM));

        if(!key.equals(artKey)){

            artKey=key;artwork=null;

            if(m!=null)try{

                Bitmap art=m.getBitmap(MediaMetadata.METADATA_KEY_ART);

                if(art==null)art=m.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);

                if(art==null)art=m.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);

                if(art!=null&&art.getWidth()>0&&art.getHeight()>0){

                    float scale=Math.min(1f,160f/Math.max(art.getWidth(),art.getHeight()));

                    Bitmap scaled=Bitmap.createScaledBitmap(art,Math.max(1,Math.round(art.getWidth()*scale)),Math.max(1,Math.round(art.getHeight()*scale)),true);

                    artwork=scaled.copy(Bitmap.Config.ARGB_8888,false);

                }

            }catch(RuntimeException ignored){}

        }

        PlaybackState state=current.getPlaybackState();

        if(state!=null){

            position=Math.max(0,state.getPosition());

            positionAt=state.getLastPositionUpdateTime()>0?state.getLastPositionUpdateTime():SystemClock.elapsedRealtime();

            speed=state.getState()==PlaybackState.STATE_PLAYING?state.getPlaybackSpeed():0;

            // Streaming clients may initially report an unknown position or omit the action flag.

            seekable=duration>0;

            long now=SystemClock.elapsedRealtime();

            if(pendingSeek>=0){

                boolean same=pendingToken!=null&&pendingToken.equals(current.getSessionToken());

                long predicted=pendingSeek+(long)(Math.max(0,now-(pendingUntil-1800))*speed);

                long actual=position+(long)(Math.max(0,now-positionAt)*speed);

                if(same&&now<pendingUntil&&Math.abs(actual-predicted)>1200){

                    position=pendingSeek;positionAt=pendingUntil-1800;

                }else{pendingSeek=-1;pendingToken=null;}

            }

        }else{position=0;positionAt=SystemClock.elapsedRealtime();speed=0;seekable=false;pendingSeek=-1;pendingToken=null;}

        app=current.getPackageName();

        try{app=getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(app,0)).toString();}catch(Exception ignored){}

        if(observer!=null)observer.run();

    }

    void clear(){

        for(MediaController mc:registered.values())mc.unregisterCallback(callback);

        registered.clear();

        current=null;title="";artist="";app="";resetMedia();

        if(observer!=null)observer.run();

    }

    @Override public void onListenerDisconnected(){connected=false;clear();super.onListenerDisconnected();}

    @Override public void onDestroy(){

        connected=false;service=null;

        if(manager!=null)try{manager.removeOnActiveSessionsChangedListener(sessions);}catch(RuntimeException ignored){}

        clear();super.onDestroy();

    }

    static boolean open(Context c){

        MediaController mc=current;if(mc==null)return false;

        try{

            PendingIntent intent=mc.getSessionActivity();

            if(intent!=null){intent.send();return true;}

        }catch(Exception ignored){}

        try{

            Intent i=c.getPackageManager().getLaunchIntentForPackage(mc.getPackageName());

            if(i!=null){i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);c.startActivity(i);return true;}

        }catch(Exception ignored){}

        return false;

    }

}

