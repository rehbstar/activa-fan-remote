package com.local.activafan;

/**
 * Activa BLDC ceiling fan IR codes (Gracia, Energia, Apsara Series).
 * Source: Open-source selvakk2k/ha-bldc-fan-ir (both ir.py and CODES.md sets).
 */
public final class FanCodes {

    private FanCodes() {}

    public static final int ACTIVA_ADDRESS = 0x5AA5;

    /**
     * Four encoding combinations so you can find the exact one your fan responds to
     * right on your phone without rebuilding the APK.
     */
    public enum Profile {
        IRPY_5AA5("Mode 1: A · 5A-A5", false, false),
        IRPY_A55A("Mode 2: A · A5-5A", false, true),
        DOCS_5AA5("Mode 3: B · 5A-A5", true, false),
        DOCS_A55A("Mode 4: B · A5-5A", true, true);

        public final String label;
        public final boolean useAltCodes;
        public final boolean swapAddressBytes;

        Profile(String label, boolean useAltCodes, boolean swapAddressBytes) {
            this.label = label;
            this.useAltCodes = useAltCodes;
            this.swapAddressBytes = swapAddressBytes;
        }

        public Profile next() {
            Profile[] all = values();
            return all[(ordinal() + 1) % all.length];
        }
    }

    public static final class ButtonCode {
        public final int primaryCmd; // from ir.py
        public final int altCmd;     // from CODES.md (-1 if not listed)

        public ButtonCode(int primaryCmd, int altCmd) {
            this.primaryCmd = primaryCmd;
            this.altCmd = altCmd;
        }

        public int commandFor(Profile profile) {
            if (profile.useAltCodes && altCmd >= 0) {
                return altCmd;
            }
            return primaryCmd;
        }
    }

    // Primary: selvakk2k/ha-bldc-fan-ir/custom_components/superfan_ir/ir.py
    // Alt:     selvakk2k/ha-bldc-fan-ir/CODES.md
    public static final ButtonCode POWER     = new ButtonCode(0xEA, 0x01);
    public static final ButtonCode BOOST     = new ButtonCode(0x62, 0x07);
    public static final ButtonCode SPEED_1   = new ButtonCode(0x4A, 0x02);
    public static final ButtonCode SPEED_2   = new ButtonCode(0xCA, 0x03);
    public static final ButtonCode SPEED_3   = new ButtonCode(0x00, 0x04);
    public static final ButtonCode SPEED_4   = new ButtonCode(0xBA, 0x05);
    public static final ButtonCode SPEED_5   = new ButtonCode(0x18, 0x06);
    public static final ButtonCode SPEED_6   = new ButtonCode(0xD8, 0x07);
    public static final ButtonCode NATURE    = new ButtonCode(0x98, 0x08);
    public static final ButtonCode SMART     = new ButtonCode(0xF8, 0x09);
    public static final ButtonCode LED       = new ButtonCode(0x38, 0x0A);
    public static final ButtonCode REVERSE   = new ButtonCode(0x48, 0x0F);
    public static final ButtonCode TIMER_OFF = new ButtonCode(0xB8, -1);
    public static final ButtonCode TIMER_2H  = new ButtonCode(0x78, 0x0C);
    public static final ButtonCode TIMER_4H  = new ButtonCode(0xF2, 0x0D);
    public static final ButtonCode TIMER_8H  = new ButtonCode(0x32, 0x0E);
}
