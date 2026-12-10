package iptv_filter.model.parser;

import java.util.ArrayList;
import java.util.List;

/**
 * Parses a single RFC-4180 CSV line supporting quoted fields and escaped quotes.
 */
public final class Rfc4180CsvLineParser {

    public List<String> parse(String line) {
        List<String> fields = new ArrayList<>();
        if (line == null) {
            return fields;
        }
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"' && hasEscapedQuote(line, i)) {
                    current.append('"');
                    i++;
                } else if (ch == '"') {
                    inQuotes = false;
                } else {
                    current.append(ch);
                }
            } else if (ch == '"') {
                inQuotes = true;
            } else if (ch == ',') {
                fields.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        fields.add(current.toString().trim());
        return fields;
    }

    private boolean hasEscapedQuote(String line, int index) {
        return index + 1 < line.length() && line.charAt(index + 1) == '"';
    }
}
