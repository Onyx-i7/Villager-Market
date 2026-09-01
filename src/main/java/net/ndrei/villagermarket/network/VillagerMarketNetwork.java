package net.ndrei.villagermarket.network;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.ndrei.villagermarket.Constants;
import net.ndrei.villagermarket.VillagerMarketMod;
import net.ndrei.villagermarket.gui.VillagerMarketContainer;
import net.ndrei.villagermarket.gui.VillagerMarketScreen;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class VillagerMarketNetwork {

    public static class ServerHandler implements IMessageHandler<VillagerMarketPacketServer, IMessage> {
        @Override
        public IMessage onMessage(VillagerMarketPacketServer message, MessageContext ctx) {
            if (message == null || message.getCompound() == null) {
                return null;
            }

            MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
            if (server == null) {
                return null;
            }

            server.addScheduledTask(() -> {
                if (ctx.getServerHandler().player.openContainer instanceof VillagerMarketContainer) {
                    VillagerMarketContainer container =
                            (VillagerMarketContainer) ctx.getServerHandler().player.openContainer;

                    if (message.getCompound().hasKey(Constants.NBT_KEY_LOAD, net.minecraftforge.common.util.Constants.NBT.TAG_INT)) {
                        VillagerMarketMod.sendMessageToClient(
                                new VillagerMarketPacketClient(container.getNBTForMessage()),
                                ctx.getServerHandler().player);
                    } else {
                        container.processMessageFromClient(message.getCompound());
                    }
                }
            });

            return null;
        }
    }

    public static class ClientHandler implements IMessageHandler<VillagerMarketPacketClient, IMessage> {
        @Override
        public IMessage onMessage(VillagerMarketPacketClient message, MessageContext ctx) {
            if (message == null || message.getCompound() == null) {
                return null;
            }

            Minecraft mc = Minecraft.getMinecraft();
            mc.addScheduledTask(() -> {
                if (mc.currentScreen instanceof VillagerMarketScreen) {
                    ((VillagerMarketScreen) mc.currentScreen)
                            .readServerCompound(message.getCompound());
                }
            });

            return null;
        }
    }
}