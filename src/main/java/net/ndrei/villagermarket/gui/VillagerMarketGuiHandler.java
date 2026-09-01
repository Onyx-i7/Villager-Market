package net.ndrei.villagermarket.gui;

import net.ndrei.villagermarket.Constants;
import net.ndrei.villagermarket.VillagerMarketMod;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

import javax.annotation.Nullable;

public class VillagerMarketGuiHandler implements IGuiHandler {

    @Nullable
    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world,
                                       int x, int y, int z) {
        if (id != Constants.GUI_ID) {
            return null;
        }

        BlockPos pos = new BlockPos(x, y, z);
        IBlockState state = world.getBlockState(pos);

        if (state.getBlock() == VillagerMarketMod.villagerMarket) {
            return new VillagerMarketContainer(world, pos, player);
        }

        if (VillagerMarketMod.logger != null) {
            VillagerMarketMod.logger.warn("Server GUI requested at {} but block is '{}', " +
                    "expected villager_market.", pos, state.getBlock().getRegistryName());
        }
        return null;
    }

    @Nullable
    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world,
                                       int x, int y, int z) {
        if (id != Constants.GUI_ID) {
            return null;
        }

        BlockPos pos = new BlockPos(x, y, z);
        IBlockState state = world.getBlockState(pos);

        if (state.getBlock() == VillagerMarketMod.villagerMarket) {
            return new VillagerMarketScreen(new VillagerMarketContainer(player));
        }

        return null;
    }
}