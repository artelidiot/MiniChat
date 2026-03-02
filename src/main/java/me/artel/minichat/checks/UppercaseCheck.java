package me.artel.minichat.checks;

import java.util.Locale;
import java.util.regex.Pattern;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import io.papermc.paper.event.player.AsyncChatEvent;
import me.artel.minichat.files.FileAccessor;
import me.artel.minichat.logic.Check;
import me.artel.minichat.util.MiniParser;
import me.artel.minichat.util.MiniUtil;
import net.kyori.adventure.text.TextReplacementConfig;

public class UppercaseCheck extends Check {
    private static final Pattern uppercasePattern = Pattern.compile("\\p{Lu}");
    private static final TextReplacementConfig uppercaseReplaceConfig = TextReplacementConfig.builder()
        .match(uppercasePattern)
        .replacement((match, builder) -> builder.content(match.group().toLowerCase(Locale.ROOT)))
        .build();

    @Override
    public boolean chat(AsyncChatEvent e) {
        if (e.getPlayer().hasPermission(FileAccessor.PERMISSION_BYPASS_CHAT_UPPERCASE)) {
            return false;
        }

        return uppercase(e.getPlayer(), MiniParser.serializeToPlainText(e.message()), Action.CHAT);
    }

    @Override
    public boolean command(PlayerCommandPreprocessEvent e) {
        if (e.getPlayer().hasPermission(FileAccessor.PERMISSION_BYPASS_COMMAND_UPPERCASE)) {
            return false;
        }

        return uppercase(e.getPlayer(), e.getMessage(), Action.COMMAND);
    }

    @Override
    public void handle(AsyncChatEvent e) {
        if (isBlocking(Action.CHAT)) {
            e.setCancelled(true);
        } else {
            e.message(e.message().replaceText(uppercaseReplaceConfig));
        }
    }

    @Override
    public void handle(PlayerCommandPreprocessEvent e) {
        if (isBlocking(Action.COMMAND)) {
            e.setCancelled(true);
        } else {
            e.setMessage(e.getMessage().toLowerCase(Locale.ROOT));
        }
    }

    private static boolean uppercase(Player player, String input, Action action) {
        var minimumPercentage = action.equals(Action.CHAT)
            ? FileAccessor.OPTIONS_CHAT_UPPERCASE
            : FileAccessor.OPTIONS_COMMAND_UPPERCASE;

        // This check is not enabled, do nothing
        if (minimumPercentage < 1) {
            return false;
        }

        var processed = input;

        // Check if the input is a command
        if (processed.startsWith("/")) {
            // Remove the command itself from the input
            processed = processed.substring(processed.split(" ")[0].length());
        }

        var ignoreUsernames = action.equals(Action.CHAT)
            ? FileAccessor.OPTIONS_CHAT_UPPERCASE_IGNORE_USERNAMES
            : FileAccessor.OPTIONS_COMMAND_UPPERCASE_IGNORE_USERNAMES;

        // Check if we should ignore usernames
        if (ignoreUsernames) {
            // Iterate over online players
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                // Replace their usernames
                processed = processed.replace(onlinePlayer.getName(), "");
            }
        }

        var ignoreList = action.equals(Action.CHAT)
            ? FileAccessor.OPTIONS_CHAT_UPPERCASE_IGNORE_LIST_TRIE
            : FileAccessor.OPTIONS_COMMAND_UPPERCASE_IGNORE_LIST_TRIE;

        // Check if the ignore list is present
        if (ignoreList.isPresent()) {
            // Remove all entries in the ignore list from the processed string
            processed = MiniUtil.parseTrie(processed, ignoreList.get());
        }

        // Check if the input is blank
        if (processed.isBlank()) {
            return false;
        }

        int letterCount = 0;
        int uppercaseCount = 0;

        // Loop over the characters
        for (int i = 0; i < processed.length(); i++) {
            var character = processed.charAt(i);

            // Check if the current character is a letter
            if (Character.isLetter(character)) {
                // Increment the letter count
                letterCount++;

                // Check if the current character is uppercase
                if (Character.isUpperCase(character)) {
                    // Increment the uppercase count
                    uppercaseCount++;
                }
            }
        }

        var minimumThreshold = action.equals(Action.CHAT)
            ? FileAccessor.OPTIONS_CHAT_UPPERCASE_THRESHOLD
            : FileAccessor.OPTIONS_COMMAND_UPPERCASE_THRESHOLD;

        // Check if the input's letter count doesn't meet the threshold
        if (letterCount < minimumThreshold) {
            return false;
        }

        int uppercasePercentage = (uppercaseCount * 100) / letterCount;

        // Check if the uppercase percentage exceeds the threshold
        if (uppercasePercentage >= minimumPercentage) {
            var uppercaseMessage = action.equals(Action.CHAT)
                ? FileAccessor.LOCALE_CHAT_UPPERCASE
                : FileAccessor.LOCALE_COMMAND_UPPERCASE;

            // Notify the player
            player.sendMessage(MiniParser.parseAll(uppercaseMessage, player));
            // The action contains too much uppercase
            return true;
        } else {
            return false;
        }
    }

    private static boolean isBlocking(Action action) {
        var uppercaseAction = action.equals(Action.CHAT)
            ? FileAccessor.OPTIONS_CHAT_UPPERCASE_ACTION
            : FileAccessor.OPTIONS_COMMAND_UPPERCASE_ACTION;

        if (uppercaseAction.equalsIgnoreCase("block")) {
            return true;
        } else if (uppercaseAction.equalsIgnoreCase("normalize")) {
            return false;
        } else {
            // Assume normalize if all else fails
            return false;
        }
    }
}