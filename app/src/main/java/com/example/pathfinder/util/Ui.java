package com.example.pathfinder.util;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.pathfinder.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringJoiner;
import java.util.function.Consumer;

// Small helpers the screens share
public abstract class Ui {

    // Fills a Spinner with any fixed first items, then the cursor's first column, and calls onPick with each value
    // the user picks (the first value counts as picked when the screen opens)
    public static void fill(Spinner spinner, Cursor cursor, Consumer<String> onPick, String... first) {
        List<String> values = new ArrayList<>(Arrays.asList(first));
        while (cursor.moveToNext()) values.add(cursor.getString(0));
        cursor.close();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(spinner.getContext(), android.R.layout.simple_spinner_item, values);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                onPick.accept(values.get(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    // Shows the text, or hides the view when there is none
    public static void text(TextView view, String value) {
        view.setText(value);
        view.setVisibility(value == null || value.isEmpty() ? View.GONE : View.VISIBLE);
    }

    // The values that are not empty, joined
    public static String join(String separator, String... values) {
        StringJoiner joined = new StringJoiner(separator);
        for (String value : values) if (value != null && !value.isEmpty()) joined.add(value);
        return joined.toString();
    }

    // Opens a web page, map search or email in the phone's own app
    public static void open(Context context, String uri) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(uri)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, R.string.no_app, Toast.LENGTH_SHORT).show();
        }
    }
}
