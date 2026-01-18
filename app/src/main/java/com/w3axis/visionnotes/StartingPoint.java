package com.w3axis.visionnotes;


import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;

public class StartingPoint extends Activity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        int defaultValue = 0;
        int state = sharedPref.getInt(getString(R.string.state), defaultValue);
        Intent i;
       /* if(state == 1){
            i = new Intent(StartingPoint.this, HomeActivity.class);
            startActivity(i);
        }else{
            i = new Intent(StartingPoint.this, LoginActivity.class);
            startActivity(i);
        }*/
        i = new Intent(this, LoginActivity.class);
        startActivity(i);
        finish();

    }
}
