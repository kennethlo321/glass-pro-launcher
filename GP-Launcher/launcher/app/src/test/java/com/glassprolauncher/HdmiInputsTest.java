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

    /** The digits in a device's name aren't its port. */
    @Test public void renamedWithDigits() {
        assertEquals("1=PS5@x/HW2 2=HDMI 2@x/HW3 3=HDMI 3@x/HW4",
                shown(HdmiInputs.inputs(dir.getRoot(), tv("x/HW4", "HDMI 3", "x/HW3", "HDMI 2", "x/HW2", "PS5"))));
        assertEquals("1=HDMI 1@x/HW2 2=Apple TV 4K@x/HW3 3=HDMI 3@x/HW4",
                shown(HdmiInputs.inputs(dir.getRoot(), tv("x/HW4", "HDMI 3", "x/HW3", "Apple TV 4K", "x/HW2", "HDMI 1"))));
        assertEquals("1=Switch 2@x/HW2 2=PS1@x/HW3", // 2 and 1: every port has a number, and both are wrong
                shown(HdmiInputs.inputs(dir.getRoot(), tv("x/HW3", "PS1", "x/HW2", "Switch 2"))));
        assertEquals("1=HDMI 2.1@x/HW2 2=HDMI 4K@x/HW3",
                shown(HdmiInputs.inputs(dir.getRoot(), tv("x/HW3", "HDMI 4K", "x/HW2", "HDMI 2.1"))));
    }

    /** However the TV writes it, and with a port it keeps to itself: the numbers on the back of the TV stay. */
    @Test public void numbersAsTheTvWritesThem() {
        assertEquals("1=HDMI1@x/HW9 2=hdmi-2 (ARC)@x/HW3 4=HDMI 4 4K@x/HW5",
                shown(HdmiInputs.inputs(dir.getRoot(), tv("x/HW5", "HDMI 4 4K", "x/HW3", "hdmi-2 (ARC)", "x/HW9", "HDMI1"))));
    }

    /** Only a no from the TV itself hides it; up to 5.2.2 a slow TV was kept as works=false. */
    @Test public void onlyANoCounts() throws Exception {
        File files = dir.getRoot(), tried = new File(files, HdmiInputs.TRIED);
        HdmiInputs.setWorks(files, false);
        assertEquals("true", Store.readProperties(tried).getProperty("refused"));
        assertFalse(HdmiInputs.works(files));
        HdmiInputs.setWorks(files, true);
        assertNull(Store.readProperties(tried).getProperty("refused"));
        assertTrue(HdmiInputs.works(files));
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
