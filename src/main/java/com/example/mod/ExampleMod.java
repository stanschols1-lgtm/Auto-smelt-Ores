package com.example.mod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Box;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Set;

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

            // Raw ore blocks
            Map.entry(Blocks.RAW_IRON_BLOCK, new ItemStack(Items.IRON_INGOT, 9)),
            Map.entry(Blocks.RAW_GOLD_BLOCK, new ItemStack(Items.GOLD_INGOT, 9)),
            Map.entry(Blocks.RAW_COPPER_BLOCK, new ItemStack(Items.COPPER_INGOT, 9))
    );

    // Items that should be removed (raw drops)
    private static final Set<Item> RAW_ITEMS = Set.of(
            Items.RAW_IRON,
            Items.RAW_GOLD,
            Items.RAW_COPPER,
            Items.IRON_ORE,
            Items.DEEPSLATE_IRON_ORE,
            Items.GOLD_ORE,
            Items.DEEPSLATE_GOLD_ORE,
            Items.COPPER_ORE,
            Items.DEEPSLATE_COPPER_ORE,
            Items.NETHER_GOLD_ORE,
            Items.ANCIENT_DEBRIS,
            Items.RAW_IRON_BLOCK,
            Items.RAW_GOLD_BLOCK,
            Items.RAW_COPPER_BLOCK
    );

    @Override
    public void onInitialize() {
        LOGGER.info("AutoSmelt loaded! Supports all major ores including Ancient Debris.");

        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (world.isClient) return;

            // Skip auto-smelt if the player is using Silk Touch
            ItemStack tool = player.getMainHandStack();
            var silkTouch = world.getRegistryManager()
                    .get(RegistryKeys.ENCHANTMENT)
                    .getEntry(Enchantments.SILK_TOUCH)
                    .orElse(null);

            if (silkTouch != null && EnchantmentHelper.getLevel(silkTouch, tool) > 0) {
                return; // Let normal Silk Touch behavior happen
            }

            Block block = state.getBlock();
            ItemStack smelted = SMELT_MAP.get(block);

            if (smelted != null && player instanceof ServerPlayerEntity serverPlayer) {
                // Aggressively remove any raw ore / raw item drops near the broken block
                Box searchBox = new Box(pos).expand(2.0);

                world.getEntitiesByClass(ItemEntity.class, searchBox, itemEntity -> {
                    Item item = itemEntity.getStack().getItem();
                    return RAW_ITEMS.contains(item);
                }).forEach(itemEntity -> {
                    itemEntity.discard(); // fully removes the entity
                });

                // Drop the smelted version
                ItemStack drop = smelted.copy();
                Block.dropStack(world, pos, drop);

                // XP reward (more for Ancient Debris)
                int xp = (block == Blocks.ANCIENT_DEBRIS) ? 3 : 1;
                serverPlayer.addExperience(xp);
            }
        });
    }
}
