package com.w3axis.visionnotes;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.os.AsyncTask;
import android.preference.PreferenceManager;
import android.support.v7.app.ActionBarActivity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;


public class OTPActivity extends Activity {
    String phone, global;
    int flag = 1;
    ProgressDialog prgs;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp);
        Bundle bundle = getIntent().getExtras();
        prgs = new ProgressDialog(this);
        prgs.setCancelable(false);
        phone = bundle.getString("phone");
        final EditText etOTP = (EditText) findViewById(R.id.etOTPotp);
        Button bOTPSubmit = (Button) findViewById(R.id.bOTPSubmit);
        bOTPSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(isOnline()){
                    prgs.setMessage("Please Wait...");
                    prgs.show();
                    new sendOTP(etOTP).execute("http://www.w3axis.in/rahulb/apis/otp.php");
                }else{
                    Toast toast = Toast.makeText(OTPActivity.this, "No Internet Connection", Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                }
            }
        });

    }
    public boolean isOnline() {
        boolean flag = false;
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm.getActiveNetworkInfo() != null) {
            flag = cm.getActiveNetworkInfo().isConnectedOrConnecting();
        }
        return flag;
    }
    public class sendOTP extends AsyncTask<String, Void, String> {
        EditText etOTP;


        public sendOTP(EditText etOTP) {
            this.etOTP = etOTP;
        }

        @Override
        protected String doInBackground(String[] params) {
            try {
                String data;
                data = URLEncoder.encode("otp", "UTF-8") + "=" + URLEncoder.encode(etOTP.getText().toString(), "UTF-8") +
                        "&" + URLEncoder.encode("mobile", "UTF-8") + "=" + URLEncoder.encode(phone, "UTF-8");
                URL url = new URL(params[0]);
                URLConnection conn = url.openConnection();
                conn.setDoOutput(true);
                OutputStreamWriter wr = new OutputStreamWriter
                        (conn.getOutputStream());
                wr.write(data);

                wr.flush();
                BufferedReader reader = new BufferedReader
                        (new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line = null;
                // Read Server Response
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                    break;
                }
                return sb.toString();
            } catch (Exception e) {
                flag = 0;
                return new String("Exception: " + e.getMessage());
            }
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            global = s;
            if(global.startsWith("[") && flag == 1){
                prgs.setMessage("Fetching your info...");
                new SaveUsersTask().execute(s);
            }else if(global.equals("0") && flag == 1){
                prgs.dismiss();
                Toast toast = Toast.makeText(OTPActivity.this, "Incorrect OTP", Toast.LENGTH_LONG);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.show();
            }else {
                prgs.dismiss();
                Toast toast = Toast.makeText(OTPActivity.this, s, Toast.LENGTH_LONG);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.show();
            }
        }
    }
    private class SaveUsersTask extends AsyncTask<String, Void, String> {
        int flag = 0;
        String classes;
        @Override
        protected String doInBackground(String... params) {
            try {
                JSONArray jsona = new JSONArray(params[0]);
                JSONObject jsons = jsona.getJSONObject(0);
                String uid = jsons.getString("userid");
                String name = jsons.getString("name");
                String mobile = jsons.getString("mobile");
                classes = jsons.getString("class");
                String username = jsons.getString("username");
                String email = jsons.getString("email");
                String email_valid = jsons.getString("email_valid");
                InternalDatabase iDB = new InternalDatabase(OTPActivity.this);
                iDB.open();
                iDB.deleteUsersEntry();
                iDB.insertUsersTable(Integer.parseInt(uid), name, Long.parseLong(mobile), Integer.parseInt(classes), username, email, email_valid);
                iDB.close();
                return "success";
            } catch (Exception e) {
                flag = 0;
                return e.toString();
            }
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            if(s.equals("success")){
                prgs.setMessage("Saving Subjects...");
                new FetchSubjectsTask(classes).execute("http://www.w3axis.in/rahulb/apis/subject.php");
            }else{
                prgs.dismiss();
                Toast toast = Toast.makeText(OTPActivity.this, s, Toast.LENGTH_LONG);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.show();
            }
        }
    }
    private class FetchSubjectsTask extends AsyncTask<String, Void, String> {
        String classes;
        int flag = 1;
        public FetchSubjectsTask(String classes){
            this.classes = classes;
        }

        @Override
        protected String doInBackground(String... params) {
            try {
                String data;
                data = URLEncoder.encode("class", "UTF-8") + "=" + URLEncoder.encode(classes, "UTF-8");
                URL url = new URL(params[0]);
                URLConnection conn = url.openConnection();
                conn.setDoOutput(true);
                OutputStreamWriter wr = new OutputStreamWriter
                        (conn.getOutputStream());
                wr.write(data);
                wr.flush();
                BufferedReader reader = new BufferedReader
                        (new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line = null;
                // Read Server Response
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                    break;
                }
                return sb.toString();
            } catch (Exception e) {
                flag = 0;
                return new String("Exception: " + e.getMessage());
            }
        }


        @Override
        protected void onPostExecute(String global) {
            super.onPostExecute(global);
            if (global.startsWith("[") && flag == 1) {
                new SaveSubjectsTask().execute(global);
            } else {
                prgs.dismiss();
                Toast toast = Toast.makeText(OTPActivity.this, global, Toast.LENGTH_LONG);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.show();
            }
        }

    }
    private class SaveSubjectsTask extends AsyncTask<String, Void, String> {
        String classes;
        int flag = 1;

        @Override
        protected String doInBackground(String... params) {
            try {
                InternalDatabase iDB = new InternalDatabase(OTPActivity.this);
                iDB.open();
                iDB.deleteSubjectsEntry();
                JSONArray jsona = new JSONArray(params[0]);
                for(int i = 0; i < jsona.length(); i++){
                    JSONObject jsons = jsona.getJSONObject(i);
                    String subid = jsons.getString("subject_id");
                    classes = jsons.getString("class");
                    String subject = jsons.getString("subject");
                    String course = jsons.getString("course");
                    iDB.insertSubTable(Integer.parseInt(subid), Integer.parseInt(classes), subject, course);
                }
                iDB.close();
                return "success";
            } catch (Exception e) {
                flag = 0;
                return e.toString();
            }
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            if(s.equals("success")){
                new FetchChaptersTask(classes).execute("http://www.w3axis.in/rahulb/apis/chapter.php");
            }else{
                prgs.dismiss();
                Toast toast = Toast.makeText(OTPActivity.this, s, Toast.LENGTH_LONG);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.show();
            }
        }
    }
    private class FetchChaptersTask extends AsyncTask<String, Void, String>{
        int flag = 1;
        String classes;
        public FetchChaptersTask(String classes){
            this.classes = classes;
        }
        @Override
        protected String doInBackground(String... params) {
            try {
                String data;
                data = URLEncoder.encode("class", "UTF-8") + "=" + URLEncoder.encode(classes, "UTF-8");
                URL url = new URL(params[0]);
                URLConnection conn = url.openConnection();
                conn.setDoOutput(true);
                OutputStreamWriter wr = new OutputStreamWriter
                        (conn.getOutputStream());
                wr.write(data);
                wr.flush();
                BufferedReader reader = new BufferedReader
                        (new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line = null;
                // Read Server Response
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                    break;
                }
                return sb.toString();
            } catch (Exception e) {
                flag = 0;
                return new String("Exception: " + e.getMessage());
            }
        }

        @Override
        protected void onPostExecute(String global) {
            super.onPostExecute(global);
            if (global.startsWith("[") && flag == 1) {
                new SaveChaptersTask().execute(global);
            } else {
                prgs.dismiss();
                Toast toast = Toast.makeText(OTPActivity.this, global, Toast.LENGTH_LONG);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.show();
            }

        }
    }
    private class SaveChaptersTask extends AsyncTask<String, Void, String>{
        int flag = 0;
        @Override
        protected String doInBackground(String... params) {
            try {
                InternalDatabase iDB = new InternalDatabase(OTPActivity.this);
                iDB.open();
                iDB.deleteChapterEntry();
                JSONArray jsona = new JSONArray(params[0]);
                for(int i = 0; i < jsona.length(); i++){
                    JSONObject jsons = jsona.getJSONObject(i);
                    String chapId = jsons.getString("chapter_id");
                    String subId = jsons.getString("subject_id");
                    String chapter = jsons.getString("chapter_name");
                    iDB.insertChapTable(Integer.parseInt(chapId), Integer.parseInt(subId), chapter);
                }
                iDB.close();
                return "success";
            } catch (Exception e) {
                flag = 0;
                return e.toString();
            }
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            if(s.equals("success")){
                prgs.dismiss();
                Toast toast = Toast.makeText(OTPActivity.this, "OTP Matched", Toast.LENGTH_LONG);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.show();
                SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(OTPActivity.this);
                SharedPreferences.Editor editor = sharedPref.edit();
                editor.putInt(getString(R.string.state), 1);
                editor.commit();
                Intent i = new Intent(OTPActivity.this, ProfileActivity.class);
                startActivity(i);
                finish();
            }else{
                prgs.dismiss();
                Toast toast = Toast.makeText(OTPActivity.this, s, Toast.LENGTH_LONG);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.show();
            }
        }

    }
}