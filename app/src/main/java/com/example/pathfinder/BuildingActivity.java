package com.example.pathfinder;

import android.app.Activity;
import android.database.Cursor;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.util.TwoLineList;
import com.example.pathfinder.util.Ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;

// One building: photo when we have one, address, Directions, More Info, and what is inside (Q18)
public class BuildingActivity extends Activity {

    public static final String EXTRA_BUILDING = "building";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        String name = getIntent().getStringExtra(EXTRA_BUILDING);
        ListView list = findViewById(R.id.list);
        View header = getLayoutInflater().inflate(R.layout.header_building, list, false);
        list.addHeaderView(header, null, false);
        showPhoto(header, name);

        DBOperator db = DBOperator.getInstance(this);
        Cursor detail = db.execQuery(SQLCommand.BUILDING_DETAIL, name);
        detail.moveToFirst();
        String address = detail.getString(0), description = detail.getString(1), url = detail.getString(2);
        ((TextView) header.findViewById(R.id.name)).setText(name);
        Ui.text(header.findViewById(R.id.address), address);
        Ui.text(header.findViewById(R.id.description), description.equals(address) ? null : description); // 16 buildings repeat the address
        detail.close();
        // Without an address, Maps searches for the building name at WPI
        String place = address == null ? name + ", WPI, Worcester, MA" : address;
        header.findViewById(R.id.directions_btn).setOnClickListener(v ->
                Ui.open(this, "https://www.google.com/maps/search/?api=1&query=" + Uri.encode(place)));
        header.findViewById(R.id.more_info_btn).setOnClickListener(v -> Ui.open(this, url));

        // Q18, each row with an icon for its kind
        List<String[]> inside = TwoLineList.show(this, list, db.execQuery(SQLCommand.Q18, name), c -> switch (c.getString(0)) {
            case "Department" -> R.drawable.ic_school;
            case "Office" -> R.drawable.ic_business;
            case "Housing" -> R.drawable.ic_home;
            default -> R.drawable.ic_restaurant;
        }, 1, 0);
        if (inside.isEmpty()) ((TextView) header.findViewById(R.id.heading)).setText(R.string.nothing_inside);
    }

    // Photos are assets/buildings/<name>.jpg, credited in assets/buildings/credits.txt as name|author|license
    private void showPhoto(View header, String name) {
        try (InputStream photo = getAssets().open("buildings/" + name + ".jpg");
             BufferedReader credits = new BufferedReader(new InputStreamReader(getAssets().open("buildings/credits.txt")))) {
            ImageView image = header.findViewById(R.id.photo);
            image.setImageDrawable(Drawable.createFromStream(photo, name));
            image.setVisibility(View.VISIBLE);
            credits.lines().filter(line -> line.startsWith(name + "|")).findFirst().ifPresent(line -> {
                String[] credit = line.split("\\|");
                Ui.text(header.findViewById(R.id.credit), getString(R.string.photo_credit, credit[1], credit[2]));
            });
        } catch (IOException e) {
            // no photo of this building
        }
    }
}
