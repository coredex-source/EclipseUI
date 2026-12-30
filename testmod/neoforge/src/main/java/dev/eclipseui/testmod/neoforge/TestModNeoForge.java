package dev.eclipseui.testmod.neoforge;

import dev.eclipseui.testmod.TestHud;
import dev.eclipseui.testmod.TestModConfig;
import dev.eclipseui.testmod.TestModConfigScreen;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = "eclipseui_testmod", dist = Dist.CLIENT)
public final class TestModNeoForge {

    public TestModNeoForge(IEventBus modBus, ModContainer container) {
        TestModConfig.load(FMLPaths.CONFIGDIR.get());
        modBus.addListener(RegisterGuiLayersEvent.class, event -> event.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath("eclipseui_testmod", "hud"), (graphics, deltaTracker) -> TestHud.render(graphics)));
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (modContainer, parent) -> TestModConfigScreen.create(parent));
    }
}
