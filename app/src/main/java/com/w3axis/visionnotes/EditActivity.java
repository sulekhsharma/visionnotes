package com.w3axis.visionnotes;

import android.os.AsyncTask;
import android.os.Looper;
import android.support.v7.app.ActionBarActivity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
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


public class EditActivity extends ActionBarActivity {
    EditText etEditName, etEditPhNum, etEditMail;
    RadioGroup rgEdit;
    Button bSubmit;
    String name, mobile, classes, mail, classes1;
    Pattern mailPattern;
    Matcher mailMatcher;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit);
        try{

            Bundle b = getIntent().getExtras();
            name = b.getString("name");

            mobile = b.getString("mobile");
            classes = b.getString("class");
            mail = b.getString("mail");
            rgEdit = (RadioGroup) findViewById(R.id.rgEditClass);
            etEditMail = (EditText) findViewById(R.id.etEditEmail);
            etEditName = (EditText) findViewById(R.id.etEditName);
            etEditPhNum = (EditText) findViewById(R.id.etEditPhNum);
            etEditPhNum.setText(mobile);
            etEditName.setText(name);
            etEditMail.setText(mail);
            classes1 = classes;
            RadioButton rb11 = (RadioButton) findViewById(R.id.rbEdit11);
            RadioButton rb12 = (RadioButton) findViewById(R.id.rbEdit12);
            if(classes.equals("11")){
                rb11.setChecked(true);
            }else if(classes.equals("12")){
                rb12.setChecked(true);
            }
        }catch(Exception e){
            Toast toast = Toast.makeText(EditActivity.this, e.toString(), Toast.LENGTH_LONG);
            toast.setGravity(Gravity.CENTER, 0, 0);
            toast.show();
        }
            rgEdit.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(RadioGroup group, int checkedId) {
                    switch (checkedId) {
                        case R.id.rb11:
                            classes1 = "11";
                            break;
                        case R.id.rb12:
                            classes1 = "12";
                            break;
                    }
                }});
            bSubmit = (Button) findViewById(R.id.bEditSubmit);

        bSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String EMAIL_PATTERN = "\\w+([-+.']\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*";
                name = etEditName.getText().toString().toLowerCase();
                mobile = etEditPhNum.getText().toString();
                mail = etEditMail.getText().toString().toLowerCase();
                mailPattern = Pattern.compile(EMAIL_PATTERN);
                boolean mailFlag = validate3(mail);
                if (!(name.equals("")) && !((etEditPhNum.getText().toString()).equals("")) && mobile.length() == 10
                         && mailFlag) {
                    new UpdateTask().execute("http://www.w3axis.in/rahulb/apis/profile.php");
                } else if ( !(name.equals("")) && !((etEditPhNum.getText().toString()).equals(""))){
                    Toast toast = Toast.makeText(EditActivity.this,  "Length of username must be between 3 and 50 characters and allowed characters are('0-9','a-z','A-Z','_')", Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                } else if (!(name.equals("")) && !((etEditPhNum.getText().toString()).equals(""))
                         && mobile.length() != 10){
                    Toast toast = Toast.makeText(EditActivity.this, "PhoneNumber Must be of 10 digits.", Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                } else if(!(name.equals("")) && !((etEditPhNum.getText().toString()).equals(""))
                         && !mailFlag){
                    Toast toast = Toast.makeText(EditActivity.this, "Email is not in the right format", Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                } else{
                    Toast toast = Toast.makeText(EditActivity.this, "You've forgotten to fill something.", Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                }
            }
        });
    }
    private boolean validate3(final String mail){
        mailMatcher = mailPattern.matcher(mail);
        return mailMatcher.matches();
    }

    class UpdateTask extends AsyncTask<String, Void, String> {
        int flag= 1;
        String userid = null;
        @Override
        protected String doInBackground(String... params) {

            try{
                InternalDatabase iDB = new InternalDatabase(EditActivity.this);
                iDB.open();
                userid = iDB.getUsersId();
                JSONObject jo = new JSONObject();
                jo.put("userid", userid);
                jo.put("name", name);
                jo.put("mobile", mobile);
                jo.put("class", classes1);
                jo.put("email", mail);
                iDB.close();
                String data;
                data = URLEncoder.encode("profile", "UTF-8") + "=" + URLEncoder.encode(jo.toString(), "UTF-8");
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
            try{
                InternalDatabase iDB = new InternalDatabase(EditActivity.this);
                iDB.open();
                if(s.equals("1") && flag == 1){
                    Toast toast = Toast.makeText(EditActivity.this, "Update Successful", Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();

                //    iDB.updateEntry(Integer.parseInt(userid), name, Long.parseLong(mobile), Integer.parseInt(classes1), mail, 1);

                }else if(s.equals("-1") && flag == 1){
               //     iDB.updateEntry(Integer.parseInt(userid), name, Long.parseLong(mobile), Integer.parseInt(classes1),  mail, 0);

                    Toast toast = Toast.makeText(EditActivity.this, "Update Successful, but Email not valid", Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                }else{
                    Toast toast = Toast.makeText(EditActivity.this, s, Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                }
                iDB.close();
                finish();
            }catch(Exception e){
                Toast toast = Toast.makeText(EditActivity.this, e.toString(), Toast.LENGTH_LONG);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.show();
            }
        }
    }
}
