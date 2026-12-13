package za.album.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;

import java.util.List;
import java.util.Locale;

/**
 * The whole screen above the ask bar is drawn here, in four designed states:
 * reading the gallery, choosing the nine, the album arriving, the album settled.
 */
public class StageView extends View {

    public static final int READING = 0, CHOOSING = 1, ALBUM = 2;

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Typeface serif, serifI, mono;
    private final Path clip = new Path();

    private int mode = READING;
    private List<AlbumBuilder.Photo> picks;
    private Bitmap[] thumbs = new Bitmap[9];
    private String templateName = "";
    private int c1 = 0xFFFFBA52, c2 = 0xFFFF5C38;
    private int total = 0;
    private String line = "";
    private float arrival = 0f;
    private float choose = 0f;
    private int bottomInset = 0;
    private android.animation.ValueAnimator anim, scan;

    public StageView(Context c) {
        super(c);
        serif = font(c, "fonts/InstrumentSerif-Regular.ttf", Typeface.SERIF);
        serifI = font(c, "fonts/InstrumentSerif-Italic.ttf", Typeface.SERIF);
        mono = font(c, "fonts/JetBrainsMono.ttf", Typeface.MONOSPACE);
        setBackgroundColor(0xFF07070A);
        ink.setColor(0xFF07070A);
    }

    private static Typeface font(Context c, String path, Typeface fallback) {
        try { return Typeface.createFromAsset(c.getAssets(), path); } catch (Exception e) { return fallback; }
    }

    /** The ask bar owns the bottom of the screen; the stage lays itself out above it. */
    public void setBottomInset(int px) {
        if (px != bottomInset) { bottomInset = px; invalidate(); }
    }

    // ---------- states ----------

    /** First screen: the app is reading the phone's gallery. */
    public void setReading(int found) {
        stop();
        mode = READING;
        total = found;
        picks = null;
        thumbs = new Bitmap[9];
        invalidate();
    }

    /** The nine are chosen and the prints are being laid down, before any photo has loaded. */
    public void setChoosing(AlbumBuilder.Album a) {
        stop();
        mode = CHOOSING;
        carry(a);
        choose = 0f;
        scan = android.animation.ValueAnimator.ofFloat(0f, 1f);
        scan.setDuration(900);
        scan.addUpdateListener(x -> { choose = (float) x.getAnimatedValue(); invalidate(); });
        scan.start();
    }

    /** Tests and slow frames: hold the sweep at a given point. */
    public void setChoosingPhase(float v) { if (scan != null) scan.cancel(); choose = v; invalidate(); }

    /** The album, print by print. */
    public void setAlbum(AlbumBuilder.Album a) {
        stop();
        mode = ALBUM;
        carry(a);
        thumbs = new Bitmap[9];
        arrive();
    }

    private void carry(AlbumBuilder.Album a) {
        picks = a.picks;
        total = a.total;
        line = a.line;
        templateName = a.template;
        Template t = Template.named(a.template);
        c1 = t.c1; c2 = t.c2;
    }

    private void stop() {
        if (anim != null) { anim.cancel(); anim = null; }
        if (scan != null) { scan.cancel(); scan = null; }
    }

    private void arrive() {
        arrival = 0f;
        anim = android.animation.ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(1750);
        anim.setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f));
        anim.addUpdateListener(x -> { arrival = (float) x.getAnimatedValue(); invalidate(); });
        anim.start();
    }

    /** 0 to 1: how far the album has arrived on screen. Exposed so tests can capture any frame. */
    public void setArrival(float v) { if (anim != null) anim.cancel(); arrival = v; invalidate(); }

    public void setThumb(int i, Bitmap b) { if (i >= 0 && i < 9) { thumbs[i] = b; invalidate(); } }

    public int mode() { return mode; }

    // ---------- drawing ----------

    @Override protected void onDraw(Canvas cv) {
        float w = getWidth(), h = getHeight();
        float H = Math.max(h - bottomInset, h * 0.45f);

        p.setShader(new LinearGradient(0, 0, 0, h, 0xFF0B0B0F, 0xFF050507, Shader.TileMode.CLAMP));
        cv.drawRect(0, 0, w, h, p);
        p.setShader(new RadialGradient(w * 0.5f, H * 0.42f, w * 0.95f, 0x33FF9A50, 0x00000000, Shader.TileMode.CLAMP));
        cv.drawRect(0, 0, w, h, p);
        p.setShader(null);

        header(cv, w, H);
        if (mode == READING) readingState(cv, w, H);
        else if (mode == CHOOSING) choosingState(cv, w, H);
        else albumState(cv, w, H);
    }

    private void header(Canvas cv, float w, float H) {
        float x = w * 0.08f;
        p.setTypeface(serif);
        p.setTextSize(H * 0.052f);
        p.setShader(new LinearGradient(x, H * 0.030f, x, H * 0.072f, 0xFFFFC46A, 0xFFFF5C38, Shader.TileMode.CLAMP));
        cv.drawText("A", x, H * 0.068f, p);
        p.setShader(null);
        float markW = p.measureText("A");
        monoText(cv, "ALBUM", x + markW + w * 0.024f, H * 0.062f, H * 0.0195f, 0xFFB9B3AB);
        p.setColor(0x3DFFFFFF);
        p.setStrokeWidth(Math.max(1f, w * 0.0022f));
        cv.drawLine(x, H * 0.086f, x + w * 0.30f, H * 0.086f, p);
    }

    private void readingState(Canvas cv, float w, float H) {
        float x = w * 0.08f;
        serifText(cv, "Reading your", x, H * 0.20f, H * 0.072f, 0xFFF7F5F1, false);
        serifText(cv, "gallery", x, H * 0.275f, H * 0.072f, 0xFFF7F5F1, true);
        monoText(cv, total > 0 ? count(total) + " PHOTOS ON THIS PHONE" : "LOOKING THROUGH YOUR PHOTOS",
                x, H * 0.325f, H * 0.0215f, 0xFF9A948C);

        Grid g = grid(w, H);
        for (int i = 0; i < 9; i++) ghost(cv, g, i, 0.5f);
        footer(cv, w, H, "NOTHING PICKED  \u00b7  NOTHING SORTED");
    }

    private void choosingState(Canvas cv, float w, float H) {
        float x = w * 0.08f;
        serifText(cv, "Choosing", x, H * 0.20f, H * 0.072f, 0xFFF7F5F1, false);
        serifText(cv, "nine prints", x, H * 0.275f, H * 0.072f, 0xFFF7F5F1, true);
        monoFit(cv, "FROM " + count(total) + " PHOTOS  \u00b7  " + templateName.toUpperCase(Locale.ROOT),
                x, H * 0.325f, H * 0.0215f, 0xFFFFC88C, w * 0.84f);

        Grid g = grid(w, H);
        float sweepY = g.top + (g.bottom - g.top) * choose;
        for (int i = 0; i < 9; i++) {
            int r = i / 3;
            float slotMid = g.y0 + r * g.pitch + g.cell * 0.55f;
            float filled = clamp((sweepY - slotMid + g.cell * 0.45f) / (g.cell * 0.9f));
            if (filled <= 0f) ghost(cv, g, i, 0.5f);
            else print(cv, g, i, filled);
        }
        p.setColor(0x33FFC88C);
        p.setStrokeWidth(Math.max(1f, w * 0.003f));
        if (choose > 0f && choose < 1f) cv.drawLine(w * 0.08f, sweepY, w * 0.92f, sweepY, p);
        footer(cv, w, H, "NINE PRINTS  \u00b7  ONE TEMPLATE");
    }

    private void albumState(Canvas cv, float w, float H) {
        float x = w * 0.08f;
        if (picks == null) return;

        if (picks.isEmpty()) {
            serifText(cv, "Nothing to", x, H * 0.20f, H * 0.072f, 0xFFF7F5F1, false);
            serifText(cv, "read yet", x, H * 0.275f, H * 0.072f, 0xFFF7F5F1, true);
            monoText(cv, "LET ALBUM SEE YOUR PHOTOS, THEN TAP SURPRISE ME", x, H * 0.325f, H * 0.0215f, 0xFF9A948C);
            footer(cv, w, H, "NOTHING PICKED  \u00b7  NOTHING SORTED");
            return;
        }

        float numSize = Math.min(H * 0.105f, w * 0.26f);
        float base = H * 0.195f;
        float countIn = eo(clamp(arrival * 2.2f));
        int shown = Math.round(picks.size() * countIn);
        String num = String.valueOf(shown);
        serifText(cv, num, x, base, numSize, 0xFFF7F5F1, false);
        float numW = p.measureText(num);
        monoText(cv, "PRINTS", x + numW + w * 0.028f, base, H * 0.0215f, 0xFFFFC88C);
        monoFit(cv, "FROM " + count(total) + " PHOTOS  \u00b7  " + templateName.toUpperCase(Locale.ROOT),
                x, H * 0.243f, H * 0.0215f, 0xFF9A948C, w * 0.84f);

        Grid g = grid(w, H);
        for (int i = 0; i < picks.size() && i < 9; i++) {
            float t0 = 0.10f + i * 0.055f;
            float pr = clamp((arrival - t0) / 0.42f);
            if (pr <= 0) continue;
            print(cv, g, i, pr);
        }
        footer(cv, w, H, "ONE ALBUM  \u00b7  SHARED AS ONE IMAGE");
    }

    // ---------- pieces ----------

    /** One grid geometry for every state, so nothing moves when the state changes. */
    private static class Grid {
        float x0, y0, cell, gap, pitch, top, bottom;
    }

    private Grid grid(float w, float H) {
        Grid g = new Grid();
        g.gap = w * 0.026f;
        float cellW = (w - w * 0.12f - 2 * g.gap) / 3f;
        g.top = H * 0.335f;
        g.bottom = H * 0.890f;
        g.pitch = (g.bottom - g.top) / 3f;
        g.cell = Math.min(cellW, (g.pitch - g.gap * 1.2f) / 1.12f);
        float gridW = 3 * g.cell + 2 * g.gap;
        g.x0 = (w - gridW) / 2f;
        g.y0 = g.top + (g.pitch - g.cell * 1.12f) / 2f;
        return g;
    }

    /** An empty slot: the print that is about to be there. */
    private void ghost(Canvas cv, Grid g, int i, float alpha) {
        int r = i / 3, c = i % 3;
        float x = g.x0 + c * (g.cell + g.gap), y = g.y0 + r * g.pitch;
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1f, g.cell * 0.008f));
        p.setColor(0x24FFFFFF);
        cv.drawRoundRect(new RectF(x, y, x + g.cell, y + g.cell * 1.10f), g.cell * 0.02f, g.cell * 0.02f, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor((int) (0x0AFFFFFF * alpha));
        cv.drawRoundRect(new RectF(x, y, x + g.cell, y + g.cell * 1.10f), g.cell * 0.02f, g.cell * 0.02f, p);
    }

    /** A print: paper, the photo, the template's colour strip. */
    private void print(Canvas cv, Grid g, int i, float progress) {
        int r = i / 3, c = i % 3;
        float s = g.cell;
        float t0 = 0.10f + i * 0.055f;
        float pr = i >= 0 && mode == ALBUM ? clamp((arrival - t0) / 0.42f) : progress;
        if (pr <= 0) return;
        float sc = 0.88f + 0.12f * eob(pr, 1.9f);
        float dx = (1 - eo(pr)) * s * 0.12f;
        float dy = (1 - eo(pr)) * s * 0.16f;
        float cx = g.x0 + c * (s + g.gap) + s / 2 + dx;
        float cy = g.y0 + r * g.pitch + s * 0.55f + dy;

        cv.save();
        cv.translate(cx, cy);
        cv.scale(sc, sc);
        cv.translate(-s / 2, -s * 0.55f);
        cv.saveLayerAlpha(0, 0, (int) s, (int) (s * 1.2f), (int) (255 * clamp(pr * 2.5f)));

        float b = s * 0.055f;
        RectF paper = new RectF(0, 0, s, s * 1.10f);
        p.setShader(null);
        p.setColor(0xFFFAF8F3);
        cv.drawRoundRect(paper, s * 0.02f, s * 0.02f, p);

        Bitmap bm = thumbs[i];
        RectF dst = new RectF(b, b, s - b, s - b);
        if (bm != null) {
            clip.reset();
            clip.addRoundRect(dst, s * 0.012f, s * 0.012f, Path.Direction.CW);
            cv.save(); cv.clipPath(clip);
            cv.drawBitmap(bm, new Rect(0, 0, bm.getWidth(), bm.getHeight()), dst, p);
            cv.restore();
        } else {
            p.setColor(0x14000000);
            cv.drawRoundRect(dst, s * 0.012f, s * 0.012f, p);
        }

        RectF strip = new RectF(b, s - b + b * 0.2f, s - b, s * 1.045f);
        p.setShader(new LinearGradient(strip.left, 0, strip.right, 0, c1, c2, Shader.TileMode.CLAMP));
        cv.drawRoundRect(strip, s * 0.012f, s * 0.012f, p);
        p.setShader(null);
        cv.restore();
        cv.restore();
    }

    private void footer(Canvas cv, float w, float H, String s) {
        monoText(cv, s, w * 0.08f, H * 0.945f, H * 0.0185f, 0xFF7E7973);
    }

    private static String count(int n) { return String.format(Locale.ROOT, "%,d", n).replace(',', ' '); }

    private static float clamp(float v) { return v < 0 ? 0 : (v > 1 ? 1 : v); }
    private static float eo(float t) { float u = 1 - t; return 1 - u * u * u; }
    private static float eob(float t, float s) { float u = t - 1; return 1 + (s + 1) * u * u * u + s * u * u; }

    private void serifText(Canvas cv, String s, float x, float y, float size, int col, boolean italic) {
        p.setTypeface(italic ? serifI : serif);
        p.setTextSize(size);
        p.setColor(col);
        cv.drawText(s, x, y, p);
    }

    /** A mono line that shrinks to the screen instead of running off it. */
    private void monoFit(Canvas cv, String s, float x, float y, float size, int col, float maxW) {
        p.setTypeface(mono);
        p.setLetterSpacing(0.12f);
        p.setTextSize(size);
        float w = p.measureText(s);
        if (w > maxW) p.setTextSize(size * maxW / w);
        p.setColor(col);
        cv.drawText(s, x, y, p);
        p.setLetterSpacing(0f);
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
