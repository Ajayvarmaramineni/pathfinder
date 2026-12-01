package com.example.pathfinder;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.view.TableView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HousingDiningActivity extends Activity {

    private static final int REQUEST_DINING_FORM = 101;

    private Spinner housingTypeSpinner;
    private Spinner editDiningSpinner;
    private Button btnQ19Date;
    private HorizontalScrollView resultsView;

    private int q19Year;
    private int q19Month;
    private int q19Day;

    private final List<DiningSpotItem> diningSpotList = new ArrayList<>();

    public static class DiningSpotItem {
        public final int id;
        public final String name;
        public final int locationId;
        public final String description;
        public final String websiteUrl;
        public final String lastVerified;

        public DiningSpotItem(int id, String name, int locationId, String description, String websiteUrl, String lastVerified) {
            this.id = id;
            this.name = name;
            this.locationId = locationId;
            this.description = description;
            this.websiteUrl = websiteUrl;
            this.lastVerified = lastVerified;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_housing_dining);

        housingTypeSpinner = findViewById(R.id.housing_type_spinner);
        editDiningSpinner = findViewById(R.id.edit_dining_spinner);
        btnQ19Date = findViewById(R.id.btn_q19_date);
        resultsView = findViewById(R.id.housing_dining_results);

        populateHousingTypes();
        populateDiningSpinner();
        initDefaultQ19Date();

        findViewById(R.id.btn_q16_halls).setOnClickListener(v -> executeQ16());
        findViewById(R.id.btn_q17_dining).setOnClickListener(v -> executeQ17());
        btnQ19Date.setOnClickListener(v -> showQ19DatePicker());
        findViewById(R.id.btn_q19_unverified).setOnClickListener(v -> executeQ19());

        findViewById(R.id.btn_add_dining).setOnClickListener(v -> {
            Intent intent = new Intent(this, DiningFormActivity.class);
            startActivityForResult(intent, REQUEST_DINING_FORM);
        });

        findViewById(R.id.btn_edit_selected_dining).setOnClickListener(v -> editSelectedDining());
        findViewById(R.id.btn_main_menu).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        // Initial default display: Q16
        executeQ16();
    }

    private void populateHousingTypes() {
        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.HOUSING_TYPES);
        List<String> housingTypes = new ArrayList<>();
        while (cursor.moveToNext()) {
            housingTypes.add(cursor.getString(0));
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, housingTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        housingTypeSpinner.setAdapter(adapter);
    }

    private void populateDiningSpinner() {
        diningSpotList.clear();
        String sql = "SELECT dining_id, name, location_id, description, website_url, last_verified FROM DiningLocation ORDER BY name";
        Cursor cursor = DBOperator.getInstance(this).execQuery(sql);
        while (cursor.moveToNext()) {
            diningSpotList.add(new DiningSpotItem(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getInt(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getString(5)
            ));
        }
        cursor.close();

        ArrayAdapter<DiningSpotItem> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, diningSpotList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        editDiningSpinner.setAdapter(adapter);
    }

    private void initDefaultQ19Date() {
        // Default to 2026-11-01 as mentioned in PATHFINDER.md
        q19Year = 2026;
        q19Month = 10; // 0-based month -> November
        q19Day = 1;
        updateQ19DateButtonText();
    }

    private void updateQ19DateButtonText() {
        String formatted = String.format(Locale.US, "%04d-%02d-%02d", q19Year, q19Month + 1, q19Day);
        btnQ19Date.setText(getString(R.string.date_filter_label, formatted));
    }

    private void showQ19DatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    q19Year = year;
                    q19Month = month;
                    q19Day = dayOfMonth;
                    updateQ19DateButtonText();
                }, q19Year, q19Month, q19Day);
        dialog.show();
    }

    private void executeQ16() {
        if (housingTypeSpinner.getSelectedItem() == null) return;
        String housingType = housingTypeSpinner.getSelectedItem().toString();
        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.Q16, housingType);
        Toast.makeText(this, getString(R.string.row_count, cursor.getCount()), Toast.LENGTH_SHORT).show();
        resultsView.removeAllViews();
        resultsView.addView(new TableView(this, cursor));
    }

    private void executeQ17() {
        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.Q17);
        Toast.makeText(this, getString(R.string.row_count, cursor.getCount()), Toast.LENGTH_SHORT).show();
        resultsView.removeAllViews();
        resultsView.addView(new TableView(this, cursor));
    }

    private void executeQ19() {
        String dateStr = String.format(Locale.US, "%04d-%02d-%02d", q19Year, q19Month + 1, q19Day);
        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.Q19, dateStr);
        Toast.makeText(this, getString(R.string.row_count, cursor.getCount()), Toast.LENGTH_SHORT).show();
        resultsView.removeAllViews();
        resultsView.addView(new TableView(this, cursor));
    }

    private void editSelectedDining() {
        if (editDiningSpinner.getSelectedItem() == null) return;
        DiningSpotItem item = (DiningSpotItem) editDiningSpinner.getSelectedItem();

        Intent intent = new Intent(this, DiningFormActivity.class);
        intent.putExtra(DiningFormActivity.EXTRA_DINING_ID, item.id);
        intent.putExtra(DiningFormActivity.EXTRA_NAME, item.name);
        intent.putExtra(DiningFormActivity.EXTRA_LOCATION_ID, item.locationId);
        intent.putExtra(DiningFormActivity.EXTRA_DESCRIPTION, item.description);
        intent.putExtra(DiningFormActivity.EXTRA_WEBSITE, item.websiteUrl);
        intent.putExtra(DiningFormActivity.EXTRA_LAST_VERIFIED, item.lastVerified);

        startActivityForResult(intent, REQUEST_DINING_FORM);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_DINING_FORM && resultCode == RESULT_OK) {
            populateDiningSpinner();
            executeQ17();
        }
    }
}
