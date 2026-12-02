package com.example.pathfinder;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.util.TwoLineList;

import java.util.ArrayList;
import java.util.List;

public class ProjectCentersActivity extends Activity {

    private static final String[] VALUE_LISTS = {SQLCommand.TERMS, SQLCommand.REGIONS, SQLCommand.DIRECTORS};
    private static final String[] QUERIES = {SQLCommand.Q9, SQLCommand.Q10, SQLCommand.Q12};

    private Spinner modeSpinner;
    private Spinner valueSpinner;
    private ListView results;
    private List<String> centers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_centers);
        modeSpinner = findViewById(R.id.mode_spinner);
        valueSpinner = findViewById(R.id.value_spinner);
        results = findViewById(R.id.results);

        modeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                fillValues(VALUE_LISTS[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        findViewById(R.id.show_btn).setOnClickListener(v -> showCenters());
        findViewById(R.id.chart_btn).setOnClickListener(v -> startActivity(new Intent(this, ChartActivity.class)));
        results.setOnItemClickListener((parent, view, position, id) ->
                startActivity(new Intent(this, CenterDirectorsActivity.class)
                        .putExtra(CenterDirectorsActivity.EXTRA_CENTER, centers.get(position))));
    }

    private void fillValues(String sql) {
        List<String> values = new ArrayList<>();
        Cursor cursor = DBOperator.getInstance(this).execQuery(sql);
        while (cursor.moveToNext()) values.add(cursor.getString(0));
        cursor.close();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, values);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        valueSpinner.setAdapter(adapter);
    }

    private void showCenters() {
        Object value = valueSpinner.getSelectedItem();
        if (value == null) {
            Toast.makeText(this, R.string.choose_value, Toast.LENGTH_SHORT).show();
            return;
        }
        Cursor cursor = DBOperator.getInstance(this).execQuery(QUERIES[modeSpinner.getSelectedItemPosition()], value.toString());
        Toast.makeText(this, getString(R.string.row_count, cursor.getCount()), Toast.LENGTH_SHORT).show();
        centers = TwoLineList.show(this, results, cursor);
    }
}
