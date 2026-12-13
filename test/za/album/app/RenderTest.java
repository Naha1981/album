package za.album.app;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;
import android.widget.EditText;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Renders the four designed states at real phone heights, at 2x, and writes them out at
 * exactly 360x800 and 412x915 so what is reported is what the phone would show.
 */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34, manifest = "AndroidManifest.xml", assetDir = "/downloads/app/assets", resourceDir = "res")
public class RenderTest {

    private static final String OUT = "/downloads/app/proof";
    private static final int[] COLS = {0xFF2C4A6E, 0xFF7A5C3A, 0xFF3E6B4A, 0xFF6B3A5C, 0xFF4A4A6B,
            0xFF8A6A3A, 0xFF2E5A5A, 0xFF5C3A2E, 0xFF3A5C6E};

    private static StageView find(View v) {
        if (v instanceof StageView) return (StageView) v;
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                StageView f = find(g.getChildAt(i));
                if (f != null) return f;
            }
        }
        return null;
    }

    private static List<AlbumBuilder.Photo> gallery() {
        List<AlbumBuilder.Photo> all = new ArrayList<>();
        for (int i = 0; i < 4312; i++) {
            all.add(new AlbumBuilder.Photo(1000 + i, 1765470000L - (long) (i / 18) * 86400L, 3000, 2000, "Camera"));
        }
        return all;
    }

    private static void thumbs(StageView v) {
        for (int i = 0; i < 9; i++) {
            Bitmap b = Bitmap.createBitmap(420, 420, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setShader(new LinearGradient(0, 0, 420, 420, COLS[i], 0xFFE8DCC8, Shader.TileMode.CLAMP));
            c.drawRect(0, 0, 420, 420, p);
            p.setShader(null);
            p.setColor(0x30FFFFFF);
            for (int k = 0; k < 6; k++) c.drawCircle(60 + k * 60, 120 + (k % 3) * 80, 26, p);
            v.setThumb(i, b);
        }
    }

    /** Draws the real decor view at w x h pixels (2x of the dp size) and saves it at the dp size. */
    private void shot(Activity a, int wDp, int hDp, String tag) throws Exception {
        View decor = ((android.view.ViewGroup) a.findViewById(android.R.id.content)).getChildAt(0);
        int w = wDp * 2, h = hDp * 2;
        decor.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, w, h);
        Bitmap big = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        decor.draw(new Canvas(big));
        Bitmap out = Bitmap.createScaledBitmap(big, wDp, hDp, true);
        File dir = new File(OUT);
        dir.mkdirs();
        FileOutputStream fos = new FileOutputStream(new File(dir, tag + ".png"));
        out.compress(Bitmap.CompressFormat.PNG, 100, fos);
        fos.close();
        System.out.println("SHOT " + tag + " " + wDp + "x" + hDp);
    }

    @Test @Config(qualifiers = "w360dp-h800dp-xhdpi") public void firstScreen360() throws Exception {
        Activity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        ((MainActivity) a).setTestBottomInset(24 * 2);
        StageView v = find(a.getWindow().getDecorView());
        v.setReading(4312);
        ((MainActivity) a).fieldView().clearFocus();
        shot(a, 360, 800, "state1-first-360x800");
    }

    @Test @Config(qualifiers = "w360dp-h800dp-xhdpi") public void typing360() throws Exception {
        Activity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        MainActivity m = (MainActivity) a;
        m.setTestBottomInset(24 * 2);
        StageView v = find(a.getWindow().getDecorView());
        v.setReading(4312);
        EditText f = m.fieldView();
        f.requestFocus();
        f.setText("something for my mom's birthday");
        shot(a, 360, 800, "state2-typing-360x800");
    }

    /** The keyboard is up: the window is this much shorter and the field must still be on screen. */
    @Test @Config(qualifiers = "w360dp-h520dp-xhdpi") public void typingWithKeyboard360() throws Exception {
        Activity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        MainActivity m = (MainActivity) a;
        m.setTestBottomInset(0);
        StageView v = find(a.getWindow().getDecorView());
        v.setReading(4312);
        EditText f = m.fieldView();
        f.requestFocus();
        f.setText("something for my mom's birthday");
        shot(a, 360, 520, "state2-typing-keyboard-360x520");
        assertTrue("field still shown with the keyboard up", f.isShown());
    }

    @Test @Config(qualifiers = "w360dp-h800dp-xhdpi") public void choosing360() throws Exception {
        Activity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        ((MainActivity) a).setTestBottomInset(24 * 2);
        StageView v = find(a.getWindow().getDecorView());
        AlbumBuilder.Album alb = AlbumBuilder.build(gallery(), "something for my mom's birthday", 7);
        v.setChoosing(alb);
        v.setChoosingPhase(0.62f);
        shot(a, 360, 800, "state3-generating-360x800");
    }

    @Test @Config(qualifiers = "w360dp-h800dp-xhdpi") public void album360() throws Exception {
        Activity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        ((MainActivity) a).setTestBottomInset(24 * 2);
        StageView v = find(a.getWindow().getDecorView());
        AlbumBuilder.Album alb = AlbumBuilder.build(gallery(), "something for my mom's birthday", 7);
        v.setAlbum(alb);
        thumbs(v);
        v.setArrival(1f);
        shot(a, 360, 800, "state4-album-360x800");
    }

    @Test @Config(qualifiers = "w412dp-h915dp-xhdpi") public void album412() throws Exception {
        Activity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        ((MainActivity) a).setTestBottomInset(24 * 2);
        StageView v = find(a.getWindow().getDecorView());
        AlbumBuilder.Album alb = AlbumBuilder.build(gallery(), "lobola", 7);
        v.setAlbum(alb);
        thumbs(v);
        v.setArrival(1f);
        shot(a, 412, 915, "state4-album-412x915");
    }

    @Test @Config(qualifiers = "w412dp-h915dp-xhdpi") public void firstScreen412() throws Exception {
        Activity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        ((MainActivity) a).setTestBottomInset(24 * 2);
        StageView v = find(a.getWindow().getDecorView());
        v.setReading(4312);
        ((MainActivity) a).fieldView().clearFocus();
        shot(a, 412, 915, "state1-first-412x915");
    }

    /** Mid-arrival frame: prints landing one at a time. */
    @Test @Config(qualifiers = "w360dp-h800dp-xhdpi") public void arrivalFrame360() throws Exception {
        Activity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        ((MainActivity) a).setTestBottomInset(24 * 2);
        StageView v = find(a.getWindow().getDecorView());
        AlbumBuilder.Album alb = AlbumBuilder.build(gallery(), "braai", 7);
        v.setAlbum(alb);
        thumbs(v);
        v.setArrival(0.45f);
        shot(a, 360, 800, "state4-arriving-360x800");
    }

    /** The card that travels with the link. */
    @Test @Config(qualifiers = "w360dp-h800dp-xhdpi") public void shareCard() throws Exception {
        Activity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        MainActivity m = (MainActivity) a;
        m.setTestBottomInset(24 * 2);
        StageView v = find(a.getWindow().getDecorView());
        AlbumBuilder.Album alb = AlbumBuilder.build(gallery(), "lobola", 7);
        v.setAlbum(alb);
        thumbs(v);
        v.setArrival(1f);
        int w = 720, h = 1600;
        // exactly what MainActivity.share() draws: the stage alone, never the ask bar
        View decor = v;
        decor.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, w, h);
        Bitmap shot = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        decor.draw(new Canvas(shot));
        Bitmap cropped = Bitmap.createBitmap(shot, 0, 0, w, Math.round(h * 0.905f));
        Bitmap card = m.withFooter(cropped);
        File dir = new File(OUT);
        dir.mkdirs();
        FileOutputStream fos = new FileOutputStream(new File(dir, "share-card.png"));
        card.compress(Bitmap.CompressFormat.PNG, 100, fos);
        fos.close();
        System.out.println("SHOT share-card " + card.getWidth() + "x" + card.getHeight());
    }
}
