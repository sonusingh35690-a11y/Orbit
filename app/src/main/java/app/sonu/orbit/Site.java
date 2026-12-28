package app.sonu.orbit;

import java.net.URI;
import java.util.Locale;

/** Only these fixed entry points can be selected from the home screen. */
public enum Site {
    INSTAGRAM("Instagram", "www.instagram.com", "com.instagram.android", false,
            "instagram.com", "www.instagram.com", "m.instagram.com"),
    FACEBOOK("Facebook", "m.facebook.com", "com.facebook.katana", false,
            "facebook.com", "m.facebook.com", "www.facebook.com", "mbasic.facebook.com", "web.facebook.com"),
    YOUTUBE("YouTube", "m.youtube.com", "com.google.android.youtube", false,
            "youtube.com", "m.youtube.com", "www.youtube.com", "consent.youtube.com", "youtu.be"),
    X("X", "x.com", "com.twitter.android", false,
            "x.com", "www.x.com", "mobile.x.com", "twitter.com", "mobile.twitter.com", "www.twitter.com"),
    WHATSAPP("WhatsApp", "web.whatsapp.com", "com.whatsapp", true,
            "web.whatsapp.com", "whatsapp.com", "www.whatsapp.com", "api.whatsapp.com"),
    SNAPCHAT("Snapchat", "web.snapchat.com", "com.snapchat.android", true,
            "web.snapchat.com", "snapchat.com", "www.snapchat.com", "accounts.snapchat.com");

    public final String title, url, appId;
    public final boolean desktopWeb;
    private final String[] hosts;

    Site(String title, String domain, String appId, boolean desktopWeb, String... hosts) {
        this.title = title;
        this.url = "https://" + domain + "/";
        this.appId = appId;
        this.desktopWeb = desktopWeb;
        this.hosts = hosts;
    }

    /** Reject unexpected schemes, credentials, encoded hosts and unusual ports. */
    public static String httpsHost(String value) {
        if (value == null || value.indexOf('\\') != -1) return null;
        try {
            URI u = URI.create(value);
            String host = u.getHost();
            if (!"https".equalsIgnoreCase(u.getScheme()) || host == null ||
                    u.getRawUserInfo() != null || u.isOpaque() || host.endsWith(".") ||
                    (u.getPort() != -1 && u.getPort() != 443)) return null;
            String expected = host + (u.getPort() == 443 ? ":443" : "");
            return expected.equalsIgnoreCase(u.getRawAuthority()) ? host.toLowerCase(Locale.ROOT) : null;
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    public boolean accepts(String value) {
        String domain = httpsHost(value);
        for (String allowed : hosts) if (allowed.equals(domain)) return true;
        return false;
    }

    public enum Shortcut {
        REELS("Reels", INSTAGRAM, "reels/"),
        SHORTS("Shorts", YOUTUBE, "shorts/"),
        INBOX("DMs", INSTAGRAM, "direct/inbox/");
        public final String label, url;
        public final Site site;
        Shortcut(String label, Site site, String path) {
            this.label = label;
            this.site = site;
            this.url = site.url + path;
        }
    }
}
