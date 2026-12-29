package com.gathin.tvhome;

import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class YouTubeVolumeTest {
    private static final class Output implements YouTubeVolume.Output {
        boolean fixed, ignore, denied;
        int maximum = 100, minimum, current = 8;
        final List<String> calls = new ArrayList<>();
        @Override public boolean fixed() { calls.add("fixed"); return fixed; }
        @Override public int maximum() { calls.add("maximum"); return maximum; }
        @Override public int minimum() { calls.add("minimum"); return minimum; }
        @Override public void set(int level) {
            calls.add("set:" + level);
            if (denied) throw new SecurityException("Blocked");
            if (!ignore) current = level;
        }
        @Override public int current() { calls.add("current"); return current; }
    }

    @Test public void everyYouTubeShortcutSetsAbsolute21AndVerifiesIt() {
        List<String> packages = new ArrayList<>(Arrays.asList(BrandShortcut.YOUTUBE.packages));
        packages.add("com.google.android.youtube");
        for (String packageName : packages) {
            Output output = new Output();
            assertTrue(new YouTubeVolume(output).prepare(packageName));
            assertEquals(21, output.current);
            assertEquals(Arrays.asList("fixed", "maximum", "minimum", "set:21", "current"), output.calls);
        }
    }

    @Test public void unrelatedAppsDoNotReadOrChangeVolume() {
        Output output = new Output();
        YouTubeVolume volume = new YouTubeVolume(output);
        assertTrue(volume.prepare("com.netflix.ninja"));
        assertTrue(volume.prepare("com.google.android.youtube.music"));
        assertTrue(volume.prepare("com.google.android.youtube.tv.unrelated"));
        assertEquals(8, output.current);
        assertTrue(output.calls.isEmpty());
    }

    @Test public void fixedVolumeAndUnsupportedRangesAreNotChangedOrClamped() {
        Output fixed = new Output();
        fixed.fixed = true;
        assertFalse(new YouTubeVolume(fixed).prepare("com.google.android.youtube.tv"));
        assertEquals(Arrays.asList("fixed"), fixed.calls);
        Output limited = new Output();
        limited.maximum = 15;
        assertFalse(new YouTubeVolume(limited).prepare("com.google.android.youtube.tv"));
        assertEquals(Arrays.asList("fixed", "maximum"), limited.calls);
        assertEquals(8, limited.current);
        Output minimum = new Output();
        minimum.minimum = 22;
        assertFalse(new YouTubeVolume(minimum).prepare("com.google.android.youtube.tv"));
        assertEquals(Arrays.asList("fixed", "maximum", "minimum"), minimum.calls);
        assertEquals(8, minimum.current);
    }

    @Test public void ignoredAndDeniedAdjustmentsReportFailureWithoutThrowing() {
        Output ignored = new Output();
        ignored.ignore = true;
        assertFalse(new YouTubeVolume(ignored).prepare("com.google.android.youtube.tv"));
        assertEquals(8, ignored.current);
        Output denied = new Output();
        denied.denied = true;
        assertFalse(new YouTubeVolume(denied).prepare("com.google.android.youtube.tv"));
        assertEquals(8, denied.current);
    }

    @Test public void missingAudioServiceOnlyAffectsYouTube() {
        YouTubeVolume volume = new YouTubeVolume(null);
        assertFalse(volume.prepare("com.google.android.youtube.tv"));
        assertTrue(volume.prepare("com.netflix.ninja"));
    }
}
