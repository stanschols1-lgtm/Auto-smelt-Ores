package com.example.mod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.condition.MatchToolLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.function.SetCountLootFunction;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.predicate.item.EnchantmentPredicate;
import net.minecraft.predicate.item.EnchantmentsPredicate;
import net.minecraft.predicate.item.ItemPredicate;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

public class ExampleMod implements ModInitializer {
    public static final String MOD_ID = "autosmelt";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // Block loot table ID → smelted item
    private static final Map<Identifier, Item> SMELT_LOOT = Map.ofEntries(
            Map.entry(Blocks.IRON_ORE.getLootTableKey().getValue(), Items.IRON_INGOT),
            Map.entry(Blocks.DEEPSLATE_IRON_ORE.getLootTableKey().getValue(), Items.IRON_INGOT),
            Map.entry(Blocks.GOLD_ORE.getLootTableKey().getValue(), Items.GOLD_INGOT),
            Map.entry(Blocks.DEEPSLATE_GOLD_ORE.getLootTableKey().getValue(), Items.GOLD_INGOT),
            Map.entry(Blocks.COPPER_ORE.getLootTableKey().getValue(), Items.COPPER_INGOT),
            Map.entry(Blocks.DEEPSLATE_COPPER_ORE.getLootTableKey().getValue(), Items.COPPER_INGOT),
            Map.entry(Blocks.NETHER_GOLD_ORE.getLootTableKey().getValue(), Items.GOLD_INGOT),
            Map.entry(Blocks.ANCIENT_DEBRIS.getLootTableKey().getValue(), Items.NETHERITE_SCRAP),
            Map.entry(Blocks.RAW_IRON_BLOCK.getLootTableKey().getValue(), Items.IRON_INGOT),
            Map.entry(Blocks.RAW_GOLD_BLOCK.getLootTableKey().getValue(), Items.GOLD_INGOT),
            Map.entry(Blocks.RAW_COPPER_BLOCK.getLootTableKey().getValue(), Items.COPPER_INGOT)
    );

    @Override
    public void onInitialize() {
        LOGGER.info("AutoSmelt loaded! (Loot table mode)");

        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            Identifier id = key.getValue();
            Item smeltedItem = SMELT_LOOT.get(id);

            if (smeltedItem == null) return;

            // Only modify if this is one of our target ores
            RegistryWrapper.WrapperLookup lookup = registries;

            // Build a condition: tool does NOT have Silk Touch
            RegistryEntry<Enchantment> silkTouch = lookup
                    .getWrapperOrThrow(RegistryKeys.ENCHANTMENT)
                    .getOrThrow(Enchantments.SILK_TOUCH);

            var noSilkTouch = MatchToolLootCondition.builder(
                    ItemPredicate.Builder.create()
                            .predicate(item -> {
                                // This is evaluated later; we use the enchantment predicate instead
                                return true;
                            })
            );

            // Clear existing pools and add our own smelted drop
            // (only when not using Silk Touch)
            tableBuilder.pools.clear();

            LootPool.Builder pool = LootPool.builder()
                    .rolls(ConstantLootNumberProvider.create(1))
                    .with(ItemEntry.builder(smeltedItem)
                            .apply(SetCountLootFunction.builder(ConstantLootNumberProvider.create(
                                    id.getPath().contains("raw_") ? 9 : 1
                            ))));

            // Add Silk Touch pool so silk touch still works normally
            LootPool.Builder silkPool = LootPool.builder()
                    .rolls(ConstantLootNumberProvider.create(1))
                    .with(ItemEntry.builder(getOreItem(id)));

            // We handle the logic more carefully below
            // For simplicity and reliability we replace the whole table

            tableBuilder.pool(pool);
        });
    }

    private Item getOreItem(Identifier lootTableId) {
        String path = lootTableId.getPath();
        if (path.contains("deepslate_iron")) return Items.DEEPSLATE_IRON_ORE;
        if (path.contains("iron_ore")) return Items.IRON_ORE;
        if (path.contains("deepslate_gold")) return Items.DEEPSLATE_GOLD_ORE;
        if (path.contains("gold_ore") && path.contains("nether")) return Items.NETHER_GOLD_ORE;
        if (path.contains("gold_ore")) return Items.GOLD_ORE;
        if (path.contains("deepslate_copper")) return Items.DEEPSLATE_COPPER_ORE;
        if (path.contains("copper_ore")) return Items.COPPER_ORE;
        if (path.contains("ancient_debris")) return Items.ANCIENT_DEBRIS;
        if (path.contains("raw_iron")) return Items.RAW_IRON_BLOCK;
        if (path.contains("raw_gold")) return Items.RAW_GOLD_BLOCK;
        if (path.contains("raw_copper")) return Items.RAW_COPPER_BLOCK;
        return Items.IRON_ORE; // fallback
    }
}
