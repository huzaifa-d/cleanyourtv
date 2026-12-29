package com.gathin.tvhome;

import static org.junit.Assert.*;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class AppCatalogLaunchTest {
    @Test public void sharedLaunchPathSetsYouTubeVolumeBeforeStartingActivityButLeavesOtherAppsAlone() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            int[] level = {8}, launches = {0};
            Context base = InstrumentationRegistry.getInstrumentation().getTargetContext();
            Context recording = new ContextWrapper(base) {
                @Override public Context getApplicationContext() { return this; }
                @Override public void startActivity(Intent intent) {
                    String pkg = intent.getComponent().getPackageName();
                    assertEquals("Volume must be applied before startActivity",
                            pkg.equals("com.netflix.ninja") ? 8 : 21, level[0]);
                    launches[0]++;
                }
            };
            YouTubeVolume volume = new YouTubeVolume(new YouTubeVolume.Output() {
                @Override public boolean fixed() { return false; }
                @Override public int maximum() { return 100; }
                @Override public int minimum() { return 0; }
                @Override public void set(int value) { level[0] = value; }
                @Override public int current() { return level[0]; }
            });
            AppCatalog catalog = new AppCatalog(recording, volume);
            try {
                for (String pkg : BrandShortcut.YOUTUBE.packages) {
                    level[0] = 8;
                    assertTrue(catalog.launch(new AppCatalog.Entry(pkg, "YouTube",
                            new ComponentName(pkg, pkg + ".MainActivity"))));
                }
                level[0] = 8;
                assertTrue(catalog.launch(new AppCatalog.Entry("com.netflix.ninja", "Netflix",
                        new ComponentName("com.netflix.ninja", "com.netflix.ninja.MainActivity"))));
                assertEquals(BrandShortcut.YOUTUBE.packages.length + 1, launches[0]);
            } finally { catalog.close(); }
        });
    }

    @Test public void unavailableVolumeStillLaunchesYouTube() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            boolean[] launched = {false};
            Context base = InstrumentationRegistry.getInstrumentation().getTargetContext();
            Context recording = new ContextWrapper(base) {
                @Override public Context getApplicationContext() { return this; }
                @Override public void startActivity(Intent intent) {
                    assertEquals("com.google.android.youtube.tv", intent.getComponent().getPackageName());
                    launched[0] = true;
                }
            };
            AppCatalog catalog = new AppCatalog(recording, new YouTubeVolume(null));
            try {
                String pkg = "com.google.android.youtube.tv";
                assertTrue(catalog.launch(new AppCatalog.Entry(pkg, "YouTube",
                        new ComponentName(pkg, pkg + ".MainActivity"))));
                assertTrue(launched[0]);
            } finally { catalog.close(); }
        });
    }
}
