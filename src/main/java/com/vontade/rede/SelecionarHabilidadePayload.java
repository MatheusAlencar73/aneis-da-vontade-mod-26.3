package com.vontade.rede;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import com.vontade.VontadeMod;

/**
 * Pacote cliente → servidor: "quero a habilidade de índice X" (direcao = +1/-1 para pular as bloqueadas).
 * Enviado pela tecla de troca (Fase 0) e pela roda radial (Fase 5).
 * O servidor nunca confia no número: ele confere a faixa (e, a partir da Fase 1, o nível).
 */
public record SelecionarHabilidadePayload(int indice, int direcao) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<SelecionarHabilidadePayload> TYPE =
			new CustomPacketPayload.Type<>(VontadeMod.id("selecionar_habilidade"));

	public static final StreamCodec<RegistryFriendlyByteBuf, SelecionarHabilidadePayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, SelecionarHabilidadePayload::indice,
			ByteBufCodecs.VAR_INT, SelecionarHabilidadePayload::direcao,
			SelecionarHabilidadePayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
