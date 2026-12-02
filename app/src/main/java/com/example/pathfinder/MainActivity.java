package com.example.pathfinder;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    // Every home button calls this; add an "else if" line here when your screen is ready
    public void open(View button) {
        int id = button.getId();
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
        else Toast.makeText(this, R.string.coming_soon, Toast.LENGTH_SHORT).show();
    }
}