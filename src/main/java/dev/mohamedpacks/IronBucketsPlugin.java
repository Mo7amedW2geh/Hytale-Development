package dev.mohamedpacks;

import com.hypixel.hytale.builtin.crafting.CraftingPlugin;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.util.Config;
import dev.mohamedpacks.config.IronBucketsConfig;
import javax.annotation.Nonnull;

public class IronBucketsPlugin extends JavaPlugin {
    private final Config<IronBucketsConfig> config;

    public IronBucketsPlugin(@Nonnull JavaPluginInit init) {
        super(init);
        config = withConfig("iron_buckets", IronBucketsConfig.CODEC);
    }

    @Override
    protected void setup() {
        config.save();
        ComponentType<ChunkStore, FurnaceExtraOutputState> stateType =
                getChunkStoreRegistry().registerComponent(FurnaceExtraOutputState.class,
                        "FurnaceExtraOutputState", FurnaceExtraOutputState.CODEC);
        getChunkStoreRegistry().registerSystem(new FurnaceExtraOutputSystem(
                CraftingPlugin.get().getProcessingBenchBlockComponentType(), stateType, this));
    }

    public IronBucketsConfig getConfig() {
        return config.get();
    }
}
