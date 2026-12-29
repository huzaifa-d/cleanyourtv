package com.gathin.tvhome;

import static org.junit.Assert.*;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.Bundle;
import android.os.SystemClock;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;

public class SnowBackgroundTest {
    private Object field(Object owner, String name) {
        try {
            Field field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException error) { throw new AssertionError(error); }
    }

    private ThemeBackgroundView attach(AuroraActivity activity) {
        ((AuroraHomeView) field(activity, "home")).setHomeActive(false);
        ThemeBackgroundView view = new ThemeBackgroundView(activity,
                () -> Instant.parse("2026-03-23T03:00:00Z").toEpochMilli(), null);
        FrameLayout root = activity.findViewById(R.id.home_root);
        root.removeView(activity.findViewById(R.id.background_still));
        view.setId(R.id.background_still);
        root.addView(view, 0, new FrameLayout.LayoutParams(960, 540));
        view.layout(0, 0, 960, 540);
        view.setOutputWidth(1920);
        view.scene.introMillis = 5000;
        return view;
    }

    private Bitmap draw(ThemeBackgroundView view) {
        Bitmap image = Bitmap.createBitmap(960, 540, Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(image));
        return image;
    }

    @Test public void snowMovesBehindFoliageKeepsPetalsAndOverridesRain() {
        try (ActivityScenario<AuroraActivity> scenario = ActivityScenario.launch(AuroraActivity.class)) {
            scenario.onActivity(activity -> {
                ThemeBackgroundView view = attach(activity);
                PetalView petals = new PetalView(activity);
                petals.layout(0, 0, 960, 540);
                view.setPetals(petals);
                Bitmap dry = draw(view);
                view.setWeather(true, true);
                Bitmap mixed = draw(view);
                view.setWeather(false, true);
                Bitmap snow = draw(view);
                assertTrue("Mixed precipitation must show only snow, without rain or ripples",
                        mixed.sameAs(snow));
                Bitmap foreground = (Bitmap) field(view, "nightForeground");
                int changed = 0, covered = 0;
                for (int y = 10; y < 530; y += 2) for (int x = 10; x < 950; x += 2) {
                    if (dry.getPixel(x, y) != snow.getPixel(x, y)) changed++;
                    if (Color.alpha(foreground.getPixel(x * 2, y * 2)) == 255
                            && Color.alpha(foreground.getPixel(x * 2 + 1, y * 2)) == 255
                            && Color.alpha(foreground.getPixel(x * 2, y * 2 + 1)) == 255
                            && Color.alpha(foreground.getPixel(x * 2 + 1, y * 2 + 1)) == 255) {
                        assertEquals("Near foliage must hide snow",
                                dry.getPixel(x, y), snow.getPixel(x, y));
                        covered++;
                    }
                }
                assertTrue("Snow must visibly change open parts of the scene", changed > 80);
                assertTrue("Fixture must sample opaque foreground", covered > 1000);
                view.setPetals(null);
                Bitmap withoutPetals = draw(view);
                assertFalse("Snowfall must retain the independent blossom petals",
                        snow.sameAs(withoutPetals));
                view.setPetals(petals);
                Bundle state = new Bundle();
                view.save(state);
                state.putLong("snow_millis", 800);
                view.restore(state);
                Bitmap moved = draw(view);
                assertFalse("Snowflakes must move, not form a static sheet", snow.sameAs(moved));
                view.setDefaultSelected(false);
                Bitmap fallback = draw(view);
                view.setWeather(false, false);
                Bitmap withoutSnow = draw(view);
                assertTrue("Custom-video fallback must not run snow", fallback.sameAs(withoutSnow));
                for (Bitmap image : new Bitmap[] {dry, mixed, snow, withoutPetals, moved,
                        fallback, withoutSnow}) image.recycle();
            });
        }
    }

    @Test @androidx.test.filters.SdkSuppress(minSdkVersion = 29)
    public void visibleSnowTimePausesRestoresAndStopsBehindVideoOrDetach() {
        AtomicReference<ThemeBackgroundView> target = new AtomicReference<>();
        try (ActivityScenario<AuroraActivity> scenario = ActivityScenario.launch(AuroraActivity.class)) {
            scenario.onActivity(activity -> {
                ThemeBackgroundView view = attach(activity);
                view.setWeather(false, true);
                view.setActive(true);
                target.set(view);
            });
            SystemClock.sleep(160);
            Bundle saved = new Bundle();
            scenario.onActivity(activity -> {
                target.get().setActive(false);
                target.get().save(saved);
                assertTrue(saved.getLong("snow_millis") > 0);
            });
            SystemClock.sleep(200);
            scenario.onActivity(activity -> {
                Bundle paused = new Bundle();
                target.get().save(paused);
                assertEquals(saved.getLong("snow_millis"), paused.getLong("snow_millis"));
                ThemeBackgroundView recreated = attach(activity);
                recreated.restore(saved);
                Bundle restored = new Bundle();
                recreated.save(restored);
                assertEquals(saved.getLong("snow_millis"), restored.getLong("snow_millis"));
                recreated.setWeather(false, true);
                recreated.setActive(true);
                android.os.Handler handler = recreated.getHandler();
                Runnable solarTick = (Runnable) field(recreated, "solarTick");
                assertTrue(handler.hasCallbacks(solarTick));
                recreated.setVideoVisible(true);
                assertFalse((boolean) field(recreated, "running"));
                assertFalse("Hidden Home must not retain a solar timer", handler.hasCallbacks(solarTick));
                recreated.setVideoVisible(false);
                ((FrameLayout) recreated.getParent()).removeView(recreated);
                assertFalse((boolean) field(recreated, "running"));
                assertFalse(handler.hasCallbacks(solarTick));
            });
        }
    }

    @Test public void sixArmCrystalsAreCachedAtTheActualOutputResolution() {
        SnowPainter painter = new SnowPainter();
        Bitmap image = Bitmap.createBitmap(960, 540, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(image);
        try {
            painter.draw(canvas, 0, true, 3840);
            Bitmap texture = ((Bitmap[]) field(painter, "crystals"))[1];
            assertTrue(texture.getWidth() >= 24);
            float centre = texture.getWidth() / 2f, radius = SnowField.MAX_RADIUS * 4;
            for (int arm = 0; arm < 6; arm++) {
                double angle = -Math.PI / 2 + arm * Math.PI / 3;
                int x = Math.round(centre + (float) Math.cos(angle) * radius * .9f);
                int y = Math.round(centre + (float) Math.sin(angle) * radius * .9f);
                int ink = 0;
                for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++)
                    ink += Color.alpha(texture.getPixel(x + dx, y + dy));
                assertTrue("Each of six crystal arms must contain visible ink", ink > 100);
            }
            painter.draw(canvas, 800, true, 3840);
            assertSame("Animation must reuse its crystal rather than allocate it per frame",
                    texture, ((Bitmap[]) field(painter, "crystals"))[1]);
            painter.draw(canvas, 800, true, 960);
            Bitmap smaller = ((Bitmap[]) field(painter, "crystals"))[1];
            assertTrue(smaller.getWidth() < texture.getWidth());
        } finally { image.recycle(); }
    }
}
