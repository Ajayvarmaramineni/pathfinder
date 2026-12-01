package com.example.pathfinder;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.HorizontalScrollView;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.view.TableView;

import java.util.ArrayList;
import java.util.List;

public class FacultyActivity extends Activity {

    private Spinner deptSpinner;
    private HorizontalScrollView results;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faculty);

        deptSpinner = findViewById(R.id.department_spinner);
        results = findViewById(R.id.results);

        loadDepartments();

        findViewById(R.id.show_faculty_btn).setOnClickListener(v -> showFaculty());
    }

    private void loadDepartments() {
        Cursor c = DBOperator.getInstance(this).execQuery("SELECT name FROM Department ORDER BY name");
        List<String> list = new ArrayList<>();
        while (c.moveToNext()) {
            list.add(c.getString(0));
        }
        c.close();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, list);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        deptSpinner.setAdapter(adapter);
    }

    private void showFaculty() {
        if (deptSpinner.getSelectedItem() == null) return;
        String dept = deptSpinner.getSelectedItem().toString();
        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.Q4, dept);
        Toast.makeText(this, getString(R.string.row_count, cursor.getCount()), Toast.LENGTH_SHORT).show();
        results.removeAllViews();
        results.addView(new TableView(this, cursor));
    }
}
