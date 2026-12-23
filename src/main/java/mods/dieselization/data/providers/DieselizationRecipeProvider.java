package mods.dieselization.data.providers;

import mods.dieselization.item.DieselizationItems;
import mods.railcraft.world.item.RailcraftItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;

import java.util.concurrent.CompletableFuture;

public class DieselizationRecipeProvider extends RecipeProvider {

    public DieselizationRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        // Steam locomotive tender: half a cargo cart plus half a tank cart.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, DieselizationItems.STEAM_TENDER.get())
                .requires(RailcraftItems.CARGO_MINECART.get())
                .requires(RailcraftItems.TANK_MINECART.get())
                .unlockedBy("has_cargo_minecart", has(RailcraftItems.CARGO_MINECART.get()))
                .unlockedBy("has_tank_minecart", has(RailcraftItems.TANK_MINECART.get()))
                .save(output);
    }
}
