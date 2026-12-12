// SPDX-License-Identifier: GPL-3.0-or-later
package dev.idroid.panel;
public final class BootStatsTest {
    public static void main(String[] args) {
        BootStats s = new BootStats(1000, 0);
        for (int i = 1; i <= 5; i++) s.sample(1000 + i * 100, i * 6);
        if (s.fps != 60 || s.sampled != 1500 || s.first != 1100 || s.last != 1500)
            throw new AssertionError("short sampling");
        s.sample(2000, 30);
        if (s.fps != 0 || s.last != 1500) throw new AssertionError("idle");
        s.sample(2100, 1);
        if (s.fps != -1) throw new AssertionError("reset");
        s.sample(2600, 16);
        if (s.fps != 30) throw new AssertionError("after reset");
        s.resume(3000, 20);
        if (s.fps != -1) throw new AssertionError("resume");
    }
}
