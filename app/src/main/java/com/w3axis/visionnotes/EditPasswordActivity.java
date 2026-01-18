package com.w3axis.visionnotes;

import android.os.AsyncTask;
import android.support.v7.app.ActionBarActivity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class EditPasswordActivity extends ActionBarActivity {
    EditText etOld, etNew, etReNew;
    String old, pass, repass;
    Pattern passPattern;
    Matcher passMatcher;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_password);
        etOld = (EditText) findViewById(R.id.etEditOld);
        etNew = (EditText) findViewById(R.id.etEditPassword);
        etReNew = (EditText) findViewById(R.id.etEditRePassword);
        Button bSubmit = (Button) findViewById(R.id.bEditPassSubmit);
        bSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                old = etOld.getText().toString();
                pass = etNew.getText().toString();
                repass = etReNew.getText().toString();
                final String PASSWORD_PATTERN = "((?=.*\\d)(?=.*[A-Z]).{6,50})";
                passPattern = Pattern.compile(PASSWORD_PATTERN);
                boolean passFlag = validate2(pass);
                if(!(old.equals("")) && !(pass.equals("") && !(repass.equals("")) && pass.equals(repass)) && passFlag){
                    new SubmitTask().execute("http://www.w3axis.in/rahulb/apis/password.php");
                } else if(!(old.equals("")) && !(pass.equals("") && !(repass.equals("")) && passFlag)){
                    Toast toast = Toast.makeText(EditPasswordActivity.this, "Length of password must be between 6 and 50 characters and it must contain at least one capital letter and a numerical digit",Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                } else if(!(old.equals("")) && !(pass.equals("") && !(repass.equals("")) && !(pass.equals(repass)))){
                    Toast toast = Toast.makeText(EditPasswordActivity.this, "Passwords do not match",Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                }else {
                    Toast toast = Toast.makeText(EditPasswordActivity.this, "All the fields are mandatory",Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                }

            }
        });
    }
    private boolean validate2(final String pass){
        passMatcher = passPattern.matcher(pass);
        return passMatcher.matches();
    }
    private class SubmitTask extends AsyncTask<String,Void, String> {
        int flag = 1;
        String userid;

        @Override
        protected String doInBackground(String... params) {

            try {
                InternalDatabase iDB = new InternalDatabase(EditPasswordActivity.this);
                iDB.open();
                userid = iDB.getUsersId();
                JSONObject jo = new JSONObject();
                jo.put("userid", userid);
                jo.put("password", pass);
                iDB.close();
                String data;
                data = URLEncoder.encode("changepassword", "UTF-8") + "=" + URLEncoder.encode(jo.toString(), "UTF-8");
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
                return e.toString();
            }
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);

            try {
                if (s.equals("1") && flag == 1) {
                    Toast toast = Toast.makeText(EditPasswordActivity.this, "Change Successful", Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();

                    //    iDB.updateEntry(Integer.parseInt(userid), name, Long.parseLong(mobile), Integer.parseInt(classes1), mail, 1);
                    finish();
                } else if (s.equals("-1") && flag == 1) {
                    //     iDB.updateEntry(Integer.parseInt(userid), name, Long.parseLong(mobile), Integer.parseInt(classes1),  mail, 0);

                    Toast toast = Toast.makeText(EditPasswordActivity.this, "Passwords do not match", Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                } else {
                    Toast toast = Toast.makeText(EditPasswordActivity.this, s, Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                }

            } catch (Exception e) {
                Toast toast = Toast.makeText(EditPasswordActivity.this, e.toString(), Toast.LENGTH_LONG);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.show();
            }
        }
    }


}
