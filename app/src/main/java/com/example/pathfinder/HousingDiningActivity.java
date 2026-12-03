package com.example.pathfinder;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.Spinner;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.util.TwoLineList;
import com.example.pathfinder.util.Ui;

import java.time.LocalDate;
import java.util.List;

public class HousingDiningActivity extends Activity {

    private RadioGroup mode;
    private Spinner housingType;
    private Button addButton;
    private Button dateButton;
    private ListView list;
    private List<String[]> rows;
    private LocalDate since = LocalDate.of(2026, 11, 1); // Q19 default, as in PATHFINDER.md

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_housing_dining);
        mode = findViewById(R.id.mode);
        housingType = findViewById(R.id.housing_type_spinner);
        addButton = findViewById(R.id.add_btn);
        dateButton = findViewById(R.id.date_btn);
        list = findViewById(R.id.list);

        list.setOnItemClickListener((parent, view, position, id) -> {
            String[] row = rows.get(position);
            if (mode.getCheckedRadioButtonId() == R.id.housing) showHall(row);
            else startActivity(new Intent(this, DiningFormActivity.class).putExtra(DiningFormActivity.EXTRA_DINING_ID, Integer.parseInt(row[0])));
        });
        addButton.setOnClickListener(v -> startActivity(new Intent(this, DiningFormActivity.class)));
        dateButton.setOnClickListener(v -> new DatePickerDialog(this, (picker, year, month, day) -> {
            since = LocalDate.of(year, month + 1, day);
            show();
        }, since.getYear(), since.getMonthValue() - 1, since.getDayOfMonth()).show());
        mode.setOnCheckedChangeListener((group, checkedId) -> show());
        Ui.fill(housingType, DBOperator.getInstance(this).execQuery(SQLCommand.HOUSING_TYPES), value -> show());
    }

    // Back from the dining form: show the saved change
    @Override
    protected void onRestart() {
        super.onRestart();
        show();
    }

    // Housing: Q16 halls of the chosen type. Dining: Q17 every spot. Unverified: Q19 spots not checked since the date
    private void show() {
        int checked = mode.getCheckedRadioButtonId();
        housingType.setVisibility(checked == R.id.housing ? View.VISIBLE : View.GONE);
        addButton.setVisibility(checked == R.id.dining ? View.VISIBLE : View.GONE);
        dateButton.setVisibility(checked == R.id.unverified ? View.VISIBLE : View.GONE);
        dateButton.setText(getString(R.string.not_verified_since, since.toString()));
        DBOperator db = DBOperator.getInstance(this);
        if (checked == R.id.housing)
            rows = TwoLineList.show(this, list, db.execQuery(SQLCommand.Q16, housingType.getSelectedItem().toString()), 0, 2);
        else if (checked == R.id.dining) rows = TwoLineList.show(this, list, db.execQuery(SQLCommand.Q17), 1, 2, 4);
        else rows = TwoLineList.show(this, list, db.execQuery(SQLCommand.Q19, since.toString()), 1, 2, 3);
    }

    // Everything Q16 has on a hall, with a button to its building
    private void showHall(String[] hall) {
        new AlertDialog.Builder(this).setTitle(hall[0])
                .setMessage(Ui.join("\n\n", hall[1], hall[2], hall[3], hall[4]))
                .setPositiveButton(R.string.view_building, (dialog, which) -> startActivity(
                        new Intent(this, BuildingActivity.class).putExtra(BuildingActivity.EXTRA_BUILDING, hall[0])))
                .show();
    }
}
