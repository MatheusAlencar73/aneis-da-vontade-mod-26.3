package com.vontade.block;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.vontade.equipamento.Equipamento;
import com.vontade.item.AnelItem;
import com.vontade.power.Construtos;
import com.vontade.power.EnergiaAnel;

/**
 * Lanterna da Vontade: recarrega o anel. A recarga em si acontece em
 * {@link AnelItem#useOn}; aqui só mostramos uma dica para quem clica de mão vazia.
 */
public class LanternaBlock extends Block {
	private static final VoxelShape FORMA = Block.box(3.0, 0.0, 3.0, 13.0, 15.0, 13.0);

	public LanternaBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return FORMA;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		// Com o anel na mão, deixa o clique seguir para AnelItem#useOn (que faz a recarga).
		if (player.getMainHandItem().getItem() instanceof AnelItem) {
			return InteractionResult.PASS;
		}

		if (level instanceof ServerLevel server) {
			Equipamento equipado = Equipamento.de(player);
			if (EnergiaAnel.isAnel(equipado.anel()) || !equipado.bateria().isEmpty()) {
				// Anel ou bateria equipados: a mão vazia basta para recarregar.
				Construtos.recarregar(server, player, ItemStack.EMPTY, pos);
			} else {
				player.sendOverlayMessage(Component.translatable("message.vontade.lanterna_dica").withStyle(ChatFormatting.GREEN));
			}
		}

		return InteractionResult.SUCCESS;
	}
}
