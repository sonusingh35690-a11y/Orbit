package app.sonu.orbit;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

/** Small shared view builders. No web content is used for the app's own UI. */
abstract class Visuals extends Activity {
    static final int BG=0xFF091413, CARD=0xFF13231F, BORDER=0xFF263B35;
    static final int TEXT=0xFFF3FCF9, MUTED=0xFFA1B7AF, MINT=0xFF8BF3CC, ALERT=0xFFFFA595;
    static final int W=MATCH_PARENT, H=WRAP_CONTENT;

    int dp(float x) { return Math.round(x*getResources().getDisplayMetrics().density); }
    int sw() { return getResources().getConfiguration().screenWidthDp; }
    int sh() { return getResources().getConfiguration().screenHeightDp; }
    int gap() { return sw()<350?16:20; }
    int widthCap() { return Math.min(dp(540), getResources().getDisplayMetrics().widthPixels); }

    LinearLayout line(boolean vertical) {
        LinearLayout v=new LinearLayout(this);
        v.setOrientation(vertical? LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);
        v.setGravity(vertical?Gravity.START:Gravity.CENTER_VERTICAL);
        return v;
    }
    LinearLayout.LayoutParams lp(int w,int h) { return new LinearLayout.LayoutParams(w,h); }
    LinearLayout.LayoutParams weight(int w,int h) { return new LinearLayout.LayoutParams(w,h,1); }
    void space(LinearLayout v, int d) { v.addView(new Space(this), lp(dp(d),dp(d))); }
    void spring(LinearLayout v) { v.addView(new Space(this),weight(0,0)); }
    FrameLayout.LayoutParams frame(int w,int h,int gravity) {
        return new FrameLayout.LayoutParams(w,h,gravity);
    }

    TextView label(CharSequence s,float sp,int color,boolean strong) {
        TextView t=new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP,sp);
        t.setTypeface(Typeface.create(strong?"sans-serif-medium":"sans-serif",Typeface.NORMAL));
        t.setIncludeFontPadding(false);
        t.setGravity(Gravity.CENTER_VERTICAL);
        if(strong) t.setLetterSpacing(-.02f);
        return t;
    }
    TextView single(String s,float sp,int color,boolean strong) {
        TextView t=label(s,sp,color,strong);
        t.setMaxLines(1);
        t.setEllipsize(TextUtils.TruncateAt.END);
        return t;
    }
    GradientDrawable shape(int color,int border,int radius) {
        GradientDrawable b=new GradientDrawable();
        b.setColor(color);
        b.setCornerRadius(dp(radius));
        if (border!=0) b.setStroke(Math.max(1,dp(.8f)),border);
        return b;
    }
    void touch(View v,Drawable face,int radius,Runnable action) {
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x338BF3CC),face,
            shape(Color.WHITE,0,radius)));
        v.setOnClickListener(q->action.run());
        v.setFocusable(true);
    }
    ImageView icon(int id,int color) {
        ImageView v=new ImageView(this);
        v.setImageResource(id);
        v.setScaleType(ImageView.ScaleType.FIT_CENTER);
        if(color!=0) v.setColorFilter(color);
        return v;
    }
    ImageView tool(String name,int id,boolean circle,Runnable action) {
        ImageView v=icon(id,TEXT);
        int pad=dp(circle?12:11);
        v.setPadding(pad,pad,pad,pad);
        v.setContentDescription(name);
        touch(v,circle?shape(CARD,BORDER,40):null,40,action);
        return v;
    }
    FrameLayout brand(Site s,int size) {
        FrameLayout box=new FrameLayout(this);
        int draw, color=Color.WHITE, inset=0;
        int radius=Math.round(size*.30f);
        Drawable bg=null;
        switch (s) {
            case INSTAGRAM:
                draw=R.drawable.brand_instagram;
                GradientDrawable ig=new GradientDrawable(GradientDrawable.Orientation.BL_TR,
                    new int[]{0xffffc553,0xfffe4747,0xffd82291,0xff7832e6});
                ig.setCornerRadius(dp(radius));
                bg=ig;
                inset=16;
                break;
            case YOUTUBE:
                draw=R.drawable.brand_youtube;
                color=0xFFFF1538;
                View white=new View(this);
                white.setBackgroundColor(Color.WHITE);
                box.addView(white,frame(dp(size*.50f),dp(size*.50f),Gravity.CENTER));
                break;
            case FACEBOOK:
                draw=R.drawable.brand_facebook;
                color=0xFF1877FF;
                bg=shape(Color.WHITE,0,size);
                break;
            case X:
                draw=R.drawable.brand_x;
                inset=20;
                bg=shape(0xff050606,0xff39443f,radius);
                break;
            case WHATSAPP:
                draw=R.drawable.brand_whatsapp;
                inset=12;
                bg=shape(0xFF18C864,0,radius);
                break;
            default:
                draw=R.drawable.brand_snapchat;
                inset=11;
                color=0xFF111111;
                bg=shape(0xFFFFFC00,0,radius);
                break;
        }
        box.setBackground(bg);
        ImageView iv=icon(draw,color);
        int iconSize=dp(size*(100-inset*2)/100f);
        box.addView(iv,frame(iconSize,iconSize,Gravity.CENTER));
        box.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        return box;
    }
    void toast(String message) {
        Toast.makeText(this,message,Toast.LENGTH_SHORT).show();
    }

    /** Scrollable even in landscape and at large font scales. */
    final class Sheet {
        final Dialog dialog=new Dialog(Visuals.this,R.style.Sheet);
        final LinearLayout body=line(true);
        Sheet(String heading,String text) {
            ScrollView scroll=new ScrollView(Visuals.this);
            scroll.setVerticalScrollBarEnabled(false);
            scroll.setFillViewport(false);
            body.setPadding(dp(18),dp(12),dp(18),dp(18));
            scroll.setBackground(shape(0xFF132420,BORDER,26));
            scroll.addView(body,new FrameLayout.LayoutParams(W,H));
            dialog.setContentView(scroll);
            dialog.setCanceledOnTouchOutside(true);
            LinearLayout top=line(false);
            top.addView(label(heading,21,TEXT,true),weight(0,H));
            top.addView(tool("Close",R.drawable.ic_close,false,dialog::dismiss),lp(dp(44),dp(44)));
            body.addView(top,lp(W,H));
            if(text!=null) {
                TextView note=label(text,14,MUTED,false);
                note.setLineSpacing(dp(3),1);
                note.setPadding(0,dp(3),dp(4),dp(14));
                body.addView(note,lp(W,H));
            }
        }
        Sheet action(int id,String name,Runnable run) { return action(id,name,TEXT,run); }
        Sheet action(int id,String name,int color,Runnable run) {
            LinearLayout row=line(false);
            row.setMinimumHeight(dp(52));
            row.setPadding(dp(10),dp(11),dp(10),dp(11));
            row.addView(icon(id,color==TEXT?MINT:color),lp(dp(21),dp(21)));
            space(row,14);
            row.addView(label(name,15,color,true),weight(0,H));
            touch(row,null,15,()->{dialog.dismiss(); run.run();});
            body.addView(row,lp(W,H));
            return this;
        }
        void show() {
            if(isFinishing() || isDestroyed()) return;
            dialog.show();
            Window w=dialog.getWindow();
            if (w!=null) {
                w.setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
                WindowManager.LayoutParams attrs=w.getAttributes();
                attrs.y=dp(12);
                attrs.width=Math.min(widthCap(),dp(sw()-20));
                attrs.height=H;
                w.setAttributes(attrs);
                w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            }
        }
    }
}
