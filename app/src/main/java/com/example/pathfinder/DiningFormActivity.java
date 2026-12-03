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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Add a dining spot, or edit / delete the one whose id is passed in
public class DiningFormActivity extends Activity {

    public static final String EXTRA_DINING_ID = "dining_id";

    private EditText editName;
    private Spinner buildingDropdown;
    private EditText editDescription;
    private EditText editWebsite;
    private Button btnPickDate;

    private int diningId;
    private LocalDate lastVerified = LocalDate.now();
    private final List<Integer> locationIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dining_form);
        editName = findViewById(R.id.edit_dining_name);
        buildingDropdown = findViewById(R.id.building_dropdown);
        editDescription = findViewById(R.id.edit_dining_description);
        editWebsite = findViewById(R.id.edit_dining_website);
        btnPickDate = findViewById(R.id.btn_pick_date);
        Button btnDelete = findViewById(R.id.btn_delete_dining);

        // Building names in the Spinner, their location_ids at the same positions
        List<String> names = new ArrayList<>();
        Cursor locations = DBOperator.getInstance(this).execQuery(SQLCommand.LOCATIONS);
        while (locations.moveToNext()) {
            locationIds.add(locations.getInt(0));
            names.add(locations.getString(1));
        }
        locations.close();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        buildingDropdown.setAdapter(adapter);

        diningId = getIntent().getIntExtra(EXTRA_DINING_ID, -1);
        if (diningId != -1) {
            setTitle(R.string.dining_form_title_edit);
            btnDelete.setVisibility(View.VISIBLE);
            Cursor spot = DBOperator.getInstance(this).execQuery(SQLCommand.DINING_SPOT, String.valueOf(diningId));
            spot.moveToFirst();
            editName.setText(spot.getString(0));
            buildingDropdown.setSelection(locationIds.indexOf(spot.getInt(1)));
            editDescription.setText(spot.getString(2));
            editWebsite.setText(spot.getString(3));
            lastVerified = LocalDate.parse(spot.getString(4)); // stored as yyyy-MM-dd (CHECK in the table)
            spot.close();
        }
        btnPickDate.setText(lastVerified.toString());

        btnPickDate.setOnClickListener(v -> new DatePickerDialog(this, (view, year, month, day) -> {
            lastVerified = LocalDate.of(year, month + 1, day);
            btnPickDate.setText(lastVerified.toString());
        }, lastVerified.getYear(), lastVerified.getMonthValue() - 1, lastVerified.getDayOfMonth()).show());
        findViewById(R.id.btn_save_dining).setOnClickListener(v -> saveDining());
        btnDelete.setOnClickListener(v -> confirmDelete());
        findViewById(R.id.btn_cancel_dining).setOnClickListener(v -> finish());
    }

    private void saveDining() {
        String name = editName.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, R.string.error_name_required, Toast.LENGTH_SHORT).show();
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
        int locationId = locationIds.get(buildingDropdown.getSelectedItemPosition());

        try {
            if (diningId == -1) {
                DBOperator.getInstance(this).execSQL(SQLCommand.INSERT_DINING,
                        name, locationId, description, website, lastVerified.toString());
                Toast.makeText(this, R.string.dining_added_success, Toast.LENGTH_SHORT).show();
            } else {
                DBOperator.getInstance(this).execSQL(SQLCommand.UPDATE_DINING,
                        name, locationId, description, website, lastVerified.toString(), diningId);
                Toast.makeText(this, R.string.dining_updated_success, Toast.LENGTH_SHORT).show();
            }
        } catch (SQLiteConstraintException e) { // UNIQUE (name, location_id)
            Toast.makeText(this, R.string.error_duplicate_dining, Toast.LENGTH_SHORT).show();
            return;
        }
        finish();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(R.string.confirm_delete_message)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    DBOperator.getInstance(this).execSQL(SQLCommand.DELETE_DINING, diningId);
                    Toast.makeText(this, R.string.dining_deleted_success, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
