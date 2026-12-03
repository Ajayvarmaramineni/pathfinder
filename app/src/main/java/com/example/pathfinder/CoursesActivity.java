package com.example.pathfinder;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.util.TwoLineList;
import com.example.pathfinder.util.Ui;

import java.util.List;

public class CoursesActivity extends Activity {

    private List<String[]> courses;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_courses);
        ListView list = findViewById(R.id.list);
        DBOperator db = DBOperator.getInstance(this);

        list.setOnItemClickListener((parent, view, position, id) -> startActivity(new Intent(this, CourseActivity.class)
                .putExtra(CourseActivity.EXTRA_CODE, courses.get(position)[0])));
        // Q20: the subject's own courses and the ones cross-listed into it
        Ui.pick(findViewById(R.id.subject), Ui.column(db.execQuery(SQLCommand.SUBJECTS)),
                subject -> courses = TwoLineList.show(this, list, db.execQuery(SQLCommand.Q20, subject), 1, 0, 2, 3));
    }
}
