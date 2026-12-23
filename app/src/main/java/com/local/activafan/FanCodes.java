package com.local.activafan;

/**
 * Activa BLDC ceiling fan IR codes (Gracia, Energia, Apsara Series).
 * Source: Open-source selvakk2k/ha-bldc-fan-ir (custom_components/superfan_ir/ir.py)
 *
 * Protocol: 38kHz NEC, 16-bit address 0x5AA5 sent as [0x5A, 0xA5, cmd, ~cmd], LSB-first per byte.
 */
public final class FanCodes {

    private FanCodes() {}

    public static final int ACTIVA_ADDRESS = 0x5AA5;

    public enum Type {
        NEC_HIGH_FIRST,
        RAW
    }

    public static final class Signal {
        public final Type type;
        public final int frequencyHz;
        public final int address;
        public final int command;
        public final int[] rawPattern;

        private Signal(Type type, int frequencyHz, int address, int command, int[] rawPattern) {
            this.type = type;
            this.frequencyHz = frequencyHz;
            this.address = address;
            this.command = command;
            this.rawPattern = rawPattern;
        }

        public static Signal activa(int command8) {
            return new Signal(Type.NEC_HIGH_FIRST, 38000, ACTIVA_ADDRESS, command8, null);
        }

        public static Signal raw(int frequencyHz, int[] pattern) {
            return new Signal(Type.RAW, frequencyHz, 0, 0, pattern);
        }
    }

    // Active hardware-verified Activa BLDC codes from selvakk2k/ha-bldc-fan-ir (ir.py)
    public static final Signal POWER     = Signal.activa(0xEA);
    public static final Signal BOOST     = Signal.activa(0x62);
    public static final Signal SPEED_1   = Signal.activa(0x4A);
    public static final Signal SPEED_2   = Signal.activa(0xCA);
    public static final Signal SPEED_3   = Signal.activa(0x00);
    public static final Signal SPEED_4   = Signal.activa(0xBA);
    public static final Signal SPEED_5   = Signal.activa(0x18);
    public static final Signal SPEED_6   = Signal.activa(0xD8);
    public static final Signal NATURE    = Signal.activa(0x98);
    public static final Signal SMART     = Signal.activa(0xF8);
    public static final Signal LED       = Signal.activa(0x38);
    public static final Signal REVERSE   = Signal.activa(0x48);
    public static final Signal TIMER_OFF = Signal.activa(0xB8);
    public static final Signal TIMER_2H  = Signal.activa(0x78);
    public static final Signal TIMER_4H  = Signal.activa(0xF2);
    public static final Signal TIMER_8H  = Signal.activa(0x32);
}
