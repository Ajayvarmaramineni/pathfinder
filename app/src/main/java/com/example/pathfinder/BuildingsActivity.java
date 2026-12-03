package com.example.pathfinder;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.util.TwoLineList;

import java.util.List;

// Every campus building; tapping one opens its photo, address, directions and what is inside
public class BuildingsActivity extends Activity {

    private List<String[]> buildings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        ListView list = findViewById(R.id.list);
        list.setOnItemClickListener((parent, view, position, id) -> startActivity(new Intent(this, BuildingActivity.class)
                .putExtra(BuildingActivity.EXTRA_BUILDING, buildings.get(position)[0])));
        buildings = TwoLineList.show(this, list, DBOperator.getInstance(this).execQuery(SQLCommand.BUILDINGS),
                c -> R.drawable.ic_location_on, 0);
    }
}
