package com.stratalauncher;

import android.app.Dialog;
import android.graphics.*;
import android.graphics.drawable.*;
import android.content.Context;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.util.*;
import java.text.Normalizer;

public class AppSearch extends Dialog {
    final Home home;
    final ArrayList<Home.Entry> results=new ArrayList<>();
    final HashMap<android.content.ComponentName,Drawable> icons=new HashMap<>();
    final ColorMatrixColorFilter monochrome=grayscale();
    static ColorMatrixColorFilter grayscale(){
        ColorMatrix m=new ColorMatrix();m.setSaturation(0);return new ColorMatrixColorFilter(m);
    }
    EditText input;
    ListView list;
    Results adapter;
    AppSearch(Home home){super(home,android.R.style.Theme_Translucent_NoTitleBar);this.home=home;}
    int dp(float n){return Math.round(n*home.getResources().getDisplayMetrics().density);}
    GradientDrawable pill(int color){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(40));return d;
    }
    String normalized(String s){
        return Normalizer.normalize(s,Normalizer.Form.NFD).replaceAll("\\p{M}+","").toLowerCase(Locale.ROOT);
    }
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        Window w=getWindow();
        w.setBackgroundDrawableResource(android.R.color.transparent);
        w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|
            View.SYSTEM_UI_FLAG_IMMERSIVE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        if(android.os.Build.VERSION.SDK_INT>=30)w.setDecorFitsSystemWindows(false);
        else w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE);
        if(android.os.Build.VERSION.SDK_INT>=28){
            WindowManager.LayoutParams lp=w.getAttributes();
            lp.layoutInDisplayCutoutMode=android.os.Build.VERSION.SDK_INT>=30?
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS:WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            w.setAttributes(lp);
        }
        FrameLayout root=new FrameLayout(home);
        root.setFocusableInTouchMode(true);
        root.addView(new Backdrop(home),new FrameLayout.LayoutParams(-1,-1));
        LinearLayout column=new LinearLayout(home);column.setOrientation(LinearLayout.VERTICAL);
        root.addView(column,new FrameLayout.LayoutParams(-1,-1));
        View space=new View(home);column.addView(space,new LinearLayout.LayoutParams(-1,0,1));
        space.setOnClickListener(v->dismiss());
        list=new ListView(home);list.setDivider(null);list.setCacheColorHint(0);list.setVerticalScrollBarEnabled(false);
        int height=(int)(home.getResources().getDisplayMetrics().heightPixels*.43f);
        LinearLayout.LayoutParams listParams=new LinearLayout.LayoutParams(-1,height);
        listParams.setMargins(dp(20),0,dp(20),dp(8));column.addView(list,listParams);
        adapter=new Results();list.setAdapter(adapter);
        list.setOnItemClickListener((parent,v,pos,id)->open(pos));
        LinearLayout bar=new LinearLayout(home);bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackground(pill(0xfff2f1f3));bar.setPadding(dp(16),0,dp(6),0);
        LinearLayout.LayoutParams barParams=new LinearLayout.LayoutParams(-1,dp(52));
        barParams.setMargins(dp(22),0,dp(22),dp(26));column.addView(bar,barParams);
        final int preferredListHeight=height;
        // Keep the list and the search field in the same column above the IME.
        class KeyboardLayout {
            int lastBottom=-1;
            void apply(int bottom){
                int available=root.getHeight()-bottom;
                if(available<=0)return;
                int listHeight=Math.min(preferredListHeight,Math.max(dp(46),available-dp(100)));
                if(listParams.height!=listHeight){listParams.height=listHeight;list.setLayoutParams(listParams);}
                if(lastBottom!=bottom){
                    lastBottom=bottom;column.setPadding(0,0,0,bottom);
                    int margin=bottom>dp(80)?dp(8):dp(26);
                    if(barParams.bottomMargin!=margin){barParams.bottomMargin=margin;bar.setLayoutParams(barParams);}
                }
            }
        }
        KeyboardLayout keyboard=new KeyboardLayout();
        if(android.os.Build.VERSION.SDK_INT>=30){
            root.setOnApplyWindowInsetsListener((v,insets)->{
                keyboard.apply(insets.getInsets(WindowInsets.Type.ime()).bottom);return insets;
            });
            root.setWindowInsetsAnimationCallback(new WindowInsetsAnimation.Callback(WindowInsetsAnimation.Callback.DISPATCH_MODE_CONTINUE_ON_SUBTREE){
                @Override public WindowInsets onProgress(WindowInsets insets,List<WindowInsetsAnimation> animations){
                    keyboard.apply(insets.getInsets(WindowInsets.Type.ime()).bottom);return insets;
                }
            });
            root.addOnLayoutChangeListener((v,l,t,r,bot,ol,ot,or,ob)->{
                WindowInsets insets=v.getRootWindowInsets();
                if(insets!=null&&keyboard.lastBottom<0)keyboard.apply(insets.getInsets(WindowInsets.Type.ime()).bottom);
            });
        }else{
            root.getViewTreeObserver().addOnGlobalLayoutListener(()->{
                Rect visible=new Rect();root.getWindowVisibleDisplayFrame(visible);
                int[] location=new int[2];root.getLocationOnScreen(location);
                int overlap=Math.max(0,location[1]+root.getHeight()-visible.bottom);
                keyboard.apply(overlap>dp(80)?overlap:0);
            });
        }
        TextView glass=new TextView(home);glass.setText("⌕");glass.setTextSize(24);glass.setTextColor(0xff35383d);
        bar.addView(glass,new LinearLayout.LayoutParams(dp(28),-2));
        input=new EditText(home);input.setSingleLine(true);input.setBackgroundColor(0);input.setHint(StrataText.get(home,"Buscar aplicaciones"));
        input.setTextSize(15);input.setTextColor(0xff22252a);input.setHintTextColor(0xff62666c);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);input.setPadding(dp(4),0,0,0);
        bar.addView(input,new LinearLayout.LayoutParams(0,-1,1));
        TextView clear=new TextView(home);clear.setText("×");clear.setTextSize(24);clear.setGravity(Gravity.CENTER);
        clear.setTextColor(0xff35383d);bar.addView(clear,new LinearLayout.LayoutParams(dp(36),-1));
        clear.setOnClickListener(v->{input.setText("");input.requestFocus();});
        input.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){update(s.toString());}
            public void afterTextChanged(Editable e){}
        });
        input.setOnEditorActionListener((v,action,event)->{
            if(action==EditorInfo.IME_ACTION_SEARCH){if(!results.isEmpty())open(0);return true;}return false;
        });
        setContentView(root);update("");root.requestFocus();
        list.setAlpha(0);list.setTranslationY(dp(14));list.animate().alpha(1).translationY(0).setDuration(230).start();
        bar.setAlpha(0);bar.setTranslationY(dp(10));bar.animate().alpha(1).translationY(0).setDuration(210).start();
        w.setLayout(-1,-1);
    }
    void update(String query){
        String q=normalized(query.trim());results.clear();
        for(Home.Entry e:home.apps)if(q.isEmpty()||normalized(e.label).contains(q))results.add(e);
        adapter.notifyDataSetChanged();list.setVisibility(results.isEmpty()?View.INVISIBLE:View.VISIBLE);
    }
    void open(int i){
        if(i<0||i>=results.size())return;
        Home.Entry e=results.get(i);
        ((InputMethodManager)home.getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(input.getWindowToken(),0);
        dismiss();home.drawer=false;home.scene.invalidate();home.launch(e);
    }
    @Override public void onBackPressed(){
        dismiss();
        home.returnToHome();
    }
    class Results extends BaseAdapter {
        public int getCount(){return results.size();}
        public Object getItem(int i){return results.get(i);}
        public long getItemId(int i){return i;}
        public View getView(int i,View convert,ViewGroup parent){
            Home.Entry e=results.get(i);
            LinearLayout row=new LinearLayout(home);row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(8),0,dp(8),0);row.setLayoutParams(new AbsListView.LayoutParams(-1,dp(46)));
            ImageView icon=new ImageView(home);Drawable d=icons.get(e.component);
            if(d==null)try{d=home.getPackageManager().getActivityIcon(e.component);icons.put(e.component,d);}catch(Exception ignored){}
            icon.setImageDrawable(d);icon.setColorFilter(monochrome);
            row.addView(icon,new LinearLayout.LayoutParams(dp(30),dp(30)));
            TextView label=new TextView(home);label.setText(e.label);label.setTextColor(0xffffffff);label.setTextSize(15);
            label.setSingleLine(true);label.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.leftMargin=dp(13);row.addView(label,lp);
            return row;
        }
    }
    class Backdrop extends View {
        Paint p=new Paint(3);
        Backdrop(Context c){super(c);}
        @Override protected void onDraw(Canvas c){
            Bitmap b=home.photo!=null?home.photo:home.mountain;
            if(b!=null){
                float scale=Math.max(getWidth()/(float)b.getWidth(),getHeight()/(float)b.getHeight());
                float w=b.getWidth()*scale,h=b.getHeight()*scale;
                p.setColorFilter(home.monochromeWallpaper?Home.grayWallpaper:null);
                c.drawBitmap(b,null,new RectF((getWidth()-w)/2,(getHeight()-h)/2,(getWidth()+w)/2,(getHeight()+h)/2),p);
                p.setColorFilter(null);
            }else c.drawColor(0xff292d34);
            p.setShader(new LinearGradient(0,0,0,getHeight(),new int[]{0x22000000,0x55000000,0xdd171a20},new float[]{0,.42f,1},Shader.TileMode.CLAMP));
            c.drawRect(0,0,getWidth(),getHeight(),p);p.setShader(null);
        }
    }
}
