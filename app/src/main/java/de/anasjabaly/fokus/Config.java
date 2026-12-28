package de.anasjabaly.fokus;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Alle Einstellungen der App. Wird aus den SharedPreferences geladen. */
public final class Config {

    public static final String PREFS = "fokus";

    public static final String K_ENABLED = "enabled";
    public static final String K_BLOCK_SHORTS = "blockShorts";
    public static final String K_BLOCK_YT_MUSIC = "blockYtMusic";
    public static final String K_FILTER_SEARCH = "filterSearch";
    public static final String K_STRICT = "strictMode";
    public static final String K_WAIT_SECONDS = "waitSeconds";
    public static final String K_BYPASS_MINUTES = "bypassMinutes";
    public static final String K_LOCK_SETTINGS = "lockSettings";
    public static final String K_LOCK_SECONDS = "lockSeconds";
    public static final String K_KEYWORDS = "keywords";
    public static final String K_SITES = "blockedSites";
    public static final String K_APPS = "blockedApps";
    public static final String K_ALLOW = "allowKeywords";
    public static final String K_ADULT = "adultKeywords";
    public static final String K_FILTER_ADULT = "filterAdult";
    public static final String K_FILTER_FEED = "filterFeed";
    public static final String K_SCHEMA = "schema";
    private static final int SCHEMA = 3;

    /** Gleiche Startliste wie in der Browser-Erweiterung. */
    public static final List<String> DEFAULT_KEYWORDS = Arrays.asList(
            "musik", "lied", "songtext", "konzert", "musikvideo",
            "music", "song", "lyrics", "lyric", "official video",
            "official audio", "music video", "=mv", "album", "=single",
            "remix", "=cover", "karaoke", "playlist musik",
            "=rap", "rapper", "hip hop", "hiphop", "pop hits", "=techno", "=edm",
            "deutschrap", "=charts", "lofi", "lo-fi", "beats to", "mix -", "mix –", "nasheed",
            "اغاني", "أغاني", "اغنية", "أغنية", "موسيقى",
            "spotify", "soundcloud", "deezer", "apple music", "amazon music");

    /** Erlaubte Themen gehen vor blockierten Begriffen ("study music" bleibt frei), nie vor anzüglichen. */
    public static final List<String> DEFAULT_ALLOW = Arrays.asList(
            "quran", "koran", "surah", "sura", "tafsir", "hadith", "islam",
            "=dua", "gebet", "ramadan", "seerah", "arabisch",
            "study", "lernen", "=uni", "universität", "hochschule", "vorlesung",
            "klausur", "prüfung", "tutorial", "kurs", "erklärt", "mathe", "physik",
            "informatik", "programmieren", "coding", "java", "python", "javascript",
            "linux", "security", "netzwerk", "doku", "dokumentation",
            "focus", "produktiv", "pomodoro");

    /** Erkennung nur über Titel, Kanal und Suchbegriff; Vorschaubilder sieht die App nicht. */
    public static final List<String> DEFAULT_ADULT = Arrays.asList(
            "sexy", "bikini", "twerk", "onlyfans", "only fans", "=nsfw", "18+",
            "lingerie", "dessous", "unterwäsche", "nackt", "=nude", "=naked",
            "thirst trap", "hot girl", "e-girl", "=egirl", "erotik", "erotic",
            "=porn", "porno", "striptease", "stripper", "bauchtanz", "belly dance",
            "freizügig", "kissing prank", "girlfriend prank");

    /** Musik-Webseiten, die von Anfang an gesperrt sind. */
    public static final List<String> DEFAULT_SITES = Arrays.asList(
            "open.spotify.com", "soundcloud.com", "deezer.com", "music.apple.com",
            "music.amazon.de", "music.amazon.com", "tidal.com");

    /** In 0.3 neu dazugekommene Standardbegriffe; werden einmalig an gespeicherte Listen angehängt. */
    private static final List<String> NEW_IN_3 = Arrays.asList(
            "spotify", "soundcloud", "deezer", "apple music", "amazon music");

    public boolean enabled;
    public boolean blockShorts;
    public boolean blockYtMusic;
    public boolean filterSearch;
    public boolean strictMode;
    public int waitSeconds;
    public int bypassMinutes;
    public boolean lockSettings;
    public int lockSeconds;
    public List<String> keywords;
    public List<String> blockedSites;
    public Set<String> blockedApps;
    public List<Matcher.Rule> blockRules;
    public List<String> allowKeywords;
    public List<String> adultKeywords;
    public boolean filterAdult;
    public boolean filterFeed;
    public List<Matcher.Rule> allowRules;
    public List<Matcher.Rule> adultRules;

    private Config() { }

    public static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static Config load(Context ctx) {
        SharedPreferences p = prefs(ctx);
        migrate(p);
        Config c = new Config();
        c.enabled = p.getBoolean(K_ENABLED, true);
        c.blockShorts = p.getBoolean(K_BLOCK_SHORTS, true);
        c.blockYtMusic = p.getBoolean(K_BLOCK_YT_MUSIC, true);
        c.filterSearch = p.getBoolean(K_FILTER_SEARCH, true);
        c.strictMode = p.getBoolean(K_STRICT, true);
        c.waitSeconds = clamp(p.getInt(K_WAIT_SECONDS, 15), 5, 600);
        c.bypassMinutes = clamp(p.getInt(K_BYPASS_MINUTES, 5), 1, 120);
        c.lockSettings = p.getBoolean(K_LOCK_SETTINGS, false);
        c.lockSeconds = clamp(p.getInt(K_LOCK_SECONDS, 60), 5, 600);
        c.keywords = p.contains(K_KEYWORDS) ? lines(p.getString(K_KEYWORDS, "")) : new ArrayList<>(DEFAULT_KEYWORDS);
        c.blockedSites = lines(p.getString(K_SITES, ""));
        c.blockedApps = new HashSet<>(lines(p.getString(K_APPS, "")));
        c.blockRules = Matcher.compile(c.keywords);
        c.allowKeywords = p.contains(K_ALLOW) ? lines(p.getString(K_ALLOW, "")) : new ArrayList<>(DEFAULT_ALLOW);
        c.adultKeywords = p.contains(K_ADULT) ? lines(p.getString(K_ADULT, "")) : new ArrayList<>(DEFAULT_ADULT);
        c.filterAdult = p.getBoolean(K_FILTER_ADULT, true);
        c.filterFeed = p.getBoolean(K_FILTER_FEED, true);
        c.allowRules = Matcher.compile(c.allowKeywords);
        c.adultRules = c.filterAdult ? Matcher.compile(c.adultKeywords) : new ArrayList<>();
        return c;
    }

    /** Passt gespeicherte Einstellungen einmalig an eine neue Version an, ohne Eigenes zu löschen. */
    private static synchronized void migrate(SharedPreferences p) {
        if (p.getInt(K_SCHEMA, 0) >= SCHEMA) return;
        SharedPreferences.Editor e = p.edit();
        if (p.contains(K_KEYWORDS)) {
            List<String> kw = lines(p.getString(K_KEYWORDS, ""));
            addMissing(kw, NEW_IN_3);
            e.putString(K_KEYWORDS, join(kw));
        }
        List<String> sites = lines(p.getString(K_SITES, ""));
        addMissing(sites, DEFAULT_SITES);
        e.putString(K_SITES, join(sites));
        e.putInt(K_SCHEMA, SCHEMA);
        e.commit();
    }

    private static void addMissing(List<String> list, List<String> add) {
        for (String a : add) {
            boolean has = false;
            for (String x : list) if (x.equalsIgnoreCase(a)) { has = true; break; }
            if (!has) list.add(a);
        }
    }

    public static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    /** Zerlegt Text in Zeilen: ohne Leerzeilen, ohne Dopplungen (Groß/klein egal). */
    public static List<String> lines(String text) {
        List<String> out = new ArrayList<>();
        if (text == null) return out;
        Set<String> seen = new LinkedHashSet<>();
        for (String line : text.split("\n")) {
            String s = line.trim();
            if (s.isEmpty()) continue;
            if (seen.add(s.toLowerCase(Locale.ROOT))) out.add(s);
        }
        return out;
    }

    public static String join(Collection<String> list) {
        StringBuilder sb = new StringBuilder();
        for (String s : list) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(s);
        }
        return sb.toString();
    }
}
