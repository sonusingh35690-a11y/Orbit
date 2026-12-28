package app.sonu.orbit;

import android.content.*;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.graphics.Color;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import java.util.*;

public final class MainActivity extends Visuals {
    private static final int CHOOSE_MEDIA=203;
    private static final int MAX_TABS=3;
    private final LinkedHashMap<Site,SocialTab> tabs=new LinkedHashMap<>(6,.75f,true);
    private FrameLayout root;
    private SocialTab current;
    private ValueCallback<Uri[]> fileReply;
    private SocialTab requester;
    private String uploadHost;
    private View full;
    private WebChromeClient.CustomViewCallback videoReply;
    private boolean clearing;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        root=new FrameLayout(this);
        root.setBackgroundColor(BG);
        if(Build.VERSION.SDK_INT>=30) {
            getWindow().setDecorFitsSystemWindows(false);
            root.setOnApplyWindowInsetsListener((v,insets)->{
                android.graphics.Insets edges=insets.getInsets(WindowInsets.Type.systemBars()|
                        WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
                v.setPadding(edges.left,edges.top,edges.right,edges.bottom);
                return WindowInsets.CONSUMED;
            });
        }
        setContentView(root);
        home();
    }

    private void display(View v) {
        root.removeAllViews();
        root.addView(v,new FrameLayout.LayoutParams(W,W));
    }

    void home() {
        exitVideo();
        if(current!=null) current.pause();
        current=null;
        display(new Home(this).build());
    }

    @Override public void onConfigurationChanged(Configuration cfg) {
        super.onConfigurationChanged(cfg);
        if(current==null) home();
    }

    void openSite(Site site) {
        if(site.desktopWeb) options(site);
        else openPreferred(site,null);
    }

    boolean useBrowser() {
        return getSharedPreferences("home",0).getBoolean("browser",false);
    }

    void openPreferred(Site site,String url) {
        if(!useBrowser()) { openWeb(site,url); return; }
        remember(site);
        browser(url==null?site.url:url);
    }

    private void remember(Site site) {
        getSharedPreferences("home",0).edit().putLong("last_"+site.name(),System.currentTimeMillis()).apply();
    }

    void openWeb(Site site,String url) {
        if(clearing) { toast("Please wait while Orbit clears site data."); return; }
        if(url!=null && !site.accepts(url)) return;
        if(WebView.getCurrentWebViewPackage()==null) {
            new Sheet("WebView unavailable","Enable or update Android System WebView, or use your browser.")
                    .action(R.drawable.ic_browser,"Open in browser",()->browser(url==null?site.url:url)).show();
            return;
        }
        exitVideo();
        SocialTab next=tabs.get(site);
        boolean fresh=next==null;
        if(fresh) {
            if(tabs.size()>=MAX_TABS) {
                Site oldest=tabs.keySet().iterator().next();
                tabs.remove(oldest).destroy();
            }
            try {
                next=new SocialTab(this,site);
            } catch (RuntimeException badProvider) {
                new Sheet("WebView could not start","Update Android System WebView or open the site in your browser.")
                        .action(R.drawable.ic_browser,"Open in browser",()->browser(site.url)).show();
                return;
            }
            tabs.put(site,next);
        }
        if(current!=null && next!=current) current.pause();
        current=next;
        display(next.page);
        next.resume();
        remember(site);
        if(url!=null || fresh) next.go(url==null?site.url:url);
    }

    boolean active(SocialTab tab) { return tab==current && !isFinishing() && !isDestroyed(); }

    void tabEnded(SocialTab tab) {
        if (!tabs.containsValue(tab)) return;
        boolean visible=current==tab;
        if(visible) {
            exitVideo();
            current=null;
            home();
        }
        tabs.remove(tab.site);
        tab.destroy();
        if(visible) new Sheet("Tab closed","The Android web process stopped. Your other apps are still available.")
                .action(R.drawable.ic_reload,"Reopen "+tab.site.title,()->openWeb(tab.site,null)).show();
    }

    private Intent nativeIntent(Site site) {
        Intent i=getPackageManager().getLaunchIntentForPackage(site.appId);
        if(i==null && site==Site.WHATSAPP)
            i=getPackageManager().getLaunchIntentForPackage("com.whatsapp.w4b");
        return i;
    }

    void options(Site site) {
        Intent app=nativeIntent(site);
        String lead;
        if(site.desktopWeb) {
            lead="The web version is built for computers and may not work on this phone. Use the official app for chats, calls and camera.";
        } else if(site==Site.YOUTUBE) {
            lead="Watch in Orbit. For Google sign-in, use your browser or the YouTube app.";
        } else lead="Use the official website in Orbit or switch to your browser for sign-in.";
        Sheet s=new Sheet(site.title,lead);
        if(app!=null && site.desktopWeb) s.action(R.drawable.ic_device,"Open official app",MINT,()->launchApp(site,app));
        s.action(R.drawable.ic_browser,site.desktopWeb?"Try web in Orbit":"Open in Orbit",()->openWeb(site,null));
        s.action(R.drawable.ic_external,"Open in browser",()->{remember(site);browser(site.url);});
        if(app!=null && !site.desktopWeb) s.action(R.drawable.ic_device,"Open official app",()->launchApp(site,app));
        if(app==null) s.action(R.drawable.ic_device,"Get official app",()->store(site));
        s.show();
    }

    private void store(Site site) {
        Intent i=new Intent(Intent.ACTION_VIEW,Uri.parse("market://details?id="+site.appId))
                .setPackage("com.android.vending");
        if(!startExternal(i)) browser("https://play.google.com/store/apps/details?id="+site.appId);
    }
    private void launchApp(Site site,Intent intent) {
        if(startExternal(intent)) remember(site);
        else toast(site.title+" is unavailable.");
    }

    private boolean startExternal(Intent intent) {
        try { startActivity(intent); return true; }
        catch(ActivityNotFoundException|SecurityException unavailable) { return false; }
    }

    /** Resolve a general HTTPS browser first so a linked native app does not intercept sign-in. */
    void browser(String url) {
        if(Site.httpsHost(url)==null) return;
        Intent view=new Intent(Intent.ACTION_VIEW,Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE);
        // Public low-level Custom Tabs API. An ordinary browser can also handle the intent.
        Bundle extra=new Bundle();
        extra.putBinder("android.support.customtabs.extra.SESSION",null);
        extra.putInt("android.support.customtabs.extra.TOOLBAR_COLOR",BG);
        extra.putInt("android.support.customtabs.extra.TITLE_VISIBILITY",1);
        view.putExtras(extra);
        Intent probe=new Intent(Intent.ACTION_VIEW,Uri.parse("https://orbit-browser.invalid/")).addCategory(Intent.CATEGORY_BROWSABLE);
        PackageManager pm=getPackageManager();
        ResolveInfo def=pm.resolveActivity(probe,PackageManager.MATCH_DEFAULT_ONLY);
        List<ResolveInfo> browsers=pm.queryIntentActivities(probe,PackageManager.MATCH_DEFAULT_ONLY);
        for(ResolveInfo b:browsers) {
            String pkg=b.activityInfo.packageName;
            if(browsers.size()==1 || (def!=null && def.activityInfo!=null && pkg.equals(def.activityInfo.packageName))) {
                if(startExternal(new Intent(view).setPackage(pkg))) return;
            }
        }
        if(!startExternal(view)) toast("No browser available. Install or enable a browser.");
    }

    void offsite(SocialTab tab,String url) {
        if(!active(tab)) return;
        String host=Site.httpsHost(url);
        if(host==null) { options(tab.site); return; }
        boolean isLogin=host.equals("accounts.google.com") || host.equals("accountscenter.instagram.com");
        String msg=isLogin?"Sign in directly in your browser. Its session is separate from Orbit.":
            "This link leads to "+host+". Open it outside Orbit?";
        new Sheet(isLogin?"Continue sign-in":"Leave "+tab.site.title+"?",msg)
                .action(R.drawable.ic_external,"Open in browser",()->browser(isLogin?tab.site.url:url))
                .action(R.drawable.ic_back,"Stay here",()->{}).show();
    }

    void webMenu(SocialTab tab) {
        Sheet s=new Sheet(tab.site.title,tab.site==Site.YOUTUBE?
                "Use Open in browser for Google sign-in. Browser sessions are separate.":null);
        s.action(R.drawable.ic_reload,"Reload page",tab::retry);
        s.action(R.drawable.ic_home,"Open "+tab.site.title+" home",()->tab.go(tab.site.url));
        s.action(R.drawable.ic_external,"Open in browser",()->browser(tab.browserUrl()));
        Intent app=nativeIntent(tab.site);
        if(app!=null) s.action(R.drawable.ic_device,"Open official app",()->launchApp(tab.site,app));
        s.action(R.drawable.ic_close,"Close tab",()->{
            home();
            tabs.remove(tab.site);
            tab.destroy();
        });
        s.show();
    }

    void chooseFiles(SocialTab tab,ValueCallback<Uri[]> reply,boolean multiple) {
        if(!active(tab) || fileReply!=null || !tab.site.accepts(tab.web.getUrl())) {
            reply.onReceiveValue(null); return;
        }
        Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("*/*").putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"image/*","video/*"})
                .putExtra(Intent.EXTRA_ALLOW_MULTIPLE,multiple);
        fileReply=reply;
        requester=tab;
        uploadHost=Site.httpsHost(tab.web.getUrl());
        try { startActivityForResult(pick,CHOOSE_MEDIA); }
        catch (ActivityNotFoundException|SecurityException noPicker) {
            finishPicker(null);
            toast("No media picker available.");
        }
    }

    private void finishPicker(Uri[] chosen) {
        ValueCallback<Uri[]> reply=fileReply;
        fileReply=null;
        requester=null;
        uploadHost=null;
        if(reply!=null) reply.onReceiveValue(chosen);
    }

    private boolean allowedMedia(Uri uri) {
        if(uri==null || !"content".equals(uri.getScheme())) return false;
        try {
            String type=getContentResolver().getType(uri);
            return type!=null && (type.startsWith("image/")||type.startsWith("video/"));
        } catch(RuntimeException invalid) { return false; }
    }

    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if(request!=CHOOSE_MEDIA || fileReply==null) return;
        ArrayList<Uri> media=new ArrayList<>();
        if(result==RESULT_OK && data!=null && current!=null && current==requester &&
                uploadHost.equals(Site.httpsHost(current.web.getUrl()))) {
            ClipData clip=data.getClipData();
            if(clip!=null) {
                for(int i=0;i<clip.getItemCount();i++) {
                    Uri uri=clip.getItemAt(i).getUri();
                    if(allowedMedia(uri)) media.add(uri);
                }
            } else if(allowedMedia(data.getData())) media.add(data.getData());
        }
        finishPicker(media.isEmpty()?null:media.toArray(new Uri[0]));
    }

    void enterVideo(SocialTab tab,View view,WebChromeClient.CustomViewCallback reply) {
        if(!active(tab) || full!=null) { reply.onCustomViewHidden(); return; }
        full=view;
        videoReply=reply;
        view.setBackgroundColor(Color.BLACK);
        root.addView(view,new FrameLayout.LayoutParams(W,W));
    }
    void exitVideo() {
        if(full==null) return;
        root.removeView(full);
        full=null;
        WebChromeClient.CustomViewCallback reply=videoReply;
        videoReply=null;
        if(reply!=null) reply.onCustomViewHidden();
    }

    void confirmClear() {
        new Sheet("Clear browsing data?",
                "Close all Orbit tabs and remove site cookies, cached pages, web storage and recent order. You may need to sign in again. Your other apps and browser are unaffected.")
                .action(R.drawable.ic_clear,"Clear data",ALERT,this::clearSites)
                .action(R.drawable.ic_back,"Cancel",()->{}).show();
    }
    private void clearSites() {
        if(clearing) return;
        if(WebView.getCurrentWebViewPackage()==null) { toast("Enable Android System WebView first."); return; }
        clearing=true;
        finishPicker(null);
        home();
        try {
            WebView cleaner=new WebView(this);
            for(SocialTab t:tabs.values()) t.destroy();
            tabs.clear();
            cleaner.clearCache(true);
            cleaner.clearFormData();
            cleaner.clearSslPreferences();
            cleaner.destroy();
            WebStorage.getInstance().deleteAllData();
            WebViewDatabase.getInstance(this).clearHttpAuthUsernamePassword();
            SharedPreferences.Editor edit=getSharedPreferences("home",0).edit();
            for(Site site:Site.values()) edit.remove("last_"+site.name());
            edit.apply();
            CookieManager.getInstance().removeAllCookies(removed->{
                CookieManager.getInstance().flush();
                clearing=false;
                if(!isDestroyed()) { home(); toast("Orbit browsing data cleared."); }
            });
        } catch(RuntimeException e) {
            clearing=false;
            toast("Could not finish clearing. Use Android Settings to clear app storage.");
        }
    }

    @Override public void onBackPressed() {
        if(full!=null) exitVideo();
        else if(current!=null) {
            if(current.errorVisible() || !current.web.canGoBack()) home();
            else current.web.goBack();
        } else super.onBackPressed();
    }
    @Override protected void onPause() {
        if(current!=null) current.pause();
        super.onPause();
    }
    @Override protected void onResume() {
        super.onResume();
        if(current!=null) current.resume();
    }
    @Override protected void onDestroy() {
        finishPicker(null);
        exitVideo();
        current=null;
        root.removeAllViews();
        for(SocialTab t:tabs.values()) t.destroy();
        tabs.clear();
        super.onDestroy();
    }
}
