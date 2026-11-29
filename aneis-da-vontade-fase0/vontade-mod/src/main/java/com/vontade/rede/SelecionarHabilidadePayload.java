package com.vontade.rede;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import com.vontade.VontadeMod;

/**
 * Pacote cliente → servidor: "quero usar a habilidade de índice X".
 * Enviado pela tecla de troca (Fase 0) e pela roda radial (Fase 5).
 * O servidor nunca confia no número: ele confere a faixa (e, a partir da Fase 1, o nível).
 */
public record SelecionarHabilidadePayload(int indice) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<SelecionarHabilidadePayload> TYPE =
			new CustomPacketPayload.Type<>(VontadeMod.id("selecionar_habilidade"));

	public static final StreamCodec<RegistryFriendlyByteBuf, SelecionarHabilidadePayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, SelecionarHabilidadePayload::indice,
			SelecionarHabilidadePayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
