package za.album.app;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/** Pure logic: no Android imports, so it runs the same on a phone and in a JVM test. */
public class AlbumBuilder {

    public static class Photo {
        public final long id;
        public final long added;
        public final int w, h;
        public final String bucket;
        public Photo(long id, long added, int w, int h, String bucket) {
            this.id = id; this.added = added; this.w = w; this.h = h; this.bucket = bucket;
        }
    }

    public static class Album {
        public String template;
        public int total;
        public int considered;
        public List<Photo> picks = new ArrayList<>();
        public String line = "";
    }

    private static final String[][] WORDS = {
        {"birthday", "Birthday"}, {"bday", "Birthday"}, {"21st", "21st"}, {"twenty first", "21st"},
        {"matric", "Matric dance"}, {"farewell", "Matric dance"}, {"wedding", "White wedding"},
        {"umembeso", "Umembeso"}, {"umabo", "Umembeso"}, {"lobola", "Lobola"}, {"graduation", "Graduation"},
        {"graduate", "Graduation"}, {"baby", "Baby shower"}, {"shower", "Baby shower"},
        {"club", "Club night"}, {"party", "Club night"}, {"amapiano", "Amapiano groove"},
        {"groove", "Amapiano groove"}, {"sunday", "Sunday lunch"}, {"lunch", "Sunday lunch"},
        {"braai", "Braai"}, {"shisanyama", "Braai"}, {"church", "Church"}, {"gospel", "Church"},
        {"couple", "Couples"}, {"love", "Couples"}, {"memorial", "Memorial"}, {"funeral", "Memorial"},
        {"stokvel", "Stokvel"}, {"kids", "Sunday lunch"}, {"family", "Sunday lunch"}, {"beach", "Sunday lunch"}
    };

    public static Template templateFor(String words, long seed) {
        if (words != null) {
            String w = words.toLowerCase(Locale.ROOT);
            for (String[] pair : WORDS) if (w.contains(pair[0])) return Template.named(pair[1]);
        }
        Random r = new Random(seed);
        return Template.ALL[r.nextInt(Template.ALL.length)];
    }

    public static Album build(List<Photo> all, String words, long seed) {
        Album a = new Album();
        a.total = all.size();
        a.template = templateFor(words, seed).name;

        List<Photo> good = new ArrayList<>();
        for (Photo p : all) {
            if (p.w < 480 || p.h < 480) continue;
            if (p.w * 3 < p.h * 2) continue;
            good.add(p);
        }
        a.considered = good.size();

        Set<String> days = new HashSet<>();
        for (Photo p : good) {
            String day = p.bucket + "#" + (p.added / 86400L);
            if (days.contains(day)) continue;
            days.add(day);
            a.picks.add(p);
            if (a.picks.size() == 9) break;
        }
        for (Photo p : good) {
            if (a.picks.size() >= 9) break;
            if (!a.picks.contains(p)) a.picks.add(p);
        }
        a.line = a.picks.size() + " for you  \u00b7  out of " + String.format(Locale.ROOT, "%,d", a.total);
        return a;
    }
}
