package com.example.pathfinder.util;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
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
        values.addAll(column(cursor));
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

    // For long lists: a type-ahead field. Typing drops down the values that start with the text or have a word that does,
    // and tapping one picks it; tapping the field while it shows a picked value lists them all. Text left without a pick
    // goes back to the value shown before. The first value counts as picked when the screen opens
    public static void pick(AutoCompleteTextView box, List<String> values, Consumer<String> onPick) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(box.getContext(), android.R.layout.simple_list_item_1, values);
        box.setAdapter(adapter);
        box.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                String text = box.getText().toString(); // a picked value lists them all, typed text just its matches
                adapter.getFilter().filter(values.contains(text) ? null : text, count -> {
                    if (count > 0) box.showDropDown();
                });
            }
            return false;
        });
        box.setOnFocusChangeListener((v, focused) -> {
            if (focused) box.setTag(box.getText().toString());
            else if (!values.contains(box.getText().toString())) box.setText((String) box.getTag(), false);
        });
        box.setOnEditorActionListener((v, action, event) -> {
            box.clearFocus(); // the keyboard's done key: same as leaving the field
            return false;
        });
        box.setOnItemClickListener((parent, view, position, id) -> {
            onPick.accept(adapter.getItem(position));
            box.clearFocus();
            box.getContext().getSystemService(InputMethodManager.class).hideSoftInputFromWindow(box.getWindowToken(), 0);
        });
        box.setText(values.get(0), false);
        onPick.accept(values.get(0));
    }

    // The first column of every row
    public static List<String> column(Cursor cursor) {
        List<String> values = new ArrayList<>();
        while (cursor.moveToNext()) values.add(cursor.getString(0));
        cursor.close();
        return values;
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
