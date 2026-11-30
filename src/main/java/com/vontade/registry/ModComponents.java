package com.vontade.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;

import com.vontade.VontadeMod;

/** Dados guardados no próprio ItemStack do anel (sincronizados com o cliente em VarInt: 1-2 bytes). */
public final class ModComponents {
	/** Energia guardada no item (anel ou bateria), de 0 até a CAPACIDADE do item. */
	public static final DataComponentType<Integer> ENERGIA = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			VontadeMod.id("energia"),
			DataComponentType.<Integer>builder()
					.persistent(ExtraCodecs.NON_NEGATIVE_INT)
					.networkSynchronized(ByteBufCodecs.VAR_INT)
					.build()
	);

	/**
	 * Antigo índice do construto (versão 1.0). Não é mais usado: a habilidade escolhida
	 * agora fica no jogador (ver EstadoPortador). Continua registrado só para que anéis
	 * de mundos antigos carreguem sem erro.
	 */
	public static final DataComponentType<Integer> MODO = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			VontadeMod.id("modo"),
			DataComponentType.<Integer>builder()
					.persistent(ExtraCodecs.NON_NEGATIVE_INT)
					.networkSynchronized(ByteBufCodecs.VAR_INT)
					.build()
	);

	/** Capacidade máxima de energia do item. No anel, acompanha o nível do portador. */
	public static final DataComponentType<Integer> CAPACIDADE = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			VontadeMod.id("capacidade"),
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
