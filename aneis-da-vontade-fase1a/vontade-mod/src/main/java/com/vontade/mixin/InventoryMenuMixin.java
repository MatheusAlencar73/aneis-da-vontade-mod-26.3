package com.vontade.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import com.vontade.equipamento.ContainerEquipamento;
import com.vontade.equipamento.Equipamento;
import com.vontade.item.AnelItem;
import com.vontade.item.BateriaItem;
import com.vontade.equipamento.SlotEquipamento;

/**
 * Adiciona os slots do anel e da bateria ao inventário do jogador.
 *
 * Os slots entram NO FIM da lista, então os índices dos slots do jogo (0 a 45) não mudam
 * e outros mods que contam com eles continuam funcionando.
 * Shift + clique num anel ou bateria do inventário manda o item direto para o slot próprio.
 */
@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin extends AbstractContainerMenu {
	@Unique
	private int vontade$primeiroSlot = -1;

	private InventoryMenuMixin() {
		super(null, 0);
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void vontade$adicionarSlots(Inventory inventory, boolean onServer, Player owner, CallbackInfo ci) {
		ContainerEquipamento container = new ContainerEquipamento(owner);
		this.vontade$primeiroSlot = this.slots.size();
		this.addSlot(new SlotEquipamento(container, Equipamento.SLOT_ANEL, owner));
		this.addSlot(new SlotEquipamento(container, Equipamento.SLOT_BATERIA, owner));
	}

	@Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
	private void vontade$shiftClique(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
		if (this.vontade$primeiroSlot < 0 || index < 0 || index >= this.slots.size()) {
			return;
		}

		Slot slot = this.slots.get(index);
		if (!slot.hasItem()) {
			return;
		}
		ItemStack stack = slot.getItem();

		int destinoInicio;
		int destinoFim;
		if (index >= this.vontade$primeiroSlot && index < this.vontade$primeiroSlot + 2) {
			// Do slot próprio para o inventário principal + barra (9 a 44).
			destinoInicio = 9;
			destinoFim = 45;
		} else if (index >= 9 && index < 45 && stack.getItem() instanceof AnelItem) {
			destinoInicio = this.vontade$primeiroSlot + Equipamento.SLOT_ANEL;
			destinoFim = destinoInicio + 1;
		} else if (index >= 9 && index < 45 && stack.getItem() instanceof BateriaItem) {
			destinoInicio = this.vontade$primeiroSlot + Equipamento.SLOT_BATERIA;
			destinoFim = destinoInicio + 1;
		} else {
			return; // Qualquer outro caso fica com o comportamento normal do jogo.
		}

		if (!this.slots.get(destinoInicio).isActive()) {
			return;
		}

		if (this.moveItemStackTo(stack, destinoInicio, destinoFim, false)) {
			if (stack.isEmpty()) {
				slot.setByPlayer(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
			cir.setReturnValue(ItemStack.EMPTY);
		}
	}
}
