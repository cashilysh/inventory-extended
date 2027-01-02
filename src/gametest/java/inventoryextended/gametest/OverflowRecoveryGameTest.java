package inventoryextended.gametest;

import net.fabricmc.fabric.api.gametest.v1.CustomTestMethodInvoker;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

public class OverflowRecoveryGameTest implements CustomTestMethodInvoker {

    private static ValueInput.TypedInputList<ItemStackWithSlot> inputOf(List<ItemStackWithSlot> entries) {
        return new ValueInput.TypedInputList<>() {
            @Override public boolean isEmpty() { return entries.isEmpty(); }
            @Override public Stream<ItemStackWithSlot> stream() { return entries.stream(); }
            @Override public Iterator<ItemStackWithSlot> iterator() { return entries.iterator(); }
        };
    }

    private static ValueOutput.TypedOutputList<ItemStackWithSlot> outputTo(List<ItemStackWithSlot> target) {
        return new ValueOutput.TypedOutputList<>() {
            @Override public void add(ItemStackWithSlot item) {
                target.add(new ItemStackWithSlot(item.slot(), item.stack().copy()));
            }
            @Override public boolean isEmpty() { return target.isEmpty(); }
        };
    }

    @GameTest
    public void testOverflowMovesIntoOpenSlotOnTick(GameTestHelper context) {
        var player = context.makeMockPlayer(GameType.SURVIVAL);
        Inventory inv = player.getInventory();

        List<ItemStackWithSlot> saved = new ArrayList<>();
        // Slot 70 is out of range for default 63-slot inventory (0..62).
        saved.add(new ItemStackWithSlot(70, new ItemStack(Items.EMERALD, 12)));

        inv.load(inputOf(saved));
        inv.tick();

        boolean found = false;
        for (int i = 0; i < 63; i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(Items.EMERALD) && s.getCount() == 12) {
                found = true;
                break;
            }
        }
        context.assertTrue(found, "Overflow stack of 12 emeralds should move into an open slot on tick()");
        context.succeed();
    }

    @GameTest
    public void testOverflowDropsAtFeetWhenInventoryFull(GameTestHelper context) {
        var player = context.makeMockPlayer(GameType.SURVIVAL);
        var pos = context.absolutePos(new net.minecraft.core.BlockPos(0, 2, 0));
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        Inventory inv = player.getInventory();

        List<ItemStackWithSlot> saved = new ArrayList<>();
        // Fill all 63 slots with unmergeable full stacks of cobblestone.
        for (int i = 0; i < 63; i++) {
            saved.add(new ItemStackWithSlot(i, new ItemStack(Items.COBBLESTONE, 64)));
        }
        // Overflow stack in a removed slot.
        saved.add(new ItemStackWithSlot(71, new ItemStack(Items.NETHER_STAR, 5)));

        inv.load(inputOf(saved));
        inv.tick();

        AABB searchBox = new AABB(
                player.getX() - 2, player.getY() - 2, player.getZ() - 2,
                player.getX() + 2, player.getY() + 2, player.getZ() + 2
        );
        List<ItemEntity> drops = context.getLevel().getEntitiesOfClass(
                ItemEntity.class, searchBox,
                e -> e.getItem().is(Items.NETHER_STAR) && e.getItem().getCount() == 5
        );
        context.assertTrue(!drops.isEmpty(),
                "Overflow NETHER_STAR x5 should drop at player's feet when inventory is full");
        context.succeed();
    }

    @GameTest
    public void testOverflowPreservedIfSavedBeforeTick(GameTestHelper context) {
        var player = context.makeMockPlayer(GameType.SURVIVAL);
        Inventory inv = player.getInventory();

        List<ItemStackWithSlot> saved = new ArrayList<>();
        for (int i = 0; i < 63; i++) {
            saved.add(new ItemStackWithSlot(i, new ItemStack(Items.STONE, 64)));
        }
        saved.add(new ItemStackWithSlot(75, new ItemStack(Items.GOLD_INGOT, 9)));

        inv.load(inputOf(saved));

        List<ItemStackWithSlot> resaved = new ArrayList<>();
        inv.save(outputTo(resaved));

        boolean preserved = resaved.stream()
                .anyMatch(e -> e.stack().is(Items.GOLD_INGOT) && e.stack().getCount() == 9);
        context.assertTrue(preserved,
                "Pending overflow GOLD_INGOT x9 should be preserved when save() runs before tick()");
        context.succeed();
    }

    @Override
    public void invokeTestMethod(GameTestHelper context, Method method)
            throws ReflectiveOperationException {
        method.invoke(this, context);
    }
}
