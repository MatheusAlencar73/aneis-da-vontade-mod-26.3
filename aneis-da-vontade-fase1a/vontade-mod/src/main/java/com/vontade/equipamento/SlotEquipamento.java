package com.vontade.equipamento;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import com.vontade.VontadeMod;
import com.vontade.item.AnelItem;
import com.vontade.item.BateriaItem;

/**
 * Slot do anel (índice 0) ou da bateria (índice 1) no inventário de sobrevivência,
 * na coluna ao lado da armadura (à direita do boneco do jogador, acima da mão secundária).
 *
 * No modo criativo os slots ficam desativados: a tela criativa do jogo não sabe posicioná-los
 * e não sincronizaria o conteúdo com o servidor. No criativo, equipe com agachar + clique direito.
 */
public class SlotEquipamento extends Slot {
	/** Posição dentro da tela de inventário (pixels, a partir do canto da janela). */
	public static final int X = 77;
	public static final int Y_ANEL = 8;
	public static final int Y_BATERIA = 26;

	private static final Identifier ICONE_ANEL = VontadeMod.id("container/slot/anel");
	private static final Identifier ICONE_BATERIA = VontadeMod.id("container/slot/bateria");

	private final Player dono;

	public SlotEquipamento(ContainerEquipamento container, int indice, Player dono) {
		super(container, indice, X, indice == Equipamento.SLOT_ANEL ? Y_ANEL : Y_BATERIA);
		this.dono = dono;
	}

	public boolean isSlotDoAnel() {
		return getContainerSlot() == Equipamento.SLOT_ANEL;
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return isSlotDoAnel() ? stack.getItem() instanceof AnelItem : stack.getItem() instanceof BateriaItem;
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public boolean isActive() {
		return !dono.isCreative();
	}

	@Override
	public Identifier getNoItemIcon() {
		return isSlotDoAnel() ? ICONE_ANEL : ICONE_BATERIA;
	}
}
