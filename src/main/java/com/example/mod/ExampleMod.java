package com.example;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class ExampleMod implements ModInitializer {
    public static final String MOD_ID = "example_mod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // Ore → Smelted result
    private static final Map<Block, ItemStack> SMELT_MAP = Map.of(
            Blocks.IRON_ORE, new ItemStack(Items.IRON_INGOT),
            Blocks.DEEPSLATE_IRON_ORE, new ItemStack(Items.IRON_INGOT),
            Blocks.GOLD_ORE, new ItemStack(Items.GOLD_INGOT),
            Blocks.DEEPSLATE_GOLD_ORE, new ItemStack(Items.GOLD_INGOT),
            Blocks.COPPER_ORE, new ItemStack(Items.COPPER_INGOT),
            Blocks.DEEPSLATE_COPPER_ORE, new ItemStack(Items.COPPER_INGOT)
    );

    @Override
    public void onInitialize() {
        LOGGER.info("Auto-Smelt mod loaded!");

        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (world.isClient) return;

            Block block = state.getBlock();
            ItemStack smelted = SMELT_MAP.get(block);

            if (smelted != null && player instanceof ServerPlayerEntity serverPlayer) {
                // Remove the normal ore drops
                world.getEntitiesByClass(ItemEntity.class,
                        new net.minecraft.util.math.Box(pos).expand(1.5),
                        item -> item.getStack().isOf(block.asItem())
                ).forEach(ItemEntity::discard);

                // Drop the smelted version
                ItemStack drop = smelted.copy();
                Block.dropStack(world, pos, drop);

                // Optional: small XP reward like a furnace
                serverPlayer.addExperience(1);
            }
        });
    }
}
