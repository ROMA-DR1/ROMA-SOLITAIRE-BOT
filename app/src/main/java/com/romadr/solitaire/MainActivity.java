package com.romadr.solitaire;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(28,28,28,28);
        root.setBackgroundColor(Color.rgb(13,35,31));
        TextView title = new TextView(this);
        title.setText("ROMA SOLITAIRE BOT");
        title.setTextSize(25); title.setTextColor(Color.WHITE); title.setGravity(Gravity.CENTER);
        TextView status = new TextView(this);
        status.setText("\nمحرك قواعد سوليتير Draw Three\n\nتمت إضافة قواعد النقل الأساسية ومكوّن إمكانية الوصول التجريبي.\n\nالقراءة التلقائية للأوراق وتنفيذ النقرات لم يكتملَا بعد.");
        status.setTextSize(17); status.setTextColor(Color.WHITE); status.setGravity(Gravity.CENTER);
        Button settings = new Button(this);
        settings.setText("إعدادات إمكانية الوصول");
        settings.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        root.addView(title); root.addView(status); root.addView(settings);
        setContentView(root);
    }
}
