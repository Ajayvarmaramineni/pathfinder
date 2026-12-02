package com.example.pathfinder;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DiningFormActivity extends Activity {

    public static final String EXTRA_DINING_ID = "dining_id";
    public static final String EXTRA_NAME = "name";
    public static final String EXTRA_LOCATION_ID = "location_id";
    public static final String EXTRA_DESCRIPTION = "description";
    public static final String EXTRA_WEBSITE = "website_url";
    public static final String EXTRA_LAST_VERIFIED = "last_verified";

    private EditText editName;
    private Spinner buildingDropdown;
    private EditText editDescription;
    private EditText editWebsite;
    private Button btnPickDate;
    private Button btnDelete;

    private int diningId = -1;
    private int selectedYear;
    private int selectedMonth;
    private int selectedDay;
    private final List<LocationItem> locationsList = new ArrayList<>();

    private static class LocationItem {
        final int id;
        final String name;

        LocationItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dining_form);

        editName = findViewById(R.id.edit_dining_name);
        buildingDropdown = findViewById(R.id.building_dropdown);
        editDescription = findViewById(R.id.edit_dining_description);
        editWebsite = findViewById(R.id.edit_dining_website);
        btnPickDate = findViewById(R.id.btn_pick_date);
        btnDelete = findViewById(R.id.btn_delete_dining);

        populateBuildingDropdown();

        // Check if editing
        diningId = getIntent().getIntExtra(EXTRA_DINING_ID, -1);
        int initialLocationId = -1;

        if (diningId != -1) {
            setTitle(R.string.dining_form_title_edit);
            btnDelete.setVisibility(View.VISIBLE);

            editName.setText(getIntent().getStringExtra(EXTRA_NAME));
            editDescription.setText(getIntent().getStringExtra(EXTRA_DESCRIPTION));
            editWebsite.setText(getIntent().getStringExtra(EXTRA_WEBSITE));
            initialLocationId = getIntent().getIntExtra(EXTRA_LOCATION_ID, -1);

            String lastVerified = getIntent().getStringExtra(EXTRA_LAST_VERIFIED);
            if (lastVerified != null && !lastVerified.isEmpty()) {
                parseAndSetDate(lastVerified);
            } else {
                setDefaultDateToday();
            }
        } else {
            btnDelete.setVisibility(View.GONE);
            setDefaultDateToday();
        }

        // Set spinner selection based on locationId
        if (initialLocationId != -1) {
            for (int i = 0; i < locationsList.size(); i++) {
                if (locationsList.get(i).id == initialLocationId) {
                    buildingDropdown.setSelection(i);
                    break;
                }
            }
        }

        btnPickDate.setOnClickListener(v -> showDatePicker());
        findViewById(R.id.btn_save_dining).setOnClickListener(v -> saveDining());
        btnDelete.setOnClickListener(v -> confirmDelete());
        findViewById(R.id.btn_cancel_dining).setOnClickListener(v -> finish());
    }

    private void populateBuildingDropdown() {
        locationsList.clear();
        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.LOCATIONS);
        while (cursor.moveToNext()) {
            locationsList.add(new LocationItem(cursor.getInt(0), cursor.getString(1)));
        }
        cursor.close();

        ArrayAdapter<LocationItem> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, locationsList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        buildingDropdown.setAdapter(adapter);
    }

    private void setDefaultDateToday() {
        Calendar cal = Calendar.getInstance();
        selectedYear = cal.get(Calendar.YEAR);
        selectedMonth = cal.get(Calendar.MONTH);
        selectedDay = cal.get(Calendar.DAY_OF_MONTH);
        updateDateButtonText();
    }

    private void parseAndSetDate(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date date = sdf.parse(dateStr);
            if (date != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(date);
                selectedYear = cal.get(Calendar.YEAR);
                selectedMonth = cal.get(Calendar.MONTH);
                selectedDay = cal.get(Calendar.DAY_OF_MONTH);
                updateDateButtonText();
                return;
            }
        } catch (Exception ignored) {
        }
        setDefaultDateToday();
    }

    private void updateDateButtonText() {
        String formatted = String.format(Locale.US, "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);
        btnPickDate.setText(formatted);
    }

    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    selectedYear = year;
                    selectedMonth = month;
                    selectedDay = dayOfMonth;
                    updateDateButtonText();
                }, selectedYear, selectedMonth, selectedDay);
        dialog.show();
    }

    private void saveDining() {
        String name = editName.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, R.string.error_name_required, Toast.LENGTH_SHORT).show();
            return;
        }

        if (buildingDropdown.getSelectedItem() == null) {
            Toast.makeText(this, R.string.error_building_required, Toast.LENGTH_SHORT).show();
            return;
        }

        // description is NOT NULL in the table; the website is optional and saved as NULL when empty
        String description = editDescription.getText().toString().trim();
        if (description.isEmpty()) {
            Toast.makeText(this, R.string.error_description_required, Toast.LENGTH_SHORT).show();
            return;
        }
        String website = editWebsite.getText().toString().trim();
        if (website.isEmpty()) website = null;

        LocationItem location = (LocationItem) buildingDropdown.getSelectedItem();
        String lastVerified = String.format(Locale.US, "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);

        try {
            if (diningId == -1) {
                DBOperator.getInstance(this).execSQL(SQLCommand.INSERT_DINING,
                        name, location.id, description, website, lastVerified);
                Toast.makeText(this, R.string.dining_added_success, Toast.LENGTH_SHORT).show();
            } else {
                DBOperator.getInstance(this).execSQL(SQLCommand.UPDATE_DINING,
                        name, location.id, description, website, lastVerified, diningId);
                Toast.makeText(this, R.string.dining_updated_success, Toast.LENGTH_SHORT).show();
            }
        } catch (SQLiteConstraintException e) { // UNIQUE (name, location_id)
            Toast.makeText(this, R.string.error_duplicate_dining, Toast.LENGTH_SHORT).show();
            return;
        }

        setResult(RESULT_OK);
        finish();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(R.string.confirm_delete_message)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    DBOperator.getInstance(this).execSQL(SQLCommand.DELETE_DINING, diningId);
                    Toast.makeText(DiningFormActivity.this, R.string.dining_deleted_success, Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
