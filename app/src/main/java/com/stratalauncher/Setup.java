package com.stratalauncher;
import android.app.Activity;
import android.app.role.RoleManager;
import android.os.Build;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;

public class Setup extends Activity {
    boolean first;
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        if(state!=null){first=state.getBoolean("first");return;}
        first=!getSharedPreferences("style",0).getBoolean("welcomeAccepted",false);
        startActivityForResult(new Intent(this,StrataSettings.class).putExtra("welcome",first),2);
    }
    @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putBoolean("first",first);}
    void selectHome(){
        if(Build.VERSION.SDK_INT>=29){
            RoleManager roles=getSystemService(RoleManager.class);
            if(roles!=null&&roles.isRoleHeld(RoleManager.ROLE_HOME)){goHome();return;}
            if(roles!=null&&roles.isRoleAvailable(RoleManager.ROLE_HOME)){
                try{startActivityForResult(roles.createRequestRoleIntent(RoleManager.ROLE_HOME),1);return;}
                catch(RuntimeException ignored){}
            }
        }
        try{startActivity(new Intent(Settings.ACTION_HOME_SETTINGS));}catch(RuntimeException ignored){}
        finish();
    }
    void goHome(){
        try{startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            .setPackage(getPackageName()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}catch(RuntimeException ignored){}
        finish();
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==2){
            if(first&&getSharedPreferences("style",0).getBoolean("welcomeAccepted",false)
                &&getIntent()!=null&&getIntent().hasCategory(Intent.CATEGORY_LAUNCHER))selectHome();
            else finish();
        }else if(request==1){if(result==RESULT_OK)goHome();else finish();}
    }
}
