
package com.example.fpsboost;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;
import net.minecraft.particle.ParticlesMode;

public final class FpsBoostClient implements ClientModInitializer {

    private static final int UNCAPPED_FPS = 260;
    private static final int COOLDOWN_TICKS = 10;

    private KeyMapping toggleKey;
    private Snapshot saved;
    private int cooldown;

    private record Snapshot(
        int framerate,
        boolean entityShadows,
        ParticlesMode particles
    ) {}

    @Override
    public void onInitializeClient() {

        toggleKey = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                "key.fpsboost.toggle",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_F8,
                KeyMapping.Category.MISC
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);

        ClientLifecycleEvents.CLIENT_STOPPING.register(
            mc -> restore(mc, false)
        );
    }

    private void onTick(Minecraft mc) {

        if (cooldown > 0) {
            cooldown--;
        }

        while (toggleKey.consumeClick()) {

            if (cooldown > 0) continue;

            cooldown = COOLDOWN_TICKS;

            if (saved == null) {
                apply(mc);
            } else {
                restore(mc, true);
            }
        }
    }

    private void apply(Minecraft mc) {

        Options o = mc.options;

        saved = new Snapshot(
            o.framerateLimit().get(),
            o.entityShadows().get(),
            o.particles().get()
        );

        o.framerateLimit().set(UNCAPPED_FPS);
        o.entityShadows().set(false);
        o.particles().set(ParticlesMode.DECREASED);

        notify(mc, "FPS Boost: BAT");
    }

    private void restore(Minecraft mc, boolean announce) {

        if (saved == null) return;

        Options o = mc.options;

        o.framerateLimit().set(saved.framerate());
        o.entityShadows().set(saved.entityShadows());
        o.particles().set(saved.particles());

        saved = null;

        if (announce) {
            notify(mc, "FPS Boost: TAT");
        }
    }

    private static void notify(Minecraft mc, String text) {

        if (mc.gui != null && mc.player != null) {
            mc.gui.setOverlayMessage(
                Component.literal(text),
                false
            );
        }
    }
}
