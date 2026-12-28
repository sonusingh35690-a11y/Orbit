package app.sonu.orbit;

import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.text.*;
import android.text.style.ForegroundColorSpan;
import android.view.*;
import android.widget.*;
import java.util.*;

import static app.sonu.orbit.Visuals.*;

final class Home {
    private final MainActivity a;
    private final SharedPreferences prefs;
    private final int pad, cardSize, heroSize;
    private static final int[] SHORTCUT_ICONS={
            R.drawable.ic_reels,R.drawable.ic_shorts,R.drawable.ic_inbox
    };

    Home(MainActivity activity) {
        a=activity;
        prefs=a.getSharedPreferences("home",0);
        pad=a.gap();
        int extra=Math.max(0,Math.min(118,a.sh()-680));
        heroSize=122+extra/4;
        cardSize=108+extra/5;
    }

    View build() {
        ScrollView scroll=new ScrollView(a);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        LinearLayout all=a.line(true);
        all.setPadding(a.dp(pad),a.dp(6),a.dp(pad),a.dp(24));
        FrameLayout holder=new FrameLayout(a);
        holder.addView(all,a.frame(Math.min(a.widthCap(),a.dp(a.sw())),H,Gravity.CENTER_HORIZONTAL));
        scroll.addView(holder,new FrameLayout.LayoutParams(W,H));
        LinearLayout app=a.line(false);
        ImageView mark=a.icon(R.drawable.app_mark,0);
        mark.setScaleType(ImageView.ScaleType.MATRIX);
        Matrix scale=new Matrix();
        scale.setScale(a.dp(58)/(float)mark.getDrawable().getIntrinsicWidth(),
                       a.dp(58)/(float)mark.getDrawable().getIntrinsicHeight());
        scale.postTranslate(-a.dp(11),-a.dp(11));
        mark.setImageMatrix(scale);
        app.addView(mark,a.lp(a.dp(36),a.dp(36)));
        a.space(app,6);
        TextView brand=a.label("Orbit",23,TEXT,true);
        brand.setTypeface(Typeface.DEFAULT_BOLD);
        brand.setLetterSpacing(-.035f);
        app.addView(brand,a.lp(H,H));
        a.spring(app);
        app.addView(a.tool("Settings",R.drawable.ic_settings,true,this::settings),a.lp(a.dp(44),a.dp(44)));
        all.addView(app,a.lp(W,a.dp(54)));

        FrameLayout hero=new FrameLayout(a);
        hero.addView(new Sky(a),a.frame(W,W,Gravity.CENTER));
        LinearLayout greeting=a.line(true);
        String name=prefs.getString("name","Sonu");
        String title=name.isEmpty()?"Welcome.":"Hey, "+name+".";
        SpannableString hello=new SpannableString(title);
        hello.setSpan(new ForegroundColorSpan(MINT),title.length()-1,title.length(),0);
        TextView main=a.label(hello,34,TEXT,true);
        main.setAutoSizeTextTypeUniformWithConfiguration(16,34,1,android.util.TypedValue.COMPLEX_UNIT_SP);
        main.setMaxLines(1);
        main.setTypeface(Typeface.DEFAULT_BOLD);
        main.setLetterSpacing(-.046f);
        main.setEllipsize(TextUtils.TruncateAt.END);
        greeting.addView(main,a.lp(W,a.dp(48)));
        a.space(greeting,2);
        greeting.addView(a.label("Your social space",14,MUTED,false),a.lp(W,H));
        FrameLayout.LayoutParams left=a.frame(W,H,Gravity.CENTER_VERTICAL|Gravity.START);
        left.rightMargin=a.dp(Math.min((int)(a.sw()*.37),148));
        hero.addView(greeting,left);
        all.addView(hero,a.lp(W,a.dp(heroSize)));
        a.space(all,10);

        LinearLayout quick=a.line(false);
        for(Site.Shortcut link:Site.Shortcut.values()) {
            if(link.ordinal()!=0) a.space(quick,8);
            LinearLayout item=a.line(false);
            item.setGravity(Gravity.CENTER);
            item.setPadding(a.dp(3),a.dp(8),a.dp(3),a.dp(8));
            item.setMinimumHeight(a.dp(46));
            item.addView(a.icon(SHORTCUT_ICONS[link.ordinal()],MINT),a.lp(a.dp(18),a.dp(18)));
            a.space(item,6);
            item.addView(a.single(link.label,13,TEXT,true),a.lp(H,H));
            a.touch(item,a.shape(0xFF132A24,0xFF294A40,26),26,()->a.openPreferred(link.site,link.url));
            item.setContentDescription(link.site.title+" "+link.label);
            quick.addView(item,a.weight(0,H));
        }
        all.addView(quick,a.lp(W,H));
        a.space(all,10);
        LinearLayout caption=a.line(false);
        caption.addView(a.label("My apps",19,TEXT,true),a.lp(H,H));
        a.spring(caption);
        LinearLayout sort=a.line(false);
        sort.setPadding(a.dp(9),a.dp(10),a.dp(4),a.dp(10));
        sort.addView(a.icon(R.drawable.ic_sort,MINT),a.lp(a.dp(16),a.dp(16)));
        a.space(sort,5);
        sort.addView(a.label("Sort",14,MINT,true),a.lp(H,H));
        a.touch(sort,null,14,this::chooseSort);
        caption.addView(sort,a.lp(H,a.dp(48)));
        all.addView(caption,a.lp(W,a.dp(56)));

        Site[] sites=Site.values();
        int mode=prefs.getInt("order",0);
        if(mode==1) Arrays.sort(sites,(l,r)->l.title.compareToIgnoreCase(r.title));
        if(mode==2) Arrays.sort(sites,(l,r)->Long.compare(prefs.getLong("last_"+r.name(),0),
                                                        prefs.getLong("last_"+l.name(),0)));
        for(int i=0;i<sites.length;i+=2) {
            LinearLayout row=a.line(false);
            row.addView(tile(sites[i]),a.weight(0,W));
            a.space(row,12);
            row.addView(tile(sites[i+1]),a.weight(0,W));
            all.addView(row,a.lp(W,a.dp(cardSize+Math.max(0,(a.getResources().getConfiguration().fontScale-1)*48))));
            if(i!=4) a.space(all,12);
        }
        return scroll;
    }

    private View tile(Site site) {
        LinearLayout tile=a.line(true);
        int h=a.dp(cardSize<116?13:16);
        tile.setPadding(a.dp(16),h,a.dp(14),h);
        LinearLayout icons=a.line(false);
        int size=cardSize<116?36:40;
        icons.addView(a.brand(site,size),a.lp(a.dp(size),a.dp(size)));
        a.spring(icons);
        LinearLayout.LayoutParams arrow=a.lp(a.dp(19),a.dp(19));
        arrow.gravity=Gravity.TOP;
        icons.addView(a.icon(site.desktopWeb?R.drawable.ic_external:R.drawable.ic_forward,0xFF98B5AB),arrow);
        tile.addView(icons,a.lp(W,H));
        a.spring(tile);
        tile.addView(a.single(site.title,17,TEXT,true),a.lp(W,H));
        a.space(tile,3);
        String mode=site.desktopWeb?"App or web":(a.useBrowser()?"Browser tab":"In Orbit");
        tile.addView(a.single(mode,12,MUTED,false),a.lp(W,H));
        GradientDrawable bg=a.shape(CARD,BORDER,22);
        bg.setOrientation(GradientDrawable.Orientation.TL_BR);
        bg.setColors(new int[]{0xFF192E28,0xFF10201D});
        a.touch(tile,bg,22,()->a.openSite(site));
        tile.setOnLongClickListener(v->{a.options(site);return true;});
        tile.setContentDescription(site.title+", "+mode+". Hold for options.");
        return tile;
    }

    private void chooseSort() {
        Visuals.Sheet s=a.new Sheet("Sort apps",null);
        String[] items={"Default order","Name (A–Z)","Recently opened"};
        for(int i=0;i<items.length;i++) {
            int position=i;
            boolean current=prefs.getInt("order",0)==i;
            s.action(current?R.drawable.ic_check:R.drawable.ic_sort,items[i],current?MINT:TEXT,()->{
                prefs.edit().putInt("order",position).apply();
                a.home();
            });
        }
        s.show();
    }

    private void settings() {
        Visuals.Sheet s=a.new Sheet("Settings","Orbit 1.0  ·  Hold any app for more ways to open it.");
        s.action(R.drawable.ic_user,"Edit display name",this::editName);
        s.action(R.drawable.ic_browser,"Open links in: "+(a.useBrowser()?"Browser":"Orbit"),this::openMode);
        s.action(R.drawable.ic_sort,"Sort apps",this::chooseSort);
        s.action(R.drawable.ic_shield,"Privacy & sign-in",this::privacy);
        s.action(R.drawable.ic_clear,"Clear browsing data",ALERT,a::confirmClear);
        s.show();
    }

    private void openMode() {
        Visuals.Sheet s=a.new Sheet("Open links",
                "Choose how the four mobile sites and shortcuts open. Use browser tabs for Google sign-in or if a site blocks Orbit. WhatsApp and Snapchat always offer a choice.");
        s.action(a.useBrowser()?R.drawable.ic_home:R.drawable.ic_check,"In Orbit",()->setMode(false));
        s.action(a.useBrowser()?R.drawable.ic_check:R.drawable.ic_browser,"Browser tabs",()->setMode(true));
        s.show();
    }

    private void setMode(boolean browser) {
        prefs.edit().putBoolean("browser",browser).apply();
        a.home();
    }

    private void editName() {
        Visuals.Sheet s=a.new Sheet("Display name","This only changes your greeting on this phone.");
        EditText input=new EditText(a);
        input.setSingleLine();
        input.setHint("Name");
        input.setTextColor(TEXT);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(14)});
        input.setText(prefs.getString("name","Sonu"));
        input.selectAll();
        input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        s.body.addView(input,a.lp(W,H));
        s.action(R.drawable.ic_check,"Save",MINT,()->{
            prefs.edit().putString("name",input.getText().toString().trim()).apply();
            a.home();
        });
        s.show();
    }

    private void privacy() {
        a.new Sheet("Privacy & sign-in",
            "Orbit opens each service’s own website. Sign in there. The sites may keep cookies and web storage on this phone. Orbit has no account server or analytics.\n\n"+
            "If a login is blocked, use Open in browser or the official app. Your browser has its own session. Google sign-in needs an external browser or app.\n\n"+
            "WhatsApp Web and Snapchat for Web are built for computers. For chat, calls, camera and notifications, use the official apps.\n\n"+
            "Orbit keeps your display name, sort order and recent app order locally. Clear browsing data resets sessions here, without signing you out of other apps.").show();
    }
}
