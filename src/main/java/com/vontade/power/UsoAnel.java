package com.vontade.power;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.vontade.config.VontadeConfig;
import com.vontade.equipamento.Equipamento;
import com.vontade.habilidade.Habilidade;
import com.vontade.item.BateriaItem;
import com.vontade.portador.Niveis;
import com.vontade.portador.SelecaoHabilidade;

/**
 * Lógica de uso compartilhada: vale tanto para o clique direito com o anel na mão
 * quanto para a tecla "Usar anel" com o anel equipado no slot. Só roda no servidor.
 */
public final class UsoAnel {
	private static final DustParticleOptions LUZ = new DustParticleOptions(0xB8FFC8, 1.0F);

	private UsoAnel() {
	}

	/** Usa a habilidade selecionada com o anel informado. */
	public static void usar(ServerLevel level, Player player, ItemStack anel) {
		if (!EnergiaAnel.isAnel(anel)) {
			player.sendOverlayMessage(Component.translatable("message.vontade.sem_anel").withStyle(ChatFormatting.GRAY));
			return;
		}
		if (player.getCooldowns().isOnCooldown(anel)) {
			return;
		}

		Habilidade habilidade = SelecaoHabilidade.atual(player);
		int nivel = Niveis.nivelDe(player);
		boolean criativo = player.getAbilities().instabuild;

		if (!criativo && nivel < habilidade.nivelMinimo()) {
			player.sendOverlayMessage(Component.translatable("message.vontade.bloqueada", habilidade.nome(), habilidade.nivelMinimo())
					.withStyle(ChatFormatting.GOLD));
			return;
		}

		int custo = Niveis.custoComDesconto(habilidade.custo().getAsInt(), nivel);
		if (!criativo && EnergiaAnel.get(anel) < custo) {
			player.sendOverlayMessage(Component.translatable("message.vontade.sem_energia").withStyle(ChatFormatting.RED));
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.5F, 1.5F);
			return;
		}

		if (habilidade.executar(level, player)) {
			EnergiaAnel.gastar(anel, player, custo);
			int recarga = habilidade.recarga().getAsInt();
			if (recarga > 0) {
				player.getCooldowns().addCooldown(anel, recarga);
			}
			// A HUD mostra a energia nova na hora.
			Equipamento.sincronizar(player);
		}
	}

	/** Tecla "Usar anel": usa o anel equipado; sem anel equipado, tenta o da mão. */
	public static void usarEquipado(ServerLevel level, Player player) {
		ItemStack anel = Equipamento.de(player).anel();
		if (!EnergiaAnel.isAnel(anel)) {
			anel = EnergiaAnel.isAnel(player.getMainHandItem()) ? player.getMainHandItem() : player.getOffhandItem();
		}
		usar(level, player, anel);
	}

	/**
	 * Tecla "Recarregar": passa energia da bateria equipada para o anel em uso,
	 * até encher o anel ou esvaziar a bateria.
	 */
	public static void recarregarComBateria(ServerLevel level, Player player) {
		ItemStack bateria = Equipamento.de(player).bateria();
		ItemStack anel = EnergiaAnel.encontrar(player);

		if (!(bateria.getItem() instanceof BateriaItem)) {
			player.sendOverlayMessage(Component.translatable("message.vontade.sem_bateria").withStyle(ChatFormatting.GRAY));
			return;
		}
		if (!EnergiaAnel.isAnel(anel)) {
			player.sendOverlayMessage(Component.translatable("message.vontade.sem_anel").withStyle(ChatFormatting.GRAY));
			return;
		}

		EnergiaAnel.definirCapacidade(anel, Niveis.capacidade(Niveis.nivelDe(player)));
		int falta = EnergiaAnel.max(anel) - EnergiaAnel.get(anel);
		if (falta <= 0) {
			player.sendOverlayMessage(Component.translatable("message.vontade.ja_cheio").withStyle(ChatFormatting.GREEN));
			return;
		}

		int disponivel = EnergiaAnel.get(bateria);
		int passa = Math.min(falta, disponivel);
		if (passa <= 0) {
			player.sendOverlayMessage(Component.translatable("message.vontade.bateria_vazia").withStyle(ChatFormatting.RED));
			return;
		}

		EnergiaAnel.set(bateria, disponivel - passa);
		EnergiaAnel.set(anel, EnergiaAnel.get(anel) + passa);
		// Atualiza o slot para os clientes verem a barra nova da bateria.
		Equipamento.definirSlot(player, Equipamento.SLOT_BATERIA, bateria.copy());

		player.sendOverlayMessage(Component.translatable("message.vontade.recarregado_bateria", EnergiaAnel.percent(anel))
				.withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.9F, 1.3F);

		double dens = VontadeConfig.get().particulas();
		if (dens > 0.0) {
			int qtd = Math.max(1, (int) Math.round(20 * dens));
			level.sendParticles(LUZ, player.getX(), player.getY() + 1.0, player.getZ(), qtd, 0.4, 0.6, 0.4, 0.0);
		}
	}
}
