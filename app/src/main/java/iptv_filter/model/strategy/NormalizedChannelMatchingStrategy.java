package iptv_filter.model.strategy;

import iptv_filter.dto.ChannelRequestDto;
import iptv_filter.dto.M3uEntryDto;
import iptv_filter.model.ChannelMatchingStrategy;
import java.text.Normalizer;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Matches channels after normalizing accents, whitespace, quality tags, and parenthetical aliases.
 */
public final class NormalizedChannelMatchingStrategy implements ChannelMatchingStrategy {

    private static final Pattern DIACRITICS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final Pattern STREAM_TAGS = Pattern.compile("\\s*(?:\\(\\d{3,4}p\\)|\\[[^\\]]*\\])");
    private static final Pattern PARENTHETICAL = Pattern.compile("\\(([^)]*)\\)");
    private static final Pattern MULTI_SPACE = Pattern.compile("\\s+");

    @Override
    public Optional<M3uEntryDto> findMatch(ChannelRequestDto request, List<M3uEntryDto> candidates) {
        Set<String> requestVariants = extractRequestVariants(request.channelName());
        for (M3uEntryDto entry : candidates) {
            if (matchesAnyVariant(entry, requestVariants)) {
                return Optional.of(entry);
            }
        }
        return Optional.empty();
    }

    private boolean matchesAnyVariant(M3uEntryDto entry, Set<String> requestVariants) {
        String normalizedDisplay = normalizeCandidate(entry.displayName());
        String normalizedTvg = normalizeCandidate(entry.tvgName());
        return (!normalizedDisplay.isEmpty() && requestVariants.contains(normalizedDisplay))
                || (!normalizedTvg.isEmpty() && requestVariants.contains(normalizedTvg));
    }

    private Set<String> extractRequestVariants(String rawName) {
        Set<String> variants = new LinkedHashSet<>();
        addIfPresent(variants, normalizeText(rawName));

        String withoutParens = PARENTHETICAL.matcher(rawName).replaceAll(" ").trim();
        addIfPresent(variants, normalizeText(withoutParens));

        Matcher parenMatcher = PARENTHETICAL.matcher(rawName);
        while (parenMatcher.find()) {
            String inside = parenMatcher.group(1).trim();
            if (inside.contains(" ")) {
                addIfPresent(variants, normalizeText(inside));
            }
        }

        if (withoutParens.contains("/")) {
            for (String part : withoutParens.split("/")) {
                addIfPresent(variants, normalizeText(part));
            }
        }
        return variants;
    }

    private String normalizeCandidate(String candidate) {
        String withoutTags = STREAM_TAGS.matcher(candidate).replaceAll(" ");
        return normalizeText(withoutTags);
    }

    private String normalizeText(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD);
        String ascii = DIACRITICS.matcher(decomposed).replaceAll("");
        return MULTI_SPACE.matcher(ascii.toLowerCase(Locale.ROOT)).replaceAll(" ").trim();
    }

    private void addIfPresent(Set<String> target, String value) {
        if (!value.isEmpty()) {
            target.add(value);
        }
    }
}
