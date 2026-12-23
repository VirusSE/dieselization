package mods.dieselization.data.providers;

import mods.dieselization.api.core.DieselizationConstants;
import mods.dieselization.block.DieselizationBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class DieselizationBlockStateProvider extends BlockStateProvider {

    public DieselizationBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, DieselizationConstants.MODID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        // TODO: use a dedicated boiling water texture for heat == 6 once textures/block/boiling_water_still.png exists.
        BlockModelBuilder level1 = cauldronModel("boiling_cauldron_level1", "template_cauldron_level1");
        BlockModelBuilder level2 = cauldronModel("boiling_cauldron_level2", "template_cauldron_level2");
        BlockModelBuilder level3 = cauldronModel("boiling_cauldron_full", "template_cauldron_full");

        getVariantBuilder(DieselizationBlocks.BOILING_CAULDRON.get()).forAllStates(state ->
                ConfiguredModel.builder().modelFile(switch (state.getValue(LayeredCauldronBlock.LEVEL)) {
                    case 1 -> level1;
                    case 2 -> level2;
                    default -> level3;
                }).build());
    }

    private BlockModelBuilder cauldronModel(String name, String parent) {
        return models().withExistingParent("block/" + name, mcLoc("block/" + parent))
                .texture("content", mcLoc("block/water_still"));
    }
}
