package com.scapecrafter.followingnotifier;

import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("playerfollowingnotifier")
public interface PlayerFollowingNotifierConfig extends Config
{
    @ConfigItem(
        keyName = "enableCooldown",
        name = "Enable 60-second cooldown",
        description = "Limit notifications to once per player every 60 seconds",
        position = 0
    )
    default boolean enableCooldown()
    {
        return false;
    }

    @ConfigItem(
        keyName = "notificationMessage",
        name = "Notification message",
        description = "Use {player} to insert the player's username",
        position = 1
    )
    default String notificationMessage()
    {
        return "{player} is following you!";
    }

    @ConfigItem(
        keyName = "notificationColor",
        name = "Notification color",
        description = "Choose the color of the chat notification",
        position = 2
    )
    default Color notificationColor()
    {
        return Color.RED;
    }
}

