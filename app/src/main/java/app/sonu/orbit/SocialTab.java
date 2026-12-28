package app.sonu.orbit;

import android.annotation.SuppressLint;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Handler;
import android.os.Looper;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import static app.sonu.orbit.Visuals.*;

final class SocialTab {
    private final MainActivity a;
    final Site site;
    final LinearLayout page;
    final WebView web;
    private final ProgressBar progress;
    private final TextView domain;
    private final FrameLayout body;
    private View error;
    private View loading;
    private final Handler timer=new Handler(Looper.getMainLooper());
    private String last;
    private boolean destroyed;
    private boolean prompting;

    SocialTab(MainActivity owner,Site service) {
        a=owner;
        site=service;
        last=service.url;
        page=a.line(true);
        page.setBackgroundColor(BG);
        LinearLayout head=a.line(false);
        head.setPadding(a.dp(4),0,a.dp(4),0);
        head.addView(a.tool("Back to Orbit",R.drawable.ic_home,false,a::home),a.lp(a.dp(48),a.dp(48)));
        LinearLayout title=a.line(true);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.addView(a.single(site.title,16,TEXT,true),a.lp(W,H));
        a.space(title,1);
        domain=a.single(Site.httpsHost(site.url),11,MUTED,false);
        title.addView(domain,a.lp(W,H));
        head.addView(title,a.weight(0,W));
        head.addView(a.tool("Open in browser",R.drawable.ic_external,false,()->a.browser(browserUrl())),a.lp(a.dp(46),a.dp(46)));
        head.addView(a.tool("Page options",R.drawable.ic_menu,false,()->a.webMenu(this)),a.lp(a.dp(46),a.dp(46)));
        page.addView(head,a.lp(W,a.dp(56)));
        progress=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgressTintList(ColorStateList.valueOf(MINT));
        page.addView(progress,a.lp(W,a.dp(3)));
        body=new FrameLayout(a);
        web=new WebView(a);
        web.setBackgroundColor(Color.WHITE);
        body.addView(web,new FrameLayout.LayoutParams(W,W));
        page.addView(body,a.weight(W,0));
        LinearLayout dock=a.line(false);
        dock.setPadding(a.dp(3),a.dp(5),a.dp(3),a.dp(5));
        for(Site s:Site.values()) {
            FrameLayout choice=new FrameLayout(a);
            choice.addView(a.brand(s,26),a.frame(a.dp(26),a.dp(26),Gravity.CENTER));
            choice.setContentDescription(s.title+(s==site?", selected":""));
            choice.setSelected(s==site);
            a.touch(choice,s==site?a.shape(0xFF23483C,0xFF4B7765,16):null,16,()->{
                if(s==site) a.webMenu(this);
                else a.openSite(s);
            });
            choice.setOnLongClickListener(v->{a.options(s);return true;});
            dock.addView(choice,a.weight(0,a.dp(48)));
        }
        page.addView(dock,a.lp(W,H));
        configure();
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configure() {
        WebSettings st=web.getSettings();
        // Modern social sites require JS. There is no native JavaScript interface.
        st.setJavaScriptEnabled(true);
        st.setDomStorageEnabled(true);
        st.setAllowFileAccess(false);
        st.setAllowContentAccess(false);
        st.setAllowFileAccessFromFileURLs(false);
        st.setAllowUniversalAccessFromFileURLs(false);
        st.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        st.setJavaScriptCanOpenWindowsAutomatically(false);
        st.setSupportMultipleWindows(false);
        st.setGeolocationEnabled(false);
        st.setSafeBrowsingEnabled(true);
        st.setMediaPlaybackRequiresUserGesture(true);
        st.setUseWideViewPort(true);
        st.setLoadWithOverviewMode(true);
        st.setBuiltInZoomControls(true);
        st.setDisplayZoomControls(false);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
        web.setWebViewClient(new Client());
        web.setWebChromeClient(new Chrome());
        web.setDownloadListener((url,ua,cd,mime,length)->{
            if(a.active(this)) a.new Sheet("Download outside Orbit",
                "Open this page in your browser to download the file.")
                .action(R.drawable.ic_browser,"Open in browser",()->a.browser(browserUrl())).show();
        });
    }

    void go(String url) {
        if(destroyed || !site.accepts(url)) return;
        last=url;
        dismissError();
        showLoading();
        progress.setVisibility(View.VISIBLE);
        progress.setProgress(5);
        domain.setText(Site.httpsHost(url));
        web.loadUrl(url);
    }

    private void showLoading() {
        hideLoading();
        LinearLayout panel=a.line(true);
        panel.setGravity(Gravity.CENTER);
        panel.setBackgroundColor(BG);
        panel.setClickable(true);
        panel.addView(a.brand(site,48),a.lp(a.dp(48),a.dp(48)));
        a.space(panel,18);
        panel.addView(a.label("Opening "+site.title+"…",18,TEXT,true),a.lp(H,H));
        a.space(panel,8);
        panel.addView(a.label(Site.httpsHost(last),14,MUTED,false),a.lp(H,H));
        a.space(panel,18);
        TextView open=a.label("Open in browser",15,MINT,true);
        open.setGravity(Gravity.CENTER);
        a.touch(open,a.shape(CARD,BORDER,24),24,()->a.browser(browserUrl()));
        panel.addView(open,a.lp(a.dp(178),a.dp(48)));
        body.addView(panel,new FrameLayout.LayoutParams(W,W));
        loading=panel;
        timer.postDelayed(()->{
            if(!destroyed && loading==panel) {
                web.stopLoading();
                showError("Taking too long","Check your connection, try again or open the site in your browser.");
            }
        },25000);
    }
    private void hideLoading() {
        timer.removeCallbacksAndMessages(null);
        if(loading!=null) {
            body.removeView(loading);
            loading=null;
        }
    }

    String browserUrl() {
        // Share only a clean entry point, not private query parameters or authentication tokens.
        for(Site.Shortcut link:Site.Shortcut.values()) if(link.url.equals(last)) return link.url;
        return site.url;
    }

    void retry() {
        if(errorVisible()) go(last); else web.reload();
    }
    boolean errorVisible() { return error!=null; }
    private void dismissError() {
        if(error!=null) {
            body.removeView(error);
            error=null;
            web.setVisibility(View.VISIBLE);
        }
    }
    private void showError(String title,String details) {
        if(destroyed) return;
        hideLoading();
        dismissError();
        progress.setVisibility(View.INVISIBLE);
        web.setVisibility(View.INVISIBLE);
        ScrollView scroll=new ScrollView(a);
        scroll.setFillViewport(true);
        LinearLayout box=a.line(true);
        box.setGravity(Gravity.CENTER);
        box.setPadding(a.dp(24),a.dp(26),a.dp(24),a.dp(26));
        box.addView(a.brand(site,50),a.lp(a.dp(50),a.dp(50)));
        a.space(box,18);
        TextView main=a.label(title,21,TEXT,true);
        main.setGravity(Gravity.CENTER);
        box.addView(main,a.lp(W,H));
        a.space(box,10);
        TextView msg=a.label(details,14,MUTED,false);
        msg.setGravity(Gravity.CENTER);
        msg.setLineSpacing(a.dp(3),1);
        box.addView(msg,a.lp(W,H));
        a.space(box,24);
        TextView retry=a.label("Try again",16,BG,true);
        retry.setGravity(Gravity.CENTER);
        a.touch(retry,a.shape(MINT,0,24),24,this::retry);
        box.addView(retry,a.lp(a.dp(172),a.dp(48)));
        a.space(box,5);
        TextView external=a.label("Open in browser",15,MINT,true);
        external.setGravity(Gravity.CENTER);
        a.touch(external,null,24,()->a.browser(browserUrl()));
        box.addView(external,a.lp(a.dp(194),a.dp(48)));
        scroll.addView(box,new FrameLayout.LayoutParams(W,H));
        error=scroll;
        body.addView(scroll,new FrameLayout.LayoutParams(W,W));
    }

    private final class Client extends WebViewClient {
        @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
            if(!r.isForMainFrame()) return false;
            String value=r.getUrl().toString();
            if(site.accepts(value)) return false;
            if(!prompting && a.active(SocialTab.this)) {
                prompting=true;
                a.offsite(SocialTab.this,value);
                page.postDelayed(()->prompting=false,1500);
            }
            return true;
        }
        @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r) {
            if(r.isForMainFrame() && !site.accepts(r.getUrl().toString())) {
                return new WebResourceResponse("text/plain","UTF-8",403,"Outside site",
                    java.util.Collections.emptyMap(),new java.io.ByteArrayInputStream(new byte[0]));
            }
            return null;
        }
        @Override public void onPageStarted(WebView v,String url,Bitmap icon) {
            if(destroyed) return;
            if(!site.accepts(url)) {
                v.stopLoading();
                showError("Page blocked","This address is outside the selected service.");
                return;
            }
            last=url;
            domain.setText(Site.httpsHost(url));
        }
        @Override public void onPageCommitVisible(WebView v,String url) {
            if(!destroyed && site.accepts(url)) hideLoading();
        }
        @Override public void onPageFinished(WebView v,String url) {
            if(destroyed) return;
            if(site.accepts(url)) hideLoading();
            progress.setVisibility(View.INVISIBLE);
            if(site.accepts(url)) domain.setText(Site.httpsHost(url));
        }
        @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e) {
            if(r.isForMainFrame() && e.getErrorCode()!=ERROR_UNSUPPORTED_SCHEME) {
                showError("Couldn’t open "+site.title,
                    "Check your connection and try again. Some features may require the official app or an updated browser.");
            }
        }
        @Override public void onReceivedHttpError(WebView v,WebResourceRequest r,WebResourceResponse response) {
            int code=response.getStatusCode();
            if(r.isForMainFrame() && (code>=500 || code==403 || code==429)) {
                showError("Website unavailable","The website returned error "+code+". Try later or use your browser.");
            }
        }
        @Override public void onReceivedSslError(WebView v,SslErrorHandler h,SslError e) {
            h.cancel();
            if(e.getUrl()!=null && (e.getUrl().equals(last) || e.getUrl().equals(v.getUrl())))
                showError("Connection blocked","The site’s security certificate could not be verified.");
        }
        @Override public boolean onRenderProcessGone(WebView view,RenderProcessGoneDetail detail) {
            if(!destroyed) a.tabEnded(SocialTab.this);
            return true;
        }
    }

    private final class Chrome extends WebChromeClient {
        @Override public void onProgressChanged(WebView v,int value) {
            if(destroyed) return;
            progress.setProgress(value);
            progress.setVisibility(value>=100 || errorVisible()?View.INVISIBLE:View.VISIBLE);
        }
        @Override public void onPermissionRequest(PermissionRequest r) { r.deny(); }
        @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams params) {
            a.chooseFiles(SocialTab.this,cb,params.getMode()==FileChooserParams.MODE_OPEN_MULTIPLE);
            return true;
        }
        @Override public void onShowCustomView(View v,CustomViewCallback cb) { a.enterVideo(SocialTab.this,v,cb); }
        @Override public void onHideCustomView() { if(a.active(SocialTab.this)) a.exitVideo(); }
    }

    void pause() { if(!destroyed) web.onPause(); }
    void resume() { if(!destroyed) web.onResume(); }
    void destroy() {
        if(destroyed) return;
        destroyed=true;
        hideLoading();
        body.removeView(web);
        web.destroy();
    }
}
