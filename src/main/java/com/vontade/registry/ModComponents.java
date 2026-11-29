package com.vontade.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;

import com.vontade.VontadeMod;

/** Dados guardados no próprio ItemStack do anel (sincronizados com o cliente em VarInt: 1-2 bytes). */
public final class ModComponents {
	/** Energia do anel, de 0 a {@link com.vontade.power.EnergiaAnel#MAX}. */
	public static final DataComponentType<Integer> ENERGIA = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			VontadeMod.id("energia"),
			DataComponentType.<Integer>builder()
					.persistent(ExtraCodecs.NON_NEGATIVE_INT)
					.networkSynchronized(ByteBufCodecs.VAR_INT)
					.build()
	);

	/** Índice do construto selecionado (ver {@link com.vontade.item.ModoConstruto}). */
	public static final DataComponentType<Integer> MODO = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			VontadeMod.id("modo"),
			DataComponentType.<Integer>builder()
					.persistent(ExtraCodecs.NON_NEGATIVE_INT)
					.networkSynchronized(ByteBufCodecs.VAR_INT)
					.build()
	);

	private ModComponents() {
	}

	public static void initialize() {
		// Carrega a classe (os campos estáticos registram os componentes).
	}
}
