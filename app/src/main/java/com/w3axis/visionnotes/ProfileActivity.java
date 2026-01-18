package com.w3axis.visionnotes;

import android.app.Activity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.os.AsyncTask;
import android.os.Bundle;

import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class ProfileActivity extends Activity implements View.OnClickListener {
    TextView tvProName, tvProUsername, tvProMobile, tvProEmail, tvProClass, tvProValidity;
    String name = null, username = null, mobile = null, mail = null, classes = null;
    ProgressDialog prgs;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        prgs = new ProgressDialog(this);
        prgs.setCancelable(false);
        tvProName = (TextView) findViewById(R.id.tvProName);
        tvProUsername = (TextView) findViewById(R.id.tvProUserName);
        tvProMobile = (TextView) findViewById(R.id.tvProMobile);
        tvProEmail = (TextView) findViewById(R.id.tvProEmail);
        tvProClass = (TextView) findViewById(R.id.tvProClass);
        tvProValidity = (TextView) findViewById(R.id.tvProValidity);
        try{
            ImageView iv = (ImageView) findViewById(R.id.profilePicView);
            Bitmap bm = BitmapFactory.decodeResource(getResources() , R.drawable.img);
            Bitmap b = bm.createScaledBitmap(bm, 250, 250, true);
            Bitmap cirbm = getRoundedBitmap(b, 250);
            iv.setImageBitmap(cirbm);
        }catch(Exception e){
            Toast toast = Toast.makeText(ProfileActivity.this, e.toString(), Toast.LENGTH_LONG);
            toast.setGravity(Gravity.CENTER, 0, 0);
            toast.show();
        }
        prgs.setMessage("Please Wait..");
        prgs.show();
        new FetchData(tvProName, tvProUsername, tvProMobile, tvProEmail, tvProClass, tvProValidity ).execute();
        Button bEdit = (Button) findViewById(R.id.bEdit);
        Button bEditPassword = (Button) findViewById(R.id.bEditPassword);
        bEditPassword.setOnClickListener(this);
        bEdit.setOnClickListener(this);

    }
    Bitmap getRoundedBitmap(Bitmap bitmap, int pixels){
        Bitmap result = null;
        try {
            result = Bitmap.createBitmap(pixels, pixels, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(result);

            int color = 0xff424242;
            Paint paint = new Paint();
            Rect rect = new Rect(0, 0, pixels, pixels);

            paint.setAntiAlias(true);
            canvas.drawARGB(0, 0, 0, 0);
            paint.setColor(color);
            canvas.drawCircle(pixels/2, pixels/2, pixels/2, paint);
            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
            canvas.drawBitmap(bitmap, null, rect, paint);

        } catch (NullPointerException e) {
        } catch (OutOfMemoryError o) {
        }
        return result;
    }

    @Override
    public void onClick(View v) {
        Intent i ;
        switch(v.getId()){
            case R.id.bEdit:
                i = new Intent(ProfileActivity.this, EditActivity.class);
                i.putExtra("name",name);
                i.putExtra("username",username);
                i.putExtra("mail",mail);
                i.putExtra("mobile",mobile);
                i.putExtra("class",classes);
                startActivity(i);
                break;
            case R.id.bEditPassword:
                i = new Intent(ProfileActivity.this, EditPasswordActivity.class);
                startActivity(i);
                break;
        }

    }
    private class FetchData extends AsyncTask <Void, Void, String> {
        TextView tvProName, tvProUsername, tvProMobile, tvProEmail, tvProClass, tvProValidity;
        public FetchData(TextView tvProName,TextView tvProUsername,TextView tvProMobile,TextView tvProEmail,TextView tvProClass,TextView tvProValidity ){
            this.tvProName = tvProName;
            this.tvProUsername = tvProUsername;
            this.tvProMobile = tvProMobile;
            this.tvProEmail = tvProEmail;
            this.tvProClass = tvProClass;
            this.tvProValidity = tvProValidity;
        }

        @Override
        protected String doInBackground(Void... params) {
            try{
                InternalDatabase iDB = new InternalDatabase(ProfileActivity.this);
                iDB.open();
                name = iDB.getUsersName();
                username = iDB.getUsersUserName();
                mobile = iDB.getUsersMobile();
                mail = iDB.getUsersEmail();
                classes = iDB.getUsersClass();
                tvProName.setText(name);
                tvProUsername.setText(username);
                tvProMobile.setTextColor(Color.BLACK);
                tvProMobile.setText(mobile);
                tvProEmail.setTextColor(Color.BLACK);
                tvProEmail.setText(mail);
                tvProClass.setTextColor(Color.BLACK);
                tvProClass.setText(classes);
                String vali = iDB.getUsersValidity();
                if(vali.equals("0")){
                    tvProValidity.setVisibility(View.VISIBLE);
                }
                iDB.close();
                return null;
            }catch (Exception e){
                return e.toString();
            }
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            prgs.dismiss();
            if(s != null){
                Toast toast = Toast.makeText(ProfileActivity.this, s, Toast.LENGTH_LONG);
                toast.setGravity(Gravity.CENTER, 0, 0);
                toast.show();
            }
        }
    }
}
