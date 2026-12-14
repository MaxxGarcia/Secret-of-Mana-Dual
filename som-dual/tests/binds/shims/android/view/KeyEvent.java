package android.view;

/** The PC's stand-in for Android's KeyEvent: the key codes MainActivity.Binds names (Android's own values) and the two
 *  static methods it calls. */
public class KeyEvent {
    public static final int KEYCODE_DPAD_UP = 19, KEYCODE_DPAD_DOWN = 20, KEYCODE_DPAD_LEFT = 21, KEYCODE_DPAD_RIGHT = 22,
            KEYCODE_DPAD_CENTER = 23;
    public static final int KEYCODE_BUTTON_A = 96, KEYCODE_BUTTON_B = 97, KEYCODE_BUTTON_X = 99, KEYCODE_BUTTON_Y = 100,
            KEYCODE_BUTTON_L1 = 102, KEYCODE_BUTTON_R1 = 103, KEYCODE_BUTTON_L2 = 104, KEYCODE_BUTTON_R2 = 105,
            KEYCODE_BUTTON_THUMBL = 106, KEYCODE_BUTTON_THUMBR = 107, KEYCODE_BUTTON_START = 108, KEYCODE_BUTTON_SELECT = 109,
            KEYCODE_BUTTON_MODE = 110;
    public static final int KEYCODE_A = 29, KEYCODE_Q = 45, KEYCODE_S = 47, KEYCODE_W = 51, KEYCODE_X = 52, KEYCODE_Z = 54,
            KEYCODE_SHIFT_RIGHT = 60, KEYCODE_TAB = 61, KEYCODE_ENTER = 66, KEYCODE_ESCAPE = 111, KEYCODE_F5 = 135,
            KEYCODE_F7 = 137, KEYCODE_F1 = 131;
    public static boolean isGamepadButton(int k) { return (k >= 96 && k <= 110) || (k >= 188 && k <= 223); }
    public static String keyCodeToString(int k) { return "KEYCODE_" + k; }
}
