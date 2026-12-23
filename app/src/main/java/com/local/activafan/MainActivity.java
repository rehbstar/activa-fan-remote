package com.local.activafan;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends Activity {

    private static final String PREFS_NAME = "activa_fan_prefs";
    private static final String KEY_PROFILE_INDEX = "profile_index";

    private IrSender irSender;
    private TextView statusText;
    private Button modeButton;
    private FanCodes.Profile currentProfile;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        int savedIdx = prefs.getInt(KEY_PROFILE_INDEX, 0);
        FanCodes.Profile[] profiles = FanCodes.Profile.values();
        if (savedIdx < 0 || savedIdx >= profiles.length) savedIdx = 0;
        currentProfile = profiles[savedIdx];

        irSender = new IrSender(this);
        statusText = findViewById(R.id.tv_status);
        modeButton = findViewById(R.id.btn_mode);

        updateModeButton();
        modeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                currentProfile = currentProfile.next();
                prefs.edit().putInt(KEY_PROFILE_INDEX, currentProfile.ordinal()).apply();
                updateModeButton();
                statusText.setText("Switched to " + currentProfile.label);
                statusText.setTextColor(getColor(R.color.text_secondary));
            }
        });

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

    private void updateModeButton() {
        modeButton.setText(currentProfile.label + "  (tap to switch)");
    }

    private void bindButton(int viewId, final String label, final FanCodes.ButtonCode code) {
        View button = findViewById(viewId);
        if (button == null) return;

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                sendSignal(label, code);
            }
        });
    }

    private void sendSignal(String label, FanCodes.ButtonCode code) {
        int addrHi = (FanCodes.ACTIVA_ADDRESS >> 8) & 0xFF;
        int addrLo = FanCodes.ACTIVA_ADDRESS & 0xFF;
        int b0 = currentProfile.swapAddressBytes ? addrLo : addrHi;
        int b1 = currentProfile.swapAddressBytes ? addrHi : addrLo;
        int cmd = code.commandFor(currentProfile) & 0xFF;
        int invCmd = (~cmd) & 0xFF;
        int b2 = currentProfile.swapCmdInvert ? invCmd : cmd;
        int b3 = currentProfile.swapCmdInvert ? cmd : invCmd;

        boolean sent = irSender.sendNecSingleFrame(b0, b1, b2, b3, currentProfile.lsbFirst);

        if (sent) {
            statusText.setText(String.format("Sent %s (0x%02X%02X%02X%02X)", label, b0, b1, b2, b3));
            statusText.setTextColor(getColor(R.color.status_ok));
        } else {
            statusText.setText(R.string.status_no_ir);
            statusText.setTextColor(getColor(R.color.status_warn));
        }
    }
}
