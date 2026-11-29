package com.vontade.registry;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.PushReaction;

import com.vontade.VontadeMod;
import com.vontade.block.ConstrutoBlock;
import com.vontade.block.LanternaBlock;

public final class ModBlocks {
	/**
	 * Bloco de "luz sólida" criado pelo anel. Não tem item, não dropa nada e some sozinho
	 * por tick agendado. Pistões o destroem (senão daria para "roubar" construtos permanentes).
	 */
	public static final Block CONSTRUTO = register(
			ResourceKey.create(Registries.BLOCK, VontadeMod.id("construto")),
			ConstrutoBlock::new,
			BlockBehaviour.Properties.of()
					.strength(1.5F, 6.0F)
					.sound(SoundType.AMETHYST)
					.lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 7 : 0)
					.noOcclusion()
					.pushReaction(PushReaction.POPPED)
					.isValidSpawn((state, level, pos, entityType) -> false)
					.isRedstoneConductor((state, level, pos) -> false)
					.isSuffocating((state, level, pos) -> false)
	);

	/** Onde o anel é recarregado. */
	public static final Block LANTERNA = register(
			blockItemId("lanterna"),
			LanternaBlock::new,
			BlockBehaviour.Properties.of()
					.strength(3.5F)
					.requiresCorrectToolForDrops()
					.sound(SoundType.LANTERN)
					.lightLevel(state -> 15)
					.noOcclusion()
	);

	private ModBlocks() {
	}

	private static BlockItemId blockItemId(String name) {
		Identifier id = VontadeMod.id(name);
		return BlockItemId.create(id, id);
	}

	private static Block register(ResourceKey<Block> key, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		Block block = factory.apply(properties.setId(key));
		return Registry.register(BuiltInRegistries.BLOCK, key, block);
	}

	private static Block register(BlockItemId id, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		Block block = register(id.block(), factory, properties);
		BlockItem blockItem = new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(id.item()));
		Registry.register(BuiltInRegistries.ITEM, id.item(), blockItem);
		return block;
	}

	public static void initialize() {
		// Carrega a classe.
	}
}
