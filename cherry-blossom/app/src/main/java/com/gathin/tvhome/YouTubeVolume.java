package com.gathin.tvhome;

final class YouTubeVolume {
    interface Output {
        boolean fixed();
        int maximum();
        int minimum();
        void set(int level);
        int current();
    }

    private final Output output;

    YouTubeVolume(Output output) { this.output = output; }

    boolean prepare(String packageName) {
        boolean youtube = "com.google.android.youtube".equals(packageName);
        for (String candidate : BrandShortcut.YOUTUBE.packages)
            youtube |= candidate.equals(packageName);
        if (!youtube) return true;
        try {
            if (output == null || output.fixed() || output.maximum() < 21
                    || output.minimum() > 21) return false;
            output.set(21);
            return output.current() == 21;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }
}
