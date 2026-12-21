package com.claudeclient.module.modules;

import com.claudeclient.module.TextModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.RegistryKey;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.biome.Biome;

import java.util.Optional;

public class BiomeModule extends TextModule {
    public BiomeModule() {
        super("Biome", "Affiche le biome où tu te trouves", false, 250, 36);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) return "Biome: -";
        Optional<RegistryKey<Biome>> key = mc.world.getBiome(mc.player.getBlockPos()).getKey();
        if (key.isEmpty()) return "Biome: ?";
        Identifier id = key.get().getValue();
        return Text.translatable("biome." + id.getNamespace() + "." + id.getPath()).getString();
    }
}
