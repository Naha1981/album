package za.album.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;

import java.util.List;
import java.util.Locale;

/** The whole screen is drawn here, so the phone shows what the film showed. */
public class StageView extends View {

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Typeface serif, serifI, mono;
    private final Path clip = new Path();

    private List<AlbumBuilder.Photo> picks;
    private Bitmap[] thumbs = new Bitmap[9];
    private String templateName = "";
    private int c1 = 0xFFFFBA52, c2 = 0xFFFF5C38;
    private int total = 0;
    private String line = "";
    private boolean reading = true;
    private float appear = 0f;
    private int bottomInset = 0;
    private float arrival = 0f;
    private android.animation.ValueAnimator anim;

    public StageView(Context c) {
        super(c);
        serif = font(c, "fonts/InstrumentSerif-Regular.ttf", Typeface.SERIF);
        serifI = font(c, "fonts/InstrumentSerif-Italic.ttf", Typeface.SERIF);
        mono = font(c, "fonts/JetBrainsMono.ttf", Typeface.MONOSPACE);
        setBackgroundColor(0xFF07070A);
    }

    private static Typeface font(android.content.Context c, String path, Typeface fallback) {
        try { return Typeface.createFromAsset(c.getAssets(), path); } catch (Exception e) { return fallback; }
    }

    /** The ask bar owns the bottom of the screen; the album lays itself out above it. */
    public void setBottomInset(int px) {
        if (px != bottomInset) { bottomInset = px; invalidate(); }
    }

    public void setReading(int found) { reading = true; total = found; invalidate(); }

    /** 0 to 1: how far the album has arrived on screen. Exposed so tests can capture any frame. */
    public void setArrival(float v) { arrival = v; invalidate(); }

    public void setAlbum(AlbumBuilder.Album a) {
        reading = false;
        picks = a.picks;
        total = a.total;
        line = a.line;
        templateName = a.template;
        Template t = Template.named(a.template);
        c1 = t.c1; c2 = t.c2;
        thumbs = new Bitmap[9];
        arrive();
    }

    private void arrive() {
        if (anim != null) anim.cancel();
        arrival = 0f;
        anim = android.animation.ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(1750);
        anim.setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f));
        anim.addUpdateListener(x -> { arrival = (float) x.getAnimatedValue(); invalidate(); });
        anim.start();
    }

    public void setThumb(int i, Bitmap b) { if (i >= 0 && i < 9) { thumbs[i] = b; invalidate(); } }

    @Override protected void onDraw(Canvas cv) {
        float w = getWidth(), h = getHeight();
        float H = Math.max(h - bottomInset, h * 0.45f);
        p.setShader(new LinearGradient(0, 0, 0, h, 0xFF0B0B0F, 0xFF050507, Shader.TileMode.CLAMP));
        cv.drawRect(0, 0, w, h, p);
        p.setShader(null);

        // warm light behind the stack
        p.setShader(new android.graphics.RadialGradient(w * 0.5f, h * 0.42f, w * 0.9f,
                0x33FF9A50, 0x00000000, Shader.TileMode.CLAMP));
        cv.drawRect(0, 0, w, h, p);
        p.setShader(null);

        float kick = w * 0.034f;
        // the mark, not just the word: the serif A from the icon, in the film's amber
        p.setTypeface(serif);
        p.setTextSize(H * 0.052f);
        p.setColor(0xFFFFBA52);
        cv.drawText("A", w * 0.08f, H * 0.062f, p);
        float markW = p.measureText("A");
        monoText(cv, "ALBUM", w * 0.08f + markW + w * 0.022f, H * 0.058f, kick, 0xFFB9B3AB);
        p.setColor(0x55FFFFFF); p.setStrokeWidth(1.5f);
        cv.drawLine(w * 0.08f, H * 0.080f, w * 0.08f + w * 0.34f, H * 0.080f, p);

        if (reading) {
            serifText(cv, "Reading your", w * 0.08f, H * 0.22f, h * 0.062f, 0xFFF7F5F1, false);
            serifText(cv, "gallery", w * 0.08f, H * 0.30f, h * 0.062f, 0xFFF7F5F1, true);
            monoText(cv, total + " PHOTOS", w * 0.08f, H * 0.38f, kick, 0xFF9A948C);
            return;
        }

        if (picks == null) return;

        float numSize = Math.min(H * 0.115f, w * 0.30f);
        float countIn = eo(clamp(arrival * 2.2f));
        int shown = Math.round(picks.size() * countIn);
        p.setAlpha(255);
        serifText(cv, String.valueOf(shown), w * 0.08f, H * 0.175f, numSize, 0xFFF7F5F1, false);
        monoText(cv, line.toUpperCase(Locale.ROOT), w * 0.08f, H * 0.215f, kick, 0xFFFFC88C);
        monoText(cv, templateName.toUpperCase(Locale.ROOT), w * 0.08f, H * 0.248f, kick, 0xFF9A948C);

        // the grid fits whatever room the ask bar leaves, on any screen
        float gap = w * 0.028f;
        float cellW = (w - w * 0.16f - 2 * gap) / 3f;
        float top = H * 0.272f;
        float limit = H * 0.860f;
        float pitch = (limit - top) / 3f;
        float cell = Math.min(cellW, (pitch - gap * 1.15f) / 1.10f);
        float gridW = 3 * cell + 2 * gap;
        float x0 = (w - gridW) / 2f;
        float y0 = top + (pitch - cell * 1.10f) / 2f;
        for (int i = 0; i < picks.size() && i < 9; i++) {
            int r = i / 3, c = i % 3;
            float t0 = 0.10f + i * 0.055f;
            float pr = clamp((arrival - t0) / 0.42f);
            if (pr <= 0) continue;
            float sc = 0.88f + 0.12f * eob(pr, 1.9f);
            float dx = (1 - eo(pr)) * 34f;
            float dy = (1 - eo(pr)) * 46f;
            float cx2 = x0 + c * (cell + gap) + cell / 2 + dx;
            float cy2 = y0 + r * pitch + cell * 0.55f + dy;
            cv.save();
            cv.translate(cx2, cy2);
            cv.scale(sc, sc);
            cv.translate(-cell / 2, -cell * 0.55f);
            cv.saveLayerAlpha(0, 0, (int) cell, (int) (cell * 1.2f), (int) (255 * clamp(pr * 2.5f)));
            drawPrint(cv, 0, 0, cell, i);
            cv.restore();
            cv.restore();
        }

        monoText(cv, "NOTHING PICKED  \u00b7  NOTHING SORTED", w * 0.08f, H * 0.935f, kick * 0.9f, 0xFF9A948C);
    }

    private void drawPrint(Canvas cv, float x, float y, float s, int i) {
        float b = s * 0.055f;
        RectF paper = new RectF(x, y, x + s, y + s + s * 0.10f);
        p.setColor(0xFFFAF8F3);
        cv.drawRoundRect(paper, s * 0.02f, s * 0.02f, p);
        Bitmap bm = thumbs[i];
        if (bm != null) {
            RectF dst = new RectF(x + b, y + b, x + s - b, y + s - b);
            clip.reset();
            clip.addRoundRect(dst, s * 0.012f, s * 0.012f, Path.Direction.CW);
            cv.save(); cv.clipPath(clip);
            Rect src = new Rect(0, 0, bm.getWidth(), bm.getHeight());
            cv.drawBitmap(bm, src, dst, p);
            cv.restore();
        }
        RectF strip = new RectF(x + b, y + s - b + b * 0.2f, x + s - b, y + s + s * 0.045f);
        p.setShader(new LinearGradient(strip.left, 0, strip.right, 0, c1, c2, Shader.TileMode.CLAMP));
        cv.drawRoundRect(strip, s * 0.012f, s * 0.012f, p);
        p.setShader(null);
    }

    private static float clamp(float v) { return v < 0 ? 0 : (v > 1 ? 1 : v); }
    private static float eo(float t) { float u = 1 - t; return 1 - u * u * u; }
    private static float eob(float t, float s) { float u = t - 1; return 1 + (s + 1) * u * u * u + s * u * u; }

    private void serifText(Canvas cv, String s, float x, float y, float size, int col, boolean italic) {
        p.setTypeface(italic ? serifI : serif);
        p.setTextSize(size);
        p.setColor(col);
        cv.drawText(s, x, y, p);
    }

    private void monoText(Canvas cv, String s, float x, float y, float size, int col) {
        p.setTypeface(mono);
        p.setTextSize(size);
        p.setColor(col);
        p.setLetterSpacing(0.12f);
        cv.drawText(s, x, y, p);
        p.setLetterSpacing(0f);
    }
}
