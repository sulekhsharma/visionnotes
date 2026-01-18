package com.w3axis.visionnotes;

import android.support.v7.app.ActionBarActivity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;


public class CheckActivity extends ActionBarActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_check);
        TextView tv = (TextView) findViewById(R.id.tvCheck);

        try{
            InternalDatabase iDB = new InternalDatabase(this);
            iDB.open();
            int i,j;
            i=j=0;
            String[][] data = iDB.getChapData();
    /*        JSONObject jo = new JSONObject();
            jo.put("userid", data[i][j]);
            j++;
            jo.put("name", data[i][j]);
            j++;
            jo.put("mobile", data[i][j]);
            j++;
            jo.put("class", data[i][j]);
            j++;
            jo.put("username", data[i][j]);
            j++;
            jo.put("email", data[i][j]);
            j++;
            jo.put("email_valid", data[i][j]);
*/
            JSONArray ja = new JSONArray();
            for(i = 0; i < data.length;i++){
                JSONObject jo = new JSONObject();
                j=0;
                jo.put("chapid", data[i][j]);
                j++;
                jo.put("subid", data[i][j]);
                j++;
                jo.put("chpnme", data[i][j]);
                ja.put(jo);
            }

            tv.setText(ja.toString());
            iDB.close();
        }catch(Exception e){
            Toast.makeText(this,e.toString(),Toast.LENGTH_LONG).show();
        }
    }
}
