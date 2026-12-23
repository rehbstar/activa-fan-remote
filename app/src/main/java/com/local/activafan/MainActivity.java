package com.local.activafan;

import android.app.Activity;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.TextView;

public class MainActivity extends Activity {

    private IrSender irSender;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        irSender = new IrSender(this);
        statusText = findViewById(R.id.tv_status);

        if (irSender.hasIrEmitter()) {
            statusText.setText(R.string.status_ready);
            statusText.setTextColor(getColor(R.color.status_ok));
        } else {
            statusText.setText(R.string.status_no_ir);
            statusText.setTextColor(getColor(R.color.status_warn));
        }

        bindButton(R.id.btn_power, "Power", FanCodes.POWER);
        bindButton(R.id.btn_boost, "Boost", FanCodes.BOOST);
        bindButton(R.id.btn_speed_1, "Speed 1", FanCodes.SPEED_1);
        bindButton(R.id.btn_speed_2, "Speed 2", FanCodes.SPEED_2);
        bindButton(R.id.btn_speed_3, "Speed 3", FanCodes.SPEED_3);
        bindButton(R.id.btn_speed_4, "Speed 4", FanCodes.SPEED_4);
        bindButton(R.id.btn_speed_5, "Speed 5", FanCodes.SPEED_5);
        bindButton(R.id.btn_speed_6, "Speed 6", FanCodes.SPEED_6);
        bindButton(R.id.btn_nature, "Nature", FanCodes.NATURE);
        bindButton(R.id.btn_smart, "Smart", FanCodes.SMART);
        bindButton(R.id.btn_led, "LED", FanCodes.LED);
        bindButton(R.id.btn_reverse, "Reverse", FanCodes.REVERSE);
        bindButton(R.id.btn_timer_off, "Timer Off", FanCodes.TIMER_OFF);
        bindButton(R.id.btn_timer_2h, "Timer 2H", FanCodes.TIMER_2H);
        bindButton(R.id.btn_timer_4h, "Timer 4H", FanCodes.TIMER_4H);
        bindButton(R.id.btn_timer_8h, "Timer 8H", FanCodes.TIMER_8H);
    }

    private void bindButton(int viewId, final String label, final FanCodes.Signal signal) {
        View button = findViewById(viewId);
        if (button == null) return;

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                sendSignal(label, signal);
            }
        });
    }

    private void sendSignal(String label, FanCodes.Signal signal) {
        if (signal == null) return;

        boolean sent;
        if (signal.type == FanCodes.Type.NEC_HIGH_FIRST) {
            sent = irSender.sendNecAddrHighFirst(signal.address, signal.command);
        } else {
            sent = irSender.sendRaw(signal.frequencyHz, signal.rawPattern);
        }

        if (sent) {
            statusText.setText("Sent: " + label);
            statusText.setTextColor(getColor(R.color.status_ok));
        } else {
            statusText.setText(R.string.status_no_ir);
            statusText.setTextColor(getColor(R.color.status_warn));
        }
    }
}
