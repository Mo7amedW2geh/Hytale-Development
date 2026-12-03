package dev.mohamedpacks.config;

import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.server.core.inventory.MaterialQuantity;

public class IronBucketsConfig {
    public static final BuilderCodec<IronBucketsConfig> CODEC = BuilderCodec.builder(IronBucketsConfig.class, IronBucketsConfig::new)
            .append(new KeyedCodec<>("BenchId", com.hypixel.hytale.codec.Codec.STRING),
                    (config, value) -> config.benchId = value, config -> config.benchId)
            .add()
            .append(new KeyedCodec<>("ExtraOutputs", new ArrayCodec<>(ExtraOutputRule.CODEC, ExtraOutputRule[]::new)),
                    (config, value) -> config.extraOutputs = value, config -> config.extraOutputs)
            .add()
            .build();

    private String benchId = "Furnace";
    private ExtraOutputRule[] extraOutputs = new ExtraOutputRule[] { createIronBucketRule() };

    private IronBucketsConfig() {}

    private static ExtraOutputRule createIronBucketRule() {
        return new ExtraOutputRule(
                new MaterialQuantity[] {
                        new MaterialQuantity("Iron_Bucket", null, null, 1, null)
                },
                1,
                MaterialQuantity.EMPTY_ARRAY,
                new MaterialQuantity[] {
                        new MaterialQuantity("*Iron_Bucket_State_Filled_Lava", null, null, 1, null)
                }
        );
    }

    public String getBenchId() { return benchId == null ? "Furnace" : benchId; }
    public ExtraOutputRule[] getExtraOutputs() { return extraOutputs == null ? new ExtraOutputRule[0] : extraOutputs; }
}
