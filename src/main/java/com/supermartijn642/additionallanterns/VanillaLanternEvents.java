package com.supermartijn642.additionallanterns;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Created 25/01/2023 by SuperMartijn642
 */
public class VanillaLanternEvents {

    public static void registerEventHandlers(){
        UseBlockCallback.EVENT.register(VanillaLanternEvents::handleInteractWithLantern);
    }

    private static InteractionResult handleInteractWithLantern(Player player, Level level, InteractionHand hand, BlockHitResult hitResult){
        if(player.isSpectator())
            return InteractionResult.PASS;

        // Replace the vanilla lantern with Additional Lantern's lantern when right-clicked
        BlockPos clickedPos = hitResult.getBlockPos();
        BlockState oldState = level.getBlockState(clickedPos);
        LanternMaterial material = LanternMaterial.fromVanillaLantern(oldState.getBlock());
        if(material != null){
            // Let vanilla handle sneaking with an item
            if(player.isSecondaryUseActive() && !player.getItemInHand(hand).isEmpty())
                return InteractionResult.PASS;
            if(!level.isClientSide){
                BlockState newState = material.getLanternBlock().defaultBlockState()
                    .setValue(LanternBlock.ON, false)
                    .setValue(LanternBlock.REDSTONE, level.hasNeighborSignal(clickedPos))
                    .setValue(LanternBlock.HANGING, oldState.getValue(BlockStateProperties.HANGING))
                    .setValue(LanternBlock.WATERLOGGED, oldState.getValue(BlockStateProperties.WATERLOGGED));
                level.setBlock(clickedPos, newState, 1 | 2);
            }
            return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    public static BlockState getLanternPlacement(Block block, BlockPlaceContext context){
        Level level = context.getLevel();
        // Place Additional Lantern's lantern instead of vanilla lantern when the block position is powered
        if(!level.isClientSide()){
            if(context.getLevel().hasNeighborSignal(context.getClickedPos())){
                return LanternMaterial.fromVanillaLantern(block).getLanternBlock().defaultBlockState()
                    .setValue(LanternBlock.REDSTONE, true);
            }
        }
        return null;
    }

    public static void handleLanternRedstone(Level level, BlockPos pos){
        BlockState oldState = level.getBlockState(pos);
        // Replace the vanilla lantern with Additional Lantern's lantern when it's powered
        LanternMaterial material = LanternMaterial.fromVanillaLantern(oldState.getBlock());
        if(material != null && level.hasNeighborSignal(pos)){
            BlockState newState = material.getLanternBlock().defaultBlockState()
                .setValue(LanternBlock.REDSTONE, true)
                .setValue(LanternBlock.HANGING, oldState.getValue(BlockStateProperties.HANGING))
                .setValue(LanternBlock.WATERLOGGED, oldState.getValue(BlockStateProperties.WATERLOGGED));
            level.setBlock(pos, newState, 1 | 2);
        }
    }
}
