package com.vontade.rede;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import com.vontade.VontadeMod;

/**
 * Pacote cliente → servidor para as teclas de ação do anel.
 * Um só pacote com um código pequeno, em vez de um pacote por tecla.
 */
public record AcaoAnelPayload(int acao) implements CustomPacketPayload {
	/** Tecla V: usar a habilidade selecionada com o anel equipado. */
	public static final int USAR = 0;
	/** Tecla B: recarregar o anel com a bateria equipada. */
	public static final int RECARREGAR = 1;

	public static final CustomPacketPayload.Type<AcaoAnelPayload> TYPE =
			new CustomPacketPayload.Type<>(VontadeMod.id("acao_anel"));

	public static final StreamCodec<RegistryFriendlyByteBuf, AcaoAnelPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, AcaoAnelPayload::acao,
			AcaoAnelPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
