package com.example.pathfinder;

import android.app.Activity;
import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ListView;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.example.pathfinder.util.TwoLineList;
import com.example.pathfinder.util.Ui;

import java.util.List;

public class FacultyActivity extends Activity {

    private List<String[]> faculty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faculty);
        ListView list = findViewById(R.id.list);
        DBOperator db = DBOperator.getInstance(this);

        list.setOnItemClickListener((parent, view, position, id) -> showCard(this, faculty.get(position)[0]));
        // Q4: the department's faculty, each with their initials where a photo would go
        Ui.pick(findViewById(R.id.department), Ui.column(db.execQuery(SQLCommand.DEPARTMENTS)),
                department -> faculty = TwoLineList.show(this, list, db.execQuery(SQLCommand.Q4, department),
                        c -> TwoLineList.initials(c.getString(0)), 0, 1, 3));
    }

    // A faculty member's title, departments, office, email and phone, with buttons to email them or open their WPI profile
    static void showCard(Activity activity, String name) {
        Cursor c = DBOperator.getInstance(activity).execQuery(SQLCommand.FACULTY_DETAIL, name);
        c.moveToFirst();
        String email = c.getString(2), profile = c.getString(4);
        AlertDialog.Builder card = new AlertDialog.Builder(activity).setTitle(name)
                .setMessage(Ui.join("\n", c.getString(0), c.getString(5), c.getString(1), email, c.getString(3)))
                .setNeutralButton(R.string.profile, (dialog, which) -> Ui.open(activity, profile));
        if (email != null) card.setPositiveButton(R.string.email, (dialog, which) -> Ui.open(activity, "mailto:" + email));
        c.close();
        card.show();
    }
}
