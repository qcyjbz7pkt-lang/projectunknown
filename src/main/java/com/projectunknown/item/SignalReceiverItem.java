package com.projectunknown.item;

import com.projectunknown.registry.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Right-click to find the nearest Signal Block (24 blocks sideways, 12 up or down). */
public class SignalReceiverItem extends Item {
    public SignalReceiverItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        BlockPos origin = player.blockPosition();
        double best = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-24, -12, -24), origin.offset(24, 12, 24))) {
            if (level.isLoaded(pos) && level.getBlockState(pos).is(ModContent.SIGNAL_BLOCK)) {
                best = Math.min(best, pos.distSqr(origin));
            }
        }

        if (best == Double.MAX_VALUE) {
            player.displayClientMessage(Component.translatable("message.projectunknown.no_signal"), true);
        } else {
            player.displayClientMessage(Component.translatable("message.projectunknown.signal",
                    (int) Math.round(Math.sqrt(best))), true);
            level.playSound(null, origin, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 1.0f);
        }
        return InteractionResult.SUCCESS;
    }
}
