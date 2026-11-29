package com.vontade.portador;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

import com.vontade.habilidade.Habilidade;
import com.vontade.habilidade.Habilidades;

/** Troca da habilidade selecionada. Só roda no servidor. */
public final class SelecaoHabilidade {
	private SelecaoHabilidade() {
	}

	public static Habilidade atual(Player player) {
		return Habilidades.porIndice(EstadoPortador.de(player).habilidade());
	}

	/** Seleciona pelo índice (com volta: -1 vira a última). */
	public static void selecionar(Player player, int indice) {
		int i = Math.floorMod(indice, Habilidades.quantidade());
		EstadoPortador estado = EstadoPortador.de(player);
		if (estado.habilidade() != i) {
			EstadoPortador.definir(player, estado.comHabilidade(i));
		}

		Habilidade escolhida = Habilidades.porIndice(i);
		player.sendOverlayMessage(Component.translatable("message.vontade.modo", escolhida.nome()).withStyle(ChatFormatting.GREEN));
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.6F);
	}

	public static void proxima(Player player) {
		selecionar(player, EstadoPortador.de(player).habilidade() + 1);
	}
}
