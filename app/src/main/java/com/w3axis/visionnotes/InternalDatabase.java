package com.w3axis.visionnotes;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

public class InternalDatabase {

    public static final String KEY_UID = "userid";
    public static final String KEY_NAME = "name";
    public static final String KEY_MOBILE = "mobile";
    public static final String KEY_CLASS = "class";
    public static final String KEY_USERNAME = "username";
    public static final String KEY_EMAIL = "email";
    public static final String KEY_EMAIL_VALID = "email_valid";

    public static final String SUB_ID = "subject_id";
    public static final String SUB_CLASS = "class";
    public static final String SUB_SUBJECT = "subject";
    public static final String SUB_COURSE = "course";

    public static final String CHAP_ID = "chapter_id";
    public static final String  CHAP_NAME= "chapter_name";


    private static final String DATABASE_NAME = "ProfileData";
    private static final String DATABASE_TABLE = "ProfileTable";
    private static final String SUBJECT_TABLE = "SubjectTable";
    private static final String CHAPTER_TABLE = "ChapterTable";
    private static final int DATABASE_VERSION = 1;

    private DbHelper ourHelper;
    private final Context ourContext;
    private SQLiteDatabase ourDatabase;

    private static class DbHelper extends SQLiteOpenHelper {

        public DbHelper(Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
            // TODO Auto-generated constructor stub
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            // TODO Auto-generated method stub

            db.execSQL("create table " + DATABASE_TABLE + " ("
                    + KEY_UID + " integer, "
                    + KEY_NAME + " text, "
                    + KEY_MOBILE + " BIGINT, "
                    + KEY_CLASS + " integer, "
                    + KEY_USERNAME + " text, "
                    + KEY_EMAIL + " text, "
                    + KEY_EMAIL_VALID + " integer);");
            db.execSQL("create table " + SUBJECT_TABLE + " ("
                    + SUB_ID + " integer primary key, "
                    + SUB_CLASS + " integer, "
                    + SUB_SUBJECT + " String, "
                    + SUB_COURSE + " String );");
            db.execSQL("create table " + CHAPTER_TABLE + " ("
                    + CHAP_ID + " integer primary key, "
                    + SUB_ID + " integer, "
                    + CHAP_NAME + " String, "
                    + " foreign key(" + SUB_ID
                    + ") REFERENCES " + SUBJECT_TABLE + "(" + SUB_ID + "));");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            // TODO Auto-generated method stub
            /*db.execSQL("DROP TABLE IF EXITS " + DATABASE_TABLE);
            onCreate(db);*/
        }

    }

    public InternalDatabase(Context c) {
        ourContext = c;
    }

    public InternalDatabase open() throws SQLException {
        ourHelper = new DbHelper(ourContext);
        ourDatabase = ourHelper.getWritableDatabase();
        return this;
    }

    public void close() {
        ourHelper.close();
    }

    public long insertUsersTable(int uid, String name, long mobile, int classes, String username, String email, String email_valid) {
        // TODO Auto-generated method stub
        ContentValues cv = new ContentValues();
        cv.put(KEY_UID, uid);
        cv.put(KEY_NAME, name);
        cv.put(KEY_MOBILE, mobile);
        cv.put(KEY_CLASS, classes);
        cv.put(KEY_USERNAME, username);
        cv.put(KEY_EMAIL, email);
        cv.put(KEY_EMAIL_VALID, email_valid);
        return ourDatabase.insert(DATABASE_TABLE, null, cv);
    }

    public long insertSubTable(int sub_id, int classes, String subject, String course) {
        // TODO Auto-generated method stub
        ContentValues cv = new ContentValues();
        cv.put(SUB_ID, sub_id);
        cv.put(SUB_CLASS, classes);
        cv.put(SUB_SUBJECT, subject);
        cv.put(SUB_COURSE, course);
        return ourDatabase.insert(SUBJECT_TABLE, null, cv);
    }

    public long insertChapTable(int chap_id, int sub_id, String name) {
        // TODO Auto-generated method stub
        ContentValues cv = new ContentValues();
        cv.put(CHAP_ID, chap_id);
        cv.put(SUB_ID, sub_id);
        cv.put(CHAP_NAME, name);
        return ourDatabase.insert(CHAPTER_TABLE, null, cv);
    }

    //All data
    public String[][] getUsersData() throws SQLException {
        // TODO Auto-generated method stub
        Cursor mCount= ourDatabase.rawQuery("select count(*) from " + DATABASE_TABLE, null);
        mCount.moveToFirst();
        int count= mCount.getInt(0);
        mCount.close();
        String[] columns = new String[] { KEY_UID, KEY_NAME, KEY_MOBILE, KEY_CLASS, KEY_USERNAME, KEY_EMAIL, KEY_EMAIL_VALID };
        Cursor c = ourDatabase.query(DATABASE_TABLE, columns, null, null, null,
                null, null);
        String[][] result = new String[count][7];
        int i = 0;
        int iUid = c.getColumnIndex(KEY_UID);
        int iName = c.getColumnIndex(KEY_NAME);
        int iMobile = c.getColumnIndex(KEY_MOBILE);
        int iClass = c.getColumnIndex(KEY_CLASS);
        int iUserName = c.getColumnIndex(KEY_USERNAME);
        int iEmail = c.getColumnIndex(KEY_EMAIL);
        int iEmailVal = c.getColumnIndex(KEY_EMAIL_VALID);
        for (c.moveToFirst(); !c.isAfterLast() && i < count; c.moveToNext()) {
            int j = 0;
            result[i][j] = String.valueOf(c.getInt(iUid));
            j++;
            result[i][j] = c.getString(iName);
            j++;
            result[i][j] = String.valueOf(c.getLong(iMobile));
            j++;
            result[i][j] = String.valueOf(c.getInt(iClass));
            j++;
            result[i][j] = c.getString(iUserName);
            j++;
            result[i][j] = c.getString(iEmail);
            j++;
            result[i][j] = String.valueOf(c.getInt(iEmailVal));
            i++;
        }
        return result;
    }

    public String[][] getSubData() throws SQLException {
        // TODO Auto-generated method stub
        Cursor mCount= ourDatabase.rawQuery("select count(*) from " + SUBJECT_TABLE, null);
        mCount.moveToFirst();
        int count= mCount.getInt(0);
        mCount.close();
        String[] columns = new String[]{SUB_ID, SUB_CLASS, SUB_SUBJECT, SUB_COURSE};
        Cursor c = ourDatabase.query(SUBJECT_TABLE, columns, null, null, null,
                null, null);
        String[][] result = new String[count][4];
        int iID = c.getColumnIndex(SUB_ID);
        int iClass = c.getColumnIndex(SUB_CLASS);
        int iSub = c.getColumnIndex(SUB_SUBJECT);
        int iCourse = c.getColumnIndex(SUB_COURSE);
        int i = 0;
        for (c.moveToFirst(); !c.isAfterLast() && i < count; c.moveToNext()) {
            int j = 0;
            result[i][j] = String.valueOf(c.getInt(iID));
            j++;
            result[i][j] = String.valueOf(c.getInt(iClass));
            j++;
            result[i][j] = c.getString(iSub);
            j++;
            result[i][j] = c.getString(iCourse);

            i++;
        }
        return result;
    }

    public String[][] getChapData() throws SQLException {
        // TODO Auto-generated method stub
        Cursor mCount= ourDatabase.rawQuery("select count(*) from " + SUBJECT_TABLE, null);
        mCount.moveToFirst();
        int count= mCount.getInt(0);
        mCount.close();
        String[] columns = new String[]{CHAP_ID, SUB_ID,CHAP_NAME};
        Cursor c = ourDatabase.query(CHAPTER_TABLE, columns, null, null, null,
                null, null);
        String result[][] =new String[count][3];
        int cID = c.getColumnIndex(CHAP_ID);
        int cSUB_ID = c.getColumnIndex(SUB_ID);
        int cName = c.getColumnIndex(CHAP_NAME);
        int i = 0,j = 0;
        for (c.moveToFirst(); !c.isAfterLast() && i < count; c.moveToNext()) {
            j = 0;
            result[i][j] = String.valueOf(c.getInt(cID));
            j++;
            result[i][j] = String.valueOf(c.getInt(cSUB_ID));
            j++;
            result[i][j] = c.getString(cName);

            i++;
        }
        return result;
    }


    //Individual users data
    public String getUsersId() throws SQLException {
        // TODO Auto-generated method stub
   //     String[] columns = new String[] { KEY_UID };
        Cursor c = ourDatabase.rawQuery("SELECT " + KEY_UID + " FROM " + DATABASE_TABLE + " LIMIT 1", null);
        if (c.moveToFirst()) {
            String uid = String.valueOf(c.getInt(c.getColumnIndex(KEY_UID)));
            return uid;
        }
        return null;
    }
    public String getUsersName() throws SQLException {
        // TODO Auto-generated method stub
     //   String[] columns = new String[] { KEY_USERNAME };
        Cursor c = ourDatabase.rawQuery("SELECT " + KEY_NAME + " FROM " + DATABASE_TABLE + " LIMIT 1", null);
        if (c.moveToFirst()) {
            String userName = c.getString(c.getColumnIndex(KEY_NAME));
            return userName;
        }
        return null;
    }
    public String getUsersMobile() throws SQLException {
        // TODO Auto-generated method stub
        //String[] columns = new String[] { KEY_MOBILE };
        Cursor c = ourDatabase.rawQuery("SELECT " + KEY_MOBILE + " FROM " + DATABASE_TABLE + " LIMIT 1", null);
        if (c.moveToFirst()) {

            String mobile = String.valueOf(c.getLong(c.getColumnIndex(KEY_MOBILE)));
            return mobile;
        }
        return null;
    }
    public String getUsersClass() throws SQLException {
        // TODO Auto-generated method stub
   //     String[] columns = new String[] {  KEY_CLASS };
        Cursor c = ourDatabase.rawQuery("SELECT " + KEY_CLASS + " FROM " + DATABASE_TABLE + " LIMIT 1", null);
        if (c.moveToFirst()) {
            String classes = String.valueOf(c.getInt(c.getColumnIndex(KEY_CLASS)));
            return classes;
        }
        return null;
    }
    public String getUsersUserName() throws SQLException {
        // TODO Auto-generated method stub
    //    String[] columns = new String[] { KEY_USERNAME };
        Cursor c = ourDatabase.rawQuery("SELECT " + KEY_USERNAME + " FROM " + DATABASE_TABLE + " LIMIT 1", null);
        if (c.moveToFirst()) {
            String name = c.getString(c.getColumnIndex(KEY_USERNAME));
            return name;
        }
        return null;
    }
    public String getUsersEmail() throws SQLException {
        // TODO Auto-generated method stub
     //   String[] columns = new String[] { KEY_EMAIL };
        Cursor c = ourDatabase.rawQuery("SELECT " + KEY_EMAIL + " FROM " + DATABASE_TABLE + " LIMIT 1", null);
        if (c.moveToFirst()) {
            String mail = c.getString(c.getColumnIndex(KEY_EMAIL));
            return mail;
        }
        return null;
    }
    public String getUsersValidity() throws SQLException {
        // TODO Auto-generated method stub
    //    String[] columns = new String[] { KEY_UID, KEY_NAME, KEY_MOBILE, KEY_CLASS, KEY_USERNAME, KEY_EMAIL, KEY_EMAIL_VALID };
        Cursor c = ourDatabase.rawQuery("SELECT " + KEY_EMAIL_VALID + " FROM " + DATABASE_TABLE + " LIMIT 1", null);
        if (c.moveToFirst()) {
            String validity = String.valueOf(c.getInt(c.getColumnIndex(KEY_EMAIL_VALID)));
            return validity;
        }
        return null;
    }

    //all subjects name
    public String[] getSubName(int classes) throws SQLException {
        // TODO Auto-generated method stub
        String[] columns = new String[]{SUB_SUBJECT};
        Cursor c = ourDatabase.query(SUBJECT_TABLE, columns, SUB_CLASS + "=" + classes, null, null,
                null, null);
        String[] result = new String[10];

        int iSub = c.getColumnIndex(SUB_SUBJECT);
        int i = 0;
        for (c.moveToFirst(); !c.isAfterLast(); c.moveToNext(), i++) {
            result[i] = c.getString(iSub);

        }
        return result;
    }

    //individual chapters name
    public String[] getChapName(int sub_id) throws SQLException {
        // TODO Auto-generated method stub
        String[] columns = new String[]{CHAP_NAME};
        Cursor c = ourDatabase.query(CHAPTER_TABLE, columns, SUB_ID + "=" + sub_id, null, null,
                null, null);
        String[] result = new String[15];

        int iSub = c.getColumnIndex(SUB_SUBJECT);
        int i = 0;
        for (c.moveToFirst(); !c.isAfterLast(); c.moveToNext(), i++) {
            result[i] = c.getString(iSub);

        }
        return result;
    }


    public void updateEntry(int uid, String name, long mobile, int classes, String email, int email_valid) throws SQLException {
        // TODO Auto-generated method stub
        ContentValues cvUpdate = new ContentValues();
        cvUpdate.put(KEY_NAME, name);
        cvUpdate.put(KEY_MOBILE, mobile);
        cvUpdate.put(KEY_CLASS, classes);
        cvUpdate.put(KEY_EMAIL, email);
        cvUpdate.put(KEY_EMAIL_VALID, email_valid);
        ourDatabase.update(DATABASE_TABLE, cvUpdate, KEY_UID + "=" + uid,
                null);
    }

    public void deleteUsersEntry() throws SQLException {
        // TODO Auto-generated method stub
        ourDatabase.delete(DATABASE_TABLE, null, null);
    }
    public void deleteSubjectsEntry() throws SQLException {
        // TODO Auto-generated method stub
        ourDatabase.delete(SUBJECT_TABLE, null, null);
    }
    public void deleteChapterEntry() throws SQLException {
        // TODO Auto-generated method stub
        ourDatabase.delete(CHAPTER_TABLE, null, null);
    }
}