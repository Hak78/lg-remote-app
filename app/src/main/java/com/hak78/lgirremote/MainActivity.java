package com.hak78.lgirremote;

import android.app.Activity;
import android.content.Context;
import android.hardware.ConsumerIrManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private ConsumerIrManager ir;
    private TextView status;
    // ألوان المجموعات: كل مجموعة بلونها
    private static final int C_POWER = 0xFFD32F2F;   // أحمر
    private static final int C_INPUT = 0xFF7B1FA2;   // بنفسجي
    private static final int C_VOLUME = 0xFF1565C0;  // أزرق للصوت
    private static final int C_CHANNEL = 0xFF2E7D32; // أخضر للقنوات
    private static final int C_MENU = 0xFFEF6C00;    // برتقالي للقوائم
    private static final int C_NAV = 0xFF00838F;     // فيروزي للأسهم وOK
    private static final int C_BACK = 0xFF546E7A;    // رمادي مزرق للرجوع والخروج
    private static final int C_DIGITS = 0xFFF9A825;  // ذهبي للأرقام

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ir = (ConsumerIrManager) getSystemService(Context.CONSUMER_IR_SERVICE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);

        TextView title = new TextView(this);
        title.setText("ريموت LG بالأشعة تحت الحمراء");
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        status = new TextView(this);
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 16, 0, 24);
        root.addView(status);
        updateStatus();

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(3);

        addButton(grid, "⏻ Power", LgCodes.POWER, C_POWER);
        addButton(grid, "Input", LgCodes.INPUT, C_INPUT);
        addButton(grid, "Mute 🔇", LgCodes.MUTE, C_VOLUME);

        addButton(grid, "Vol +", LgCodes.VOL_UP, C_VOLUME);
        addButton(grid, "CH +", LgCodes.CH_UP, C_CHANNEL);
        addButton(grid, "Home", LgCodes.HOME, C_MENU);

        addButton(grid, "Vol -", LgCodes.VOL_DOWN, C_VOLUME);
        addButton(grid, "CH -", LgCodes.CH_DOWN, C_CHANNEL);
        addButton(grid, "Menu", LgCodes.MENU, C_MENU);

        addButton(grid, "", -1, 0);
        addButton(grid, "▲", LgCodes.UP, C_NAV);
        addButton(grid, "", -1, 0);

        addButton(grid, "◀", LgCodes.LEFT, C_NAV);
        addButton(grid, "OK", LgCodes.OK, C_NAV);
        addButton(grid, "▶", LgCodes.RIGHT, C_NAV);

        addButton(grid, "Back ↩", LgCodes.BACK, C_BACK);
        addButton(grid, "▼", LgCodes.DOWN, C_NAV);
        addButton(grid, "Exit", LgCodes.EXIT, C_BACK);

        for (int d = 1; d <= 9; d++) {
            addButton(grid, String.valueOf(d), LgCodes.DIGITS[d], C_DIGITS);
        }
        addButton(grid, "", -1, 0);
        addButton(grid, "0", LgCodes.DIGITS[0], C_DIGITS);
        addButton(grid, "", -1, 0);

        root.addView(grid);

        TextView hint = new TextView(this);
        hint.setText("وجه أعلى الهاتف نحو التلفاز، بلا حاجز بيناتهم. جرب Vol + أولاً.");
        hint.setTextSize(15);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, 24, 0, 0);
        root.addView(hint);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private void updateStatus() {
        if (ir == null || !ir.hasIrEmitter()) {
            status.setText("⚠ هذا الهاتف ما بانش فيه مرسل أشعة تحت الحمراء");
        } else {
            status.setText("مرسل الأشعة تحت الحمراء موجود ✓");
        }
    }

    private void addButton(GridLayout grid, String label, int command, int color) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(18);
        b.setAllCaps(false);
        if (command >= 0) {
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(36f);
            bg.setColor(color);
            bg.setStroke(3, Color.argb(90, 0, 0, 0));
            b.setBackground(bg);
            b.setTextColor(color == C_DIGITS ? Color.BLACK : Color.WHITE);
        }
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0;
        lp.height = 170;
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        lp.setMargins(8, 8, 8, 8);
        b.setLayoutParams(lp);
        if (command < 0) {
            b.setVisibility(Button.INVISIBLE);
        } else {
            b.setOnClickListener(v -> send(command, label));
        }
        grid.addView(b);
    }

    private void send(int command, String label) {
        if (ir == null || !ir.hasIrEmitter()) {
            Toast.makeText(this, "ما كاينش مرسل أشعة تحت الحمراء", Toast.LENGTH_LONG).show();
            return;
        }
        int carrier = NecPattern.CARRIER_HZ;
        try {
            ConsumerIrManager.CarrierFrequencyRange[] ranges = ir.getCarrierFrequencies();
            if (ranges != null && ranges.length > 0) {
                int best = carrier;
                int bestDiff = Integer.MAX_VALUE;
                for (ConsumerIrManager.CarrierFrequencyRange r : ranges) {
                    int candidate = Math.max(r.getMinFrequency(),
                            Math.min(r.getMaxFrequency(), carrier));
                    int diff = Math.abs(candidate - carrier);
                    if (diff < bestDiff) {
                        bestDiff = diff;
                        best = candidate;
                    }
                }
                carrier = best;
            }
        } catch (Exception ignored) {
            // fall back to 38000 Hz
        }
        try {
            ir.transmit(carrier, NecPattern.build(LgCodes.ADDRESS, command));
            status.setText("تبعث: " + label + " (" + carrier + " Hz)");
        } catch (Exception e) {
            status.setText("غلط في الإرسال: " + e.getMessage());
        }
    }
}
