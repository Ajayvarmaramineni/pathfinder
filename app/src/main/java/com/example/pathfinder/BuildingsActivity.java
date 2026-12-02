package com.example.pathfinder;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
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

        // Address, Directions and More Info
        Cursor detail = DBOperator.getInstance(this).execQuery(SQLCommand.BUILDING_DETAIL, buildingName);
        detail.moveToFirst();
        String address = detail.getString(0), url = detail.getString(1);
        detail.close();
        boolean noAddress = address == null || address.trim().isEmpty();
        addressView.setText(noAddress ? getString(R.string.no_address_available) : getString(R.string.building_address_label, address));
        // Without an address, Maps searches for the building name at WPI
        String place = noAddress ? buildingName + ", WPI, Worcester, MA" : address;
        findViewById(R.id.directions_btn).setOnClickListener(v ->
                openLink("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(place)));
        View moreInfo = findViewById(R.id.more_info_btn);
        moreInfo.setVisibility(url == null ? View.GONE : View.VISIBLE);
        moreInfo.setOnClickListener(v -> openLink(url));

        // Q18: What is inside selected building
        Cursor q18Cursor = DBOperator.getInstance(this).execQuery(SQLCommand.Q18, buildingName);
        Toast.makeText(this, getString(R.string.row_count, q18Cursor.getCount()), Toast.LENGTH_SHORT).show();
        resultsView.removeAllViews();
        resultsView.addView(new TableView(this, q18Cursor));
    }

    // Opens Google Maps or the building's web page in the phone's own apps
    private void openLink(String link) {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(link)));
    }
}
