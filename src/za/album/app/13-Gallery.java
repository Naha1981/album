package za.album.app;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;

import java.util.ArrayList;
import java.util.List;

/** Reads the phone's own gallery through MediaStore. No file picker, no folder chooser. */
public class Gallery {

    public static List<AlbumBuilder.Photo> read(Context c) {
        List<AlbumBuilder.Photo> out = new ArrayList<>();
        String[] proj = {
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME
        };
        Cursor cur = null;
        try {
            cur = c.getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    proj, null, null, MediaStore.Images.Media.DATE_ADDED + " DESC");
            if (cur != null) {
                int iId = cur.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
                int iDate = cur.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED);
                int iW = cur.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH);
                int iH = cur.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT);
                int iB = cur.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME);
                while (cur.moveToNext()) {
                    String bucket = cur.getString(iB);
                    out.add(new AlbumBuilder.Photo(cur.getLong(iId), cur.getLong(iDate),
                            cur.getInt(iW), cur.getInt(iH), bucket == null ? "" : bucket));
                }
            }
        } catch (Exception e) {
            // an unreadable gallery is an empty gallery, never a crash
        } finally {
            if (cur != null) cur.close();
        }
        return out;
    }

    public static Uri uri(long id) {
        return Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, String.valueOf(id));
    }
}
