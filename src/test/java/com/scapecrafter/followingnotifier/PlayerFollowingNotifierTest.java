package com.scapecrafter.followingnotifier;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class PlayerFollowingNotifierTest
{
    public static void main(String[] args) throws Exception
    {
        ExternalPluginManager.loadBuiltin(PlayerFollowingNotifierPlugin.class);
        RuneLite.main(args);
    }
}

