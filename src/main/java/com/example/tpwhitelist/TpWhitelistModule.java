package com.example.tpwhitelist;

import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TpWhitelistModule extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Boolean> autoAccept = sgGeneral.add(new BoolSetting.Builder()
            .name("auto-accept")
            .description("Automatically accept TP requests from whitelisted players.")
            .defaultValue(true)
            .build()
    );

    private final Setting<Boolean> debug = sgGeneral.add(new BoolSetting.Builder()
            .name("debug")
            .description("Show debug messages in chat.")
            .defaultValue(false)
            .build()
    );

    // Pattern matches: [LZW·传送] <username> 想传送到你这里。
    // Color codes (§ + character) are stripped before matching
    private static final Pattern TP_REQUEST_PATTERN = Pattern.compile(
            "\\[LZW[·.]+传送\\]\\s*(\\S+)\\s*想传送到你这里。"
    );

    private final WhitelistManager whitelistManager = new WhitelistManager();
    private long lastAutoAccept = 0;
    private static final long COOLDOWN_MS = 10000; // 10 second cooldown

    public TpWhitelistModule() {
        super(TpWhitelistAddon.CATEGORY, "tp-whitelist", "Auto-accepts TP requests from whitelisted players.");
    }

    @EventHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        if (!autoAccept.get()) return;
        if (!(event.packet instanceof GameMessageS2CPacket packet)) return;

        // Get raw message and strip Minecraft color codes (§ + any char)
        String content = packet.content().getString();
        String stripped = content.replaceAll("\u00a7.", "");

        Matcher matcher = TP_REQUEST_PATTERN.matcher(stripped);
        if (!matcher.matches()) return;

        String requester = matcher.group(1);

        if (debug.get()) {
            info("Detected TP request from: " + requester);
        }

        if (!whitelistManager.isWhitelisted(requester)) {
            if (debug.get()) {
                warning(requester + " is not in whitelist, ignoring.");
            }
            return;
        }

        // Cooldown check
        long now = System.currentTimeMillis();
        if (now - lastAutoAccept < COOLDOWN_MS) {
            if (debug.get()) {
                warning("Cooldown active, skipping auto-accept.");
            }
            return;
        }

        lastAutoAccept = now;
        ChatUtils.sendPlayerMsg("/tpaccept");
        info("Auto-accepted TP request from " + requester);
    }

    public WhitelistManager getWhitelistManager() {
        return whitelistManager;
    }
}
