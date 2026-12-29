package com.gathin.tvhome;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

final class SnowPainter {
    private final SnowField field = new SnowField();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF target = new RectF();
    private final float[] position = new float[4];
    private final Bitmap[] crystals = new Bitmap[2];
    private int outputWidth;

    void draw(Canvas canvas, long millis, boolean night, int width) {
        if (outputWidth != width) createSprites(width);
        Bitmap texture = crystals[night ? 1 : 0];
        for (int i = 0; i < SnowField.COUNT; i++) {
            field.sample(i, millis, position);
            float extent = field.radius[i] * (SnowField.MAX_RADIUS + 1) / SnowField.MAX_RADIUS;
            target.set(-extent, -extent, extent, extent);
            paint.setAlpha(Math.round(position[3] * 255));
            int saved = canvas.save();
            canvas.translate(position[0], position[1]);
            canvas.rotate(position[2]);
            canvas.drawBitmap(texture, null, target, paint);
            canvas.restoreToCount(saved);
        }
    }

    private void createSprites(int width) {
        float scale = width / 960f, extent = SnowField.MAX_RADIUS + 1;
        int size = 2 * (int) Math.ceil(extent * scale);
        Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        ink.setStrokeCap(Paint.Cap.ROUND);
        ink.setStrokeWidth(.48f);
        for (int palette = 0; palette < crystals.length; palette++) {
            Bitmap texture = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas software = new Canvas(texture);
            software.translate(size / 2f, size / 2f);
            software.scale(scale, scale);
            ink.setColor(palette == 0 ? 0xfff9fcff : 0xfff4faff);
            for (int arm = 0; arm < 6; arm++) {
                double angle = -Math.PI / 2 + arm * Math.PI / 3;
                float x = (float) Math.cos(angle) * SnowField.MAX_RADIUS;
                float y = (float) Math.sin(angle) * SnowField.MAX_RADIUS;
                software.drawLine(0, 0, x, y, ink);
                for (int sign = -1; sign <= 1; sign += 2) {
                    double branch = angle + sign * Math.PI / 3;
                    software.drawLine(x * .58f, y * .58f,
                            x * .58f + (float) Math.cos(branch) * SnowField.MAX_RADIUS * .29f,
                            y * .58f + (float) Math.sin(branch) * SnowField.MAX_RADIUS * .29f, ink);
                }
            }
            crystals[palette] = texture;
        }
        outputWidth = width;
    }
}
