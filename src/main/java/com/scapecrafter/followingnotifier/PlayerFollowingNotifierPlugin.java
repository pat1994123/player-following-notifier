package com.scapecrafter.followingnotifier;

import com.google.inject.Provides;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Actor;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.events.InteractingChanged;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@PluginDescriptor(
    name = "Player Following Notifier",
    description = "Provides customizable player following notifications based on player interaction events."
)
public class PlayerFollowingNotifierPlugin extends Plugin
{
    @Inject
    private Client client;

    @Inject
    private PlayerFollowingNotifierConfig config;

    private final Map<String, Long> notificationCooldowns = new HashMap<>();

    @Provides
    PlayerFollowingNotifierConfig provideConfig(ConfigManager configManager)
    {
        return configManager.getConfig(PlayerFollowingNotifierConfig.class);
    }

    private boolean canNotifyPlayer(String playerName)
    {
        if (!config.enableCooldown())
        {
            notificationCooldowns.clear();
            return true;
        }
        long now = System.nanoTime();
        String key = playerName.toLowerCase(Locale.ROOT);
        Long last = notificationCooldowns.get(key);
        if (last != null && now - last < 60_000_000_000L)
        {
            return false;
        }
        notificationCooldowns.put(key, now);
        return true;
    }

    @Subscribe
    public void onInteractingChanged(InteractingChanged event)
    {
        if (client.getGameState() != GameState.LOGGED_IN)
        {
            return;
        }
        Actor source = event.getSource();
        Player local = client.getLocalPlayer();
        if (!(source instanceof Player) || source == local || local == null)
        {
            return;
        }
        if (event.getTarget() == local)
        {
            Player other = (Player) source;

            // Only notify when the player is within one tile.
            if (other.getWorldLocation().distanceTo(local.getWorldLocation()) > 1)
            {
                return;
            }
            String name = other.getName() == null ? "unknown player" : other.getName();
            if (canNotifyPlayer(name))
            {
                showFollowingNotification(config.notificationMessage().replace("{player}", name));
            }
        }
    }

    private void showFollowingNotification(String message)
    {
        if (client != null && client.getGameState() == GameState.LOGGED_IN)
        {
            client.addChatMessage(ChatMessageType.GAMEMESSAGE, "",
                "<col=" + String.format("%06x", config.notificationColor().getRGB() & 0xFFFFFF)
                    + ">" + message + "</col>", null);
        }
    }
}
