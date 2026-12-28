package app.sonu.orbit;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.Random;

/** The home illustration is drawn locally, even on a device without a connection. */
final class Sky extends View {
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);

    Sky(Context c) {
        super(c);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    private void dot(Canvas c, float x, float y, float radius, int color) {
        ink.setStyle(Paint.Style.FILL);
        ink.setShader(null);
        ink.setColor(color);
        c.drawCircle(x, y, radius, ink);
    }

    private void sparkle(Canvas c, float x, float y, float r, int color) {
        Path p = new Path();
        p.moveTo(x,y-r);
        p.quadTo(x,y,x+r*.8f,y);
        p.quadTo(x,y,x,y+r);
        p.quadTo(x,y,x-r*.8f,y);
        p.quadTo(x,y,x,y-r);
        ink.setStyle(Paint.Style.FILL);
        ink.setColor(color);
        c.drawPath(p,ink);
    }

    @Override protected void onDraw(Canvas c) {
        float size = Math.min(getHeight()/124f, getWidth()/308f);
        c.save();
        c.translate(getWidth() - 74*size, getHeight()*.49f);
        c.scale(size, size);
        ink.setStyle(Paint.Style.FILL);
        ink.setColor(Color.WHITE);
        ink.setShader(new RadialGradient(0,0,61,
            new int[]{0x674AECB5,0x3021DEA3,0x000A4C3A},null,Shader.TileMode.CLAMP));
        c.drawCircle(2,1,91,ink);
        ink.setShader(null);
        Random stars = new Random(41);
        for (int i=0; i<61; i++) {
            float x = stars.nextFloat()*149-80, y = stars.nextFloat()*114-57;
            dot(c,x,y,stars.nextFloat()*.83f+.27f, i%3==0?0xADE7FFF6:0x6970C9B2);
        }
        sparkle(c,-57,-28,5.2f,0xff9deed8);
        sparkle(c,49,32,4.3f,0xffccff9b);
        sparkle(c,21,-48,2.8f,0xffefffee);
        c.save();
        c.rotate(-27);
        RectF orbit = new RectF(-71,-16,71,16);
        RectF track = new RectF(-64,-13,64,13);
        ink.setStyle(Paint.Style.STROKE);
        ink.setStrokeWidth(.9f);
        ink.setColor(0x8265E4BF);
        c.drawOval(orbit,ink);
        ink.setStrokeWidth(2.5f);
        ink.setColor(0xff73ceb1);
        c.drawOval(track,ink);
        ink.setStyle(Paint.Style.FILL);
        ink.setColor(0xffffffff);
        ink.setShader(new RadialGradient(-14,-27,68,
                new int[]{0xffe1ffbc,0xff91f9c9,0xff35cea0,0xff118775,0xff04463f,0xff0b292a},
                new float[]{0,.2f,.45f,.68f,.86f,1},Shader.TileMode.CLAMP));
        c.drawCircle(0,0,39,ink);
        ink.setShader(null);
        c.save();
        Path sphere = new Path();
        sphere.addCircle(0,0,39,Path.Direction.CW);
        c.clipPath(sphere);
        ink.setStyle(Paint.Style.STROKE);
        for(int i=0;i<35;i++){
            int y=-41+(int)(stars.nextFloat()*78);
            ink.setStrokeWidth(.2f+stars.nextFloat()*3.2f);
            ink.setColor(i%2==0?0x121b7868:0x17e7ffdd);
            c.drawArc(new RectF(-48,y-30,48,y+9),0,180,false,ink);
        }
        c.restore();
        ink.setColor(0x774affd7);
        ink.setStrokeWidth(.9f);
        c.drawCircle(0,0,39,ink);
        ink.setStrokeWidth(1.1f);
        ink.setColor(0xff64cfb8);
        c.drawArc(orbit,0,180,false,ink);
        ink.setStrokeWidth(3);
        ink.setShader(new LinearGradient(-64,0,64,0,new int[]{0xff66bbab,0xfff4ffd5,0xffa3ffd9},null,Shader.TileMode.CLAMP));
        c.drawArc(track,0,180,false,ink);
        ink.setShader(null);
        dot(c,61,-8,4.1f,0xffddffac);
        dot(c,-60,8.5f,2.4f,0xfffcffde);
        c.restore();
        c.restore();
    }
}
