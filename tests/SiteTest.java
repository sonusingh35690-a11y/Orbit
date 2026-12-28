package app.sonu.orbit;

import java.util.HashSet;
import java.util.Set;
import static app.sonu.orbit.Site.*;

public final class SiteTest {
    private static int assertions=0;

    private static void check(boolean condition,String detail) {
        assertions++;
        if(!condition) throw new AssertionError(detail);
    }
    public static void main(String[] args) {
        Set<String> packageNames=new HashSet<>();
        check(Site.values().length==6,"Six apps");
        check(Shortcut.values().length==3,"Three quick links");
        for(Site s:Site.values()) {
            check(packageNames.add(s.appId),"Unique app ID "+s);
            check(s.accepts(s.url),"Start URL for "+s);
            check(s.desktopWeb==(s==WHATSAPP || s==SNAPCHAT),"Desktop warning for "+s);
            for(Site other:Site.values()) if(s!=other)
                check(!s.accepts(other.url),"No silent tab crossover from "+s+" to "+other);
            for(String value:new String[]{null,"","about:blank","file:///photo","content://provider/image",
                    "data:text/html,test","javascript:void(0)","intent://x","http://"+Site.httpsHost(s.url),
                    s.url.replace("https://","https://user@"),"https://"+Site.httpsHost(s.url)+".invalid/",
                    "https://"+Site.httpsHost(s.url)+":9999/path","https://nosuch.invalid/?next="+s.url})
                check(!s.accepts(value),"Unexpected route "+s+": "+value);
        }
        for(Shortcut link:Shortcut.values()) check(link.site.accepts(link.url),link.label);
        check(INSTAGRAM.accepts("https://WWW.INSTAGRAM.COM:443/direct/inbox/"),"Normalized host and port");
        check(FACEBOOK.accepts("https://www.facebook.com/login?next=%2Fhome"),"Login");
        check(YOUTUBE.accepts("https://m.youtube.com/watch?v=abc"),"Watch");
        check(!YOUTUBE.accepts("https://accounts.google.com/"),"Google sign in must leave WebView");
        check(!X.accepts("https://x.com@else.invalid/"),"userinfo");
        check(!X.accepts("https://x.com\\@else.invalid/"),"backslash");
        check(!X.accepts("https://x.com./"),"dot suffix");
        check(!X.accepts("https://x%2ecom/"),"escaped host");
        check(X.accepts("https://mobile.twitter.com/"),"Legacy X");
        check(SNAPCHAT.accepts("https://accounts.snapchat.com/"),"Snapchat account URL");
        check(WHATSAPP.accepts("https://www.whatsapp.com/"),"WhatsApp fallback");
        System.out.println("PASS — "+assertions+" checks");
    }
}
