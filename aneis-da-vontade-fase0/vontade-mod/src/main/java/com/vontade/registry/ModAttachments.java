package com.vontade.registry;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

import com.vontade.VontadeMod;
import com.vontade.portador.EstadoPortador;

public final class ModAttachments {
	/**
	 * Estado do portador do anel.
	 * Sincronizado com todos os clientes porque, nas próximas fases, outros jogadores
	 * precisam ver a aura, o traje e a lanterna de quem está usando o anel.
	 * O pacote é minúsculo (3 números VarInt) e só é enviado quando o valor muda.
	 */
	public static final AttachmentType<EstadoPortador> ESTADO = AttachmentRegistry.create(
			VontadeMod.id("estado_portador"),
			builder -> builder
					.initializer(() -> EstadoPortador.PADRAO)
					.persistent(EstadoPortador.CODEC)
					.copyOnDeath()
					.syncWith(EstadoPortador.STREAM_CODEC, AttachmentSyncPredicate.all())
	);

	private ModAttachments() {
	}

	public static void initialize() {
		// Carrega a classe.
	}
}
