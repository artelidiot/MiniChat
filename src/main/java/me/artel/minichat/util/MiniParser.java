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
     * Method to parse a {@link String} for {@link MiniMessage} syntax
     *
     * @param input The {@link String} to parse
     * @param resolvers Any additional {@link TagResolver} instances to be parsed
     * @return The parsed {@link Component}
     * @apiNote Automatically handles locale file calls via. <@key> syntax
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
     * Method to serialize a {@link Component} into plain text
     *
     * @param input The {@link Component} to serialize
     * @return The plain text of the {@link Component}
     */
    public static String serializeToPlainText(Component input) {
        return plainTextSerializer.serialize(input);
    }

    /**
     * Method to serialize a {@link Component} array into plain text
     *
     * @param components The {@link Component} array to serialize
     * @return The plain text of the {@link Component} array
     */
    public static String serializeToPlainText(Component... components) {
        if (components == null || components.length == 0) {
            return "";
        }

        return serializeToPlainText(Arrays.asList(components));
    }

    /**
     * Method to serialize a {@link Component} collection into plain text
     *
     * @param components The {@link Component} collection to serialize
     * @return The plain text of the {@link Component} collection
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
     * Method to parse a {@link String} for {@link MiniMessage} syntax, with placeholders for the plugin's prefix and version
     *
     * @param input The {@link String} to parse
     * @param resolvers Any additional {@link TagResolver} instances to be parsed
     * @return The parsed {@link Component}
     */
    public static Component parsePlugin(String input, TagResolver... resolvers) {
        return deserialize(input,
            TagResolver.resolver(
                Placeholder.parsed("prefix", FileAccessor.LOCALE_PREFIX),
                Placeholder.parsed("version", FileAccessor.LOCALE_VERSION)),
            TagResolver.resolver(resolvers));
    }

    /**
     * Method to parse a {@link String} for {@link MiniMessage} syntax, with placeholders for the username and display name of a {@link Player}
     *
     * @param input The {@link String} to parse
     * @param player The {@link Player} to obtain the username and display name from
     * @param resolvers Any additional {@link TagResolver} instances to be parsed
     * @return The parsed {@link Component}
     */
    public static Component parsePlayer(String input, Player player, TagResolver... resolvers) {
        return deserialize(input,
            TagResolver.resolver(
                Placeholder.parsed("player-name", player.getName()),
                Placeholder.component("player-display-name", player.displayName())),
            TagResolver.resolver(resolvers));
    }

    /**
     * Method to parse a {@link String} for {@link MiniMessage} syntax, with placeholders for the username and display name of a {@link Player}, alongside placeholders for the plugin's prefix and version
     *
     * @param input The {@link String} to parse
     * @param player The {@link Player} to obtain the username and display name from
     * @param resolvers Any additional {@link TagResolver} instances to be parsed
     * @return The parsed {@link Component}
     */
    public static Component parseAll(String input, Player player, TagResolver... resolvers) {
        return parsePlayer(input, player,
            TagResolver.resolver(
                Placeholder.parsed("prefix", FileAccessor.LOCALE_PREFIX),
                Placeholder.parsed("version", FileAccessor.LOCALE_VERSION)),
            TagResolver.resolver(resolvers));
    }
}