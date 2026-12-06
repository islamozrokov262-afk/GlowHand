package ru.glowhand.mixin;

import net.minecraft.client.render.item.HeldItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.glowhand.GlowHandMod;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

    // Перехватываем отрисовку предмета и подменяем уровень света на максимальный
    @ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), argsOnly = true)
    private int makeItemFullbright(int originalLight) {
        if (GlowHandMod.enabled) {
            // 15728880 (0xF000F0) — это максимальный уровень света (как от Солнца или факела в руке)
            return 15728880; 
        }
        return originalLight;
    }
}
