package com.vontade.comando;

import com.mojang.brigadier.arguments.IntegerArgumentType;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

import com.vontade.equipamento.Equipamento;
import com.vontade.habilidade.Habilidades;
import com.vontade.portador.EstadoPortador;
import com.vontade.portador.Niveis;
import com.vontade.power.EnergiaAnel;

/**
 * Comandos de teste (precisam de cheats/operador):
 *   /vontade nivel <1-10>  - muda o nível do anel na hora
 *   /vontade info          - mostra nível, XP e energia
 */
public final class ComandoVontade {
	private ComandoVontade() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> dispatcher.register(
				Commands.literal("vontade")
						.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
						.then(Commands.literal("nivel")
								.then(Commands.argument("nivel", IntegerArgumentType.integer(1, Niveis.NIVEL_MAXIMO))
										.executes(ctx -> definirNivel(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "nivel")))))
						.then(Commands.literal("info")
								.executes(ctx -> info(ctx.getSource())))));
	}

	private static int definirNivel(CommandSourceStack fonte, int nivel) throws CommandSyntaxException {
		ServerPlayer jogador = fonte.getPlayerOrException();
		EstadoPortador estado = EstadoPortador.de(jogador);

		// Se a habilidade escolhida ficar bloqueada no nível novo, volta para a primeira.
		int habilidade = Habilidades.porIndice(estado.habilidade()).nivelMinimo() <= nivel ? estado.habilidade() : 0;
		EstadoPortador.definir(jogador, new EstadoPortador(habilidade, nivel, Niveis.xpParaNivel(nivel) * 10));

		ItemStack anel = Equipamento.de(jogador).anel();
		if (EnergiaAnel.isAnel(anel)) {
			EnergiaAnel.definirCapacidade(anel, Niveis.capacidade(nivel));
			EnergiaAnel.set(anel, Math.min(EnergiaAnel.get(anel), EnergiaAnel.max(anel)));
		}

		fonte.sendSuccess(() -> Component.translatable("command.vontade.nivel", nivel).withStyle(ChatFormatting.GREEN), true);
		return nivel;
	}

	private static int info(CommandSourceStack fonte) throws CommandSyntaxException {
		ServerPlayer jogador = fonte.getPlayerOrException();
		ItemStack anel = Equipamento.de(jogador).anel();
		int energia = EnergiaAnel.isAnel(anel) ? EnergiaAnel.get(anel) : 0;
		int maximo = EnergiaAnel.isAnel(anel) ? EnergiaAnel.max(anel) : 0;
		int nivel = Niveis.nivelDe(jogador);

		fonte.sendSuccess(() -> Component.translatable("command.vontade.info",
				nivel, Niveis.xpDe(jogador), energia, maximo).withStyle(ChatFormatting.GREEN), false);
		return nivel;
	}
}
