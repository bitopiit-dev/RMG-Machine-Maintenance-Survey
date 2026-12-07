package com.bitopibd.rmgsurvey;

import android.app.Activity;
import android.app.AlertDialog;
import android.animation.ValueAnimator;
import android.animation.ObjectAnimator;
import java.io.FileInputStream;
import java.io.File;
import android.util.Base64;
import android.media.MediaRecorder;
import android.media.MediaPlayer;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.Manifest;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.graphics.drawable.GradientDrawable;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.provider.MediaStore;
import android.content.ContentValues;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final String DEFAULT_RTDB_URL = "https://rmg-maintenance-survey-default-rtdb.asia-southeast1.firebasedatabase.app";
    private static final String FIREBASE_WEB_API_KEY = "AIzaSyC9GD3fVsise25yIl0qO4go2WGdNZwf7Ac";
    private static final String FIREBASE_ADMIN_EMAIL = "bitopi.it@gmail.com";
    private static final String FIREBASE_MONITOR_EMAIL = "";
    private static final String APP_SHARE_URL = "https://github.com/bitopiit-dev/RMG-Machine-Maintenance-Survey/releases/download/v2.2.10/RMG-Machine-Maintenance-Survey-v2.2.10.apk";
    private static final int APP_QR_SIZE = 49;
    private static final String APP_QR_PACKED = "/l/RAwi/wRvAqzfQbqXyf7Jrt1v6GGel264wfmHC7BWekYexB/qqqqqq/gEVxH+PAL4zs+E7vkY8WeNCuR3AVagd92giiw8w4yFqVHlzuW8HUN66CervKr6D3n5wLbRo7pHn5A3Ju+IC63KubDiw1uWq841ptRoPlb8z++nKU5g8h5GjPCHw//Zvsav20e90fwkQ6u4mpxivXHf7H67FN/Rs/Vq+9IBjsZQIO7eTTBDW6kDDODQEAP1bSWE63mBOykaAktMY7FZdTvRTK+GgYLbK/zWViXgsHHZXUipr9vYxnKhqML06q7EbAJ8h3abh7+HTSTLiiKvnHf+AWEEVwkY/mY6qBKpwW1bH1BE7q34+cY/11nH4HM3G6mmvZ+xBBIB/KENB/uxJyekDgA==";
    private SharedPreferences prefs;
    private boolean bangla = true;
    private boolean dayMode = false;
    private boolean neonMode = true;
    private String themeMode = "neon";
    // Combined Template 01 Neon Glass + Template 05 Industrial Big Touch:
    // surveyStage 0-9 = one question at a time, 10 = problems, 11 = overall + comments.
    private int surveyStage = 0;
    private CircularStatView progressRing;
    private LinearLayout segmentBar;
    private TextView stepText;
    private Button stepNextButton;
    private int neonCardIndex = 0;
    private String headerScreen = "survey";
    private final String[] questionsBn = {
        "সেলাই মেশিন/ইকুইপমেন্টে সমস্যা জানালে মেইনটেন্যান্স টিম দ্রুত সাড়া দেয়।",
        "মেশিন ব্রেকডাউন বা ত্রুটি সময়মতো সমাধান করা হয়।",
        "মেরামতের পর মেশিন সঠিকভাবে ও স্থিতিশীলভাবে কাজ করে।",
        "একই ধরনের পুনরাবৃত্ত ব্রেকডাউন কমাতে কার্যকর ব্যবস্থা নেওয়া হয়।",
        "পরিকল্পিত প্রিভেন্টিভ মেইনটেন্যান্স সময়সূচি অনুযায়ী সম্পন্ন করা হয়।",
        "প্রোডাকশন ও কোয়ালিটি প্রয়োজন অনুযায়ী মেশিন সেটিং/অ্যাডজাস্টমেন্টে সহায়তা পাওয়া যায়।",
        "জরুরি বা ক্রিটিক্যাল মেশিন সমস্যাকে অগ্রাধিকার দিয়ে দ্রুত সহায়তা দেওয়া হয়।",
        "স্পেয়ার পার্টস ও টুলসের অভাবে অপ্রয়োজনীয় বিলম্ব কম হয়।",
        "মেইনটেন্যান্স কাজের সময় নিরাপত্তা ও প্রয়োজনীয় মেশিন সেফটি নিশ্চিত করা হয়।",
        "মেইনটেন্যান্স ও সেলাই বিভাগের মধ্যে যোগাযোগ ও সমন্বয় সন্তোষজনক।"
    };
    private final String[] questionsEn = {
        "When a sewing machine/equipment problem is reported, the maintenance team responds quickly.",
        "Machine breakdowns or faults are resolved on time.",
        "After repair, the machine works correctly and consistently.",
        "Effective action is taken to reduce repeated breakdowns of the same type.",
        "Planned preventive maintenance is completed according to schedule.",
        "Support is available for machine setting/adjustment according to production and quality needs.",
        "Urgent or critical machine problems are prioritized and supported quickly.",
        "Unnecessary delays due to spare parts or tools are low.",
        "Safety and required machine safety are ensured during maintenance work.",
        "Communication and coordination between Maintenance and Sewing departments are satisfactory."
    };
    private final String[] problemsBn = {
        "সমস্যায় সাড়া দিতে দেরি", "ব্রেকডাউন সমাধানে বেশি সময়", "একই সমস্যা বারবার হওয়া", "মেরামতের পরও মেশিন ঠিকমতো না চলা",
        "প্রিভেন্টিভ মেইনটেন্যান্স সময়মতো না হওয়া", "মেশিন সেটিং/অ্যাডজাস্টমেন্ট সমস্যা", "স্পেয়ার পার্টস/টুলসের ঘাটতি বা বিলম্ব", "জরুরি সময়ে অগ্রাধিকার না পাওয়া",
        "নিরাপত্তা/মেশিন সেফটি সমস্যা", "যোগাযোগ/সমন্বয় সমস্যা", "মেইনটেন্যান্স কাজের মান সন্তোষজনক নয়", "উল্লেখযোগ্য সমস্যা নেই"
    };
    private final String[] problemsEn = {
        "Delay in responding to problems", "Breakdown resolution takes too long", "Same problem repeats", "Machine does not run properly after repair",
        "Preventive maintenance not done on time", "Machine setting/adjustment problem", "Spare parts/tools shortage or delay", "No priority during urgent cases",
        "Safety/machine safety problem", "Communication/coordination problem", "Maintenance work quality is not satisfactory", "No significant problem"
    };
    private int[] ratings = new int[10];
    private String adminRole = "";
    private final java.util.concurrent.atomic.AtomicBoolean syncing = new java.util.concurrent.atomic.AtomicBoolean(false);
    private String adminIdToken = "";
    private String adminRefreshToken = "";
    private long adminTokenExpiryMs = 0;
    private int centralInstallCount = -1;
    private int centralResponseCount = -1;
    private boolean adminDataLoaded = false;
    private String adminDataStatus = "";
    private final ArrayList<String> centralRowsCache = new ArrayList<>();
    private final boolean[] problemSelected = new boolean[12];
    private int overall = 0;
    private int step = 0;
    private String periodKey = "JAN_JUN";
    private String yearText = "";
    private String unitText = "";
    private String bestText = "";
    private String improveText = "";
    private String suggestionText = "";
    private EditText yearInput;
    private EditText unitInput;
    private EditText bestInput;
    private EditText improveInput;
    private EditText suggestionInput;
    private MediaRecorder recorder;
    private MediaPlayer audioPlayer;
    private File audioFile;
    private boolean recordingAudio = false;
    private TextView audioStatus;
    private Button recordButton;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private TextView clockTime;
    private TextView clockDate;
    private TextView clockSecond;
    private CircularStatView answeredStat;
    private CircularStatView completeStat;
    private ProgressBar surveyProgressBar;
    private TextView surveyProgressLabel;
    private final Handler clockHandler = new Handler(Looper.getMainLooper());
    private final Runnable clockTick = new Runnable() { @Override public void run() { try { updateClock(); } catch (Throwable ignored) { } clockHandler.postDelayed(this, 1000); } };

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            prefs = getSharedPreferences("survey", MODE_PRIVATE);
            bangla = prefs.getBoolean("bangla", true);
            themeMode = prefs.getString("theme_mode", "day");
            applyThemeMode(themeMode);
            clockHandler.post(clockTick);
            showSurvey();
            clockHandler.postDelayed(() -> { try { initVoice(); } catch (Throwable ignored) { } try { registerDeviceInstall(); } catch (Throwable ignored) { } try { fetchSurveyConfig(); } catch (Throwable ignored) { } try { syncPendingCentral(false); } catch (Throwable ignored) { } }, 1500);
        } catch (Throwable e) {
            showStartupFallback(e);
        }
    }

    private void showStartupFallback(Throwable e) {
        try {
            LinearLayout root = new LinearLayout(this);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setPadding(48, 64, 48, 48);
            root.setBackgroundColor(Color.rgb(2, 6, 23));
            TextView title = new TextView(this);
            title.setText("BGL RMG Survey");
            title.setTextColor(Color.WHITE);
            title.setTextSize(26);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            root.addView(title);
            TextView body = new TextView(this);
            body.setText("App start problem. Please uninstall and reinstall the latest version, or use the web version.\n\n" + e.getClass().getSimpleName());
            body.setTextColor(Color.rgb(226, 232, 240));
            body.setTextSize(17);
            body.setPadding(0, 28, 0, 28);
            root.addView(body);
            Button web = new Button(this);
            web.setText("Open Web Survey");
            web.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://bitopiit-dev.github.io/RMG-Machine-Maintenance-Survey/"))));
            root.addView(web);
            setContentView(root);
        } catch (Throwable ignored) { }
    }

    @Override protected void onPause() {
        stopVoice();
        if (recordingAudio) stopRecording();
        stopAudioPlayback();
        super.onPause();
    }

    private void stopVoice() {
        if (tts != null) tts.stop();
    }

    @Override protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        clockHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private void initVoice() {
        if (tts != null) return;
        tts = new TextToSpeech(this, status -> { try { if (status == TextToSpeech.SUCCESS) { ttsReady = true; configureFemaleVoice(); } } catch (Throwable ignored) { } });
    }

    private void configureFemaleVoice() {
        try {
        if (tts == null) return;
        Locale[] candidates = bangla ? new Locale[]{new Locale("bn", "BD"), new Locale("bn"), Locale.US, Locale.ENGLISH} : new Locale[]{Locale.US, Locale.ENGLISH};
        Locale chosenLocale = Locale.US;
        for (Locale candidate : candidates) {
            int result = tts.setLanguage(candidate);
            if (result >= TextToSpeech.LANG_AVAILABLE) { chosenLocale = candidate; break; }
        }
        try {
            Voice chosen = null;
            Voice firstSameLanguage = null;
            for (Voice voice : tts.getVoices()) {
                Locale voiceLocale = voice.getLocale();
                if (voiceLocale == null || !voiceLocale.getLanguage().equals(chosenLocale.getLanguage())) continue;
                if (firstSameLanguage == null) firstSameLanguage = voice;
                String name = voice.getName() == null ? "" : voice.getName().toLowerCase(Locale.US);
                String features = voice.getFeatures() == null ? "" : voice.getFeatures().toString().toLowerCase(Locale.US);
                boolean female = name.contains("female") || name.contains("woman") || features.contains("female");
                if (female) { chosen = voice; break; }
            }
            if (chosen == null) chosen = firstSameLanguage;
            if (chosen != null) tts.setVoice(chosen);
        } catch (Exception ignored) {}
        tts.setPitch(1.12f);
        tts.setSpeechRate(0.92f);
        } catch (Throwable ignored) { }
    }

    private void speakQuestion(int idx) {
        if (tts == null || !ttsReady) { Toast.makeText(this, t("ভয়েস প্রস্তুত হচ্ছে, একটু পরে আবার চেষ্টা করুন", "Voice is preparing, please try again shortly"), Toast.LENGTH_SHORT).show(); initVoice(); return; }
        configureFemaleVoice();
        tts.stop();
        String question = questions()[idx];
        String intro = bangla ? ("প্রশ্ন " + (idx + 1) + "। " + question + " অপশনগুলো হলো: ") : ("Question " + (idx + 1) + ". " + question + " The options are: ");
        tts.speak(intro, TextToSpeech.QUEUE_FLUSH, null, "question_" + idx);
        String[] labels = {"5", "4", "3", "2", "1", "N/A"};
        String[] meaningsBn = {"অত্যন্ত সন্তুষ্ট", "সন্তুষ্ট", "মোটামুটি", "অসন্তুষ্ট", "অত্যন্ত অসন্তুষ্ট", "প্রযোজ্য নয়"};
        String[] meaningsEn = {"Highly satisfied", "Satisfied", "Moderate", "Dissatisfied", "Highly dissatisfied", "Not applicable"};
        for (int i = 0; i < labels.length; i++) {
            String option = bangla ? ("অপশন " + labels[i] + ", " + meaningsBn[i] + "।") : ("Option " + labels[i] + ", " + meaningsEn[i] + ".");
            tts.speak(option, TextToSpeech.QUEUE_ADD, null, "option_" + idx + "_" + i);
        }
    }

    private void speakSelection(String label, String meaning) {
        if (tts == null || !ttsReady) return;
        configureFemaleVoice();
        tts.stop();
        String text = bangla ? ("আপনি এই উত্তরটি নির্বাচন করেছেন: অপশন " + label + ", " + meaning + "।") : ("You selected this answer: Option " + label + ", " + meaning + ".");
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "selected_answer");
    }

    private void speakUndo(String label, String meaning) {
        if (tts == null || !ttsReady) return;
        configureFemaleVoice();
        tts.stop();
        String text = bangla ? ("আপনি এই উত্তরটি বাতিল করেছেন: অপশন " + label + ", " + meaning + "।") : ("You removed this answer: Option " + label + ", " + meaning + ".");
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "removed_answer");
    }

    private void playSelectionTone(boolean undo) {
        try {
            ToneGenerator tone = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 85);
            tone.startTone(undo ? ToneGenerator.TONE_PROP_NACK : ToneGenerator.TONE_PROP_ACK, undo ? 120 : 160);
            new Handler(Looper.getMainLooper()).postDelayed(tone::release, 300);
        } catch (Exception ignored) { }
    }

    private String presentDate() { return new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(new Date()); }

    private int themedTextColor(int color) {
        if (!dayMode) return color;
        if (color == Color.WHITE || color == Color.rgb(241, 245, 249)) return Color.rgb(31, 41, 55);
        if (color == Color.rgb(226, 232, 240)) return Color.rgb(51, 65, 85);
        if (color == Color.rgb(221, 214, 254) || color == Color.rgb(196, 181, 253)) return Color.rgb(37, 99, 235);
        if (color == Color.rgb(224, 242, 254)) return Color.rgb(37, 99, 235);
        if (color == Color.rgb(203, 213, 225)) return Color.rgb(100, 116, 139);
        if (color == Color.rgb(253, 224, 171) || color == Color.rgb(250, 204, 21)) return Color.rgb(146, 64, 14);
        if (color == Color.rgb(255, 237, 213)) return Color.rgb(71, 85, 105);
        if (color == Color.rgb(74, 222, 128)) return Color.rgb(21, 128, 61);
        if (color == Color.rgb(148, 163, 184)) return Color.rgb(100, 116, 139);
        return color;
    }

    private int dayCardColor(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[1] = Math.max(0.34f, Math.min(0.62f, hsv[1] * 0.72f));
        hsv[2] = 0.98f;
        return Color.HSVToColor(Color.alpha(color), hsv);
    }

    private boolean isBigTouch() { return "t5".equals(themeMode); }

    private void applyThemeMode(String mode) {
        // Template 05 Industrial Big Touch (first five templates):
        // dark charcoal + safety yellow, flat rows, one question at a time,
        // very large touch buttons, segmented step bar, no progress ring.
        themeMode = "t5";
        dayMode = false;
        neonMode = false;
    }

    private GradientDrawable t5CardBackground() {
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.rgb(30, 33, 40));
        g.setStroke(2, Color.rgb(44, 48, 56));
        g.setCornerRadius(dp(14));
        return g;
    }

    private void saveThemeMode(String mode) {
        applyThemeMode(mode);
        prefs.edit().putString("theme_mode", themeMode).putBoolean("day_mode", dayMode).apply();
    }

    private int neonPaletteColor() {
        int[] colors = {Color.rgb(168, 85, 247), Color.rgb(56, 189, 248), Color.rgb(249, 115, 22), Color.rgb(45, 212, 191), Color.rgb(236, 72, 153), Color.rgb(34, 197, 94)};
        return colors[(neonCardIndex++) % colors.length];
    }

    private int neonDeepColor(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[1] = Math.max(0.58f, Math.min(0.92f, hsv[1]));
        hsv[2] = 0.30f;
        return Color.HSVToColor(Color.alpha(color), hsv);
    }

    private GradientDrawable neonCardBackground() {
        GradientDrawable g = gradient(Color.rgb(3, 8, 20), Color.rgb(6, 17, 34), Color.rgb(9, 25, 47), 22);
        g.setStroke(2, Color.argb(205, Color.red(accent1()), Color.green(accent1()), Color.blue(accent1())));
        return g;
    }

    private void applyStatusBarTheme() {
        try {
            getWindow().setStatusBarColor("t5".equals(themeMode) ? Color.rgb(22, 24, 29) : ("t4".equals(themeMode) ? Color.rgb(14, 77, 100) : (dayMode ? Color.rgb(243, 246, 250) : Color.rgb(2, 6, 23))));
            View decor = getWindow().getDecorView();
            int flags = decor.getSystemUiVisibility();
            if (dayMode && !"t4".equals(themeMode)) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR; else flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            decor.setSystemUiVisibility(flags);
        } catch (Exception ignored) { }
    }

    private void saveCurrentInputs() {
        if (yearInput != null) yearText = yearInput.getText().toString();
        if (unitInput != null) unitText = unitInput.getText().toString();
        if (bestInput != null) bestText = bestInput.getText().toString();
        if (improveInput != null) improveText = improveInput.getText().toString();
        if (suggestionInput != null) suggestionText = suggestionInput.getText().toString();
    }

    private void refreshHeaderScreen() {
        saveCurrentInputs();
        if (headerScreen.equals("results")) showResults(); else showStep();
    }

    private String t(String bn, String en) { return bangla ? bn : en; }
    private String[] questions() {
        ArrayList<String[]> pairs = loadQuestionPairs();
        String[] out = new String[pairs.size()];
        for (int i = 0; i < pairs.size(); i++) out[i] = bangla ? pairs.get(i)[0] : pairs.get(i)[1];
        return out;
    }
    private int questionCount() { return loadQuestionPairs().size(); }
    private void ensureRatingsSize() {
        int count = Math.max(1, questionCount());
        if (ratings.length == count) return;
        int[] next = new int[count];
        Arrays.fill(next, -1);
        System.arraycopy(ratings, 0, next, 0, Math.min(ratings.length, count));
        ratings = next;
    }
    private ArrayList<String[]> defaultQuestionPairs() {
        ArrayList<String[]> pairs = new ArrayList<>();
        for (int i = 0; i < questionsBn.length; i++) pairs.add(new String[]{questionsBn[i], questionsEn[i]});
        return pairs;
    }
    private ArrayList<String[]> loadQuestionPairs() {
        try {
            String saved = prefs.getString("custom_questions_json", "");
            if (!saved.isEmpty()) {
                JSONArray arr = new JSONArray(saved);
                ArrayList<String[]> pairs = new ArrayList<>();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o == null) continue;
                    String bn = o.optString("bn", "").trim();
                    String en = o.optString("en", "").trim();
                    if (bn.isEmpty() && en.isEmpty()) continue;
                    if (bn.isEmpty()) bn = en;
                    if (en.isEmpty()) en = bn;
                    pairs.add(new String[]{bn, en});
                }
                if (!pairs.isEmpty()) return pairs;
            }
        } catch (Exception ignored) { }
        return defaultQuestionPairs();
    }
    private void saveQuestionPairs(ArrayList<String[]> pairs) {
        ArrayList<String[]> cleanPairs = new ArrayList<>();
        for (String[] pair : pairs) {
            String bn = pair[0] == null ? "" : pair[0].trim();
            String en = pair[1] == null ? "" : pair[1].trim();
            if (bn.isEmpty() && en.isEmpty()) continue;
            if (bn.isEmpty()) bn = en;
            if (en.isEmpty()) en = bn;
            cleanPairs.add(new String[]{bn, en});
            if (cleanPairs.size() >= 30) break;
        }
        if (cleanPairs.isEmpty()) cleanPairs = defaultQuestionPairs();
        try {
            JSONArray arr = new JSONArray();
            for (String[] pair : cleanPairs) { JSONObject o = new JSONObject(); o.put("bn", pair[0]); o.put("en", pair[1]); arr.put(o); }
            prefs.edit().putString("custom_questions_json", arr.toString()).apply();
        } catch (Exception ignored) { }
        ensureRatingsSize();
        Arrays.fill(ratings, -1);
        pushSurveyConfig(true);
    }
    private String surveyTitle() { return bangla ? prefs.getString("custom_title_bn", "অভ্যন্তরীণ গ্রাহক সন্তুষ্টি জরিপ") : prefs.getString("custom_title_en", "Internal Customer Satisfaction Survey"); }
    private String surveyHeadline() { return bangla ? prefs.getString("custom_headline_bn", "একবারে একটি প্রশ্ন • বড় বাটনে ট্যাপ করে উত্তর দিন • শেষে সেভ করলে লক হবে") : prefs.getString("custom_headline_en", "One question at a time • Tap a big button to answer • Final save locks the survey"); }
    private int designPreset() { return prefs.getInt("design_preset", 0); }
    private int accent1() { if (isBigTouch()) return Color.rgb(255, 196, 0); int p = designPreset(); return p == 1 ? Color.rgb(37, 99, 235) : (p == 2 ? Color.rgb(34, 197, 94) : (p == 3 ? Color.rgb(168, 85, 247) : Color.rgb(14, 124, 102))); }
    private int accent2() { if (isBigTouch()) return Color.rgb(245, 179, 1); int p = designPreset(); return p == 1 ? Color.rgb(14, 165, 233) : (p == 2 ? Color.rgb(45, 212, 191) : (p == 3 ? Color.rgb(236, 72, 153) : Color.rgb(14, 77, 100))); }
    private int accent3() { if (isBigTouch()) return Color.rgb(229, 72, 77); int p = designPreset(); return p == 1 ? Color.rgb(30, 64, 175) : (p == 2 ? Color.rgb(16, 185, 129) : (p == 3 ? Color.rgb(249, 115, 22) : Color.rgb(255, 209, 102))); }
    private String[] problems() { return bangla ? problemsBn : problemsEn; }
    private String periodLabel() { return periodKey.equals("JAN_JUN") ? t("জানুয়ারি-জুন", "January-June") : t("জুলাই-ডিসেম্বর", "July-December"); }

    private File surveyAudioFile() { return new File(getFilesDir(), "survey_voice_opinion.m4a"); }
    private boolean hasAudio() { File f = surveyAudioFile(); return f.exists() && f.length() > 0; }
    private void updateAudioStatus() {
        if (audioStatus == null) return;
        if (recordingAudio) audioStatus.setText(t("রেকর্ড হচ্ছে... সর্বোচ্চ ১ মিনিট", "Recording... maximum 1 minute"));
        else if (hasAudio()) audioStatus.setText(t("ভয়েস রেকর্ড প্রস্তুত আছে", "Voice recording is ready"));
        else audioStatus.setText(t("ভয়েস রেকর্ড নেই (ঐচ্ছিক)", "No voice recording (optional)"));
        if (recordButton != null) recordButton.setText(recordingAudio ? t("⏹ রেকর্ড থামান", "⏹ Stop Recording") : t("🎙 ভয়েস রেকর্ড করুন", "🎙 Record Voice"));
    }
    private void toggleRecording() {
        if (recordingAudio) { stopRecording(); return; }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) { requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 7001); return; }
        startRecording();
    }
    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 7001) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) startRecording();
            else Toast.makeText(this, t("ভয়েস রেকর্ডের জন্য মাইক্রোফোন অনুমতি লাগবে", "Microphone permission is needed for voice recording"), Toast.LENGTH_SHORT).show();
        }
    }
    private void startRecording() {
        try {
            stopAudioPlayback();
            audioFile = surveyAudioFile();
            recorder = new MediaRecorder();
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            recorder.setAudioEncodingBitRate(64000);
            recorder.setAudioSamplingRate(44100);
            recorder.setMaxDuration(60000);
            recorder.setOutputFile(audioFile.getAbsolutePath());
            recorder.setOnInfoListener((mr, what, extra) -> { if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED) runOnUiThread(this::stopRecording); });
            recorder.prepare();
            recorder.start();
            recordingAudio = true;
            updateAudioStatus();
        } catch (Exception e) {
            recordingAudio = false;
            Toast.makeText(this, t("রেকর্ড শুরু করা যায়নি", "Could not start recording"), Toast.LENGTH_SHORT).show();
            updateAudioStatus();
        }
    }
    private void stopRecording() {
        if (recorder != null) {
            try { recorder.stop(); } catch (Exception ignored) {}
            try { recorder.release(); } catch (Exception ignored) {}
            recorder = null;
        }
        recordingAudio = false;
        updateAudioStatus();
    }
    private void stopAudioPlayback() {
        if (audioPlayer != null) {
            try { audioPlayer.stop(); } catch (Exception ignored) {}
            try { audioPlayer.release(); } catch (Exception ignored) {}
            audioPlayer = null;
        }
    }
    private void playAudio() {
        if (!hasAudio()) { Toast.makeText(this, t("আগে ভয়েস রেকর্ড করুন", "Please record voice first"), Toast.LENGTH_SHORT).show(); return; }
        try {
            stopAudioPlayback();
            audioPlayer = new MediaPlayer();
            audioPlayer.setDataSource(surveyAudioFile().getAbsolutePath());
            audioPlayer.setOnCompletionListener(mp -> stopAudioPlayback());
            audioPlayer.prepare();
            audioPlayer.start();
        } catch (Exception e) { Toast.makeText(this, t("অডিও চালানো যায়নি", "Could not play audio"), Toast.LENGTH_SHORT).show(); }
    }
    private void deleteAudio() {
        stopRecording(); stopAudioPlayback();
        File f = surveyAudioFile(); if (f.exists()) f.delete();
        prefs.edit().remove("pending_audio_base64").remove("pending_audio_name").apply();
        updateAudioStatus();
    }

    // ===== Period lock (C2 fix) =====
    private String currentPeriodKey() {
        java.util.Calendar c = java.util.Calendar.getInstance();
        return c.get(java.util.Calendar.YEAR) + "_" + (c.get(java.util.Calendar.MONTH) < 6 ? "JAN_JUN" : "JUL_DEC");
    }
    private boolean isLockedForCurrentPeriod() {
        String submitted = prefs.getString("submitted_period_key", "");
        if (submitted.isEmpty()) {
            if (prefs.getBoolean("survey_locked", false)) prefs.edit().putBoolean("survey_locked", false).apply();
            return false;
        }
        if (submitted.equals(currentPeriodKey())) return true;
        prefs.edit().putBoolean("survey_locked", false).remove("survey_locked_at").remove("submitted_period_key").apply();
        return false;
    }
    private String appVersion() {
        try { return getPackageManager().getPackageInfo(getPackageName(), 0).versionName; } catch (Exception e) { return "unknown"; }
    }
    private void clearSurveyState() {
        overall = 0; surveyStage = 0; yearText = ""; unitText = ""; bestText = ""; improveText = ""; suggestionText = "";
        ensureRatingsSize(); Arrays.fill(ratings, -1);
        Arrays.fill(problemSelected, false);
        File f = surveyAudioFile(); if (f.exists()) f.delete();
    }

    // ===== Per-submission audio + pending queue (C3 fix) =====
    private File pendingAudioDir() { File d = new File(getFilesDir(), "pending_audio"); if (!d.exists()) d.mkdirs(); return d; }
    private String moveAudioToPending(String id) {
        File src = surveyAudioFile();
        if (!src.exists() || src.length() == 0) return "";
        File dst = new File(pendingAudioDir(), id + ".m4a");
        if (!src.renameTo(dst)) {
            try (FileInputStream in = new FileInputStream(src); FileOutputStream out = new FileOutputStream(dst)) {
                byte[] b = new byte[8192]; int n; while ((n = in.read(b)) > 0) out.write(b, 0, n);
            } catch (Exception e) { src.delete(); return ""; }
            src.delete();
        }
        return dst.getName();
    }
    private String fileBase64(File f) {
        if (f == null || !f.exists() || f.length() == 0) return "";
        try (FileInputStream in = new FileInputStream(f); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] b = new byte[8192]; int n; while ((n = in.read(b)) > 0) out.write(b, 0, n);
            return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
        } catch (Exception e) { return ""; }
    }
    private synchronized JSONArray loadQueue() {
        try {
            JSONArray q = new JSONArray(prefs.getString("pending_queue", "[]"));
            String legacy = prefs.getString("pending_rows", "");
            if (!legacy.trim().isEmpty()) {
                String[] lines = legacy.trim().split("\n");
                String legacyAudio = prefs.getString("pending_audio_base64", "");
                for (String line : lines) {
                    if (line.trim().isEmpty()) continue;
                    String id = UUID.randomUUID().toString();
                    JSONObject o = new JSONObject(); o.put("id", id); o.put("row", line); o.put("audio", "");
                    if (lines.length == 1 && !legacyAudio.isEmpty()) {
                        try {
                            File f = new File(pendingAudioDir(), id + ".m4a");
                            try (FileOutputStream out = new FileOutputStream(f)) { out.write(Base64.decode(legacyAudio, Base64.NO_WRAP)); }
                            o.put("audio", f.getName());
                        } catch (Exception ignored) { }
                    }
                    q.put(o);
                }
                prefs.edit().putString("pending_queue", q.toString()).remove("pending_rows").remove("pending_audio_base64").remove("pending_audio_name").apply();
            }
            return q;
        } catch (Exception e) { return new JSONArray(); }
    }
    private synchronized void saveQueue(JSONArray q) { prefs.edit().putString("pending_queue", q.toString()).apply(); }
    private synchronized void enqueuePending(String id, String row, String audioName) {
        JSONArray q = loadQueue();
        try { JSONObject o = new JSONObject(); o.put("id", id); o.put("row", row); o.put("audio", audioName); q.put(o); } catch (Exception ignored) { }
        saveQueue(q);
    }
    private synchronized int pendingCount() { return loadQueue().length(); }
    private synchronized void logRejected(String row) {
        prefs.edit().putString("sync_rejected_rows", row + "\n" + prefs.getString("sync_rejected_rows", "")).apply();
    }

    private void showSurvey() {
        step = 0; overall = 0; yearText = ""; unitText = ""; bestText = ""; improveText = ""; suggestionText = ""; periodKey = Integer.parseInt(new SimpleDateFormat("MM", Locale.US).format(new Date())) <= 6 ? "JAN_JUN" : "JUL_DEC";
        ensureRatingsSize();
        for (int i = 0; i < ratings.length; i++) ratings[i] = -1;
        for (int i = 0; i < problemSelected.length; i++) problemSelected[i] = false;
        showStep();
    }

    private int heightDp() { return (int) (getResources().getDisplayMetrics().heightPixels / getResources().getDisplayMetrics().density); }
    private int dp(int value) { return (int) (value * getResources().getDisplayMetrics().density); }
    private int statusBarHeight() { int id = getResources().getIdentifier("status_bar_height", "dimen", "android"); return id > 0 ? getResources().getDimensionPixelSize(id) : dp(24); }
    private boolean compact() { return heightDp() < 780; }
    private boolean tiny() { return heightDp() < 660; }

    private void animateIn(View view, int delayMs) {
        view.setAlpha(0f);
        view.setTranslationY(dp(18));
        view.animate().alpha(1f).translationY(0f).setStartDelay(delayMs).setDuration(420).start();
    }
    private void pulse(View view) {
        ObjectAnimator sx = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.08f);
        sx.setDuration(900); sx.setRepeatMode(ValueAnimator.REVERSE); sx.setRepeatCount(ValueAnimator.INFINITE); sx.start();
        ObjectAnimator sy = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.08f);
        sy.setDuration(900); sy.setRepeatMode(ValueAnimator.REVERSE); sy.setRepeatCount(ValueAnimator.INFINITE); sy.start();
    }
    private void pop(View view) {
        view.animate().cancel();
        view.setScaleX(1f); view.setScaleY(1f);
        view.animate().scaleX(1.06f).scaleY(1.06f).setDuration(110).withEndAction(() -> view.animate().scaleX(1f).scaleY(1f).setDuration(140).start()).start();
    }

    private LinearLayout screenRoot() { return screenRoot(false); }

    private LinearLayout screenRoot(boolean fixed) {
        FrameLayout frame = new FrameLayout(this);
        neonCardIndex = 0;
        applyStatusBarTheme();
        frame.addView(new AnimatedBackgroundView(this, themeMode), new FrameLayout.LayoutParams(-1, -1));
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(8), statusBarHeight() + dp(8), dp(8), fixed ? dp(58) : dp(24));
        root.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        if (fixed) {
            frame.addView(root, new FrameLayout.LayoutParams(-1, -1));
        } else {
            ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true);
            root.setMinimumHeight(getResources().getDisplayMetrics().heightPixels);
            scroll.addView(root); frame.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
        }
        TextView signature = text("@2026 K A Rahman", 13, true, neonMode ? Color.rgb(103, 232, 249) : (dayMode ? Color.rgb(14, 77, 100) : Color.rgb(250, 204, 21)));
        signature.setGravity(Gravity.END);
        signature.setPadding(14, 8, 14, 8);
        signature.setBackground(neonMode ? gradient(Color.argb(195, 5, 10, 28), Color.argb(170, 30, 27, 75), 999) : (dayMode ? gradient(Color.rgb(255, 255, 255), Color.rgb(238, 243, 248), 999) : gradient(Color.argb(150, 15, 23, 42), Color.argb(110, 69, 26, 3), 999)));
        FrameLayout.LayoutParams sigParams = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
        sigParams.setMargins(0, 0, 18, 16);
        frame.addView(signature, sigParams);
        setContentView(frame);
        return root;
    }

    private AnimatedToggleView animatedToggle(String leftLabel, String rightLabel, boolean leftSelected, String description) {
        AnimatedToggleView toggle = new AnimatedToggleView(this, leftLabel, rightLabel, leftSelected, themeMode);
        toggle.setContentDescription(description);
        return toggle;
    }

    private void addHeader(LinearLayout root, String subtitle) {
        LinearLayout hero = card(Color.rgb(15, 23, 42), Color.rgb(76, 29, 149), Color.rgb(190, 24, 93));
        if (!isBigTouch()) hero.setBackground(gradient(Color.rgb(14, 77, 100), Color.rgb(14, 124, 102), 18));
        LinearLayout controlBar = row(); controlBar.setGravity(Gravity.CENTER_VERTICAL);
        AnimatedToggleView langToggle = animatedToggle("BN", "EN", bangla, t("ভাষা বদলান", "Switch language"));
        langToggle.setOnClickListener(v -> langToggle.animateToggle(() -> { bangla = !bangla; prefs.edit().putBoolean("bangla", bangla).apply(); showStep(); }));
        LinearLayout.LayoutParams langParams = new LinearLayout.LayoutParams(0, dp(42), 1); langParams.setMargins(0, 0, dp(6), 0); controlBar.addView(langToggle, langParams);
        LinearLayout shareBtn = row(); shareBtn.setGravity(Gravity.CENTER); shareBtn.setContentDescription(t("অ্যাপ শেয়ার করুন", "Share app"));
        if ("t5".equals(themeMode)) { GradientDrawable sb = new GradientDrawable(); sb.setColor(Color.rgb(255, 196, 0)); sb.setCornerRadius(999); shareBtn.setBackground(sb); } else shareBtn.setBackground(gradient(Color.rgb(10, 61, 79), Color.rgb(14, 124, 102), 999));
        shareBtn.setPadding(dp(8), dp(8), dp(8), dp(8));
        ShareIconView shareIcon = new ShareIconView(this); shareIcon.setLayoutParams(new LinearLayout.LayoutParams(dp(18), dp(18))); shareBtn.addView(shareIcon);
        TextView shareText = text(t("শেয়ার", "Share"), 12, true, Color.WHITE); shareText.setTextColor("t5".equals(themeMode) ? Color.rgb(26, 22, 2) : Color.WHITE); shareText.setPadding(dp(4), 0, 0, 0); shareBtn.addView(shareText);
        shareBtn.setOnClickListener(v -> { pop(shareBtn); showShareDialog(); });
        LinearLayout.LayoutParams shareParams = new LinearLayout.LayoutParams(0, dp(42), 1); shareParams.setMargins(0, 0, dp(6), 0); controlBar.addView(shareBtn, shareParams);
        LinearLayout adminBtn = row(); adminBtn.setGravity(Gravity.CENTER); adminBtn.setContentDescription(t("অ্যাডমিন লগইন", "Admin login"));
        if ("t5".equals(themeMode)) { GradientDrawable ab = new GradientDrawable(); ab.setColor(Color.rgb(30, 33, 40)); ab.setStroke(2, Color.rgb(44, 48, 56)); ab.setCornerRadius(999); adminBtn.setBackground(ab); } else adminBtn.setBackground(gradient(Color.rgb(255, 255, 255), Color.rgb(238, 243, 248), 999));
        adminBtn.setPadding(dp(8), dp(8), dp(8), dp(8));
        TextView adminText = text(t("অ্যাডমিন", "Admin"), 12, true, Color.rgb(14, 77, 100)); adminText.setTextColor("t5".equals(themeMode) ? Color.rgb(255, 196, 0) : Color.rgb(14, 77, 100)); adminText.setGravity(Gravity.CENTER); adminBtn.addView(adminText);
        adminBtn.setOnClickListener(v -> { pop(adminBtn); showAdminLogin(); });
        controlBar.addView(adminBtn, new LinearLayout.LayoutParams(0, dp(42), 1));
        hero.addView(controlBar);
        LinearLayout titleRow = row(); titleRow.setGravity(Gravity.CENTER_VERTICAL);
        KodaAvatarView avatar = new KodaAvatarView(this); int avatarSize = (int) (((step >= 1 && step <= 10) ? 44 : (compact() ? 54 : 66)) * getResources().getDisplayMetrics().density); LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(avatarSize, avatarSize); avatarParams.setMargins(0, 4, 14, 4); avatar.setLayoutParams(avatarParams); titleRow.addView(avatar);
        LinearLayout titleCol = new LinearLayout(this); titleCol.setOrientation(LinearLayout.VERTICAL); titleCol.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
        TextView surveyTitleView = text(surveyTitle(), tiny() ? 19 : (compact() ? 22 : 27), true, Color.WHITE); surveyTitleView.setTextColor(Color.WHITE); titleCol.addView(surveyTitleView);
        TextView surveyDateView = text("⌁ " + t("আজকের তারিখ: ", "Today: ") + presentDate(), compact() ? 12 : 14, true, Color.rgb(188, 217, 228)); surveyDateView.setTextColor(Color.rgb(188, 217, 228)); titleCol.addView(surveyDateView);
        titleRow.addView(titleCol); hero.addView(titleRow);
        TextView subtitleView = text(subtitle, compact() ? 13 : 15, true, Color.WHITE); subtitleView.setTextColor(Color.WHITE);
        GradientDrawable subtitleBg = "t5".equals(themeMode) ? t5CardBackground() : gradient(Color.rgb(10, 61, 79), Color.rgb(10, 61, 79), 14); if (!"t5".equals(themeMode)) subtitleBg.setStroke(2, Color.argb(120, 255, 255, 255)); subtitleView.setBackground(subtitleBg); subtitleView.setPadding(dp(10), dp(8), dp(10), dp(8));
        hero.addView(subtitleView);
        root.addView(hero);
    }

    private void showShareDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(16), dp(20), dp(8));
        box.addView(text(t("অ্যাপ শেয়ার করুন", "Share the app"), 20, true, Color.rgb(15, 23, 42)));
        box.addView(text(t("QR কোড স্ক্যান করে অ্যাপ ডাউনলোড করা যাবে।", "Scan the QR code to download the app."), 14, false, Color.rgb(51, 65, 85)));
        ImageView qr = new ImageView(this);
        qr.setImageBitmap(appQrBitmap());
        qr.setContentDescription(t("অ্যাপ ডাউনলোডের QR কোড", "App download QR code"));
        LinearLayout.LayoutParams qrParams = new LinearLayout.LayoutParams(dp(230), dp(230));
        qrParams.gravity = Gravity.CENTER_HORIZONTAL;
        qrParams.setMargins(0, dp(8), 0, dp(8));
        qr.setLayoutParams(qrParams);
        box.addView(qr);
        TextView link = text(APP_SHARE_URL, 12, false, Color.rgb(3, 105, 161));
        link.setGravity(Gravity.CENTER);
        box.addView(link);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(box).create();
        Button share = primaryButton(t("শেয়ার করুন", "Share"));
        share.setOnClickListener(v -> { dialog.dismiss(); shareApp(); });
        box.addView(share);
        Button copy = secondaryButton(t("লিংক কপি করুন", "Copy link"));
        copy.setOnClickListener(v -> copyAppLink());
        box.addView(copy);
        Button close = secondaryButton(t("বন্ধ করুন", "Close"));
        close.setOnClickListener(v -> dialog.dismiss());
        box.addView(close);
        dialog.show();
    }

    private void shareApp() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "BGL RMG Survey");
        intent.putExtra(Intent.EXTRA_TEXT, t("BGL RMG Survey অ্যাপ ডাউনলোড করুন: ", "Download the BGL RMG Survey app: ") + APP_SHARE_URL);
        startActivity(Intent.createChooser(intent, t("অ্যাপ শেয়ার করুন", "Share app")));
    }

    private void copyAppLink() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) clipboard.setPrimaryClip(ClipData.newPlainText("BGL RMG Survey", APP_SHARE_URL));
        Toast.makeText(this, t("লিংক কপি হয়েছে", "Link copied"), Toast.LENGTH_SHORT).show();
    }

    private Bitmap appQrBitmap() {
        byte[] packed = Base64.decode(APP_QR_PACKED, Base64.DEFAULT);
        int quiet = 4;
        int scale = 12;
        int pixels = (APP_QR_SIZE + quiet * 2) * scale;
        Bitmap bitmap = Bitmap.createBitmap(pixels, pixels, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint();
        paint.setColor(Color.WHITE);
        canvas.drawRect(0, 0, pixels, pixels, paint);
        paint.setColor(Color.BLACK);
        for (int y = 0; y < APP_QR_SIZE; y++) {
            for (int x = 0; x < APP_QR_SIZE; x++) {
                int bit = y * APP_QR_SIZE + x;
                boolean dark = ((packed[bit / 8] >> (7 - (bit % 8))) & 1) == 1;
                if (dark) canvas.drawRect((x + quiet) * scale, (y + quiet) * scale, (x + quiet + 1) * scale, (y + quiet + 1) * scale, paint);
            }
        }
        return bitmap;
    }

    private void showStep() {
        headerScreen = "survey";
        stopVoice();
        if (isLockedForCurrentPeriod()) { showLockedScreen(); return; }
        LinearLayout root = screenRoot();
        addHeader(root, surveyHeadline());
        addSurveyWidget(root);
        showInfoStep(root);
        ensureRatingsSize();
        int totalQ = questionCount();
        if (surveyStage > totalQ + 1) surveyStage = totalQ + 1;
        if (surveyStage < totalQ) {
            // Template 05 Industrial Big Touch: one question at a time, big touch buttons.
            showQuestionStep(root, surveyStage);
            addStepNav(root);
        } else if (surveyStage == totalQ) {
            showProblemStep(root);
            addStepNav(root);
        } else {
            showCommentStep(root);
            showOverallStep(root);
            addStepNav(root);
            root.addView(text(t("সেভ করার পর উত্তর আর পরিবর্তন করা যাবে না।", "After saving, answers cannot be changed."), 13, true, Color.rgb(253, 224, 171)));
        }
        for (int i = 0; i < root.getChildCount(); i++) animateIn(root.getChildAt(i), Math.min(i * 55, 520));
    }

    // Template 05 navigation: Back (hidden on step 0) + big yellow
    // Next. On the final step the Next button becomes Save & Lock, gated on overall.
    private void addStepNav(LinearLayout root) {
        LinearLayout nav = row();
        nav.setPadding(0, dp(16), 0, 0);
        if (surveyStage > 0) {
            Button back = new Button(this);
            back.setText("←");
            back.setTextSize(22);
            back.setTypeface(Typeface.DEFAULT_BOLD);
            back.setTextColor("t5".equals(themeMode) ? Color.rgb(245, 248, 255) : Color.rgb(234, 244, 255));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.TRANSPARENT);
            bg.setStroke(dp(2), "t5".equals(themeMode) ? Color.rgb(44, 48, 56) : Color.argb(77, 255, 255, 255));
            bg.setCornerRadius(dp("t5".equals(themeMode) ? 14 : 16));
            back.setBackground(bg);
            back.setMinHeight(dp("t5".equals(themeMode) ? 54 : 60));
            back.setMinimumHeight(dp("t5".equals(themeMode) ? 54 : 60));
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp("t5".equals(themeMode) ? 58 : 64), dp("t5".equals(themeMode) ? 54 : 60));
            bp.setMargins(0, 0, dp(10), 0);
            back.setLayoutParams(bp);
            back.setContentDescription(t("পেছনে যান", "Go back"));
            back.setOnClickListener(v -> { saveCurrentInputs(); surveyStage--; showStep(); });
            nav.addView(back);
        }
        Button next = new Button(this);
        int totalQ = questionCount();
        boolean isFinal = surveyStage > totalQ;
        next.setText(isFinal ? t("সেভ করুন ও লক করুন ✓", "Save and Lock ✓") : (surveyStage == totalQ ? t("পরের ধাপ →", "Next step →") : t("পরের প্রশ্ন →", "Next question →")));
        next.setTextSize(19);
        next.setTypeface(Typeface.DEFAULT_BOLD);
        next.setTextColor(Color.rgb(26, 22, 2));
        GradientDrawable ng = gradient(Color.rgb(255, 196, 0), Color.rgb(255, 196, 0), "t5".equals(themeMode) ? 14 : 16);
        next.setBackground(ng);
        next.setMinHeight(dp("t5".equals(themeMode) ? 54 : 60));
        next.setMinimumHeight(dp("t5".equals(themeMode) ? 54 : 60));
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(0, dp("t5".equals(themeMode) ? 54 : 60), 1);
        next.setLayoutParams(np);
        stepNextButton = next;
        updateStepNav();
        next.setOnClickListener(v -> {
            saveCurrentInputs();
            if (isFinal) { submitStep(); return; }
            surveyStage++;
            showStep();
        });
        nav.addView(next);
        root.addView(nav);
    }

    private void updateStepNav() {
        if (stepNextButton == null) return;
        int totalQ = questionCount();
        boolean isFinal = surveyStage > totalQ;
        boolean enabled = isFinal ? overall != 0 : (surveyStage == totalQ || (surveyStage >= 0 && surveyStage < ratings.length && ratings[surveyStage] != -1));
        stepNextButton.setEnabled(enabled);
        stepNextButton.setAlpha(enabled ? 1f : 0.3f);
    }

    private String stepLabel() {
        int totalQ = questionCount();
        if (surveyStage < totalQ) return t("প্রশ্ন ", "Step ") + (surveyStage + 1) + " / " + (totalQ + 2);
        if (surveyStage == totalQ) return t("সমস্যা", "Problems") + " / " + (totalQ + 2);
        return t("সামগ্রিক", "Overall") + " / " + (totalQ + 2);
    }

    private GradientDrawable segmentBg(boolean on) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(on ? Color.rgb(255, 196, 0) : ("t5".equals(themeMode) ? Color.rgb(44, 48, 56) : Color.argb(36, 255, 255, 255)));
        g.setCornerRadius(dp(3));
        return g;
    }

    private void showLockedScreen() {
        headerScreen = "locked";
        stopVoice();
        LinearLayout root = screenRoot();
        addHeader(root, t("জরিপ জমা হয়েছে • লক করা আছে", "Survey submitted • Locked"));
        LinearLayout locked = card(Color.rgb(20, 83, 45), Color.rgb(8, 47, 73), Color.rgb(76, 29, 149));
        locked.addView(text("🔒", 34, true, Color.WHITE));
        locked.addView(text(t("আপনার উত্তর সেভ হয়ে লক হয়েছে", "Your answers are saved and locked"), 24, true, Color.WHITE));
        locked.addView(text(t("এই ডিভাইস থেকে এই জরিপ পিরিয়ডে আগেই জমা হয়েছে। আবার জমা দিতে অ্যাডমিন আনলক লাগবে।", "This device has already submitted in this survey period. Admin unlock is required to submit again."), 15, false, Color.WHITE));
        String lockedAt = prefs.getString("survey_locked_at", "");
        if (!lockedAt.isEmpty()) locked.addView(text(t("সেভের সময়: ", "Saved at: ") + lockedAt, 14, true, Color.rgb(253, 224, 171)));
        root.addView(locked);
        Button results = primaryButton(t("ফলাফল দেখুন", "View Results")); results.setOnClickListener(v -> showResults()); root.addView(results);
        Button admin = secondaryButton(t("অ্যাডমিন প্যানেল", "Admin Panel")); admin.setOnClickListener(v -> showAdminLogin()); root.addView(admin);
    }

    private void addSurveyWidget(LinearLayout root) {
        ensureRatingsSize();
        int totalQuestions = Math.max(1, questionCount());
        int answered = 0; for (int r : ratings) if (r != -1) answered++;
        int pct = Math.round(answered * 100f / totalQuestions);
        LinearLayout widget = card(Color.rgb(8, 47, 73), Color.rgb(14, 116, 144), Color.rgb(124, 58, 237));
        LinearLayout top = row(); top.setGravity(Gravity.CENTER_VERTICAL);
        TextView icon = text("✓", compact() ? 24 : 30, true, "t5".equals(themeMode) ? Color.rgb(255, 196, 0) : Color.rgb(103, 232, 249));
        GradientDrawable iconBg;
        if ("t5".equals(themeMode)) { iconBg = new GradientDrawable(); iconBg.setColor(Color.rgb(42, 37, 16)); iconBg.setStroke(3, Color.rgb(255, 196, 0)); iconBg.setCornerRadius(999); }
        else { iconBg = gradient(Color.rgb(5, 20, 38), Color.rgb(8, 47, 73), 999); iconBg.setStroke(3, Color.rgb(34, 211, 238)); } icon.setBackground(iconBg); icon.setGravity(Gravity.CENTER); icon.setPadding(compact() ? 16 : 22, 8, compact() ? 16 : 22, 8); top.addView(icon);
        LinearLayout titles = new LinearLayout(this); titles.setOrientation(LinearLayout.VERTICAL); titles.setPadding(18, 0, 0, 0);
        titles.addView(text(t("মেইনটেন্যান্স সার্ভিস জরিপ", "Maintenance Service Survey"), compact() ? 17 : 20, true, Color.WHITE));
        titles.addView(text(t("সেলাই বিভাগের মতামত • নামবিহীন", "Sewing Department Opinion • Anonymous"), compact() ? 12 : 14, false, Color.rgb(224, 242, 254)));
        top.addView(titles); widget.addView(top); pulse(icon);
        // Template 05 Industrial Big Touch: 12 yellow step segments, no progress ring.
        segmentBar = row();
        for (int i = 0; i < 12; i++) {
            View seg = new View(this);
            seg.setBackground(segmentBg(i <= surveyStage));
            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(0, dp(8), 1);
            sp.setMargins(dp(2), dp(14), dp(2), dp(4));
            seg.setLayoutParams(sp);
            segmentBar.addView(seg);
        }
        widget.addView(segmentBar);
        // Template 05 has no progress ring: show the step label as plain bold yellow text.
        progressRing = null;
        stepText = text(stepLabel(), 14, true, Color.rgb(255, 196, 0));
        widget.addView(stepText);
        widget.addView(text(surveyTitle(), 15, false, Color.rgb(169, 178, 189)));
        surveyProgressBar = null;
        surveyProgressLabel = null;
        View divider = new View(this); if ("t5".equals(themeMode)) { GradientDrawable dv = new GradientDrawable(); dv.setColor(Color.rgb(44, 48, 56)); divider.setBackground(dv); } else divider.setBackground(gradient(Color.rgb(14, 124, 102), Color.rgb(255, 209, 102), 999)); LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(-1, dp(2)); dividerParams.setMargins(0, dp(6), 0, dp(4)); divider.setLayoutParams(dividerParams); widget.addView(divider);
        TextView inspire = text(t("আপনার মতামতই উন্নতির শক্তি", "Your opinion is the power of improvement"), 14, true, Color.WHITE); inspire.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD_ITALIC));
        inspire.setGravity(Gravity.CENTER);
        widget.addView(inspire); pulse(inspire);
        if (!tiny()) widget.addView(text(t("আপনার মতামত মেইনটেন্যান্স সার্ভিস উন্নত করতে সাহায্য করবে।", "Your opinion will help improve maintenance service."), 12, false, Color.rgb(224, 242, 254)));
        root.addView(widget);
    }

    private CircularStatView circularStat(String label, String value, float progress) {
        CircularStatView stat = new CircularStatView(this, label, value, progress);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(compact() ? 96 : 112), 1); p.setMargins(4, 8, 4, 8); stat.setLayoutParams(p);
        return stat;
    }

    private LinearLayout statBox(String label, String value) {
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setGravity(Gravity.CENTER); box.setPadding(10, compact() ? 7 : 12, 10, compact() ? 7 : 12); GradientDrawable boxBg = neonMode ? gradient(Color.argb(58, 34, 211, 238), Color.argb(38, 168, 85, 247), 18) : (dayMode ? gradient(Color.rgb(248, 250, 252), Color.rgb(238, 243, 248), 18) : gradient(Color.argb(70, 255, 255, 255), Color.argb(35, 255, 255, 255), 18)); if (dayMode) boxBg.setStroke(2, Color.rgb(215, 224, 234)); box.setBackground(boxBg);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(5, 8, 5, 8); box.setLayoutParams(p);
        TextView v = text(value, compact() ? 17 : 20, true, Color.WHITE); v.setGravity(Gravity.CENTER); box.addView(v);
        TextView l = text(label, 12, false, Color.rgb(224, 242, 254)); l.setGravity(Gravity.CENTER); box.addView(l);
        return box;
    }

    private void updateSurveyProgress() {
        ensureRatingsSize();
        int totalQuestions = Math.max(1, questionCount());
        int answered = 0; for (int r : ratings) if (r != -1) answered++;
        if (answeredStat != null) answeredStat.setStat(answered + "/" + totalQuestions, answered / (float) totalQuestions);
        if (completeStat != null) completeStat.setStat(Math.round(answered * 100f / totalQuestions) + "%", answered / (float) totalQuestions);
        if (surveyProgressBar != null) { surveyProgressBar.setMax(totalQuestions); surveyProgressBar.setProgress(answered); }
        if (surveyProgressLabel != null) surveyProgressLabel.setText(answered + "/" + totalQuestions);
        // Template 05: % counts rated questions + overall (denominator 11); no ring shown.
        int answeredWithOverall = answered + (overall != 0 ? 1 : 0);
        int pct = Math.round(answeredWithOverall * 100f / 11f);
        if (progressRing != null) progressRing.setStat(pct + "%", answeredWithOverall / 11f);
        if (stepText != null) stepText.setText(stepLabel());
        if (segmentBar != null) for (int i = 0; i < segmentBar.getChildCount(); i++) segmentBar.getChildAt(i).setBackground(segmentBg(i <= surveyStage));
        updateStepNav();
    }

    private void addClockWidget(LinearLayout root) {
        LinearLayout clock = card(Color.rgb(2, 6, 23), Color.rgb(76, 29, 149), Color.rgb(249, 115, 22));
        LinearLayout top = row(); top.setGravity(Gravity.CENTER_VERTICAL);
        TextView live = text("● LIVE", 13, true, Color.rgb(74, 222, 128)); top.addView(live);
        TextView zone = text("Asia/Dhaka", 13, false, Color.rgb(203, 213, 225)); zone.setGravity(Gravity.END); top.addView(zone);
        clock.addView(top);
        LinearLayout timeRow = row(); timeRow.setGravity(Gravity.CENTER);
        clockTime = text("00:00", 54, true, Color.WHITE); clockTime.setGravity(Gravity.CENTER); timeRow.addView(clockTime);
        LinearLayout secBox = new LinearLayout(this); secBox.setOrientation(LinearLayout.VERTICAL); secBox.setGravity(Gravity.CENTER); secBox.setPadding(14, 0, 0, 0);
        clockSecond = text(":00", 24, true, Color.rgb(253, 224, 171)); clockSecond.setGravity(Gravity.CENTER); secBox.addView(clockSecond);
        TextView secLabel = text(t("সেকেন্ড", "SEC"), 11, true, Color.rgb(196, 181, 253)); secLabel.setGravity(Gravity.CENTER); secBox.addView(secLabel);
        timeRow.addView(secBox); clock.addView(timeRow);
        clockDate = text("", 18, true, Color.WHITE); clockDate.setGravity(Gravity.CENTER); clock.addView(clockDate);
        TextView fancy = text(t("লাইভ সময় • তারিখ • সেকেন্ড", "Live Time • Date • Seconds"), 13, false, Color.rgb(203, 213, 225)); fancy.setGravity(Gravity.CENTER); clock.addView(fancy);
        root.addView(clock);
        updateClock();
    }

    private void updateClock() {
        if (clockTime == null || clockDate == null || clockSecond == null) return;
        Date now = new Date();
        Locale locale = bangla ? new Locale("bn", "BD") : Locale.ENGLISH;
        clockTime.setText(new SimpleDateFormat("hh:mm", Locale.US).format(now));
        clockSecond.setText(":" + new SimpleDateFormat("ss", Locale.US).format(now));
        String ampm = new SimpleDateFormat("a", Locale.US).format(now);
        String date = new SimpleDateFormat("EEEE, dd MMM yyyy", locale).format(now);
        clockDate.setText(date + " • " + ampm);
    }

    private void showInfoStep(LinearLayout root) {
        LinearLayout info = darkCard();
        info.addView(text(t("জরিপ তথ্য", "Survey Information"), 21, true, Color.WHITE));
        info.addView(text(t("নামবিহীন জরিপ। নাম, কর্মী আইডি, লাইন নম্বর, মোবাইল নম্বর বা স্বাক্ষর লিখবেন না।", "Anonymous survey. Do not write name, employee ID, line number, mobile number, or signature."), 14, false, Color.rgb(253, 224, 171)));
        yearInput = input(t("জরিপের বছর (2026)", "Survey year (2026)")); yearInput.setText(yearText); info.addView(yearInput);
        unitInput = input(t("কারখানা/ইউনিট (ঐচ্ছিক)", "Factory/Unit (optional)")); unitInput.setText(unitText); info.addView(unitInput);
        LinearLayout periodRow = row(); periodRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView leftPeriod = text(t("জানুয়ারি-জুন", "January-June"), 15, true, Color.WHITE); leftPeriod.setGravity(Gravity.END); leftPeriod.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1)); periodRow.addView(leftPeriod);
        SwitchToggleView periodSwitch = new SwitchToggleView(this, periodKey.equals("JUL_DEC")); periodSwitch.setContentDescription(t("জরিপের সময় বদলান", "Switch survey period")); periodSwitch.setLayoutParams(new LinearLayout.LayoutParams(dp(88), dp(44))); periodSwitch.setOnClickListener(v -> periodSwitch.animateToggle(() -> periodKey = periodKey.equals("JAN_JUN") ? "JUL_DEC" : "JAN_JUN")); periodRow.addView(periodSwitch);
        TextView rightPeriod = text(t("জুলাই-ডিসেম্বর", "July-December"), 15, true, Color.WHITE); rightPeriod.setGravity(Gravity.START); rightPeriod.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1)); periodRow.addView(rightPeriod);
        info.addView(periodRow); root.addView(info);
        LinearLayout infoActions = row();
        Button results = secondaryButton(t("ফলাফল দেখুন", "View Results")); results.setOnClickListener(v -> showResults()); results.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
        Button admin = secondaryButton(t("অ্যাডমিন প্যানেল", "Admin Panel")); admin.setOnClickListener(v -> showAdminLogin()); admin.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
        infoActions.addView(results); infoActions.addView(admin); root.addView(infoActions);
    }

    // Template 05 option label: coloured dot, value, meaning;
    // big-touch theme adds a yellow ✓ prefix when selected.
    private SpannableString optionLabel(String label, int value, String meaning, boolean selected) {
        int dotColor = label.equals("N/A") ? Color.rgb(157, 176, 189) : (value == 5 ? Color.rgb(29, 158, 117) : (value == 4 ? Color.rgb(122, 199, 79) : (value == 3 ? Color.rgb(245, 179, 1) : (value == 2 ? Color.rgb(240, 118, 43) : Color.rgb(229, 72, 77)))));
        String prefix = (selected && isBigTouch()) ? "✓ " : "";
        SpannableString s = new SpannableString(prefix + "● " + label + " • " + meaning);
        s.setSpan(new ForegroundColorSpan(dotColor), prefix.length(), prefix.length() + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (selected && isBigTouch()) s.setSpan(new ForegroundColorSpan(Color.rgb(255, 196, 0)), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return s;
    }

    private void showQuestionStep(LinearLayout root, int idx) {
        LinearLayout q = darkCard();
        TextView badge = text(t("প্রশ্ন ", "Question ") + (idx + 1) + "/" + questionCount(), 14, true, Color.WHITE); badge.setBackground(dayMode ? gradient(Color.rgb(14, 77, 100), Color.rgb(14, 124, 102), 999) : gradient(Color.rgb(124, 58, 237), Color.rgb(249, 115, 22), 999)); badge.setGravity(Gravity.CENTER); badge.setPadding(18, 10, 18, 10); if ("t5".equals(themeMode)) { GradientDrawable bb = new GradientDrawable(); bb.setColor(Color.rgb(255, 196, 0)); bb.setCornerRadius(999); badge.setBackground(bb); badge.setTextColor(Color.rgb(26, 22, 2)); } else if (dayMode) badge.setTextColor(Color.WHITE); q.addView(badge);
        q.setMinimumHeight(0);
        TextView qText = text(questions()[idx], tiny() ? 18 : (compact() ? 20 : 23), true, Color.WHITE);
        qText.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        qText.setLineSpacing(0, 1.18f);
        qText.setPadding(2, 8, 2, 8);
        q.addView(qText);
        if (isBigTouch()) q.addView(text(t("বড় বাটনে ট্যাপ করে উত্তর দিন", "Tap a big button to answer"), 14, false, Color.rgb(169, 189, 212)));
        LinearLayout voiceBar = row(); voiceBar.setGravity(Gravity.CENTER_VERTICAL);
        voiceBar.setBackground("t5".equals(themeMode) ? t5CardBackground() : (neonMode ? gradient(Color.argb(70, 34, 211, 238), Color.argb(45, 168, 85, 247), 22) : (dayMode ? gradient(Color.rgb(238, 243, 248), Color.rgb(226, 232, 240), 22) : gradient(Color.argb(55, 255, 255, 255), Color.argb(25, 255, 255, 255), 22))));
        voiceBar.setPadding(8, 6, 8, 6);
        TextView voiceLabel = text(t("ভয়েস", "Voice"), 13, true, dayMode ? Color.rgb(18, 53, 91) : Color.rgb(253, 224, 171));
        voiceLabel.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
        voiceBar.addView(voiceLabel);
        Button play = chip(t("▶ শুনুন", "▶ Listen"), false); play.setTextSize(14); play.setMinWidth(0); play.setMinimumWidth(0); play.setPadding(18, 8, 18, 8); play.setContentDescription(t("প্রশ্ন শুনুন", "Listen to question")); play.setOnClickListener(v -> speakQuestion(idx)); voiceBar.addView(play);
        Button pause = chip(t("⏸ থামান", "⏸ Pause"), false); pause.setTextSize(14); pause.setMinWidth(0); pause.setMinimumWidth(0); pause.setPadding(18, 8, 18, 8); pause.setContentDescription(t("ভয়েস থামান", "Pause voice")); pause.setOnClickListener(v -> { stopVoice(); Toast.makeText(this, t("ভয়েস থামানো হয়েছে", "Voice paused"), Toast.LENGTH_SHORT).show(); }); voiceBar.addView(pause);
        q.addView(voiceBar);
        String[] labels = {"5", "4", "3", "2", "1", "N/A"};
        String[] meaningsBn = {"অত্যন্ত সন্তুষ্ট", "সন্তুষ্ট", "মোটামুটি", "অসন্তুষ্ট", "অত্যন্ত অসন্তুষ্ট", "প্রযোজ্য নয়"};
        String[] meaningsEn = {"Highly satisfied", "Satisfied", "Moderate", "Dissatisfied", "Highly dissatisfied", "Not applicable"};
        List<Button> buttons = new ArrayList<>();
        // Big touch: one full-width 62dp button per row; otherwise 2-column grid.
        int perRow = isBigTouch() ? 1 : 2;
        for (int i = 0; i < labels.length; i += perRow) {
            LinearLayout orow = row(); orow.setGravity(Gravity.CENTER);
            for (int j = i; j < Math.min(i + perRow, labels.length); j++) {
                String label = labels[j]; int value = label.equals("N/A") ? 0 : Integer.parseInt(label);
                String meaning = bangla ? meaningsBn[j] : meaningsEn[j];
                Button b = optionButton(optionLabel(label, value, meaning, ratings[idx] == value), ratings[idx] == value); buttons.add(b);
                if (isBigTouch()) { b.setTextSize(19); b.setGravity(Gravity.CENTER); b.setPadding(18, 10, 18, 10); b.setMinimumHeight(dp(54)); b.setMinHeight(dp(54)); }
                else { b.setTextSize(compact() ? 13 : 15); b.setGravity(Gravity.CENTER); b.setPadding(8, compact() ? 10 : 14, 8, compact() ? 10 : 14); }
                LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, -2, 1); bp.setMargins(3, 3, 3, 3); b.setLayoutParams(bp);
                final String selectedLabel = label; final String selectedMeaning = meaning;
                b.setOnClickListener(v -> {
                    boolean undo = ratings[idx] == value;
                    ratings[idx] = undo ? -1 : value;
                    prefs.edit().putInt("rating_" + idx, ratings[idx]).apply();
                    for (int k = 0; k < buttons.size(); k++) {
                        int v2 = labels[k].equals("N/A") ? 0 : Integer.parseInt(labels[k]);
                        buttons.get(k).setText(optionLabel(labels[k], v2, bangla ? meaningsBn[k] : meaningsEn[k], !undo && buttons.get(k) == b));
                        styleOption(buttons.get(k), !undo && buttons.get(k) == b);
                    }
                    pop(b); playSelectionTone(undo); updateSurveyProgress();
                    if (undo) speakUndo(selectedLabel, selectedMeaning); else speakSelection(selectedLabel, selectedMeaning);
                });
                orow.addView(b);
            }
            q.addView(orow);
        }
        root.addView(q);
    }

    private void showProblemStep(LinearLayout root) {
        LinearLayout prob = darkCard();
        LinearLayout head = row(); head.setGravity(Gravity.CENTER_VERTICAL);
        TextView headIcon = text("⚠", 20, true, Color.WHITE); headIcon.setGravity(Gravity.CENTER); headIcon.setBackground(dayMode ? gradient(Color.rgb(180, 83, 9), Color.rgb(146, 64, 14), 999) : gradient(Color.rgb(249, 115, 22), Color.rgb(236, 72, 153), 999)); headIcon.setPadding(20, 10, 20, 10); if ("t5".equals(themeMode)) { GradientDrawable hb = new GradientDrawable(); hb.setColor(Color.rgb(255, 196, 0)); hb.setCornerRadius(999); headIcon.setBackground(hb); headIcon.setTextColor(Color.rgb(26, 22, 2)); } else if (dayMode) headIcon.setTextColor(Color.WHITE); head.addView(headIcon);
        LinearLayout headText = new LinearLayout(this); headText.setOrientation(LinearLayout.VERTICAL); headText.setPadding(16, 0, 0, 0);
        headText.addView(text(t("বেশি দেখা যায় এমন সমস্যা", "Common Problems"), 21, true, Color.WHITE));
        headText.addView(text(t("যেগুলো প্রযোজ্য, সেগুলোতে টিক দিন।", "Select all that apply."), 13, false, Color.rgb(203, 213, 225)));
        head.addView(headText);
        prob.addView(head);
        TextView selectedCount = text("", 13, true, Color.rgb(253, 224, 171));
        prob.addView(selectedCount);
        Runnable updateCount = () -> {
            int count = 0; for (boolean selected : problemSelected) if (selected) count++;
            selectedCount.setText(t("নির্বাচিত সমস্যা: ", "Selected problems: ") + count);
        };
        for (int j = 0; j < problems().length; j++) {
            final int idx = j;
            CheckBox c = new CheckBox(this);
            c.setText(problems()[j]);
            c.setTextSize(compact() ? 15 : 17);
            c.setTextColor(dayMode ? Color.rgb(15, 23, 42) : Color.rgb(241, 245, 249));
            c.setTypeface(Typeface.DEFAULT_BOLD);
            c.setLineSpacing(0, 1.12f);
            c.setPadding(18, 14, 18, 14);
            GradientDrawable cbBg = "t5".equals(themeMode) ? t5CardBackground() : (neonMode ? gradient(Color.rgb(7, 17, 39), Color.rgb(12, 26, 54), 20) : (dayMode ? gradient(Color.rgb(255, 255, 255), Color.rgb(248, 250, 252), 20) : gradient(Color.argb(48, 255, 255, 255), Color.argb(24, 255, 255, 255), 20)));
            if (dayMode) cbBg.setStroke(2, Color.rgb(219, 228, 236)); else if (neonMode) cbBg.setStroke(2, Color.rgb(45, 212, 191));
            c.setBackground(cbBg);
            c.setButtonTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}}, new int[]{"t5".equals(themeMode) ? Color.rgb(255, 196, 0) : (dayMode ? Color.rgb(14, 124, 102) : Color.rgb(34, 197, 94)), dayMode ? Color.rgb(100, 116, 139) : Color.rgb(203, 213, 225)}));
            c.setChecked(problemSelected[j]);
            c.setOnCheckedChangeListener((buttonView, isChecked) -> { problemSelected[idx] = isChecked; updateCount.run(); });
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2); cp.setMargins(0, 5, 0, 5); c.setLayoutParams(cp);
            prob.addView(c);
        }
        updateCount.run();
        root.addView(prob);
    }

    private void showCommentStep(LinearLayout root) {
        LinearLayout comments = darkCard();
        comments.addView(text(t("আপনার মতামত", "Your Opinion"), 21, true, Color.WHITE));
        bestInput = input(t("সবচেয়ে ভালো বিষয়", "Best area")); bestInput.setText(bestText); comments.addView(bestInput);
        improveInput = input(t("সবচেয়ে বেশি উন্নতি প্রয়োজন", "Area needing most improvement")); improveInput.setText(improveText); comments.addView(improveInput);
        suggestionInput = input(t("উন্নয়নমূলক পরামর্শ", "Improvement suggestion")); suggestionInput.setText(suggestionText); comments.addView(suggestionInput);
        comments.addView(text(t("ভয়েস মতামত (ঐচ্ছিক)", "Voice Opinion (optional)"), 17, true, Color.WHITE));
        comments.addView(text(t("লেখার পাশাপাশি চাইলে ভয়েস রেকর্ড পাঠাতে পারবেন।", "You can also send a voice recording with your written opinion."), 13, false, Color.rgb(203, 213, 225)));
        audioStatus = text("", 14, true, Color.rgb(253, 224, 171)); comments.addView(audioStatus);
        LinearLayout audioRow = row();
        recordButton = secondaryButton(t("🎙 ভয়েস রেকর্ড করুন", "🎙 Record Voice")); recordButton.setOnClickListener(v -> toggleRecording()); recordButton.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1)); audioRow.addView(recordButton);
        Button playAudio = secondaryButton(t("▶ শুনুন", "▶ Play")); playAudio.setOnClickListener(v -> playAudio()); playAudio.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1)); audioRow.addView(playAudio);
        Button deleteAudio = secondaryButton(t("মুছুন", "Delete")); deleteAudio.setOnClickListener(v -> deleteAudio()); deleteAudio.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1)); audioRow.addView(deleteAudio);
        comments.addView(audioRow);
        updateAudioStatus();
        root.addView(comments);
    }

    private void saveComments(EditText best, EditText improve, EditText suggestion) { bestText = best.getText().toString(); improveText = improve.getText().toString(); suggestionText = suggestion.getText().toString(); }

    private void showOverallStep(LinearLayout root) {
        LinearLayout over = card(Color.rgb(76, 29, 149), Color.rgb(190, 24, 93), Color.rgb(249, 115, 22));
        over.addView(text(t("সামগ্রিক সন্তুষ্টি", "Overall Satisfaction"), 23, true, Color.WHITE));
        over.addView(text(t("শেষে আপনার সামগ্রিক মূল্যায়ন দিন।", "Please give your overall rating."), 15, false, Color.WHITE));
        LinearLayout orow = row(); List<Button> obuttons = new ArrayList<>();
        for (int n = 5; n >= 1; n--) {
            final int val = n;
            Button b = chip(String.valueOf(n), overall == val);
            obuttons.add(b);
            b.setOnClickListener(v -> {
                boolean undo = overall == val;
                overall = undo ? 0 : val;
                for (Button x : obuttons) styleChip(x, !undo && x == b);
                pop(b); playSelectionTone(undo); updateSurveyProgress();
                if (undo) speakUndo(String.valueOf(val), bangla ? "সামগ্রিক সন্তুষ্টি" : "Overall satisfaction"); else speakSelection(String.valueOf(val), bangla ? "সামগ্রিক সন্তুষ্টি" : "Overall satisfaction");
            });
            orow.addView(b);
        }
        over.addView(orow); root.addView(over);
    }

    private void submitStep() {
        if (isLockedForCurrentPeriod()) { showLockedScreen(); return; }
        saveCurrentInputs();
        ensureRatingsSize();
        int total = 0, max = 0; StringBuilder scores = new StringBuilder();
        for (int r : ratings) {
            if (r == -1) { Toast.makeText(this, t("সব প্রশ্নে মূল্যায়ন দিন", "Please rate all questions"), Toast.LENGTH_SHORT).show(); return; }
            scores.append(r == 0 ? "N/A" : String.valueOf(r)).append(";");
            if (r > 0) { total += r; max += 5; }
        }
        if (overall == 0) { Toast.makeText(this, t("সামগ্রিক সন্তুষ্টি নির্বাচন করুন", "Please select overall satisfaction"), Toast.LENGTH_SHORT).show(); return; }
        String yearTrim = yearText == null ? "" : yearText.trim();
        if (!yearTrim.isEmpty() && !yearTrim.matches("20\\d{2}")) { Toast.makeText(this, t("সঠিক বছর দিন (যেমন 2026)", "Enter a valid year (e.g. 2026)"), Toast.LENGTH_SHORT).show(); return; }
        if (yearTrim.isEmpty()) yearTrim = new SimpleDateFormat("yyyy", Locale.US).format(new Date());
        String lockKey = currentPeriodKey();
        StringBuilder probs = new StringBuilder(); for (int i = 0; i < problemSelected.length; i++) if (problemSelected[i]) probs.append(problemsBn[i]).append(" | ");
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
        if (recordingAudio) stopRecording();
        String row = time + "," + clean(yearTrim) + "," + clean(periodLabel()) + "," + clean(unitText) + "," + scores + "," + total + "," + max + "," + overall + "," + clean(probs.toString()) + "," + clean(bestText) + "," + clean(improveText) + "," + clean(suggestionText) + "," + clean(lockKey);
        String submissionId = UUID.randomUUID().toString();
        String audioName = moveAudioToPending(submissionId);
        enqueuePending(submissionId, row, audioName);
        prefs.edit().putString("rows", row + "\n" + prefs.getString("rows", "")).putBoolean("survey_locked", true).putString("survey_locked_at", time).putString("submitted_period_key", lockKey).apply();
        clearSurveyState();
        syncPendingCentral(false);
        Toast.makeText(this, t("ধন্যবাদ! আপনার মতামত জমা হয়েছে।", "Thank you! Your opinion has been submitted."), Toast.LENGTH_LONG).show();
        showLockedScreen();
    }

    private void showAdminLogin() {
        stopVoice();
        headerScreen = "admin";
        LinearLayout root = screenRoot();
        LinearLayout hero = card(Color.rgb(69, 26, 3), Color.rgb(180, 83, 9), Color.rgb(124, 58, 237));
        hero.addView(text("BGL ADMIN", 15, true, Color.rgb(253, 224, 171)));
        hero.addView(text(t("অ্যাডমিন ইন্টারফেস", "Admin Interface"), 30, true, Color.WHITE));
        hero.addView(text(t("ড্যাশবোর্ড, ফলাফল, প্রশ্ন ও রিপোর্ট পরিচালনা করুন", "Manage dashboard, results, questions and reports"), 15, false, Color.WHITE));
        root.addView(hero);
        LinearLayout login = darkCard();
        login.addView(text(t("অ্যাডমিন / মনিটর লগইন", "Admin / Monitor Login"), 22, true, Color.WHITE));
        login.addView(text(t("Firebase অ্যাডমিন ইমেইল ও পাসওয়ার্ড দিন", "Enter Firebase admin email and password"), 14, false, Color.rgb(253, 224, 171)));
        EditText email = input(t("অ্যাডমিন ইমেইল", "Admin email")); email.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS); login.addView(email);
        EditText pin = input(t("পাসওয়ার্ড দিন", "Enter password")); pin.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD); login.addView(pin);
        root.addView(login);
        root.addView(spacer());
        Button enter = primaryButton(t("ড্যাশবোর্ডে ঢুকুন", "Enter Dashboard"));
        enter.setOnClickListener(v -> firebaseAdminSignIn(email.getText().toString().trim(), pin.getText().toString()));
        root.addView(enter);
        Button back = secondaryButton(t("জরিপে ফিরুন", "Back to Survey")); back.setOnClickListener(v -> showStep()); root.addView(back);
    }

    private String firebaseApiKey() {
        String saved = prefs.getString("firebase_api_key", "").trim();
        return saved.isEmpty() ? FIREBASE_WEB_API_KEY : saved;
    }
    private String firebaseAdminEmail() {
        String saved = prefs.getString("firebase_admin_email", "").trim();
        return saved.isEmpty() ? FIREBASE_ADMIN_EMAIL : saved;
    }
    private String firebaseMonitorEmail() {
        String saved = prefs.getString("firebase_monitor_email", "").trim();
        return saved.isEmpty() ? FIREBASE_MONITOR_EMAIL : saved;
    }
    private void firebaseAdminSignIn(String email, String password) {
        String apiKey = firebaseApiKey();
        String adminEmail = firebaseAdminEmail();
        if (apiKey.isEmpty() || adminEmail.isEmpty()) { Toast.makeText(this, t("Firebase Auth সেটআপ বাকি আছে", "Firebase Auth setup is pending"), Toast.LENGTH_SHORT).show(); return; }
        if (email.isEmpty() || password.isEmpty()) { Toast.makeText(this, t("ইমেইল ও পাসওয়ার্ড দিন", "Enter email and password"), Toast.LENGTH_SHORT).show(); return; }
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("email", email); body.put("password", password); body.put("returnSecureToken", true);
                String response = httpPostJson("https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + apiKey, body.toString());
                if (response == null) throw new Exception("sign-in failed");
                JSONObject json = new JSONObject(response);
                String signedEmail = json.optString("email", email);
                String role = resolveRole(json, signedEmail, adminEmail);
                if (role.isEmpty()) throw new Exception("not authorized");
                adminIdToken = json.optString("idToken", "");
                adminRefreshToken = json.optString("refreshToken", "");
                adminTokenExpiryMs = System.currentTimeMillis() + Math.max(60, json.optLong("expiresIn", 3600) - 60) * 1000L;
                prefs.edit().putString("firebase_id_token", adminIdToken).putString("firebase_refresh_token", adminRefreshToken).putLong("firebase_token_expiry", adminTokenExpiryMs).putString("firebase_signed_email", signedEmail).apply();
                runOnUiThread(() -> { adminRole = role; adminDataLoaded = false; adminDataStatus = ""; showAdminPanel(); });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, t("লগইন ব্যর্থ হয়েছে", "Login failed"), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
    private boolean ensureAdminToken() {
        if (adminIdToken.isEmpty()) { adminIdToken = prefs.getString("firebase_id_token", ""); adminRefreshToken = prefs.getString("firebase_refresh_token", ""); adminTokenExpiryMs = prefs.getLong("firebase_token_expiry", 0); }
        if (!adminIdToken.isEmpty() && System.currentTimeMillis() < adminTokenExpiryMs) return true;
        String apiKey = firebaseApiKey();
        if (apiKey.isEmpty() || adminRefreshToken.isEmpty()) return false;
        try {
            String body = "grant_type=refresh_token&refresh_token=" + java.net.URLEncoder.encode(adminRefreshToken, "UTF-8");
            String response = httpPostForm("https://securetoken.googleapis.com/v1/token?key=" + apiKey, body);
            if (response == null) return false;
            JSONObject json = new JSONObject(response);
            adminIdToken = json.optString("id_token", "");
            String nextRefresh = json.optString("refresh_token", "");
            if (!nextRefresh.isEmpty()) adminRefreshToken = nextRefresh;
            adminTokenExpiryMs = System.currentTimeMillis() + Math.max(60, json.optLong("expires_in", 3600) - 60) * 1000L;
            prefs.edit().putString("firebase_id_token", adminIdToken).putString("firebase_refresh_token", adminRefreshToken).putLong("firebase_token_expiry", adminTokenExpiryMs).apply();
            return !adminIdToken.isEmpty();
        } catch (Exception e) { return false; }
    }
    private String adminAuthUrl(String path) {
        String url = centralBaseUrl() + path;
        if (ensureAdminToken()) url += "?auth=" + adminIdToken;
        return url;
    }
    private void clearAdminAuth() {
        centralRowsCache.clear(); centralResponseCount = -1; centralInstallCount = -1;
        adminRole = ""; adminIdToken = ""; adminRefreshToken = ""; adminTokenExpiryMs = 0;
        prefs.edit().remove("firebase_id_token").remove("firebase_refresh_token").remove("firebase_token_expiry").remove("firebase_signed_email").apply();
    }

    // ===== Monitor management (admin only) =====
    private final ArrayList<String[]> monitorsCache = new ArrayList<>();
    private boolean monitorsLoaded = false;
    private boolean monitorsLoading = false;

    private String resolveRole(JSONObject json, String signedEmail, String adminEmail) {
        if (signedEmail.equalsIgnoreCase(adminEmail)) return "admin";
        String uid = json.optString("localId", "");
        String token = json.optString("idToken", "");
        if (uid.isEmpty() || token.isEmpty()) return "";
        String body = httpGet(centralBaseUrl() + "/monitors/" + uid + ".json?auth=" + token);
        if (body != null && !body.trim().isEmpty() && !body.trim().equals("null")) return "monitor";
        return "";
    }

    private boolean httpDelete(String urlText) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlText).openConnection();
            conn.setRequestMethod("DELETE"); conn.setConnectTimeout(10000); conn.setReadTimeout(10000);
            int code = conn.getResponseCode();
            return code >= 200 && code < 300;
        } catch (Exception e) { return false; } finally { if (conn != null) conn.disconnect(); }
    }

    private void loadMonitors() {
        if (monitorsLoading) return;
        monitorsLoading = true;
        new Thread(() -> {
            String body = httpGet(adminAuthUrl("/monitors.json"));
            ArrayList<String[]> list = new ArrayList<>();
            try {
                if (body != null && !body.trim().equals("null")) {
                    JSONObject all = new JSONObject(body);
                    Iterator<String> keys = all.keys();
                    while (keys.hasNext()) {
                        String uid = keys.next();
                        JSONObject o = all.optJSONObject(uid);
                        if (o == null) continue;
                        list.add(new String[]{uid, o.optString("email"), o.optString("added_at")});
                    }
                }
            } catch (Exception ignored) { }
            Collections.sort(list, (a, b) -> a[1].compareToIgnoreCase(b[1]));
            final boolean ok = body != null;
            runOnUiThread(() -> {
                monitorsCache.clear(); monitorsCache.addAll(list);
                monitorsLoaded = true; monitorsLoading = false;
                if (!ok) Toast.makeText(this, t("মনিটর তালিকা লোড হয়নি", "Could not load monitor list"), Toast.LENGTH_SHORT).show();
                if ("admin".equals(headerScreen) && "admin".equals(adminRole)) showAdminPanel();
            });
        }).start();
    }

    private void addMonitor(String email, String password) {
        final String cleanEmail = email.trim().toLowerCase(Locale.US);
        if (!cleanEmail.contains("@") || password.length() < 6) { Toast.makeText(this, t("সঠিক ইমেইল ও কমপক্ষে ৬ অক্ষরের পাসওয়ার্ড দিন", "Enter a valid email and a password of at least 6 characters"), Toast.LENGTH_LONG).show(); return; }
        if (cleanEmail.equalsIgnoreCase(firebaseAdminEmail())) { Toast.makeText(this, t("অ্যাডমিন ইমেইল মনিটর হতে পারবে না", "Admin email cannot be a monitor"), Toast.LENGTH_SHORT).show(); return; }
        Toast.makeText(this, t("মনিটর যোগ হচ্ছে...", "Adding monitor..."), Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            String message;
            try {
                JSONObject body = new JSONObject();
                body.put("email", cleanEmail); body.put("password", password); body.put("returnSecureToken", true);
                String response = httpPostJson("https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=" + firebaseApiKey(), body.toString());
                if (response == null) response = httpPostJson("https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + firebaseApiKey(), body.toString());
                if (response == null) {
                    message = t("এই ইমেইলে আগে থেকেই অ্যাকাউন্ট আছে, পাসওয়ার্ড মেলেনি", "An account already exists for this email and the password did not match");
                } else {
                    String uid = new JSONObject(response).optString("localId", "");
                    JSONObject entry = new JSONObject();
                    entry.put("email", cleanEmail);
                    entry.put("added_at", new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date()));
                    entry.put("added_by", prefs.getString("firebase_signed_email", "admin"));
                    boolean ok = !uid.isEmpty() && httpPut(adminAuthUrl("/monitors/" + uid + ".json"), entry.toString());
                    message = ok ? t("মনিটর যোগ হয়েছে", "Monitor added") : t("মনিটর সেভ হয়নি। Firebase Rules ঠিক আছে কিনা দেখুন", "Monitor not saved. Check Firebase Rules");
                }
            } catch (Exception e) { message = t("মনিটর যোগ করা যায়নি", "Could not add monitor"); }
            final String finalMessage = message;
            runOnUiThread(() -> { Toast.makeText(this, finalMessage, Toast.LENGTH_LONG).show(); monitorsLoaded = false; loadMonitors(); });
        }).start();
    }

    private void confirmRemoveMonitor(String uid, String email) {
        new AlertDialog.Builder(this)
            .setTitle(t("মনিটর বাদ দিন", "Remove Monitor"))
            .setMessage(email + "\n\n" + t("এই মনিটর আর ড্যাশবোর্ড দেখতে পারবে না।", "This monitor will no longer see the dashboard."))
            .setPositiveButton(t("বাদ দিন", "Remove"), (d, w) -> new Thread(() -> {
                boolean ok = httpDelete(adminAuthUrl("/monitors/" + uid + ".json"));
                runOnUiThread(() -> { Toast.makeText(this, ok ? t("মনিটর বাদ দেওয়া হয়েছে", "Monitor removed") : t("বাদ দেওয়া যায়নি", "Could not remove"), Toast.LENGTH_SHORT).show(); monitorsLoaded = false; loadMonitors(); });
            }).start())
            .setNegativeButton(t("বাতিল", "Cancel"), null)
            .show();
    }

    private LinearLayout monitorManagerCard() {
        if (!monitorsLoaded) loadMonitors();
        LinearLayout box = darkCard();
        box.addView(text(t("মনিটর ব্যবস্থাপনা", "Monitor Management"), 20, true, Color.WHITE));
        box.addView(text(t("মনিটর শুধু ড্যাশবোর্ড, ফলাফল ও রিপোর্ট দেখতে পারবে, কোনো সেটিং বদলাতে পারবে না।", "Monitors can only view the dashboard, results and reports. They cannot change settings."), 14, false, Color.rgb(203, 213, 225)));
        if (!monitorsLoaded) box.addView(text(t("লোড হচ্ছে...", "Loading..."), 14, false, Color.rgb(253, 224, 171)));
        else if (monitorsCache.isEmpty()) box.addView(text(t("এখনো কোনো মনিটর নেই।", "No monitors yet."), 14, false, Color.rgb(253, 224, 171)));
        for (String[] m : monitorsCache) {
            LinearLayout item = row(); item.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout info = new LinearLayout(this); info.setOrientation(LinearLayout.VERTICAL); info.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
            info.addView(text(m[1], 15, true, Color.WHITE));
            if (!m[2].isEmpty()) info.addView(text(t("যোগ: ", "Added: ") + m[2], 12, false, Color.rgb(203, 213, 225)));
            item.addView(info);
            Button remove = chip(t("বাদ দিন", "Remove"), false);
            remove.setOnClickListener(v -> confirmRemoveMonitor(m[0], m[1]));
            item.addView(remove);
            box.addView(item);
        }
        EditText monitorEmail = input(t("মনিটরের ইমেইল", "Monitor email"));
        monitorEmail.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        box.addView(monitorEmail);
        EditText monitorPass = input(t("পাসওয়ার্ড (কমপক্ষে ৬ অক্ষর)", "Password (at least 6 characters)"));
        monitorPass.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        box.addView(monitorPass);
        Button add = primaryButton(t("মনিটর যোগ করুন", "Add Monitor"));
        add.setOnClickListener(v -> addMonitor(monitorEmail.getText().toString(), monitorPass.getText().toString()));
        box.addView(add);
        box.addView(text(t("এই ইমেইল ও পাসওয়ার্ড মনিটরকে জানিয়ে দিন। সে অ্যাপের অ্যাডমিন বাটন থেকে লগইন করবে।", "Share this email and password with the monitor. They log in from the app's Admin button."), 13, false, Color.rgb(253, 224, 171)));
        return box;
    }

    private void unlockSurveyForAdmin() {
        String auditTime = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
        String auditRow = auditTime + " | " + prefs.getString("firebase_signed_email", "admin") + " | " + prefs.getString("submitted_period_key", "");
        prefs.edit().putString("unlock_audit_rows", auditRow + "\n" + prefs.getString("unlock_audit_rows", "")).apply();
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("survey_locked", false);
        editor.remove("survey_locked_at");
        editor.remove("submitted_period_key");
        for (int i = 0; i < 60; i++) editor.remove("rating_" + i);
        editor.apply();
        Toast.makeText(this, t("সার্ভে আনলক হয়েছে", "Survey unlocked"), Toast.LENGTH_SHORT).show();
        showSurvey();
    }

    private void showAdminPanel() {
        stopVoice();
        headerScreen = "admin";
        if (!adminDataLoaded) loadAdminCentralData();
        checkWeeklyReportDue();
        LinearLayout root = screenRoot();
        boolean isAdmin = "admin".equals(adminRole);
        ArrayList<String> displayRows = displayRows();
        int total = 0, max = 0, today = 0;
        String todayText = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        for (String line : displayRows) {
            String[] p = line.split(",", -1);
            if (p.length > 6) { total += safeInt(p[5]); max += safeInt(p[6]); }
            if (p.length > 0 && p[0].startsWith(todayText)) today++;
        }
        int pct = max == 0 ? 0 : Math.round(total * 100f / max);
        int pendingCount = pendingCount();
        LinearLayout hero = card(Color.rgb(69, 26, 3), Color.rgb(180, 83, 9), Color.rgb(124, 58, 237));
        hero.addView(text(isAdmin ? "BGL ADMIN DASHBOARD" : "BGL MONITOR DASHBOARD", 14, true, Color.rgb(253, 224, 171)));
        hero.addView(text(t("জরিপ ড্যাশবোর্ড", "Survey Dashboard"), 27, true, Color.WHITE));
        hero.addView(text(isAdmin ? t("ইনস্টল, সম্পূর্ণ জরিপ, ফলাফল ও গ্রাফ", "Installs, completed surveys, results and graph") : t("মনিটর ভিউ: ড্যাশবোর্ড ও ফলাফল", "Monitor view: dashboard and results"), 15, false, Color.WHITE));
        root.addView(hero);
        LinearLayout adminActions = row();
        Button backToUser = secondaryButton(t("ইউজার ইন্টারফেসে ফিরুন", "Back to User Interface")); backToUser.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1)); backToUser.setOnClickListener(v -> showStep()); adminActions.addView(backToUser);
        Button logout = primaryButton(t("লগআউট", "Logout")); logout.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1)); logout.setOnClickListener(v -> { clearAdminAuth(); adminDataLoaded = false; adminDataStatus = ""; Toast.makeText(this, t("লগআউট হয়েছে", "Logged out"), Toast.LENGTH_SHORT).show(); showStep(); }); adminActions.addView(logout);
        root.addView(adminActions);
        LinearLayout stats = row();
        stats.addView(statBox(t("ইনস্টল ডিভাইস", "Installed Devices"), centralInstallCount >= 0 ? String.valueOf(centralInstallCount) : t("লোড হচ্ছে", "Loading")));
        stats.addView(statBox(t("সম্পূর্ণ জরিপ", "Completed"), String.valueOf(displayRows.size())));
        stats.addView(statBox(t("আজকে", "Today"), String.valueOf(today)));
        root.addView(stats);
        LinearLayout stats2 = row();
        stats2.addView(statBox(t("সন্তুষ্টি", "Satisfaction"), pct + "%"));
        stats2.addView(statBox(t("প্রশ্ন সংখ্যা", "Questions"), String.valueOf(questionCount())));
        stats2.addView(statBox("Pending", String.valueOf(pendingCount)));
        root.addView(stats2);
        if (!adminDataStatus.isEmpty()) root.addView(text(adminDataStatus, 13, false, Color.rgb(203, 213, 225)));
        Button refresh = secondaryButton(t("ড্যাশবোর্ড রিফ্রেশ করুন", "Refresh Dashboard")); refresh.setOnClickListener(v -> { adminDataLoaded = false; adminDataStatus = ""; showAdminPanel(); }); root.addView(refresh);
        if (isAdmin) { Button unlock = primaryButton(t("🔓 সার্ভে আনলক / নতুন সার্ভে", "🔓 Unlock Survey / New Survey")); unlock.setOnClickListener(v -> unlockSurveyForAdmin()); root.addView(unlock); }
        LinearLayout graphCard = darkCard();
        graphCard.addView(text(t("রেটিং গ্রাফ", "Rating Graph"), 20, true, Color.WHITE));
        AdminGraphView graph = new AdminGraphView(this, ratingCounts(displayRows));
        graph.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(220)));
        graphCard.addView(graph);
        root.addView(graphCard);
        LinearLayout list = darkCard();
        list.addView(text(t("তারিখসহ জরিপ ফলাফল", "Survey Results with Date"), 20, true, Color.WHITE));
        if (displayRows.isEmpty()) list.addView(text(t("এখনো কেউ জরিপ সম্পূর্ণ করেনি।", "No one has completed the survey yet."), 15, false, Color.rgb(203, 213, 225)));
        int limit = Math.min(displayRows.size(), 50);
        for (int i = 0; i < limit; i++) {
            final int index = i;
            String row = displayRows.get(i);
            String[] p = row.split(",", -1);
            String when = p.length > 0 ? p[0] : "";
            String unit = p.length > 3 ? p[3] : "";
            String overallText = p.length > 7 ? p[7] : "";
            LinearLayout item = darkCard();
            item.addView(text("#" + (i + 1) + "  •  " + when, 17, true, Color.WHITE));
            item.addView(text(t("ইউনিট: ", "Unit: ") + (unit.isEmpty() ? t("দেওয়া হয়নি", "Not given") : unit) + "  •  " + t("সামগ্রিক: ", "Overall: ") + overallText + "/5", 14, false, Color.rgb(203, 213, 225)));
            item.setOnClickListener(v -> showResponseDetails(row, index));
            list.addView(item);
        }
        if (displayRows.size() > limit) list.addView(text(t("সর্বশেষ ৫০টি ফলাফল দেখানো হচ্ছে।", "Showing latest 50 results."), 13, false, Color.rgb(203, 213, 225)));
        root.addView(list);
        LinearLayout reports = darkCard();
        reports.addView(text(t("সাপ্তাহিক রিপোর্ট", "Weekly Report"), 20, true, Color.WHITE));
        reports.addView(text(t("পরবর্তী অটো রিপোর্ট: ", "Next auto report: ") + weeklyNextText(), 14, false, Color.rgb(203, 213, 225)));
        Button csv = primaryButton(t("CSV রিপোর্ট শেয়ার করুন", "Share CSV Report")); csv.setOnClickListener(v -> shareCsv(joinRows(displayRows))); reports.addView(csv);
        Button pdf = secondaryButton(t("PDF রিপোর্ট শেয়ার করুন", "Share PDF Report")); pdf.setOnClickListener(v -> sharePdfReport()); reports.addView(pdf);
        Button weekly = secondaryButton(t("এখন সাপ্তাহিক রিপোর্ট তৈরি করুন", "Generate Weekly Report Now")); weekly.setOnClickListener(v -> generateWeeklyReportNow()); reports.addView(weekly);
        root.addView(reports);
        if (isAdmin) {
            LinearLayout settings = darkCard();
            settings.addView(text(t("শিরোনাম ও হেডলাইন", "Title & Headline"), 20, true, Color.WHITE));
            EditText titleBn = input("Bangla title"); titleBn.setText(prefs.getString("custom_title_bn", "অভ্যন্তরীণ গ্রাহক সন্তুষ্টি জরিপ")); settings.addView(titleBn);
            EditText titleEn = input("English title"); titleEn.setText(prefs.getString("custom_title_en", "Internal Customer Satisfaction Survey")); settings.addView(titleEn);
            EditText headlineBn = input("Bangla headline"); headlineBn.setText(prefs.getString("custom_headline_bn", "সব প্রশ্ন এক পেজে • স্ক্রল করে উত্তর দিন • শেষে সেভ করলে লক হবে")); settings.addView(headlineBn);
            EditText headlineEn = input("English headline"); headlineEn.setText(prefs.getString("custom_headline_en", "All questions on one page • Scroll to answer • Final save locks the survey")); settings.addView(headlineEn);
            Button saveTitle = primaryButton(t("শিরোনাম সেভ করুন", "Save Title")); saveTitle.setOnClickListener(v -> { prefs.edit().putString("custom_title_bn", titleBn.getText().toString().trim()).putString("custom_title_en", titleEn.getText().toString().trim()).putString("custom_headline_bn", headlineBn.getText().toString().trim()).putString("custom_headline_en", headlineEn.getText().toString().trim()).apply(); pushSurveyConfig(true); showAdminPanel(); }); settings.addView(saveTitle);
            root.addView(settings);
            LinearLayout qManager = darkCard();
            qManager.addView(text(t("প্রশ্ন পরিচালনা", "Question Manager"), 20, true, Color.WHITE));
            qManager.addView(text(t("প্রশ্ন এডিট, ডিলিট, রিপ্লেস, যোগ বা কমাতে পারবেন।", "Edit, delete, replace, add or reduce questions."), 14, false, Color.rgb(203, 213, 225)));
            ArrayList<String[]> pairs = loadQuestionPairs();
            for (int i = 0; i < pairs.size(); i++) {
                final int index = i;
                LinearLayout item = darkCard();
                item.addView(text(t("প্রশ্ন ", "Question ") + (i + 1), 17, true, Color.WHITE));
                final EditText qBn = input("Bangla question"); qBn.setText(pairs.get(i)[0]); item.addView(qBn);
                final EditText qEn = input("English question"); qEn.setText(pairs.get(i)[1]); item.addView(qEn);
                Button saveQ = secondaryButton(t("সেভ / রিপ্লেস করুন", "Save / Replace")); saveQ.setOnClickListener(v -> { ArrayList<String[]> next = loadQuestionPairs(); next.set(index, new String[]{qBn.getText().toString(), qEn.getText().toString()}); saveQuestionPairs(next); Toast.makeText(this, t("প্রশ্ন সেভ হয়েছে", "Question saved"), Toast.LENGTH_SHORT).show(); showAdminPanel(); }); item.addView(saveQ);
                Button deleteQ = secondaryButton(t("প্রশ্ন ডিলিট করুন", "Delete Question")); deleteQ.setOnClickListener(v -> { ArrayList<String[]> next = loadQuestionPairs(); if (next.size() <= 1) { Toast.makeText(this, t("কমপক্ষে ১টি প্রশ্ন থাকতে হবে", "At least 1 question is required"), Toast.LENGTH_SHORT).show(); return; } next.remove(index); saveQuestionPairs(next); Toast.makeText(this, t("প্রশ্ন ডিলিট হয়েছে", "Question deleted"), Toast.LENGTH_SHORT).show(); showAdminPanel(); }); item.addView(deleteQ);
                qManager.addView(item);
            }
            final EditText newBn = input("New Bangla question"); qManager.addView(newBn);
            final EditText newEn = input("New English question"); qManager.addView(newEn);
            Button addQ = primaryButton(t("নতুন প্রশ্ন যোগ করুন", "Add New Question")); addQ.setOnClickListener(v -> { ArrayList<String[]> next = loadQuestionPairs(); next.add(new String[]{newBn.getText().toString(), newEn.getText().toString()}); saveQuestionPairs(next); Toast.makeText(this, t("প্রশ্ন যোগ হয়েছে", "Question added"), Toast.LENGTH_SHORT).show(); showAdminPanel(); }); qManager.addView(addQ);
            Button resetQ = secondaryButton(t("ডিফল্ট প্রশ্ন ফিরিয়ে আনুন", "Restore Default Questions")); resetQ.setOnClickListener(v -> { saveQuestionPairs(defaultQuestionPairs()); showAdminPanel(); }); qManager.addView(resetQ);
            root.addView(qManager);
            LinearLayout design = darkCard();
            design.addView(text(t("ইন্টারফেস ডিজাইন", "Interface Design"), 20, true, Color.WHITE));
            String[] designNames = {t("নিয়ন", "Neon"), t("অফিসিয়াল নেভি", "Official Navy"), t("এমারল্ড", "Emerald"), t("ভায়োলেট গোল্ড", "Violet Gold")};
            for (int i = 0; i < designNames.length; i++) {
                final int preset = i;
                Button b = chip(designNames[i], designPreset() == i);
                b.setOnClickListener(v -> { prefs.edit().putInt("design_preset", preset).apply(); pushSurveyConfig(true); showAdminPanel(); });
                design.addView(b);
            }
            root.addView(design);
            LinearLayout security = darkCard();
            security.addView(text(t("Firebase Auth নিরাপত্তা", "Firebase Auth Security"), 20, true, Color.WHITE));
            security.addView(text(t("অ্যাডমিন পাসওয়ার্ড Firebase Console থেকে পরিবর্তন করতে হবে। মনিটর read-only access-এর জন্য আলাদা Firebase user লাগবে।", "Change the admin password in Firebase Console. Monitor read-only access needs a separate Firebase user."), 14, false, Color.rgb(203, 213, 225)));
            root.addView(security);
            root.addView(monitorManagerCard());
            LinearLayout auditCard = darkCard(); auditCard.addView(text(t("আনলক অডিট লগ", "Unlock Audit Log"), 20, true, Color.WHITE)); String auditRows = prefs.getString("unlock_audit_rows", ""); auditCard.addView(text(auditRows.isEmpty() ? t("এখনো কোনো আনলক লগ নেই।", "No unlock log yet.") : auditRows, 13, false, Color.WHITE)); root.addView(auditCard);
            LinearLayout central = darkCard();
            central.addView(text(t("Central Submit সেটিংস", "Central Submit Settings"), 20, true, Color.WHITE));
            central.addView(text("Pending sync: " + pendingCount, 15, true, Color.rgb(253, 224, 171)));
            EditText supaUrl = input("Firebase Realtime Database URL"); supaUrl.setText(prefs.getString("supabase_url", DEFAULT_RTDB_URL)); central.addView(supaUrl);
            EditText supaKey = input("Firebase key (optional)"); supaKey.setText(prefs.getString("supabase_key", "")); central.addView(supaKey);
            EditText supaTable = input("Table name"); supaTable.setText(prefs.getString("supabase_table", "survey_responses")); central.addView(supaTable);
            Button saveCentral = primaryButton(t("Central সেটিংস সেভ করুন", "Save Central Settings"));
            saveCentral.setOnClickListener(v -> { prefs.edit().putString("supabase_url", supaUrl.getText().toString().trim()).putString("supabase_key", supaKey.getText().toString().trim()).putString("supabase_table", supaTable.getText().toString().trim().isEmpty() ? "survey_responses" : supaTable.getText().toString().trim()).apply(); adminDataLoaded = false; adminDataStatus = ""; registerDeviceInstall(); fetchSurveyConfig(); Toast.makeText(this, t("সেটিংস সেভ হয়েছে", "Settings saved"), Toast.LENGTH_SHORT).show(); showAdminPanel(); });
            central.addView(saveCentral);
            Button syncNow = secondaryButton(t("Pending sync করুন", "Sync Pending")); syncNow.setOnClickListener(v -> syncPendingCentral(true)); central.addView(syncNow);
            root.addView(central);
        } else {
            root.addView(text(t("মনিটর শুধু ড্যাশবোর্ড, ফলাফল ও রিপোর্ট দেখতে পারবে।", "Monitor can view dashboard, results and reports only."), 14, false, Color.rgb(203, 213, 225)));
        }
        Button back = secondaryButton(t("ইউজার ইন্টারফেসে ফিরুন", "Back to User Interface")); back.setOnClickListener(v -> showStep()); root.addView(back);
        Button logoutBottom = primaryButton(t("লগআউট করে ইউজার ইন্টারফেসে ফিরুন", "Logout & Back to User Interface")); logoutBottom.setOnClickListener(v -> { clearAdminAuth(); adminDataLoaded = false; adminDataStatus = ""; showStep(); }); root.addView(logoutBottom);
    }

    private ArrayList<String> localRows() {
        ArrayList<String> rows = new ArrayList<>();
        String saved = prefs.getString("rows", "");
        if (!saved.isEmpty()) for (String line : saved.trim().split("\n")) if (!line.trim().isEmpty()) rows.add(line);
        return rows;
    }
    private ArrayList<String> displayRows() {
        if (centralResponseCount >= 0) return new ArrayList<>(centralRowsCache);
        return localRows();
    }
    private String joinRows(ArrayList<String> rows) {
        StringBuilder out = new StringBuilder();
        for (String row : rows) out.append(row).append("\n");
        return out.toString();
    }
    private int[] ratingCounts(ArrayList<String> rows) {
        int[] counts = new int[6];
        for (String row : rows) {
            String[] p = row.split(",", -1);
            if (p.length <= 4) continue;
            for (String score : p[4].split(";")) {
                if (score.equals("5")) counts[0]++; else if (score.equals("4")) counts[1]++; else if (score.equals("3")) counts[2]++; else if (score.equals("2")) counts[3]++; else if (score.equals("1")) counts[4]++; else if (score.equals("N/A")) counts[5]++;
            }
        }
        return counts;
    }
    private void showResponseDetails(String row, int index) {
        String[] p = row.split(",", -1);
        StringBuilder details = new StringBuilder();
        details.append(t("তারিখ ও সময়: ", "Date & time: ")).append(get(p, 0)).append("\n");
        details.append(t("বছর: ", "Year: ")).append(get(p, 1)).append("  •  ").append(get(p, 2)).append("\n");
        details.append(t("ইউনিট: ", "Unit: ")).append(get(p, 3).isEmpty() ? t("দেওয়া হয়নি", "Not given") : get(p, 3)).append("\n");
        details.append(t("সামগ্রিক সন্তুষ্টি: ", "Overall: ")).append(get(p, 7)).append("/5\n\n");
        String[] scores = get(p, 4).split(";");
        String[] qs = questions();
        for (int i = 0; i < scores.length; i++) {
            if (scores[i].isEmpty()) continue;
            details.append(i + 1).append(". ").append(i < qs.length ? qs[i] : t("প্রশ্ন", "Question")).append("\n").append(t("উত্তর: ", "Answer: ")).append(scores[i]).append("\n\n");
        }
        if (!get(p, 8).isEmpty()) details.append(t("সমস্যা: ", "Problems: ")).append(get(p, 8)).append("\n\n");
        if (!get(p, 9).isEmpty()) details.append(t("সবচেয়ে ভালো: ", "Best area: ")).append(get(p, 9)).append("\n\n");
        if (!get(p, 10).isEmpty()) details.append(t("উন্নতি প্রয়োজন: ", "Improvement: ")).append(get(p, 10)).append("\n\n");
        if (!get(p, 11).isEmpty()) details.append(t("পরামর্শ: ", "Suggestion: ")).append(get(p, 11));
        new AlertDialog.Builder(this).setTitle(t("ফলাফল ", "Result ") + (index + 1)).setMessage(details.toString()).setPositiveButton("OK", null).show();
    }

    private String centralBaseUrl() {
        String url = prefs.getString("supabase_url", DEFAULT_RTDB_URL).trim();
        if (url.isEmpty()) url = DEFAULT_RTDB_URL;
        if (url.endsWith("/survey_responses")) url = url.substring(0, url.length() - "/survey_responses".length());
        if (url.endsWith("/")) url = url.substring(0, url.length() - 1);
        return url;
    }
    private String centralTable() {
        String table = prefs.getString("supabase_table", "survey_responses").trim();
        return table.isEmpty() ? "survey_responses" : table;
    }
    private String httpGet(String urlText) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlText);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET"); conn.setConnectTimeout(10000); conn.setReadTimeout(10000);
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) return null;
            try (InputStream in = conn.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096]; int read;
                while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
                return out.toString("UTF-8");
            }
        } catch (Exception e) { return null; } finally { if (conn != null) conn.disconnect(); }
    }
    private boolean httpPut(String urlText, String json) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlText);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("PUT"); conn.setConnectTimeout(10000); conn.setReadTimeout(10000); conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            byte[] body = json.getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) { os.write(body); }
            int code = conn.getResponseCode();
            return code >= 200 && code < 300;
        } catch (Exception e) { return false; } finally { if (conn != null) conn.disconnect(); }
    }
    private String httpPostJson(String urlText, String json) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlText);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST"); conn.setConnectTimeout(10000); conn.setReadTimeout(10000); conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            byte[] body = json.getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) { os.write(body); }
            int code = conn.getResponseCode();
            InputStream stream = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
            if (stream == null) return null;
            try (InputStream in = stream; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096]; int read;
                while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
                return code >= 200 && code < 300 ? out.toString("UTF-8") : null;
            }
        } catch (Exception e) { return null; } finally { if (conn != null) conn.disconnect(); }
    }
    private String httpPostForm(String urlText, String form) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlText);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST"); conn.setConnectTimeout(10000); conn.setReadTimeout(10000); conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            byte[] body = form.getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) { os.write(body); }
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) return null;
            try (InputStream in = conn.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096]; int read;
                while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
                return out.toString("UTF-8");
            }
        } catch (Exception e) { return null; } finally { if (conn != null) conn.disconnect(); }
    }
    private void registerDeviceInstall() {
        String installId = prefs.getString("install_id", "");
        if (installId.isEmpty()) { installId = UUID.randomUUID().toString(); prefs.edit().putString("install_id", installId).putString("install_first_seen", new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date())).apply(); }
        final String deviceId = installId;
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("first_seen", prefs.getString("install_first_seen", new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date())));
                body.put("last_seen", new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date()));
                body.put("app_version", appVersion());
                body.put("language", bangla ? "bn" : "en");
                httpPut(centralBaseUrl() + "/device_installs/" + deviceId + ".json", body.toString());
            } catch (Exception ignored) { }
        }).start();
    }
    private JSONObject surveyConfigJson() {
        JSONObject config = new JSONObject();
        try {
            config.put("title_bn", prefs.getString("custom_title_bn", "অভ্যন্তরীণ গ্রাহক সন্তুষ্টি জরিপ"));
            config.put("title_en", prefs.getString("custom_title_en", "Internal Customer Satisfaction Survey"));
            config.put("headline_bn", prefs.getString("custom_headline_bn", "সব প্রশ্ন এক পেজে • স্ক্রল করে উত্তর দিন • শেষে সেভ করলে লক হবে"));
            config.put("headline_en", prefs.getString("custom_headline_en", "All questions on one page • Scroll to answer • Final save locks the survey"));
            config.put("design_preset", designPreset());
            JSONArray arr = new JSONArray();
            for (String[] pair : loadQuestionPairs()) { JSONObject o = new JSONObject(); o.put("bn", pair[0]); o.put("en", pair[1]); arr.put(o); }
            config.put("questions", arr);
            config.put("updated_at", new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date()));
        } catch (Exception ignored) { }
        return config;
    }
    private void applySurveyConfigJson(JSONObject config) {
        try {
            SharedPreferences.Editor editor = prefs.edit();
            if (config.has("title_bn")) editor.putString("custom_title_bn", config.optString("title_bn"));
            if (config.has("title_en")) editor.putString("custom_title_en", config.optString("title_en"));
            if (config.has("headline_bn")) editor.putString("custom_headline_bn", config.optString("headline_bn"));
            if (config.has("headline_en")) editor.putString("custom_headline_en", config.optString("headline_en"));
            if (config.has("design_preset")) editor.putInt("design_preset", config.optInt("design_preset", 0));
            if (config.has("questions")) editor.putString("custom_questions_json", config.getJSONArray("questions").toString());
            editor.apply();
            ensureRatingsSize();
        } catch (Exception ignored) { }
    }
    private void fetchSurveyConfig() {
        new Thread(() -> {
            String body = httpGet(centralBaseUrl() + "/survey_config.json");
            if (body == null || body.trim().equals("null")) return;
            try {
                JSONObject config = new JSONObject(body);
                applySurveyConfigJson(config);
                runOnUiThread(() -> { try { if (!"admin".equals(headerScreen)) refreshHeaderScreen(); } catch (Throwable ignored) { } });
            } catch (Exception ignored) { }
        }).start();
    }
    private void pushSurveyConfig(boolean showToast) {
        new Thread(() -> {
            boolean ok = httpPut(adminAuthUrl("/survey_config.json"), surveyConfigJson().toString());
            if (showToast) runOnUiThread(() -> Toast.makeText(this, ok ? t("Central config sync হয়েছে", "Central config synced") : t("Local save হয়েছে, central sync হয়নি", "Saved locally, central sync failed"), Toast.LENGTH_SHORT).show());
        }).start();
    }
    private int countJsonItems(String body) {
        if (body == null) return -1;
        String trimmed = body.trim();
        if (trimmed.equals("null") || trimmed.isEmpty()) return 0;
        try {
            if (trimmed.startsWith("[")) return new JSONArray(trimmed).length();
            return new JSONObject(trimmed).length();
        } catch (Exception e) { return -1; }
    }
    private ArrayList<String> parseCentralResponses(String body) {
        ArrayList<String> rows = new ArrayList<>();
        if (body == null || body.trim().equals("null")) return rows;
        try {
            JSONObject root = new JSONObject(body);
            Iterator<String> keys = root.keys();
            while (keys.hasNext()) {
                JSONObject o = root.optJSONObject(keys.next());
                if (o == null) continue;
                String row = clean(o.optString("submitted_at")) + "," + clean(o.optString("survey_year")) + "," + clean(o.optString("period")) + "," + clean(o.optString("unit")) + "," + clean(o.optString("scores")) + "," + o.optInt("total_score") + "," + o.optInt("max_score") + "," + o.optInt("overall") + "," + clean(o.optString("problems")) + "," + clean(o.optString("best_area")) + "," + clean(o.optString("improvement_area")) + "," + clean(o.optString("suggestion"));
                rows.add(row);
            }
        } catch (Exception ignored) { }
        Collections.sort(rows, (a, b) -> b.compareTo(a));
        return rows;
    }
    private void loadAdminCentralData() {
        if ("loading".equals(adminDataStatus)) return;
        adminDataStatus = "loading";
        new Thread(() -> {
            String installsBody = httpGet(adminAuthUrl("/device_installs.json"));
            String responsesBody = httpGet(adminAuthUrl("/" + centralTable() + ".json"));
            int installs = countJsonItems(installsBody);
            ArrayList<String> rows = parseCentralResponses(responsesBody);
            runOnUiThread(() -> {
                centralInstallCount = installs;
                if (responsesBody != null) { centralRowsCache.clear(); centralRowsCache.addAll(rows); centralResponseCount = rows.size(); adminDataStatus = t("Firebase থেকে ডেটা লোড হয়েছে।", "Data loaded from Firebase."); }
                else { centralResponseCount = -1; adminDataStatus = t("Central ডেটা পাওয়া যায়নি, লোকাল ডেটা দেখানো হচ্ছে।", "Central data unavailable, showing local data."); }
                adminDataLoaded = true;
                if ("admin".equals(headerScreen)) showAdminPanel();
            });
        }).start();
    }

    private String buildCsvReport(ArrayList<String> rows) {
        return "time,year,period,unit,scores,total,max,overall,problems,best,improve,suggestion\n" + joinRows(rows);
    }
    private byte[] buildPdfReport(ArrayList<String> rows) {
        PdfDocument document = new PdfDocument();
        try {
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();
            Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG); titlePaint.setTextSize(24); titlePaint.setFakeBoldText(true); titlePaint.setColor(Color.rgb(15, 23, 42));
            Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG); bodyPaint.setTextSize(14); bodyPaint.setColor(Color.rgb(30, 41, 59));
            int y = 56;
            canvas.drawText("BGL RMG Survey Weekly Report", 40, y, titlePaint); y += 30;
            canvas.drawText("Generated: " + new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date()), 40, y, bodyPaint); y += 26;
            canvas.drawText("Installed devices: " + (centralInstallCount >= 0 ? centralInstallCount : "N/A"), 40, y, bodyPaint); y += 22;
            canvas.drawText("Completed surveys: " + rows.size(), 40, y, bodyPaint); y += 22;
            int[] counts = ratingCounts(rows);
            canvas.drawText("Rating 5: " + counts[0] + "  Rating 4: " + counts[1] + "  Rating 3: " + counts[2], 40, y, bodyPaint); y += 22;
            canvas.drawText("Rating 2: " + counts[3] + "  Rating 1: " + counts[4] + "  N/A: " + counts[5], 40, y, bodyPaint); y += 34;
            canvas.drawText("Recent responses", 40, y, titlePaint); y += 28;
            int limit = Math.min(rows.size(), 18);
            for (int i = 0; i < limit; i++) {
                String[] p = rows.get(i).split(",", -1);
                canvas.drawText((i + 1) + ". " + get(p, 0) + "  Overall: " + get(p, 7) + "/5  Unit: " + get(p, 3), 40, y, bodyPaint);
                y += 20;
                if (y > 790) break;
            }
            document.finishPage(page);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.writeTo(out);
            return out.toByteArray();
        } catch (Exception e) { return new byte[0]; } finally { document.close(); }
    }
    private Uri saveBytesToDownloads(String name, byte[] bytes, String mime) {
        if (Build.VERSION.SDK_INT < 29) return null;
        try {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/BGL RMG Survey");
            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) return null;
            try (OutputStream out = getContentResolver().openOutputStream(uri)) { if (out != null) out.write(bytes); }
            return uri;
        } catch (Exception e) { return null; }
    }
    private File saveBytesToAppFile(String name, byte[] bytes) {
        try {
            File dir = getExternalFilesDir(null);
            if (dir == null) dir = getFilesDir();
            File file = new File(dir, name);
            try (FileOutputStream out = new FileOutputStream(file)) { out.write(bytes); }
            return file;
        } catch (Exception e) { return null; }
    }
    private boolean generateReportFiles() {
        ArrayList<String> rows = displayRows();
        String stamp = new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date());
        byte[] csv = buildCsvReport(rows).getBytes(StandardCharsets.UTF_8);
        byte[] pdf = buildPdfReport(rows);
        Uri csvUri = saveBytesToDownloads("rmg-survey-report-" + stamp + ".csv", csv, "text/csv");
        Uri pdfUri = saveBytesToDownloads("rmg-survey-report-" + stamp + ".pdf", pdf, "application/pdf");
        if (csvUri == null) saveBytesToAppFile("rmg-survey-report-" + stamp + ".csv", csv);
        if (pdfUri == null) saveBytesToAppFile("rmg-survey-report-" + stamp + ".pdf", pdf);
        return true;
    }
    private void sharePdfReport() {
        ArrayList<String> rows = displayRows();
        String stamp = new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date());
        byte[] pdf = buildPdfReport(rows);
        Uri uri = saveBytesToDownloads("rmg-survey-report-" + stamp + ".pdf", pdf, "application/pdf");
        if (uri != null) {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("application/pdf");
            intent.putExtra(Intent.EXTRA_SUBJECT, "RMG Survey Report");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Share PDF report"));
        } else {
            File file = saveBytesToAppFile("rmg-survey-report-" + stamp + ".pdf", pdf);
            Toast.makeText(this, file == null ? t("PDF তৈরি হয়নি", "PDF could not be generated") : t("PDF তৈরি হয়েছে", "PDF generated"), Toast.LENGTH_LONG).show();
        }
    }
    private String weeklyNextText() {
        long last = prefs.getLong("last_weekly_report_at", System.currentTimeMillis());
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(last + 7L * 24L * 60L * 60L * 1000L));
    }
    private void checkWeeklyReportDue() {
        long now = System.currentTimeMillis();
        long last = prefs.getLong("last_weekly_report_at", 0);
        if (last == 0) { prefs.edit().putLong("last_weekly_report_at", now).apply(); return; }
        if (now - last >= 7L * 24L * 60L * 60L * 1000L) {
            if (generateReportFiles()) {
                prefs.edit().putLong("last_weekly_report_at", now).apply();
                Toast.makeText(this, t("সাপ্তাহিক রিপোর্ট তৈরি হয়েছে", "Weekly report generated"), Toast.LENGTH_LONG).show();
            }
        }
    }
    private void generateWeeklyReportNow() {
        generateReportFiles();
        prefs.edit().putLong("last_weekly_report_at", System.currentTimeMillis()).apply();
        Toast.makeText(this, t("সাপ্তাহিক রিপোর্ট তৈরি হয়েছে", "Weekly report generated"), Toast.LENGTH_LONG).show();
        shareCsv(joinRows(displayRows()));
    }

    private void syncPendingCentral(boolean showToast) {
        final String base = centralBaseUrl();
        final String table = centralTable();
        final JSONArray snapshot = loadQueue();
        if (snapshot.length() == 0) { if (showToast) Toast.makeText(this, t("কোনো pending ডেটা নেই", "No pending data"), Toast.LENGTH_SHORT).show(); return; }
        if (!syncing.compareAndSet(false, true)) { if (showToast) Toast.makeText(this, t("Sync চলছে...", "Sync in progress..."), Toast.LENGTH_SHORT).show(); return; }
        new Thread(() -> {
            java.util.HashSet<String> done = new java.util.HashSet<>();
            try {
                for (int i = 0; i < snapshot.length(); i++) {
                    JSONObject item = snapshot.optJSONObject(i);
                    if (item == null) continue;
                    String id = item.optString("id");
                    int code = putCentralRow(base, table, id, item.optString("row"), item.optString("audio"));
                    if (code >= 200 && code < 300) done.add(id);
                    else if (code == 401 || code == 403) { done.add(id); logRejected(item.optString("row")); }
                }
                synchronized (MainActivity.this) {
                    JSONArray current = loadQueue(); JSONArray next = new JSONArray();
                    for (int i = 0; i < current.length(); i++) {
                        JSONObject o = current.optJSONObject(i);
                        if (o == null) continue;
                        if (done.contains(o.optString("id"))) { String a = o.optString("audio"); if (!a.isEmpty()) new File(pendingAudioDir(), a).delete(); }
                        else next.put(o);
                    }
                    saveQueue(next);
                }
            } finally { syncing.set(false); }
            final int okCount = done.size(); final int totalCount = snapshot.length();
            if (showToast) runOnUiThread(() -> Toast.makeText(this, "Central sync: " + okCount + "/" + totalCount, Toast.LENGTH_LONG).show());
        }).start();
    }

    private int putCentralRow(String base, String table, String id, String row, String audioFileName) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(base + "/" + table + "/" + id + ".json");
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("PUT"); conn.setConnectTimeout(15000); conn.setReadTimeout(30000); conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            byte[] body = centralJson(row, audioFileName).getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) { os.write(body); }
            return conn.getResponseCode();
        } catch (Exception e) { return -1; } finally { if (conn != null) conn.disconnect(); }
    }

    private String centralJson(String row, String audioFileName) {
        String[] p = row.split(",", -1);
        JSONObject o = new JSONObject();
        try {
            o.put("submitted_at", get(p, 0)); o.put("survey_year", get(p, 1)); o.put("period", get(p, 2)); o.put("unit", get(p, 3));
            o.put("scores", get(p, 4)); o.put("total_score", safeInt(get(p, 5))); o.put("max_score", safeInt(get(p, 6))); o.put("overall", safeInt(get(p, 7)));
            o.put("problems", get(p, 8)); o.put("best_area", get(p, 9)); o.put("improvement_area", get(p, 10)); o.put("suggestion", get(p, 11));
            o.put("app_version", appVersion());
            if (audioFileName != null && !audioFileName.isEmpty()) {
                String b64 = fileBase64(new File(pendingAudioDir(), audioFileName));
                if (!b64.isEmpty()) { o.put("audio_name", "survey_voice_opinion.m4a"); o.put("audio_base64", b64); }
            }
        } catch (Exception ignored) { }
        return o.toString();
    }
    private String get(String[] p, int i) { return i < p.length ? p[i] : ""; }

    private void showResults() {
        headerScreen = "results";
        stopVoice();
        LinearLayout root = screenRoot();
        addHeader(root, t("জরিপ ফলাফল", "Survey Results"));
        addSurveyWidget(root);
        String rows = prefs.getString("rows", ""); int count = rows.isEmpty() ? 0 : rows.trim().split("\n").length; int total = 0, max = 0;
        if (!rows.isEmpty()) for (String line : rows.trim().split("\n")) { String[] p = line.split(",", -1); if (p.length > 6) { total += safeInt(p[5]); max += safeInt(p[6]); } }
        int pct = max == 0 ? 0 : Math.round(total * 100f / max);
        LinearLayout hero = card(Color.rgb(49, 46, 129), Color.rgb(124, 58, 237), Color.rgb(249, 115, 22));
        hero.addView(text(t("সন্তুষ্টি হার", "Satisfaction Rate"), 15, true, Color.WHITE)); hero.addView(text(pct + "%", 52, true, Color.WHITE)); hero.addView(text(grade(pct), 20, true, Color.WHITE)); hero.addView(text(t("মোট উত্তর: ", "Total responses: ") + count, 16, false, Color.WHITE)); root.addView(hero);
        LinearLayout barCard = darkCard(); ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); bar.setMax(100); bar.setProgress(pct); barCard.addView(bar); barCard.addView(text(t("সন্তুষ্টি হার = (মোট প্রাপ্ত স্কোর ÷ সর্বোচ্চ সম্ভাব্য স্কোর) × ১০০", "Satisfaction rate = (total score ÷ maximum possible score) × 100"), 13, false, Color.rgb(203, 213, 225))); root.addView(barCard);
        LinearLayout list = darkCard(); list.addView(text(t("বিস্তারিত উত্তর শুধু অ্যাডমিন প্যানেলে দেখা যাবে।", "Detailed responses are visible only in the Admin panel."), 14, false, Color.rgb(203, 213, 225))); root.addView(list);
        root.addView(spacer());
        Button admin = secondaryButton(t("অ্যাডমিন প্যানেল", "Admin Panel")); admin.setOnClickListener(v -> showAdminLogin()); root.addView(admin);
        Button back = secondaryButton(t("নতুন জরিপ", "New Survey")); back.setOnClickListener(v -> showSurvey()); root.addView(back);
    }

    private void shareCsv(String rows) { Intent intent = new Intent(Intent.ACTION_SEND); intent.setType("text/plain"); intent.putExtra(Intent.EXTRA_SUBJECT, "RMG Survey Results"); intent.putExtra(Intent.EXTRA_TEXT, "time,year,period,unit,scores,total,max,overall,problems,best,improve,suggestion\n" + rows); startActivity(Intent.createChooser(intent, "Share survey results")); }
    private String grade(int pct) { if (pct >= 90) return t("চমৎকার", "Excellent"); if (pct >= 80) return t("ভালো", "Good"); if (pct >= 70) return t("সন্তোষজনক", "Satisfactory"); if (pct >= 60) return t("উন্নয়ন প্রয়োজন", "Improvement needed"); return t("তাৎক্ষণিক সংশোধনমূলক ব্যবস্থা প্রয়োজন", "Immediate corrective action needed"); }
    private int safeInt(String s) { try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; } }
    private String clean(String s) { return s == null ? "" : s.replace(",", " ").replace("\r", " ").replace("\n", " ").replace("\t", " ").trim(); }

    private View spacer() { View v = new View(this); v.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1)); return v; }
    private LinearLayout card(int c1, int c2, int c3) { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(compact() ? 18 : 26, compact() ? 16 : 24, compact() ? 18 : 26, compact() ? 16 : 24); GradientDrawable bg = "t5".equals(themeMode) ? t5CardBackground() : (neonMode ? neonCardBackground() : (dayMode ? gradient(Color.rgb(255, 255, 255), Color.rgb(248, 250, 252), Color.rgb(255, 255, 255), 28) : gradient(c1, c2, c3, 28))); if (dayMode) { bg.setStroke(2, Color.rgb(224, 231, 238)); l.setElevation(dp(2)); } l.setBackground(bg); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(0, 0, 0, compact() ? 10 : 18); l.setLayoutParams(p); return l; }
    private LinearLayout darkCard() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(compact() ? 18 : 24, compact() ? 15 : 22, compact() ? 18 : 24, compact() ? 15 : 22); GradientDrawable g = "t5".equals(themeMode) ? t5CardBackground() : (neonMode ? neonCardBackground() : (dayMode ? gradient(Color.rgb(255, 255, 255), Color.rgb(248, 250, 252), Color.rgb(255, 255, 255), 28) : gradient(Color.argb(235, 15, 23, 42), Color.argb(235, 30, 27, 75), 28))); if (!neonMode && !"t5".equals(themeMode)) g.setStroke(2, dayMode ? Color.rgb(224, 231, 238) : Color.rgb(124, 58, 237)); if (dayMode) l.setElevation(dp(2)); l.setBackground(g); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(0, 0, 0, compact() ? 10 : 16); l.setLayoutParams(p); return l; }
    private LinearLayout row() { LinearLayout r = new LinearLayout(this); r.setOrientation(LinearLayout.HORIZONTAL); r.setGravity(Gravity.CENTER); return r; }
    private GradientDrawable gradient(int c1, int c2, int radius) { return gradient(c1, c2, c2, radius); }
    private GradientDrawable gradient(int c1, int c2, int c3, int radius) { GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2, c3}); g.setCornerRadius(radius); return g; }
    private Button chip(String label, boolean selected) { Button b = new Button(this); b.setText(label); b.setTextSize(compact() ? 14 : 15); b.setPadding(14, compact() ? 7 : 10, 14, compact() ? 7 : 10); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.setMargins(4, 6, 4, 6); b.setLayoutParams(p); styleChip(b, selected); return b; }
    private void styleChip(Button b, boolean selected) { if (isBigTouch()) { b.setTextColor(selected ? Color.rgb(255, 196, 0) : Color.rgb(226, 232, 240)); GradientDrawable g = new GradientDrawable(); g.setColor(selected ? Color.rgb(42, 37, 16) : Color.rgb(30, 33, 40)); g.setStroke(dp(2), selected ? Color.rgb(255, 196, 0) : Color.rgb(44, 48, 56)); g.setCornerRadius(14); b.setBackground(g); return; } if (neonMode) { b.setTextColor(selected ? Color.WHITE : Color.rgb(226, 232, 240)); GradientDrawable g = selected ? gradient(accent1(), accent2(), accent3(), 999) : gradient(Color.rgb(7, 17, 39), Color.rgb(12, 26, 54), 999); g.setStroke(2, selected ? accent1() : Color.rgb(56, 189, 248)); b.setBackground(g); return; } if (dayMode) { b.setTextColor(selected ? Color.WHITE : Color.rgb(51, 66, 79)); GradientDrawable g = selected ? gradient(Color.rgb(14, 124, 102), Color.rgb(14, 77, 100), 999) : gradient(Color.rgb(255, 255, 255), Color.rgb(248, 250, 252), 999); g.setStroke(2, selected ? Color.rgb(14, 124, 102) : Color.rgb(219, 228, 236)); b.setBackground(g); return; } b.setTextColor(selected ? Color.WHITE : Color.rgb(221, 214, 254)); b.setBackground(selected ? gradient(Color.rgb(124, 58, 237), Color.rgb(249, 115, 22), 999) : gradient(Color.rgb(30, 41, 59), Color.rgb(51, 65, 85), 999)); }
    private Button optionButton(CharSequence s, boolean selected) { Button b = new Button(this); b.setText(s); b.setTextSize(compact() ? 15 : 17); b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL); b.setPadding(20, compact() ? 11 : 18, 20, compact() ? 11 : 18); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(0, compact() ? 3 : 6, 0, compact() ? 3 : 6); b.setLayoutParams(p); styleOption(b, selected); return b; }
    private void styleOption(Button b, boolean selected) { b.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT); if (isBigTouch()) { b.setTextColor(Color.rgb(245, 248, 255)); GradientDrawable g = new GradientDrawable(); g.setColor(selected ? Color.rgb(42, 37, 16) : Color.rgb(30, 33, 40)); g.setStroke(dp(2), selected ? Color.rgb(255, 196, 0) : Color.rgb(44, 48, 56)); g.setCornerRadius(14); b.setBackground(g); return; } if (neonMode) { b.setTextColor(selected ? Color.WHITE : Color.rgb(226, 232, 240)); GradientDrawable g = selected ? gradient(accent1(), accent2(), accent3(), 22) : gradient(Color.rgb(7, 17, 39), Color.rgb(12, 26, 54), 22); g.setStroke(2, selected ? accent1() : Color.rgb(56, 189, 248)); b.setBackground(g); return; } if (dayMode) { b.setTextColor(selected ? Color.rgb(10, 92, 76) : Color.rgb(51, 66, 79)); GradientDrawable g = selected ? gradient(Color.rgb(227, 244, 238), Color.rgb(227, 244, 238), 22) : gradient(Color.rgb(247, 250, 252), Color.rgb(247, 250, 252), 22); g.setStroke(2, selected ? Color.rgb(14, 124, 102) : Color.rgb(219, 228, 236)); b.setBackground(g); return; } b.setTextColor(selected ? Color.WHITE : Color.rgb(226, 232, 240)); GradientDrawable g = selected ? gradient(Color.rgb(14, 165, 233), Color.rgb(124, 58, 237), Color.rgb(249, 115, 22), 22) : gradient(Color.rgb(15, 23, 42), Color.rgb(30, 41, 59), 22); g.setStroke(2, selected ? Color.rgb(125, 211, 252) : Color.rgb(71, 85, 105)); b.setBackground(g); }
    private Button primaryButton(String s) { Button b = new Button(this); b.setText(s); b.setTextSize(compact() ? 16 : 18); b.setTypeface(Typeface.DEFAULT_BOLD); b.setTextColor(isBigTouch() ? Color.rgb(26, 22, 2) : Color.WHITE); GradientDrawable pg = isBigTouch() ? gradient(Color.rgb(255, 196, 0), Color.rgb(255, 196, 0), 14) : (neonMode ? gradient(accent1(), accent2(), accent3(), 999) : (dayMode ? gradient(Color.rgb(14, 124, 102), Color.rgb(14, 77, 100), 999) : gradient(Color.rgb(124, 58, 237), Color.rgb(236, 72, 153), Color.rgb(249, 115, 22), 999))); if (neonMode && !isBigTouch()) pg.setStroke(2, accent1()); else if (dayMode) pg.setStroke(2, Color.rgb(14, 124, 102)); b.setBackground(pg); b.setPadding(16, compact() ? 14 : 20, 16, compact() ? 14 : 20); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(0, compact() ? 5 : 8, 0, compact() ? 6 : 10); b.setLayoutParams(p); return b; }
    private Button secondaryButton(String s) { Button b = new Button(this); b.setText(s); b.setTextSize(compact() ? 14 : 16); if ("t5".equals(themeMode)) { b.setTextColor(Color.rgb(245, 248, 255)); GradientDrawable g = new GradientDrawable(); g.setColor(Color.TRANSPARENT); g.setStroke(2, Color.rgb(44, 48, 56)); g.setCornerRadius(14); b.setBackground(g); } else if (neonMode) { b.setTextColor(Color.rgb(241, 245, 249)); GradientDrawable g = gradient(Color.rgb(7, 17, 39), Color.rgb(12, 26, 54), 999); g.setStroke(2, accent2()); b.setBackground(g); } else if (dayMode) { b.setTextColor(Color.rgb(14, 77, 100)); GradientDrawable g = gradient(Color.rgb(255, 255, 255), Color.rgb(248, 250, 252), 999); g.setStroke(2, Color.rgb(219, 228, 236)); b.setBackground(g); } else { b.setTextColor(Color.rgb(221, 214, 254)); b.setBackground(gradient(Color.rgb(30, 41, 59), Color.rgb(15, 23, 42), 999)); } b.setPadding(14, compact() ? 11 : 16, 14, compact() ? 11 : 16); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(0, 3, 0, compact() ? 6 : 10); b.setLayoutParams(p); return b; }
    private TextView text(String s, int sp, boolean bold, int color) { TextView t = new TextView(this); t.setText(s); t.setTextSize(sp); t.setTextColor(themedTextColor(color)); t.setPadding(0, compact() ? 5 : 8, 0, compact() ? 4 : 6); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    private EditText input(String hint) { EditText e = new EditText(this); e.setHint(hint); e.setHintTextColor(dayMode ? Color.rgb(100, 116, 139) : Color.rgb(148, 163, 184)); e.setTextColor(dayMode ? Color.rgb(15, 23, 42) : Color.WHITE); e.setTextSize(compact() ? 15 : 16); e.setPadding(18, compact() ? 12 : 18, 18, compact() ? 12 : 18); GradientDrawable g = neonMode ? gradient(Color.rgb(4, 10, 24), Color.rgb(8, 20, 40), 18) : (dayMode ? gradient(Color.rgb(255, 255, 255), Color.rgb(248, 250, 252), 18) : gradient(Color.rgb(15, 23, 42), Color.rgb(30, 41, 59), 18)); if ("t5".equals(themeMode)) g = t5CardBackground(); else if (dayMode) g.setStroke(2, Color.rgb(203, 213, 225)); else if (neonMode) g.setStroke(2, accent2()); e.setBackground(g); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(0, 6, 0, 6); e.setLayoutParams(p); return e; }

    public static class AdminGraphView extends View {
        private final int[] counts;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        public AdminGraphView(Context context, int[] counts) { super(context); this.counts = counts; }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            String[] labels = {"5", "4", "3", "2", "1", "N/A"};
            int[] colors = {Color.rgb(34, 197, 94), Color.rgb(45, 212, 191), Color.rgb(34, 211, 238), Color.rgb(249, 115, 22), Color.rgb(236, 72, 153), Color.rgb(148, 163, 184)};
            int max = 1;
            for (int c : counts) max = Math.max(max, c);
            float w = getWidth(); float h = getHeight();
            float left = 24f; float right = w - 24f; float top = 24f; float bottom = h - 42f;
            float slot = (right - left) / counts.length;
            float barW = slot * 0.55f;
            paint.setStyle(Paint.Style.FILL); paint.setColor(Color.rgb(14, 77, 100)); canvas.drawRoundRect(0, 0, w, h, 24, 24, paint);
            paint.setColor(Color.rgb(148, 163, 184)); paint.setStrokeWidth(2f); canvas.drawLine(left, bottom, right, bottom, paint);
            paint.setTextAlign(Paint.Align.CENTER);
            for (int i = 0; i < counts.length; i++) {
                float cx = left + slot * i + slot / 2f;
                float barH = (bottom - top) * counts[i] / (float) max;
                paint.setStyle(Paint.Style.FILL); paint.setColor(colors[i]);
                canvas.drawRoundRect(cx - barW / 2f, bottom - barH, cx + barW / 2f, bottom, 10, 10, paint);
                paint.setColor(Color.WHITE); paint.setTextSize(24f); canvas.drawText(String.valueOf(counts[i]), cx, Math.max(top + 18f, bottom - barH - 8f), paint);
                paint.setColor(Color.rgb(226, 232, 240)); paint.setTextSize(22f); canvas.drawText(labels[i], cx, h - 14f, paint);
            }
        }
    }

    public static class AnimatedToggleView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String leftLabel;
        private final String rightLabel;
        private boolean leftSelected;
        private final boolean neonMode;
        private final boolean dayMode;
        private final boolean t5;
        private float thumbPosition;
        private boolean animating;

        public AnimatedToggleView(Context context, String leftLabel, String rightLabel, boolean leftSelected, String themeMode) {
            super(context);
            this.leftLabel = leftLabel;
            this.rightLabel = rightLabel;
            this.leftSelected = leftSelected;
            this.neonMode = "neon".equals(themeMode);
            this.dayMode = "day".equals(themeMode) || "t4".equals(themeMode);
            this.t5 = "t5".equals(themeMode);
            this.thumbPosition = leftSelected ? 0f : 1f;
            setClickable(true);
            setFocusable(true);
        }

        public void animateToggle(Runnable action) {
            if (animating) return;
            animating = true;
            float target = leftSelected ? 1f : 0f;
            ValueAnimator animator = ValueAnimator.ofFloat(thumbPosition, target);
            animator.setDuration(220);
            animator.addUpdateListener(a -> { thumbPosition = (float) a.getAnimatedValue(); invalidate(); });
            animator.start();
            postDelayed(() -> { leftSelected = target == 0f; animating = false; if (action != null) action.run(); }, 230);
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float density = getResources().getDisplayMetrics().density;
            float w = getWidth(); float h = getHeight();
            float pad = 4f * density; float radius = h / 2f;
            paint.setStyle(Paint.Style.FILL); paint.setShader(null);
            paint.setColor(t5 ? Color.rgb(30, 33, 40) : (dayMode ? Color.rgb(226, 232, 240) : Color.rgb(7, 17, 39)));
            canvas.drawRoundRect(0, 0, w, h, radius, radius, paint);
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(Math.max(1f, 1.2f * density));
            paint.setColor(t5 ? Color.rgb(44, 48, 56) : (dayMode ? Color.rgb(203, 213, 225) : Color.rgb(56, 189, 248)));
            canvas.drawRoundRect(1, 1, w - 1, h - 1, radius, radius, paint);
            float thumbW = (w - pad * 2f) / 2f;
            float thumbX = pad + thumbPosition * thumbW;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(t5 ? Color.rgb(255, 196, 0) : (neonMode ? Color.argb(220, 8, 47, 73) : Color.rgb(29, 78, 216)));
            canvas.drawRoundRect(thumbX, pad, thumbX + thumbW, h - pad, radius, radius, paint);
            if (neonMode) { paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(Math.max(1f, 1.4f * density)); paint.setColor(Color.rgb(103, 232, 249)); canvas.drawRoundRect(thumbX + 1, pad + 1, thumbX + thumbW - 1, h - pad - 1, radius, radius, paint); }
            paint.setShader(null);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextSize(12f * density);
            paint.setTextAlign(Paint.Align.CENTER);
            Paint.FontMetrics fm = paint.getFontMetrics();
            float y = h / 2f - (fm.ascent + fm.descent) / 2f;
            boolean leftActive = thumbPosition < 0.5f;
            paint.setColor(leftActive ? (t5 ? Color.rgb(26, 22, 2) : Color.WHITE) : (dayMode ? Color.rgb(71, 85, 105) : Color.rgb(226, 232, 240)));
            canvas.drawText(leftLabel, w * 0.25f, y, paint);
            paint.setColor(!leftActive ? (t5 ? Color.rgb(26, 22, 2) : Color.WHITE) : (dayMode ? Color.rgb(71, 85, 105) : Color.rgb(226, 232, 240)));
            canvas.drawText(rightLabel, w * 0.75f, y, paint);
        }
    }

    public static class CircularStatView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String label;
        private String value;
        private float progress;

        public CircularStatView(Context context, String label, String value, float progress) {
            super(context);
            this.label = label;
            this.value = value;
            this.progress = Math.max(0f, Math.min(1f, progress));
        }

        public void setStat(String value, float progress) {
            this.value = value;
            this.progress = Math.max(0f, Math.min(1f, progress));
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float density = getResources().getDisplayMetrics().density;
            float cx = getWidth() / 2f; float cy = getHeight() / 2f;
            float radius = Math.min(getWidth(), getHeight()) / 2f - 8f * density;
            paint.setStyle(Paint.Style.FILL); paint.setColor(Color.argb(150, 4, 12, 28)); canvas.drawCircle(cx, cy, radius, paint);
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(2f * density); paint.setColor(Color.argb(120, 56, 189, 248));
            canvas.drawArc(cx - radius - 5f * density, cy - radius, cx + radius + 5f * density, cy + radius, 125, 110, false, paint);
            canvas.drawArc(cx - radius - 5f * density, cy - radius, cx + radius + 5f * density, cy + radius, -55, 110, false, paint);
            paint.setStrokeWidth(5f * density); paint.setColor(Color.argb(70, 56, 189, 248)); canvas.drawCircle(cx, cy, radius, paint);
            paint.setShader(new LinearGradient(cx - radius, cy - radius, cx + radius, cy + radius, new int[]{Color.rgb(34, 211, 238), Color.rgb(168, 85, 247)}, null, Shader.TileMode.CLAMP));
            canvas.drawArc(cx - radius, cy - radius, cx + radius, cy + radius, -90, Math.max(8f, progress * 360f), false, paint);
            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL); paint.setTextAlign(Paint.Align.CENTER); paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextSize((value.length() > 4 ? 15f : 19f) * density); paint.setColor(Color.WHITE);
            canvas.drawText(value, cx, cy - 2f * density, paint);
            paint.setTextSize(11f * density); paint.setColor(Color.rgb(165, 243, 252));
            canvas.drawText(label, cx, cy + 16f * density, paint);
        }
    }

    public static class SwitchToggleView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean rightSelected;
        private float position;
        private boolean animating;

        public SwitchToggleView(Context context, boolean rightSelected) {
            super(context);
            this.rightSelected = rightSelected;
            this.position = rightSelected ? 1f : 0f;
            setClickable(true);
            setFocusable(true);
        }

        public void animateToggle(Runnable action) {
            if (animating) return;
            animating = true;
            float target = rightSelected ? 0f : 1f;
            ValueAnimator animator = ValueAnimator.ofFloat(position, target);
            animator.setDuration(220);
            animator.addUpdateListener(a -> { position = (float) a.getAnimatedValue(); invalidate(); });
            animator.start();
            postDelayed(() -> { rightSelected = target == 1f; animating = false; if (action != null) action.run(); }, 230);
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float density = getResources().getDisplayMetrics().density;
            float w = getWidth(); float h = getHeight(); float radius = h / 2f;
            paint.setStyle(Paint.Style.FILL); paint.setShader(new LinearGradient(0, 0, w, h, new int[]{Color.rgb(8, 47, 73), Color.rgb(5, 20, 38)}, null, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(0, 0, w, h, radius, radius, paint);
            paint.setShader(null); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(Math.max(1f, 1.4f * density)); paint.setColor(Color.rgb(34, 211, 238)); canvas.drawRoundRect(1, 1, w - 1, h - 1, radius, radius, paint);
            float knobR = h * 0.36f; float pad = 5f * density;
            float knobX = pad + knobR + position * (w - pad * 2f - knobR * 2f); float knobY = h / 2f;
            paint.setStyle(Paint.Style.FILL); paint.setShader(new LinearGradient(knobX - knobR, knobY - knobR, knobX + knobR, knobY + knobR, new int[]{Color.rgb(224, 242, 254), Color.rgb(103, 232, 249), Color.rgb(71, 85, 105)}, null, Shader.TileMode.CLAMP));
            canvas.drawCircle(knobX, knobY, knobR, paint);
            paint.setShader(null); paint.setColor(Color.argb(190, 255, 255, 255)); canvas.drawCircle(knobX - knobR * 0.32f, knobY - knobR * 0.34f, knobR * 0.22f, paint);
        }
    }

    public static class ShareIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        public ShareIconView(Context context) { super(context); setContentDescription("Share"); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(); float h = getHeight();
            float leftX = w * 0.24f; float leftY = h * 0.50f;
            float topX = w * 0.76f; float topY = h * 0.22f;
            float bottomX = w * 0.76f; float bottomY = h * 0.78f;
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(Math.max(2f, w * 0.09f)); paint.setStrokeCap(Paint.Cap.ROUND); paint.setColor(Color.WHITE);
            canvas.drawLine(leftX, leftY, topX, topY, paint);
            canvas.drawLine(leftX, leftY, bottomX, bottomY, paint);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(leftX, leftY, w * 0.13f, paint);
            canvas.drawCircle(topX, topY, w * 0.13f, paint);
            canvas.drawCircle(bottomX, bottomY, w * 0.13f, paint);
        }
    }

    public static class KodaAvatarView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final long start = System.currentTimeMillis();
        public KodaAvatarView(Context context) { super(context); setContentDescription("Survey star"); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(); float h = getHeight(); float cx = w / 2f; float cy = h / 2f;
            float t = (System.currentTimeMillis() - start) / 1000f;
            float bob = (float) Math.sin(t * 2.2f) * h * 0.03f;
            float outer = Math.min(w, h) * 0.46f;
            float inner = outer * 0.48f;
            paint.setStyle(Paint.Style.FILL); paint.setColor(Color.argb(70, 34, 211, 238)); canvas.drawCircle(cx, cy + bob, outer * 1.08f, paint);
            Path star = new Path();
            for (int i = 0; i < 10; i++) {
                double angle = -Math.PI / 2 + i * Math.PI / 5;
                float r = i % 2 == 0 ? outer : inner;
                float x = cx + (float) Math.cos(angle) * r;
                float y = cy + bob + (float) Math.sin(angle) * r;
                if (i == 0) star.moveTo(x, y); else star.lineTo(x, y);
            }
            star.close();
            paint.setShader(new LinearGradient(cx - outer, cy - outer, cx + outer, cy + outer, new int[]{Color.rgb(165, 243, 252), Color.rgb(34, 211, 238), Color.rgb(168, 85, 247)}, null, Shader.TileMode.CLAMP));
            canvas.drawPath(star, paint);
            paint.setShader(null); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(Math.max(1.5f, outer * 0.035f)); paint.setColor(Color.argb(210, 207, 250, 254)); canvas.drawPath(star, paint);
            paint.setStyle(Paint.Style.FILL); paint.setColor(Color.argb(120, 255, 255, 255)); canvas.drawCircle(cx - outer * 0.22f, cy + bob - outer * 0.28f, outer * 0.10f, paint);
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeCap(Paint.Cap.ROUND); paint.setStrokeWidth(Math.max(2f, outer * 0.055f)); paint.setColor(Color.rgb(8, 47, 73));
            canvas.drawArc(cx - outer * 0.34f, cy + bob - outer * 0.16f, cx - outer * 0.10f, cy + bob + outer * 0.08f, 200, 140, false, paint);
            canvas.drawArc(cx + outer * 0.10f, cy + bob - outer * 0.16f, cx + outer * 0.34f, cy + bob + outer * 0.08f, 200, 140, false, paint);
            canvas.drawArc(cx - outer * 0.20f, cy + bob + outer * 0.08f, cx + outer * 0.20f, cy + bob + outer * 0.34f, 15, 150, false, paint);
            postInvalidateDelayed(33);
        }
    }

    public static class AnimatedBackgroundView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private long start = System.currentTimeMillis();
        private final boolean dayMode;
        private final boolean neonMode;
        private final String themeMode;
        public AnimatedBackgroundView(Context context, String themeMode) { super(context); this.themeMode = themeMode; this.dayMode = "day".equals(themeMode) || "t4".equals(themeMode); this.neonMode = "neon".equals(themeMode); setBackgroundColor("t5".equals(themeMode) ? Color.rgb(22, 24, 29) : ("t4".equals(themeMode) ? Color.rgb(242, 245, 248) : (dayMode ? Color.rgb(243, 246, 250) : (neonMode ? Color.rgb(2, 6, 20) : Color.rgb(2, 6, 23))))); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(); float h = getHeight(); float t = (System.currentTimeMillis() - start) / 1000f;
            paint.setStyle(Paint.Style.FILL);
            if ("t5".equals(themeMode)) {
                // Template 05: flat charcoal, no glows or grid.
                paint.setColor(Color.rgb(22, 24, 29));
                canvas.drawRect(0, 0, w, h, paint);
            } else if (neonMode) {
                drawGlow(canvas, w * (0.20f + 0.07f * (float)Math.sin(t * 0.7)), h * (0.16f + 0.05f * (float)Math.cos(t * 0.5)), w * 0.44f, Color.argb(105, 124, 58, 237));
                drawGlow(canvas, w * (0.84f + 0.05f * (float)Math.cos(t * 0.6)), h * (0.24f + 0.07f * (float)Math.sin(t * 0.4)), w * 0.38f, Color.argb(95, 236, 72, 153));
                drawGlow(canvas, w * (0.42f + 0.09f * (float)Math.sin(t * 0.35)), h * (0.84f + 0.04f * (float)Math.cos(t * 0.8)), w * 0.48f, Color.argb(90, 249, 115, 22));
                drawGlow(canvas, w * (0.72f + 0.06f * (float)Math.sin(t * 0.45)), h * (0.68f + 0.05f * (float)Math.cos(t * 0.55)), w * 0.36f, Color.argb(85, 45, 212, 191));
                float density = getResources().getDisplayMetrics().density;
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(1f); paint.setColor(Color.argb(22, 56, 189, 248));
                for (float x = 0; x <= w; x += 42f * density) canvas.drawLine(x, 0, x, h, paint);
                for (float y = 0; y <= h; y += 42f * density) canvas.drawLine(0, y, w, y, paint);
                paint.setStyle(Paint.Style.FILL);
                int[] dots = {Color.argb(150, 56, 189, 248), Color.argb(150, 168, 85, 247), Color.argb(150, 249, 115, 22), Color.argb(150, 45, 212, 191), Color.argb(150, 236, 72, 153)};
                for (int i = 0; i < 48; i++) {
                    float x = (float)((i * 97 + t * (20 + (i % 7) * 5)) % (w + 80)) - 40;
                    float y = (float)((i * 61 + Math.sin(t + i) * 24) % (h + 40));
                    paint.setColor(dots[i % dots.length]);
                    canvas.drawCircle(x, y, 2 + (i % 4), paint);
                }
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(3);
                for (int i = 0; i < 4; i++) {
                    paint.setColor(i % 2 == 0 ? Color.argb(80, 168, 85, 247) : Color.argb(80, 56, 189, 248));
                    float y = h * (0.18f + i * 0.2f) + (float)Math.sin(t * 1.3 + i) * 18;
                    canvas.drawLine(0, y, w, y + (float)Math.cos(t + i) * 28, paint);
                }
            } else if (dayMode) {
                paint.setColor(Color.rgb(243, 246, 250));
                canvas.drawRect(0, 0, w, h, paint);
                drawGlow(canvas, w * 0.88f, h * 0.08f, w * 0.34f, Color.argb(14, 37, 99, 235));
                drawGlow(canvas, w * 0.08f, h * 0.92f, w * 0.30f, Color.argb(10, 18, 53, 91));
            } else {
                drawGlow(canvas, w * (0.22f + 0.08f * (float)Math.sin(t * 0.7)), h * (0.18f + 0.06f * (float)Math.cos(t * 0.5)), w * 0.42f, Color.argb(90, 124, 58, 237));
                drawGlow(canvas, w * (0.82f + 0.06f * (float)Math.cos(t * 0.6)), h * (0.28f + 0.08f * (float)Math.sin(t * 0.4)), w * 0.36f, Color.argb(80, 236, 72, 153));
                drawGlow(canvas, w * (0.45f + 0.10f * (float)Math.sin(t * 0.35)), h * (0.82f + 0.05f * (float)Math.cos(t * 0.8)), w * 0.46f, Color.argb(70, 249, 115, 22));
                paint.setColor(Color.argb(120, 255, 255, 255));
                for (int i = 0; i < 42; i++) {
                    float x = (float)((i * 97 + t * (18 + (i % 7) * 5)) % (w + 80)) - 40;
                    float y = (float)((i * 61 + Math.sin(t + i) * 24) % (h + 40));
                    canvas.drawCircle(x, y, 2 + (i % 4), paint);
                }
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(3);
                for (int i = 0; i < 4; i++) {
                    paint.setColor(Color.argb(55, 196, 181, 253));
                    float y = h * (0.18f + i * 0.2f) + (float)Math.sin(t * 1.3 + i) * 18;
                    canvas.drawLine(0, y, w, y + (float)Math.cos(t + i) * 28, paint);
                }
            }
            postInvalidateDelayed(33);
        }
        private void drawGlow(Canvas canvas, float x, float y, float radius, int color) { paint.setColor(color); canvas.drawCircle(x, y, radius, paint); }
    }
}
