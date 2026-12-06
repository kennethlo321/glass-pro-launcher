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
    private static final String[] LANGS = {"en", "zh-TW", "zh-CN", "ja", "ko", "fr", "de", "es", "pt-BR", "it", "ru"};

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
        assertEquals(10, dirs.length);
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
        String[][] dirs = {{"en", "values"}, {"zh-TW", "values-zh-rTW"}, {"zh-CN", "values-zh-rCN"}, {"ja", "values-ja"},
                {"ko", "values-ko"}, {"fr", "values-fr"}, {"de", "values-de"}, {"es", "values-es"},
                {"pt-BR", "values-pt-rBR"}, {"it", "values-it"}, {"ru", "values-ru"}};
        for (String[] d : dirs) {
            String tv = strings(new File(RES, d[1] + "/strings.xml")).get("qr_disconnect");
            assertEquals(d[0], all.getJSONObject(d[0]).getString(key), tv);
        }
    }
}
