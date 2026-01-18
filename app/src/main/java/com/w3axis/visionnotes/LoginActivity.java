package com.w3axis.visionnotes;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;


public class LoginActivity extends Activity implements View.OnClickListener {

    EditText etLogNum, etLogPass;
    ProgressDialog prgs;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        Button bRegister = (Button) findViewById(R.id.bRegister);
        Button bLogLogin = (Button) findViewById(R.id.bLogLogin);
        bLogLogin.setOnClickListener(this);
        bRegister.setOnClickListener(this);
        etLogNum = (EditText) findViewById(R.id.etLogPhNum);
        etLogPass = (EditText) findViewById(R.id.etLogPassword);
    }
    public boolean isOnline() {
        boolean flag = false;
        ConnectivityManager cm = (ConnectivityManager) getSystemService(LoginActivity.this.CONNECTIVITY_SERVICE);
        if (cm.getActiveNetworkInfo() != null) {
            flag = cm.getActiveNetworkInfo().isConnectedOrConnecting();
        }
        return flag;
    }
    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.bRegister:
                Intent intent = new Intent(this, RegisterActivity.class);
                startActivity(intent);
                break;
            case R.id.bLogLogin:
                if(isOnline()){
                    prgs = new ProgressDialog(this);
                    prgs.setCancelable(false);
                    prgs.setMessage("Logging In...");
                    prgs.show();
                    new LoginTask(etLogNum, etLogPass).execute("http://www.w3axis.in/rahulb/apis/login.php");
                }else{
                    Toast toast = Toast.makeText(LoginActivity.this, "No Internet Connection", Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                }
                break;

        }
    }

    class LoginTask extends AsyncTask<String, Void, String> {

        EditText etLogNum, etLogPass;
        String num, pass;
        int flag = 1;

        public LoginTask(EditText etLogNum, EditText etLogPass) {
            this.etLogNum = etLogNum;
            this.etLogPass = etLogPass;
        }

        @Override
        protected String doInBackground(String... params) {
            num = etLogNum.getText().toString().toLowerCase();
            pass = etLogPass.getText().toString();
            //    String sb = null;
            try {
                String data;
                data = URLEncoder.encode("username", "UTF-8") + "=" + URLEncoder.encode(num, "UTF-8") +
                        "&" + URLEncoder.encode("password", "UTF-8") + "=" + URLEncoder.encode(pass, "UTF-8");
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
                return new String("Exception: " + e.getMessage());
            }
            }


        @Override
        protected void onPostExecute(String global) {
            super.onPostExecute(global);
            //    int i = Integer.parseInt(s);
            if (global.startsWith("[") && flag == 1) {
                prgs.setMessage("Fetching Subjects...");
                new SaveUsersTask().execute(global);

            } else if (global.equals("-1") && flag == 1) {
                prgs.dismiss();
                Toast toast = Toast.makeText(LoginActivity.this, "Incorrect Id", Toast.LENGTH_LONG);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.show();
            } else if (global.equals("0") && flag == 1) {
                prgs.dismiss();
                Toast toast = Toast.makeText(LoginActivity.this, "Incorrect Password", Toast.LENGTH_LONG);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.show();
            } else {
                prgs.dismiss();
                Toast toast = Toast.makeText(LoginActivity.this, global, Toast.LENGTH_LONG);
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
                InternalDatabase iDB = new InternalDatabase(LoginActivity.this);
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
                Toast toast = Toast.makeText(LoginActivity.this, s, Toast.LENGTH_LONG);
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
                prgs.setMessage("Saving Subjects...");
                new SaveSubjectsTask().execute(global);
            } else {
                prgs.dismiss();
                Toast toast = Toast.makeText(LoginActivity.this, global, Toast.LENGTH_LONG);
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
                InternalDatabase iDB = new InternalDatabase(LoginActivity.this);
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
                prgs.setMessage("Fetching Chapters...");
                new FetchChaptersTask(classes).execute("http://www.w3axis.in/rahulb/apis/chapter.php");
            }else{
                prgs.dismiss();
                Toast toast = Toast.makeText(LoginActivity.this, s, Toast.LENGTH_LONG);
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
                prgs.setMessage("Saving Chapters...");
                new SaveChaptersTask().execute(global);
            } else {
                prgs.dismiss();
                Toast toast = new Toast(LoginActivity.this);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.makeText(LoginActivity.this, global, Toast.LENGTH_LONG).show();
            }

        }
    }
    private class SaveChaptersTask extends AsyncTask<String, Void, String>{
        int flag = 0;
        @Override
        protected String doInBackground(String... params) {
            try {
                InternalDatabase iDB = new InternalDatabase(LoginActivity.this);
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

                Toast toast = new Toast(LoginActivity.this);
                toast.setGravity(Gravity.CENTER, 0, 0);
                prgs.dismiss();
                toast.makeText(LoginActivity.this, "Successful", Toast.LENGTH_LONG).show();
                SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(LoginActivity.this);
                SharedPreferences.Editor editor = sharedPref.edit();
                editor.putInt(getString(R.string.state), 1);
                editor.commit();
                Intent i = new Intent(LoginActivity.this, ProfileActivity.class);
                startActivity(i);
                finish();
            }else{
                prgs.dismiss();
                Toast toast = new Toast(LoginActivity.this);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.makeText(LoginActivity.this, s, Toast.LENGTH_LONG).show();
            }
        }

    }

}