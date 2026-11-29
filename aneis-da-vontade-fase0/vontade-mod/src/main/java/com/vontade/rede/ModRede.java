package com.vontade.rede;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import com.vontade.portador.SelecaoHabilidade;

/** Registro dos pacotes de rede e dos tratadores do lado do servidor. */
public final class ModRede {
	private ModRede() {
	}

	public static void initialize() {
		// Cliente → servidor
		PayloadTypeRegistry.serverboundPlay().register(SelecionarHabilidadePayload.TYPE, SelecionarHabilidadePayload.CODEC);

		// O Fabric roda este tratador na thread principal do servidor.
		ServerPlayNetworking.registerGlobalReceiver(SelecionarHabilidadePayload.TYPE,
				(payload, context) -> SelecaoHabilidade.selecionar(context.player(), payload.indice()));
	}
}
