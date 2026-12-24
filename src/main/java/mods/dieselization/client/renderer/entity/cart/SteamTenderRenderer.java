package mods.dieselization.client.renderer.entity.cart;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mods.railcraft.client.util.CuboidModel;
import mods.railcraft.client.util.CuboidModelRenderer;
import mods.railcraft.client.util.FluidRenderer;
import mods.railcraft.client.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import mods.dieselization.api.core.DieselizationConstants;
import mods.dieselization.client.model.DieselizationModelLayers;
import mods.dieselization.client.model.SteamTenderModel;
import mods.dieselization.entity.SteamTenderMinecart;
import mods.railcraft.client.renderer.entity.cart.CustomMinecartRenderer;
import mods.railcraft.season.Seasons;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.DyeColor;
import org.jetbrains.annotations.NotNull;

/**
 * Renders the steam tender like a Railcraft locomotive: primary and secondary layers are tinted with the
 * cart colors, the "nocolor" layer is untinted and the snow layer is shown during the Polar Express season.
 */
public class SteamTenderRenderer extends CustomMinecartRenderer<SteamTenderMinecart> {

    private static final String TEXTURE_FOLDER = "textures/entity/steam_tender/";

    private static final RandomSource RANDOM = RandomSource.create();
    /** Bunker cavity in model pixels (relative to the entity origin after the model's 8/8/8 pivot). */
    private static final float CENTER_X = 7.0F;
    private static final float CENTER_Z = 0.0F;
    private static final float FLOOR_Y = 1.0F;
    private static final float ITEM_AREA_X = 3.0F;
    private static final float ITEM_AREA_Z = 7.0F;
    private static final float ITEM_SCALE = 0.7F;
    private static final float WINDOW_WIDTH = 3.0F;
    private static final float WINDOW_HEIGHT = SteamTenderModel.WINDOW_HEIGHT;
    private static final float WINDOW_BOTTOM_Y = SteamTenderModel.WINDOW_TOP_Y + SteamTenderModel.WINDOW_HEIGHT;
    private static final float WINDOW_DEPTH = 0.9F;

    private final SteamTenderModel model;
    private final SteamTenderModel snowLayer;
    private final ResourceLocation[] textures = {
            DieselizationConstants.rl(TEXTURE_FOLDER + "primary.png"),
            DieselizationConstants.rl(TEXTURE_FOLDER + "secondary.png"),
            DieselizationConstants.rl(TEXTURE_FOLDER + "nocolor.png"),
            DieselizationConstants.rl(TEXTURE_FOLDER + "snow.png")};

    public SteamTenderRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new SteamTenderModel(context.bakeLayer(DieselizationModelLayers.STEAM_TENDER));
        this.snowLayer = new SteamTenderModel(context.bakeLayer(DieselizationModelLayers.STEAM_TENDER_SNOW));
    }

    protected int getPrimaryColor(SteamTenderMinecart cart) {
        return Seasons.isGhostTrain(cart)
                ? DyeColor.LIGHT_GRAY.getTextureDiffuseColor()
                : cart.getPrimaryColor();
    }

    protected int getSecondaryColor(SteamTenderMinecart cart) {
        return Seasons.isGhostTrain(cart)
                ? DyeColor.LIGHT_GRAY.getTextureDiffuseColor()
                : cart.getSecondaryColor();
    }

    @Override
    protected void renderBody(@NotNull SteamTenderMinecart cart, float partialTicks, @NotNull PoseStack poseStack,
                              @NotNull MultiBufferSource buffer, int packedLight, int color) {
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);

        int alpha = FastColor.ARGB32.alpha(color);
        int[] tints = {this.getPrimaryColor(cart), this.getSecondaryColor(cart), 0xFFFFFF};
        for (int layer = 0; layer < tints.length; layer++) {
            this.model.setupAnim(cart, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F);
            var consumer = buffer.getBuffer(this.model.renderType(this.textures[layer]));
            this.model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                    FastColor.ARGB32.color(alpha, tints[layer]));
        }

        if (Seasons.isPolarExpress(cart)) {
            this.snowLayer.setupAnim(cart, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F);
            var consumer = buffer.getBuffer(this.snowLayer.renderType(this.textures[3]));
            this.snowLayer.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                    FastColor.ARGB32.colorFromFloat(1.0F, 1.0F, 1.0F, 1.0F));
        }

        this.renderWater(cart, poseStack, buffer, packedLight);
        this.renderFuel(cart, poseStack, buffer, packedLight);

        poseStack.popPose();
    }

    /**
     * Fills the tank windows from the bottom with water. The anthracite gauge columns of the model cover the
     * rest of the window. Called inside the model's mirrored pose, so local axes equal model-space axes.
     * Windows (model pixels, pivot 8/8/8 already applied): x 0..2, y -6..0, z -8..-7 (left) and 7..8 (right).
     */
    private void renderWater(SteamTenderMinecart cart, PoseStack poseStack, MultiBufferSource buffer,
                             int packedLight) {
        int percent = cart.getWaterPercent();
        if (percent <= 0) {
            return;
        }
        FluidStack water = new FluidStack(Fluids.WATER, 1000);
        float height = WINDOW_HEIGHT * Mth.clamp(percent, 0, 100) / 100.0F;
        int color = RenderUtil.getColorARGB(water);
        // same footprint as the gauge columns: 3 px wide (x -1..2), 0.9 px deep, 0.05 px behind the tank wall
        float[] zs = {-7.95F, 7.05F};
        for (float z : zs) {
            CuboidModel fluidModel = FluidRenderer.getFluidModel(water, WINDOW_WIDTH / 16.0F, height / 16.0F,
                    WINDOW_DEPTH / 16.0F, FluidRenderer.FluidType.STILL);
            poseStack.pushPose();
            // the cuboid grows towards +y (down in model space), so start `height` above the window bottom
            poseStack.translate(-1.0F / 16.0F, (WINDOW_BOTTOM_Y - height) / 16.0F, z / 16.0F);
            fluidModel.setPackedLight(RenderUtil.calculateGlowLight(packedLight, water));
            fluidModel.setPackedOverlay(OverlayTexture.NO_OVERLAY);
            CuboidModelRenderer.render(fluidModel, poseStack, buffer.getBuffer(Sheets.cutoutBlockSheet()), color,
                    CuboidModelRenderer.FaceDisplay.FRONT, true);
            poseStack.popPose();
        }
    }

    /**
     * Shows a handful of the loaded fuel items inside the bunker cavity (model space x -4..2, y -13..-7,
     * z -14..-2 relative to the model pivot at 8/8/8). Called inside the model's mirrored pose.
     */
    private void renderFuel(SteamTenderMinecart cart, PoseStack poseStack, MultiBufferSource buffer,
                            int packedLight) {
        int filled = cart.getFilledSlots();
        if (filled <= 0) {
            return;
        }
        java.util.List<ItemStack> types = new java.util.ArrayList<>();
        for (int i = 0; i < SteamTenderMinecart.FUEL_DISPLAY_TYPES; i++) {
            ItemStack display = cart.getFuelDisplay(i);
            if (!display.isEmpty()) {
                types.add(display);
            }
        }
        if (types.isEmpty()) {
            return;
        }

        int count = Mth.clamp((int) Math.ceil(filled / 2.0), 1, 6);
        RANDOM.setSeed(cart.getId());
        for (int i = 0; i < count; i++) {
            ItemStack stack = types.get(i % types.size());
            float dx = (float) (RANDOM.nextDouble() - 0.5D) * (ITEM_AREA_X / 16.0F);
            float dz = (float) (RANDOM.nextDouble() - 0.5D) * (ITEM_AREA_Z / 16.0F);
            float layer = (i / 2) * 0.06F;

            poseStack.pushPose();
            // bunker center in model pixels: x = 8 - 1, z = 8 - 8, floor (frame top) at y = 8 - 7
            poseStack.translate(CENTER_X / 16.0F + dx, FLOOR_Y / 16.0F - 0.03F - layer, CENTER_Z / 16.0F + dz);
            poseStack.scale(-ITEM_SCALE, -ITEM_SCALE, ITEM_SCALE);
            poseStack.mulPose(Axis.YP.rotationDegrees(RANDOM.nextFloat() * 360.0F));
            // lay the item flat so it is visible from above
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.GROUND, packedLight,
                    OverlayTexture.NO_OVERLAY, poseStack, buffer, cart.level(), cart.getId() + i);
            poseStack.popPose();
        }
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull SteamTenderMinecart cart) {
        return this.textures[2];
    }
}
