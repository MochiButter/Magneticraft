package io.github.magneticraft.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class HammerItem extends Item {
    private final Ingredient repairItem;

    public HammerItem(Ingredient repairItem, Properties pProperties) {
        super(pProperties);
        this.repairItem = repairItem;
    }

    @Override
    public boolean isValidRepairItem(ItemStack pToRepair, ItemStack pRepair) {
        return repairItem.test(pRepair);
    }
}
