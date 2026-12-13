package za.album.app;

import android.Manifest;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.InputStream;
import java.util.List;

public class MainActivity extends Activity {
    private static final int ASK = 7;

    private StageView stage;
    private EditText field;
    private TextView prompt, caption;
    private LinearLayout bar;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private List<AlbumBuilder.Photo> all;
    private boolean running = false;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(0xFF0B0B0E);
        getWindow().setNavigationBarColor(0xFF07070A);
        getWindow().getDecorView().setSystemUiVisibility(0);

        // a column, not a stack: the album takes the room that is left, the ask bar is always
        // at the bottom and can never be pushed off the screen
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF07070A);
        stage = new StageView(this);
        root.addView(stage, new LinearLayout.LayoutParams(-1, 0, 1f));

        bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.VERTICAL);
        bar.setPadding(dp(22), dp(6), dp(22), dp(30));

        // the ask: a line, then a field that looks like a field
        prompt = new TextView(this);
        prompt.setText("What are we making?");
        prompt.setTypeface(font("fonts/InstrumentSerif-Regular.ttf", Typeface.SERIF));
        prompt.setTextSize(21);
        prompt.setTextColor(0xFFF7F5F1);
        prompt.setPadding(dp(4), 0, 0, dp(8));
        bar.addView(prompt, new LinearLayout.LayoutParams(-1, -2));

        field = new EditText(this);
        field.setHint("type what you want");
        field.setHintTextColor(0xFFB9B3AB);
        field.setTextColor(0xFFF7F5F1);
        field.setTextSize(20);
        field.setTypeface(font("fonts/InstrumentSerif-Regular.ttf", Typeface.SERIF));
        field.setBackground(fieldBox(false));
        field.setPadding(dp(18), dp(15), dp(18), dp(15));
        field.setSingleLine(true);
        field.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        field.setImeOptions(EditorInfo.IME_ACTION_DONE);
        field.setOnEditorActionListener((v, action, e) -> {
            String words = field.getText().toString().trim();
            if (words.length() > 0) { field.clearFocus(); go(words); }
            return true;
        });
        field.setOnFocusChangeListener((v, has) -> {
            field.setBackground(fieldBox(has));
            if (has) showKeyboard(field);
            setTyping(has);
        });
        field.setOnClickListener(v -> showKeyboard(field));
        bar.addView(field, new LinearLayout.LayoutParams(-1, dp(56)));

        TextView surprise = new TextView(this);
        surprise.setText("SURPRISE ME");
        surprise.setGravity(Gravity.CENTER);
        surprise.setTypeface(font("fonts/JetBrainsMono.ttf", Typeface.MONOSPACE), Typeface.BOLD);
        surprise.setTextSize(12);
        surprise.setLetterSpacing(0.18f);
        surprise.setTextColor(0xFF1C1208);
        surprise.setBackground(round(0xFFFFB048, dp(26)));
        surprise.setPadding(0, dp(15), 0, dp(15));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        // weights, not fixed widths: the row can never be wider than the screen
        row.addView(surprise, new LinearLayout.LayoutParams(0, -2, 1.45f));
        surprise.setOnClickListener(v -> { field.clearFocus(); go(null); });

        TextView share = new TextView(this);
        share.setText("SHARE");
        share.setGravity(Gravity.CENTER);
        share.setTypeface(font("fonts/JetBrainsMono.ttf", Typeface.MONOSPACE), Typeface.BOLD);
        share.setTextSize(12);
        share.setLetterSpacing(0.18f);
        share.setTextColor(0xFFF7F5F1);
        share.setBackground(round(0x1FFFFFFF, dp(26)));
        share.setPadding(0, dp(15), 0, dp(15));
        LinearLayout.LayoutParams shp = new LinearLayout.LayoutParams(0, -2, 1f);
        shp.leftMargin = dp(12);
        row.addView(share, shp);
        share.setOnClickListener(v -> share());
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
        rlp.topMargin = dp(12);
        bar.addView(row, rlp);

        caption = new TextView(this);
        caption.setText("ONE TAP  \u00b7  IT CHOOSES FOR YOU");
        caption.setTypeface(font("fonts/JetBrainsMono.ttf", Typeface.MONOSPACE));
        caption.setTextSize(9);
        caption.setLetterSpacing(0.1f);
        caption.setTextColor(0xFF9A948C);
        caption.setPadding(dp(4), dp(10), 0, 0);
        bar.addView(caption, new LinearLayout.LayoutParams(-1, -2));

        root.addView(bar, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root);
        // the field does not steal focus on open: no keyboard until the person taps it
        root.setFocusableInTouchMode(true);
        root.requestFocus();
        getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        // the system bars are not a guess: the ask bar pads itself to the real bottom inset,
        // so the field sits above the gesture bar and above the keyboard on every phone
        root.setOnApplyWindowInsetsListener((v, ins) -> {
            int bottom = ins.getSystemWindowInsetBottom();
            bar.setPadding(dp(22), dp(6), dp(22), Math.min(dp(34), Math.max(dp(16), bottom + dp(8))));
            stage.setBottomInset(0);
            return ins;
        });
        root.requestApplyInsets();

        String perm = Build.VERSION.SDK_INT >= 33
                ? Manifest.permission.READ_MEDIA_IMAGES
                : Manifest.permission.READ_EXTERNAL_STORAGE;
        if (checkSelfPermission(perm) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{perm}, ASK);
        } else {
            go(null);
        }
    }

    @Override public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        super.onRequestPermissionsResult(code, perms, res);
        // granted or not, the app goes to work: an empty gallery is still a screen, not a wall
        go(null);
    }

    /** Typing is its own state: the promise line steps aside so nothing sits under the keyboard. */
    private void setTyping(boolean typing) {
        caption.setVisibility(typing ? View.GONE : View.VISIBLE);
        prompt.setVisibility(typing ? View.GONE : View.VISIBLE);
    }

    private void go(final String words) {
        if (running) return;
        running = true;
        stage.setReading(all == null ? 0 : all.size());
        new Thread(() -> {
            if (all == null) all = Gallery.read(MainActivity.this);
            final AlbumBuilder.Album a = AlbumBuilder.build(all, words, System.nanoTime());
            ui.post(() -> {
                stage.setChoosing(a);
                loadThumbs(a);
                ui.postDelayed(() -> { running = false; stage.setAlbum(a); }, 780);
            });
        }).start();
    }

    private void loadThumbs(final AlbumBuilder.Album a) {
        new Thread(() -> {
            for (int i = 0; i < a.picks.size() && i < 9; i++) {
                final int idx = i;
                final Bitmap bm = decode(a.picks.get(i).id, 420);
                if (bm != null) ui.post(() -> stage.setThumb(idx, bm));
            }
        }).start();
    }

    /** The one line that travels with every shared album, so the app can spread. */
    public static final String GET_URL = "https://github.com/Naha1981/album/releases/latest/download/album.apk";
    public static final String GET_LINE = "Made with Album. Get it on Android: " + GET_URL;

    private void share() {
        try {
            View v = stage;
            Bitmap shot = Bitmap.createBitmap(v.getWidth(), v.getHeight(), Bitmap.Config.ARGB_8888);
            v.draw(new android.graphics.Canvas(shot));
            Bitmap cropped = Bitmap.createBitmap(shot, 0, 0, shot.getWidth(),
                    Math.round(shot.getHeight() * 0.905f));
            Bitmap b = withFooter(cropped);
            java.io.File f = new java.io.File(getCacheDir(), "album.png");
            java.io.FileOutputStream out = new java.io.FileOutputStream(f);
            b.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.close();
            Uri u = Uri.parse("content://" + ShareProvider.AUTH + "/album.png");
            android.content.Intent i = new android.content.Intent(android.content.Intent.ACTION_SEND);
            i.setType("image/png");
            i.putExtra(android.content.Intent.EXTRA_STREAM, u);
            i.putExtra(android.content.Intent.EXTRA_TEXT, GET_LINE);
            i.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(android.content.Intent.createChooser(i, "Share the album"));
        } catch (Exception e) {
            // never crash on a share
        }
    }

    /** Adds a quiet strip carrying the download address, for places that drop the caption. */
    Bitmap withFooter(Bitmap shot) {
        int strip = Math.round(shot.getHeight() * 0.055f);
        Bitmap out = Bitmap.createBitmap(shot.getWidth(), shot.getHeight() + strip, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas c = new android.graphics.Canvas(out);
        c.drawColor(0xFF07070A);
        c.drawBitmap(shot, 0, 0, null);
        android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        p.setTypeface(font("fonts/JetBrainsMono.ttf", Typeface.MONOSPACE));
        p.setColor(0xFF9A948C);
        p.setTextSize(strip * 0.34f);
        p.setLetterSpacing(0.10f);
        String label = "MADE WITH ALBUM  \u00b7  " + GET_URL.replace("https://", "").toUpperCase(java.util.Locale.ROOT);
        float tw = p.measureText(label);
        float size = p.getTextSize();
        if (tw > shot.getWidth() * 0.92f) {
            p.setTextSize(size * (shot.getWidth() * 0.92f) / tw);
        }
        c.drawText(label, shot.getWidth() * 0.04f, shot.getHeight() + strip * 0.62f, p);
        return out;
    }

    private Bitmap decode(long id, int target) {
        try {
            ContentResolver cr = getContentResolver();
            Uri u = Gallery.uri(id);
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            try (InputStream in = cr.openInputStream(u)) { BitmapFactory.decodeStream(in, null, o); }
            int s = 1;
            while (o.outWidth / (s * 2) >= target) s *= 2;
            BitmapFactory.Options o2 = new BitmapFactory.Options();
            o2.inSampleSize = s;
            try (InputStream in = cr.openInputStream(u)) { return BitmapFactory.decodeStream(in, null, o2); }
        } catch (Exception e) {
            return null;
        }
    }

    /** Tests only: pretend the system bars take this many pixels at the bottom. */
    void setTestBottomInset(int px) {
        bar.setPadding(dp(22), dp(6), dp(22), Math.min(dp(34), Math.max(dp(16), px + dp(8))));
    }

    EditText fieldView() { return field; }
    StageView stageView() { return stage; }

    private void showKeyboard(View v) {
        v.requestFocus();
        android.view.inputmethod.InputMethodManager im =
                (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (im != null) im.showSoftInput(v, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
    }

    /** A field that reads as a field: a real border, not a faint pill. It lights when you type. */
    private GradientDrawable fieldBox(boolean focused) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(focused ? 0x26FFFFFF : 0x1AFFFFFF);
        d.setCornerRadius(dp(14));
        d.setStroke(Math.max(2, dp(1)), focused ? 0xFFFFB048 : 0x59FFFFFF);
        return d;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private Typeface font(String path, Typeface fallback) {
        try { return Typeface.createFromAsset(getAssets(), path); } catch (Exception e) { return fallback; }
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
}
