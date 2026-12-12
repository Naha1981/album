package za.album.app;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;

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
@Config(sdk = 34, manifest = "AndroidManifest.xml", assetDir = "/downloads/app/assets", resourceDir = "res",
        qualifiers = "w360dp-h640dp-xhdpi")
public class ArrivalTest {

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

    @Test public void arrivalFrames() throws Exception {
        Activity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        View root = ((android.view.ViewGroup) a.findViewById(android.R.id.content)).getChildAt(0);
        StageView v = find(root);
        List<AlbumBuilder.Photo> all = new ArrayList<>();
        for (int i = 0; i < 4312; i++) all.add(new AlbumBuilder.Photo(1000 + i, 1765470000L - (long)(i / 18) * 86400L, 3000, 2000, "Camera"));
        v.setAlbum(AlbumBuilder.build(all, "lobola", 7));
        int[] cols = {0xFF2C4A6E, 0xFF7A5C3A, 0xFF3E6B4A, 0xFF6B3A5C, 0xFF4A4A6B, 0xFF8A6A3A, 0xFF2E5A5A, 0xFF5C3A2E, 0xFF3A5C6E};
        for (int i = 0; i < 9; i++) {
            Bitmap b = Bitmap.createBitmap(200, 200, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b);
            android.graphics.Paint p = new android.graphics.Paint();
            p.setColor(cols[i]);
            c.drawRect(0, 0, 200, 200, p);
            p.setColor(0x33FFFFFF);
            for (int k = 0; k < 6; k++) c.drawCircle(40 + k * 24, 60 + (k % 3) * 40, 14, p);
            v.setThumb(i, b);
        }
        float[] stops = {0.18f, 0.42f, 0.68f, 1.0f};
        Bitmap[] frames = new Bitmap[stops.length];
        for (int i = 0; i < stops.length; i++) {
            v.setArrival(stops[i]);
            root.measure(View.MeasureSpec.makeMeasureSpec(720, View.MeasureSpec.EXACTLY),
                         View.MeasureSpec.makeMeasureSpec(1280, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, 720, 1280);
            Bitmap out = Bitmap.createBitmap(720, 1280, Bitmap.Config.ARGB_8888);
            root.draw(new Canvas(out));
            frames[i] = out;
        }
        Bitmap sheet = Bitmap.createBitmap(360 * stops.length, 640, Bitmap.Config.ARGB_8888);
        Canvas sc = new Canvas(sheet);
        for (int i = 0; i < stops.length; i++) {
            sc.drawBitmap(Bitmap.createScaledBitmap(frames[i], 360, 640, true), i * 360, 0, null);
        }
        FileOutputStream fos = new FileOutputStream("/downloads/app/proof/arrival-frames.png");
        sheet.compress(Bitmap.CompressFormat.PNG, 100, fos);
        fos.close();
        System.out.println("PROOF: arrival frames at " + stops.length + " stops");
    }
}
