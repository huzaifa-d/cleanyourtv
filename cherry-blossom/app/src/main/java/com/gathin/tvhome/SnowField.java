package com.gathin.tvhome;

import java.util.Random;

final class SnowField {
    static final int COUNT = 680;
    static final long PERIOD_MILLIS = 120000;
    static final float MAX_RADIUS = 2.95f;
    final float[] radius = new float[COUNT];
    private final float[] x = new float[COUNT], phase = new float[COUNT],
            angle = new float[COUNT], depth = new float[COUNT], turn = new float[COUNT];
    private final int[] cycles = new int[COUNT];

    SnowField() {
        Random random = new Random(7243);
        for (int i = 0; i < COUNT; i++) {
            x[i] = -48 + random.nextFloat() * 1056;
            phase[i] = random.nextFloat();
            depth[i] = .35f + random.nextFloat() * .65f;
            angle[i] = random.nextFloat() * 360;
            radius[i] = 1.6f + depth[i] * 1.35f;
            cycles[i] = 3 + Math.round((depth[i] - .35f) / .65f * 6);
            turn[i] = (float) Math.toDegrees(.06 + depth[i] * .04) * 120 / cycles[i];
        }
    }

    void sample(int index, long millis, float[] position) {
        double progress = Math.floorMod(millis, PERIOD_MILLIS)
                * cycles[index] / (double) PERIOD_MILLIS + phase[index];
        progress -= Math.floor(progress);
        position[0] = x[index] + (float) (progress - .5) * 70
                + (float) Math.sin(progress * 4 * Math.PI + angle[index] * Math.PI / 180) * 14;
        position[1] = -8 + (float) progress * 556;
        position[2] = angle[index] + (float) progress * turn[index];
        float fade = (float) Math.min(1, Math.min(progress / .04, (1 - progress) / .06));
        position[3] = (.45f + depth[index] * .45f) * fade * fade * (3 - 2 * fade);
    }
}
