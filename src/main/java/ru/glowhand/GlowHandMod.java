package ru.glowhand;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class GlowHandMod implements ClientModInitializer {
    public static boolean enabled = true;
    public static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        // Создаем категорию для настроек (как мы делали в других модах)
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("glowhand", "main"));
        
        // Регистрируем кнопку (по умолчанию J)
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.glowhand.toggle", 
                InputUtil.Type.KEYSYM, 
                GLFW.GLFW_KEY_J, 
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Обработка нажатия кнопки
            while (toggleKey.wasPressed()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("GlowHand: " + (enabled ? "§aON" : "§cOFF")), true);
                }
            }

            // Спавним частицы вокруг руки
            if (enabled && client.player != null && client.world != null && !client.player.getMainHandStack().isEmpty()) {
                // Вычисляем случайную позицию вокруг игрока
                double x = client.player.getX() + (client.player.getRandom().nextDouble() - 0.5) * 0.5;
                double y = client.player.getY() + 1.0 + (client.player.getRandom().nextDouble() - 0.5) * 0.5;
                double z = client.player.getZ() + (client.player.getRandom().nextDouble() - 0.5) * 0.5;
                
                // ИСПРАВЛЕНО: В 1.21.11 метод называется addParticleClient и требует 2 boolean флага
                client.world.addParticleClient(
                        ParticleTypes.END_ROD, // Тип частицы
                        false,                 // force (не принудительно)
                        false,                 // canSpawnOnMinimal (уважать настройки игрока)
                        x, y, z,               // Координаты
                        0.0, 0.0, 0.0          // Скорость
                );
            }
        });
    }
}
