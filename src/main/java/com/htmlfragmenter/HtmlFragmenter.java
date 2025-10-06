package com.htmlfragmenter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Stack;

public class HtmlFragmenter {
    private static final Logger logger = LoggerFactory.getLogger(HtmlFragmenter.class);
    
    private static final Set<String> SPLITTABLE_TAGS = new HashSet<>();

    static {
        SPLITTABLE_TAGS.add("p");
        SPLITTABLE_TAGS.add("b");
        SPLITTABLE_TAGS.add("strong");
        SPLITTABLE_TAGS.add("i");
        SPLITTABLE_TAGS.add("ul");
        SPLITTABLE_TAGS.add("ol");
        SPLITTABLE_TAGS.add("div");
        SPLITTABLE_TAGS.add("span");
    }

    private final int maxLength;
    private final HtmlParser parser;

    public HtmlFragmenter(int maxLength) {
        this.maxLength = maxLength;
        this.parser = new HtmlParser();
    }

    public List<String> fragment(String html) throws FragmentationException {
        List<HtmlToken> tokens = parser.parse(html);
        List<String> fragments = new ArrayList<>();
        
        int tokenIndex = 0;
        Stack<String> carryOverTags = new Stack<>();
        
        while (tokenIndex < tokens.size()) {
            FragmentResult result = buildFragment(tokens, tokenIndex, carryOverTags);
            fragments.add(result.fragmentText);
            tokenIndex = result.nextTokenIndex;
            carryOverTags = result.openTags != null ? result.openTags : new Stack<>();
        }

        logger.info("Created {} fragments from HTML (length: {})", fragments.size(), html.length());
        return fragments;
    }

    private FragmentResult buildFragment(List<HtmlToken> tokens, int startIndex, Stack<String> initialTags) throws FragmentationException {
        StringBuilder fragment = new StringBuilder();
        Stack<String> openTags = new Stack<>();
        
        for (String tag : initialTags) {
            fragment.append(tag);
            openTags.push(tag);
        }
        
        int currentIndex = startIndex;
        
        while (currentIndex < tokens.size()) {
            HtmlToken token = tokens.get(currentIndex);
            String tokenValue = token.getValue();
            String closingTags = getClosingTags(openTags);
            int totalLength = fragment.length() + tokenValue.length() + closingTags.length();
            
            if (totalLength <= maxLength) {
                fragment.append(tokenValue);
                updateOpenTags(openTags, token);
                currentIndex++;
            } else {
                if (fragment.length() == 0 || fragment.length() == getOpeningTags(initialTags).length()) {
                    throw new FragmentationException(
                        "Cannot fit token within max length. Token at position " + currentIndex + 
                        " has length " + tokenValue.length() + 
                        " (with tags overhead: " + (getOpeningTags(initialTags).length() + closingTags.length()) + ")" +
                        " which exceeds max length " + maxLength
                    );
                }
                
                if (fragment.length() + closingTags.length() > maxLength) {
                    FragmentResult rollback = rollbackToFit(tokens, startIndex, currentIndex, initialTags);
                    if (rollback == null) {
                        throw new FragmentationException(
                            "Cannot find valid split point within max length " + maxLength
                        );
                    }
                    return rollback;
                }
                
                fragment.append(closingTags);
                return new FragmentResult(fragment.toString(), currentIndex, openTags);
            }
        }
        
        fragment.append(getClosingTags(openTags));
        return new FragmentResult(fragment.toString(), currentIndex, null);
    }

    private FragmentResult rollbackToFit(List<HtmlToken> tokens, int startIndex, int endIndex, Stack<String> initialTags) {
        for (int rollbackIndex = endIndex - 1; rollbackIndex > startIndex; rollbackIndex--) {
            StringBuilder testFragment = new StringBuilder();
            Stack<String> testTags = new Stack<>();
            
            for (String tag : initialTags) {
                testFragment.append(tag);
                testTags.push(tag);
            }
            
            for (int i = startIndex; i < rollbackIndex; i++) {
                testFragment.append(tokens.get(i).getValue());
                updateOpenTags(testTags, tokens.get(i));
            }
            
            String closingTags = getClosingTags(testTags);
            if (testFragment.length() + closingTags.length() <= maxLength) {
                testFragment.append(closingTags);
                return new FragmentResult(testFragment.toString(), rollbackIndex, testTags);
            }
        }
        
        return null;
    }

    private static class FragmentResult {
        String fragmentText;
        int nextTokenIndex;
        Stack<String> openTags;
        
        FragmentResult(String fragmentText, int nextTokenIndex, Stack<String> openTags) {
            this.fragmentText = fragmentText;
            this.nextTokenIndex = nextTokenIndex;
            this.openTags = openTags;
        }
    }

    private void updateOpenTags(Stack<String> openTags, HtmlToken token) {
        if (token.getType() == HtmlToken.Type.OPENING_TAG && SPLITTABLE_TAGS.contains(token.getTagName())) {
            openTags.push(token.getValue());
        } else if (token.getType() == HtmlToken.Type.CLOSING_TAG && 
                   SPLITTABLE_TAGS.contains(token.getTagName()) && !openTags.isEmpty()) {
            for (int i = openTags.size() - 1; i >= 0; i--) {
                String openTag = openTags.get(i);
                if (openTag.contains("<" + token.getTagName())) {
                    openTags.remove(i);
                    break;
                }
            }
        }
    }

    private String getClosingTags(Stack<String> openTags) {
        StringBuilder closing = new StringBuilder();
        for (int i = openTags.size() - 1; i >= 0; i--) {
            String openTag = openTags.get(i);
            String tagName = extractTagName(openTag);
            closing.append("</").append(tagName).append(">");
        }
        return closing.toString();
    }

    private String getOpeningTags(Stack<String> openTags) {
        StringBuilder opening = new StringBuilder();
        for (String openTag : openTags) {
            opening.append(openTag);
        }
        return opening.toString();
    }

    private String extractTagName(String openTag) {
        int start = openTag.indexOf('<') + 1;
        int end = openTag.indexOf(' ', start);
        if (end == -1) {
            end = openTag.indexOf('>', start);
        }
        return openTag.substring(start, end);
    }
}

