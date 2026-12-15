package dev.astral.addon.modules;

import dev.astral.addon.AstralAddon;
import meteordevelopment.meteorclient.events.game.ReceiveMessageEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class AutoAccept extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();

    private final Setting<Mode> mode = sgGeneral.add(new EnumSetting.Builder<Mode>()
        .name("Mode")
        .description("Accept mode")
        .defaultValue(Mode._6b6t)
        .build()
    );

    private final Setting<String> custom_pattern = sgGeneral.add(new StringSetting.Builder()
        .name("Pattern")
        .description("Custom pattern to recognise TPAs")
        .defaultValue("")
        .visible(() -> mode.get() == Mode.Custom)
        .build()
    );

    private final Setting<List<String>> whitelisted = sgGeneral.add(new StringListSetting.Builder()
        .name("Whitelisted users")
        .description("Users to automatically accept the TPA from")
        .build()
    );

    public AutoAccept() {
        super(AstralAddon.CATEGORY, "auto-accept", "Auto accepts TPAs");
    }

    private static final Pattern PATTERN_6B6T =  Pattern.compile(".*] ([A-Za-z0-9_]{1,16}) wants to teleport to you\\.");

    @EventHandler
    public void onMessageReceive(ReceiveMessageEvent event) {
        if (event.getMessage() == null || mc.player == null) return;

        String message = messageCleaner(event.getMessage().getString());

        Matcher matcher = getMatcher(message);
        if (matcher == null) return;

        if (matcher.find()) {
            String username = matcher.group(1);

            if (whitelisted.get().contains(username)) {
                ChatUtils.sendPlayerMsg(String.format("/tpy %s", username));
            }
        }
    }

    private Pattern getPattern() {
        Pattern pattern = null;
        switch (mode.get()) {
            case Mode._6b6t:
                pattern = PATTERN_6B6T;
                break;
            case Mode.Custom:
                pattern = Pattern.compile(custom_pattern.get());
                break;
            default:
                return null;
        }
        return pattern;
    }

    private Matcher getMatcher(String message) {
        try {
            Pattern pattern = getPattern();
            return pattern == null ? null : pattern.matcher(message);
        } catch (PatternSyntaxException e) {
            return null;
        }
    }

    private String messageCleaner(String message) {
        return message.replaceAll("§.", "");
    }

    public enum Mode {
        _6b6t, Custom;

        @Override
        public String toString() {
            return name().replace("_", "");
        }
    }
}
