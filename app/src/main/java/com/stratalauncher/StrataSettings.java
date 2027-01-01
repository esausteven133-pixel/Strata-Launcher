package com.stratalauncher;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.*;

public class StrataSettings extends Activity {
    SharedPreferences prefs;
    LinearLayout column;
    boolean welcome;
    boolean darkMode;
    ScrollView settingsScroll;
    AlertDialog.Builder alert(){return new AlertDialog.Builder(this,darkMode?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert);}
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    String tr(String s){return StrataText.get(this,s);}
    GradientDrawable bg(int color,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;}
    TextView label(String s,int size,int color,boolean bold){
        if(darkMode){
            if(color==0xff24262b)color=0xfff1f2f4;
            else if(color==0xff555b63||color==0xff62666d||color==0xff777b82)color=0xffb8bec7;
            else if(color==0xff555e69)color=0xffc4cbd5;
        }
        TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);
        if(bold)v.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));return v;
    }
    @Override public void onCreate(Bundle b){
        super.onCreate(b);prefs=getSharedPreferences("style",0);
        welcome=getIntent().getBooleanExtra("welcome",false);render();
    }
    void render(){
        darkMode=prefs.getBoolean("settingsDarkMode",false);
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(darkMode?0xff17191d:0xfff5f5f7);setContentView(root);
        getWindow().setStatusBarColor(darkMode?0xff202329:0xff30343b);
        getWindow().setNavigationBarColor(darkMode?0xff17191d:0xfff5f5f7);
        getWindow().getDecorView().setSystemUiVisibility(darkMode?0:View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16),dp(14),dp(16),dp(14));header.setBackgroundColor(darkMode?0xff25282e:0xff30343b);root.addView(header);
        TextView back=label(welcome?"◈":"‹",30,Color.WHITE,true);back.setGravity(Gravity.CENTER);
        header.addView(back,dp(44),dp(44));if(!welcome){back.setContentDescription(tr("Volver"));back.setOnClickListener(v->finish());}
        TextView title=label(tr(welcome?"Bienvenido a Strata Launcher":"Ajustes de Strata Launcher"),21,Color.WHITE,true);
        title.setPadding(dp(10),0,0,0);header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        ScrollView scroll=new ScrollView(this);settingsScroll=scroll;root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        column=new LinearLayout(this);column.setOrientation(1);column.setPadding(dp(18),dp(18),dp(18),dp(18));scroll.addView(column);
        if(welcome){
            TextView intro=label(tr("Tu pantalla de inicio, a tu manera."),25,0xff24262b,true);column.addView(intro);
            TextView hint=label(tr("Puedes volver a los ajustes manteniendo pulsada la pantalla de inicio durante 3 segundos."),16,0xff555b63,false);
            hint.setPadding(0,dp(14),0,dp(22));column.addView(hint);
        }
        section("Personalización");
        row("◉","Apps de la pantalla principal","Elige los seis accesos de la pantalla principal",()->dockSettings());
        row("▧","Fondo de pantalla","Elegir foto de fondo o restaurar la montaña",()->homeAction("wall"));
        row("◐","Blanco y negro del fondo","Activar o desactivar el efecto",()->{
            prefs.edit().putBoolean("monochromeWallpaper",!prefs.getBoolean("monochromeWallpaper",true)).apply();render();
        });
        section("Preferencias");
        darkModeRow();
        row("◎","Idioma",StrataText.languageName(this),()->languageSettings());
        row("☼","Clima y ubicación","Configurar el clima de WELCOME",()->homeAction("weather"));
        row("♫","Acceso a música","Permitir información de reproducción",()->homeAction("music"));
        row("⌂","Launcher predeterminado","Seleccionar la aplicación de inicio",()->homeAction("default"));
        TextView credit=label("©SoyRovit 2026",14,0xff62666d,false);credit.setGravity(Gravity.CENTER);credit.setPadding(0,dp(25),0,dp(8));column.addView(credit);
        {
            Button accept=new Button(this);accept.setText(tr("Aceptar"));accept.setAllCaps(false);accept.setTextColor(Color.WHITE);
            accept.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff30343b));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(52));lp.setMargins(dp(18),dp(6),dp(18),dp(12));root.addView(accept,lp);
            accept.setOnClickListener(v->{prefs.edit().putBoolean("welcomeAccepted",true).apply();finish();});
        }
    }
    void section(String s){TextView v=label(tr(s),14,0xff555b63,true);v.setPadding(dp(4),dp(12),0,dp(8));column.addView(v);}
    void row(String icon,String name,String detail,Runnable action){
        LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);r.setPadding(dp(12),dp(12),dp(12),dp(12));
        r.setBackground(bg(darkMode?0xff25282e:Color.WHITE,14));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(7);column.addView(r,lp);
        TextView symbol=label(icon,23,0xff555e69,true);symbol.setGravity(Gravity.CENTER);r.addView(symbol,dp(42),dp(44));
        LinearLayout texts=new LinearLayout(this);texts.setOrientation(1);texts.setPadding(dp(10),0,0,0);r.addView(texts,new LinearLayout.LayoutParams(0,-2,1));
        texts.addView(label(tr(name),17,0xff24262b,true));texts.addView(label(tr(detail),13,0xff555b63,false));
        r.addView(label("›",22,0xff777b82,false));r.setOnClickListener(v->action.run());
    }
    void darkModeRow(){
        row("◐","Modo oscuro","Cambiar la apariencia de los ajustes",()->{});
        LinearLayout r=(LinearLayout)column.getChildAt(column.getChildCount()-1);
        r.removeViewAt(r.getChildCount()-1);
        Switch toggle=new Switch(this);toggle.setChecked(darkMode);
        toggle.setContentDescription(tr("Modo oscuro"));r.addView(toggle);
        r.setOnClickListener(v->toggle.toggle());
        toggle.setOnCheckedChangeListener((v,checked)->{
            int y=settingsScroll.getScrollY();
            prefs.edit().putBoolean("settingsDarkMode",checked).apply();
            render();settingsScroll.post(()->settingsScroll.scrollTo(0,y));
        });
    }
    void homeAction(String action){
        if(action.equals("music")){try{startActivity(new Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));}catch(Exception ignored){}return;}
        if(action.equals("default")){try{startActivity(new Intent(android.provider.Settings.ACTION_HOME_SETTINGS));}catch(Exception ignored){}return;}
        if(action.equals("wall")){
            alert().setTitle(tr("Fondo de pantalla"))
                .setItems(new String[]{"Elegir foto de fondo","Restaurar montaña"},(d,i)->{
                    if(i==0)try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT)
                        .addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),10);}catch(Exception ignored){}
                    else {new java.io.File(getFilesDir(),"wall.jpg").delete();setResult(RESULT_OK);}
                }).show();return;
        }
        if(action.equals("weather")){
            alert().setTitle(tr("Clima y ubicación"))
                .setMessage(tr("Para mostrar el clima se envía tu ubicación aproximada a Open-Meteo. Android puede usar su servicio de geocodificación para obtener la ciudad."))
                .setPositiveButton(tr("Aceptar"),(d,w)->{
                    prefs.edit().putBoolean("weatherEnabled",true).apply();
                    if(checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED)
                        requestPermissions(new String[]{android.Manifest.permission.ACCESS_COARSE_LOCATION,android.Manifest.permission.ACCESS_FINE_LOCATION},41);
                }).setNegativeButton(tr("Desactivar"),(d,w)->prefs.edit().putBoolean("weatherEnabled",false).apply())
                .setNeutralButton(tr("Volver"),null).show();
        }
    }
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){
        super.onRequestPermissionsResult(r,p,g);
        if(r==41&&checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED)
            prefs.edit().putBoolean("weatherEnabled",false).apply();
    }
    @Override protected void onActivityResult(int r,int result,Intent data){
        super.onActivityResult(r,result,data);
        if(r!=10||result!=RESULT_OK||data==null||data.getData()==null)return;
        try{
            android.graphics.BitmapFactory.Options o=new android.graphics.BitmapFactory.Options();
            o.inJustDecodeBounds=true;
            try(java.io.InputStream in=getContentResolver().openInputStream(data.getData())){
                android.graphics.BitmapFactory.decodeStream(in,null,o);
            }
            o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>2200)o.inSampleSize*=2;
            o.inJustDecodeBounds=false;
            android.graphics.Bitmap bmp;
            try(java.io.InputStream in=getContentResolver().openInputStream(data.getData())){
                bmp=android.graphics.BitmapFactory.decodeStream(in,null,o);
            }
            if(bmp!=null)try(java.io.FileOutputStream out=openFileOutput("wall.jpg",MODE_PRIVATE)){
                bmp.compress(android.graphics.Bitmap.CompressFormat.JPEG,94,out);
            }
            setResult(RESULT_OK);
        }catch(Exception ignored){Toast.makeText(this,tr("Fondo de pantalla"),Toast.LENGTH_SHORT).show();}
    }
    void dockSettings(){
        String[] names={"YouTube","Netflix","Play Store","Chrome","Apple Music","Ajustes"};
        for(int i=0;i<6;i++){
            String saved=prefs.getString("dockApp"+i,"");
            ComponentName component=ComponentName.unflattenFromString(saved);
            if(component!=null)try{
                ActivityInfo info=getPackageManager().getActivityInfo(component,0);
                names[i]=(i+1)+" · "+info.loadLabel(getPackageManager());
            }catch(PackageManager.NameNotFoundException ignored){}
            else names[i]=(i+1)+" · "+names[i];
        }
        alert().setTitle(tr("Apps de la pantalla principal"))
            .setItems(names,(d,i)->chooseApp(i)).setNegativeButton(tr("Restaurar"),(d,w)->{
                SharedPreferences.Editor e=prefs.edit();for(int i=0;i<6;i++)e.remove("dockApp"+i);e.apply();
            }).show();
    }
    void chooseApp(int slot){
        PackageManager pm=getPackageManager();
        List<ResolveInfo> list=pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0);
        list.removeIf(r->r.activityInfo.packageName.equals(getPackageName()));
        list.sort((a,b)->a.loadLabel(pm).toString().compareToIgnoreCase(b.loadLabel(pm).toString()));
        String[] names=new String[list.size()];for(int i=0;i<names.length;i++)names[i]=list.get(i).loadLabel(pm).toString();
        alert().setTitle(tr("Elegir aplicación")+" "+(slot+1)).setItems(names,(d,i)->{
            ActivityInfo a=list.get(i).activityInfo;
            prefs.edit().putString("dockApp"+slot,new ComponentName(a.packageName,a.name).flattenToString()).apply();
        }).show();
    }
    void languageSettings(){
        String[] codes=StrataText.codes();String[] names=new String[codes.length+1];names[0]=tr("Idioma del sistema");
        for(int i=0;i<codes.length;i++){Locale l=Locale.forLanguageTag(codes[i]);names[i+1]=l.getDisplayName(l);}
        alert().setTitle(tr("Idioma")).setItems(names,(d,i)->{
            prefs.edit().putString("strataLanguage",i==0?"":codes[i-1]).apply();render();
        }).show();
    }
}
