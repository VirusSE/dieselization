package mods.dieselization.gametest;

import mods.dieselization.entity.SteamTenderMinecart;
import mods.dieselization.item.DieselizationItems;
import mods.railcraft.api.carts.RollingStock;
import mods.railcraft.api.carts.Side;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import mods.dieselization.world.entity.DieselizationEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Regression tests for the steam tender (docs/decisions.md D16). Run with {@code ./gradlew runGameTestServer}.
 */
@GameTestHolder("dieselization")
@PrefixGameTestTemplate(false)
public class TenderGameTests {

    private static final String TEMPLATE = "empty";
    private static final int PROCESS_TICKS = 60;

    private static SteamTenderMinecart spawnTender(GameTestHelper helper) {
        SteamTenderMinecart tender = helper.spawn(DieselizationEntities.STEAM_TENDER.get(), new BlockPos(2, 2, 2));
        tender.setNoGravity(true);
        return tender;
    }

    private static String liquidState(SteamTenderMinecart tender) {
        return "[in=" + tender.getLiquidInv().getItem(0) + ", proc=" + tender.getLiquidInv().getItem(1)
                + ", out=" + tender.getLiquidInv().getItem(2) + ", tank=" + tender.getWaterTank().getFluidAmount()
                + ", alive=" + tender.isAlive() + ", tickCount=" + tender.tickCount + "]";
    }

    @GameTest(template = TEMPLATE)
    public static void fuelSlotCountIsTwelve(GameTestHelper helper) {
        SteamTenderMinecart tender = spawnTender(helper);
        helper.assertTrue(tender.getContainerSize() == 12, "expected 12 fuel slots, got " + tender.getContainerSize());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void lavaBucketIsNoFuelAndNoInput(GameTestHelper helper) {
        SteamTenderMinecart tender = spawnTender(helper);
        ItemStack lava = new ItemStack(Items.LAVA_BUCKET);
        helper.assertTrue(!tender.canPlaceItem(0, lava), "lava bucket must not be accepted as fuel");
        helper.assertTrue(!SteamTenderMinecart.isWaterContainer(lava), "lava bucket must not be accepted as input");
        helper.assertTrue(tender.canPlaceItem(0, new ItemStack(Items.COAL)), "coal must be accepted as fuel");
        helper.assertTrue(SteamTenderMinecart.isWaterContainer(new ItemStack(Items.WATER_BUCKET)), "water bucket input");
        helper.assertTrue(SteamTenderMinecart.isWaterContainer(new ItemStack(Items.BUCKET)), "empty bucket input");
        helper.succeed();
    }

    /** Regression: processContainer did not move buckets in our container, the bucket stayed in the input slot. */
    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void waterBucketFillsTank(GameTestHelper helper) {
        SteamTenderMinecart tender = spawnTender(helper);
        tender.getLiquidInv().setItem(SteamTenderMinecart.SLOT_INPUT, new ItemStack(Items.WATER_BUCKET));
        helper.runAfterDelay(PROCESS_TICKS, () -> {
            helper.assertTrue(tender.getWaterTank().getFluidAmount() == 1000,
                    "tank should hold 1000 mB: " + liquidState(tender));
            helper.assertTrue(tender.getLiquidInv().getItem(SteamTenderMinecart.SLOT_OUTPUT).is(Items.BUCKET),
                    "empty bucket expected in output");
            helper.assertTrue(tender.getLiquidInv().getItem(SteamTenderMinecart.SLOT_INPUT).isEmpty(), "input empty");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void emptyBucketIsFilledFromTank(GameTestHelper helper) {
        SteamTenderMinecart tender = spawnTender(helper);
        tender.getWaterTank().fill(new FluidStack(Fluids.WATER, 4000), IFluidHandler.FluidAction.EXECUTE);
        tender.getLiquidInv().setItem(SteamTenderMinecart.SLOT_INPUT, new ItemStack(Items.BUCKET));
        helper.runAfterDelay(PROCESS_TICKS, () -> {
            helper.assertTrue(tender.getWaterTank().getFluidAmount() == 3000,
                    "tank should hold 3000 mB: " + liquidState(tender));
            helper.assertTrue(tender.getLiquidInv().getItem(SteamTenderMinecart.SLOT_OUTPUT).is(Items.WATER_BUCKET),
                    "water bucket expected in output");
            helper.succeed();
        });
    }

    /** Regression: SimpleContainer.createTag dropped the slot index, buckets moved to the first slot on reload. */
    @GameTest(template = TEMPLATE)
    public static void nbtRoundTripKeepsSlots(GameTestHelper helper) {
        SteamTenderMinecart tender = spawnTender(helper);
        tender.getLiquidInv().setItem(SteamTenderMinecart.SLOT_OUTPUT, new ItemStack(Items.WATER_BUCKET));
        tender.setItem(11, new ItemStack(Items.COAL, 5));
        CompoundTag tag = tender.saveWithoutId(new CompoundTag());

        SteamTenderMinecart copy = spawnTender(helper);
        copy.load(tag);
        helper.assertTrue(copy.getLiquidInv().getItem(SteamTenderMinecart.SLOT_OUTPUT).is(Items.WATER_BUCKET),
                "bucket must stay in output slot");
        helper.assertTrue(copy.getLiquidInv().getItem(SteamTenderMinecart.SLOT_INPUT).isEmpty(), "input must be empty");
        helper.assertTrue(copy.getItem(11).is(Items.COAL) && copy.getItem(11).getCount() == 5, "coal in fuel slot 11");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void destroyedTenderDropsBuckets(GameTestHelper helper) {
        SteamTenderMinecart tender = spawnTender(helper);
        tender.getLiquidInv().setItem(SteamTenderMinecart.SLOT_OUTPUT, new ItemStack(Items.WATER_BUCKET));
        tender.kill();
        helper.runAfterDelay(5, () -> {
            helper.assertItemEntityPresent(Items.WATER_BUCKET, new BlockPos(2, 2, 2), 4.0);
            helper.succeed();
        });
    }

    private static RollingStock steamLoco(GameTestHelper helper) {
        var type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath("railcraft", "steam_locomotive"));
        var loco = helper.spawn(type, new net.minecraft.world.phys.Vec3(3.5, 2.0, 2.5));
        loco.setNoGravity(true);
        loco.setYRot(180.0F);
        return RollingStock.getOrThrow((AbstractMinecart) loco);
    }

    /** Fuel is only handed to a steam locomotive that has the tender directly on its back link. */
    @GameTest(template = TEMPLATE)
    public static void tenderSuppliesOnlyCoupledSteamLocomotive(GameTestHelper helper) {
        SteamTenderMinecart tender = spawnTender(helper);
        tender.setItem(0, new ItemStack(Items.COAL, 8));
        RollingStock loco = steamLoco(helper);

        ItemStack unlinked = loco.pullItem(stack -> stack.is(Items.COAL));
        helper.assertTrue(unlinked.isEmpty(), "uncoupled tender must not supply coal, got " + unlinked);

        helper.assertTrue(loco.link(RollingStock.getOrThrow(tender)), "linking loco and tender failed");
        if (loco.linkAt(Side.FRONT).isPresent()) {
            // link() attaches to the nearest end; flip so that the tender hangs on the locomotive's back
            loco.swapLinks(Side.FRONT);
        }
        helper.assertTrue(loco.linkAt(Side.BACK).map(RollingStock::entity).filter(e -> e == tender).isPresent(),
                "tender must sit on the back link of the locomotive: front=" + loco.linkAt(Side.FRONT).map(r -> r.entity().getType().toString())
                        + " back=" + loco.linkAt(Side.BACK).map(r -> r.entity().getType().toString())
                        + " tenderFront=" + RollingStock.getOrThrow(tender).linkAt(Side.FRONT).isPresent()
                        + " tenderBack=" + RollingStock.getOrThrow(tender).linkAt(Side.BACK).isPresent());
        ItemStack linked = loco.pullItem(stack -> stack.is(Items.COAL));
        helper.assertTrue(linked.is(Items.COAL), "coupled tender must supply coal, got " + linked);
        helper.succeed();
    }

    /** Bunker display: filled slot count and up to three distinct item types are synchronized for the renderer. */
    @GameTest(template = TEMPLATE)
    public static void fuelDisplayShowsDistinctTypes(GameTestHelper helper) {
        SteamTenderMinecart tender = spawnTender(helper);
        helper.assertTrue(tender.getFilledSlots() == 0 && tender.getFuelDisplay(0).isEmpty(), "display must start empty");

        tender.setItem(0, new ItemStack(Items.COAL, 8));
        tender.setItem(1, new ItemStack(Items.COAL, 4));
        tender.setItem(2, new ItemStack(Items.CHARCOAL, 2));
        tender.setItem(3, new ItemStack(Items.BLAZE_ROD, 1));
        tender.setItem(4, new ItemStack(Items.STICK, 1));
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(tender.getFilledSlots() == 5, "filled slots should be 5, got " + tender.getFilledSlots());
            helper.assertTrue(tender.getFuelDisplay(0).is(Items.COAL), "type 0 should be coal");
            helper.assertTrue(tender.getFuelDisplay(1).is(Items.CHARCOAL), "type 1 should be charcoal");
            helper.assertTrue(tender.getFuelDisplay(2).is(Items.BLAZE_ROD), "type 2 should be blaze rod (max 3 types)");

            for (int i = 0; i < tender.getContainerSize(); i++) {
                tender.setItem(i, ItemStack.EMPTY);
            }
            helper.runAfterDelay(2, () -> {
                helper.assertTrue(tender.getFilledSlots() == 0 && tender.getFuelDisplay(0).isEmpty(),
                        "display must clear when the tender is emptied");
                helper.succeed();
            });
        });
    }

    /** Regression (tester): the tender item must drop when the tender is destroyed by a player. */
    @GameTest(template = TEMPLATE)
    public static void tenderDropsItemWhenDestroyedByPlayer(GameTestHelper helper) {
        SteamTenderMinecart tender = spawnTender(helper);
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        for (int i = 0; i < 20 && tender.isAlive(); i++) {
            tender.hurt(helper.getLevel().damageSources().playerAttack(player), 20.0F);
        }
        helper.assertTrue(!tender.isAlive(), "tender must be destroyed by repeated player attacks");
        helper.runAfterDelay(5, () -> {
            helper.assertItemEntityPresent(DieselizationItems.STEAM_TENDER.get(), new BlockPos(2, 2, 2), 4.0);
            helper.succeed();
        });
    }
}
