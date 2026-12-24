package mods.dieselization.client.model;

import mods.dieselization.entity.SteamTenderMinecart;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

/**
 * Placeholder geometry for the steam tender. Wheels and frame use the same UV offsets as the locomotive
 * models (shared axle texture); tank and bunker UVs must be adjusted to the final 128x64 texture.
 */
public class SteamTenderModel extends HierarchicalModel<SteamTenderMinecart> {

    /** Tank window height in px (primary.png hole, model box y -13..-9). Shared with the water renderer. */
    public static final float WINDOW_HEIGHT = 4.0F;
    /** Y of the window top in model space with the 8/8/8 pivot applied (box y -13 + 8). */
    public static final float WINDOW_TOP_Y = -5.0F;
    /** Gauge columns start this many px above the window top (hidden behind the tank wall, which ends at -7). */
    private static final float GAUGE_OVERHANG = 0.9F;
    private static final float GAUGE_HEIGHT = WINDOW_HEIGHT + GAUGE_OVERHANG;
    private static final String LEFT_GAUGE = "leftGauge";
    private static final String RIGHT_GAUGE = "rightGauge";

    private final ModelPart root;

    public SteamTenderModel(ModelPart root) {
        super(RenderType::entityTranslucentCull);
        this.root = root;
    }

    public static LayerDefinition createBodyLayer(CubeDeformation deformation) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("wheels",
                CubeListBuilder.create().texOffs(1, 23).addBox(-20, -5, -16, 23, 2, 16, deformation),
                PartPose.offset(8, 8, 8));
        root.addOrReplaceChild("frame",
                CubeListBuilder.create().texOffs(1, 1).addBox(-21, -7, -17, 25, 2, 18, deformation),
                PartPose.offset(8, 8, 8));
        // Seat
        root.addOrReplaceChild("seat",
                CubeListBuilder.create().texOffs(1, 44).addBox(-16, -9, -14, 10, 2, 12, deformation),
                PartPose.offset(8, 8, 8));
        // Water tanks
        root.addOrReplaceChild("leftTank",
                CubeListBuilder.create().texOffs(55, 42).addBox(-19, -15, -16, 13, 8, 3, deformation),
                PartPose.offset(8, 8, 8));
        root.addOrReplaceChild("rightTank",
                CubeListBuilder.create().texOffs(95, 42).addBox(-19, -15, -3, 13, 8, 3, deformation),
                PartPose.offset(8, 8, 8));
        // Fuel bunker at the rear
        root.addOrReplaceChild("frontBunker",
                CubeListBuilder.create().texOffs(73, 38).addBox(-6, -15, -16, 2, 8, 16, deformation),
                PartPose.offset(8, 8, 8));
        root.addOrReplaceChild("leftBunker",
                CubeListBuilder.create().texOffs(91, 29).addBox(-4, -13, -16, 6, 6, 2, deformation),
                PartPose.offset(8, 8, 8));
        root.addOrReplaceChild("rightBunker",
                CubeListBuilder.create().texOffs(109, 29).addBox(-4, -13, -2, 6, 6, 2, deformation),
                PartPose.offset(8, 8, 8));
        root.addOrReplaceChild("rearBunker",
                CubeListBuilder.create().texOffs(89, 1).addBox(2, -13, -16, 2, 6, 16, deformation),
                PartPose.offset(8, 8, 8));

        // Gauge columns inside the tank windows (anthracite "empty" part). The pivot sits at the top of the
        // window, so scaling Y shrinks the column towards the top while the water rises from the bottom.
        // The columns are one pixel wider than the window (hidden behind the tank wall) and sit 0.05 px behind
        // the outer tank face, which avoids gaps at the window edge and z-fighting with the tank wall.
        root.addOrReplaceChild(LEFT_GAUGE,
                CubeListBuilder.create().texOffs(110, 1).addBox(-1, 0, 0, 3, GAUGE_HEIGHT, 0.9F, deformation),
                PartPose.offset(0, WINDOW_TOP_Y - GAUGE_OVERHANG, -7.95F));
        root.addOrReplaceChild(RIGHT_GAUGE,
                CubeListBuilder.create().texOffs(107, 1).addBox(-1, 0, 0, 3, GAUGE_HEIGHT, 0.9F, deformation),
                PartPose.offset(0, WINDOW_TOP_Y - GAUGE_OVERHANG, 7.05F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(SteamTenderMinecart entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float empty = 1.0F - Mth.clamp(entity.getWaterPercent() / 100.0F, 0.0F, 1.0F);
        // the column starts GAUGE_OVERHANG px above the window; its lower edge must sit at WINDOW_TOP_Y + WINDOW_HEIGHT * empty
        float scale = (GAUGE_OVERHANG + WINDOW_HEIGHT * empty) / GAUGE_HEIGHT;
        this.root.getChild(LEFT_GAUGE).yScale = scale;
        this.root.getChild(RIGHT_GAUGE).yScale = scale;
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
