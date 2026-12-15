package dev.astral.addon.modules;

import dev.astral.addon.AstralAddon;
import meteordevelopment.meteorclient.events.game.ReceiveMessageEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

    private String pattern6b6t = ".*] (.*) wants to teleport to you\\.";

    @EventHandler()
    public void onMessageReceive(ReceiveMessageEvent event) {
        if (event.getMessage() == null || mc.player == null) return;

        String message = MessageCleaner(event.getMessage().getString());

        if (PatternMatch(message)) {
            String username = GetUsername(message);

            if (whitelisted.get().contains(username)) {
                ChatUtils.sendPlayerMsg(String.format("/tpy %s", username));
            }
        }
    }

    private String GetUsername(String message) {
        Pattern pattern = GetPattern();
        assert pattern != null;
        Matcher matcher = pattern.matcher(message);

        if (matcher.matches()) {
            return matcher.group(1);
        }
        return null;
    }

    private Pattern GetPattern() {
        Pattern pattern = null;
        switch (mode.get()) {
            case Mode._6b6t:
                pattern = Pattern.compile(pattern6b6t);
                break;
            case Mode.Custom:
                pattern = Pattern.compile(custom_pattern.get());
                break;
            default:
                return null;
        }
        return pattern;
    }
    private boolean PatternMatch(String message) {
        Pattern pattern = GetPattern();
        assert pattern != null;
        return pattern.matcher(message).find();
    }

    private String MessageCleaner(String message) {
        StringBuilder newMessage = new StringBuilder();
        for (int i = 0; i < message.length(); i++) {
            char current = message.charAt(i);
            if (current == '§' || !StandardCharsets.US_ASCII.newEncoder().canEncode(current)) {
                i++;
            } else {
                newMessage.append(current);
            }
        }
        return newMessage.toString();
    }

    public enum Mode {
        _6b6t, Custom;

        @Override
        public String toString() {
            return name().replace("_", "");
        }
    }
}
