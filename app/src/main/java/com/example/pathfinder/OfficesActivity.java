package com.example.pathfinder;

import android.app.Activity;
import android.content.Intent;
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

public class OfficesActivity extends Activity {

    private Spinner categorySpinner;
    private HorizontalScrollView resultsView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offices);

        categorySpinner = findViewById(R.id.category_spinner);
        resultsView = findViewById(R.id.offices_results);

        populateCategorySpinner();

        findViewById(R.id.btn_q6_resources).setOnClickListener(v -> executeQ6());
        findViewById(R.id.btn_q7_offices).setOnClickListener(v -> executeQ7());
        findViewById(R.id.btn_main_menu).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        // Default run Q6 for initial selected item if available
        if (categorySpinner.getAdapter() != null && categorySpinner.getAdapter().getCount() > 0) {
            executeQ6();
        }
    }

    private void populateCategorySpinner() {
        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.RESOURCE_CATEGORIES);
        List<String> categories = new ArrayList<>();
        while (cursor.moveToNext()) {
            categories.add(cursor.getString(0));
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);
    }

    private void executeQ6() {
        if (categorySpinner.getSelectedItem() == null) return;
        String category = categorySpinner.getSelectedItem().toString();
        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.Q6, category);
        Toast.makeText(this, getString(R.string.row_count, cursor.getCount()), Toast.LENGTH_SHORT).show();
        resultsView.removeAllViews();
        resultsView.addView(new TableView(this, cursor));
    }

    private void executeQ7() {
        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.Q7);
        Toast.makeText(this, getString(R.string.row_count, cursor.getCount()), Toast.LENGTH_SHORT).show();
        resultsView.removeAllViews();
        resultsView.addView(new TableView(this, cursor));
    }
}
