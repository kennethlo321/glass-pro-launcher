package com.glassprolauncher;

import static org.junit.Assert.*;

import org.json.JSONObject;
import org.junit.Test;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilderFactory;

/** Every language has every text, with the same placeholders: the TV's strings and the phone page's. */
public class TranslationsTest {

    private static final File RES = new File("src/main/res");
    private static final File I18N = new File("src/main/assets/web/i18n.json");
    private static final String[] LANGS = Arrays.stream(Lang.LANGUAGES).map(l -> l[0]).toArray(String[]::new);

    /** The res folder of a language tag. Android still calls Indonesian "in". */
    private static File folder(String tag) {
        String d = tag.equals("en") ? "values" : tag.equals("id") ? "values-in" : "values-" + tag.replace("-", "-r");
        return new File(RES, d);
    }

    private static Map<String, String> strings(File xml) throws Exception {
        Map<String, String> out = new LinkedHashMap<>();
        NodeList list = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml).getElementsByTagName("string");
        for (int i = 0; i < list.getLength(); i++) {
            Element e = (Element) list.item(i);
            if ("false".equals(e.getAttribute("translatable"))) continue;
            out.put(e.getAttribute("name"), e.getTextContent());
        }
        return out;
    }

    private static TreeSet<String> placeholders(String s, Pattern p) {
        TreeSet<String> out = new TreeSet<>();
        Matcher m = p.matcher(s);
        while (m.find()) out.add(m.group());
        return out;
    }

    @Test public void tvStringsComplete() throws Exception {
        Map<String, String> base = strings(new File(RES, "values/strings.xml"));
        Pattern format = Pattern.compile("%(\\d\\$)?[sd]");
        File[] dirs = RES.listFiles((d, n) -> n.startsWith("values-") && new File(d, n + "/strings.xml").isFile());
        assertNotNull(dirs);
        assertEquals(LANGS.length - 1, dirs.length);
        for (String lang : LANGS) assertTrue(lang, new File(folder(lang), "strings.xml").isFile());
        List<String> problems = new ArrayList<>();
        for (File dir : dirs) {
            Map<String, String> t = strings(new File(dir, "strings.xml"));
            for (Map.Entry<String, String> e : base.entrySet()) {
                String v = t.get(e.getKey());
                if (v == null) {
                    problems.add(dir.getName() + ": missing " + e.getKey());
                } else if (!placeholders(v, format).equals(placeholders(e.getValue(), format))) {
                    problems.add(dir.getName() + ": placeholders differ in " + e.getKey());
                }
            }
        }
        assertTrue(String.join("\n", problems), problems.isEmpty());
    }

    @Test public void phonePageComplete() throws Exception {
        JSONObject all = new JSONObject(new String(Files.readAllBytes(I18N.toPath()), StandardCharsets.UTF_8));
        JSONObject en = all.getJSONObject("en");
        Pattern brace = Pattern.compile("\\{[a-z]+\\}");
        List<String> problems = new ArrayList<>();
        for (String lang : LANGS) {
            if (!all.has(lang)) {
                problems.add("missing language " + lang);
                continue;
            }
            JSONObject t = all.getJSONObject(lang);
            for (Iterator<String> it = en.keys(); it.hasNext(); ) {
                String k = it.next();
                if (!t.has(k)) {
                    problems.add(lang + ": missing " + k);
                    continue;
                }
                String v = t.getString(k);
                if (v.trim().isEmpty()) problems.add(lang + ": empty " + k);
                if (!placeholders(v, brace).equals(placeholders(en.getString(k), brace))) {
                    problems.add(lang + ": placeholders differ in " + k);
                }
            }
            for (Iterator<String> it = t.keys(); it.hasNext(); ) {
                String k = it.next();
                if (!en.has(k)) problems.add(lang + ": extra " + k);
            }
        }
        assertTrue(String.join("\n", problems), problems.isEmpty());
    }

    /** The TV's Disconnect button and the phone page's say the same thing. */
    @Test public void disconnectMatchesPhonePage() throws Exception {
        JSONObject all = new JSONObject(new String(Files.readAllBytes(I18N.toPath()), StandardCharsets.UTF_8));
        String key = null;
        for (Iterator<String> it = all.getJSONObject("en").keys(); it.hasNext(); ) {
            String k = it.next();
            if (all.getJSONObject("en").getString(k).equals("Disconnect phone")) key = k;
        }
        if (key == null) return; // the page has no such button
        for (String lang : LANGS) {
            String tv = strings(new File(folder(lang), "strings.xml")).get("qr_disconnect");
            assertEquals(lang, all.getJSONObject(lang).getString(key), tv);
        }
    }

    /** The first setup and the phone page's Help are kept in code, where a missing language would quietly show English. */
    @Test public void setupTextsComplete() throws Exception {
        String js = new String(Files.readAllBytes(new File("src/main/assets/web/app.js").toPath()), StandardCharsets.UTF_8);
        String home = new String(Files.readAllBytes(new File("src/main/java/com/glassprolauncher/HomeActivity.java").toPath()), StandardCharsets.UTF_8);
        String flow = new String(Files.readAllBytes(new File("src/main/java/com/glassprolauncher/WelcomeFlow.java").toPath()), StandardCharsets.UTF_8);
        TreeSet<String> texts = new TreeSet<>();
        for (String lang : LANGS) {
            assertTrue(lang + ": the picker's line", home.contains("greetings.put(\"" + lang + "\""));
            assertTrue(lang + ": Help", js.contains("'" + lang + "': {\n") || js.contains("'" + lang + "': {\r\n")
                    || js.contains("\n      " + lang + ": {"));
            assertTrue(lang + ": same welcome text as another", texts.add(WelcomeFlow.text(lang)));
            // direct button, pairing button, text, what changes without the pairing code, one ADB connection
            if (!lang.equals("en")) assertEquals(lang, 6, flow.split(Pattern.quote("case \"" + lang + "\": return"), -1).length);
        }
    }

    /** TVs older than Android 11 have no pairing codes: their welcome doesn't send anyone to one. */
    @Test public void welcomeWithoutPairing() throws Exception {
        JSONObject all = new JSONObject(new String(Files.readAllBytes(new File("src/main/assets/web/i18n.json").toPath()), StandardCharsets.UTF_8));
        for (String lang : LANGS) {
            String[] full = WelcomeFlow.text(lang).split("\n\n");
            String old = WelcomeFlow.textWithoutPairing(lang, false), six = WelcomeFlow.textWithoutPairing(lang, true);
            assertEquals(lang, 7, full.length);
            assertEquals(lang, 5, old.split("\n\n").length);
            assertTrue(lang + ": pairing again", full[6].contains(WelcomeFlow.withoutPairing(lang)[1]));
            assertFalse(lang + ": pairing again", old.contains(WelcomeFlow.withoutPairing(lang)[1]));
            assertFalse(lang + ": the pairing code", old.contains(full[3].split("\n")[0]) || old.contains(full[4]));
            assertFalse(lang + ": Help is for the pairing code", old.contains(all.getJSONObject(lang).getString("adb_pair_title")));
            assertEquals(lang + ": steps of the direct connection", 4, old.split("\n\n")[2].split("\n- ").length - 1);
            assertTrue(lang + ": the permissions", old.contains(full[5]));
            // Fire OS 6 lets one ADB connection in at a time: said at the end of the first step, and only there
            assertEquals(lang, old, six.replace("\n- " + WelcomeFlow.oneConnection(lang), ""));
            assertTrue(lang + ": one ADB connection", six.split("\n\n")[1].endsWith(WelcomeFlow.oneConnection(lang)));
            assertTrue(lang, WelcomeFlow.oneConnection(lang).contains("Fire OS 6") && WelcomeFlow.oneConnection(lang).contains("Home Assistant"));
            if (!lang.equals("en")) assertNotEquals(lang + ": translated", WelcomeFlow.oneConnection("en"), WelcomeFlow.oneConnection(lang));
        }
    }

    /** Texts that send people to a button or a menu name it as it's written there. */
    @Test public void buttonsNamedAsWritten() throws Exception {
        JSONObject all = new JSONObject(new String(Files.readAllBytes(new File("src/main/assets/web/i18n.json").toPath()), StandardCharsets.UTF_8));
        String js = new String(Files.readAllBytes(new File("src/main/assets/web/app.js").toPath()), StandardCharsets.UTF_8).replace("\\'", "'");
        for (String lang : LANGS) {
            JSONObject web = all.getJSONObject(lang);
            Map<String, String> tv = strings(new File(folder(lang), "strings.xml"));
            tv.replaceAll((key, text) -> text.replaceAll("^\"|\"$", "").replace("\\'", "'"));
            // the order of the apps waits for Done; the other changes don't
            assertTrue(lang + ": reorder_hint", web.getString("reorder_hint").contains(web.getString("done")));
            assertTrue(lang + ": gh_off", web.getString("gh_off").contains(web.getString("gh_check")));
            if (!lang.equals("en")) assertNotEquals(lang + ": times on a widget", Cards.units("en")[3], Cards.units(lang)[3]);
            assertEquals(lang, web.getString("adb_setup"), tv.get("adb_setup_again"));
            assertEquals(lang, web.getString("updates_check"), tv.get("updates_check_now"));
            assertTrue(lang + ": Settings › Updates",
                    tv.get("notice_update_available").contains(tv.get("menu_updates").replace("›", "").trim()));
            for (String key : new String[]{"adb_setup", "adb_setup_first", "adb_pair_btn"})
                assertTrue(lang + ": Help names " + key, js.contains(web.getString(key)));
            assertTrue(lang + ": welcome names Help", WelcomeFlow.text(lang).contains(web.getString("adb_help_btn")));
        }
    }

    /** English and Chinese first, then each script by name: a new language goes in its place, not at the end. */
    @Test public void languagesInOrder() {
        assertEquals("en,zh-TW,zh-CN", String.join(",", Arrays.copyOf(LANGS, 3)));
        java.text.Collator byName = java.text.Collator.getInstance(java.util.Locale.ROOT);
        for (int i = 4; i < Lang.LANGUAGES.length; i++) {
            String a = Lang.LANGUAGES[i - 1][1], b = Lang.LANGUAGES[i][1];
            if (Character.UnicodeScript.of(a.charAt(0)) != Character.UnicodeScript.of(b.charAt(0))) continue;
            assertTrue(a + " before " + b, byName.compare(a, b) < 0);
        }
    }

    /** Debloat TV confirmation strings match the phone page title, no unused debloat keys, no "您" in Chinese, and consistent terminology. */
    @Test public void debloatStringsConsistent() throws Exception {
        JSONObject all = new JSONObject(new String(Files.readAllBytes(I18N.toPath()), StandardCharsets.UTF_8));
        String js = new String(Files.readAllBytes(new File("src/main/assets/web/app.js").toPath()), StandardCharsets.UTF_8);
        JSONObject en = all.getJSONObject("en");
        for (Iterator<String> it = en.keys(); it.hasNext(); ) {
            String k = it.next();
            if (k.startsWith("debloat_")) assertTrue("unused key in i18n.json: " + k, js.contains(k));
        }
        String[] tvKeys = {"debloat_ask_disable", "debloat_ask_enable", "debloat_ask_reapply", "debloat_ask_sync",
                "debloat_ask_inspect_other", "debloat_ask_enable_other"};
        Pattern zhApp = Pattern.compile("(?i)app");
        Pattern idApp = Pattern.compile("(?i)\\bapp\\b");
        Pattern hiApp = Pattern.compile("ऐप(?!्लिकेशन)");
        Pattern frAppli = Pattern.compile("(?i)appli");
        Pattern ruAbbr = Pattern.compile("(?iu)прилож\\.");
        List<String> termProblems = new ArrayList<>();
        for (String lang : LANGS) {
            JSONObject web = all.getJSONObject(lang);
            String title = web.getString("debloat_title");
            assertTrue(lang + ": debloat_st_not_managed should name Glass Pro Launcher",
                    web.getString("debloat_st_not_managed").contains("Glass Pro Launcher"));
            Map<String, String> tv = strings(new File(folder(lang), "strings.xml"));
            for (String k : tvKeys) {
                String v = tv.get(k);
                assertNotNull(lang + ": missing " + k, v);
                assertTrue(lang + ": " + k + " should start with " + title, v.startsWith(title));
                if (lang.startsWith("zh-")) assertFalse(lang + ": no 您 in " + k, v.contains("您"));
                checkDebloatTerm(lang, "strings.xml/" + k, v, zhApp, idApp, hiApp, frAppli, ruAbbr, termProblems);
            }
            for (Iterator<String> it = web.keys(); it.hasNext(); ) {
                String k = it.next();
                if (!k.startsWith("debloat_")) continue;
                String v = web.getString(k);
                if (lang.startsWith("zh-")) assertFalse(lang + ": no 您 in " + k, v.contains("您"));
                checkDebloatTerm(lang, "i18n.json/" + k, v, zhApp, idApp, hiApp, frAppli, ruAbbr, termProblems);
            }
        }
        assertTrue(String.join("\n", termProblems), termProblems.isEmpty());
    }

    private static void checkDebloatTerm(String lang, String loc, String raw,
            Pattern zhApp, Pattern idApp, Pattern hiApp, Pattern frAppli, Pattern ruAbbr, List<String> problems) {
        String s = raw.replaceAll("https?://\\S+", "").replaceAll("\\{[a-zA-Z0-9_]+\\}", "");
        if (lang.startsWith("zh-") && zhApp.matcher(s).find()) problems.add(lang + " " + loc + ": contains App -> " + raw);
        if (lang.equals("id") && idApp.matcher(s).find()) problems.add(lang + " " + loc + ": contains app -> " + raw);
        if (lang.equals("hi") && hiApp.matcher(s).find()) problems.add(lang + " " + loc + ": contains ऐप -> " + raw);
        if (lang.equals("fr") && frAppli.matcher(s).find()) problems.add(lang + " " + loc + ": contains appli -> " + raw);
        if (lang.equals("ru") && ruAbbr.matcher(s).find()) problems.add(lang + " " + loc + ": contains прилож. -> " + raw);
    }

    /** APK resourceConfigurations keeps every supported language in Lang.LANGUAGES. */
    @Test public void resourceConfigurationsComplete() throws Exception {
        String gradle = new String(Files.readAllBytes(new File("build.gradle").toPath()), StandardCharsets.UTF_8);
        assertTrue("resourceConfigurations present", gradle.contains("resourceConfigurations"));
        for (String lang : LANGS) {
            String cfg = lang.equals("id") ? "in" : lang.replace("-", "-r");
            assertTrue("resourceConfigurations includes " + cfg, gradle.contains("'" + cfg + "'"));
        }
    }

    /** All 20 languages have the App names setting strings, with consistent Chinese terminology. */
    @Test public void hideDockNameStringsComplete() throws Exception {
        JSONObject all = new JSONObject(new String(Files.readAllBytes(I18N.toPath()), StandardCharsets.UTF_8));
        assertEquals(20, LANGS.length);
        String[] keys = {"dock_name", "dock_name_show", "dock_name_hide"};
        for (String lang : LANGS) {
            JSONObject t = all.getJSONObject(lang);
            for (String k : keys) {
                assertTrue(lang + ": missing " + k, t.has(k));
                String v = t.getString(k);
                assertFalse(lang + ": empty " + k, v.trim().isEmpty());
                if (lang.equals("zh-CN")) {
                    assertFalse(lang + ": no App in " + k, v.toLowerCase(java.util.Locale.ROOT).contains("app"));
                }
            }
        }
    }
}
