package dev.eclipseui.testmod.fabric;

import dev.eclipseui.testmod.TestHud;
import dev.eclipseui.testmod.TestModConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;

public class TestModFabric implements ClientModInitializer {
    
    @Override
    public void onInitializeClient() {
        TestModConfig.load(FabricLoader.getInstance().getConfigDir());
        HudRenderCallback.EVENT.register((graphics, deltaTracker) -> TestHud.render(graphics));
        System.out.println("[EclipseUI-TestMod] Fabric TestMod initialized!");
    }
}
