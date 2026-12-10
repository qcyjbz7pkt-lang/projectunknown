package com.projectunknown.block;

import com.projectunknown.networking.CreatorResponsePayload;
import com.projectunknown.util.CreatorPermissions;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Right-click to open the creator terminal, with the same permission check as the key. */
public class ResearchTerminalBlock extends Block {
    public ResearchTerminalBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer serverPlayer) {
            ServerPlayNetworking.send(serverPlayer,
                    new CreatorResponsePayload(CreatorPermissions.isCreator(serverPlayer)));
        }
        return InteractionResult.SUCCESS;
    }
}
