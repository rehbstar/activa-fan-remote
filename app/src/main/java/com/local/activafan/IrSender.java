package com.local.activafan;

import android.content.Context;
import android.hardware.ConsumerIrManager;

/**
 * Clean wrapper around Android's built-in ConsumerIrManager.
 * Sends 38kHz NEC infrared frames compatible with Activa BLDC fans.
 */
public class IrSender {

    private static final int DEFAULT_NEC_FREQ = 38000;
    private static final int NEC_HEADER_MARK = 9000;
    private static final int NEC_HEADER_SPACE = 4500;
    private static final int NEC_BIT_MARK = 560;
    private static final int NEC_ONE_SPACE = 1690;
    private static final int NEC_ZERO_SPACE = 560;
    private static final int NEC_STOP_MARK = 560;
    private static final int NEC_RPT_SPACE = 2250;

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
     * Send a 4-byte NEC frame [addrHi, addrLo, cmd, ~cmd], each byte transmitted LSB-first,
     * repeated twice with a trailing NEC repeat frame (matching Activa BLDC receiver specs).
     */
    public boolean sendNecBytes(int b0, int b1, int b2, int b3) {
        int[] bytes = new int[]{b0 & 0xFF, b1 & 0xFF, b2 & 0xFF, b3 & 0xFF};
        int repeats = 2;
        // Per frame: 2 (header) + 32*2 (bits) + 2 (stop + gap) = 68 ints
        // Repeat frame: 4 ints (header mark, rpt space, stop mark, trailing gap)
        int[] pattern = new int[repeats * 68 + 4];
        int idx = 0;

        for (int rep = 0; rep < repeats; rep++) {
            pattern[idx++] = NEC_HEADER_MARK;
            pattern[idx++] = NEC_HEADER_SPACE;

            for (int b : bytes) {
                for (int bitIdx = 0; bitIdx < 8; bitIdx++) {
                    boolean isOne = ((b >> bitIdx) & 1) == 1;
                    pattern[idx++] = NEC_BIT_MARK;
                    pattern[idx++] = isOne ? NEC_ONE_SPACE : NEC_ZERO_SPACE;
                }
            }

            pattern[idx++] = NEC_STOP_MARK;
            pattern[idx++] = (rep < repeats - 1) ? 42000 : 30000;
        }

        // Trailing NEC repeat frame for reliable receiver pickup
        pattern[idx++] = NEC_HEADER_MARK;
        pattern[idx++] = NEC_RPT_SPACE;
        pattern[idx++] = NEC_STOP_MARK;
        pattern[idx] = 30000;

        return sendRaw(DEFAULT_NEC_FREQ, pattern);
    }

    /**
     * Send an NEC command given 16-bit address (sent high byte then low byte) and 8-bit command.
     */
    public boolean sendNecAddrHighFirst(int address16, int command8) {
        int addrHi = (address16 >> 8) & 0xFF;
        int addrLo = address16 & 0xFF;
        int cmd = command8 & 0xFF;
        int invCmd = (~cmd) & 0xFF;
        return sendNecBytes(addrHi, addrLo, cmd, invCmd);
    }
}
