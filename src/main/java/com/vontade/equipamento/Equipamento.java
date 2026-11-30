package com.vontade.equipamento;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;

import com.vontade.registry.ModAttachments;

/**
 * Os dois slots próprios do mod: o anel e a bateria equipados.
 *
 * Ficam anexados ao jogador (Data Attachment), são salvos, ficam com o jogador ao morrer
 * (o anel sempre volta para o portador) e são sincronizados com todos os clientes,
 * porque na Fase 1B outros jogadores vão VER o anel no dedo e a bateria em órbita.
 */
public record Equipamento(ItemStack anel, ItemStack bateria) {
	public static final int SLOT_ANEL = 0;
	public static final int SLOT_BATERIA = 1;

	public static final Equipamento VAZIO = new Equipamento(ItemStack.EMPTY, ItemStack.EMPTY);

	public static final Codec<Equipamento> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			ItemStack.OPTIONAL_CODEC.optionalFieldOf("anel", ItemStack.EMPTY).forGetter(Equipamento::anel),
			ItemStack.OPTIONAL_CODEC.optionalFieldOf("bateria", ItemStack.EMPTY).forGetter(Equipamento::bateria)
	).apply(instance, Equipamento::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, Equipamento> STREAM_CODEC = StreamCodec.composite(
			ItemStack.OPTIONAL_STREAM_CODEC, Equipamento::anel,
			ItemStack.OPTIONAL_STREAM_CODEC, Equipamento::bateria,
			Equipamento::new
	);

	public ItemStack get(int slot) {
		return slot == SLOT_ANEL ? anel : bateria;
	}

	public Equipamento com(int slot, ItemStack stack) {
		return slot == SLOT_ANEL ? new Equipamento(stack, bateria) : new Equipamento(anel, stack);
	}

	// ---- Acesso ----

	public static Equipamento de(Entity entity) {
		return ((AttachmentTarget) entity).getAttachedOrElse(ModAttachments.EQUIPAMENTO, VAZIO);
	}

	public static void definir(Entity entity, Equipamento equipamento) {
		((AttachmentTarget) entity).setAttached(ModAttachments.EQUIPAMENTO, equipamento);
	}

	public static void definirSlot(Entity entity, int slot, ItemStack stack) {
		definir(entity, de(entity).com(slot, stack));
	}

	/**
	 * Reenvia o equipamento aos clientes. Necessário quando a energia de um item
	 * equipado muda "por dentro" (o Fabric só sincroniza quando o anexo é trocado).
	 */
	public static void sincronizar(Entity entity) {
		Equipamento atual = de(entity);
		if (atual != VAZIO) {
			definir(entity, new Equipamento(atual.anel().copy(), atual.bateria().copy()));
		}
	}
}
