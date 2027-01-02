package com.stratalauncher;



import android.app.*;

import android.os.*;

import android.content.*;

import android.content.pm.*;

import android.graphics.*;

import android.graphics.drawable.Drawable;

import android.media.*;

import android.net.Uri;

import android.view.*;

import android.widget.*;

import android.text.*;

import java.io.*;

import java.util.*;

import java.text.SimpleDateFormat;



public class Home extends Activity {

    Scene scene;

    SharedPreferences prefs;

    Bitmap photo, mountain;

    static final ColorMatrixColorFilter grayWallpaper=makeGray();

    static ColorMatrixColorFilter makeGray(){ColorMatrix m=new ColorMatrix();m.setSaturation(0);return new ColorMatrixColorFilter(m);}

    boolean dockHidden, monochromeWallpaper;

    int battery=0, state=0, top=0, tab=0;

    boolean drawer=false;

    ArrayList<Entry> apps=new ArrayList<>();

    HashMap<ComponentName,Bitmap> iconCache=new HashMap<>();

    boolean loadingApps;

    Weather weather;

    String dateDay="",dateShort="",dateLong="",timeText="";

    long dateMinute=-1;

    int localHour;

    final Typeface medium=Typeface.create("sans-serif-medium",Typeface.BOLD);

    final Typeface regular=Typeface.create("sans-serif",Typeface.NORMAL);

    void updateClock(){

        long minute=System.currentTimeMillis()/60000;

        if(minute==dateMinute)return;

        dateMinute=minute;Date now=new Date();localHour=Calendar.getInstance().get(Calendar.HOUR_OF_DAY);

        dateDay=new SimpleDateFormat("EEEE",StrataText.locale(this)).format(now);

        dateShort=new SimpleDateFormat("EEE",Locale.getDefault()).format(now);

        dateLong=new SimpleDateFormat("d MMM",Locale.getDefault()).format(now);

        timeText=new SimpleDateFormat("HH:mm",Locale.getDefault()).format(now);

    }

    ArrayList<Entry> shown=new ArrayList<>();

    String filter="";

    String[] cats={"Contactos","Social","Juegos","Galería","Apps","Herramientas","Ajustes"};

    int dark=0xff22252a, ink=0xff1f2226, muted=0xff5a5e63, white=0xffffffff, light=0xffd0d3d6;

    Handler handler=new Handler(Looper.getMainLooper());

    Runnable tick=new Runnable(){public void run(){if(scene!=null)scene.invalidate();handler.postDelayed(this,15000);}};

    BroadcastReceiver power=new BroadcastReceiver(){public void onReceive(Context c,Intent i){battery=i.getIntExtra(BatteryManager.EXTRA_LEVEL,0)*100/Math.max(1,i.getIntExtra(BatteryManager.EXTRA_SCALE,100));if(scene!=null)scene.invalidate();}};

    static class Entry { ComponentName component; String label,pkg; int category; Bitmap icon; }

    @Override public void onCreate(Bundle b){

        super.onCreate(b); prefs=getSharedPreferences("style",MODE_PRIVATE);

        weather=new Weather(this,()->{if(scene!=null)scene.invalidate();});

        if(Build.VERSION.SDK_INT>=28){

            WindowManager.LayoutParams lp=getWindow().getAttributes();

            lp.layoutInDisplayCutoutMode=Build.VERSION.SDK_INT>=30

                ?WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS

                :WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;

            getWindow().setAttributes(lp);

        }

        if(Build.VERSION.SDK_INT>=29)getWindow().setStatusBarContrastEnforced(false);

        WindowManager.LayoutParams performance=getWindow().getAttributes();

        performance.preferredRefreshRate=60f;getWindow().setAttributes(performance);

        getWindow().setStatusBarColor(Color.TRANSPARENT);

        getWindow().setNavigationBarColor(Color.TRANSPARENT);

        immersive();

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);

        dockHidden=prefs.getBoolean("dockHidden",false);

        monochromeWallpaper=prefs.getBoolean("monochromeWallpaper",true);

        mountain=BitmapFactory.decodeResource(getResources(),getResources().getIdentifier("strata_mountain","drawable",getPackageName()));
        loadPhoto(); refreshApps(); scene=new Scene();setContentView(scene);

        if(photo==null&&mountain==null)new Thread(()->{

            Bitmap rendered=landscape();handler.post(()->{mountain=rendered;if(scene!=null)scene.invalidate();});

        },"mountain-render").start();

        registerReceiver(power,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));handler.post(tick);
        if(!prefs.getBoolean("welcomeAccepted",false)){
            startActivity(new Intent(this,StrataSettings.class).putExtra("welcome",true));
        }else if(getIntent()!=null&&getIntent().getAction()!=null&&getIntent().getAction().startsWith("strata.")){
            handler.post(()->handleSettingsAction(getIntent()));
        }

    }

    void immersive(){getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_STABLE);}

    @Override public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f)immersive();}

    @Override protected void onResume(){super.onResume();loadPhoto();monochromeWallpaper=prefs.getBoolean("monochromeWallpaper",true);dateMinute=-1;if(weather!=null)weather.start();MusicAccess.observer=()->{if(scene!=null)scene.invalidate();};if(scene!=null){refreshApps();scene.invalidate();}}

    @Override protected void onPause(){if(weather!=null)weather.stop();MusicAccess.observer=null;if(scene!=null){scene.cancelHold();scene.finishMotion();}super.onPause();}

    @Override protected void onDestroy(){handler.removeCallbacks(tick);unregisterReceiver(power);super.onDestroy();}

    void returnToHome(){

        if(!drawer)return;

        Bitmap frame=scene==null?null:scene.capture();

        drawer=false;filter="";all=false;

        if(scene!=null){scene.scroll=0;scene.animateFrom(frame,4,tab,0);scene.invalidate();}

    }

    @Override public void onBackPressed(){

        // Home is the root. Consume Back without finishing the HOME activity.

        if(drawer)returnToHome();

    }

    @Override protected void onNewIntent(Intent i){

        super.onNewIntent(i);
        if(i!=null&&i.getAction()!=null&&i.getAction().startsWith("strata.")){
            handler.post(()->handleSettingsAction(i));return;
        }

        if(i!=null&&i.hasCategory(Intent.CATEGORY_HOME)){

            drawer=false;all=false;filter="";

            if(scene!=null){scene.finishMotion();scene.invalidate();}

        }

    }

    void refreshApps(){

        if(loadingApps)return;

        loadingApps=true;

        new Thread(()->{

        PackageManager pm=getPackageManager();ArrayList<Entry> loaded=new ArrayList<>();

        try{for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){

            String pkg=r.activityInfo.packageName;if(pkg.equals(getPackageName()))continue;

            Entry e=new Entry();e.pkg=pkg;e.component=new ComponentName(pkg,r.activityInfo.name);e.label=r.loadLabel(pm).toString();

            String s=(pkg+" "+e.label).toLowerCase(Locale.ROOT);

            int cat=4;

            if(s.matches(".*(contact|dialer|phone|mensaje|message|whatsapp|telegram|gmail|outlook|mail).*"))cat=0;

            else if(s.matches(".*(instagram|facebook|tiktok|youtube|netflix|music|spotify|social|video).*"))cat=1;

            else if(r.activityInfo.applicationInfo.category==ApplicationInfo.CATEGORY_GAME)cat=2;

            else if(s.matches(".*(gallery|galeria|galería|photo|camera|fotos|image).*"))cat=3;

            else if(s.matches(".*(settings|ajustes|configuración|systemui).*"))cat=6;

            else if(s.matches(".*(clock|reloj|calendar|calendario|calculator|calculadora|files|files|tool).*"))cat=5;

            e.category=cat;

            e.icon=iconCache.get(e.component);
            if(e.icon==null)try{Drawable d=r.loadIcon(pm);Bitmap raw=Bitmap.createBitmap(64,64,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(raw);d.setBounds(0,0,64,64);d.draw(c);
                int[] px=new int[4096];raw.getPixels(px,0,64,0,0,64,64);
                for(int j=0;j<px.length;j++){int v=px[j];int g=(int)(0.24*Color.red(v)+0.60*Color.green(v)+0.16*Color.blue(v));px[j]=Color.argb(Color.alpha(v),g,g,g);}
                raw.setPixels(px,0,64,0,0,64,64);e.icon=raw;iconCache.put(e.component,raw);
            }catch(Exception ignored){}

            loaded.add(e);

        }}catch(RuntimeException ignored){}

        Collections.sort(loaded,(a,b)->a.label.compareToIgnoreCase(b.label));

        handler.post(()->{apps.clear();apps.addAll(loaded);loadingApps=false;updateShown();if(scene!=null)scene.invalidate();});

        },"app-icons").start();

    }

    void updateShown(){shown.clear();for(Entry e:apps)if(all || (filter.isEmpty()?e.category==tab:e.label.toLowerCase(Locale.ROOT).contains(filter.toLowerCase(Locale.ROOT))))shown.add(e);}

    void launch(Entry e){if(e==null)return;try{startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(e.component).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));drawer=false;}catch(Exception ex){toast("No se pudo abrir la aplicación");}}

    boolean customDock(int i){return prefs.contains("dockApp"+i);}
    Entry dock(int i){
        if(customDock(i)){
            ComponentName c=ComponentName.unflattenFromString(prefs.getString("dockApp"+i,""));
            for(Entry e:apps)if(e.component.equals(c))return e;
            return null;
        }

        if(i==4){for(Entry e:apps)if(e.pkg.equals("com.apple.android.music"))return e;return null;}

        String[][] keys={{"youtube"},{"netflix"},{"com.android.vending","play store","play tienda","tienda"},{"chrome","browser","navegador"},{"music","spotify","música"},{"settings","ajustes","configuración"}};

        for(String k:keys[i])for(Entry e:apps)if((e.pkg+" "+e.label).toLowerCase(Locale.ROOT).contains(k))return e;return null;

    }

    void openAppleMusic(){

        Entry e=dock(4);

        if(e!=null){launch(e);return;}

        try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("market://details?id=com.apple.android.music")));}

        catch(ActivityNotFoundException ex){

            try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://play.google.com/store/apps/details?id=com.apple.android.music")));}

            catch(ActivityNotFoundException ignored){toast("Apple Music no está instalado");}

        }

    }

    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}

    void pickPhoto(){try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),10);}catch(Exception e){toast("No hay selector de fotos");}}

    void musicAccess(){try{startActivity(new Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));}catch(Exception e){toast("Abre el acceso a notificaciones en Ajustes");}}

    long photoModified=-1;
    void loadPhoto(){
        File f=new File(getFilesDir(),"wall.jpg");long modified=f.exists()?f.lastModified():0;
        if(modified==photoModified)return;
        photoModified=modified;photo=f.exists()?BitmapFactory.decodeFile(f.getPath()):null;
    }

    @Override protected void onActivityResult(int req,int res,Intent data){

        super.onActivityResult(req,res,data);if(res!=RESULT_OK||data==null||data.getData()==null)return;Uri u=data.getData();

        try{

            if(req==10){

                BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;

                try(InputStream in=getContentResolver().openInputStream(u)){BitmapFactory.decodeStream(in,null,o);}

                int sample=1;while(Math.max(o.outWidth,o.outHeight)/sample>2200)sample*=2;

                o.inJustDecodeBounds=false;o.inSampleSize=sample;Bitmap bmp;

                try(InputStream in=getContentResolver().openInputStream(u)){bmp=BitmapFactory.decodeStream(in,null,o);}

                if(bmp==null)throw new IOException();

                // Apply JPEG EXIF orientation using the platform decoder on supported versions.

                if(Build.VERSION.SDK_INT>=28){

                    try{android.graphics.ImageDecoder.Source src=android.graphics.ImageDecoder.createSource(getContentResolver(),u);

                        bmp=android.graphics.ImageDecoder.decodeBitmap(src,(decoder,info,source)->{int m=Math.max(info.getSize().getWidth(),info.getSize().getHeight());decoder.setTargetSampleSize(Math.max(1,(m+2199)/2200));decoder.setAllocator(android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE);});

                    }catch(Exception ignored){}

                }

                try(FileOutputStream out=openFileOutput("wall.jpg",MODE_PRIVATE)){bmp.compress(Bitmap.CompressFormat.JPEG,94,out);}

                photo=bmp;toast("Fondo actualizado");

            }

        }catch(Exception e){toast("No se pudo abrir el archivo");}

        if(scene!=null)scene.invalidate();

    }

    String track(){return MusicAccess.title.isEmpty()?"No se esta reproduciendo nada":MusicAccess.title;}

    String artist(){return MusicAccess.artist.isEmpty()?MusicAccess.app:MusicAccess.artist;}

    void openMusic(){

        if(MusicAccess.open(this))return;

        if(!MusicAccess.connected)toast("Activa el acceso a música desde el menú del launcher");

        else toast("No se esta reproduciendo nada");

    }

    void toggleDock(){

        dockHidden=!dockHidden;prefs.edit().putBoolean("dockHidden",dockHidden).apply();

        scene.dockMotion();

    }

    void menu(){
        startActivity(new Intent(this,StrataSettings.class));
    }

    void handleSettingsAction(Intent i){
        if(i==null)return;
        String action=i.getAction();
        if("strata.weather".equals(action))weatherSettings();
        if("strata.wall".equals(action)){
            new AlertDialog.Builder(this).setTitle(StrataText.get(this,"Fondo de pantalla"))
                .setItems(new String[]{"Elegir foto de fondo","Restaurar montana"},(d,w)->{
                    if(w==0)pickPhoto();
                    else {new File(getFilesDir(),"wall.jpg").delete();photo=null;if(scene!=null)scene.invalidate();}
                }).show();
        }
    }

    void weatherSettings(){

        new AlertDialog.Builder(this).setTitle("Clima y ubicaci\u00f3n")

            .setMessage("Para mostrar el clima se env\u00eda tu ubicaci\u00f3n aproximada a Open-Meteo. Android puede usar su servicio de geocodificaci\u00f3n para obtener la ciudad.")

            .setPositiveButton("Activar",(d,w)->{

                prefs.edit().putBoolean("weatherEnabled",true).apply();

                if(checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED)

                    requestPermissions(new String[]{android.Manifest.permission.ACCESS_COARSE_LOCATION,android.Manifest.permission.ACCESS_FINE_LOCATION},41);

                else weather.start();

            }).setNegativeButton("Desactivar",(d,w)->{

                prefs.edit().putBoolean("weatherEnabled",false).apply();weather.stop();scene.invalidate();

            }).setNeutralButton("Cancelar",null).show();

    }

    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){

        super.onRequestPermissionsResult(request,permissions,results);

        if(request==41){

            if(checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED)weather.start();

            else {prefs.edit().putBoolean("weatherEnabled",false).apply();toast("Ubicaci\u00f3n no autorizada");}

            if(scene!=null)scene.invalidate();

        }

    }

    void openClock(){

        try{startActivity(new Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS));}

        catch(RuntimeException e){toast("No se encontro la app de reloj");}

    }

    void allApps(){drawer=true;all=true;filter="";updateShown();scene.scroll=0;scene.invalidate();}

    boolean all=false;

    void search(){

        new AppSearch(this).show();

    }

    void scrollReset(){if(scene!=null)scene.scroll=0;}



    class Scene extends View {

        Canvas c;Paint p=new Paint(3);float sx,sy,downX,downY,oldScroll,scroll=0;boolean moved;

        final android.widget.OverScroller scroller;

        VelocityTracker velocity;

        boolean dragging, horizontal, stoppedFling;

        boolean seeking;

        boolean seekTop;

        float seekPreview;

        final Path artClip=new Path();

        final RectF artRect=new RectF();

        final float[] musicWave={104,91,122,71,122,99,150,62,150,104,173,78,173,111,211,88,318,99};

        final int touchSlop;

        Bitmap previous;

        boolean pressing;

        long started;

        int motion=0, fromTab=0;

        float fromHead=0, progress=1;

        final android.view.animation.Interpolator ease=

            new android.view.animation.PathInterpolator(.22f,1f,.36f,1f);

        Bitmap capture(){

            if(getWidth()==0||getHeight()==0)return null;

            Bitmap b=Bitmap.createBitmap(Math.max(1,getWidth()*2/3),Math.max(1,getHeight()*2/3),Bitmap.Config.ARGB_8888);

            Canvas cc=new Canvas(b);cc.scale(b.getWidth()/(float)getWidth(),b.getHeight()/(float)getHeight());draw(cc);return b;

        }

        void animateFrom(Bitmap b,int kind,int oldTab,float oldHead){

            if(b==null)return;

            if(!android.animation.ValueAnimator.areAnimatorsEnabled()){motion=0;previous=null;invalidate();return;}

            previous=b;motion=kind;fromTab=oldTab;fromHead=oldHead;

            started=android.os.SystemClock.uptimeMillis();invalidate();

        }

        void dockMotion(){

            previous=null;

            if(!android.animation.ValueAnimator.areAnimatorsEnabled()){motion=0;invalidate();return;}

            motion=6;started=android.os.SystemClock.uptimeMillis();invalidate();

        }

        void finishMotion(){stopScroll();motion=0;previous=null;progress=1;invalidate();}

        float easing(float t){return ease.getInterpolation(Math.max(0,Math.min(1,t)));}

        int alpha(float a){return Math.round(255*Math.max(0,Math.min(1,a)));}

        void oldImage(float opacity,float dy,float scale){

            if(previous==null||opacity<=0)return;

            c.save();c.translate(180,400+dy);c.scale(scale,scale);c.translate(-180,-400);

            color(white);p.setAlpha(alpha(opacity));c.drawBitmap(previous,null,new RectF(0,0,360,800),p);c.restore();

        }

        float headFor(int count){return Math.max(38,Math.min(420,708-(80+((count+4)/5)*78)));}

        void layer(float opacity){c.saveLayerAlpha(null,alpha(opacity));}

        void restore(){c.restore();}

        boolean held;

        float holdDownX,holdDownY;

        boolean holdEligible;

        long holdStarted;

        final float holdSlop=12*getResources().getDisplayMetrics().density;

        Runnable hold=()->{if(pressing&&holdEligible&&!moved&&!drawer&&!held){held=true;holdEligible=false;menu();}};

        void cancelHold(){pressing=false;holdEligible=false;removeCallbacks(hold);invalidate();}

        Scene(){

            super(Home.this);scroller=new android.widget.OverScroller(Home.this);

            touchSlop=ViewConfiguration.get(Home.this).getScaledTouchSlop();

            setFocusable(true);setContentDescription("Inicio Strata Launcher");

        }

        float maxScroll(){return Math.max(0,headFor(shown.size())+18+((shown.size()+4)/5)*78-710);}

        void stopScroll(){

            if(!scroller.isFinished())scroller.forceFinished(true);

            if(velocity!=null){velocity.recycle();velocity=null;}

        }

        @Override public void computeScroll(){

            if(scroller.computeScrollOffset()){

                scroll=scroller.getCurrY();

                if(scroller.isFinished())scroll=Math.max(0,Math.min(maxScroll(),scroll));

                postInvalidateOnAnimation();

            }

        }

        void releaseDrawerScroll(){

            float max=maxScroll();

            if(scroll<0||scroll>max){

                if(scroller.springBack(0,Math.round(scroll),0,0,0,Math.round(max)))postInvalidateOnAnimation();

                else {scroll=Math.max(0,Math.min(max,scroll));invalidate();}

            }else if(velocity!=null){

                velocity.computeCurrentVelocity(1000,ViewConfiguration.get(getContext()).getScaledMaximumFlingVelocity());

                float speed=-velocity.getYVelocity()/Math.max(.1f,sy);

                if(Math.abs(speed)>80){

                    scroller.fling(0,Math.round(scroll),0,Math.round(speed),0,0,0,Math.round(max),0,32);

                    postInvalidateOnAnimation();

                }

            }

            if(velocity!=null){velocity.recycle();velocity=null;}

        }

        void color(int col){p.reset();p.setAntiAlias(true);p.setFilterBitmap(true);p.setColor(col);}

        void rect(float x,float y,float r,float b,int col){color(col);c.drawRect(x,y,r,b,p);}

        void round(float x,float y,float r,float b,float rad,int col){color(col);c.drawRoundRect(x,y,r,b,rad,rad,p);}

        void txt(String s,float x,float baseline,float size,int col,boolean bold,Paint.Align align){

            color(col);p.setTypeface(bold?medium:regular);p.setTextSize(size);p.setTextAlign(align);c.drawText(StrataText.get(Home.this,s),x,baseline,p);

        }

        void line(float x,float y,float xx,float yy,float width,int col){color(col);p.setStrokeWidth(width);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x,y,xx,yy,p);}

        void path(float[] a,int col,boolean fill,float width){Path q=new Path();q.moveTo(a[0],a[1]);for(int i=2;i<a.length;i+=2)q.lineTo(a[i],a[i+1]);if(fill)q.close();color(col);if(!fill){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeCap(Paint.Cap.ROUND);}c.drawPath(q,p);}

        void center(String s,float x,float y,float size,int col,boolean bold){txt(s,x,y,size,col,bold,Paint.Align.CENTER);}

        void left(String s,float x,float y,float size,int col,boolean bold){txt(s,x,y,size,col,bold,Paint.Align.LEFT);}

        void right(String s,float x,float y,float size,int col,boolean bold){txt(s,x,y,size,col,bold,Paint.Align.RIGHT);}

        void circle(float x,float y,float r,int col,boolean fill){color(col);if(!fill){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.5f);}c.drawCircle(x,y,r,p);}

        final Typeface clockFace=Typeface.create("sans-serif-condensed",Typeface.NORMAL);

        final Path clockPath=new Path();

        final RectF glyphBounds=new RectF(), clockArea=new RectF(54,51,306,164);

        final Matrix clockMatrix=new Matrix();

        void drawMinimalClock(){

            Calendar now=Calendar.getInstance();

            int hour=now.get(Calendar.HOUR);if(hour==0)hour=12;

            String value=String.format(Locale.ROOT,"%02d:%02d",hour,now.get(Calendar.MINUTE));


            color(white);p.setTypeface(clockFace);p.setTextSize(100);p.setTextAlign(Paint.Align.LEFT);

            clockPath.reset();p.getTextPath(value,0,value.length(),0,0,clockPath);

            clockPath.computeBounds(glyphBounds,true);

            if(glyphBounds.width()>0&&glyphBounds.height()>0){

                float scale=Math.min(clockArea.width()/glyphBounds.width(),clockArea.height()/glyphBounds.height());

                float w=glyphBounds.width()*scale,h=glyphBounds.height()*scale;

                RectF target=new RectF(clockArea.centerX()-w/2,clockArea.centerY()-h/2,

                    clockArea.centerX()+w/2,clockArea.centerY()+h/2);

                clockMatrix.setRectToRect(glyphBounds,target,Matrix.ScaleToFit.CENTER);

                clockPath.transform(clockMatrix);

                p.setShader(new LinearGradient(0,target.top,0,target.bottom,0xff30343b,0xff737880,Shader.TileMode.CLAMP));

                c.drawPath(clockPath,p);p.setShader(null);

            }

            center(now.get(Calendar.AM_PM)==Calendar.AM?"AM":"PM",180,187,10,ink,false);


        }

        boolean playing(){return !MusicAccess.title.isEmpty();}

        float musicFraction(){

            if(seeking)return seekPreview;

            return MusicAccess.duration>0?Math.min(1,MusicAccess.elapsed()/(float)MusicAccess.duration):0;

        }

        String musicTime(long ms){

            long s=Math.max(0,ms/1000);return (s/60)+":"+String.format(Locale.ROOT,"%02d",s%60);

        }

        void artwork(float x,float y,float radius){

            Bitmap art=MusicAccess.artwork;if(art==null)return;

            c.save();artClip.reset();artClip.addCircle(x,y,radius,Path.Direction.CW);c.clipPath(artClip);

            float scale=Math.max(2*radius/art.getWidth(),2*radius/art.getHeight());

            float w=art.getWidth()*scale,h=art.getHeight()*scale;

            artRect.set(x-w/2,y-h/2,x+w/2,y+h/2);color(white);c.drawBitmap(art,null,artRect,p);c.restore();

        }

        void timeline(float x,float y,float right,int track,int active){

            round(x,y-1.5f,right,y+1.5f,2,track);

            float at=x+(right-x)*musicFraction();

            round(x,y-1.5f,Math.max(x+2,at),y+1.5f,2,active);

            if(MusicAccess.seekable)circle(at,y,3.5f,active,true);

        }

        @Override protected void onDraw(Canvas cv){

            c=cv;sx=getWidth()/360f;sy=getHeight()/800f;c.save();c.scale(sx,sy);

            int duration=motion==2?560:motion==1?300:motion==6?280:320;

            progress=motion==0?1:Math.min(1,(android.os.SystemClock.uptimeMillis()-started)/(float)duration);

            if(progress>=1){motion=0;previous=null;}

            float e=easing(progress);

            if(motion==3){

                rect(0,0,360,800,0xff1e2024);oldImage(1-e,0,1-.04f*e);

                layer(e);c.translate(0,48*(1-e));drawDrawer();restore();

            }else if(motion==4){

                drawHome();oldImage(1-e,48*(1-e),1);

            }else if(motion==5){

                drawDrawer();

                float outgoing=Math.max(0,1-progress/.34f);

                if(outgoing>0){c.save();c.clipRect(0,0,360,765);layer(outgoing);oldImage(1,0,1);restore();restore();}

                // Keep the category indicator moving continuously above the old frame.

                rect(0,773,360,789,0xff1e2024);

                rect(0,766,360,777,0xff1e2024);

                float ix=27+51*(fromTab+(tab-fromTab)*e);

                round(ix-9,770,ix+9,773,2,white);

            }else if(!drawer&&(motion==1||motion==2)){

                drawHome();

                if(motion==1){

                    c.save();c.clipRect(18,668,342,738);

                    layer(1-e);c.translate(-16*e,0);oldImage(1,0,1);restore();restore();

                }else{

                    c.save();c.clipRect(0,0,360,208);

                    float out=Math.max(0,1-progress/.36f);

                    layer(out);c.translate(0,-8*(1-out));oldImage(1,0,1);restore();restore();

                }

            }else if(drawer)drawDrawer();else drawHome();

            if(pressing&&!moved){

                if(drawer&&downY>=722){

                    int n=Math.max(0,Math.min(6,Math.round((downX-27)/51)));

                    circle(27+51*n,751,16,0x22ffffff,true);

                }else if(!drawer&&downY>=676&&downY<=730){

                    round(22,676,338,730,27,0x12000000);

                }else if(!drawer&&!dockHidden&&downY>570&&downY<637){

                    int n=Math.max(0,Math.min(5,Math.round((downX-39)/56.4f)));

                    circle(39+56.4f*n,600,19,0x22ffffff,true);

                }

            }

            if(motion!=0)postInvalidateOnAnimation();

            else if(!drawer&&playing()&&(top==1||state==1)&&hasWindowFocus())postInvalidateDelayed(66);

            c.restore();

        }

        void drawHome(){

            if(photo!=null){

                int w=photo.getWidth(),h=photo.getHeight();float scale=Math.max(360f/w,800f/h);

                float ww=w*scale,hh=h*scale;color(white);if(monochromeWallpaper)p.setColorFilter(grayWallpaper);c.drawBitmap(photo,null,new RectF((360-ww)/2,(800-hh)/2,(360+ww)/2,(800+hh)/2),p);

                color(white);p.setShader(new LinearGradient(0,0,0,800,new int[]{0x99ffffff,0x44ffffff,0x00000000,0x99151515,0xbb151515},new float[]{0,.25f,.45f,.72f,1},Shader.TileMode.CLAMP));c.drawRect(0,0,360,800,p);

            }else{

                if(mountain!=null){float scale=Math.max(360f/mountain.getWidth(),800f/mountain.getHeight());float ww=mountain.getWidth()*scale,hh=mountain.getHeight()*scale;color(white);if(monochromeWallpaper)p.setColorFilter(grayWallpaper);c.drawBitmap(mountain,null,new RectF((360-ww)/2,(800-hh)/2,(360+ww)/2,(800+hh)/2),p);}

                else {color(white);p.setShader(new LinearGradient(0,0,0,800,0xffefeef1,0xff252a32,Shader.TileMode.CLAMP));c.drawRect(0,0,360,800,p);}

            }

            updateClock();int hour=localHour;

            boolean topAnim=motion==2;

            if(topAnim){

                float t=easing(Math.max(0,(progress-.20f)/.80f));

                layer(t);c.translate(0,top==0?-8*(1-t):0);

            }

            if(top==0){

                center("WELCOME",180,91,43,ink,true);rect(26,104,32,110,ink);

                left(dateDay,26,144,11,ink,false);

                left(weather==null?"Clima no disponible":weather.condition(),26,159,11,ink,false);

                left(weather==null?"":trim(weather.place(),25),26,174,11,ink,false);

                right(battery+"%",334,168,21,ink,true);

                round(244,176,334,180,2,0xffd5d7da);round(244,176,244+90*battery/100f,180,2,ink);

            }else if(top==2){

                drawMinimalClock();

            }else{

                if(topAnim){

                    float wave=easing(Math.max(0,(progress-.20f)/.68f));

                    c.save();c.clipRect(96,45,96+230*wave,120);

                }

                if(playing()&&MusicAccess.duration>0){

                    path(musicWave,0xffa0a0a0,false,2);

                    float at=104+214*musicFraction();

                    c.save();c.clipRect(100,50,at,115);path(musicWave,ink,false,2);c.restore();

                    float py=91;

                    for(int j=2;j<musicWave.length;j+=2){

                        float x0=musicWave[j-2],x1=musicWave[j],y0=musicWave[j-1],y1=musicWave[j+1];

                        if(x1>x0&&at>=x0&&at<=x1){py=y0+(y1-y0)*(at-x0)/(x1-x0);break;}

                    }

                    circle(at,py,3.5f,ink,true);

                }else path(musicWave,ink,false,2);

                if(topAnim){restore();float t=easing(Math.max(0,(progress-.48f)/.52f));layer(t);c.translate(0,6*(1-t));}

                circle(48,88,21,ink,false);

                if(!MusicAccess.title.isEmpty()){center("♫",48,95,20,ink,true);}else path(new float[]{43,80,43,96,56,88},ink,true,1);

                if(playing()&&MusicAccess.artwork!=null)artwork(48,88,20);

                if(playing()&&MusicAccess.duration>0){

                    left(musicTime(seeking?(long)(seekPreview*MusicAccess.duration):MusicAccess.elapsed()),104,127,9,muted,false);

                    right(musicTime(MusicAccess.duration),318,127,9,muted,false);

                    left(trim(track(),32),26,151,12,ink,true);left(artist(),26,166,10,muted,false);

                }else{

                    left(trim(track(),32),26,135,12,ink,true);left(artist(),26,150,10,muted,false);

                }

                if(topAnim)restore();

            }

            if(topAnim)restore();

            String greet=hour<12?"Buenos":hour<19?"Buenas":"Buenas";

            String period=hour<12?"días":hour<19?"tardes":"noches";

            right(greet,291,479,32,white,true);

            right(timeText,334,479,11,light,false);

            right(dateShort,116,508,10,light,false);

            right(dateLong,116,520,10,light,false);

            right(period,313,516,32,white,true);round(310,536,334,539,2,white);

            float dockAmount=dockHidden?0:1;

            if(motion==6){float t=easing(progress);dockAmount=dockHidden?1-t:t;}

            if(dockAmount>0){

                if(dockAmount<1){layer(dockAmount);c.translate(0,18*(1-dockAmount));}

                for(int i=0;i<6;i++){float x=39+i*56.4f;dockIcon(i,x,600);}

                if(dockAmount<1)restore();

            }

            float lineWidth=54-34*dockAmount;
            int lineColor=mix(0xff73777c,light,dockAmount);
            round(180-lineWidth/2,648,180+lineWidth/2,651,2,lineColor);

            boolean pillAnim=motion==1;

            if(pillAnim){

                c.save();c.clipRect(22,676,338,730);

                float t=easing(Math.max(0,(progress-.16f)/.84f));

                layer(t);c.translate(16*(1-t),0);

            }

            if(state==0){

                round(22,676,338,730,27,white);left("Buscar ahora",44,708,13,dark,true);

                circle(308,703,21,dark,true);line(300,703,316,703,1.8f,white);path(new float[]{310,698,316,703,310,708},white,false,1.8f);

            }else if(state==1){

                round(22,676,338,730,27,white);circle(50,703,21,0xff2a2e33,true);circle(50,703,10,white,false);circle(50,703,3,white,false);

                if(playing()&&MusicAccess.artwork!=null)artwork(50,703,20);

                left(trim(track(),33),80,artist().isEmpty()?708:699,12,dark,true);

                if(!artist().isEmpty())left(trim(artist(),35),80,714,10,muted,false);

                if(playing()&&MusicAccess.duration>0)timeline(80,723,318,0xffcccccc,dark);

            }else{

                round(22,676,338,730,27,0xff34383e);float end=22+316*battery/100f;

                if(battery>0)round(22,676,Math.max(76,end),730,27,white);

                left(battery+"%",43,708,13,dark,true);center("ϟ",310,710,20,light,true);

            }

            if(pillAnim){restore();restore();}


        }

        void dockIcon(int i,float x,float y){
            
            if(customDock(i)){
                Entry e=dock(i);
                if(e!=null&&e.icon!=null){
                    color(white);c.drawBitmap(e.icon,null,new RectF(x-13,y-13,x+13,y+13),p);return;
                }
            }

            switch(i){

                case 0:round(x-14,y-9,x+14,y+9,5,white);path(new float[]{x-3,y-5,x-3,y+5,x+6,y},dark,true,1);break;

                case 1:center("N",x,y+11,29,white,true);break;

                case 2:path(new float[]{x-11,y-13,x+14,y,x-11,y+13},white,true,1);line(x-9,y-10,x+6,y+6,1.3f,dark);line(x-9,y+10,x+6,y-6,1.3f,dark);break;

                case 3:circle(x,y,13,white,true);circle(x,y,5,dark,false);line(x-11,y-7,x+3,y-5,1.4f,dark);line(x+12,y-4,x+4,y+3,1.4f,dark);line(x-6,y+11,x-3,y+4,1.4f,dark);break;

                case 4:path(new float[]{x-13,y+10,x-8,y-2,x-3,y+7,x+2,y-13,x+8,y-8,x+7,y+10,x+11,y-4,x+15,y-2,x+14,y+11},white,true,1);break;

                case 5:center("⚙",x,y+11,30,white,true);break;

            }

        }

        String trim(String s,int n){return s.length()>n?s.substring(0,n-1)+"…":s;}

        void drawDrawer(){

            rect(0,0,360,800,0xff1e2024);

            int rows=(shown.size()+4)/5;float content=80+rows*78;

            float head=Math.max(38,Math.min(420,708-content));float y=head-scroll;

            if(motion==5)y=fromHead+(y-fromHead)*easing(progress);

            left(all?"Todas las apps":!filter.isEmpty()?"Resultados":cats[tab],26,y+25,21,white,true);

            circle(324,y+18,7,white,false);line(329,y+23,335,y+29,1.5f,white);

            c.save();c.clipRect(0,0,360,722);

            for(int i=0;i<shown.size();i++){

                Entry e=shown.get(i);float x=46+(i%5)*67,yy=y+65+(i/5)*78;

                if(yy < -36 || yy > 746)continue;

                boolean stagger=motion==5||motion==3;

                float t=stagger?easing(Math.max(0,(progress-.12f-Math.min(i,8)*.025f)/.62f)):1;

                if(t<=0)continue;

                if(t<1){

                    c.saveLayerAlpha(x-36,yy-20,x+36,yy+36,alpha(t));

                    c.translate(x,yy+12*(1-t));c.scale(.94f+.06f*t,.94f+.06f*t);c.translate(-x,-yy);

                }

                if(e.icon!=null){color(white);c.drawBitmap(e.icon,null,new RectF(x-16,yy-17,x+16,yy+15),p);}

                center(trim(e.label,11),x,yy+31,9,light,false);

                if(t<1)restore();

            }

            if(shown.isEmpty())center("Sin aplicaciones en esta categoría",180,y+75,13,light,false);

            c.restore();

            rect(0,722,360,800,0xff1e2024);

            for(int i=0;i<7;i++){

                float x=27+i*51;float yy=751;

                catIcon(i,x,yy,white);

                if(!all&&filter.isEmpty()&&i==tab)round(x-9,770,x+9,773,2,white);

            }

            round(143,791,217,795,3,light);

        }

        void catIcon(int i,float x,float y,int col){

            switch(i){

                case 0:round(x-10,y-8,x+10,y+6,5,col);round(x-8,y-6,x+8,y+4,3,0xff1e2024);path(new float[]{x-5,y+5,x-7,y+10,x,y+6},col,false,1.5f);break;

                case 1:circle(x,y,9,col,false);circle(x,y,3,col,false);break;

                case 2:round(x-11,y-7,x+11,y+7,6,col);line(x-7,y,x-1,y,1.5f,dark);line(x-4,y-3,x-4,y+3,1.5f,dark);circle(x+5,y,2,dark,true);break;

                case 3:round(x-10,y-9,x+10,y+9,3,col);rect(x-8,y-7,x+8,y+7,0xff1e2024);path(new float[]{x-7,y+5,x-2,y-1,x+1,y+3,x+5,y-3,x+8,y+5},col,true,1);break;

                case 4:rect(x-9,y-8,x-2,y-1,col);rect(x+2,y-8,x+9,y-1,col);rect(x-9,y+2,x-2,y+9,col);rect(x+2,y+2,x+9,y+9,col);break;

                case 5:circle(x,y-4,5,col,false);path(new float[]{x-10,y+9,x-7,y+3,x+7,y+3,x+10,y+9},col,false,1.6f);break;

                case 6:center("⚙",x,y+9,23,col,true);break;

            }

        }

        @Override public boolean onTouchEvent(android.view.MotionEvent e){

            float x=e.getX()/sx,y=e.getY()/sy;

            if(!drawer&&playing()&&MusicAccess.seekable&&MusicAccess.duration>0&&

                e.getAction()==MotionEvent.ACTION_DOWN&&

                ((top==1&&y>=50&&y<=132&&x>=98)||(state==1&&y>=716&&y<=739&&x>=78))){

                seeking=true;seekTop=top==1&&y<=132;

                seekPreview=Math.max(0,Math.min(1,seekTop?(x-104)/214:(x-80)/238));

                cancelHold();invalidate();return true;

            }

            if(seeking){

                seekPreview=Math.max(0,Math.min(1,seekTop?(x-104)/214:(x-80)/238));

                if(e.getAction()==MotionEvent.ACTION_UP){

                    MusicAccess.seek((long)(seekPreview*MusicAccess.duration));seeking=false;

                }else if(e.getAction()==MotionEvent.ACTION_CANCEL)seeking=false;

                invalidate();return true;

            }

            if(e.getAction()==MotionEvent.ACTION_DOWN){

                // Leave the system's top-edge gesture area free for the notification shade.

                if(e.getRawY()<24*getResources().getDisplayMetrics().density)return false;

                stoppedFling=drawer&&!scroller.isFinished();

                stopScroll();dragging=false;horizontal=false;

                if(drawer){velocity=VelocityTracker.obtain();velocity.addMovement(e);}

                downX=x;downY=y;oldScroll=scroll;moved=false;held=false;pressing=true;

                holdDownX=e.getRawX();holdDownY=e.getRawY();holdEligible=!drawer;

                holdStarted=android.os.SystemClock.uptimeMillis();

                removeCallbacks(hold);invalidate();if(holdEligible)postDelayed(hold,3000);return true;

            }

            if(e.getActionMasked()==MotionEvent.ACTION_POINTER_DOWN){holdEligible=false;removeCallbacks(hold);return true;}

            if(e.getAction()==MotionEvent.ACTION_CANCEL){

                if(drawer&&dragging)releaseDrawerScroll();

                stopScroll();cancelHold();return true;

            }

            if(e.getAction()==MotionEvent.ACTION_MOVE){

                if(drawer&&velocity!=null)velocity.addMovement(e);

                if(holdEligible&&Math.hypot(e.getRawX()-holdDownX,e.getRawY()-holdDownY)>holdSlop){

                    holdEligible=false;removeCallbacks(hold);

                }

                float dx=x-downX,dy=y-downY;

                if(Math.abs(dx)>12||Math.abs(dy)>12)moved=true;

                if(drawer&&downY<722&&!dragging&&!horizontal&&

                    Math.hypot(dx*sx,dy*sy)>touchSlop){

                    horizontal=Math.abs(dx)>Math.abs(dy);

                    boolean closingFromSpace=dy>0&&oldScroll<=0&&downY<headFor(shown.size())-15;

                    dragging=!horizontal&&!closingFromSpace;

                    if(dragging){moved=true;holdEligible=false;removeCallbacks(hold);}

                }

                if(drawer&&dragging){

                    float target=oldScroll+downY-y,max=maxScroll();

                    if(target<0)target=Math.max(-36,target*.35f);

                    else if(target>max)target=max+Math.min(36,(target-max)*.35f);

                    scroll=target;postInvalidateOnAnimation();

                }

                return true;}

            if(e.getAction()==MotionEvent.ACTION_UP){

                if(drawer&&velocity!=null)velocity.addMovement(e);

                if(drawer&&dragging){

                    cancelHold();releaseDrawerScroll();dragging=false;return true;

                }

                if(velocity!=null){velocity.recycle();velocity=null;}

                if(stoppedFling&&!moved&&downY<722){cancelHold();return true;}

                boolean completed=holdEligible&&!moved&&!drawer&&android.os.SystemClock.uptimeMillis()-holdStarted>=3000;

                pressing=false;holdEligible=false;removeCallbacks(hold);

                if(held){invalidate();return true;}

                if(completed){held=true;menu();invalidate();return true;}

                boolean wasDrawer=drawer;int oldState=state,oldTop=top,oldTab=tab;

                float oldHead=headFor(shown.size())-scroll;

                boolean possible=wasDrawer ? (moved||y>=722||y< headFor(shown.size())-scroll-15)

                    : (moved||y<205||(y>670&&y<740)||(y>435&&y<550)||y>746);

                Bitmap frame=possible?capture():null;

                if(!moved)playSoundEffect(android.view.SoundEffectConstants.CLICK);

                float dx=x-downX,dy=y-downY;

                if(moved){

                    if(drawer){if(dy>75&&oldScroll==0){drawer=false;filter="";all=false;}else if(Math.abs(dx)>55&&Math.abs(dx)>Math.abs(dy)){tab=(tab+(dx<0?1:6))%7;all=false;filter="";scroll=0;updateShown();}}

                    else if(Math.abs(dx)>40&&Math.abs(dx)>Math.abs(dy)){if(downY>650)state=(state+(dx<0?1:2))%3;else if(downY<220)top=Math.max(0,Math.min(2,top+(dx<0?1:-1)));}

                    else if(dy< -45){drawer=true;all=false;filter="";scroll=0;updateShown();}

                    // Downward gestures near the top are reserved for the system shade.

                }else if(drawer){

                    if(y>=722){int n=Math.max(0,Math.min(6,Math.round((x-27)/51)));tab=n;all=false;filter="";scroll=0;updateShown();}

                    else{int rows=(shown.size()+4)/5;float head=Math.max(38,Math.min(420,708-(80+rows*78)))-scroll;

                        if(y>=head&&y<head+40&&x>278){search();}

                        else if(y>=head+40){int row=(int)((y-head-40)/78);int col=Math.round((x-46)/67);int idx=row*5+col;if(col>=0&&col<5&&idx>=0&&idx<shown.size())launch(shown.get(idx));}

                        else if(y<head-15){drawer=false;filter="";all=false;}

                    }

                }else{

                    if(y<205){
                        // Widget taps cycle through all three pages. The small
                        // clock period and the music play button remain explicit shortcuts.
                        if(top==2&&x>=145&&x<=215&&y>=173&&
                            downX>=145&&downX<=215&&downY>=173)openClock();
                        else if(top==1&&x>=25&&x<=75&&y>=65&&y<=115&&
                            downX>=25&&downX<=75&&downY>=65&&downY<=115)openMusic();
                        else top=WidgetNavigation.next(top);
                    }

                    else if(y>=637&&y<=665){toggleDock();}

                    else if(y>570&&y<637&&!dockHidden){int i=Math.max(0,Math.min(5,Math.round((x-39)/56.4f)));Entry a=dock(i);if(customDock(i)){if(a!=null)launch(a);else toast("Aplicacion no disponible");}else if(i==4)openAppleMusic();else if(i==5&&a==null)startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));else if(a!=null)launch(a);else{drawer=true;all=true;filter="";shown.clear();shown.addAll(apps);scroll=0;}}

                    else if(y>670&&y<740){if(state==0)search();else if(state==1)openMusic();else state=(state+1)%3;}

                    else if((y>435&&y<550)||y>746){drawer=true;all=false;filter="";scroll=0;updateShown();}

                }

                if(wasDrawer!=drawer)animateFrom(frame,drawer?3:4,oldTab,oldHead);

                else if(drawer&&oldTab!=tab)animateFrom(frame,5,oldTab,oldHead);

                else if(!drawer&&oldTop!=top)animateFrom(frame,2,oldTab,oldHead);

                else if(!drawer&&oldState!=state)animateFrom(frame,1,oldTab,oldHead);

                invalidate();return true;

            }return true;

        }

    }

    static int hash(int x,int y){

        int n=x*374761393+y*668265263;n=(n^(n>>>13))*1274126177;return n^(n>>>16);

    }

    static float noise(float x,float y){

        int ix=(int)Math.floor(x),iy=(int)Math.floor(y);float a=x-ix,b=y-iy;

        a=a*a*(3-2*a);b=b*b*(3-2*b);

        float p=(hash(ix,iy)&65535)/65535f,q=(hash(ix+1,iy)&65535)/65535f;

        float r=(hash(ix,iy+1)&65535)/65535f,s=(hash(ix+1,iy+1)&65535)/65535f;

        return (p+(q-p)*a)*(1-b)+(r+(s-r)*a)*b;

    }

    static float fb(float x,float y){

        return .55f*noise(x,y)+.27f*noise(x*2.13f+8,y*2.13f)+.13f*noise(x*4.31f,y*4.31f+9)+.05f*noise(x*9,y*9);

    }

    static int mix(int a,int b,float t){

        t=Math.max(0,Math.min(1,t));return Color.rgb((int)(Color.red(a)*(1-t)+Color.red(b)*t),(int)(Color.green(a)*(1-t)+Color.green(b)*t),(int)(Color.blue(a)*(1-t)+Color.blue(b)*t));

    }

    Bitmap landscape(){

        int w=480,h=1067;int[] pixels=new int[w*h];

        float[] ridge=new float[w],far=new float[w],near=new float[w];

        for(int x=0;x<w;x++){

            float u=x/(float)w;

            float peak=Math.max(0,1-Math.abs(u-.53f)/.48f);

            float peak2=Math.max(0,1-Math.abs(u-.25f)/.28f);

            ridge[x]=.493f-.105f*peak-.035f*peak2+(fb(u*23,2)-.5f)*.027f;

            far[x]=.505f-.047f*Math.max(0,1-Math.abs(u-.79f)/.31f)+(fb(u*16,7)-.5f)*.025f;

            near[x]=.558f+(fb(u*7,11)-.5f)*.047f;

        }

        for(int y=0;y<h;y++){

            float v=y/(float)h;

            for(int x=0;x<w;x++){

                float u=x/(float)w;

                int col=mix(0xfff1eff2,0xffe7e4e9,Math.min(1,v*2));

                if(v>far[x]){

                    float f=fb(u*42,v*65);

                    col=mix(0xff737985,0xffa4a4ab,f*.75f);

                }

                if(v>ridge[x]){

                    float depth=v-ridge[x];

                    float rock=fb(u*75+v*25,v*35);

                    float slope=fb(u*26-v*13,v*17);

                    col=mix(0xff242a34,0xff62606a,rock*.64f+slope*.24f);

                    if(u<.53f&&depth<.025f){float sun=(1-depth/.025f)*Math.max(0,1-Math.abs(u-.46f)*3);

                        col=mix(col,0xffcb9b8a,sun*(.35f+rock*.65f));}

                }

                // A soft bank of mist separates the rock from the foreground.

                if(v>.454f&&v<.585f){

                    float cloud=fb(u*8+3,v*32);

                    float mid=.513f+(cloud-.5f)*.037f;

                    float strength=Math.max(0,1-Math.abs(v-mid)/.055f);

                    strength=(float)Math.pow(strength,.72)*.92f;

                    col=mix(col,mix(0xffb8beca,0xffe5e4e9,cloud),strength);

                }

                if(v>near[x]){

                    float t=Math.min(1,(v-near[x])*28);

                    col=mix(col,mix(0xff303641,0xff252a32,Math.min(1,(v-.55f)*2)),t);

                }

                if(v>.61f)col=mix(col,0xff24282f,Math.min(.36f,(v-.61f)*.7f));

                pixels[y*w+x]=col;

            }

        }

        return Bitmap.createBitmap(pixels,w,h,Bitmap.Config.ARGB_8888);

    }

}



