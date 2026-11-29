package com.vontade.habilidade;

import java.util.function.IntSupplier;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

/**
 * Uma habilidade do anel. Cada poder é um objeto deste tipo, registrado em {@link Habilidades}.
 *
 * Por que assim: o anel não precisa saber quais poderes existem. Ele só pega a habilidade
 * escolhida pelo jogador e chama {@link #executar}. Isso permite, nas próximas fases,
 * anéis de outras cores com listas de habilidades diferentes, sem duplicar código.
 *
 * @param id          identificador curto, usado nas traduções ("habilidade.vontade.<id>")
 * @param custo       energia gasta por uso (lido da config a cada uso, então editar a config vale na hora)
 * @param recarga     ticks de espera depois do uso (20 ticks = 1 segundo)
 * @param nivelMinimo nível do anel necessário (usado a partir da Fase 1)
 * @param acao        o que a habilidade faz no servidor
 */
public record Habilidade(String id, IntSupplier custo, IntSupplier recarga, int nivelMinimo, Acao acao) {

	/** O efeito da habilidade. Retorna true se ela realmente aconteceu (aí a energia é gasta). */
	@FunctionalInterface
	public interface Acao {
		boolean executar(ServerLevel level, Player player);
	}

	public Component nome() {
		return Component.translatable("habilidade.vontade." + id);
	}

	public boolean executar(ServerLevel level, Player player) {
		return acao.executar(level, player);
	}
}
