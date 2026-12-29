package com.gathin.tvhome;

import static org.junit.Assert.*;
import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.content.res.XmlResourceParser;
import android.graphics.Rect;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.view.KeyEvent;
import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.pressKey;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.is;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class CherryControlsTest {
    @Test public void visibleBrandAndHomeServiceUseCherryApplicationId() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("com.huzaifa.cherry.launcher", context.getPackageName());
        assertEquals("Cherry Launcher", context.getApplicationInfo()
                .loadLabel(context.getPackageManager()).toString());
        ServiceInfo service = context.getPackageManager().getServiceInfo(
                new ComponentName(context, HomeKeyService.class), PackageManager.GET_META_DATA);
        assertEquals("Cherry Launcher Home button", service.loadLabel(context.getPackageManager()).toString());
        assertEquals(Manifest.permission.BIND_ACCESSIBILITY_SERVICE, service.permission);
        assertTrue(service.exported);
        try (XmlResourceParser config = service.loadXmlMetaData(
                context.getPackageManager(), "android.accessibilityservice")) {
            assertNotNull(config);
            while (config.next() != XmlResourceParser.START_TAG) { }
            String android = "http://schemas.android.com/apk/res/android";
            assertTrue(config.getAttributeBooleanValue(android, "canRequestFilterKeyEvents", false));
            assertFalse(config.getAttributeBooleanValue(android, "canRetrieveWindowContent", true));
        }
    }

    @Test public void gearIsFocusableBesideClockAndReturnsToRememberedApp() {
        try (ActivityScenario<AuroraActivity> scene = ActivityScenario.launch(AuroraActivity.class)) {
            scene.onActivity(activity -> {
                assertTrue(activity.findViewById(R.id.disney).requestFocus());
                activity.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_UP));
                assertTrue(activity.findViewById(R.id.quick_settings).hasFocus());
                for (int id : new int[] {R.id.profile, R.id.network_status}) {
                    View decoration = activity.findViewById(id);
                    assertFalse(decoration.isFocusable());
                    assertFalse(decoration.isClickable());
                    assertFalse(decoration.requestFocus());
                    assertFalse(decoration.performClick());
                    assertTrue(decoration.isShown());
                }
                activity.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_LEFT));
                assertTrue(activity.findViewById(R.id.quick_settings).hasFocus());
                activity.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT));
                assertTrue(activity.findViewById(R.id.quick_settings).hasFocus());
                Rect gear = new Rect(), clock = new Rect(), network = new Rect();
                assertTrue(activity.findViewById(R.id.quick_settings).getGlobalVisibleRect(gear));
                assertTrue(activity.findViewById(R.id.clock).getGlobalVisibleRect(clock));
                assertTrue(activity.findViewById(R.id.network_status).getGlobalVisibleRect(network));
                assertTrue(network.left > clock.right);
                assertTrue(gear.left > network.right);
                assertEquals(63, activity.findViewById(R.id.profile).getWidth());
                assertEquals(63, activity.findViewById(R.id.profile).getHeight());
                activity.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_DOWN));
                assertTrue(activity.findViewById(R.id.disney).hasFocus());
            });
        }
    }

    @Test public void gearAndMenuOpenCustomDrawerAndReturnFocusToGear() {
        try (ActivityScenario<AuroraActivity> scene = ActivityScenario.launch(AuroraActivity.class)) {
            onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_UP));
            onView(withId(R.id.quick_settings)).check(matches(hasFocus()))
                    .perform(pressKey(KeyEvent.KEYCODE_DPAD_CENTER));
            onView(withTagValue(is("cherry_drawer"))).check(matches(isDisplayed()));
            onView(withText(R.string.background)).check(matches(hasFocus()));
            pressBack();
            scene.onActivity(activity -> assertTrue(activity.findViewById(R.id.quick_settings).hasFocus()));
            onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_MENU));
            onView(withTagValue(is("cherry_drawer"))).check(matches(isDisplayed()));
            pressBack();
            scene.onActivity(activity -> assertTrue(activity.findViewById(R.id.quick_settings).hasFocus()));
        }
    }

    @Test public void selectedCogUsesRustedColourAndBlackTintThenReturnsToWhite() {
        try (ActivityScenario<AuroraActivity> scene = ActivityScenario.launch(AuroraActivity.class)) {
            scene.onActivity(activity -> {
                ImageView cog = activity.findViewById(R.id.quick_settings);
                assertTrue(activity.findViewById(R.id.disney).requestFocus());
                Bitmap idle = ((BitmapDrawable) cog.getDrawable()).getBitmap();
                activity.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_UP));
                assertTrue(cog.hasFocus());
                Bitmap selected = ((BitmapDrawable) cog.getDrawable()).getBitmap();
                boolean rust = false;
                for (int y = 0; y < selected.getHeight(); y++) {
                    for (int x = 0; x < selected.getWidth(); x++) {
                        int pixel = selected.getPixel(x, y);
                        if (Color.alpha(pixel) > 200 && Color.red(pixel) > Color.green(pixel) * 1.3
                                && Color.green(pixel) > Color.blue(pixel) * 1.2) rust = true;
                    }
                }
                assertTrue("Selected gear must retain copper-brown colour", rust);
                Bitmap backing = Bitmap.createBitmap(cog.getWidth(), cog.getHeight(), Bitmap.Config.ARGB_8888);
                try {
                    cog.getBackground().setBounds(0, 0, backing.getWidth(), backing.getHeight());
                    cog.getBackground().draw(new Canvas(backing));
                    assertEquals(0x99000000, backing.getPixel(backing.getWidth() / 2, backing.getHeight() / 2));
                } finally { backing.recycle(); }
                activity.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_DOWN));
                assertTrue(activity.findViewById(R.id.disney).hasFocus());
                Bitmap restored = ((BitmapDrawable) cog.getDrawable()).getBitmap();
                assertTrue("Leaving the gear must restore its white artwork", idle.sameAs(restored));
            });
        }
    }

    @Test public void headerTextHasMatchingSubtleShadowsWithoutShadowingTheDedication() {
        try (ActivityScenario<AuroraActivity> scene = ActivityScenario.launch(AuroraActivity.class)) {
            scene.onActivity(activity -> {
                TextView greeting = activity.findViewById(R.id.greeting);
                TextView clock = activity.findViewById(R.id.clock);
                assertTrue(clock.getShadowRadius() > 0 && clock.getShadowRadius() <= 3f);
                assertTrue(Color.alpha(clock.getShadowColor()) > 0
                        && Color.alpha(clock.getShadowColor()) < 204);
                assertEquals(greeting.getShadowRadius(), clock.getShadowRadius(), 0f);
                assertEquals(greeting.getShadowDx(), clock.getShadowDx(), 0f);
                assertEquals(greeting.getShadowDy(), clock.getShadowDy(), 0f);
                assertEquals(greeting.getShadowColor(), clock.getShadowColor());
                assertEquals(0f, ((TextView) activity.findViewById(R.id.dedication)).getShadowRadius(), 0f);
            });
        }
    }
}
