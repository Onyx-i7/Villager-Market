package net.ndrei.villagermarket.block;

import net.ndrei.villagermarket.Constants;
import net.ndrei.villagermarket.VillagerMarketMod;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.registries.IForgeRegistry;

import java.util.Objects;

public class VillagerMarketBlock extends Block {
    public VillagerMarketBlock() {
        super(Material.WOOD, MapColor.BROWN);
        this.setSoundType(SoundType.WOOD);
        this.setHardness(3.0f);
        this.setResistance(5.0f);
        this.setHarvestLevel("axe", 0);
    }

    public void registerBlock(IForgeRegistry<Block> registry) {
        this.setRegistryName(Constants.MOD_ID, "villager_market");
        this.setTranslationKey(Constants.MOD_ID + ".villager_market");
        registry.register(this);
    }

    public void registerItem(IForgeRegistry<Item> registry) {
        registry.register(new ItemBlock(this).setRegistryName(Objects.requireNonNull(this.getRegistryName())));
    }

    @SideOnly(Side.CLIENT)
    public void registerRenderer() {
        ModelLoader.setCustomModelResourceLocation(
                Item.getItemFromBlock(this),
                0,
                new ModelResourceLocation(Objects.requireNonNull(this.getRegistryName()), "inventory")
        );
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state,
                                     EntityPlayer playerIn, EnumHand hand,
                                     EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!worldIn.isRemote) {
            playerIn.openGui(VillagerMarketMod.instance, Constants.GUI_ID,
                    worldIn, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }
}