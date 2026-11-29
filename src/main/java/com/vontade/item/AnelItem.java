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
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import com.vontade.power.Construtos;
import com.vontade.power.EnergiaAnel;
import com.vontade.registry.ModBlocks;

/**
 * O anel.
 *  - Clique direito: forma o construto selecionado.
 *  - Agachar + clique direito: troca de construto.
 *  - Clique direito numa Lanterna da Vontade: recarrega 100%.
 *  - Passivas (voo, suporte vital) ficam em {@link com.vontade.power.PassivasAnel}.
 */
public class AnelItem extends Item {
	private static final int COR_CHEIA = 0x3DFF6E;
	private static final int COR_BAIXA = 0xFF9F1C;
	private static final int COR_CRITICA = 0xFF3B3B;

	public AnelItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack anel = player.getItemInHand(hand);

		if (!(level instanceof ServerLevel server)) {
			return InteractionResult.SUCCESS;
		}

		if (player.isShiftKeyDown()) {
			ModoConstruto novo = EnergiaAnel.modo(anel).proximo();
			EnergiaAnel.setModo(anel, novo);
			player.sendOverlayMessage(Component.translatable("message.vontade.modo", novo.nome()).withStyle(ChatFormatting.GREEN));
			server.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.6F);
			return InteractionResult.SUCCESS;
		}

		ModoConstruto modo = EnergiaAnel.modo(anel);
		int custo = modo.custo();
		boolean criativo = player.getAbilities().instabuild;

		if (!criativo && EnergiaAnel.get(anel) < custo) {
			player.sendOverlayMessage(Component.translatable("message.vontade.sem_energia").withStyle(ChatFormatting.RED));
			server.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.5F, 1.5F);
			return InteractionResult.FAIL;
		}

		if (Construtos.executar(modo, server, player)) {
			EnergiaAnel.gastar(anel, player, custo);
			if (modo.recargaTicks() > 0) {
				player.getCooldowns().addCooldown(anel, modo.recargaTicks());
			}
		}

		return InteractionResult.SUCCESS;
	}

	/** Recarga: clique direito com o anel numa Lanterna da Vontade. */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		if (!level.getBlockState(context.getClickedPos()).is(ModBlocks.LANTERNA)) {
			return InteractionResult.PASS;
		}

		Player player = context.getPlayer();
		if (level instanceof ServerLevel server && player != null) {
			Construtos.recarregar(server, player, context.getItemInHand(), context.getClickedPos());
		}
		return InteractionResult.SUCCESS;
	}

	// ---- Barra de energia (desenhada pelo jogo como a de durabilidade) ----

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return true;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return Math.round(13.0F * EnergiaAnel.get(stack) / EnergiaAnel.MAX);
	}

	@Override
	public int getBarColor(ItemStack stack) {
		int pct = EnergiaAnel.percent(stack);
		if (pct > 25) {
			return COR_CHEIA;
		}
		return pct > 10 ? COR_BAIXA : COR_CRITICA;
	}

	@Override
	@SuppressWarnings("deprecation")
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.translatable("tooltip.vontade.energia", EnergiaAnel.percent(stack)).withStyle(ChatFormatting.GREEN));
		tooltip.accept(Component.translatable("tooltip.vontade.modo", EnergiaAnel.modo(stack).nome()).withStyle(ChatFormatting.AQUA));
		if (EnergiaAnel.get(stack) == 0) {
			tooltip.accept(Component.translatable("tooltip.vontade.descarregado").withStyle(ChatFormatting.GOLD));
		}
		tooltip.accept(Component.translatable("tooltip.vontade.dica_uso").withStyle(ChatFormatting.GRAY));
		tooltip.accept(Component.translatable("tooltip.vontade.dica_modo").withStyle(ChatFormatting.GRAY));
	}
}
