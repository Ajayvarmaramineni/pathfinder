package com.example.pathfinder;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.TypefaceSpan;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // The photo runs up under the status bar; the tiles stop above the navigation bar
        findViewById(R.id.home).setOnApplyWindowInsetsListener((home, insets) -> {
            home.setPadding(0, 0, 0, insets.getSystemWindowInsetBottom());
            return insets;
        });

        // The search box hands its text to the Search screen
        EditText search = findViewById(R.id.home_search);
        search.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_SEARCH) return false;
            startActivity(new Intent(this, SearchActivity.class).putExtra(SearchActivity.EXTRA_KEYWORD, v.getText().toString()));
            return true;
        });

        // Each tile's second line, counted from the database
        Cursor c = DBOperator.getInstance(this).execQuery(SQLCommand.HOME_COUNTS);
        c.moveToFirst();
        addLine(R.id.programs_btn, getString(R.string.n_programs, c.getInt(0)));
        addLine(R.id.courses_btn, getString(R.string.n_courses, c.getInt(1)));
        addLine(R.id.faculty_btn, getString(R.string.n_faculty, c.getInt(2)));
        addLine(R.id.offices_btn, getString(R.string.n_offices, c.getInt(3)));
        addLine(R.id.buildings_btn, getString(R.string.n_buildings, c.getInt(4)));
        addLine(R.id.housing_dining_btn, getString(R.string.n_halls_dining, c.getInt(5), c.getInt(6)));
        addLine(R.id.project_centers_btn, getString(R.string.n_centers, c.getInt(7)));
        addLine(R.id.research_centers_btn, getString(R.string.n_centers, c.getInt(8)));
        addLine(R.id.search_btn, getString(R.string.find_anything));
        addLine(R.id.reports_btn, getString(R.string.charts_stats));
        c.close();
    }

    // Puts a smaller, regular-weight grey line under a tile's name
    private void addLine(int tile, String line) {
        Button button = findViewById(tile);
        SpannableString small = new SpannableString(line);
        for (Object span : new Object[]{new RelativeSizeSpan(0.85f), new TypefaceSpan("sans-serif"),
                new ForegroundColorSpan(getColor(R.color.text_grey))})
            small.setSpan(span, 0, line.length(), 0);
        button.setText(TextUtils.concat(button.getText(), "\n", small));
    }

    // Every home tile calls this
    public void open(View tile) {
        int id = tile.getId();
        if (id == R.id.programs_btn) startActivity(new Intent(this, ProgramsActivity.class));
        else if (id == R.id.courses_btn) startActivity(new Intent(this, CoursesActivity.class));
        else if (id == R.id.faculty_btn) startActivity(new Intent(this, FacultyActivity.class));
        else if (id == R.id.offices_btn) startActivity(new Intent(this, OfficesActivity.class));
        else if (id == R.id.buildings_btn) startActivity(new Intent(this, BuildingsActivity.class));
        else if (id == R.id.housing_dining_btn) startActivity(new Intent(this, HousingDiningActivity.class));
        else if (id == R.id.project_centers_btn) startActivity(new Intent(this, ProjectCentersActivity.class));
        else if (id == R.id.research_centers_btn) startActivity(new Intent(this, ResearchCentersActivity.class));
        else if (id == R.id.search_btn) startActivity(new Intent(this, SearchActivity.class));
        else if (id == R.id.reports_btn) startActivity(new Intent(this, ReportsActivity.class));
    }
}
