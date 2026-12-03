package com.example.pathfinder;

import android.app.Activity;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.util.TwoLineList;
import com.example.pathfinder.util.Ui;

import java.util.List;

public class ResearchCentersActivity extends Activity {

    private Spinner categorySpinner;
    private EditText keyword;
    private ListView results;
    private List<String[]> centers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_research_centers);
        categorySpinner = findViewById(R.id.category_spinner);
        keyword = findViewById(R.id.keyword);
        results = findViewById(R.id.results);

        results.setOnItemClickListener((parent, view, position, id) -> {
            String url = centers.get(position)[2];
            if (url == null || url.isEmpty()) Toast.makeText(this, R.string.no_website, Toast.LENGTH_SHORT).show();
            else Ui.open(this, url);
        });
        keyword.setOnEditorActionListener((v, actionId, event) -> {
            showCenters();
            return false; // Done still closes the keyboard
        });
        Ui.fill(categorySpinner, DBOperator.getInstance(this).execQuery(SQLCommand.RESEARCH_CATEGORIES),
                category -> showCenters(), getString(R.string.any_category));
    }

    // Q14: a category, a keyword, or every center when both are empty
    private void showCenters() {
        String category = categorySpinner.getSelectedItemPosition() == 0 ? "" : categorySpinner.getSelectedItem().toString();
        String word = keyword.getText().toString().trim();
        String pattern = !word.isEmpty() ? "%" + word + "%" : category.isEmpty() ? "%" : "";
        centers = TwoLineList.show(this, results, DBOperator.getInstance(this).execQuery(SQLCommand.Q14, category, pattern), 0, 1);
    }
}
