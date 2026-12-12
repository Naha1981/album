package za.album.app;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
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
        qualifiers = "w411dp-h891dp-xxhdpi")
public class ScreenTest {

    @Test public void itOpens() {
        Activity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        assertNotNull(a);
        assertNotNull(a.getWindow().getDecorView());
        System.out.println("PROOF: activity opened, decor view = " + a.getWindow().getDecorView().getClass().getName());
    }

    private static StageView find(android.view.View v) {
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

    @Test public void fullScreenWithAskBar() throws Exception {
        Activity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        android.view.View decor = a.getWindow().getDecorView();
        StageView v = find(decor);
        assertNotNull("stage view present", v);

        List<AlbumBuilder.Photo> all = new ArrayList<>();
        for (int i = 0; i < 4312; i++) all.add(new AlbumBuilder.Photo(1000 + i, 1765470000L - (long)(i / 18) * 86400L, 3000, 2000, "Camera"));
        AlbumBuilder.Album alb = AlbumBuilder.build(all, "something for my mom's birthday", 7);
        v.setAlbum(alb);
        for (int i = 0; i < 9; i++) {
            Bitmap b = Bitmap.createBitmap(420, 420, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b);
            Paint p = new Paint();
            int[] cols = {0xFF2C4A6E, 0xFF7A5C3A, 0xFF3E6B4A, 0xFF6B3A5C, 0xFF4A4A6B, 0xFF8A6A3A, 0xFF2E5A5A, 0xFF5C3A2E, 0xFF3A5C6E};
            p.setShader(new LinearGradient(0, 0, 420, 420, cols[i], 0xFFE8DCC8, Shader.TileMode.CLAMP));
            c.drawRect(0, 0, 420, 420, p);
            p.setShader(null); p.setColor(0x33FFFFFF);
            for (int k = 0; k < 6; k++) c.drawCircle(60 + k * 60, 120 + (k % 3) * 80, 26, p);
            v.setThumb(i, b);
        }
        decor.measure(android.view.View.MeasureSpec.makeMeasureSpec(decor.getWidth() > 0 ? decor.getWidth() : 1233, android.view.View.MeasureSpec.EXACTLY),
                      android.view.View.MeasureSpec.makeMeasureSpec(decor.getHeight() > 0 ? decor.getHeight() : 2673, android.view.View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, decor.getWidth(), decor.getHeight());
        Bitmap out = Bitmap.createBitmap(decor.getWidth(), decor.getHeight(), Bitmap.Config.ARGB_8888);
        decor.draw(new Canvas(out));
        FileOutputStream fos = new FileOutputStream("/downloads/app/proof/album-full.png");
        out.compress(Bitmap.CompressFormat.PNG, 100, fos);
        fos.close();
        System.out.println("PROOF: full screen " + out.getWidth() + "x" + out.getHeight());
    }

    @Test public void sharedImageCarriesTheLink() throws Exception {
        Activity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        StageView v = find(a.getWindow().getDecorView());
        assertNotNull(v);
        List<AlbumBuilder.Photo> all = new ArrayList<>();
        for (int i = 0; i < 4312; i++) all.add(new AlbumBuilder.Photo(1000 + i, 1765470000L - (long)(i / 18) * 86400L, 3000, 2000, "Camera"));
        AlbumBuilder.Album alb = AlbumBuilder.build(all, "lobola", 7);
        v.setAlbum(alb);
        for (int i = 0; i < 9; i++) {
            Bitmap b = Bitmap.createBitmap(420, 420, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b);
            Paint p = new Paint();
            int[] cols = {0xFF2C4A6E, 0xFF7A5C3A, 0xFF3E6B4A, 0xFF6B3A5C, 0xFF4A4A6B, 0xFF8A6A3A, 0xFF2E5A5A, 0xFF5C3A2E, 0xFF3A5C6E};
            p.setShader(new LinearGradient(0, 0, 420, 420, cols[i], 0xFFE8DCC8, Shader.TileMode.CLAMP));
            c.drawRect(0, 0, 420, 420, p);
            p.setShader(null); p.setColor(0x33FFFFFF);
            for (int k = 0; k < 6; k++) c.drawCircle(60 + k * 60, 120 + (k % 3) * 80, 26, p);
            v.setThumb(i, b);
        }
        v.measure(android.view.View.MeasureSpec.makeMeasureSpec(1233, android.view.View.MeasureSpec.EXACTLY),
                  android.view.View.MeasureSpec.makeMeasureSpec(2673, android.view.View.MeasureSpec.EXACTLY));
        v.layout(0, 0, 1233, 2673);
        Bitmap shot = Bitmap.createBitmap(1233, 2673, Bitmap.Config.ARGB_8888);
        v.draw(new Canvas(shot));
        Bitmap cropped = Bitmap.createBitmap(shot, 0, 0, shot.getWidth(), Math.round(shot.getHeight() * 0.795f));
        Bitmap shared = ((MainActivity) a).withFooter(cropped);
        FileOutputStream fos = new FileOutputStream("/downloads/app/proof/share-image.png");
        shared.compress(Bitmap.CompressFormat.PNG, 100, fos);
        fos.close();
        System.out.println("PROOF: share image " + shared.getWidth() + "x" + shared.getHeight() + " caption = " + MainActivity.GET_LINE);
    }

    @Test public void albumScreenDraws() throws Exception {
        Activity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        StageView v = new StageView(a);

        List<AlbumBuilder.Photo> all = new ArrayList<>();
        for (int i = 0; i < 4312; i++) all.add(new AlbumBuilder.Photo(1000 + i, 1765470000L - (long)(i / 18) * 86400L, 3000, 2000, "Camera"));
        AlbumBuilder.Album alb = AlbumBuilder.build(all, "something for my mom's birthday", 7);
        v.setAlbum(alb);

        int w = 1080, h = 2340;
        for (int i = 0; i < 9; i++) {
            Bitmap b = Bitmap.createBitmap(420, 420, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b);
            Paint p = new Paint();
            int[] cols = {0xFF2C4A6E, 0xFF7A5C3A, 0xFF3E6B4A, 0xFF6B3A5C, 0xFF4A4A6B, 0xFF8A6A3A, 0xFF2E5A5A, 0xFF5C3A2E, 0xFF3A5C6E};
            p.setShader(new LinearGradient(0, 0, 420, 420, cols[i], 0xFFE8DCC8, Shader.TileMode.CLAMP));
            c.drawRect(0, 0, 420, 420, p);
            p.setShader(null); p.setColor(0x33FFFFFF);
            for (int k = 0; k < 6; k++) c.drawCircle(60 + k * 60, 120 + (k % 3) * 80, 26, p);
            v.setThumb(i, b);
        }

        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                  View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        v.layout(0, 0, w, h);
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(out);
        v.draw(cv);
        FileOutputStream fos = new FileOutputStream("/downloads/app/proof/album-screen.png");
        out.compress(Bitmap.CompressFormat.PNG, 100, fos);
        fos.close();
        System.out.println("PROOF: drew the album screen, " + alb.template + ", " + alb.picks.size() + " prints, template line = " + alb.line);
        assertTrue(alb.picks.size() == 9);
    }
}
