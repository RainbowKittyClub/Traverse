package com.terraformersmc.traverse.init.helpers;

import com.terraformersmc.traverse.Traverse;
import com.terraformersmc.terraform.wood.api.polymer.TerraformPolymer;
import com.terraformersmc.traverse.polymer.TraversePolymerBlockHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import org.jspecify.annotations.NullMarked;

import java.util.List;
import java.util.function.Function;

@NullMarked
public class TraverseRegistry {
	@SuppressWarnings("UnnecessaryReturnStatement")
	private TraverseRegistry() {
		return;
	}

	/*
	 * Blocks and Items
	 */

	/**
	 * Registers a sign block.
	 * <br/>
	 * In addition to registering the block, this method also registers the block as a support for its block entity.
	 *
	 * @param name Name ({@link Identifier} path string) of the block
	 * @param factory Factory function to create {@link Block} from properties
	 * @param properties {@link BlockBehaviour.Properties} of the block
	 * @return Newly registered {@link Block}
	 */
	public static <S extends SignBlock> S registerSignBlock(String name, Function<BlockBehaviour.Properties, S> factory, BlockBehaviour.Properties properties) {
		S block = register(name, factory, properties);

		if (block instanceof StandingSignBlock || block instanceof WallSignBlock) {
			BlockEntityTypes.SIGN.addValidBlock(block);
		} else if (block instanceof CeilingHangingSignBlock || block instanceof WallHangingSignBlock) {
			BlockEntityTypes.HANGING_SIGN.addValidBlock(block);
		} else {
			throw new IllegalArgumentException("This method only accepts vanilla sign blocks and descendants!");
		}

		return block;
	}

	/**
	 * Registers a block.
	 *
	 * @param name Name ({@link Identifier} path string) of the block
	 * @param factory Factory function to create {@link Block} from properties
	 * @param properties {@link BlockBehaviour.Properties} of the block
	 * @return Newly registered {@link Block}
	 */
	public static <B extends Block> B register(String name, Function<BlockBehaviour.Properties, B> factory, BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Traverse.MOD_ID, name));
		B block = factory.apply(properties.setId(key));

		return Registry.register(BuiltInRegistries.BLOCK, key, TerraformPolymer.block(key, block, TraversePolymerBlockHelper.INSTANCE));
	}

	/**
	 * Registers a block item with the given properties and associates it with its block.
	 * <br/>
	 * This method applies {@code properties.useBlockDescriptionPrefix()}.
	 *
	 * @param name Name ({@link Identifier} path string) of the block item
	 * @param block {@link Block} to associate to the block item
	 * @param properties {@link Item.Properties} of the block item
	 * @return Newly created {@link BlockItem}
	 */
	public static BlockItem registerBlockItem(String name, Block block, Item.Properties properties) {
		return register(name, settings -> new BlockItem(block, settings), properties.useBlockDescriptionPrefix());
	}

	/**
	 * Registers an item.
	 * <br/>
	 * When using this method directly, the caller should apply
	 * {@code properties.useBlockDescriptionPrefix()} if desired.
	 *
	 * @param name Name ({@link Identifier} path string) of the item
	 * @param factory Factory function to create {@link Item} from properties
	 * @param properties {@link Item.Properties} of the item
	 * @return Newly registered {@link Item}
	 */
	public static <I extends Item> I register(String name, Function<Item.Properties, I> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Traverse.MOD_ID, name));
		I item = factory.apply(properties.setId(key));

		if (item instanceof BlockItem blockItem) {
			blockItem.registerBlocks(Item.BY_BLOCK, blockItem);
		}

		return Registry.register(BuiltInRegistries.ITEM, key, TerraformPolymer.item(item));
	}

	/*
	 * Features
	 */

	/**
	 * Creates and registers a placed feature (during datagen).  The placed feature will be created with
	 * the provided placement modifiers and registered to the provided registerable under the provided key.
	 *
	 * @param registerable A registration-capable abstraction of a registry of placed features
	 * @param key {@link ResourceKey} of {@link PlacedFeature} being registered
	 * @param feature {@link ResourceKey} of {@link Feature} being placed
	 * @param placementModifiers Any {@link PlacementModifier}(s) to apply to {@link Feature} being registered
	 */
	public static void register(BootstrapContext<PlacedFeature> registerable, ResourceKey<PlacedFeature> key, ResourceKey<Feature> feature, PlacementModifier... placementModifiers) {
		register(registerable, key, feature, List.of(placementModifiers));
	}

	/**
	 * Creates and registers a placed feature (during datagen).  The placed feature will be created with
	 * the provided placement modifiers and registered to the provided registerable under the provided key.
	 *
	 * @param registerable A registration-capable abstraction of a registry of placed features
	 * @param key {@link ResourceKey} of {@link PlacedFeature} being registered
	 * @param feature {@link ResourceKey} of {@link Feature} being placed
	 * @param placementModifiers {@link List} of {@link PlacementModifier}(s) to apply to {@link Feature} being registered
	 */
	public static void register(BootstrapContext<PlacedFeature> registerable, ResourceKey<PlacedFeature> key, ResourceKey<Feature> feature, List<PlacementModifier> placementModifiers) {
		PlacementUtils.register(registerable, key,
			registerable.lookup(Registries.FEATURE).getOrThrow(feature),
			placementModifiers);
	}
}
