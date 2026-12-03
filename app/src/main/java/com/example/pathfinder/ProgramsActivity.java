package com.example.pathfinder;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.Spinner;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.util.TwoLineList;
import com.example.pathfinder.util.Ui;

import java.util.List;

public class ProgramsActivity extends Activity {

    private Spinner department;
    private RadioGroup level;
    private ListView list;
    private List<String[]> programs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_programs);
        department = findViewById(R.id.department_spinner);
        level = findViewById(R.id.level);
        list = findViewById(R.id.list);
        list.setEmptyView(findViewById(android.R.id.empty));

        list.setOnItemClickListener((parent, view, position, id) -> startActivity(new Intent(this, ProgramActivity.class)
                .putExtra(ProgramActivity.EXTRA_PROGRAM, programs.get(position)[0])));
        level.setOnCheckedChangeListener((group, checkedId) -> showPrograms());
        Ui.fill(department, DBOperator.getInstance(this).execQuery(SQLCommand.DEPARTMENTS), value -> showPrograms());
    }

    // Q8: the department's programs at the chosen level
    private void showPrograms() {
        String chosenLevel = findViewById(level.getCheckedRadioButtonId()).getTag().toString();
        programs = TwoLineList.show(this, list, DBOperator.getInstance(this)
                .execQuery(SQLCommand.Q8, department.getSelectedItem().toString(), chosenLevel), 0, 1);
    }
}
