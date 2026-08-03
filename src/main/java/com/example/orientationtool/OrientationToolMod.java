package com.example.orientationtool;

import com.example.orientationtool.item.OrientationWrenchItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
// NOTE: in older (Yarn-based) tutorials this event was called ItemGroupEvents.
// Since Minecraft 26.1 moved Fabric API to Mojang's official names, it is now
// CreativeModeTabEvents. If your installed fabric-api version still uses the
// old name, just swap this import/usage back to ItemGroupEvents.
import net.fabricmc.fabric.api.item.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class OrientationToolMod implements ModInitializer {

    public static final String MOD_ID = "orientationtool";

    public static final Item ORIENTATION_WRENCH = new OrientationWrenchItem(
            new Item.Properties()
                    .stacksTo(1)
                    .durability(64)
    );

    @Override
    public void onInitialize() {
        Registry.register(
                BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "orientation_wrench"),
                ORIENTATION_WRENCH
        );

        // Put the wrench in the vanilla "Tools & Utilities" creative tab.
        CreativeModeTabEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(entries -> entries.accept(ORIENTATION_WRENCH));
    }
}
