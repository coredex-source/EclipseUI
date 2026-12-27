package dev.eclipseui.testmod.fabric;

import dev.eclipseui.testmod.TestModConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;

public class TestModFabric implements ClientModInitializer {
    
    @Override
    public void onInitializeClient() {
        TestModConfig.load();
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("eclipseui_testmod", "hud"), new TestHudLayer());
        System.out.println("[EclipseUI-TestMod] Fabric TestMod initialized!");
    }
}
