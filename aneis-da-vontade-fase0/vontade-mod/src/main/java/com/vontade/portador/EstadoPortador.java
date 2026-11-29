package com.vontade.portador;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;

import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;

import com.vontade.registry.ModAttachments;

/**
 * O que o mod guarda sobre cada jogador: a habilidade escolhida, o nível e o XP do anel.
 *
 * Fica "anexado" ao jogador pelo sistema de Data Attachments do Fabric:
 *  - é salvo junto com o jogador (persistente);
 *  - sobrevive à morte;
 *  - é sincronizado com os clientes, então a HUD e a roda (Fase 5) sabem o estado sem pacotes extras.
 *
 * É um record imutável: para mudar, crie um novo com os métodos "com...".
 */
public record EstadoPortador(int habilidade, int nivel, int xp) {
	public static final EstadoPortador PADRAO = new EstadoPortador(0, 1, 0);

	public static final Codec<EstadoPortador> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.optionalFieldOf("habilidade", 0).forGetter(EstadoPortador::habilidade),
			Codec.INT.optionalFieldOf("nivel", 1).forGetter(EstadoPortador::nivel),
			Codec.INT.optionalFieldOf("xp", 0).forGetter(EstadoPortador::xp)
	).apply(instance, EstadoPortador::new));

	public static final StreamCodec<ByteBuf, EstadoPortador> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, EstadoPortador::habilidade,
			ByteBufCodecs.VAR_INT, EstadoPortador::nivel,
			ByteBufCodecs.VAR_INT, EstadoPortador::xp,
			EstadoPortador::new
	);

	public EstadoPortador comHabilidade(int indice) {
		return new EstadoPortador(indice, nivel, xp);
	}

	// ---- Acesso ao estado de uma entidade ----

	public static EstadoPortador de(Entity entity) {
		return alvo(entity).getAttachedOrElse(ModAttachments.ESTADO, PADRAO);
	}

	/** Só no servidor: o Fabric envia a mudança aos clientes automaticamente. */
	public static void definir(Entity entity, EstadoPortador estado) {
		alvo(entity).setAttached(ModAttachments.ESTADO, estado);
	}

	private static AttachmentTarget alvo(Entity entity) {
		// Toda entidade implementa AttachmentTarget em tempo de execução (o Fabric API injeta a interface).
		return (AttachmentTarget) entity;
	}
}
