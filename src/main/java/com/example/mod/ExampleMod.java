package com.example.mod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Random;
import java.util.Set;

public class ExampleMod implements ModInitializer {
    public static final String MOD_ID = "autosmelt";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final Random RANDOM = new Random();

    private static final Map<Block, ItemStack> SMELT_MAP = Map.ofEntries(
            Map.entry(Blocks.IRON_ORE, new ItemStack(Items.IRON_INGOT)),
            Map.entry(Blocks.DEEPSLATE_IRON_ORE, new ItemStack(Items.IRON_INGOT)),
            Map.entry(Blocks.GOLD_ORE, new ItemStack(Items.GOLD_INGOT)),
            Map.entry(Blocks.DEEPSLATE_GOLD_ORE, new ItemStack(Items.GOLD_INGOT)),
            Map.entry(Blocks.COPPER_ORE, new ItemStack(Items.COPPER_INGOT)),
            Map.entry(Blocks.DEEPSLATE_COPPER_ORE, new ItemStack(Items.COPPER_INGOT)),
            Map.entry(Blocks.NETHER_GOLD_ORE, new ItemStack(Items.GOLD_INGOT)),
            Map.entry(Blocks.ANCIENT_DEBRIS, new ItemStack(Items.NETHERITE_SCRAP)),
            Map.entry(Blocks.RAW_IRON_BLOCK, new ItemStack(Items.IRON_INGOT, 9)),
            Map.entry(Blocks.RAW_GOLD_BLOCK, new ItemStack(Items.GOLD_INGOT, 9)),
            Map.entry(Blocks.RAW_COPPER_BLOCK, new ItemStack(Items.COPPER_INGOT, 9))
    );

    private static final Set<Item> RAW_ITEMS = Set.of(
            Items.RAW_IRON, Items.RAW_GOLD, Items.RAW_COPPER,
            Items.IRON_ORE, Items.DEEPSLATE_IRON_ORE,
            Items.GOLD_ORE, Items.DEEPSLATE_GOLD_ORE,
            Items.COPPER_ORE, Items.DEEPSLATE_COPPER_ORE,
            Items.NETHER_GOLD_ORE, Items.ANCIENT_DEBRIS,
            Items.RAW_IRON_BLOCK, Items.RAW_GOLD_BLOCK, Items.RAW_COPPER_BLOCK
    );

    @Override
    public void onInitialize() {
        LOGGER.info("AutoSmelt loaded!");

        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (world.isClient) return;

            // Respect Silk Touch
            ItemStack tool = player.getMainHandStack();
            var silkTouch = world.getRegistryManager()
                    .get(RegistryKeys.ENCHANTMENT)
                    .getEntry(Enchantments.SILK_TOUCH)
                    .orElse(null);

            if (silkTouch != null && EnchantmentHelper.getLevel(silkTouch, tool) > 0) {
                return;
            }

            Block block = state.getBlock();
            ItemStack smelted = SMELT_MAP.get(block);

            if (smelted != null && player instanceof ServerPlayerEntity serverPlayer && world instanceof ServerWorld serverWorld) {
                // Remove raw drops
                Box searchBox = new Box(pos).expand(2.0);
                world.getEntitiesByClass(ItemEntity.class, searchBox, itemEntity ->
                        RAW_ITEMS.contains(itemEntity.getStack().getItem())
                ).forEach(ItemEntity::discard);

                // Drop the normal smelted result
                ItemStack drop = smelted.copy();
                Block.dropStack(world, pos, drop);

                // XP
                int xp = (block == Blocks.ANCIENT_DEBRIS) ? 3 : 1;
                serverPlayer.addExperience(xp);

                // === SURPRISE FEATURES ===

                // 1. Nice feedback: flame particles + furnace sound
                spawnSmeltEffects(serverWorld, pos);

                // 2. Small chance for a bonus ingot (8%)
                if (RANDOM.nextFloat() < 0.08f) {
                    ItemStack bonus = smelted.copy();
                    bonus.setCount(1);
                    Block.dropStack(world, pos, bonus);

                    // Extra flashy particles for the bonus
                    serverWorld.spawnParticles(ParticleTypes.HAPPY_VILLAGER,
                            pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5,
                            12, 0.3, 0.3, 0.3, 0.05);

                    serverWorld.playSound(null, pos, SoundEvents.ENTITY_PLAYER_LEVELUP,
                            SoundCategory.BLOCKS, 0.4f, 1.6f);
                }

                // 3. Ancient Debris has a tiny chance (3%) to drop an extra Netherite Scrap
                if (block == Blocks.ANCIENT_DEBRIS && RANDOM.nextFloat() < 0.03f) {
                    Block.dropStack(world, pos, new ItemStack(Items.NETHERITE_SCRAP));
                    serverWorld.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,
                            pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5,
                            20, 0.4, 0.4, 0.4, 0.02);
                    serverWorld.playSound(null, pos, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                            SoundCategory.BLOCKS, 0.5f, 1.3f);
                }
            }
        });
    }

    private void spawnSmeltEffects(ServerWorld world, BlockPos pos) {
        // Flame particles rising up
        world.spawnParticles(ParticleTypes.FLAME,
                pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5,
                8, 0.25, 0.15, 0.25, 0.01);

        // Smoke for that furnace feel
        world.spawnParticles(ParticleTypes.SMOKE,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                5, 0.2, 0.1, 0.2, 0.01);

        // Classic furnace crackle sound
        world.playSound(null, pos, SoundEvents.BLOCK_FURNACE_FIRE_CRACKLE,
                SoundCategory.BLOCKS, 0.7f, 1.1f);
    }
}
