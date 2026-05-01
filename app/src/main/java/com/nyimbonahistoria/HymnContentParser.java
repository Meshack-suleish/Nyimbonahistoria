package com.nyimbonahistoria;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HymnContentParser {

    public enum BlockType {
        TITLE,      // hymn title  h1
        VERSE_NUM,  // green bold number
        LYRIC_LINE, // plain lyric line
        CHORUS_LABEL, // "CHORUS:" label in gold
        CHORUS_LINE,  // italic chorus line
        SPACER        // blank line between verses
    }

    public static class Block {
        public final BlockType type;
        public final String    text;
        Block(BlockType type, String text) {
            this.type = type;
            this.text = text;
        }
    }

    // ── Patterns ─────────────────────────────────────────────────────
    private static final Pattern P_TITLE = Pattern.compile("<h1><b>(.*?)</b></h1>", Pattern.DOTALL);
    private static final Pattern P_VERSE_NUM = Pattern.compile("<font[^>]*color=#0B6138[^>]*><b>(\\d+)</b></font>");
    private static final Pattern P_CHORUS_LABEL = Pattern.compile("<font color=#CD9B1D>(.*?)</font>");
    private static final Pattern P_TAG_STRIP = Pattern.compile("<[^>]+>");

    public static List<Block> parse(String html) {
        List<Block> blocks = new ArrayList<>();
        if (html == null || html.isEmpty()) return blocks;

        // Work on the inner content of <p>...</p>
        html = html.replaceAll("(?s)<p>(.*?)</p>", "$1").trim();

        // Split by <br/> keeping other tags inline
        String[] rawLines = html.split("<br/>|<br />");

        boolean inChorus = false;

        for (String raw : rawLines) {
            String line = raw.trim();
            if (line.isEmpty()) {
                blocks.add(new Block(BlockType.SPACER, ""));
                inChorus = false; // chorus ends at blank line
                continue;
            }

            // Title
            Matcher mTitle = P_TITLE.matcher(line);
            if (mTitle.find()) {
                String t = stripTags(mTitle.group(1)).trim();
                t = t.replaceFirst("^\\d+\\s*-\\s*", "").trim();
                blocks.add(new Block(BlockType.TITLE, t));

                // Remove title part but KEEP rest of line
                line = line.substring(mTitle.end()).trim();
            }

            // Verse number  <font color=#0B6138><b>1</b></font>
            Matcher mVerse = P_VERSE_NUM.matcher(line);
            if (mVerse.find()) {
                String stripped = stripTags(line).trim();
                if (stripped.matches("\\d+")) {
                    blocks.add(new Block(BlockType.VERSE_NUM, mVerse.group(1)));
                    inChorus = false;
                    continue;
                }
            }

            // Chorus label  <font color=#CD9B1D>CHORUS:</font>
            Matcher mChorus = P_CHORUS_LABEL.matcher(line);
            if (mChorus.find() && stripTags(line).trim().endsWith(":")) {
                blocks.add(new Block(BlockType.CHORUS_LABEL,
                        stripTags(mChorus.group(1)).trim()));
                inChorus = true;
                continue;
            }

            // Inside <i><b>...</b> block → chorus lines
            if (line.contains("<i>") || line.startsWith("<b>") && inChorus) {
                inChorus = true;
            }

            String clean = stripTags(line).trim();
            if (clean.isEmpty()) continue;

            if (inChorus) {
                blocks.add(new Block(BlockType.CHORUS_LINE, clean));
            } else {
                blocks.add(new Block(BlockType.LYRIC_LINE, clean));
            }
        }

        return blocks;
    }

    private static String stripTags(String s) {
        return P_TAG_STRIP.matcher(s).replaceAll("").trim();
    }
}