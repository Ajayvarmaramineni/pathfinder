package com.example.pathfinder;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.Spinner;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.util.TwoLineList;
import com.example.pathfinder.util.Ui;

import java.util.List;

public class OfficesActivity extends Activity {

    private RadioGroup mode;
    private Spinner category;
    private ListView list;
    private List<String[]> directory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offices);
        mode = findViewById(R.id.mode);
        category = findViewById(R.id.category_spinner);
        list = findViewById(R.id.list);

        mode.setOnCheckedChangeListener((group, checkedId) -> show());
        Ui.fill(category, DBOperator.getInstance(this).execQuery(SQLCommand.RESOURCE_CATEGORIES), value -> show());
    }

    // Resources: Q6 for the chosen category, with office, building and contact in each row.
    // Directory: Q7, every department and office; tapping one opens its building.
    private void show() {
        boolean resources = mode.getCheckedRadioButtonId() == R.id.resources;
        category.setVisibility(resources ? View.VISIBLE : View.GONE);
        DBOperator db = DBOperator.getInstance(this);
        if (resources) {
            list.setOnItemClickListener(null);
            TwoLineList.show(this, list, db.execQuery(SQLCommand.Q6, category.getSelectedItem().toString()), 0, 1, 2, 3, 4);
        } else {
            list.setOnItemClickListener((parent, view, position, id) -> startActivity(new Intent(this, BuildingActivity.class)
                    .putExtra(BuildingActivity.EXTRA_BUILDING, directory.get(position)[2])));
            directory = TwoLineList.show(this, list, db.execQuery(SQLCommand.Q7),
                    c -> "Office".equals(c.getString(0)) ? R.drawable.ic_business : R.drawable.ic_school, 1, 2);
        }
    }
}
