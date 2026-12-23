package com.glassprolauncher;

import static org.junit.Assert.*;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The TV's HDMI inputs: their order and names, and what the phone page may change. */
public class HdmiInputsTest {

    @Rule public final TemporaryFolder dir = new TemporaryFolder();

    private static Map<String, String> tv(String... idsAndLabels) {
        Map<String, String> out = new LinkedHashMap<>();
        for (int i = 0; i < idsAndLabels.length; i += 2) out.put(idsAndLabels[i], idsAndLabels[i + 1]);
        return out;
    }

    private static String shown(List<HdmiInputs.Input> inputs) {
        StringBuilder s = new StringBuilder();
        for (HdmiInputs.Input i : inputs) s.append(i.port).append('=').append(i.shown()).append('@').append(i.id).append(i.hidden ? "-" : "").append(' ');
        return s.toString().trim();
    }

    /** As a TCL Fire TV lists them. */
    private static final Map<String, String> FIRE_TV = tv("x/HW5", "HDMI 4", "x/HW3", "HDMI 2", "x/HW4", "HDMI 3", "x/HW2", "HDMI 1");

    @Test public void portsInOrder() {
        assertEquals("1=HDMI 1@x/HW2 2=HDMI 2@x/HW3 3=HDMI 3@x/HW4 4=HDMI 4@x/HW5", shown(HdmiInputs.inputs(dir.getRoot(), FIRE_TV)));
    }

    @Test public void renamedInTheTvsSettings() {
        assertEquals("1=PlayStation@x/HW9 2=HDMI 2@x/HW10", shown(HdmiInputs.inputs(dir.getRoot(), tv("x/HW10", "HDMI 2", "x/HW9", "PlayStation"))));
    }

    @Test public void sameNameForAll() {
        assertEquals("1=HDMI 1@x/HW1 2=HDMI 2@x/HW2", shown(HdmiInputs.inputs(dir.getRoot(), tv("x/HW2", "HDMI", "x/HW1", "HDMI"))));
    }

    @Test public void noInputsOnABox() {
        assertTrue(HdmiInputs.inputs(dir.getRoot(), tv()).isEmpty());
    }

    @Test public void namesAndHidden() throws Exception {
        File files = dir.getRoot();
        HdmiInputs.setName(files, 1, "Switch");
        assertTrue(HdmiInputs.setHidden(files, HdmiInputs.inputs(files, FIRE_TV), 2, true));
        assertEquals("1=Switch@x/HW2 2=HDMI 2@x/HW3- 3=HDMI 3@x/HW4 4=HDMI 4@x/HW5", shown(HdmiInputs.inputs(files, FIRE_TV)));
        HdmiInputs.setName(files, 1, "");
        assertTrue(HdmiInputs.setHidden(files, HdmiInputs.inputs(files, FIRE_TV), 2, false));
        assertEquals("1=HDMI 1@x/HW2 2=HDMI 2@x/HW3 3=HDMI 3@x/HW4 4=HDMI 4@x/HW5", shown(HdmiInputs.inputs(files, FIRE_TV)));
    }

    @Test public void lastOneStays() throws Exception {
        File files = dir.getRoot();
        Map<String, String> two = tv("x/HW1", "HDMI 1", "x/HW2", "HDMI 2");
        assertTrue(HdmiInputs.setHidden(files, HdmiInputs.inputs(files, two), 1, true));
        assertFalse(HdmiInputs.setHidden(files, HdmiInputs.inputs(files, two), 2, true));
        assertEquals("1=HDMI 1@x/HW1- 2=HDMI 2@x/HW2", shown(HdmiInputs.inputs(files, two)));
    }

    /** Never on the home screen before the TV has really opened one, or after it turned out not to. */
    @Test public void onlyAfterATryThatWorked() throws Exception {
        File files = dir.getRoot();
        HdmiInputs.setPlace(files, HdmiInputs.BLUETOOTH);
        assertEquals(HdmiInputs.OFF, HdmiInputs.place(files));
        HdmiInputs.setWorks(files, true);
        assertEquals(HdmiInputs.BLUETOOTH, HdmiInputs.place(files));
        HdmiInputs.setWorks(files, false);
        assertEquals(HdmiInputs.OFF, HdmiInputs.place(files));
        HdmiInputs.setWorks(files, true);
        HdmiInputs.setPlace(files, HdmiInputs.SHORTCUTS);
        assertEquals(HdmiInputs.SHORTCUTS, HdmiInputs.place(files));
        HdmiInputs.setPlace(files, "dock");
        assertEquals(HdmiInputs.OFF, HdmiInputs.place(files));
    }
}
