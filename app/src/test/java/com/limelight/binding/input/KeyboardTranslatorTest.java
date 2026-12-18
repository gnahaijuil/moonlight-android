package com.limelight.binding.input;

import android.view.InputDevice;
import android.view.KeyEvent;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

/**
 * 2026-12-18: Unit tests for KeyboardTranslator.KeyboardMapping bounds handling
 * when OEM physical keyboards report vendor keycodes above KeyEvent.getMaxKeyCode().
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {33})
public class KeyboardTranslatorTest {

    @Test
    public void keyboardMapping_ignoresOutOfRangeVendorKeycodes_withoutCrashing() {
        InputDevice mockDevice = Mockito.mock(InputDevice.class);
        when(mockDevice.getKeyCodeForKeyLocation(anyInt())).thenAnswer(invocation -> {
            int locationKeyCode = invocation.getArgument(0);
            if (locationKeyCode == KeyEvent.KEYCODE_VOLUME_MUTE) {
                // Reproduces Lenovo Yoga/Xiaoxin keyboard on Android 17 (LENOVO_VOLUME_MUTE = 501)
                return 501;
            }
            if (locationKeyCode == KeyEvent.KEYCODE_SEARCH) {
                return -1;
            }
            if (locationKeyCode == KeyEvent.KEYCODE_Q) {
                // Simulate AZERTY-style remapping of physical Q location to A
                return KeyEvent.KEYCODE_A;
            }
            return locationKeyCode;
        });

        KeyboardTranslator.KeyboardMapping mapping = new KeyboardTranslator.KeyboardMapping(mockDevice);

        // Standard remapped key works as expected
        assertEquals(KeyEvent.KEYCODE_Q, mapping.getQwertyKeyCodeForDeviceKeyCode(KeyEvent.KEYCODE_A));
        // Standard unmapped identity key works as expected
        assertEquals(KeyEvent.KEYCODE_W, mapping.getQwertyKeyCodeForDeviceKeyCode(KeyEvent.KEYCODE_W));
        // Out-of-bounds and negative lookups return KEYCODE_UNKNOWN safely
        assertEquals(KeyEvent.KEYCODE_UNKNOWN, mapping.getQwertyKeyCodeForDeviceKeyCode(501));
        assertEquals(KeyEvent.KEYCODE_UNKNOWN, mapping.getQwertyKeyCodeForDeviceKeyCode(-1));
        assertEquals(KeyEvent.KEYCODE_UNKNOWN, mapping.getQwertyKeyCodeForDeviceKeyCode(KeyEvent.getMaxKeyCode() + 1));
    }
}
