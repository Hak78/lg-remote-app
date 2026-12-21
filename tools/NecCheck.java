import com.hak78.lgirremote.LgCodes;
import com.hak78.lgirremote.NecPattern;

/**
 * Local check: build each NEC pattern, decode it back, and verify
 * address / ~address / command / ~command round-trip.
 * Run: javac -d /tmp/neccheck app/src/main/java/com/hak78/lgirremote/NecPattern.java \
 *        app/src/main/java/com/hak78/lgirremote/LgCodes.java tools/NecCheck.java
 *      java -cp /tmp/neccheck NecCheck
 */
public class NecCheck {
    public static void main(String[] args) {
        int[][] cases = {
            {LgCodes.POWER, 0x08}, {LgCodes.VOL_UP, 0x02}, {LgCodes.VOL_DOWN, 0x03},
            {LgCodes.MUTE, 0x09}, {LgCodes.CH_UP, 0x00}, {LgCodes.CH_DOWN, 0x01},
            {LgCodes.INPUT, 0x0B}, {LgCodes.HOME, 0x7C}, {LgCodes.MENU, 0x43},
            {LgCodes.BACK, 0x28}, {LgCodes.OK, 0x44}, {LgCodes.UP, 0x40},
            {LgCodes.DOWN, 0x41}, {LgCodes.LEFT, 0x07}, {LgCodes.RIGHT, 0x06},
            {LgCodes.EXIT, 0x5B}, {LgCodes.DIGITS[0], 0x10}, {LgCodes.DIGITS[1], 0x11},
            {LgCodes.DIGITS[5], 0x15}, {LgCodes.DIGITS[9], 0x19}
        };
        for (int[] c : cases) {
            int[] p = NecPattern.build(LgCodes.ADDRESS, c[0]);
            if (p.length != 67) throw new AssertionError("length " + p.length);
            if (p[0] != 9000 || p[1] != 4500) throw new AssertionError("leader");
            int[] bytes = new int[4];
            int idx = 2;
            for (int i = 0; i < 4; i++) {
                for (int bit = 0; bit < 8; bit++) {
                    if (p[idx] != 560) throw new AssertionError("mark");
                    if (p[idx + 1] == 1690) bytes[i] |= (1 << bit);
                    else if (p[idx + 1] != 560) throw new AssertionError("space");
                    idx += 2;
                }
            }
            if (p[idx] != 560) throw new AssertionError("final mark");
            if (bytes[0] != 0x04 || bytes[1] != 0xFB || bytes[2] != c[1]
                    || bytes[3] != ((~c[1]) & 0xFF)) {
                throw new AssertionError(String.format(
                    "decode mismatch cmd=%02X got %02X %02X %02X %02X",
                    c[1], bytes[0], bytes[1], bytes[2], bytes[3]));
            }
            System.out.printf("OK cmd=0x%02X frame=04 FB %02X %02X%n",
                    c[1], bytes[2], bytes[3]);
        }
        System.out.println("All " + cases.length + " LG NEC patterns round-trip correctly.");
    }
}
