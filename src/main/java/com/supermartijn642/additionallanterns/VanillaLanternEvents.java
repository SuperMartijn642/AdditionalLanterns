package com.supermartijn642.additionallanterns;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;

/**
 * Created 25/01/2023 by SuperMartijn642
 */
public class VanillaLanternEvents {

    public static void registerEventHandlers(){
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, VanillaLanternEvents::handleInteractWithLantern);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, VanillaLanternEvents::handleLanternPlacement);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, VanillaLanternEvents::handleLanternRedstone);
    }

    private static void handleInteractWithLantern(PlayerInteractEvent.RightClickBlock e){
        if(e.getEntity().isSpectator())
            return;

        Level level = e.getLevel();
        // Replace the vanilla lantern with Additional Lantern's lantern when right-clicked
        BlockPos clickedPos = e.getPos();
        BlockState oldState = level.getBlockState(clickedPos);
        LanternMaterial material = LanternMaterial.fromVanillaLantern(oldState.getBlock());
        if(material != null){
            // Let vanilla handle sneaking with an item
            if(e.getEntity().isSecondaryUseActive() && !e.getItemStack().isEmpty())
                return;
            e.setCanceled(true);
            e.setCancellationResult(level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
            if(!level.isClientSide){
                BlockState newState = material.getLanternBlock().defaultBlockState()
                    .setValue(LanternBlock.ON, false)
                    .setValue(LanternBlock.REDSTONE, level.hasNeighborSignal(clickedPos))
                    .setValue(LanternBlock.HANGING, oldState.getValue(BlockStateProperties.HANGING))
                    .setValue(LanternBlock.WATERLOGGED, oldState.getValue(BlockStateProperties.WATERLOGGED));
                level.setBlock(clickedPos, newState, 1 | 2);
            }
        }
    }

    private static void handleLanternPlacement(BlockEvent.EntityPlaceEvent e){
        LevelAccessor level = e.getLevel();
        // Replace Additional Lantern's lantern with the vanilla lantern when it's on and not powered
        if(!level.isClientSide()){
            BlockState oldState = e.getPlacedBlock();
            LanternMaterial material = LanternMaterial.fromVanillaLantern(oldState.getBlock());
            if(oldState.getBlock() instanceof LanternBlock && ((LanternBlock)oldState.getBlock()).material.getVanillaLanternBlock() != null && ((LanternBlock)oldState.getBlock()).color == null && oldState.getValue(LanternBlock.ON) && !oldState.getValue(LanternBlock.REDSTONE)){
                BlockState newState = ((LanternBlock)oldState.getBlock()).material.getVanillaLanternBlock().defaultBlockState()
                    .setValue(BlockStateProperties.HANGING, oldState.getValue(LanternBlock.HANGING))
                    .setValue(BlockStateProperties.WATERLOGGED, oldState.getValue(LanternBlock.WATERLOGGED));
                level.setBlock(e.getPos(), newState, 1 | 2);
            }
            if(material != null && level instanceof Level && ((Level)level).hasNeighborSignal(e.getPos())){
                BlockState newState = material.getLanternBlock().defaultBlockState()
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
            LanternMaterial material = LanternMaterial.fromVanillaLantern(oldState.getBlock());
            if(material != null && level instanceof Level && ((Level)level).hasNeighborSignal(pos)){
                BlockState newState = material.getLanternBlock().defaultBlockState()
                    .setValue(LanternBlock.REDSTONE, true)
                    .setValue(LanternBlock.HANGING, oldState.getValue(BlockStateProperties.HANGING))
                    .setValue(LanternBlock.WATERLOGGED, oldState.getValue(BlockStateProperties.WATERLOGGED));
                level.setBlock(pos, newState, 1 | 2);
            }
        }
    }
}
