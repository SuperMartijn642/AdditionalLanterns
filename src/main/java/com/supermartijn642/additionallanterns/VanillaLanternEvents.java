package com.supermartijn642.additionallanterns;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.listener.Priority;

/**
 * Created 25/01/2023 by SuperMartijn642
 */
public class VanillaLanternEvents {

    public static void registerEventHandlers(){
        PlayerInteractEvent.RightClickBlock.BUS.addListener(Priority.LOWEST, VanillaLanternEvents::handleInteractWithLantern);
        BlockEvent.EntityPlaceEvent.BUS.addListener(Priority.LOWEST, VanillaLanternEvents::handleLanternPlacement);
        BlockEvent.NeighborNotifyEvent.BUS.addListener(Priority.LOWEST, VanillaLanternEvents::handleLanternRedstone);
    }

    private static boolean handleInteractWithLantern(PlayerInteractEvent.RightClickBlock e){
        if(e.getEntity().isSpectator())
            return false;

        Level level = e.getLevel();
        // Replace the vanilla lantern with Additional Lantern's lantern when right-clicked
        BlockPos clickedPos = e.getPos();
        BlockState oldState = level.getBlockState(clickedPos);
        if(oldState.getBlock() == Blocks.LANTERN){
            // Let vanilla handle sneaking with an item
            if(e.getEntity().isSecondaryUseActive() && !e.getItemStack().isEmpty())
                return false;
            e.setCancellationResult(level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
            if(!level.isClientSide){
                BlockState newState = LanternMaterial.NORMAL.getLanternBlock().defaultBlockState()
                    .setValue(LanternBlock.ON, false)
                    .setValue(LanternBlock.REDSTONE, level.hasNeighborSignal(clickedPos))
                    .setValue(LanternBlock.HANGING, oldState.getValue(BlockStateProperties.HANGING))
                    .setValue(LanternBlock.WATERLOGGED, oldState.getValue(BlockStateProperties.WATERLOGGED));
                level.setBlock(clickedPos, newState, 1 | 2);
            }
            return true;
        }
        return false;
    }

    private static void handleLanternPlacement(BlockEvent.EntityPlaceEvent e){
        LevelAccessor level = e.getLevel();
        // Replace Additional Lantern's lantern with the vanilla lantern when it's on and not powered
        if(!level.isClientSide()){
            BlockState oldState = e.getPlacedBlock();
            if(oldState.getBlock() == LanternMaterial.NORMAL.getLanternBlock() && oldState.getValue(LanternBlock.ON) && !oldState.getValue(LanternBlock.REDSTONE)){
                BlockState newState = Blocks.LANTERN.defaultBlockState()
                    .setValue(BlockStateProperties.HANGING, oldState.getValue(LanternBlock.HANGING))
                    .setValue(BlockStateProperties.WATERLOGGED, oldState.getValue(LanternBlock.WATERLOGGED));
                level.setBlock(e.getPos(), newState, 1 | 2);
            }
            if(oldState.getBlock() == Blocks.LANTERN && e.getLevel().hasNeighborSignal(e.getPos())){
                BlockState newState = LanternMaterial.NORMAL.getLanternBlock().defaultBlockState()
                    .setValue(BlockStateProperties.HANGING, oldState.getValue(LanternBlock.HANGING))
                    .setValue(BlockStateProperties.WATERLOGGED, oldState.getValue(LanternBlock.WATERLOGGED))
                    .setValue(LanternBlock.REDSTONE, true);
                level.setBlock(e.getPos(), newState, 1 | 2);
            }
        }
    }

    private static void handleLanternRedstone(BlockEvent.NeighborNotifyEvent e){
        LevelAccessor level = e.getLevel();
        BlockPos originatingPos = e.getPos();
        for(Direction direction : e.getNotifiedSides()){
            BlockPos pos = originatingPos.relative(direction);
            BlockState oldState = level.getBlockState(pos);
            // Replace the vanilla lantern with Additional Lantern's lantern when it's powered
            if(oldState.getBlock() == Blocks.LANTERN && level instanceof Level && ((Level)level).hasNeighborSignal(pos)){
                BlockState newState = LanternMaterial.NORMAL.getLanternBlock().defaultBlockState()
                    .setValue(LanternBlock.REDSTONE, true)
                    .setValue(LanternBlock.HANGING, oldState.getValue(BlockStateProperties.HANGING))
                    .setValue(LanternBlock.WATERLOGGED, oldState.getValue(BlockStateProperties.WATERLOGGED));
                level.setBlock(pos, newState, 1 | 2);
            }
        }
    }
}
