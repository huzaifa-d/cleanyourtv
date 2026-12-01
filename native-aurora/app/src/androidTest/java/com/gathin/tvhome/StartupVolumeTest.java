package com.gathin.tvhome;

import static org.junit.Assert.*;
import static org.junit.Assume.assumeTrue;
import android.content.Context;
import android.media.AudioManager;
import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import java.lang.reflect.Field;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class StartupVolumeTest {
    @Test public void firstHomeSets23ButRecreationAndReturnPreserveLaterVolume() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        AudioManager audio = context.getSystemService(AudioManager.class);
        assumeTrue(audio != null && !audio.isVolumeFixed()
                && audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC) >= 30);
        int originalVolume = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
        Field attempted = AuroraActivity.class.getDeclaredField("startupVolumeAttempted");
        attempted.setAccessible(true);
        boolean originalAttempted = attempted.getBoolean(null);
        try {
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                try { attempted.setBoolean(null, false); }
                catch (IllegalAccessException error) { throw new AssertionError(error); }
                audio.setStreamVolume(AudioManager.STREAM_MUSIC, 30, 0);
            });
            try (ActivityScenario<AuroraActivity> scene = ActivityScenario.launch(AuroraActivity.class)) {
                scene.onActivity(activity -> {
                    assertEquals(23, audio.getStreamVolume(AudioManager.STREAM_MUSIC));
                    audio.setStreamVolume(AudioManager.STREAM_MUSIC, 30, 0);
                });
                scene.recreate();
                scene.onActivity(activity ->
                        assertEquals(30, audio.getStreamVolume(AudioManager.STREAM_MUSIC)));
                scene.moveToState(Lifecycle.State.CREATED);
                scene.moveToState(Lifecycle.State.RESUMED);
                scene.onActivity(activity ->
                        assertEquals(30, audio.getStreamVolume(AudioManager.STREAM_MUSIC)));
            }
        } finally {
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                audio.setStreamVolume(AudioManager.STREAM_MUSIC, originalVolume, 0);
                try { attempted.setBoolean(null, originalAttempted); }
                catch (IllegalAccessException error) { throw new AssertionError(error); }
            });
        }
    }
}
