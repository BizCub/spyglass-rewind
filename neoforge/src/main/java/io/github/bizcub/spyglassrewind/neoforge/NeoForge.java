package io.github.bizcub.spyglassrewind.neoforge;

import io.github.bizcub.spyglassrewind.SpyglassRewind;
import io.github.bizcub.spyglassrewind.config.ConfigHelper;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = SpyglassRewind.MOD_ID, dist = Dist.CLIENT)
public final class NeoForge {
    public NeoForge(ModContainer container) {
        SpyglassRewind.init(ModList.get().isLoaded(ConfigHelper.SIMPLE_CONFIG_MOD_ID));
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (modContainer, parent) -> ConfigHelper.getScreen(parent));
    }
}
