package com.mostafa.tapspeed;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    TextView info, big;
    Button tap;
    int taps;
    boolean running;
    CountDownTimer timer;
    SharedPreferences sp;

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("Tap Speed Test", "اختبار سرعة الضغط"));
        sp = getSharedPreferences("ts", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        info = new TextView(this);
        info.setTextSize(18);
        info.setGravity(Gravity.CENTER);
        root.addView(info, new LinearLayout.LayoutParams(-1, -2));
        big = new TextView(this);
        big.setTextSize(64);
        big.setGravity(Gravity.CENTER);
        big.setText("0");
        root.addView(big, new LinearLayout.LayoutParams(-1, 0, 1));
        tap = new Button(this);
        tap.setTextSize(28);
        tap.setText(t("TAP!", "اضغط!"));
        tap.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { onTap(); } });
        root.addView(tap, new LinearLayout.LayoutParams(-1, dp(200)));
        setContentView(root);
        idle();
    }

    String best() {
        float bs = sp.getFloat("best", 0f);
        return String.format(Locale.US, "%.1f", bs);
    }

    void idle() {
        info.setText(t("Tap to start. 10 seconds. Best: ", "اضغط عشان تبدأ. 10 ثواني. أفضل سرعة: ") + best() + t(" taps/s", " ضغطة/ثانية"));
    }

    void onTap() {
        if (!running) {
            running = true;
            taps = 0;
            timer = new CountDownTimer(10000, 100) {
                public void onTick(long ms) { info.setText(t("Time left: ", "الوقت: ") + String.format(Locale.US, "%.1f", ms / 1000.0)); }
                public void onFinish() { finishRun(); }
            }.start();
        }
        taps++;
        big.setText(String.valueOf(taps));
    }

    void finishRun() {
        running = false;
        float cps = taps / 10f;
        String extra = "";
        if (cps > sp.getFloat("best", 0f)) { sp.edit().putFloat("best", cps).apply(); extra = t("  New best!", "  رقم قياسي جديد!"); }
        big.setText(String.valueOf(taps));
        info.setText(t("Done! ", "خلص! ") + String.format(Locale.US, "%.1f", cps) + t(" taps/s", " ضغطة/ثانية") + extra);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (running && timer != null) { timer.cancel(); running = false; big.setText("0"); idle(); }
    }
}
