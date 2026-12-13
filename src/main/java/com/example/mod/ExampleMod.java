package com.example.mod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class ExampleMod implements ModInitializer {
    public static final String MOD_ID = "autosmelt";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // All furnace-smeltable ores → their smelted result
    private static final Map<Block, ItemStack> SMELT_MAP = Map.ofEntries(
            // Overworld ores
            Map.entry(Blocks.IRON_ORE, new ItemStack(Items.IRON_INGOT)),
            Map.entry(Blocks.DEEPSLATE_IRON_ORE, new ItemStack(Items.IRON_INGOT)),
            Map.entry(Blocks.GOLD_ORE, new ItemStack(Items.GOLD_INGOT)),
            Map.entry(Blocks.DEEPSLATE_GOLD_ORE, new ItemStack(Items.GOLD_INGOT)),
            Map.entry(Blocks.COPPER_ORE, new ItemStack(Items.COPPER_INGOT)),
            Map.entry(Blocks.DEEPSLATE_COPPER_ORE, new ItemStack(Items.COPPER_INGOT)),

            // Nether ores
            Map.entry(Blocks.NETHER_GOLD_ORE, new ItemStack(Items.GOLD_INGOT)),
            Map.entry(Blocks.ANCIENT_DEBRIS, new ItemStack(Items.NETHERITE_SCRAP)),

            // Also support raw ore blocks if desired (optional but nice)
            Map.entry(Blocks.RAW_IRON_BLOCK, new ItemStack(Items.IRON_INGOT, 9)),
            Map.entry(Blocks.RAW_GOLD_BLOCK, new ItemStack(Items.GOLD_INGOT, 9)),
            Map.entry(Blocks.RAW_COPPER_BLOCK, new ItemStack(Items.COPPER_INGOT, 9))
    );

    @Override
    public void onInitialize() {
        LOGGER.info("AutoSmelt loaded! Supports all major ores including Ancient Debris.");

        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (world.isClient) return;

            Block block = state.getBlock();
            ItemStack smelted = SMELT_MAP.get(block);

            if (smelted != null && player instanceof ServerPlayerEntity serverPlayer) {
                // Remove the normal ore / raw drops
                world.getEntitiesByClass(ItemEntity.class,
                        new net.minecraft.util.math.Box(pos).expand(1.5),
                        item -> {
                            var stack = item.getStack();
                            return stack.isOf(block.asItem())
                                    || stack.isOf(Items.RAW_IRON)
                                    || stack.isOf(Items.RAW_GOLD)
                                    || stack.isOf(Items.RAW_COPPER);
                        }
                ).forEach(ItemEntity::discard);

                // Drop the smelted version
                ItemStack drop = smelted.copy();
                Block.dropStack(world, pos, drop);

                // XP reward (a bit more for Ancient Debris)
                int xp = (block == Blocks.ANCIENT_DEBRIS) ? 3 : 1;
                serverPlayer.addExperience(xp);
            }
        });
    }
}
