package com.htmlfragmenter;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HtmlParser {
    private static final Pattern TAG_PATTERN = Pattern.compile(
        "<(/?)([a-zA-Z][a-zA-Z0-9]*)(\\s[^>]*)?>|([^<]+)",
        Pattern.DOTALL
    );

    public List<HtmlToken> parse(String html) {
        List<HtmlToken> tokens = new ArrayList<>();
        Matcher matcher = TAG_PATTERN.matcher(html);

        while (matcher.find()) {
            String fullMatch = matcher.group(0);
            String closingSlash = matcher.group(1);
            String tagName = matcher.group(2);
            String textContent = matcher.group(4);

            if (textContent != null) {
                tokens.add(new HtmlToken(HtmlToken.Type.TEXT, fullMatch, null));
            } else if (closingSlash != null && !closingSlash.isEmpty()) {
                tokens.add(new HtmlToken(HtmlToken.Type.CLOSING_TAG, fullMatch, tagName.toLowerCase()));
            } else if (fullMatch.endsWith("/>")) {
                tokens.add(new HtmlToken(HtmlToken.Type.SELF_CLOSING_TAG, fullMatch, tagName.toLowerCase()));
            } else {
                tokens.add(new HtmlToken(HtmlToken.Type.OPENING_TAG, fullMatch, tagName.toLowerCase()));
            }
        }

        return tokens;
    }
}

