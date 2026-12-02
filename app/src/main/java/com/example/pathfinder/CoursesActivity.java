package com.example.pathfinder;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.view.TableView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CoursesActivity extends Activity {

    private Spinner subjectSpinner;
    private EditText courseInput;
    private HorizontalScrollView results;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_courses);

        subjectSpinner = findViewById(R.id.subject_spinner);
        courseInput = findViewById(R.id.course_input);
        results = findViewById(R.id.results);

        loadSubjects();

        findViewById(R.id.show_subject_courses_btn).setOnClickListener(v -> showSubjectCourses());
        findViewById(R.id.course_detail_btn).setOnClickListener(v -> showCourseDetails());
    }

    private void loadSubjects() {
        Cursor c = DBOperator.getInstance(this).execQuery(SQLCommand.SUBJECTS);
        List<String> list = new ArrayList<>();
        while (c.moveToNext()) {
            list.add(c.getString(0));
        }
        c.close();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, list);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        subjectSpinner.setAdapter(adapter);
    }

    private void showSubjectCourses() {
        if (subjectSpinner.getSelectedItem() == null) return;
        String subject = subjectSpinner.getSelectedItem().toString();
        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.Q20, subject);
        Toast.makeText(this, getString(R.string.row_count, cursor.getCount()), Toast.LENGTH_SHORT).show();
        results.removeAllViews();
        results.addView(new TableView(this, cursor));
    }

    private void showCourseDetails() {
        String code = courseInput.getText().toString().trim().toUpperCase(Locale.ROOT);
        if (code.isEmpty()) return;
        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.Q5, code);
        Toast.makeText(this, getString(R.string.row_count, cursor.getCount()), Toast.LENGTH_SHORT).show();
        results.removeAllViews();
        results.addView(new TableView(this, cursor));
    }
}
