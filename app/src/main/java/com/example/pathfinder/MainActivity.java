package com.example.pathfinder;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        getActionBar().setElevation(0); // title bar and red header read as one block

        // The search box hands its text to the Search screen
        EditText search = findViewById(R.id.home_search);
        search.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_SEARCH) return false;
            startActivity(new Intent(this, SearchActivity.class).putExtra(SearchActivity.EXTRA_KEYWORD, v.getText().toString()));
            return true;
        });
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
