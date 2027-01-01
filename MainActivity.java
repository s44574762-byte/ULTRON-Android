package com.ultron.assistant;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int VOICE_REQUEST = 41;
    private TextToSpeech tts;
    private TextView status, transcript;
    private EditText command;
    private boolean tamil = false;

    private int purple = Color.rgb(174, 90, 255);
    private int bg = Color.rgb(8, 7, 17);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(24, 38, 24, 24);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setBackgroundColor(bg);

        TextView title = new TextView(this);
        title.setText("U L T R O N");
        title.setTextColor(purple);
        title.setTextSize(29);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, 1);
        page.addView(title, matchWrap());

        TextView tagline = new TextView(this);
        tagline.setText("PERSONAL AI INTERFACE  //  ONLINE");
        tagline.setTextColor(Color.LTGRAY);
        tagline.setTextSize(10);
        tagline.setGravity(Gravity.CENTER);
        page.addView(tagline, matchWrap());

        ImageView avatar = new ImageView(this);
        avatar.setImageResource(R.drawable.ultron_murugan);
        avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
        avatar.setContentDescription("Lord Murugan - ULTRON AI avatar");
        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(
                (int) (220 * getResources().getDisplayMetrics().density),
                (int) (300 * getResources().getDisplayMetrics().density));
        avatarParams.topMargin = 18;
        avatarParams.bottomMargin = 18;
        page.addView(avatar, avatarParams);

        status = new TextView(this);
        status.setText("SYSTEM READY");
        status.setTextColor(Color.WHITE);
        status.setGravity(Gravity.CENTER);
        status.setTextSize(14);
        page.addView(status, matchWrap());

        transcript = new TextView(this);
        transcript.setText("ULTRON: Vanakkam. How can I help you?");
        transcript.setTextColor(Color.rgb(218, 205, 240));
        transcript.setTextSize(15);
        transcript.setPadding(12, 24, 12, 24);
        page.addView(transcript, matchWrap());

        command = new EditText(this);
        command.setSingleLine(true);
        command.setHint("Ask ULTRON / கேளுங்கள்...");
        command.setHintTextColor(Color.GRAY);
        command.setTextColor(Color.WHITE);
        command.setBackgroundTintList(android.content.res.ColorStateList.valueOf(purple));
        page.addView(command, matchWrap());

        addButton(page, "✦  ASK ULTRON", v -> handle(command.getText().toString()));
        addButton(page, "◉  VOICE COMMAND", v -> startVoice());
        addButton(page, "⌕  WEB SEARCH", v -> search(command.getText().toString()));
        addButton(page, "▣  OPEN AN APP", v -> openApp(command.getText().toString()));
        addButton(page, "⚙  PHONE SETTINGS", v -> openSettings());
        addButton(page, "◷  SET REMINDER / ALARM", v -> setAlarm());

        ScrollView scroll = new ScrollView(this);
        scroll.addView(page);
        setContentView(scroll);

        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) tts.setLanguage(Locale.getDefault());
        });
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    private void addButton(LinearLayout parent, String label, View.OnClickListener action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(64, 29, 100)));
        b.setOnClickListener(action);
        LinearLayout.LayoutParams lp = matchWrap();
        lp.topMargin = 9;
        parent.addView(b, lp);
    }

    private void startVoice() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, tamil ? "ta-IN" : "en-IN");
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to ULTRON");
        try { startActivityForResult(i, VOICE_REQUEST); }
        catch (Exception e) { say("Voice recognition is not available on this device."); }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == VOICE_REQUEST && result == RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                command.setText(results.get(0));
                handle(results.get(0));
            }
        }
    }

    private void handle(String raw) {
        String q = raw == null ? "" : raw.trim();
        if (q.isEmpty()) { say("Please enter a question or use the voice button."); return; }
        String lower = q.toLowerCase(Locale.ROOT);
        if (lower.contains("tamil") || lower.contains("தமிழ்")) {
            tamil = true; say("தமிழ் மொழி தேர்வு செய்யப்பட்டது."); return;
        }
        if (lower.contains("english")) { tamil = false; say("English mode selected."); return; }
        if (lower.startsWith("open ")) { openApp(q.substring(5)); return; }
        if (lower.startsWith("search ")) { search(q.substring(7)); return; }
        if (lower.contains("alarm") || lower.contains("reminder")) { setAlarm(); return; }
        say("I am ULTRON. I can open apps, search the web, launch phone settings, and help set alarms. Connect an AI provider to enable live AI answers.");
    }

    private void say(String message) {
        transcript.setText("ULTRON: " + message);
        status.setText("RESPONSE READY");
        if (tts != null) tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "ultron_reply");
    }

    private void search(String query) {
        if (query == null || query.trim().isEmpty()) query = "latest news";
        Intent i = new Intent(Intent.ACTION_WEB_SEARCH);
        i.putExtra("query", query);
        try { startActivity(i); } catch (Exception e) {
            startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com/search?q=" + android.net.Uri.encode(query))));
        }
    }

    private void openApp(String appName) {
        if (appName == null || appName.trim().isEmpty()) { say("Type the app name first."); return; }
        PackageManager pm = getPackageManager();
        Intent launch = pm.getLaunchIntentForPackage(appName.trim());
        if (launch != null) startActivity(launch);
        else {
            Intent market = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://play.google.com/store/search?q=" + android.net.Uri.encode(appName) + "&c=apps"));
            startActivity(market);
        }
    }

    private void openSettings() {
        startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));
    }

    private void setAlarm() {
        Intent i = new Intent(android.provider.AlarmClock.ACTION_SET_ALARM);
        i.putExtra(android.provider.AlarmClock.EXTRA_MESSAGE, "ULTRON reminder");
        i.putExtra(android.provider.AlarmClock.EXTRA_SKIP_UI, false);
        try { startActivity(i); } catch (Exception e) { say("No compatible alarm app was found."); }
    }

    @Override protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
