package net.ndrei.villagermarket.handler;

import net.ndrei.villagermarket.VillagerMarketMod;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class VillagerMarketEvents {

    @SubscribeEvent
    public void registerBlocks(RegistryEvent.Register<Block> ev) {
        VillagerMarketMod.villagerMarket.registerBlock(ev.getRegistry());
        VillagerMarketMod.villagerMarket.setCreativeTab(VillagerMarketMod.creativeTab);
    }

    @SubscribeEvent
    public void registerItems(RegistryEvent.Register<Item> ev) {
        VillagerMarketMod.villagerMarket.registerItem(ev.getRegistry());
    }

    @SubscribeEvent
    public void registerModels(ModelRegistryEvent ev) {
        VillagerMarketMod.villagerMarket.registerRenderer();
    }
}