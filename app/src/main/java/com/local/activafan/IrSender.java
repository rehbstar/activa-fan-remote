package com.local.activafan;

import android.content.Context;
import android.hardware.ConsumerIrManager;

/**
 * Clean wrapper around Android's built-in ConsumerIrManager.
 * Sends a single 67-pulse 38kHz NEC frame (avoids long-pattern drops on OnePlus/Oplus IR HALs).
 */
public class IrSender {

    private static final int DEFAULT_NEC_FREQ = 38000;
    private static final int NEC_HEADER_MARK = 9000;
    private static final int NEC_HEADER_SPACE = 4500;
    private static final int NEC_BIT_MARK = 560;
    private static final int NEC_ONE_SPACE = 1690;
    private static final int NEC_ZERO_SPACE = 560;
    private static final int NEC_STOP_MARK = 560;

    private final ConsumerIrManager irManager;

    public IrSender(Context context) {
        this.irManager = (ConsumerIrManager) context.getSystemService(Context.CONSUMER_IR_SERVICE);
    }

    public boolean hasIrEmitter() {
        return irManager != null && irManager.hasIrEmitter();
    }

    /**
     * Send a raw IR signal as alternating ON/OFF durations in microseconds.
     */
    public boolean sendRaw(int frequencyHz, int[] pattern) {
        if (!hasIrEmitter() || pattern == null || pattern.length == 0) {
            return false;
        }
        irManager.transmit(frequencyHz, pattern);
        return true;
    }

    /**
     * Send a single standard 38kHz NEC frame (header + 32 bits + stop = 67 pulses).
     *
     * @param lsbFirst true for standard NEC LSB-first per byte, false for MSB-first per byte.
     */
    public boolean sendNecSingleFrame(int b0, int b1, int b2, int b3, boolean lsbFirst) {
        int[] bytes = new int[]{b0 & 0xFF, b1 & 0xFF, b2 & 0xFF, b3 & 0xFF};
        int[] pattern = new int[67];
        int idx = 0;

        pattern[idx++] = NEC_HEADER_MARK;
        pattern[idx++] = NEC_HEADER_SPACE;

        for (int b : bytes) {
            for (int i = 0; i < 8; i++) {
                int bitIdx = lsbFirst ? i : (7 - i);
                boolean isOne = ((b >> bitIdx) & 1) == 1;
                pattern[idx++] = NEC_BIT_MARK;
                pattern[idx++] = isOne ? NEC_ONE_SPACE : NEC_ZERO_SPACE;
            }
        }

        pattern[idx] = NEC_STOP_MARK;
        return sendRaw(DEFAULT_NEC_FREQ, pattern);
    }
}
