package com.mobrebirthhotkey.network;

import com.mobrebirthhotkey.common.ConfigToggleService;
import com.mobrebirthhotkey.common.ServerTaskQueue;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

public class MessageToggleConfig implements IMessage {
    public static final int CONFIG_REBIRTH_CHANCE = 0;
    public static final int CONFIG_MULTIMOB_CHANCE = 1;

    private int which;

    public MessageToggleConfig() {
    }

    public MessageToggleConfig(int which) {
        this.which = which;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.which = buf.readByte();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(this.which);
    }

    public static class Handler implements IMessageHandler<MessageToggleConfig, IMessage> {
        @Override
        public IMessage onMessage(final MessageToggleConfig message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().field_147369_b;
            if (player == null) {
                return null;
            }
            // In 1.7.10 this callback runs on a Netty thread; hand the work to the server tick thread.
            final int which = message.which;
            ServerTaskQueue.submit(new Runnable() {
                @Override
                public void run() {
                    ConfigToggleService.handleRequest(player, which);
                }
            });
            return null;
        }
    }
}
