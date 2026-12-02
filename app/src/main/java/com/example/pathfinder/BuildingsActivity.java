package com.example.pathfinder;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.HorizontalScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.view.TableView;

import java.util.ArrayList;
import java.util.List;

public class BuildingsActivity extends Activity {

    private Spinner buildingSpinner;
    private TextView addressView;
    private HorizontalScrollView resultsView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buildings);

        buildingSpinner = findViewById(R.id.building_spinner);
        addressView = findViewById(R.id.building_address);
        resultsView = findViewById(R.id.building_results);

        populateBuildingSpinner();

        buildingSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateBuildingInfoAndQ18();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        findViewById(R.id.btn_whats_inside).setOnClickListener(v -> updateBuildingInfoAndQ18());
        findViewById(R.id.btn_main_menu).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void populateBuildingSpinner() {
        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.BUILDINGS);
        List<String> buildings = new ArrayList<>();
        while (cursor.moveToNext()) {
            buildings.add(cursor.getString(0));
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, buildings);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        buildingSpinner.setAdapter(adapter);
    }

    private void updateBuildingInfoAndQ18() {
        if (buildingSpinner.getSelectedItem() == null) return;
        String buildingName = buildingSpinner.getSelectedItem().toString();

        // Fetch address
        Cursor addrCursor = DBOperator.getInstance(this).execQuery(
                "SELECT address FROM Location WHERE name = ?", buildingName);
        if (addrCursor.moveToNext()) {
            String address = addrCursor.getString(0);
            if (address != null && !address.trim().isEmpty()) {
                addressView.setText(getString(R.string.building_address_label, address));
            } else {
                addressView.setText(R.string.no_address_available);
            }
        } else {
            addressView.setText("");
        }
        addrCursor.close();

        // Q18: What is inside selected building
        Cursor q18Cursor = DBOperator.getInstance(this).execQuery(SQLCommand.Q18, buildingName);
        Toast.makeText(this, getString(R.string.row_count, q18Cursor.getCount()), Toast.LENGTH_SHORT).show();
        resultsView.removeAllViews();
        resultsView.addView(new TableView(this, q18Cursor));
    }
}
