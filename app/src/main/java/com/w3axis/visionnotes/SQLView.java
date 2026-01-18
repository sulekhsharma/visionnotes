package com.w3axis.visionnotes;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

public class SQLView extends Activity{

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // TODO Auto-generated method stub
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sqlview);
        ListView lv = (ListView) findViewById(R.id.lv);
        InternalDatabase info = new InternalDatabase(this);
        info.open();
        String[][] data = info.getSubData();
        info.close();
        lv.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,data));
    }


}
