package abilliontrillionstars.hextended.registry;

import abilliontrillionstars.hextended.HextendedStaves;
import abilliontrillionstars.hextended.recipe.LanisSealThingsRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class HextendedStavesRecipes {

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, HextendedStaves.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<LanisSealThingsRecipe>> SEAL_DRAWING_ORB =
            SERIALIZERS.register("seal_drawing_orb",
                    () -> new SimpleCraftingRecipeSerializer<>(LanisSealThingsRecipe::new));


}
