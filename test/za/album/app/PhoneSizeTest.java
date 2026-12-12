package za.album.app;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import android.widget.EditText;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34, manifest = "AndroidManifest.xml", assetDir = "/downloads/app/assets", resourceDir = "res")
public class PhoneSizeTest {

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

    private static void collect(View v, java.util.List<View> out) {
        if (v.getVisibility() != View.VISIBLE) return;
        if (v.getWidth() > 0 && v.getHeight() > 0) out.add(v);
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) collect(g.getChildAt(i), out);
        }
    }

    private void run(String tag, int w, int h) throws Exception {
        Activity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        EditText field = ((MainActivity) a).fieldView();
        assertNotNull("the ask field exists", field);
        assertTrue("the ask field is on screen", field.isShown());
        assertTrue("the ask field is tall enough for a thumb: " + field.getHeight(), field.getHeight() > 100);
        assertTrue("the ask field takes typing", field.isFocusableInTouchMode());

        View decor = ((android.view.ViewGroup) a.findViewById(android.R.id.content)).getChildAt(0);
        StageView v = find(decor);
        List<AlbumBuilder.Photo> all = new ArrayList<>();
        for (int i = 0; i < 4312; i++) all.add(new AlbumBuilder.Photo(1000 + i, 1765470000L - (long)(i / 18) * 86400L, 3000, 2000, "Camera"));
        v.setAlbum(AlbumBuilder.build(all, "lobola", 7));
        for (int i = 0; i < 9; i++) {
            Bitmap b = Bitmap.createBitmap(200, 200, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b);
            android.graphics.Paint p = new android.graphics.Paint();
            int[] cols = {0xFF2C4A6E, 0xFF7A5C3A, 0xFF3E6B4A, 0xFF6B3A5C, 0xFF4A4A6B, 0xFF8A6A3A, 0xFF2E5A5A, 0xFF5C3A2E, 0xFF3A5C6E};
            p.setColor(cols[i]);
            c.drawRect(0, 0, 200, 200, p);
            v.setThumb(i, b);
        }
        decor.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                      View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, w, h);
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        decor.draw(new Canvas(out));
        FileOutputStream fos = new FileOutputStream("/downloads/app/proof/" + tag + ".png");
        out.compress(Bitmap.CompressFormat.PNG, 100, fos);
        fos.close();
        // every edge: nothing may sit outside the screen, on any of these heights
        java.util.List<View> all2 = new java.util.ArrayList<>();
        collect(decor, all2);
        int[] origin = new int[2];
        decor.getLocationInWindow(origin);
        for (View c : all2) {
            int[] p = new int[2];
            c.getLocationInWindow(p);
            int left = p[0] - origin[0], top2 = p[1] - origin[1];
            assertTrue(c.getClass().getSimpleName() + " starts off-screen: left=" + left, left >= 0);
            assertTrue(c.getClass().getSimpleName() + " runs off the right edge: right=" + (left + c.getWidth()) + " > " + w,
                    left + c.getWidth() <= w);
            assertTrue(c.getClass().getSimpleName() + " runs off the bottom: bottom=" + (top2 + c.getHeight()) + " > " + h,
                    top2 + c.getHeight() <= h);
        }
        int[] loc = new int[2];
        field.getLocationInWindow(loc);
        System.out.println("PROOF " + tag + ": screen " + w + "x" + h
                + " | stage " + v.getHeight() + "px"
                + " | field top=" + loc[1] + " bottom=" + (loc[1] + field.getHeight())
                + " (" + field.getWidth() + "x" + field.getHeight() + ")"
                + " | field fully on screen: " + (loc[1] >= 0 && loc[1] + field.getHeight() <= h));
    }

    @Test @Config(qualifiers = "w360dp-h560dp-xhdpi") public void veryShortScreen() throws Exception { run("phone-560", 720, 1120); }

    @Test @Config(qualifiers = "w360dp-h640dp-xhdpi") public void shortScreen() throws Exception { run("phone-640", 720, 1280); }

    @Test @Config(qualifiers = "w360dp-h700dp-xhdpi") public void midScreen() throws Exception { run("phone-700", 720, 1400); }

    @Test @Config(qualifiers = "w360dp-h800dp-xhdpi") public void tallScreen() throws Exception { run("phone-800", 720, 1600); }
}
