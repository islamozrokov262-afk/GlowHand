package ru.glowhand;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class GlowHandMod implements ClientModInitializer {
    public static boolean enabled = true;
    public static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        // Кнопка для включения/выключения (по умолчанию J)
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("glowhand", "main"));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.glowhand.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.sendMessage(net.minecraft.text.Text.literal("GlowHand: " + (enabled ? "§aON" : "§cOFF")), true);
                }
            }

            // Спавним частицы вокруг руки
            if (enabled && client.player != null && client.world != null && !client.player.getMainHandStack().isEmpty()) {
                // Вычисляем позицию перед игроком (где находится рука)
                double x = client.player.getX() + (client.player.getRandom().nextDouble() - 0.5) * 0.5;
                double y = client.player.getY() + 1.0 + (client.player.getRandom().nextDouble() - 0.5) * 0.5;
                double z = client.player.getZ() + (client.player.getRandom().nextDouble() - 0.5) * 0.5;
                
                // Добавляем частицу (END_ROD светится и не падает)
                client.world.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0, 0.0, 0.0);
            }
        });
    }
}
