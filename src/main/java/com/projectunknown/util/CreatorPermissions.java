package com.projectunknown.util;

import net.minecraft.server.level.ServerPlayer;

/** The one place that decides who may use creator tools. Only ever called on the server. */
public final class CreatorPermissions {
    private CreatorPermissions() {}

    public static boolean isCreator(ServerPlayer player) {
        // World owner in single-player, or operator level 2+ in multiplayer.
        return player.server.isSingleplayerOwner(player.getGameProfile()) || player.hasPermissions(2);
    }
}
