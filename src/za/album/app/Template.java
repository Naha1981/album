package za.album.app;

public class Template {
    public final String name;
    public final int c1, c2;
    public Template(String n, int a, int b) { name = n; c1 = a; c2 = b; }

    public static final Template[] ALL = {
        new Template("Birthday",        0xFFFFBA52, 0xFFFF5C38),
        new Template("21st",            0xFFFFD066, 0xFFD63A6E),
        new Template("Matric dance",    0xFF7858EC, 0xFFF0ECFF),
        new Template("White wedding",   0xFFEEEAE0, 0xFF96B69E),
        new Template("Umembeso",        0xFFB0342C, 0xFFF0B45A),
        new Template("Lobola",          0xFFC62C2E, 0xFFFFC45C),
        new Template("Graduation",      0xFF343A8C, 0xFFF0C46E),
        new Template("Baby shower",     0xFFA8D6EE, 0xFFFFC4D0),
        new Template("Club night",      0xFF803CDC, 0xFF3CDCF0),
        new Template("Amapiano groove", 0xFFB0F654, 0xFFFF8C3C),
        new Template("Sunday lunch",    0xFFFFE2B4, 0xFFCE6E40),
        new Template("Braai",           0xFFFF8C34, 0xFF8C281E),
        new Template("Church",          0xFFF0F4FF, 0xFF4A6EBE),
        new Template("Couples",         0xFFFF96AA, 0xFF78326E),
        new Template("Memorial",        0xFFD8D0BE, 0xFF4A6054),
        new Template("Stokvel",         0xFF2CA096, 0xFFF0C860)
    };

    public static Template named(String n) {
        for (Template t : ALL) if (t.name.equalsIgnoreCase(n)) return t;
        return ALL[0];
    }
}
