package com.example.pathfinder;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.util.TwoLineList;
import com.example.pathfinder.util.Ui;

import java.util.List;

public class CenterDirectorsActivity extends Activity {

    public static final String EXTRA_CENTER = "center";

    private List<String[]> directors;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        String center = getIntent().getStringExtra(EXTRA_CENTER);
        ListView list = findViewById(R.id.list);
        View header = getLayoutInflater().inflate(R.layout.header_center, list, false);
        list.addHeaderView(header, null, false);
        ((TextView) header.findViewById(R.id.center_name)).setText(center);

        DBOperator db = DBOperator.getInstance(this);
        Cursor detail = db.execQuery(SQLCommand.CENTER_DETAIL, center);
        if (detail.moveToFirst()) {
            ((TextView) header.findViewById(R.id.center_where)).setText(
                    Ui.join(" · ", detail.getString(0), detail.getString(1), detail.getString(2)));
            Ui.text(header.findViewById(R.id.center_description), detail.getString(3));
            String url = detail.getString(4);
            View more = header.findViewById(R.id.more_info_btn);
            if (url == null || url.isEmpty()) more.setVisibility(View.GONE);
            else more.setOnClickListener(v -> Ui.open(this, url));
        }
        detail.close();

        // Q11: the center's directors; tapping one shows their contact card
        list.setOnItemClickListener((parent, view, position, id) -> FacultyActivity.showCard(this, directors.get(position - 1)[1]));
        directors = TwoLineList.show(this, list, db.execQuery(SQLCommand.Q11, center), c -> TwoLineList.initials(c.getString(1)), 1, 2, 3);
        TextView heading = header.findViewById(R.id.directors_heading);
        if (directors.isEmpty()) heading.setText(R.string.no_directors);
        else heading.setText(getString(R.string.directors_heading, directors.size()));
    }
}
