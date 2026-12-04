package dev.mohamedpacks;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;

import static java.util.Arrays.copyOf;

/** Saved per-bench progress for the plugin's independent extra-output rules. */
public final class FurnaceExtraOutputState implements Component<ChunkStore> {
    public static final BuilderCodec<FurnaceExtraOutputState> CODEC = BuilderCodec.builder(FurnaceExtraOutputState.class, FurnaceExtraOutputState::new)
            .append(new KeyedCodec<>("RuleProgress", Codec.INT_ARRAY),
                    (state, value) -> state.ruleProgress = value,
                    (state) -> state.ruleProgress)
            .add()
            .build();

    private int[] ruleProgress = new int[0];

    private FurnaceExtraOutputState() {}

    public void resize(int size) {
        if (ruleProgress == null) ruleProgress = new int[0];
        if (ruleProgress.length != size) ruleProgress = copyOf(ruleProgress, size);
    }

    public int advance(int index, int amount, int threshold) {
        if (amount <= 0) return 0;

        int total = ruleProgress[index] + amount;

        int outputCount = total / threshold;
        ruleProgress[index] = total % threshold;

        return outputCount;
    }

    @Override
    @SuppressWarnings("CloneDoesntCallSuperClone")
    public Component<ChunkStore> clone() {
        FurnaceExtraOutputState copy = new FurnaceExtraOutputState();
        copy.ruleProgress = ruleProgress == null ? new int[0] : ruleProgress.clone();
        return copy;
    }
}
