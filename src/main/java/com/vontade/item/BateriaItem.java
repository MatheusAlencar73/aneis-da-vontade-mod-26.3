package com.vontade.item;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import com.vontade.equipamento.Equipamento;
import com.vontade.power.EnergiaAnel;

/**
 * Bateria da Vontade: reserva de energia portátil. Equipada no slot próprio,
 * recarrega o anel com a tecla "Recarregar" (B) e se reabastece sozinha, devagar.
 * Também se reabastece por completo ao clicar numa Lanterna da Vontade.
 */
public class BateriaItem extends Item {
	private static final int COR = 0x7DFFA0;

	public BateriaItem(Item.Properties properties) {
		super(properties);
	}

	/** Clique direito: equipa no slot da bateria (trocando com a que estiver lá). */
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level instanceof ServerLevel server) {
			equipar(server, player, hand, Equipamento.SLOT_BATERIA);
		}
		return InteractionResult.SUCCESS;
	}

	/** Troca o item da mão com o slot indicado. Usado pela bateria e pelo anel. */
	public static void equipar(ServerLevel level, Player player, InteractionHand hand, int slot) {
		ItemStack naMao = player.getItemInHand(hand);
		ItemStack noSlot = Equipamento.de(player).get(slot);

		Equipamento.definirSlot(player, slot, naMao.copyWithCount(1));
		naMao.shrink(1);
		if (!noSlot.isEmpty()) {
			if (naMao.isEmpty()) {
				player.setItemInHand(hand, noSlot);
			} else if (!player.getInventory().add(noSlot)) {
				player.spawnAtLocation(level, noSlot);
			}
		}

		player.sendOverlayMessage(Component.translatable(slot == Equipamento.SLOT_ANEL ? "message.vontade.anel_equipado" : "message.vontade.bateria_equipada")
				.withStyle(ChatFormatting.GREEN));
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.PLAYERS, 0.8F, 1.4F);
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return true;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return Math.round(13.0F * EnergiaAnel.get(stack) / EnergiaAnel.max(stack));
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return COR;
	}

	@Override
	@SuppressWarnings("deprecation")
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.translatable("tooltip.vontade.reserva", EnergiaAnel.get(stack), EnergiaAnel.max(stack)).withStyle(ChatFormatting.GREEN));
		tooltip.accept(Component.translatable("tooltip.vontade.dica_bateria").withStyle(ChatFormatting.GRAY));
	}
}
