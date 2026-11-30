package com.vontade.rede;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import com.vontade.portador.SelecaoHabilidade;
import com.vontade.power.UsoAnel;

/** Registro dos pacotes de rede e dos tratadores do lado do servidor. */
public final class ModRede {
	private ModRede() {
	}

	public static void initialize() {
		// Cliente → servidor
		PayloadTypeRegistry.serverboundPlay().register(SelecionarHabilidadePayload.TYPE, SelecionarHabilidadePayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(AcaoAnelPayload.TYPE, AcaoAnelPayload.CODEC);

		// O Fabric roda estes tratadores na thread principal do servidor.
		ServerPlayNetworking.registerGlobalReceiver(SelecionarHabilidadePayload.TYPE,
				(payload, context) -> SelecaoHabilidade.selecionar(context.player(), payload.indice(), payload.direcao()));

		ServerPlayNetworking.registerGlobalReceiver(AcaoAnelPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			if (player.isSpectator()) {
				return;
			}
			ServerLevel level = (ServerLevel) player.level();
			switch (payload.acao()) {
				case AcaoAnelPayload.USAR -> UsoAnel.usarEquipado(level, player);
				case AcaoAnelPayload.RECARREGAR -> UsoAnel.recarregarComBateria(level, player);
				default -> {
					// Código desconhecido: ignora (cliente de outra versão).
				}
			}
		});
	}
}
