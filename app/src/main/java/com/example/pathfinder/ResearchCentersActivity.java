package com.example.pathfinder;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.util.TwoLineList;

import java.util.ArrayList;
import java.util.List;

public class ResearchCentersActivity extends Activity {

    private Spinner categorySpinner;
    private EditText keyword;
    private ListView results;
    private final List<String> urls = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_research_centers);
        categorySpinner = findViewById(R.id.category_spinner);
        keyword = findViewById(R.id.keyword);
        results = findViewById(R.id.results);

        List<String> categories = new ArrayList<>();
        categories.add(getString(R.string.any_category));
        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.RESEARCH_CATEGORIES);
        while (cursor.moveToNext()) categories.add(cursor.getString(0));
        cursor.close();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);

        findViewById(R.id.show_btn).setOnClickListener(v -> showCenters());
        results.setOnItemClickListener((parent, view, position, id) -> {
            String url = urls.get(position);
            if (url == null || url.isEmpty()) Toast.makeText(this, R.string.no_website, Toast.LENGTH_SHORT).show();
            else startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        });
        showCenters();
    }

    private void showCenters() {
        String category = categorySpinner.getSelectedItemPosition() == 0 ? "" : categorySpinner.getSelectedItem().toString();
        String word = keyword.getText().toString().trim();
        String pattern = !word.isEmpty() ? "%" + word + "%" : category.isEmpty() ? "%" : "";

        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.Q14, category, pattern);
        Toast.makeText(this, getString(R.string.row_count, cursor.getCount()), Toast.LENGTH_SHORT).show();
        urls.clear();
        while (cursor.moveToNext()) urls.add(cursor.getString(2));
        cursor.moveToPosition(-1);
        TwoLineList.show(this, results, cursor, 0, 1);
    }
}
