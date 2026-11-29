package com.vontade.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

import com.vontade.VontadeMod;

public final class ModTags {
	/**
	 * Criaturas que o anel não consegue afetar (a fraqueza clássica ao amarelo).
	 * Editável por datapack: data/vontade/tags/entity_type/impureza_amarela.json
	 */
	public static final TagKey<EntityType<?>> IMPUREZA_AMARELA =
			TagKey.create(Registries.ENTITY_TYPE, VontadeMod.id("impureza_amarela"));

	private ModTags() {
	}
}
