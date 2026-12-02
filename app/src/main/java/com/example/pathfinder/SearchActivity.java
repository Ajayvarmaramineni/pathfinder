package com.example.pathfinder;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.util.TwoLineList;

import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends Activity {

    public static final String EXTRA_KEYWORD = "keyword";
    private static final int MIN_LENGTH = 2;

    private EditText keyword;
    private ListView results;
    private TextView summary;
    private final List<String> types = new ArrayList<>();
    private List<String> names = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        keyword = findViewById(R.id.keyword);
        results = findViewById(R.id.results);
        summary = findViewById(R.id.summary);

        findViewById(R.id.search_btn).setOnClickListener(v -> search());
        keyword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_SEARCH) return false;
            search();
            return true;
        });
        results.setOnItemClickListener((parent, view, position, id) -> {
            if ("Project Center".equals(types.get(position)))
                startActivity(new Intent(this, CenterDirectorsActivity.class)
                        .putExtra(CenterDirectorsActivity.EXTRA_CENTER, names.get(position)));
        });

        String passed = getIntent().getStringExtra(EXTRA_KEYWORD);
        if (passed != null) {
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN); // results first, no keyboard
            keyword.setText(passed);
            search();
        }
    }

    private void search() {
        String word = keyword.getText().toString().trim();
        if (word.length() < MIN_LENGTH) {
            Toast.makeText(this, getString(R.string.keyword_too_short, MIN_LENGTH), Toast.LENGTH_SHORT).show();
            return;
        }
        ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(keyword.getWindowToken(), 0);

        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.Q15, "%" + word + "%");
        int count = cursor.getCount();
        Toast.makeText(this, getString(R.string.row_count, count), Toast.LENGTH_SHORT).show();
        summary.setText(count == 0 ? getString(R.string.no_results, word) : getString(R.string.results_for, count, word));

        types.clear();
        while (cursor.moveToNext()) types.add(cursor.getString(0));
        cursor.moveToPosition(-1);
        names = TwoLineList.show(this, results, cursor, 1, 0, 2);
    }
}
