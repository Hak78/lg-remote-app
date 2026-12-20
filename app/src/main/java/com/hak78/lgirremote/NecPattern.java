package com.hak78.lgirremote;

/**
 * NEC 32-bit pattern builder for ConsumerIrManager.transmit().
 * LG TVs use address 0x04, then ~address, command, ~command, LSB first.
 * Timings are microseconds, alternating mark/space, starting with a mark.
 */
public final class NecPattern {
    public static final int CARRIER_HZ = 38000;

    private NecPattern() {}

    public static int[] build(int address, int command) {
        int[] bytes = {
            address & 0xFF,
            (~address) & 0xFF,
            command & 0xFF,
            (~command) & 0xFF
        };
        // leader(2) + 32 bits * 2 + final mark(1) = 67 entries
        int[] pattern = new int[67];
        int i = 0;
        pattern[i++] = 9000; // leader mark
        pattern[i++] = 4500; // leader space
        for (int b : bytes) {
            for (int bit = 0; bit < 8; bit++) {
                pattern[i++] = 560;
                pattern[i++] = ((b >> bit) & 1) == 1 ? 1690 : 560;
            }
        }
        pattern[i] = 560; // final mark
        return pattern;
    }
}
