package com.example.pathfinder;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ListView;
import android.widget.RadioGroup;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.util.TwoLineList;
import com.example.pathfinder.util.Ui;

import java.util.List;

public class ProjectCentersActivity extends Activity {

    private static final String[] VALUE_LISTS = {SQLCommand.TERMS, SQLCommand.REGIONS, SQLCommand.DIRECTORS};
    private static final String[] QUERIES = {SQLCommand.Q9, SQLCommand.Q10, SQLCommand.Q12};

    private List<String[]> centers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_centers);
        RadioGroup mode = findViewById(R.id.mode);
        ListView results = findViewById(R.id.results);
        DBOperator db = DBOperator.getInstance(this);

        results.setOnItemClickListener((parent, view, position, id) -> startActivity(new Intent(this, CenterDirectorsActivity.class)
                .putExtra(CenterDirectorsActivity.EXTRA_CENTER, centers.get(position)[0])));
        // Term, region or director fills the picker, and each value picked shows its centers (Q9, Q10 or Q12)
        mode.setOnCheckedChangeListener((group, checkedId) -> {
            int i = group.indexOfChild(group.findViewById(checkedId));
            Ui.pick(findViewById(R.id.value), Ui.column(db.execQuery(VALUE_LISTS[i])),
                    value -> centers = TwoLineList.show(this, results, db.execQuery(QUERIES[i], value)));
        });
        mode.check(R.id.by_term);
    }

    // Charts button in the title bar
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(R.string.charts).setIcon(R.drawable.ic_bar_chart).setIconTintList(ColorStateList.valueOf(Color.WHITE))
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        startActivity(new Intent(this, ChartActivity.class));
        return true;
    }
}
