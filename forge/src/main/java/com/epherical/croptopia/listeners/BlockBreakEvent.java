package com.epherical.croptopia.listeners;

import com.epherical.croptopia.register.Content;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Écorçage du bois de cannelle : donne de la cannelle et pose la bûche écorcée.
 * <p>
 * Portage 26.3 : l'écorçage vanilla passe par le transformateur de blocs {@code minecraft:axe} (données), qui ne
 * déclenche plus {@code BlockToolModificationEvent}. Le clic droit d'une hache sur la cannelle est donc traité ici,
 * avec le même son et la même usure qu'un écorçage vanilla.
 */
public class BlockBreakEvent {

    @SubscribeEvent
    public void onStripCinnamon(PlayerInteractEvent.RightClickBlock event) {
        ItemStack tool = event.getItemStack();
        if (!tool.is(ItemTags.AXES)) return;
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        Block stripped;
        if (state.is(Content.CINNAMON.getLog())) stripped = Content.CINNAMON.getStrippedLog();
        else if (state.is(Content.CINNAMON.getWood())) stripped = Content.CINNAMON.getStrippedWood();
        else return;

        Player player = event.getEntity();
        if (!level.isClientSide()) {
            level.setBlock(pos, stripped.withPropertiesOf(state), Block.UPDATE_ALL_IMMEDIATE);
            level.playSound(null, pos, SoundEvents.AXE_STRIP.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
            if (!player.isCreative()) {
                Block.popResource(level, pos, new ItemStack(Content.CINNAMON));
                tool.hurtAndBreak(1, player, event.getHand());
            }
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
