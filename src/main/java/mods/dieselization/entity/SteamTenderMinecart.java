package mods.dieselization.entity;

import mods.dieselization.item.DieselizationItems;
import mods.dieselization.screen.tender.SteamTenderMenu;
import mods.dieselization.world.entity.DieselizationEntities;
import mods.railcraft.RailcraftConfig;
import mods.railcraft.api.carts.FluidTransferHandler;
import mods.railcraft.api.carts.Paintable;
import mods.railcraft.api.carts.RollingStock;
import mods.railcraft.world.item.LocomotiveItem;
import net.minecraft.world.item.DyeColor;
import mods.railcraft.api.carts.Side;
import mods.railcraft.util.fluids.FluidTools;
import mods.railcraft.world.entity.vehicle.RailcraftMinecart;
import mods.railcraft.world.entity.vehicle.locomotive.BaseSteamLocomotive;
import mods.railcraft.world.level.material.StandardTank;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;

/**
 * Tender for steam locomotives: carries burnable fuel and water and hands both to a steam locomotive
 * that is coupled directly in front of it (the tender is on the {@link Side#BACK} link of the locomotive).
 */
public class SteamTenderMinecart extends RailcraftMinecart implements FluidTransferHandler, Paintable {

    public static final int FUEL_SLOTS = 12;

    /** Slots of the bucket container ({@link #getLiquidInv()}), same layout as Railcraft's tank cart. */
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_PROCESSING = 1;
    public static final int SLOT_OUTPUT = 2;

    private static final int PROCESS_INTERVAL = 8;
    private static final String TAG_LIQUID_INV = "LiquidInv";
    private static final String TAG_PROCESS_STATE = "ProcessState";

    private static final String TAG_WATER_TANK = "WaterTank";

    private static final EntityDataAccessor<Integer> WATER_PERCENT =
            SynchedEntityData.defineId(SteamTenderMinecart.class, EntityDataSerializers.INT);
    /** Number of distinct fuel types shown in the bunker. */
    public static final int FUEL_DISPLAY_TYPES = 3;
    private static final EntityDataAccessor<ItemStack> FUEL_DISPLAY_0 =
            SynchedEntityData.defineId(SteamTenderMinecart.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<ItemStack> FUEL_DISPLAY_1 =
            SynchedEntityData.defineId(SteamTenderMinecart.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<ItemStack> FUEL_DISPLAY_2 =
            SynchedEntityData.defineId(SteamTenderMinecart.class, EntityDataSerializers.ITEM_STACK);
    private static final java.util.List<EntityDataAccessor<ItemStack>> FUEL_DISPLAYS =
            java.util.List.of(FUEL_DISPLAY_0, FUEL_DISPLAY_1, FUEL_DISPLAY_2);
    private static final EntityDataAccessor<Integer> FILLED_SLOTS =
            SynchedEntityData.defineId(SteamTenderMinecart.class, EntityDataSerializers.INT);

    private static final String TAG_PRIMARY_COLOR = "primaryColor";
    private static final String TAG_SECONDARY_COLOR = "secondaryColor";
    private static final DyeColor DEFAULT_PRIMARY = DyeColor.LIGHT_GRAY;
    private static final DyeColor DEFAULT_SECONDARY = DyeColor.GRAY;

    private static final EntityDataAccessor<Integer> PRIMARY_COLOR =
            SynchedEntityData.defineId(SteamTenderMinecart.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SECONDARY_COLOR =
            SynchedEntityData.defineId(SteamTenderMinecart.class, EntityDataSerializers.INT);

    private final StandardTank waterTank = StandardTank
            .ofCapacity(RailcraftConfig.SERVER.tankCartFluidCapacity.get() * FluidType.BUCKET_VOLUME / 2)
            .filter(Tags.Fluids.WATER);

    /** GUI-only container for buckets/fluid containers; not exposed to hoppers or locomotives. */
    private final SimpleContainer liquidInv = new SimpleContainer(3) {
        @Override
        public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
            return slot == SLOT_INPUT && isWaterContainer(stack);
        }
    };
    private int fluidProcessingTimer;
    /** Keeps a container draining/filling until it is done, otherwise an emptied bucket would be refilled at once. */
    private FluidTools.ProcessState processState = FluidTools.ProcessState.RESET;

    public SteamTenderMinecart(EntityType<?> type, Level level) {
        super(type, level);
    }

    public SteamTenderMinecart(ItemStack itemStack, double x, double y, double z, ServerLevel level) {
        super(itemStack, DieselizationEntities.STEAM_TENDER.get(), x, y, z, level);
        this.loadFromItemStack(itemStack);
    }

    public SimpleContainer getLiquidInv() {
        return this.liquidInv;
    }

    /** Empty fluid containers, or ones that contain water. */
    public static boolean isWaterContainer(ItemStack stack) {
        if (stack.isEmpty() || !FluidTools.isFluidHandler(stack)) {
            return false;
        }
        return FluidUtil.getFluidContained(stack).map(fluid -> fluid.is(Tags.Fluids.WATER)).orElse(true);
    }

    public StandardTank getWaterTank() {
        return this.waterTank;
    }

    /** Water fill level in percent (0-100), synchronized to the client for rendering. */
    public int getWaterPercent() {
        return this.entityData.get(WATER_PERCENT);
    }

    /** Single-item copy of the first fuel stack, synchronized to the client for the fuel bunker. */
    public ItemStack getFuelDisplay() {
        return this.getFuelDisplay(0);
    }

    /** Single-item copy of the n-th distinct fuel type (0 to {@link #FUEL_DISPLAY_TYPES} - 1), empty if none. */
    public ItemStack getFuelDisplay(int index) {
        return this.entityData.get(FUEL_DISPLAYS.get(index));
    }

    /** Number of occupied fuel slots, synchronized to the client for the bunker content. */
    public int getFilledSlots() {
        return this.entityData.get(FILLED_SLOTS);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WATER_PERCENT, 0);
        for (var accessor : FUEL_DISPLAYS) {
            builder.define(accessor, ItemStack.EMPTY);
        }
        builder.define(FILLED_SLOTS, 0);
        builder.define(PRIMARY_COLOR, DEFAULT_PRIMARY.getId());
        builder.define(SECONDARY_COLOR, DEFAULT_SECONDARY.getId());
    }

    @Override
    public DyeColor getPrimaryDyeColor() {
        return DyeColor.byId(this.entityData.get(PRIMARY_COLOR));
    }

    @Override
    public DyeColor getSecondaryDyeColor() {
        return DyeColor.byId(this.entityData.get(SECONDARY_COLOR));
    }

    public void setPrimaryColor(DyeColor color) {
        this.entityData.set(PRIMARY_COLOR, color.getId());
    }

    public void setSecondaryColor(DyeColor color) {
        this.entityData.set(SECONDARY_COLOR, color.getId());
    }

    @Override
    protected void loadFromItemStack(@NotNull ItemStack stack) {
        super.loadFromItemStack(stack);
        if (stack.getItem() instanceof LocomotiveItem) {
            var colors = LocomotiveItem.getColor(stack);
            this.setPrimaryColor(colors.primary());
            this.setSecondaryColor(colors.secondary());
        }
    }

    @Override
    public @NotNull ItemStack getPickResult() {
        ItemStack stack = super.getPickResult();
        LocomotiveItem.setItemColorData(stack, this.getPrimaryDyeColor(), this.getSecondaryDyeColor());
        return stack;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }
        this.tickLiquidProcessing();
        int capacity = this.waterTank.getCapacity();
        int percent = capacity <= 0 ? 0 : this.waterTank.getFluidAmount() * 100 / capacity;
        if (percent != this.entityData.get(WATER_PERCENT)) {
            this.entityData.set(WATER_PERCENT, percent);
        }

        this.updateFuelDisplay();
    }

    /** Collects up to {@link #FUEL_DISPLAY_TYPES} distinct item types and the filled slot count for the bunker. */
    private void updateFuelDisplay() {
        java.util.List<ItemStack> types = new java.util.ArrayList<>();
        int filled = 0;
        for (ItemStack stack : this.getItemStacks()) {
            if (stack.isEmpty()) {
                continue;
            }
            filled++;
            if (types.size() < FUEL_DISPLAY_TYPES
                    && types.stream().noneMatch(known -> ItemStack.isSameItemSameComponents(known, stack))) {
                types.add(stack.copyWithCount(1));
            }
        }
        for (int i = 0; i < FUEL_DISPLAY_TYPES; i++) {
            ItemStack display = i < types.size() ? types.get(i) : ItemStack.EMPTY;
            var accessor = FUEL_DISPLAYS.get(i);
            if (!ItemStack.matches(display, this.entityData.get(accessor))) {
                this.entityData.set(accessor, display);
            }
        }
        if (filled != this.entityData.get(FILLED_SLOTS)) {
            this.entityData.set(FILLED_SLOTS, filled);
        }
    }

    private void tickLiquidProcessing() {
        ItemStack input = this.liquidInv.getItem(SLOT_INPUT);
        if (!input.isEmpty() && !isWaterContainer(input)) {
            Containers.dropItemStack(this.level(), this.getX(), this.getY(), this.getZ(), input);
            this.liquidInv.setItem(SLOT_INPUT, ItemStack.EMPTY);
        }
        if (++this.fluidProcessingTimer >= PROCESS_INTERVAL) {
            this.fluidProcessingTimer = 0;
            this.processLiquidContainer();
        }
    }

    /**
     * One processing step (same behaviour as Railcraft's {@code FluidTools.processContainer} with
     * DRAIN_THEN_FILL, implemented here because that helper did not move items in our container):
     * input -> processing, empty/fill the container in the processing slot, then move it to the output.
     */
    private void processLiquidContainer() {
        ItemStack processing = this.liquidInv.getItem(SLOT_PROCESSING);
        if (processing.isEmpty()) {
            ItemStack input = this.liquidInv.getItem(SLOT_INPUT);
            if (!input.isEmpty()) {
                this.liquidInv.setItem(SLOT_PROCESSING, input.split(1));
                this.liquidInv.setItem(SLOT_INPUT, input.isEmpty() ? ItemStack.EMPTY : input);
            }
            this.processState = FluidTools.ProcessState.RESET;
            return;
        }
        FluidTools.ProcessState state = this.processState;
        if (state == FluidTools.ProcessState.RESET) {
            boolean hasFluid = FluidUtil.getFluidContained(processing).isPresent();
            state = hasFluid && !this.waterTank.isFull()
                    ? FluidTools.ProcessState.DRAINING : FluidTools.ProcessState.FILLING;
        }
        FluidActionResult result = state == FluidTools.ProcessState.DRAINING
                ? FluidUtil.tryEmptyContainer(processing, this.waterTank, FluidType.BUCKET_VOLUME, null, true)
                : FluidUtil.tryFillContainer(processing, this.waterTank, FluidType.BUCKET_VOLUME, null, true);
        if (result.isSuccess()) {
            this.liquidInv.setItem(SLOT_PROCESSING, result.getResult());
            this.processState = state;
            return;
        }
        this.processState = FluidTools.ProcessState.RESET;
        ItemStack output = this.liquidInv.getItem(SLOT_OUTPUT);
        if (output.isEmpty()) {
            this.liquidInv.setItem(SLOT_OUTPUT, processing);
            this.liquidInv.setItem(SLOT_PROCESSING, ItemStack.EMPTY);
        } else if (ItemStack.isSameItemSameComponents(output, processing)
                && output.getCount() < output.getMaxStackSize()) {
            output.grow(1);
            this.liquidInv.setItem(SLOT_OUTPUT, output);
            this.liquidInv.setItem(SLOT_PROCESSING, ItemStack.EMPTY);
        }
    }

    @Override
    public void remove(@NotNull RemovalReason reason) {
        if (!this.level().isClientSide() && reason.shouldDestroy()) {
            Containers.dropContents(this.level(), this, this.liquidInv);
        }
        super.remove(reason);
    }

    /**
     * Sneak + right click opens the GUI, a plain right click sits the player down.
     */
    @Override
    public @NotNull InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
        if (player.isSecondaryUseActive()) {
            return super.interact(player, hand);
        }
        if (FluidTools.interactWithFluidHandler(player, hand, this.waterTank)) {
            return InteractionResult.SUCCESS;
        }
        if (this.isVehicle()) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide()) {
            return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean canBeRidden() {
        return true;
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put(TAG_WATER_TANK, this.waterTank.writeToNBT(this.registryAccess(), new CompoundTag()));
        ListTag liquids = new ListTag();
        for (int slot = 0; slot < this.liquidInv.getContainerSize(); slot++) {
            ItemStack stack = this.liquidInv.getItem(slot);
            if (!stack.isEmpty()) {
                CompoundTag entry = (CompoundTag) stack.save(this.registryAccess(), new CompoundTag());
                entry.putByte("Slot", (byte) slot);
                liquids.add(entry);
            }
        }
        tag.put(TAG_LIQUID_INV, liquids);
        tag.putString(TAG_PROCESS_STATE, this.processState.getSerializedName());
        tag.putInt(TAG_PRIMARY_COLOR, this.getPrimaryDyeColor().getId());
        tag.putInt(TAG_SECONDARY_COLOR, this.getSecondaryDyeColor().getId());
    }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.waterTank.readFromNBT(this.registryAccess(), tag.getCompound(TAG_WATER_TANK));
        this.liquidInv.clearContent();
        ListTag liquids = tag.getList(TAG_LIQUID_INV, Tag.TAG_COMPOUND);
        for (int i = 0; i < liquids.size(); i++) {
            CompoundTag entry = liquids.getCompound(i);
            int slot = entry.getByte("Slot") & 255;
            if (slot < this.liquidInv.getContainerSize()) {
                ItemStack.parse(this.registryAccess(), entry).ifPresent(stack -> this.liquidInv.setItem(slot, stack));
            }
        }
        this.processState = FluidTools.ProcessState.fromName(tag.getString(TAG_PROCESS_STATE));
        if (tag.contains(TAG_PRIMARY_COLOR)) {
            this.setPrimaryColor(DyeColor.byId(tag.getInt(TAG_PRIMARY_COLOR)));
        }
        if (tag.contains(TAG_SECONDARY_COLOR)) {
            this.setSecondaryColor(DyeColor.byId(tag.getInt(TAG_SECONDARY_COLOR)));
        }
    }

    @Override
    public int getContainerSize() {
        return FUEL_SLOTS;
    }

    @Override
    public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
        return isFuel(stack);
    }

    private static boolean isFuel(ItemStack stack) {
        return !stack.isEmpty() && !stack.hasCraftingRemainingItem() && stack.getBurnTime(null) > 0;
    }

    /** True if the requester is a steam locomotive and this tender is directly on its back link. */
    private boolean isDirectlyBehind(RollingStock requester) {
        return requester.entity() instanceof BaseSteamLocomotive
                && requester.linkAt(Side.BACK)
                .map(RollingStock::entity)
                .filter(cart -> cart == this)
                .isPresent();
    }

    // --- item transfer (ItemTransferHandler via RailcraftMinecart) ---

    @Override
    public boolean canPassItemRequests(@NotNull ItemStack stack) {
        return false;
    }

    @Override
    public boolean canAcceptPushedItem(@NotNull RollingStock requester, @NotNull ItemStack stack) {
        return !(requester.entity() instanceof BaseSteamLocomotive) && isFuel(stack);
    }

    @Override
    public boolean canProvidePulledItem(@NotNull RollingStock requester, @NotNull ItemStack stack) {
        return this.isDirectlyBehind(requester) && isFuel(stack);
    }

    // --- fluid transfer ---

    @Override
    public boolean canPassFluidRequests(@NotNull FluidStack fluid) {
        return false;
    }

    @Override
    public boolean canAcceptPushedFluid(@NotNull RollingStock requester, @NotNull FluidStack fluid) {
        return !(requester.entity() instanceof BaseSteamLocomotive) && fluid.is(Tags.Fluids.WATER);
    }

    @Override
    public boolean canProvidePulledFluid(@NotNull RollingStock requester, @NotNull FluidStack fluid) {
        return this.isDirectlyBehind(requester) && fluid.is(Tags.Fluids.WATER);
    }

    @Override
    protected @NotNull Item getDropItem() {
        return DieselizationItems.STEAM_TENDER.get();
    }

    @Override
    protected @NotNull AbstractContainerMenu createMenu(int id, @NotNull Inventory inventory) {
        return new SteamTenderMenu(id, inventory, this);
    }
}
