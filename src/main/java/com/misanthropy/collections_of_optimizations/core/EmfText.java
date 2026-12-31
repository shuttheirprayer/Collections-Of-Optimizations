package com.misanthropy.collections_of_optimizations.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

public final class EmfText {
    private EmfText() {
    }

    public interface Part {
        String coo$originalPart();
    }

    public static String strip(String text) {
        String value = text.trim();
        int length = value.length();
        for (int i = 0; i < length; i++) {
            char ch = value.charAt(i);
            if (ch == ' ' || ch >= '\t' && ch <= '\r') {
                StringBuilder result = new StringBuilder(length - 1);
                result.append(value, 0, i);
                for (int j = i + 1; j < length; j++) {
                    ch = value.charAt(j);
                    if (ch != ' ' && (ch < '\t' || ch > '\r')) {
                        result.append(ch);
                    }
                }
                return result.toString();
            }
        }
        return value;
    }

    public static String replace(String value, String id, String original, String part, Pattern self, Pattern parent, boolean skip) {
        if (!skip || value.contains("this")) {
            value = self.matcher(value).replaceAll(id);
        }
        String replacement = Objects.requireNonNullElse(original, part);
        return !skip || value.contains("part") ? parent.matcher(value).replaceAll(replacement) : value;
    }

    public static List<String> args(String text) {
        List<String> parts = new ArrayList<>();
        int depth = 0;
        int start = 0;
        for (int i = 0; i < text.length(); i++) {
            switch (text.charAt(i)) {
                case '\\' -> i++;
                case '(' -> depth++;
                case ')' -> depth--;
                case ',' -> {
                    if (depth == 0) {
                        parts.add(text.substring(start, i).trim());
                        start = i + 1;
                    }
                }
            }
        }
        if (start < text.length()) {
            parts.add(text.substring(start).trim());
        }
        return parts;
    }
}
