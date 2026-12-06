package com.glassprolauncher;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Matrix;
import android.graphics.Shader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;

/**
 * Frosted glass for one panel: draws the part of the blurred background that lies behind the panel
 * (found from where the panel is on screen right now), the same dim the background gets, a light
 * tint and an edge. The blurred picture is small (Background.BLUR_WIDTH wide) and scaled up with
 * filtering, which is what makes it look frosted; drawing it costs about as much as a plain fill.
 */
final class FrostDrawable extends Drawable {

    /** Shared by every panel; swapped when the background (or, for live frost, the video frame) changes. */
    static final class Source {
        Bitmap blur;
        View screen;
    }

    private final View owner;
    private final Source source;
    private final float radius;
    private final int tint, stroke;
    private final float strokeWidth;
    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix matrix = new Matrix();
    private BitmapShader shader;
    private Bitmap shaderFor;
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip = new Path();
    private final RectF box = new RectF(), srcF = new RectF(), dstF = new RectF();
    private final Rect src = new Rect();
    private final int[] ownerPos = new int[2], screenPos = new int[2];

    FrostDrawable(View owner, Source source, float radius, int tint, int stroke, float strokeWidth) {
        this.owner = owner;
        this.source = source;
        this.radius = radius;
        this.tint = tint;
        this.stroke = stroke;
        this.strokeWidth = strokeWidth;
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(strokeWidth);
        edge.setColor(stroke);
        dim.setColor(Color.argb(Background.DIM_ALPHA, 0, 0, 0));
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        box.set(b.left + strokeWidth / 2, b.top + strokeWidth / 2, b.right - strokeWidth / 2, b.bottom - strokeWidth / 2);
        clip.reset();
        clip.addRoundRect(box, radius, radius, Path.Direction.CW);
        Bitmap blur = source.blur;
        View screen = source.screen;
        if (blur != null && !blur.isRecycled() && screen != null && screen.getWidth() > 0) {
            owner.getLocationInWindow(ownerPos);
            screen.getLocationInWindow(screenPos);
            float sx = (float) blur.getWidth() / screen.getWidth(), sy = (float) blur.getHeight() / screen.getHeight();
            // The panel may be scaled (menus grow in): map its drawn box back to screen pixels
            float scaleX = owner.getScaleX() == 0 ? 1 : owner.getScaleX(), scaleY = owner.getScaleY() == 0 ? 1 : owner.getScaleY();
            float left = ownerPos[0] - screenPos[0], top = ownerPos[1] - screenPos[1];
            float w = b.width() * scaleX, h = b.height() * scaleY;
            src.set(clampX(left * sx, blur), clampY(top * sy, blur), clampX((left + w) * sx, blur), clampY((top + h) * sy, blur));
            if (src.width() > 0 && src.height() > 0) {
                // A shader rather than a clip: the rounded corners stay anti-aliased
                if (shaderFor != blur) {
                    shader = new BitmapShader(blur, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                    shaderFor = blur;
                    bitmapPaint.setShader(shader);
                }
                srcF.set(src); // reused: this runs every frame while a panel slides or live frost plays
                dstF.set(b);
                matrix.setRectToRect(srcF, dstF, Matrix.ScaleToFit.FILL);
                shader.setLocalMatrix(matrix);
                canvas.drawPath(clip, bitmapPaint);
                canvas.drawPath(clip, dim); // the background's own dim
            }
        }
        fill.setColor(tint);
        canvas.drawPath(clip, fill);
        if (strokeWidth > 0) canvas.drawPath(clip, edge);
    }

    private static int clampX(float v, Bitmap b) {
        return Math.max(0, Math.min(b.getWidth(), Math.round(v)));
    }

    private static int clampY(float v, Bitmap b) {
        return Math.max(0, Math.min(b.getHeight(), Math.round(v)));
    }

    @Override public void setAlpha(int alpha) { }
    @Override public void setColorFilter(ColorFilter cf) { }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
