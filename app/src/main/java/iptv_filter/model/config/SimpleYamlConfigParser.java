package iptv_filter.model.config;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parses hierarchical YAML key-value pairs into flat dotted keys (e.g. {@code iptv.urls.categories.sports}).
 */
public final class SimpleYamlConfigParser {

    public Map<String, String> parse(String yamlContent) {
        Map<String, String> result = new LinkedHashMap<>();
        if (yamlContent == null || yamlContent.isBlank()) {
            return result;
        }

        Deque<IndentKey> pathStack = new ArrayDeque<>();
        for (String rawLine : yamlContent.split("\\R")) {
            String cleaned = stripComment(rawLine);
            if (cleaned.isBlank()) {
                continue;
            }
            int indent = countLeadingSpaces(cleaned);
            String trimmed = cleaned.trim();
            int colonIdx = trimmed.indexOf(':');
            if (colonIdx <= 0) {
                continue;
            }

            String key = trimmed.substring(0, colonIdx).trim();
            String value = unquote(trimmed.substring(colonIdx + 1).trim());

            while (!pathStack.isEmpty() && pathStack.peek().indent() >= indent) {
                pathStack.pop();
            }

            if (value.isEmpty()) {
                pathStack.push(new IndentKey(indent, key));
            } else {
                result.put(buildFullKey(pathStack, key), value);
            }
        }
        return Map.copyOf(result);
    }

    private String buildFullKey(Deque<IndentKey> stack, String leafKey) {
        StringBuilder sb = new StringBuilder();
        stack.descendingIterator().forEachRemaining(item -> sb.append(item.key()).append('.'));
        return sb.append(leafKey).toString();
    }

    private String stripComment(String line) {
        if (line.trim().startsWith("#")) {
            return "";
        }
        int inlineComment = line.indexOf(" #");
        return inlineComment >= 0 ? line.substring(0, inlineComment) : line;
    }

    private int countLeadingSpaces(String line) {
        int count = 0;
        while (count < line.length() && line.charAt(count) == ' ') {
            count++;
        }
        return count;
    }

    private String unquote(String value) {
        if (value.length() >= 2 && ((value.startsWith("\"") && value.endsWith("\""))
                || (value.startsWith("'") && value.endsWith("'")))) {
            return value.substring(1, value.length() - 1).trim();
        }
        return value;
    }

    private record IndentKey(int indent, String key) {
    }
}
