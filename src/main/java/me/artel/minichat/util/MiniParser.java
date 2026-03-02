package me.artel.minichat.util;

import java.util.Arrays;
import java.util.Collection;

import org.bukkit.entity.Player;

import lombok.Getter;
import me.artel.minichat.files.FileAccessor;
import me.artel.minichat.files.FileManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

public class MiniParser {
    @Getter
    private static final MiniMessage miniMessage = MiniMessage.miniMessage();

    private static final PlainTextComponentSerializer plainTextSerializer = PlainTextComponentSerializer.plainText();

    private static final TagResolver warningSymbol = Placeholder.parsed("warning-symbol", "\u26A0");
    private static final TagResolver watchSymbol = Placeholder.parsed("watch-symbol", "\u231A");

    /**
     * Method to parse a String for MiniMessage syntax
     *
     * @param input - The String to parse
     * @param resolvers - Any placeholders to be parsed
     * @return - The parsed Component
     * @apiNote - Automatically handles locale file calls via. <@key> syntax
     */
    public static Component deserialize(String input, TagResolver... resolvers) {
        var processed = input;

        if (processed.startsWith("<@") && processed.endsWith(">")) {
            processed = FileManager.getLocale()
                .node(processed.substring(2, processed.length() - 1))
                .getString("");
        }

        return miniMessage.deserialize(
            processed,
            TagResolver.resolver(warningSymbol, watchSymbol),
            TagResolver.resolver(resolvers));
    }

    /**
     * Method to serialize a Component into plain text
     *
     * @param input - The Component to serialize
     * @return - The plain text of the Component
     */
    public static String serializeToPlainText(Component input) {
        return plainTextSerializer.serialize(input);
    }

    /**
     * Method to serialize an array of Components into plain text
     *
     * @param components - The array to serialize
     * @return - The plain text of the Components
     */
    public static String serializeToPlainText(Component... components) {
        if (components == null || components.length == 0) {
            return "";
        }

        return serializeToPlainText(Arrays.asList(components));
    }

    /**
     * Method to serialize a collection of Components into plain text
     *
     * @param components - The collection to serialize
     * @return - The plain text of the Components
     */
    public static String serializeToPlainText(Collection<? extends Component> components) {
        if (components == null || components.isEmpty()) {
            return "";
        }

        var stringBuilder = new StringBuilder();

        for (var component : components) {
            if (component == null) {
                continue;
            }

            var plainText = plainTextSerializer.serialize(component);

            if (plainText.isBlank()) {
                continue;
            }

            stringBuilder.append(plainText);
        }

        return stringBuilder.toString();
    }

    /**
     * Method to parse a String for MiniMessage syntax, with placeholders for the plugin's prefix and version
     *
     * @param input - The String to parse
     * @param resolvers - Any additional placeholders to be parsed
     * @return - The parsed Component
     */
    public static Component parsePlugin(String input, TagResolver... resolvers) {
        return deserialize(input,
            TagResolver.resolver(
                Placeholder.parsed("prefix", FileAccessor.LOCALE_PREFIX),
                Placeholder.parsed("version", FileAccessor.LOCALE_VERSION)),
            TagResolver.resolver(resolvers));
    }

    /**
     * Method to parse a String for MiniMessage syntax, with placeholders for a Player's username and display name
     *
     * @param input - The String to parse
     * @param resolvers - Any additional placeholders to be parsed
     * @return - The parsed Component
     */
    public static Component parsePlayer(String input, Player player, TagResolver... resolvers) {
        return deserialize(input,
            TagResolver.resolver(
                Placeholder.parsed("player-name", player.getName()),
                Placeholder.component("player-display-name", player.displayName())),
            TagResolver.resolver(resolvers));
    }

    /**
     * Method to parse a String for MiniMessage syntax, with placeholders for a Player's username, display name and placeholders for the plugin's prefix and version
     *
     * @param input - The String to parse
     * @param resolvers - Any additional placeholders to be parsed
     * @return - The parsed Component
     */
    public static Component parseAll(String input, Player player, TagResolver... resolvers) {
        return parsePlayer(input, player,
            TagResolver.resolver(
                Placeholder.parsed("prefix", FileAccessor.LOCALE_PREFIX),
                Placeholder.parsed("version", FileAccessor.LOCALE_VERSION)),
            TagResolver.resolver(resolvers));
    }
}