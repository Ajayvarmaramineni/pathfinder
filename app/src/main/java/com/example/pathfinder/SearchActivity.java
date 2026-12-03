package com.example.pathfinder;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.util.TwoLineList;
import com.example.pathfinder.util.Ui;

import java.util.List;

public class SearchActivity extends Activity {

    public static final String EXTRA_KEYWORD = "keyword";
    private static final int MIN_LENGTH = 2;

    private EditText keyword;
    private RadioGroup type;
    private ListView results;
    private TextView summary;
    private List<String[]> hits;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        keyword = findViewById(R.id.keyword);
        type = findViewById(R.id.type);
        results = findViewById(R.id.results);
        summary = findViewById(R.id.summary);

        keyword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_SEARCH) return false;
            search();
            return true;
        });
        type.setOnCheckedChangeListener((group, checkedId) -> {
            if (keyword.length() >= MIN_LENGTH) search();
        });
        results.setOnItemClickListener((parent, view, position, id) -> open(hits.get(position)));

        String passed = getIntent().getStringExtra(EXTRA_KEYWORD);
        if (passed != null) {
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN); // results first, no keyboard
            keyword.setText(passed);
            search();
        }
    }

    // Q15, narrowed to the chosen result type; each row gets its type's icon
    private void search() {
        String word = keyword.getText().toString().trim();
        if (word.length() < MIN_LENGTH) {
            Toast.makeText(this, getString(R.string.keyword_too_short, MIN_LENGTH), Toast.LENGTH_SHORT).show();
            return;
        }
        ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(keyword.getWindowToken(), 0);

        String chosenType = findViewById(type.getCheckedRadioButtonId()).getTag().toString();
        hits = TwoLineList.show(this, results, DBOperator.getInstance(this).execQuery(SQLCommand.Q15_BY_TYPE, "%" + word + "%", chosenType),
                c -> switch (c.getString(0)) {
                    case "Program" -> R.drawable.ic_school;
                    case "Course" -> R.drawable.ic_menu_book;
                    case "Faculty" -> R.drawable.ic_person;
                    case "Project Center" -> R.drawable.ic_public;
                    case "Research Center" -> R.drawable.ic_science;
                    case "Building" -> R.drawable.ic_location_on;
                    default -> R.drawable.ic_restaurant;
                }, 1, 0, 2);
        summary.setText(hits.isEmpty() ? getString(R.string.no_results, word) : getString(R.string.results_for, hits.size(), word));
    }

    // Opens the screen for a result's type with its "opens" value (a dining spot opens its building)
    private void open(String[] hit) {
        String opens = hit[3];
        switch (hit[0]) {
            case "Program" -> startActivity(new Intent(this, ProgramActivity.class).putExtra(ProgramActivity.EXTRA_PROGRAM, opens));
            case "Course" -> startActivity(new Intent(this, CourseActivity.class).putExtra(CourseActivity.EXTRA_CODE, opens));
            case "Faculty" -> FacultyActivity.showCard(this, opens);
            case "Project Center" -> startActivity(new Intent(this, CenterDirectorsActivity.class).putExtra(CenterDirectorsActivity.EXTRA_CENTER, opens));
            case "Research Center" -> {
                if (opens == null) Toast.makeText(this, R.string.no_website, Toast.LENGTH_SHORT).show();
                else Ui.open(this, opens);
            }
            default -> startActivity(new Intent(this, BuildingActivity.class).putExtra(BuildingActivity.EXTRA_BUILDING, opens));
        }
    }
}
