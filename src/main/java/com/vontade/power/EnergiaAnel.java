package com.vontade.power;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.vontade.equipamento.Equipamento;
import com.vontade.item.AnelItem;
import com.vontade.portador.Niveis;
import com.vontade.registry.ModComponents;

/**
 * Energia guardada no item (anel ou bateria). Sem estado global: tudo vive no ItemStack.
 *
 * Cada item guarda também a própria CAPACIDADE. No anel ela depende do nível do portador
 * (ver {@link Niveis}); na bateria vem da config. Assim a barra do item é sempre correta,
 * no cliente e no servidor, sem precisar perguntar nada ao jogador.
 */
public final class EnergiaAnel {
	public static final int CAPACIDADE_PADRAO = 1000;

	private EnergiaAnel() {
	}

	public static int get(ItemStack stack) {
		return stack.getOrDefault(ModComponents.ENERGIA, 0);
	}

	public static int max(ItemStack stack) {
		return Math.max(1, stack.getOrDefault(ModComponents.CAPACIDADE, CAPACIDADE_PADRAO));
	}

	public static void set(ItemStack stack, int value) {
		stack.set(ModComponents.ENERGIA, Math.max(0, Math.min(max(stack), value)));
	}

	public static void definirCapacidade(ItemStack stack, int capacidade) {
		stack.set(ModComponents.CAPACIDADE, Math.max(1, capacidade));
		if (get(stack) > capacidade) {
			set(stack, capacidade);
		}
	}

	public static int percent(ItemStack stack) {
		return (int) ((long) get(stack) * 100 / max(stack));
	}

	/**
	 * Gasta energia do anel. Criativo não gasta. Conta XP para o nível do anel e
	 * avisa o jogador ao cruzar 25%, 10% e 0%.
	 *
	 * @return false se não havia energia suficiente.
	 */
	public static boolean gastar(ItemStack stack, Player player, int custo) {
		if (player.getAbilities().instabuild || custo <= 0) {
			return true;
		}

		int antes = get(stack);
		if (antes < custo) {
			return false;
		}

		int depois = antes - custo;
		set(stack, depois);
		avisarSeCruzou(player, antes, depois, max(stack));
		Niveis.registrarGasto(player, custo);
		return true;
	}

	private static void avisarSeCruzou(Player player, int antes, int depois, int max) {
		String chave = null;
		ChatFormatting cor = ChatFormatting.GOLD;

		if (depois == 0) {
			chave = "message.vontade.energia_0";
			cor = ChatFormatting.RED;
		} else if ((long) antes * 10 > max && (long) depois * 10 <= max) {
			chave = "message.vontade.energia_10";
			cor = ChatFormatting.RED;
		} else if ((long) antes * 4 > max && (long) depois * 4 <= max) {
			chave = "message.vontade.energia_25";
		}

		if (chave != null) {
			player.sendOverlayMessage(Component.translatable(chave).withStyle(cor));
		}
	}

	/**
	 * Procura o anel em uso: primeiro o slot próprio, depois as mãos, depois o inventário.
	 * Prefere um anel com carga. Retorna {@link ItemStack#EMPTY} se não houver nenhum.
	 */
	public static ItemStack encontrar(Player player) {
		ItemStack equipado = Equipamento.de(player).anel();
		if (isAnel(equipado) && get(equipado) > 0) {
			return equipado;
		}

		ItemStack main = player.getMainHandItem();
		if (isAnel(main) && get(main) > 0) {
			return main;
		}

		ItemStack off = player.getOffhandItem();
		if (isAnel(off) && get(off) > 0) {
			return off;
		}

		ItemStack descarregado = isAnel(equipado) ? equipado : (isAnel(main) ? main : (isAnel(off) ? off : ItemStack.EMPTY));
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (isAnel(stack)) {
				if (get(stack) > 0) {
					return stack;
				}
				if (descarregado.isEmpty()) {
					descarregado = stack;
				}
			}
		}
		return descarregado;
	}

	public static boolean isAnel(ItemStack stack) {
		return !stack.isEmpty() && stack.getItem() instanceof AnelItem;
	}

	/** Força dos construtos: vem do nível do anel (ver tabela em {@link Niveis}). */
	public static float forcaDeVontade(Player player) {
		return Niveis.forca(Niveis.nivelDe(player));
	}
}
