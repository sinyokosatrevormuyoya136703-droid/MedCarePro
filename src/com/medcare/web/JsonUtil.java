package com.medcare.web;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Lightweight, zero-dependency JSON utility for serializing responses and parsing flat JSON request bodies.
 */
public class JsonUtil {

    public static String escape(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }

    public static String str(String s) {
        if (s == null) return "null";
        return "\"" + escape(s) + "\"";
    }

    /**
     * Parses a flat JSON object {"key":"val","num":123} into a String map.
     */
    public static Map<String, String> parseObject(String json) {
        Map<String, String> map = new LinkedHashMap<>();
        if (json == null) return map;
        String trimmed = json.trim();
        if (trimmed.startsWith("{")) trimmed = trimmed.substring(1);
        if (trimmed.endsWith("}")) trimmed = trimmed.substring(0, trimmed.length() - 1);

        int i = 0;
        int n = trimmed.length();
        while (i < n) {
            while (i < n && (Character.isWhitespace(trimmed.charAt(i)) || trimmed.charAt(i) == ',')) i++;
            if (i >= n) break;

            String key = readToken(trimmed, i);
            int keyEnd = nextIndexAfterToken(trimmed, i);
            i = keyEnd;
            while (i < n && (Character.isWhitespace(trimmed.charAt(i)) || trimmed.charAt(i) == ':')) i++;
            if (i >= n) break;

            String val = readToken(trimmed, i);
            i = nextIndexAfterToken(trimmed, i);
            if (key != null) {
                map.put(key, val != null ? val : "");
            }
        }
        return map;
    }

    private static String readToken(String s, int start) {
        int n = s.length();
        if (start >= n) return null;
        char first = s.charAt(start);
        if (first == '"') {
            StringBuilder sb = new StringBuilder();
            int i = start + 1;
            while (i < n) {
                char c = s.charAt(i);
                if (c == '\\' && i + 1 < n) {
                    char next = s.charAt(i + 1);
                    switch (next) {
                        case '"' -> sb.append('"');
                        case '\\' -> sb.append('\\');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        default -> sb.append(next);
                    }
                    i += 2;
                } else if (c == '"') {
                    break;
                } else {
                    sb.append(c);
                    i++;
                }
            }
            return sb.toString();
        } else {
            int i = start;
            while (i < n && s.charAt(i) != ',' && s.charAt(i) != '}') i++;
            String raw = s.substring(start, i).trim();
            return "null".equals(raw) ? "" : raw;
        }
    }

    private static int nextIndexAfterToken(String s, int start) {
        int n = s.length();
        if (start >= n) return n;
        if (s.charAt(start) == '"') {
            int i = start + 1;
            while (i < n) {
                if (s.charAt(i) == '\\') {
                    i += 2;
                } else if (s.charAt(i) == '"') {
                    return i + 1;
                } else {
                    i++;
                }
            }
            return n;
        } else {
            int i = start;
            while (i < n && s.charAt(i) != ',' && s.charAt(i) != '}') i++;
            return i;
        }
    }

    public static int parseInt(Map<String, String> map, String key, int fallback) {
        try {
            String v = map.get(key);
            return (v == null || v.isBlank()) ? fallback : Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static double parseDouble(Map<String, String> map, String key, double fallback) {
        try {
            String v = map.get(key);
            return (v == null || v.isBlank()) ? fallback : Double.parseDouble(v.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
