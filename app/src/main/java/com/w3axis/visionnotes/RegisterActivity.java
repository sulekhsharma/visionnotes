package com.w3axis.visionnotes;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RegisterActivity extends Activity implements View.OnClickListener {

    Button bRegRegister, bRegUpload;
    ImageView imageView;
    EditText etRegName, etRegUsername, etRegPhoneNumber, etRegEmail, etRegPass, etRegRePass;
    ProgressDialog prgDialog;
    String encodedString, imgPath, fileName;
    Bitmap bitmap;
    RadioGroup rgRegClass;
    int classs = 11;
    String name, username,  mail, pass, repass, phone;
    private static int RESULT_LOAD_IMAGE = 1;
    Pattern userPattern, passPattern, mailPattern;
    Matcher userMatcher, passMatcher, mailMatcher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        prgDialog = new ProgressDialog(this);
        bRegRegister = (Button) findViewById(R.id.bRegRegister);
        bRegUpload = (Button) findViewById(R.id.bRegUpload);
        imageView = (ImageView) findViewById(R.id.imageView);
        etRegName = (EditText) findViewById(R.id.etRegName);
        etRegUsername = (EditText) findViewById(R.id.etRegUserName);
        etRegPhoneNumber = (EditText) findViewById(R.id.etRegPhNum);
        etRegEmail = (EditText) findViewById(R.id.etRegEmail);
        etRegPass = (EditText) findViewById(R.id.etRegPassword);
        etRegRePass = (EditText) findViewById(R.id.etRegRePassword);
        rgRegClass = (RadioGroup) findViewById(R.id.rgRegClass);

        rgRegClass.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                switch (checkedId) {
                    case R.id.rb11:
                        classs = 11;
                        break;
                    case R.id.rb12:
                        classs = 12;
                        break;
                }
            }
        });
        bRegRegister.setOnClickListener(this);
        bRegUpload.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.bRegUpload:
                loadImagefromGallery();
                break;

            case R.id.bRegRegister:
                name = etRegName.getText().toString().toLowerCase();
                username = etRegUsername.getText().toString().toLowerCase();
                phone = etRegPhoneNumber.getText().toString();
                mail = etRegEmail.getText().toString().toLowerCase();
                pass = etRegPass.getText().toString();
                repass = etRegRePass.getText().toString();
                final String USERNAME_PATTERN = "^[a-z0-9_A-Z]{3,50}$";
                final String PASSWORD_PATTERN = "((?=.*\\d)(?=.*[A-Z]).{6,50})";
                final String EMAIL_PATTERN = "\\w+([-+.']\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*";
                userPattern = Pattern.compile(USERNAME_PATTERN);
                passPattern = Pattern.compile(PASSWORD_PATTERN);
                mailPattern = Pattern.compile(EMAIL_PATTERN);
                boolean userFlag = validate1(username);
                boolean passFlag = validate2(pass);
                boolean mailFlag = validate3(mail);
                if (!(username.equals("")) && !(name.equals("")) && !((etRegPhoneNumber.getText().toString()).equals(""))
                        && !(pass.equals("")) && !(repass.equals("")) && (pass.equals(repass)) && phone.length() == 10
                        && userFlag == passFlag == mailFlag == true) {
                    uploadImage();
                } else if (!(username.equals("")) && !(name.equals("")) && !((etRegPhoneNumber.getText().toString()).equals(""))
                        && !(pass.equals("")) && !(repass.equals("")) &&  userFlag != true){
                    Toast toast = Toast.makeText(RegisterActivity.this,  "Length of username must be between 3 and 50 characters and allowed characters are('0-9','a-z','A-Z','_')", Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                } else if (!(username.equals("")) && !(name.equals("")) && !((etRegPhoneNumber.getText().toString()).equals(""))
                        && !(pass.equals("")) && !(repass.equals("")) && phone.length() != 10){
                    Toast toast = Toast.makeText(RegisterActivity.this,  "PhoneNumber Must be of 10 digits.", Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                } else if(!(username.equals("")) && !(name.equals("")) && !((etRegPhoneNumber.getText().toString()).equals(""))
                        && !(pass.equals("")) && !(repass.equals("")) && !(mail.equals("")) && mailFlag != true ){
                    Toast toast = Toast.makeText(RegisterActivity.this, "Email is not in the right format", Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                } else if(!(username.equals("")) && !(name.equals("")) && !((etRegPhoneNumber.getText().toString()).equals(""))
                        && !(pass.equals("")) && !(repass.equals("")) &&  passFlag != true) {
                    Toast toast = Toast.makeText(RegisterActivity.this, "Length of password must be between 6 and 50 characters and it must contain at least one capital letter and a numerical digit", Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                } else if(!(username.equals("")) && !(name.equals("")) && !((etRegPhoneNumber.getText().toString()).equals(""))
                        && !(pass.equals("")) && !(repass.equals("")) &&  !(pass.equals(repass))) {
                    Toast toast = Toast.makeText(RegisterActivity.this, "Passwords do not match.", Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                } else{
                    Toast toast = Toast.makeText(RegisterActivity.this, "You've forgotten to fill something.", Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER, 0, 0);
                    toast.show();
                }
                break;
        }
    }

    private boolean validate1(final String username){
        userMatcher = userPattern.matcher(username);
        return userMatcher.matches();
    }
    private boolean validate2(final String pass){
        passMatcher = passPattern.matcher(pass);
        return passMatcher.matches();
    }
    private boolean validate3(final String mail){
        mailMatcher = mailPattern.matcher(mail);
        return mailMatcher.matches();
    }
    public void loadImagefromGallery() {
        // Create intent to Open Image applications like Gallery, Google Photos
    /*    Intent galleryIntent = new Intent();
        galleryIntent.setType("image/*");
        galleryIntent.setAction(Intent.ACTION_GET_CONTENT);
        galleryIntent.putExtra("crop", "true");
        galleryIntent.putExtra("aspectX", 0);
        galleryIntent.putExtra("aspectY", 0);
        galleryIntent.putExtra("outputX", 200);
        galleryIntent.putExtra("outputY", 200);
        try{
            galleryIntent.putExtra("return-data", true);
        } catch (ActivityNotFoundException e){

        }
        // Start the Intent
        startActivityForResult(Intent.createChooser(galleryIntent, "Complete action using"), RESULT_LOAD_IMAGE);*/

        // Create intent to Open Image applications like Gallery, Google Photos
        Intent galleryIntent = new Intent(Intent.ACTION_PICK,
                android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        // Start the Intent
        startActivityForResult(galleryIntent, RESULT_LOAD_IMAGE);
    }

    // When Image is selected from Gallery
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        try {
            // When an Image is picked
            if (requestCode == RESULT_LOAD_IMAGE && resultCode == RESULT_OK
                    && null != data) {
                // Get the Image from data

                Uri selectedImage = data.getData();
                String[] filePathColumn = {MediaStore.Images.Media.DATA};

                // Get the cursor
                Cursor cursor = getContentResolver().query(selectedImage,
                        filePathColumn, null, null, null);
                // Move to first row
                cursor.moveToFirst();

                int columnIndex = cursor.getColumnIndex(filePathColumn[0]);
                imgPath = cursor.getString(columnIndex);
                cursor.close();
                ImageView imgView = (ImageView) findViewById(R.id.imageView);
                // Set the Image in ImageView
                imgView.setImageBitmap(BitmapFactory
                        .decodeFile(imgPath));
                // Get the Image's file name
                String fileNameSegments[] = imgPath.split("/");
                fileName = fileNameSegments[fileNameSegments.length - 1];
                // Put file name in Async Http Post Param which will used in Php web app
                //          params.put("filename", fileName);
            /*    Bundle extras2 = data.getExtras();
                ImageView imgView = (ImageView) findViewById(R.id.imageView);
                if (extras2 != null) {
                    Bitmap photo = extras2.getParcelable("data");
                    imgView.setImageBitmap(photo);
                }
                //    File f = new File(new URI())*/

            } else {
                Toast toast = Toast.makeText(RegisterActivity.this, "You have not picked any Image", Toast.LENGTH_LONG);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.show();
            }
        } catch (Exception e) {
            Toast toast = Toast.makeText(RegisterActivity.this, "Something went wrong", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.CENTER, 0, 0);
            toast.show();
        }

    }

    // When Upload button is clicked
    public void uploadImage() {
        // When Image is selected from Gallery
        if (imgPath != null && !imgPath.isEmpty()) {
            prgDialog.setMessage("Converting Image to Binary Data");
            prgDialog.show();
            // Convert image to String using Base64
            encodeImagetoString();
            //sending image
            prgDialog.setMessage("Uploading to server");
            new InsertTask().execute("http://www.w3axis.in/rahulb/apis/insert.php");
            // When Image is not selected from Gallery
        } else {
            /*Toast.makeText(
                    getApplicationContext(),
                    "You must select image from gallery before you try to upload",
                    Toast.LENGTH_LONG).show();*/
            prgDialog.setMessage("Registering...");
            prgDialog.show();
            new InsertTask().execute("http://www.w3axis.in/rahulb/apis/insert.php");
        }
    }

    // AsyncTask - To convert Image to String
    public void encodeImagetoString() {
        new AsyncTask<Void, Void, String>() {
            @Override
            protected String doInBackground(Void... params) {
                BitmapFactory.Options options = null;
                options = new BitmapFactory.Options();
                options.inSampleSize = 3;
                bitmap = BitmapFactory.decodeFile(imgPath,
                        options);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                // Must compress the Image to reduce image size to make upload easy
                bitmap.compress(Bitmap.CompressFormat.PNG, 50, stream);
                byte[] byte_arr = stream.toByteArray();
                // Encode Image to String
                encodedString = Base64.encodeToString(byte_arr, 0);
                return "";
            }

            @Override
            protected void onPostExecute(String msg) {
               super.onPostExecute(msg);
            }
        }.execute(null, null, null);
    }


    public class InsertTask extends AsyncTask<String, Void, String> {
        int flag = 1;

        @Override
        protected String doInBackground(String... params) {
            // TODO Auto-generated method stub
            String data;
            try {
            if(imgPath != null){

                    data = URLEncoder.encode("mobile", "UTF-8") + "=" + URLEncoder.encode(phone, "UTF-8") +
                            "&" + URLEncoder.encode("name", "UTF-8") + "=" + URLEncoder.encode(name, "UTF-8") +
                            "&" + URLEncoder.encode("username", "UTF-8") + "=" + URLEncoder.encode(username, "UTF-8") +
                            "&" + URLEncoder.encode("password", "UTF-8") + "=" + URLEncoder.encode(pass, "UTF-8") +
                            "&" + URLEncoder.encode("class", "UTF-8") + "=" + URLEncoder.encode(String.valueOf(classs), "UTF-8") +
                            "&" + URLEncoder.encode("email", "UTF-8") + "=" + URLEncoder.encode(mail, "UTF-8") +
                            "&" + URLEncoder.encode("password", "UTF-8") + "=" + URLEncoder.encode(pass, "UTF-8") +
                            "&" + URLEncoder.encode("image", "UTF-8") + "=" + URLEncoder.encode(encodedString, "UTF-8") +
                            "&" + URLEncoder.encode("filename", "UTF-8") + "=" + URLEncoder.encode("ProPic", "UTF-8");
            }else{
                encodedString = null;
                data = URLEncoder.encode("mobile", "UTF-8") + "=" + URLEncoder.encode(phone, "UTF-8") +
                        "&" + URLEncoder.encode("name", "UTF-8") + "=" + URLEncoder.encode(name, "UTF-8") +
                        "&" + URLEncoder.encode("username", "UTF-8") + "=" + URLEncoder.encode(username, "UTF-8") +
                        "&" + URLEncoder.encode("password", "UTF-8") + "=" + URLEncoder.encode(pass, "UTF-8") +
                        "&" + URLEncoder.encode("class", "UTF-8") + "=" + URLEncoder.encode(String.valueOf(classs), "UTF-8") +
                        "&" + URLEncoder.encode("email", "UTF-8") + "=" + URLEncoder.encode(mail, "UTF-8") +
                        "&" + URLEncoder.encode("password", "UTF-8") + "=" + URLEncoder.encode(pass, "UTF-8") +
                        "&" + URLEncoder.encode("image", "UTF-8") + "=" + URLEncoder.encode("null", "UTF-8") +
                        "&" + URLEncoder.encode("filename", "UTF-8") + "=" + URLEncoder.encode("null", "UTF-8");
            }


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
        protected void onPostExecute(String result) {
            // TODO Auto-generated method stub
            super.onPostExecute(result);
            prgDialog.dismiss();
            if(result.equals("1") && flag == 1){
                Toast toast = Toast.makeText(RegisterActivity.this,"OTP sent to your number", Toast.LENGTH_LONG);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.show();
                Intent i = new Intent(RegisterActivity.this, OTPActivity.class);
                i.putExtra("phone", phone);
                startActivity(i);
                finish();
            }else if(result.equals("0") && flag == 1){
                Toast toast = Toast.makeText(RegisterActivity.this,"Username already exists.", Toast.LENGTH_LONG);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.show();
            }else if(result.equals("-1") && flag == 1){
                Toast toast = Toast.makeText(RegisterActivity.this,"PhoneNumber already registered", Toast.LENGTH_LONG);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.show();
            }else{
                Toast toast = Toast.makeText(RegisterActivity.this, result, Toast.LENGTH_LONG);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.show();
            }
        }

    }
}
