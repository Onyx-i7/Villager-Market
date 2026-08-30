package net.ndrei.villagermarket.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

public abstract class VillagerMarketPacket implements IMessage {
    private NBTTagCompound compound;

    public NBTTagCompound getCompound() {
        return this.compound;
    }

    protected void setCompound(NBTTagCompound compound) {
        this.compound = compound;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.compound = ByteBufUtils.readTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeTag(buf,
                (this.compound != null) ? this.compound : new NBTTagCompound());
    }
}