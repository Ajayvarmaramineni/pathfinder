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

// One course (Q5), then the programs whose requirements include it (Q2); a program opens its detail
public class CourseActivity extends Activity {

    public static final String EXTRA_CODE = "code";

    private View header;
    private List<String[]> programs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        String code = getIntent().getStringExtra(EXTRA_CODE);
        ListView list = findViewById(R.id.list);
        header = getLayoutInflater().inflate(R.layout.header_course, list, false);
        list.addHeaderView(header, null, false);

        DBOperator db = DBOperator.getInstance(this);
        Cursor course = db.execQuery(SQLCommand.Q5, code);
        course.moveToFirst();
        ((TextView) header.findViewById(R.id.meta)).setText(Ui.join(" · ", course.getString(0), course.getString(3), course.getString(2)));
        ((TextView) header.findViewById(R.id.name)).setText(course.getString(1));
        Ui.text(header.findViewById(R.id.description), course.getString(4));
        section(R.id.prerequisites_heading, R.id.prerequisites, course.getString(5));
        section(R.id.also_listed_heading, R.id.also_listed, course.getString(6));
        course.close();

        list.setOnItemClickListener((parent, view, position, id) -> startActivity(new Intent(this, ProgramActivity.class)
                .putExtra(ProgramActivity.EXTRA_PROGRAM, programs.get(position - 1)[0])));
        programs = TwoLineList.show(this, list, db.execQuery(SQLCommand.Q2, code), 0, 1, 2);
        if (programs.isEmpty()) ((TextView) header.findViewById(R.id.heading)).setText(R.string.required_by_none);
    }

    // A heading and its text, hidden together when the catalog has nothing for it
    private void section(int headingId, int textId, String text) {
        Ui.text(header.findViewById(textId), text);
        header.findViewById(headingId).setVisibility(header.findViewById(textId).getVisibility());
    }
}
