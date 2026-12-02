package com.example.pathfinder;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.TextView;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.view.TableView;

public class CenterDirectorsActivity extends Activity {

    public static final String EXTRA_CENTER = "center";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_center_directors);
        String center = getIntent().getStringExtra(EXTRA_CENTER);
        ((TextView) findViewById(R.id.center_name)).setText(center);

        DBOperator db = DBOperator.getInstance(this);
        Cursor detail = db.execQuery(SQLCommand.CENTER_DETAIL, center);
        if (detail.moveToFirst()) {
            StringBuilder where = new StringBuilder();
            for (int i = 0; i < 3; i++) {
                String value = detail.getString(i);
                if (value == null || value.isEmpty()) continue;
                if (where.length() > 0) where.append(" - ");
                where.append(value);
            }
            ((TextView) findViewById(R.id.center_where)).setText(where);
            ((TextView) findViewById(R.id.center_description)).setText(detail.getString(3));
            String url = detail.getString(4);
            Button more = findViewById(R.id.more_info_btn);
            if (url == null || url.isEmpty()) more.setVisibility(View.GONE);
            else more.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))));
        }
        detail.close();

        Cursor directors = db.execQuery(SQLCommand.Q11, center);
        TextView heading = findViewById(R.id.directors_heading);
        if (directors.getCount() == 0) heading.setText(R.string.no_directors);
        else heading.setText(getString(R.string.directors_heading, directors.getCount()));
        HorizontalScrollView results = findViewById(R.id.results);
        results.addView(new TableView(this, directors));
    }
}
