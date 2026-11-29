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

	public static boolean desbloqueada(Player player, Habilidade habilidade) {
		return player.getAbilities().instabuild || Niveis.nivelDe(player) >= habilidade.nivelMinimo();
	}

	/**
	 * Pede a habilidade de índice {@code indice}. Se ela estiver bloqueada pelo nível,
	 * avança na mesma direção até achar uma liberada (a Rajada, de nível 1, sempre está).
	 *
	 * @param direcao +1 ou -1: para onde andar se a pedida estiver bloqueada
	 */
	public static void selecionar(Player player, int indice, int direcao) {
		int total = Habilidades.quantidade();
		int passo = direcao < 0 ? -1 : 1;
		int i = Math.floorMod(indice, total);

		for (int tentativas = 0; tentativas < total && !desbloqueada(player, Habilidades.porIndice(i)); tentativas++) {
			i = Math.floorMod(i + passo, total);
		}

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
		selecionar(player, EstadoPortador.de(player).habilidade() + 1, +1);
	}
}
