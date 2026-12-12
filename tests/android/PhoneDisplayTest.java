// SPDX-License-Identifier: GPL-3.0-or-later
package dev.idroid.panel;

public final class PhoneDisplayTest {
    public static void main(String[] args) {
        if (!new PhoneDisplay(-1, 0).standard()) throw new AssertionError();
        for (int fps : new int[]{0, 30, 60, 90, 120})
            if (PhoneDisplay.validatedFps(fps) != fps) throw new AssertionError(fps);
        if (PhoneDisplay.validatedFps(-1) != PhoneDisplay.DEFAULT_FPS ||
                PhoneDisplay.validatedFps(144) != PhoneDisplay.DEFAULT_FPS) throw new AssertionError();
        if (!PhoneDisplay.cadenceMatches(59.94f, 30) || !PhoneDisplay.cadenceMatches(120, 60)
                || PhoneDisplay.cadenceMatches(90, 60) || PhoneDisplay.cadenceMatches(40, 30))
            throw new AssertionError("cadence");
        if (!PhoneDisplay.preferPanelRate(120, 90, 60) || PhoneDisplay.preferPanelRate(90, 120, 60)
                || !PhoneDisplay.preferPanelRate(60, 90, 30) || !PhoneDisplay.preferPanelRate(60, 30, 60)
                || !PhoneDisplay.preferPanelRate(60, 120, 60)) throw new AssertionError("mode preference");
        if (!new PhoneDisplay(390, 3).mode().equals("1170x2532")) throw new AssertionError();
        if (!new PhoneDisplay(390, 2).mode().equals("780x1688")) throw new AssertionError();
        for (int[] p : PhoneDisplay.PRESETS) {
            PhoneDisplay d = new PhoneDisplay(p[0], p[1]);
            if (d.points != p[0] || d.scale != p[1] || PhoneDisplay.validatedFps(p[2]) != p[2])
                throw new AssertionError("invalid preset");
        }
        if (!new PhoneDisplay(346, 2).mode().equals("692x1496")) throw new AssertionError("smooth size");
        PhoneDisplay stock = new PhoneDisplay(390, 3);
        if (stock.effective(java.util.Collections.emptyList()) != null) throw new AssertionError();
        if (!stock.effective(java.util.Arrays.asList("--phone-display", stock.spec(),
                "--phone-display", "780x1688@2")).mode().equals("780x1688")) throw new AssertionError();
        try {
            stock.effective(java.util.Arrays.asList("--phone-display", "123x456@2"));
            throw new AssertionError();
        } catch (IllegalArgumentException expected) { }
        for (int w : PhoneDisplay.WIDTHS) {
            PhoneDisplay fast = new PhoneDisplay(w, 2), full = new PhoneDisplay(w, 3);
            if (fast.height * 3 != full.height * 2 || fast.width * 3 != full.width * 2
                    || full.height % 2 != 0 || full.width % 2 != 0) throw new AssertionError(w);
            for (PhoneDisplay p : new PhoneDisplay[]{fast, full})
                System.out.println(p.mode() + "@" + p.scale);
        }
    }
}
