package com.hak78.lgirremote;

import android.app.Activity;
import android.content.Context;
import android.hardware.ConsumerIrManager;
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

        addButton(grid, "⏻ Power", LgCodes.POWER);
        addButton(grid, "Input", LgCodes.INPUT);
        addButton(grid, "Mute 🔇", LgCodes.MUTE);

        addButton(grid, "Vol +", LgCodes.VOL_UP);
        addButton(grid, "CH +", LgCodes.CH_UP);
        addButton(grid, "Home", LgCodes.HOME);

        addButton(grid, "Vol -", LgCodes.VOL_DOWN);
        addButton(grid, "CH -", LgCodes.CH_DOWN);
        addButton(grid, "Menu", LgCodes.MENU);

        addButton(grid, "", -1);
        addButton(grid, "▲", LgCodes.UP);
        addButton(grid, "", -1);

        addButton(grid, "◀", LgCodes.LEFT);
        addButton(grid, "OK", LgCodes.OK);
        addButton(grid, "▶", LgCodes.RIGHT);

        addButton(grid, "Back ↩", LgCodes.BACK);
        addButton(grid, "▼", LgCodes.DOWN);
        addButton(grid, "", -1);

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

    private void addButton(GridLayout grid, String label, int command) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(18);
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
