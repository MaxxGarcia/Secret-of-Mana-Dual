package com.jack.somdual;

import android.view.KeyEvent;

/** CONTROLLER BUTTONS: the SELECT key clears the row that is waiting for a button; every other key binds. Runs
 *  MainActivity.Binds' own code (binds.sh cuts it out of the source). */
public class BindsTest {
    static int fails = 0, checks = 0;

    static void check(boolean ok, String what) {
        checks++;
        if (!ok) { fails++; System.out.println("FAIL  " + what); }
        else System.out.println("pass  " + what);
    }

    static int keysOn(Binds b, int idx) {
        int n = 0;
        for (int i = 0; i < b.map.size(); i++) if (b.map.valueAt(i) == idx) n++;
        return n;
    }

    static int keysOnCombo(Binds b, int c) {
        int n = 0;
        for (int i = 0; i < b.combo.size(); i++) if (b.combo.valueAt(i) == c) n++;
        return n;
    }

    static Binds fresh() { Binds b = new Binds(); b.defaults(); return b; }

    public static void main(String[] args) {
        final int PAD_SELECT = KeyEvent.KEYCODE_BUTTON_SELECT, KB_SELECT = KeyEvent.KEYCODE_SHIFT_RIGHT;

        // The setup the feature rests on: the defaults give SAVE, LOAD and FAST a pad key and a keyboard key each.
        Binds b = fresh();
        check(keysOn(b, Sfc.SAVE) == 2 && keysOn(b, Sfc.LOAD) == 2 && keysOn(b, Sfc.FAST) == 2,
                "defaults: SAVE, LOAD and FAST each have two keys (pad and keyboard)");

        // The reported bug: a row waiting for a button, the SELECT key pressed, the row must end up with no keys.
        for (int row : new int[] { Sfc.SAVE, Sfc.LOAD, Sfc.FAST, Sfc.MENU, Sfc.PANEL, 4 /* B */ }) {
            b = fresh();
            int before = b.map.size(), had = keysOn(b, row);
            b.applyRebind(PAD_SELECT, row);
            check(keysOn(b, row) == 0, Sfc.BUTTON_NAMES[row] + ": the pad's SELECT key leaves the row with no keys");
            check(b.map.size() == before - had, Sfc.BUTTON_NAMES[row] + ": only that row's keys went");
            check(b.button(PAD_SELECT) == Sfc.SELECT_IDX, Sfc.BUTTON_NAMES[row] + ": the SELECT key is still SELECT");
        }
        b = fresh();
        b.applyRebind(KB_SELECT, Sfc.SAVE);
        check(keysOn(b, Sfc.SAVE) == 0, "SAVE: the keyboard's SELECT key (right shift) clears the row too, pad key and all");
        check(b.button(KeyEvent.KEYCODE_BUTTON_L2) == -1 && b.button(KeyEvent.KEYCODE_F5) == -1, "SAVE: L2 and F5 are unbound");

        // SELECT's own row takes its key as a plain bind: it can't clear itself.
        b = fresh();
        int before = b.map.size();
        b.applyRebind(PAD_SELECT, Sfc.SELECT_IDX);
        check(b.map.size() == before && b.button(PAD_SELECT) == Sfc.SELECT_IDX && keysOn(b, Sfc.SELECT_IDX) == 2,
                "SELECT row: the SELECT key changes nothing");

        // Every other key still binds, as before.
        b = fresh();
        b.applyRebind(KeyEvent.KEYCODE_BUTTON_L1, Sfc.SAVE);
        check(b.button(KeyEvent.KEYCODE_BUTTON_L1) == Sfc.SAVE, "another key binds the row, as before");
        check(keysOn(b, Sfc.SAVE) == 2 && b.button(KeyEvent.KEYCODE_BUTTON_L2) == 8,
                "...and swaps with the key it took, as before (L1 and L2 trade places)");
        b = fresh();
        b.applyRebind(KeyEvent.KEYCODE_F1, Sfc.SAVE);   // not bound to anything
        check(b.button(KeyEvent.KEYCODE_F1) == Sfc.SAVE, "a key bound to nothing binds, never clears");

        // A cleared row can be bound again.
        b = fresh();
        b.applyRebind(PAD_SELECT, Sfc.SAVE);
        b.applyRebind(KeyEvent.KEYCODE_BUTTON_L2, Sfc.SAVE);
        check(b.button(KeyEvent.KEYCODE_BUTTON_L2) == Sfc.SAVE && keysOn(b, Sfc.SAVE) == 1, "a cleared row binds a new key");

        // "The key bound to SELECT" follows the bindings: a key that is not SELECT any more binds, one that is clears.
        b = fresh();
        b.applyRebind(KeyEvent.KEYCODE_BUTTON_R1, Sfc.SELECT_IDX);              // R1 is SELECT too now
        b.applyRebind(KeyEvent.KEYCODE_BUTTON_R1, Sfc.LOAD);
        check(keysOn(b, Sfc.LOAD) == 0, "a key newly bound to SELECT (R1) clears");
        b = fresh();
        b.assign(PAD_SELECT, Sfc.FAST);                                         // the pad's SELECT key is FAST now (the keyboard's stays SELECT)
        b.applyRebind(PAD_SELECT, Sfc.LOAD);
        check(b.button(PAD_SELECT) == Sfc.LOAD, "a key that is no longer SELECT binds, it doesn't clear");
        b = fresh();
        b.assign(PAD_SELECT, Sfc.FAST);
        b.applyRebind(KB_SELECT, Sfc.LOAD);
        check(keysOn(b, Sfc.LOAD) == 0, "the keyboard key that is still SELECT clears");

        // The combos (CONTROLLER BUTTONS, under COMBOS).
        b = fresh();
        b.applyRebind(PAD_SELECT, Sfc.COMBO_FIRST + Sfc.C_REWIND);
        check(keysOnCombo(b, Sfc.C_REWIND) == 0, "REWIND combo: cleared");
        check(keysOnCombo(b, Sfc.C_SAVE1) == 1 && keysOnCombo(b, Sfc.C_LOAD1) == 1 && keysOnCombo(b, Sfc.C_FAST) == 1,
                "REWIND combo: the other combos stay");
        check(b.hotkey == KeyEvent.KEYCODE_BUTTON_THUMBL, "REWIND combo: the COMBO KEY stays");
        b.applyRebind(KeyEvent.KEYCODE_BUTTON_Y, Sfc.COMBO_FIRST + Sfc.C_REWIND);
        check(b.comboOf(KeyEvent.KEYCODE_BUTTON_Y) == Sfc.C_REWIND, "REWIND combo: a new key binds again");

        // The COMBO KEY: cleared it turns every combo off, and they come back with a new one.
        b = fresh();
        b.applyRebind(PAD_SELECT, Sfc.COMBO_KEY);
        check(b.hotkey == Binds.NO_KEY, "COMBO KEY: cleared");
        check(keysOnCombo(b, Sfc.C_SAVE1) == 1, "COMBO KEY: the combos are kept");
        b.applyRebind(KeyEvent.KEYCODE_BUTTON_Y, Sfc.COMBO_FIRST + Sfc.C_REWIND);
        check(keysOnCombo(b, Sfc.C_REWIND) == 1 && b.hotkey == Binds.NO_KEY,
                "COMBO KEY cleared: a combo key set now is kept, and nothing is the COMBO KEY");
        check(b.comboOf(KeyEvent.KEYCODE_BUTTON_L1) == Sfc.C_SAVE1,
                "COMBO KEY cleared: no key can be held as it (the hotkey is -1, no key code is)");
        b.applyRebind(KeyEvent.KEYCODE_BUTTON_THUMBL, Sfc.COMBO_KEY);
        check(b.hotkey == KeyEvent.KEYCODE_BUTTON_THUMBL && b.comboOf(KeyEvent.KEYCODE_BUTTON_L1) == Sfc.C_SAVE1,
                "COMBO KEY set again: the kept combos work");

        System.out.println(fails == 0 ? "ALL " + checks + " PASS" : fails + " of " + checks + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }
}
