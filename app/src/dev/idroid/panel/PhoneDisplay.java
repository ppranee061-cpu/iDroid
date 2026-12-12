// SPDX-License-Identifier: GPL-3.0-or-later
package dev.idroid.panel;

/** The phone's logical size and the pixels drawn per point, fixed for one boot. */
final class PhoneDisplay {
    static final String PREFS = "phone-display", WIDTH = "points", SCALE = "scale";
    static final int[] WIDTHS = {320, 346, 390, 460, 520};
    // Conservative defaults for the experimental POCO performance profile.
    static final String FPS = "fps";
    static final int DEFAULT_FPS = 60, DEFAULT_SCALE = 2;
    static final int[] FPS_CHOICES = {30, 60, 90, 120, 0}; // 0 follows the system peak

    static int validatedFps(int requested) {
        for (int fps : FPS_CHOICES) if (fps == requested) return fps;
        return DEFAULT_FPS;
    }
    // Prefer a panel mode that presents each guest frame for a whole number of refreshes.
    static boolean cadenceMatches(float panelHz, int guestHz) {
        if (guestHz <= 0 || panelHz < guestHz - 1f) return false;
        int multiple = Math.max(1, Math.round(panelHz / guestHz));
        return Math.abs(panelHz - multiple * guestHz) <= 1f;
    }

    static boolean preferPanelRate(float candidate, float best, int hz) {
        if (best <= 0) return true;
        boolean enough = candidate >= hz - 1f, bestEnough = best >= hz - 1f;
        if (enough != bestEnough) return enough;
        boolean cadence = cadenceMatches(candidate, hz), bestCadence = cadenceMatches(best, hz);
        if (cadence != bestCadence) return cadence;
        return enough ? candidate < best : candidate > best;
    }

    // Presets are explicit user actions; they never overwrite saved settings at startup.
    // Each tuple is logical width, backing scale, guest FPS cap.
    static final int[][] PRESETS = {{346, 2, 60}, {390, 2, 60}, {346, 2, 120}, {320, 2, 30}};

    final int points, scale, width, height;

    PhoneDisplay(int requested, int quality) {
        int valid = 390;
        for (int w : WIDTHS) if (w == requested) valid = w;
        points = valid;
        scale = quality == 2 ? 2 : 3;
        width = points * scale;
        // Round in points first so both backing scales have the same layout and even pixels.
        height = 2 * Math.round(points * 422f / 390f) * scale;
    }

    String spec() { return mode() + "@" + scale; }

    PhoneDisplay effective(java.util.List<String> args) {
        int i = args.lastIndexOf("--phone-display");
        if (i < 0) return standard() ? null : this;
        if (i + 1 < args.size()) {
            for (int w : WIDTHS) for (int s = 2; s <= 3; s++) {
                PhoneDisplay candidate = new PhoneDisplay(w, s);
                if (candidate.spec().equals(args.get(i + 1))) return candidate;
            }
        }
        throw new IllegalArgumentException("Invalid --phone-display");
    }

    boolean standard() { return points == 390 && scale == 3; }
    String mode() { return width + "x" + height; }
}
