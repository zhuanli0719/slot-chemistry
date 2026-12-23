package io.github.zhuanli0719.slotchemistry;

import java.util.stream.IntStream;

public final class SlotGrid {
    private SlotGrid() {}
    private static int row(int slot) { return (slot / 9 + 3) % 4; }
    public static boolean adjacent(int a, int b) {
        return a >= 0 && a < 36 && b >= 0 && b < 36
            && Math.abs(row(a) - row(b)) + Math.abs(a % 9 - b % 9) == 1;
    }
    static final int[][] NEAR = IntStream.range(0, 36)
        .mapToObj(a -> IntStream.range(0, 36).filter(b -> adjacent(a, b)).toArray())
        .toArray(int[][]::new);
}
