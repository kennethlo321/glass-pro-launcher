package com.glassprolauncher;

import android.content.Context;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.os.Build;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The TV's own HDMI ports, on a button in place of Wi-Fi, Bluetooth or Shortcuts (chosen on the phone page) and shown in
 * Glass Pro Launcher's own screen (HdmiActivity).
 *
 * TV boxes and sticks have no HDMI inputs, so there it's never offered. A TV that lists its ports still may not let
 * another app show them, so the phone page only switches this on after one has really been opened (HdmiActivity.test).
 * No dots for what's plugged in: TVs report that differently, and a console that is off looks like an empty port.
 *
 * Two files, one writer each, and neither goes into a backup (another TV has other things plugged in):
 * TRIED by the home screen's process, CHOICES by the phone page (where it goes, names, hidden ports).
 */
final class HdmiInputs {

    static final String TRIED = "hdmi_tried.properties", CHOICES = "hdmi.properties";
    static final String OFF = "off", WIFI = "wifi", BLUETOOTH = "bluetooth", SHORTCUTS = "shortcuts";
    private static final int MAX_PORT = 9;

    static final class Input {
        final int port;
        /** Android's id for it (HdmiActivity shows it by this). */
        final String id;
        /** The TV's own name for it ("HDMI 1", or what it was renamed to in the TV's settings). */
        final String label;
        /** The name given on the phone page, or "". */
        final String name;
        final boolean hidden;

        Input(int port, String id, String label, String name, boolean hidden) {
            this.port = port;
            this.id = id;
            this.label = label;
            this.name = name;
            this.hidden = hidden;
        }

        String shown() {
            return name.isEmpty() ? label : name;
        }
    }

    // ---------------------------------------------------------------- does this TV have them

    /** The HDMI ports the TV lists: input id → its name. Empty on a box or stick. */
    static Map<String, String> listed(Context context) {
        Map<String, String> out = new LinkedHashMap<>();
        try {
            TvInputManager tim = (TvInputManager) context.getSystemService(Context.TV_INPUT_SERVICE);
            List<TvInputInfo> all = tim == null ? null : tim.getTvInputList();
            if (all == null) return out;
            for (TvInputInfo info : all) {
                // A console on HDMI-CEC is listed as well, under the port it's plugged into: the port is enough
                if (info.getType() != TvInputInfo.TYPE_HDMI || !info.isPassthroughInput() || info.getParentId() != null) continue;
                out.put(info.getId(), label(context, info));
            }
        } catch (RuntimeException ignored) { // no TV input service here, or it's not for us
        }
        return out;
    }

    private static String label(Context context, TvInputInfo info) {
        try {
            CharSequence custom = info.loadCustomLabel(context);
            if (custom != null && custom.toString().trim().length() > 0) return custom.toString().trim();
        } catch (RuntimeException ignored) { // newer Android keeps those names to itself
        }
        try {
            CharSequence label = info.loadLabel(context);
            return label == null ? "" : label.toString().trim();
        } catch (RuntimeException e) {
            return "";
        }
    }

    /**
     * Whether the phone page has it at all: the TV has HDMI ports, and no try has shown that it keeps them to itself
     * (asked again after a system update). Already in use: always, so it can be put back.
     */
    static boolean offered(Context context) {
        File files = context.getFilesDir();
        if (!OFF.equals(place(files))) return true;
        Properties tried = Store.readProperties(new File(files, TRIED));
        if ("true".equals(tried.getProperty("refused")) && Build.FINGERPRINT.equals(tried.getProperty("build"))) return false;
        return !listed(context).isEmpty();
    }

    /**
     * What the TV said to a try (HdmiActivity.test). Home screen's process only. "refused" is a no from the TV itself:
     * up to 5.2.2 a TV that was only slow was kept as works=false too, so that alone doesn't count.
     */
    static void setWorks(File files, boolean works) throws IOException {
        Properties p = new Properties();
        p.setProperty("works", String.valueOf(works));
        if (!works) p.setProperty("refused", "true");
        p.setProperty("build", String.valueOf(Build.FINGERPRINT));
        Store.writeProperties(new File(files, TRIED), p);
    }

    /** A try on this TV has worked. */
    static boolean works(File files) {
        return "true".equals(Store.readProperties(new File(files, TRIED)).getProperty("works"));
    }

    // ---------------------------------------------------------------- what was chosen on the phone page

    /** Which button shows the inputs: OFF (none), WIFI, BLUETOOTH or SHORTCUTS. */
    static String place(File files) {
        String place = Store.readProperties(new File(files, CHOICES)).getProperty("place", OFF);
        return isPlace(place) && works(files) ? place : OFF;
    }

    static boolean isPlace(String place) {
        return OFF.equals(place) || WIFI.equals(place) || BLUETOOTH.equals(place) || SHORTCUTS.equals(place);
    }

    static void setPlace(File files, String place) throws IOException {
        set(files, "place", place);
    }

    /** An empty name goes back to the TV's own. */
    static void setName(File files, int port, String name) throws IOException {
        set(files, "name." + port, name);
    }

    /** False: it's the last one still shown. */
    static boolean setHidden(File files, List<Input> inputs, int port, boolean hidden) throws IOException {
        int others = 0;
        for (Input i : inputs) if (i.port != port && !i.hidden) others++;
        if (hidden && others == 0) return false;
        set(files, "hidden." + port, String.valueOf(hidden));
        return true;
    }

    private static void set(File files, String key, String value) throws IOException {
        File f = new File(files, CHOICES);
        Properties p = Store.readProperties(f);
        p.setProperty(key, value);
        Store.writeProperties(f, p);
    }

    /** Every port, in the order of their numbers. */
    static List<Input> inputs(Context context) {
        return inputs(context.getFilesDir(), listed(context));
    }

    static List<Input> inputs(File files, Map<String, String> listed) {
        Properties chosen = Store.readProperties(new File(files, CHOICES));
        // A TV that calls every port the same: their numbers instead
        boolean same = new HashSet<>(listed.values()).size() < listed.size();
        List<Input> out = new ArrayList<>();
        for (Map.Entry<Integer, String> e : numbered(listed).entrySet()) {
            int port = e.getKey();
            String label = listed.get(e.getValue());
            if (label.isEmpty() || same) label = "HDMI " + port;
            out.add(new Input(port, e.getValue(), label, chosen.getProperty("name." + port, "").trim(),
                    "true".equals(chosen.getProperty("hidden." + port))));
        }
        return out;
    }

    /** "HDMI 2", "HDMI2", "HDMI-2 (ARC)"; not the number in "PS5", "Switch 2", "HDMI 2.1" or "HDMI 4K". */
    private static final Pattern NUMBER = Pattern.compile("HDMI[\\s_-]*([1-9])(?![\\dK]|\\.\\d)", Pattern.CASE_INSENSITIVE);

    /**
     * Port number → input id. The TV lists them in any order (4, 2, 3, 1 on a Fire TV): by the number after
     * HDMI in their names; where a name has none (renamed in the TV's settings) or two have the same, by their ids, which
     * count up with the ports.
     */
    private static Map<Integer, String> numbered(Map<String, String> listed) {
        TreeMap<Integer, String> out = new TreeMap<>();
        for (Map.Entry<String, String> e : listed.entrySet()) {
            Matcher m = NUMBER.matcher(e.getValue());
            if (!m.find() || out.put(Integer.parseInt(m.group(1)), e.getKey()) != null) {
                out.clear();
                break;
            }
        }
        if (!out.isEmpty()) return out;
        List<String> ids = new ArrayList<>(listed.keySet());
        ids.sort((a, b) -> a.length() != b.length() ? a.length() - b.length() : a.compareTo(b)); // HW9 before HW10
        for (int i = 0; i < ids.size() && i < MAX_PORT; i++) out.put(i + 1, ids.get(i));
        return out;
    }

    private HdmiInputs() {}
}
