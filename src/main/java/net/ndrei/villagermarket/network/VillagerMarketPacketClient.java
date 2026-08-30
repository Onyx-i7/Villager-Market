package net.ndrei.villagermarket.network;

import net.minecraft.nbt.NBTTagCompound;

public class VillagerMarketPacketClient extends VillagerMarketPacket {

    @SuppressWarnings("unused")
    public VillagerMarketPacketClient() { }

    public VillagerMarketPacketClient(NBTTagCompound compound) {
        this.setCompound(compound);
    }
}