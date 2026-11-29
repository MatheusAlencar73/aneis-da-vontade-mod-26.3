package com.vontade.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.InventoryMenu;

import com.vontade.equipamento.SlotEquipamento;

/**
 * Desenha a moldura dos dois slots novos no fundo do inventário de sobrevivência
 * (a textura original do jogo não tem moldura naquele lugar).
 */
@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractRecipeBookScreen<InventoryMenu> {
	@Unique
	private static final Identifier VONTADE$MOLDURA = Identifier.withDefaultNamespace("container/slot");

	private InventoryScreenMixin() {
		super(null, null, null, null);
	}

	@Inject(method = "extractBackground", at = @At("RETURN"))
	private void vontade$desenharMolduras(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		int x = this.leftPos + SlotEquipamento.X - 1;
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, VONTADE$MOLDURA, x, this.topPos + SlotEquipamento.Y_ANEL - 1, 18, 18);
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, VONTADE$MOLDURA, x, this.topPos + SlotEquipamento.Y_BATERIA - 1, 18, 18);
	}
}
