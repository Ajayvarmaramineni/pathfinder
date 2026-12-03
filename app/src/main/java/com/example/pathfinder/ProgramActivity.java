package com.example.pathfinder;

import android.app.Activity;
import android.content.Intent;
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

// One program: what it is, then the courses for each requirement (Q1); a course opens its detail
public class ProgramActivity extends Activity {

    public static final String EXTRA_PROGRAM = "program";

    private List<String[]> courses;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        String name = getIntent().getStringExtra(EXTRA_PROGRAM);
        ListView list = findViewById(R.id.list);
        View header = getLayoutInflater().inflate(R.layout.header_program, list, false);
        list.addHeaderView(header, null, false);

        DBOperator db = DBOperator.getInstance(this);
        Cursor detail = db.execQuery(SQLCommand.PROGRAM_DETAIL, name);
        detail.moveToFirst();
        ((TextView) header.findViewById(R.id.name)).setText(name);
        ((TextView) header.findViewById(R.id.meta)).setText(Ui.join(" · ", detail.getString(0), detail.getString(1)));
        Ui.text(header.findViewById(R.id.description), detail.getString(2));
        String link = detail.getString(3);
        header.findViewById(R.id.more_info_btn).setOnClickListener(v -> Ui.open(this, link));
        detail.close();

        list.setOnItemClickListener((parent, view, position, id) -> startActivity(new Intent(this, CourseActivity.class)
                .putExtra(CourseActivity.EXTRA_CODE, courses.get(position - 1)[3])));
        courses = TwoLineList.show(this, list, db.execQuery(SQLCommand.Q1, name), 4, 3, 1);
        if (courses.isEmpty()) ((TextView) header.findViewById(R.id.heading)).setText(R.string.no_requirements);
    }
}
