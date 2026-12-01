package com.example.pathfinder;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.view.TableView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProgramsActivity extends Activity {

    private Spinner deptSpinner;
    private Spinner progSpinner;
    private EditText courseInput;
    private HorizontalScrollView results;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_programs);

        deptSpinner = findViewById(R.id.department_spinner);
        progSpinner = findViewById(R.id.program_spinner);
        courseInput = findViewById(R.id.course_input);
        results = findViewById(R.id.results);

        loadDepartments();

        deptSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String dept = deptSpinner.getSelectedItem().toString();
                loadPrograms(dept);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        findViewById(R.id.show_dept_programs_btn).setOnClickListener(v -> showDepartmentPrograms());
        findViewById(R.id.show_reqs_btn).setOnClickListener(v -> showProgramRequirements());
        findViewById(R.id.course_detail_btn).setOnClickListener(v -> showCourseDetails());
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

    private void loadPrograms(String deptName) {
        Cursor c = DBOperator.getInstance(this).execQuery(SQLCommand.Q8, new String[]{deptName});
        List<String> list = new ArrayList<>();
        while (c.moveToNext()) {
            list.add(c.getString(0)); // program name
        }
        c.close();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, list);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        progSpinner.setAdapter(adapter);
    }

    private void showDepartmentPrograms() {
        if (deptSpinner.getSelectedItem() == null) return;
        String dept = deptSpinner.getSelectedItem().toString();
        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.Q8, new String[]{dept});
        Toast.makeText(this, getString(R.string.row_count, cursor.getCount()), Toast.LENGTH_SHORT).show();
        results.removeAllViews();
        results.addView(new TableView(this, cursor));
    }

    private void showProgramRequirements() {
        if (progSpinner.getSelectedItem() == null) return;
        String prog = progSpinner.getSelectedItem().toString();
        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.Q1, new String[]{prog});
        Toast.makeText(this, getString(R.string.row_count, cursor.getCount()), Toast.LENGTH_SHORT).show();
        results.removeAllViews();
        results.addView(new TableView(this, cursor));
    }

    private void showCourseDetails() {
        String code = courseInput.getText().toString().trim().toUpperCase(Locale.ROOT);
        if (code.isEmpty()) return;
        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.Q5, new String[]{code});
        Toast.makeText(this, getString(R.string.row_count, cursor.getCount()), Toast.LENGTH_SHORT).show();
        results.removeAllViews();
        results.addView(new TableView(this, cursor));
    }
}
