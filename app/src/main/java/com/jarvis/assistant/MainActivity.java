
package com.jarvis.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {

    TextView answer, status;
    EditText input;
    TextToSpeech speaker;
    boolean ready = false;
    int blue = Color.rgb(40, 210, 255);

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        speaker = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                speaker.setLanguage(Locale.getDefault());
                ready = true;
            }
        });

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(1);
        page.setGravity(Gravity.CENTER);
        page.setPadding(22, 35, 22, 25);
        page.setBackgroundColor(Color.rgb(3, 10, 25));

        TextView title = new TextView(this);
        title.setText("J.A.R.V.I.S");
        title.setTextColor(blue);
        title.setTextSize(32);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, Typeface.BOLD);
        page.addView(title);

        TextView orb = new TextView(this);
        orb.setText("◉");
        orb.setTextSize(100);
        orb.setTextColor(blue);
        orb.setGravity(Gravity.CENTER);
        page.addView(orb);

        status = new TextView(this);
        status.setText("SYSTEM ONLINE");
        status.setTextColor(blue);
        status.setGravity(Gravity.CENTER);
        page.addView(status);

        answer = new TextView(this);
        answer.setTextColor(Color.WHITE);
        answer.setTextSize(17);
        answer.setGravity(Gravity.CENTER);
        answer.setText("JARVIS is ready.");
        answer.setPadding(15, 25, 15, 25);
        page.addView(answer);

        input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Type a command...");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        page.addView(input);

        Button send = new Button(this);
        send.setText("RUN COMMAND");
        page.addView(send);
        send.setOnClickListener(v ->
            command(input.getText().toString()));

        Button mic = new Button(this);
        mic.setText("🎙 SPEAK TO JARVIS");
        page.addView(mic);
        mic.setOnClickListener(v -> listen());

        setContentView(page);
        say("JARVIS online. How can I help?");
    }

    void listen() {
        try {
            Intent i = new Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Speak to JARVIS");
            startActivityForResult(i, 10);
        } catch (Exception e) {
            say("Voice recognition is unavailable.");
        }
    }

    @Override
    protected void onActivityResult(
        int request, int result, Intent data) {

        super.onActivityResult(request, result, data);

        if (request == 10 && result == RESULT_OK && data != null) {
            ArrayList<String> words =
                data.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS);

            if (words != null && !words.isEmpty()) {
                input.setText(words.get(0));
                command(words.get(0));
            }
        }
    }

    void command(String raw) {
        String c = raw.toLowerCase(Locale.ROOT).trim();

        if (c.contains("time")) {
            say("The time is " +
                new SimpleDateFormat("h:mm a",
                Locale.getDefault()).format(new Date()));

        } else if (c.contains("date")) {
            say("Today is " +
                new SimpleDateFormat("d MMMM yyyy",
                Locale.getDefault()).format(new Date()));

        } else if (c.contains("youtube")) {
            open("com.google.android.youtube", "YouTube");

        } else if (c.contains("maps")) {
            open("com.google.android.apps.maps", "Maps");

        } else if (c.contains("gmail")) {
            open("com.google.android.gm", "Gmail");

        } else if (c.contains("chrome")) {
            open("com.android.chrome", "Chrome");

        } else if (c.startsWith("search ")) {
            Intent i = new Intent(Intent.ACTION_WEB_SEARCH);
            i.putExtra("query", raw.substring(7));
            try {
                startActivity(i);
                say("Searching the web.");
            } catch (Exception e) {
                say("Search is unavailable.");
            }

        } else if (c.contains("hello")) {
            say("Hello. JARVIS is ready.");

        } else {
            say("I can tell you the time and date, open supported apps, or search the web. More features are coming.");
        }
    }

    void open(String pkg, String name) {
        Intent i = getPackageManager()
            .getLaunchIntentForPackage(pkg);

        if (i != null) {
            startActivity(i);
            say("Opening " + name);
        } else {
            say(name + " is not installed.");
        }
    }

    void say(String message) {
        answer.setText(message);
        status.setText("JARVIS • READY");

        if (ready) {
            speaker.speak(message,
                TextToSpeech.QUEUE_FLUSH, null, "reply");
        }
    }

    @Override
    protected void onDestroy() {
        if (speaker != null) {
            speaker.stop();
            speaker.shutdown();
        }
        super.onDestroy();
    }
}
