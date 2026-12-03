package dev.mohamedpacks.config;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.protocol.ItemResourceType;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.inventory.MaterialQuantity;

/** A plugin-owned extra output rule for a processing bench. */
public class ExtraOutputRule {
    public static final BuilderCodec<ExtraOutputRule> CODEC = BuilderCodec.builder(ExtraOutputRule.class, ExtraOutputRule::new)
            .append(new KeyedCodec<>("Outputs", new ArrayCodec<>(MaterialQuantity.CODEC, MaterialQuantity[]::new)),
                    (rule, value) -> rule.outputs = value,
                    (rule) -> rule.outputs)
            .addValidator(Validators.nonNull())
            .add()
            .append(new KeyedCodec<>("PerFuelItemsConsumed", Codec.INTEGER),
                    (rule, value) -> rule.perFuelItemsConsumed = value,
                    (rule) -> rule.perFuelItemsConsumed)
            .addValidator(Validators.greaterThanOrEqual(1))
            .add()
            .append(new KeyedCodec<>("IgnoredFuelSources", new ArrayCodec<>(MaterialQuantity.CODEC, MaterialQuantity[]::new)),
                    (rule, value) -> rule.ignoredFuelSources = value,
                    (rule) -> rule.ignoredFuelSources)
            .add()
            .append(new KeyedCodec<>("RequiredFuelSources", new ArrayCodec<>(MaterialQuantity.CODEC, MaterialQuantity[]::new)),
                    (rule, value) -> rule.requiredFuelSources = value,
                    (rule) -> rule.requiredFuelSources)
            .add()
            .build();

    private MaterialQuantity[] outputs = MaterialQuantity.EMPTY_ARRAY;
    private int perFuelItemsConsumed = 1;
    private MaterialQuantity[] ignoredFuelSources = MaterialQuantity.EMPTY_ARRAY;
    private MaterialQuantity[] requiredFuelSources = MaterialQuantity.EMPTY_ARRAY;

    public ExtraOutputRule() {}

    public ExtraOutputRule(MaterialQuantity[] outputs, int perFuelItemsConsumed,
                           MaterialQuantity[] ignoredFuelSources, MaterialQuantity[] requiredFuelSources) {
        this.outputs = outputs;
        this.perFuelItemsConsumed = perFuelItemsConsumed;
        this.ignoredFuelSources = ignoredFuelSources;
        this.requiredFuelSources = requiredFuelSources;
    }

    public MaterialQuantity[] getOutputs() {
        return outputs == null ? MaterialQuantity.EMPTY_ARRAY : outputs;
    }

    public int getPerFuelItemsConsumed() {
        return Math.max(1, perFuelItemsConsumed);
    }

    public boolean allowsFuel(Item item, String itemId) {
        if (item == null) return false;
        if (itemId == null) return false;
        MaterialQuantity[] ignored = ignoredFuelSources == null ? MaterialQuantity.EMPTY_ARRAY : ignoredFuelSources;
        for (MaterialQuantity source : ignored) {
            if (matches(source, item, itemId)) return false;
        }

        MaterialQuantity[] required = requiredFuelSources == null ? MaterialQuantity.EMPTY_ARRAY : requiredFuelSources;
        if (required.length == 0) return true;
        for (MaterialQuantity source : required) {
            if (matches(source, item, itemId)) return true;
        }
        return false;
    }

    private static boolean matches(MaterialQuantity source, Item item, String itemId) {
        if (source == null) return false;
        if (itemId.equals(source.getItemId())) return true;
        String resourceTypeId = source.getResourceTypeId();
        if (resourceTypeId == null) return false;
        ItemResourceType[] resourceTypes = item.getResourceTypes();
        if (resourceTypes == null) return false;
        for (ItemResourceType resourceType : resourceTypes) {
            if (resourceTypeId.equals(resourceType.id)) return true;
        }
        return false;
    }
}
