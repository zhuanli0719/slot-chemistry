package io.github.zhuanli0719.slotchemistry;

import java.util.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.level.Level;

public final class Materials {
    private static final Set<String> INPUTS = Set.of("lava_bucket","water_bucket","dirt","wheat_seeds",
        "paper","gunpowder","bone_meal","blue_ice","tnt","flint_and_steel","torch","ender_pearl",
        "blaze_powder","ice","redstone","copper_ingot","lightning_rod");
    static String id(ItemStack stack) {
        var key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return key.getNamespace().equals("minecraft") ? key.getPath() : key.toString();
    }
    static Item item(String path) {
        return BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(path));
    }
    static String log(String id) {
        return switch (id) {
            case "azalea","flowering_azalea" -> "oak_log";
            case "mangrove_propagule" -> "mangrove_log";
            default -> id.endsWith("_sapling") && !id.contains(":") ? id.replace("_sapling","_log") : null;
        };
    }
    static boolean safeToSmelt(ItemStack stack) {
        // Unbreakable gear can still carry a durability component.
        return !stack.isDamageableItem() && !stack.isEnchanted() && !stack.has(DataComponents.MAX_DAMAGE);
    }
    static ChemistryEngine.Slot describe(Level level, ItemStack stack) {
        String name = id(stack);
        boolean plant = log(name) != null || stack.getItem() != Items.WITHER_ROSE
            && stack.getItem() instanceof BlockItem b
            && b.getBlock().defaultBlockState().is(BlockTags.SMALL_FLOWERS);
        boolean smelt = safeToSmelt(stack) && level.recipeAccess().propertySet(RecipePropertySet.FURNACE_INPUT).test(stack);
        return new ChemistryEngine.Slot(name,smelt,plant,ItemStack.hashItemAndComponents(stack));
    }
    public static boolean participates(Level level, ItemStack stack) {
        var slot = describe(level,stack);
        return slot.plant() || slot.smelt() || INPUTS.contains(slot.id()) || slot.id().endsWith("_concrete_powder");
    }
}
