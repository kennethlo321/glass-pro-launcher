package com.glassprolauncher;

import android.content.Context;
import android.graphics.Typeface;
import android.util.SparseArray;

/** The clocks' digits are in Outfit, everything else in the TV's own font, which has the letters of every language. */
final class Fonts {
    /** Outfit (SIL OFL 1.1), any weight from 100 to 900. The file holds only 0-9, ":" and the space (OFL.txt says so). */
    private static final SparseArray<Typeface> CACHE = new SparseArray<>();

    static Typeface outfit(Context context, int weight) {
        Typeface t = CACHE.get(weight);
        if (t == null) {
            if (android.os.Build.VERSION.SDK_INT >= 26) {
                t = new Typeface.Builder(context.getAssets(), "fonts/Outfit.ttf")
                        .setFontVariationSettings("'wght' " + weight)
                        .build();
            } else {
                // Fire OS 6 (API 25) can't set variable-font axes: use the file's default
                // instance, with fake bold for heavy weights.
                Typeface base = Typeface.createFromAsset(context.getAssets(), "fonts/Outfit.ttf");
                t = Typeface.create(base, weight >= 600 ? Typeface.BOLD : Typeface.NORMAL);
            }
            CACHE.put(weight, t);
        }
        return t;
    }

    /** The TV's own font. Android 7 and 8 only have it in a few named weights. */
    static Typeface system(int weight) {
        if (android.os.Build.VERSION.SDK_INT >= 28) return Typeface.create(Typeface.SANS_SERIF, weight, false);
        return Typeface.create(weight <= 300 ? "sans-serif-light" : weight >= 500 ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL);
    }

    private Fonts() {}
}
