package me.artel.minichat.util;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.TimeUnit;

import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;

import com.hankcs.algorithm.AhoCorasickDoubleArrayTrie;

import info.debatty.java.stringsimilarity.JaroWinkler;
import me.artel.minichat.MiniChatPlugin;

public class MiniUtil {
    private static final JaroWinkler jaroWinkler = new JaroWinkler();

    private static final String stringListSerializationException = """
        Failed to serialize node at path '%s' as a String List!
        All entries must be a String, surrounded by "quotations" or 'apostrophes'!
        Info: %s
        """;
    private static final String objectSerializationException = """
        Failed to serialize node at path '%s' as an Object!
        We are expecting a String or String List!
        Info: %s
        """;

    /**
     * Method to get an instance of {@link JaroWinkler}
     *
     * @return An instance of {@link JaroWinkler}
     */
    public static JaroWinkler getJaroWinkler() {
        return jaroWinkler;
    }

    /**
     * Method to clamp the minimum value of an {@link Integer}
     *
     * @param value The {@link Integer} to clamp
     * @param minimum The minimum value for the final {@link Integer}
     * @return The clamped {@link Integer} value
     */
    public static int clampMin(int value, int minimum) {
        return (value < minimum) ? minimum : value;
    }

    /**
     * Method to clamp an {@link Integer} within a given range
     *
     * @param value The {@link Integer} to clamp
     * @param minimum The minimum value for the final {@link Integer}
     * @param maximum The maximum value for the final {@link Integer}
     * @return The clamped {@link Integer} value
     */
    public static int clamp(int value, int minimum, int maximum) {
        return (value < minimum) ? minimum : (value > maximum ? maximum : value);
    }

    /**
     * Method to return elapsed time since the specified start time
     *
     * @param startTime The start time in nanoseconds
     * @param timeUnit The {@link TimeUnit} to convert to
     * @return Elapsed time in the specified {@link TimeUnit}
     */
    public static long elapsedTime(long startTime, TimeUnit timeUnit) {
        // Subtract the start time from the current time
        long elapsedTime = System.nanoTime() - startTime;

        return timeUnit.convert(elapsedTime, TimeUnit.NANOSECONDS);
    }

    /**
     * Method to compile a case normalized Aho-Corasick Trie list
     *
     * @param strings The collection of {@link String} entries to add
     * @return The compiled {@link AhoCorasickDoubleArrayTrie} list
     */
    public static AhoCorasickDoubleArrayTrie<String> compileTrie(Collection<String> strings) {
        final AhoCorasickDoubleArrayTrie<String> trie;

        Map<String, String> map = new HashMap<>();

        for (String entry : strings) {
            if (entry == null || entry.isBlank()) {
                continue;
            }

            var normalized = entry.toLowerCase(Locale.ROOT);
            map.putIfAbsent(normalized, entry);
        }

        trie = new AhoCorasickDoubleArrayTrie<>();
        trie.build(map);

        return trie;
    }

    /**
     * Method to delete all Trie hits from a {@link String}
     *
     * @param input The {@link String} to parse
     * @param trie The {@link AhoCorasickDoubleArrayTrie} to use for parsing
     * @return The parsed {@link String}
     */
    public static String parseTrie(String input, AhoCorasickDoubleArrayTrie<String> trie) {
        // We don't need to do anything if the input is blank
        if (input.isBlank()) {
            return input;
        }

        var normalized = input.toLowerCase(Locale.ROOT);

        var hits = trie.parseText(normalized);

        // No matches found
        if (hits.isEmpty()) {
            return input;
        }

        // Build using the original input to preserve case
        var processed = new StringBuilder(input);

        // Switch the order to descending to prevent index shifting
        hits.sort((a, b) -> Integer.compare(b.begin, a.begin));

        // Delete each hit by their index positions
        for (var hit : hits) {
            processed.delete(hit.begin, hit.end);
        }

        return processed.toString();
    }

    /**
     * Method to retrieve a {@link List} from a {@link ConfigurationNode}
     *
     * @param node The {@link ConfigurationNode} to obtain the {@link List} from
     * @return The {@link List}
     */
    public static List<String> getStringListFromNode(ConfigurationNode node) {
        try {
            return node.getList(String.class, List.of());
        } catch (SerializationException e) {
            MiniChatPlugin.getInstance().getLogger()
                .warning(stringListSerializationException.formatted(node.path(), e.getMessage()));
            return List.of();
        }
    }

    /**
     * Method to obtain a {@link String} from a generic {@link Object} return type from a {@link ConfigurationNode}
     *
     * @param node The {@link ConfigurationNode} to obtain the {@link Object} from
     * @return The parsed {@link String}
     */
    public static String getStringFromNodeObject(ConfigurationNode node) {
        try {
            return MiniUtil.getStringFromObject(node.get(Object.class));
        } catch (SerializationException e) {
            MiniChatPlugin.getInstance().getLogger()
                .warning(objectSerializationException.formatted(node.path(), e.getMessage()));
            return "";
        }
    }

    /**
     * Method to parse an {@link Object} as a {@link String}
     *
     * @param object The {@link Object} to parse
     * @return The parsed {@link String}
     */
    public static String getStringFromObject(Object object) {
        // Return an empty String if the Object is null as this may be desired behavior
        if (object == null) {
            return "";
        }

        // This makes our job simple
        if (object instanceof String string) {
            return string;
        }

        // Convert any Iterable to a single String split by line breaks
        if (object instanceof Iterable<?> iterable) {
            StringJoiner joiner = new StringJoiner("\n");

            for (Object element : iterable) {
                if (element instanceof String string) {
                    joiner.add(string);
                }
            }

            return joiner.toString();
        }

        // Impressive!
        MiniChatPlugin.getInstance().getLogger().warning("Could not parse as String: " + object);
        return "";
    }
}