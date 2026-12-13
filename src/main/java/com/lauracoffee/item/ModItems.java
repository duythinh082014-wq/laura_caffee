package com.lauracoffee.item;

import com.lauracoffee.LauraCoffeeMod;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ModItems {
    public static final Item LAURA_COFFEE_BOX = register("laura_coffee_box",
            new LauraBoxItem(new Item.Settings().maxCount(16)));

    public static final Item LAURA_COFFEE_PACKET = register("laura_coffee_packet",
            new LauraPacketItem(new Item.Settings().maxCount(64)));

    public static final Item GLASS_CUP = register("glass_cup",
            new Item(new Item.Settings().maxCount(16)));

    public static final Item LAURA_COFFEE_CUP = register("laura_coffee_cup",
            new LauraCoffeeCupItem(new Item.Settings().maxCount(16).food(
                    new FoodComponent.Builder()
                            .hunger(4)
                            .saturationModifier(0.6f)
                            .alwaysEdible()
                            .statusEffect(new StatusEffectInstance(StatusEffects.SPEED, 600, 1), 1.0f)
                            .statusEffect(new StatusEffectInstance(StatusEffects.HASTE, 600, 1), 1.0f)
                            .statusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 200, 0), 1.0f)
                            .build()
            )));

    public static final ItemGroup COFFEE_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            new Identifier(LauraCoffeeMod.MOD_ID, "main"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(LAURA_COFFEE_BOX))
                    .displayName(Text.translatable("itemGroup.lauracoffee.main"))
                    .entries((ctx, entries) -> {
                        entries.add(LAURA_COFFEE_BOX);
                        entries.add(LAURA_COFFEE_PACKET);
                        entries.add(GLASS_CUP);
                        entries.add(LAURA_COFFEE_CUP);
                    })
                    .build()
    );

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(LauraCoffeeMod.MOD_ID, name), item);
    }

    public static void register() {
    }
}
