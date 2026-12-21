package com.hak78.lgirremote;

/**
 * LG TV NEC command bytes, address 0x04.
 *
 * Sources (checked 2026-12-20):
 * - LG "External Control Device Setup" manual (IR codes table):
 *   Power 08, Vol+ 02, Vol- 03, Mute 09, CH+ 00, CH- 01, Home/Menu 43,
 *   complete code example 04 FB 08 F7 for Power.
 * - LG support RS-232/key-code table (lg.com): same bytes, plus Input 0B,
 *   Smart/Home 7C.
 * - Captured LG webOS remote codes (ESPHome/Tasmota community, 0x20DFxxxx
 *   MSB form): Up 02FD, Down 827D, Left E01F, Right 609F, OK 22DD,
 *   Back 14EB, Input D02F, Home 3EC1. Bit-reversing the command byte
 *   gives Up 40, Down 41, Left 07, Right 06, OK 44, Back 28,
 *   Input 0B, Home 7C, matching the LG tables above.
 */
public final class LgCodes {
    public static final int ADDRESS = 0x04;

    public static final int POWER = 0x08;
    public static final int VOL_UP = 0x02;
    public static final int VOL_DOWN = 0x03;
    public static final int MUTE = 0x09;
    public static final int CH_UP = 0x00;
    public static final int CH_DOWN = 0x01;
    public static final int INPUT = 0x0B;
    public static final int HOME = 0x7C;      // Smart/Home, newer webOS
    public static final int MENU = 0x43;      // Menu/Home, older models (fallback)
    public static final int BACK = 0x28;      // Return
    public static final int OK = 0x44;        // Enter
    public static final int UP = 0x40;
    public static final int DOWN = 0x41;
    public static final int LEFT = 0x07;
    public static final int RIGHT = 0x06;
    public static final int EXIT = 0x5B;
    // Number keys 0-9 are 0x10-0x19 (LG External Control manual).
    public static final int[] DIGITS = {
        0x10, 0x11, 0x12, 0x13, 0x14, 0x15, 0x16, 0x17, 0x18, 0x19
    };

    private LgCodes() {}
}
