package com.vontade.power;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.vontade.config.VontadeConfig;
import com.vontade.item.AnelItem;
import com.vontade.item.ModoConstruto;
import com.vontade.registry.ModComponents;

/** Leitura e gasto da energia guardada no anel. Sem estado global: tudo vive no ItemStack. */
public final class EnergiaAnel {
	/** Escala fixa (os custos da config usam a mesma escala), assim cliente e servidor sempre concordam na barra. */
	public static final int MAX = 1000;

	private EnergiaAnel() {
	}

	public static int get(ItemStack stack) {
		return stack.getOrDefault(ModComponents.ENERGIA, 0);
	}

	public static void set(ItemStack stack, int value) {
		stack.set(ModComponents.ENERGIA, Math.max(0, Math.min(MAX, value)));
	}

	public static int percent(ItemStack stack) {
		return get(stack) * 100 / MAX;
	}

	public static ModoConstruto modo(ItemStack stack) {
		return ModoConstruto.porIndice(stack.getOrDefault(ModComponents.MODO, 0));
	}

	public static void setModo(ItemStack stack, ModoConstruto modo) {
		stack.set(ModComponents.MODO, modo.ordinal());
	}

	/**
	 * Gasta energia. Criativo não gasta. Avisa o jogador ao cruzar 25%, 10% e 0%,
	 * como o anel dos quadrinhos avisa o portador.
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
		avisarSeCruzou(player, antes, depois);
		return true;
	}

	private static void avisarSeCruzou(Player player, int antes, int depois) {
		String chave = null;
		ChatFormatting cor = ChatFormatting.GOLD;

		if (depois == 0) {
			chave = "message.vontade.energia_0";
			cor = ChatFormatting.RED;
		} else if (antes * 10 > MAX && depois * 10 <= MAX) {
			chave = "message.vontade.energia_10";
			cor = ChatFormatting.RED;
		} else if (antes * 4 > MAX && depois * 4 <= MAX) {
			chave = "message.vontade.energia_25";
		}

		if (chave != null) {
			player.sendOverlayMessage(Component.translatable(chave).withStyle(cor));
		}
	}

	/**
	 * Procura um anel: mão principal, mão secundária e depois o inventário.
	 * Prefere um anel com carga. Retorna {@link ItemStack#EMPTY} se não houver nenhum.
	 */
	public static ItemStack encontrar(Player player) {
		ItemStack main = player.getMainHandItem();
		if (isAnel(main) && get(main) > 0) {
			return main;
		}

		ItemStack off = player.getOffhandItem();
		if (isAnel(off) && get(off) > 0) {
			return off;
		}

		ItemStack descarregado = isAnel(main) ? main : (isAnel(off) ? off : ItemStack.EMPTY);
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

	/** Força de vontade: com a opção ligada, o nível de XP (até 30) aumenta o dano em até +60%. */
	public static float forcaDeVontade(Player player) {
		if (!VontadeConfig.get().vontadeEscalaComXp) {
			return 1.0F;
		}
		return 1.0F + Math.min(player.experienceLevel, 30) * 0.02F;
	}
}
