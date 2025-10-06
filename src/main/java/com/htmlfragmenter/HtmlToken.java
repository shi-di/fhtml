package com.htmlfragmenter;

public class HtmlToken {
    public enum Type {
        OPENING_TAG,
        CLOSING_TAG,
        SELF_CLOSING_TAG,
        TEXT
    }

    private final Type type;
    private final String value;
    private final String tagName;

    public HtmlToken(Type type, String value, String tagName) {
        this.type = type;
        this.value = value;
        this.tagName = tagName;
    }

    public Type getType() {
        return type;
    }

    public String getValue() {
        return value;
    }

    public String getTagName() {
        return tagName;
    }

    @Override
    public String toString() {
        return value;
    }
}

