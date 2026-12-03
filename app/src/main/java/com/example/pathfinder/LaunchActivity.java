package com.example.pathfinder;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Intent;
import android.graphics.drawable.Animatable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewAnimationUtils;
import android.view.WindowInsetsController;
import android.widget.ImageView;

// Opening animation: the pin grows in as its compass star spins to north and "Pathfinder" fades in, then WPI red
// with the seal spreads out from the pin, then the home screen fades in
public class LaunchActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_launch);
        ImageView logo = findViewById(R.id.logo);
        View red = findViewById(R.id.red);
        ((Animatable) logo.getDrawable()).start();
        findViewById(R.id.name).animate().alpha(1).setStartDelay(600).setDuration(400);

        red.postDelayed(() -> {
            View column = (View) logo.getParent();
            float x = column.getX() + logo.getX() + logo.getWidth() / 2f, y = column.getY() + logo.getY() + logo.getHeight() * 0.39f; // the star
            red.setVisibility(View.VISIBLE);
            ViewAnimationUtils.createCircularReveal(red, (int) x, (int) y, 0, (float) Math.hypot(red.getWidth(), red.getHeight())).setDuration(500).start();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) // white status bar icons on the red
                getWindow().getInsetsController().setSystemBarsAppearance(0, WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
        }, 1400);
        red.postDelayed(() -> {
            if (isFinishing()) return; // closed with Back during the animation
            startActivity(new Intent(this, MainActivity.class),
                    ActivityOptions.makeCustomAnimation(this, android.R.anim.fade_in, android.R.anim.fade_out).toBundle());
            finish();
        }, 2800);
    }
}
