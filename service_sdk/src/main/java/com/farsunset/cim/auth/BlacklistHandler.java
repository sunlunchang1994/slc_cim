package com.farsunset.cim.auth;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

import java.util.function.Predicate;

/**
 * IP黑名单处理
 */
@ChannelHandler.Sharable
public class BlacklistHandler extends ChannelInboundHandlerAdapter {

    private final Predicate<String> predicate;

    public BlacklistHandler(Predicate<String> blacklistPredicate) {
        this.predicate = blacklistPredicate;
    }

    @Override
    public void channelRegistered(ChannelHandlerContext ctx) throws Exception {
        if (predicate == null || predicate.test(ctx.channel().remoteAddress().toString())) {
            super.channelRegistered(ctx);
            return;
        }
        ctx.close().addListener(ChannelFutureListener.CLOSE);
    }
}
