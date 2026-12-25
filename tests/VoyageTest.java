package com.jeremykenedy.heartvoyage;

import java.util.Arrays;
import java.util.Random;

public final class VoyageTest {
  private static void check(boolean condition) {
    if (!condition) throw new AssertionError();
  }

  public static void main(String[] args) {
    String[] values = new String[VoyageOptions.SCHEMA.length];
    for (int row = 0; row < values.length; row++) values[row] = VoyageOptions.SCHEMA[row][2];
    VoyageOptions defaults = new VoyageOptions(values, new Random(1), false);
    check(
        defaults.palette == 0
            && defaults.density == 1
            && defaults.speed == 1
            && defaults.brightness == 1);
    check(!VoyageOptions.supported(null, "random"));
    check(!VoyageOptions.supported("palette", null));
    check(!VoyageOptions.supported("palette", "invalid"));
    check(!VoyageOptions.supported("randomize_all", "random"));
    check(VoyageOptions.supported("randomize_all", "true"));
    check(VoyageOptions.supported("randomize_all", "false"));
    for (int row = 0; row < values.length; row++) {
      String[] spec = VoyageOptions.SCHEMA[row];
      check(VoyageOptions.row(spec[0]) == row);
      for (int option = 3; option < spec.length; option++) {
        values[row] = spec[option];
        check(VoyageOptions.supported(spec[0], values[row]));
        VoyageOptions resolved = new VoyageOptions(values, new Random(1), false);
        check(resolved.speed > 0 && resolved.brightness > 0);
      }
      values[row] = null;
      VoyageOptions fallback = new VoyageOptions(values, new Random(1), false);
      check(fallback.speed > 0);
      values[row] = spec[2];
      check(VoyageOptions.supported(spec[0], "random"));
    }
    Arrays.fill(values, "random");

    values[4] = "on";
    values[5] = VoyageOptions.SCHEMA[5][4];
    VoyageOptions custom = new VoyageOptions(values, new Random(0), false);
    check(custom.sparks && !custom.curved);
    values[4] = "off";
    values[5] = VoyageOptions.SCHEMA[5][3];
    custom = new VoyageOptions(values, new Random(0), false);
    check(!custom.sparks && custom.curved);
    boolean slow = false, fast = false;
    for (int seed = 0; seed < 100; seed++) {
      VoyageOptions opts = new VoyageOptions(values, new Random(seed * 73), seed % 2 == 0);
      check(opts.palette >= 0 && opts.palette <= 2 && opts.density >= 0 && opts.density <= 2);
      slow |= opts.speed < 1;
      fast |= opts.speed > 1;
    }
    check(slow && fast);
    values[0] = "invalid";
    check(new VoyageOptions(values, new Random(5), false).palette == 0);
  }
}
