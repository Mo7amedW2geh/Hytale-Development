package dev.mohamedpacks;

import com.hypixel.hytale.builtin.crafting.component.ProcessingBenchBlock;
import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.RefSystem;
import com.hypixel.hytale.event.EventRegistration;
import com.hypixel.hytale.math.vector.Rotation3f;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;
import org.joml.Vector3i;
import org.joml.Vector3d;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.MaterialQuantity;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.inventory.transaction.ItemStackTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.ListTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.ResourceSlotTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.ResourceTransaction;
import com.hypixel.hytale.server.core.modules.block.BlockModule;
import com.hypixel.hytale.server.core.modules.entity.item.ItemComponent;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer.ItemContainerChangeEvent;
import com.hypixel.hytale.server.core.inventory.transaction.Transaction;
import com.hypixel.hytale.component.Holder;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Watches only successful resource removals from processing-bench fuel containers. */
public final class FurnaceExtraOutputSystem extends RefSystem<ChunkStore> {
    private final ComponentType<ChunkStore, ProcessingBenchBlock> processingBenchType;
    private final ComponentType<ChunkStore, FurnaceExtraOutputState> stateType;
    private final IronBucketsPlugin plugin;
    private final Map<Ref<ChunkStore>, EventRegistration<Void, ItemContainerChangeEvent>> registrations = new IdentityHashMap<>();

    public FurnaceExtraOutputSystem(ComponentType<ChunkStore, ProcessingBenchBlock> processingBenchType,
                                    ComponentType<ChunkStore, FurnaceExtraOutputState> stateType,
                                    IronBucketsPlugin plugin) {
        this.processingBenchType = processingBenchType;
        this.stateType = stateType;
        this.plugin = plugin;
    }

    @Override
    public Query<ChunkStore> getQuery() {
        return processingBenchType;
    }

    @Override
    public void onEntityAdded(@NonNullDecl Ref<ChunkStore> ref, @NonNullDecl AddReason reason, @NonNullDecl Store<ChunkStore> store,
                              @NonNullDecl CommandBuffer<ChunkStore> commandBuffer) {
        EventRegistration<Void, ItemContainerChangeEvent> previous = registrations.remove(ref);
        if (previous != null) previous.unregister();
        ProcessingBenchBlock benchBlock = commandBuffer.getComponent(ref, processingBenchType);
        if (benchBlock == null || benchBlock.getProcessingBench() == null
                || !plugin.getConfig().getBenchId().equals(benchBlock.getProcessingBench().getId())) return;

        FurnaceExtraOutputState state = commandBuffer.ensureAndGetComponent(ref, stateType);
        state.resize(plugin.getConfig().getExtraOutputs().length);

        ItemContainer fuelContainer = benchBlock.getFuelContainer();
        if (fuelContainer == null) return;
        registrations.put(ref, fuelContainer.registerChangeEvent(event ->
                handleFuelRemoval(event, benchBlock, state, ref, store)));
    }

    private void handleFuelRemoval(ItemContainerChangeEvent event, ProcessingBenchBlock benchBlock,
                                   FurnaceExtraOutputState state, Ref<ChunkStore> ref, Store<ChunkStore> store) {
        Transaction transaction = event.transaction();
        if (!(transaction instanceof ResourceTransaction resourceTransaction) || !resourceTransaction.succeeded()) return;

        boolean changed = false;
        for (ResourceSlotTransaction slotTransaction : resourceTransaction.getList()) {
            if (!slotTransaction.succeeded() || slotTransaction.getConsumed() <= 0) continue;
            ItemStack consumedStack = slotTransaction.getSlotBefore();
            if (consumedStack == null || consumedStack.isEmpty()) continue;
            String consumedItemId = consumedStack.getItemId();
            var rules = plugin.getConfig().getExtraOutputs();
            state.resize(rules.length);
            for (int i = 0; i < rules.length; i++) {
                var rule = rules[i];
                if (rule == null || !rule.allowsFuel(consumedStack.getItem(), consumedItemId)) continue;
                changed = true;
                int outputCount = state.advance(i, slotTransaction.getConsumed(), rule.getPerFuelItemsConsumed());
                for (int j = 0; j < outputCount; j++) {
                    deliver(rule.getOutputs(), benchBlock, ref, store);
                }
            }
        }
        if (changed) {
            BlockModule.BlockStateInfo blockInfo = store.getComponent(ref, BlockModule.BlockStateInfo.getComponentType());
            if (blockInfo != null) blockInfo.markNeedsSaving(store);
        }
    }

    private void deliver(MaterialQuantity[] outputs, ProcessingBenchBlock benchBlock, Ref<ChunkStore> ref,
                         Store<ChunkStore> store) {
        List<ItemStack> stacks = MaterialQuantity.toItemStacks(outputs);
        ItemContainer outputContainer = benchBlock.getOutputContainer();
        if (stacks.isEmpty() || outputContainer == null) return;
        ListTransaction<ItemStackTransaction> added = outputContainer.addItemStacks(stacks, false, false, false);
        List<ItemStack> remainders = added.getList().stream()
                .map(ItemStackTransaction::getRemainder)
                .filter(stack -> stack != null && !stack.isEmpty())
                .toList();
        if (remainders.isEmpty()) return;

        BlockModule.BlockStateInfo blockInfo = store.getComponent(ref, BlockModule.BlockStateInfo.getComponentType());
        Vector3i blockPos = new Vector3i();
        if (blockInfo == null || !blockInfo.fillWorldPos(store, blockPos)) return;
        World world = store.getExternalData().getWorld();
        var entityStore = world.getEntityStore().getStore();
        Holder<EntityStore>[] drops = ItemComponent.generateItemDrops(entityStore, remainders,
                new Vector3d(blockPos.x + 0.5, blockPos.y, blockPos.z + 0.5), Rotation3f.IDENTITY);
        if (drops.length > 0) entityStore.addEntities(drops, AddReason.SPAWN);
    }

    @Override
    public void onEntityRemove(@NonNullDecl Ref<ChunkStore> ref, @NonNullDecl RemoveReason reason, @NonNullDecl Store<ChunkStore> store,
                               @NonNullDecl CommandBuffer<ChunkStore> commandBuffer) {
        EventRegistration<Void, ItemContainerChangeEvent> registration = registrations.remove(ref);
        if (registration != null) registration.unregister();
    }
}
