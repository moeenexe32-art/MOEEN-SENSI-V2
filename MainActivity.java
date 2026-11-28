package com.moeen.sensiv2;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String PASSWORD = "MMV2";
    // Access expires at the end of 28 December 2026 (device local time).
    private static final long EXPIRY = 1798502399000L;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (System.currentTimeMillis() > EXPIRY) {
            showMessage("Access expired", "This build expired on 28 December 2026.");
            return;
        }
        EditText pass = new EditText(this);
        pass.setSingleLine(true);
        pass.setHint("Enter password");
        new AlertDialog.Builder(this)
            .setTitle("MOEEN SENSI V2")
            .setMessage("Password required")
            .setView(pass)
            .setCancelable(false)
            .setPositiveButton("UNLOCK", (d, w) -> {
                if (PASSWORD.equals(pass.getText().toString())) showPanel();
                else { Toast.makeText(this, "Wrong password", Toast.LENGTH_SHORT).show(); finish(); }
            })
            .setNegativeButton("EXIT", (d, w) -> finish())
            .show();
    }

    private void showPanel() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 30, 28, 30);
        root.setBackgroundColor(Color.rgb(10, 18, 14));

        TextView title = new TextView(this);
        title.setText("MOEEN SENSI V2");
        title.setTextColor(Color.rgb(90, 255, 130));
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("FREE FIRE MAX • SETTINGS PANEL");
        subtitle.setTextColor(Color.WHITE);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 10, 0, 24);
        root.addView(subtitle);

        addInfo(root, "Sensitivity guide", "General 95  •  Red Dot 90  •  2x 85  •  4x 80");
        addInfo(root, "DPI", "Check or change DPI in your phone settings. This app does not change it.");
        addInfo(root, "FPS", "Shows guidance only. This app cannot unlock or force 144 FPS.");
        addInfo(root, "Expiry", "28 December 2026");

        Button floating = new Button(this);
        floating.setText("ENABLE FLOATING LOGO");
        root.addView(floating);
        floating.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivity(i);
                Toast.makeText(this, "Allow display over other apps, then reopen the app.", Toast.LENGTH_LONG).show();
            } else {
                startService(new Intent(this, FloatingService.class));
                Toast.makeText(this, "Floating logo enabled", Toast.LENGTH_SHORT).show();
            }
        });

        Button close = new Button(this);
        close.setText("STOP FLOATING LOGO");
        root.addView(close);
        close.setOnClickListener(v -> stopService(new Intent(this, FloatingService.class)));

        setContentView(root);
    }

    private void addInfo(LinearLayout root, String heading, String body) {
        TextView t = new TextView(this);
        t.setText(heading + "\n" + body);
        t.setTextColor(Color.WHITE);
        t.setTextSize(16);
        t.setPadding(14, 14, 14, 14);
        root.addView(t);
    }

    private void showMessage(String title, String msg) {
        new AlertDialog.Builder(this).setTitle(title).setMessage(msg)
            .setPositiveButton("OK", (d,w) -> finish()).show();
    }
}
