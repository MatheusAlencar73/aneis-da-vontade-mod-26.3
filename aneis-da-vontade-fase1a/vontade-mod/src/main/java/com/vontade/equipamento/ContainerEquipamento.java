package com.vontade.equipamento;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Faz os dois slots do inventário lerem e gravarem direto no {@link Equipamento} do jogador.
 *
 * Por que não guardar os itens aqui dentro: o menu do inventário do jogador é criado antes
 * de os dados salvos serem carregados. Lendo sempre do attachment, o slot mostra o
 * conteúdo certo em qualquer momento, no cliente e no servidor.
 */
public class ContainerEquipamento extends SimpleContainer {
	private final Player dono;

	public ContainerEquipamento(Player dono) {
		super(2);
		this.dono = dono;
	}

	@Override
	public ItemStack getItem(int slot) {
		return Equipamento.de(dono).get(slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		Equipamento.definirSlot(dono, slot, stack);
		setChanged();
	}

	@Override
	public ItemStack removeItem(int slot, int quantidade) {
		ItemStack atual = getItem(slot);
		if (atual.isEmpty() || quantidade <= 0) {
			return ItemStack.EMPTY;
		}
		ItemStack retirado = atual.copy();
		retirado.setCount(Math.min(quantidade, atual.getCount()));
		ItemStack resto = atual.copy();
		resto.shrink(retirado.getCount());
		setItem(slot, resto.isEmpty() ? ItemStack.EMPTY : resto);
		return retirado;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		ItemStack atual = getItem(slot);
		Equipamento.definirSlot(dono, slot, ItemStack.EMPTY);
		return atual;
	}

	@Override
	public boolean isEmpty() {
		Equipamento e = Equipamento.de(dono);
		return e.anel().isEmpty() && e.bateria().isEmpty();
	}

	@Override
	public void clearContent() {
		Equipamento.definir(dono, Equipamento.VAZIO);
	}

	@Override
	public boolean stillValid(Player player) {
		return player == dono;
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}
}
