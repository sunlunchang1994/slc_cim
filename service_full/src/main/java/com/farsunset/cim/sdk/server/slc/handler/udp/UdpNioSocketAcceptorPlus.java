/*
 * Copyright 2013-2019 Xia Jun(3979434@qq.com).
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 ***************************************************************************************
 *                                                                                     *
 *                        Website : http://www.farsunset.com                           *
 *                                                                                     *
 ***************************************************************************************
 */
package com.farsunset.cim.sdk.server.slc.handler.udp;

import com.farsunset.cim.acceptor.config.SocketConfig;
import com.farsunset.cim.coder.protobuf.AppMessageDecoder;
import com.farsunset.cim.coder.protobuf.AppMessageEncoder;
import com.farsunset.cim.sdk.server.slc.handler.SlcAcceptorBuilder;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.timeout.IdleStateHandler;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@Sharable
public class UdpNioSocketAcceptorPlus extends UdpNioSocketAcceptor {

    protected final boolean loadDeHandler;
    protected final boolean loadIdle;
    protected final boolean usePlatformOptimization;
    protected final Map<String, ChannelHandler> appChannelHandlerMapByDeBefore;
    protected final Map<String, ChannelHandler> appChannelHandlerMapByDeAfter;


    public UdpNioSocketAcceptorPlus(SlcBuilder builder) {
        super(builder.config);
        this.loadDeHandler = builder.isLoadDeHandler();
        this.loadIdle = builder.loadIdle;
        this.usePlatformOptimization = builder.isUsePlatformOptimization();
        this.appChannelHandlerMapByDeBefore = builder.getAppChannelHandlerMapByDeBefore();
        this.appChannelHandlerMapByDeAfter = builder.getAppChannelHandlerMapByDeAfter();
    }

    @Override
    public void bind() {
        if (!socketConfig.isEnable()) {
            return;
        }

        Bootstrap bootstrap = createBootstrap();
        bootstrap.handler(new ChannelInitializer<SocketChannel>() {
            @Override
            public void initChannel(SocketChannel ch) {
                ch.pipeline().addLast(blacklistHandler);
                for (Map.Entry<String, ChannelHandler> entry : appChannelHandlerMapByDeBefore.entrySet()) {
                    ch.pipeline().addLast(entry.getKey(), entry.getValue());
                }
                if (loadDeHandler) {
                    ch.pipeline().addLast(new AppMessageDecoder());
                    ch.pipeline().addLast(new AppMessageEncoder());
                }
                for (Map.Entry<String, ChannelHandler> entry : appChannelHandlerMapByDeAfter.entrySet()) {
                    ch.pipeline().addLast(entry.getKey(), entry.getValue());
                }

                ch.pipeline().addLast(socketConfig.getLoggingHandler() == null ? defaultLoggingHandler : socketConfig.getLoggingHandler());
                if (loadIdle) {
                    ch.pipeline().addLast(new IdleStateHandler(socketConfig.getReadIdle().getSeconds(), socketConfig.getWriteIdle().getSeconds(), 0, TimeUnit.SECONDS));
                }
                ch.pipeline().addLast(UdpNioSocketAcceptorPlus.this);
            }
        });
        ChannelFuture channelFuture = bootstrap.bind(socketConfig.getPort()).syncUninterruptibly();
        channelFuture.channel().newSucceededFuture().addListener(future -> {
            String logBanner = "\n\n" +
                    "* * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * *\n" +
                    "*                                                                                   *\n" +
                    "*                                                                                   *\n" +
                    "*                  App Udp Socket Server started on port {}.                      *\n" +
                    "*                                                                                   *\n" +
                    "*                                                                                   *\n" +
                    "* * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * *\n";
            logger.info(logBanner, socketConfig.getPort());
        });
        channelFuture.channel().closeFuture().addListener(future -> this.destroy());
    }

    @Override
    protected boolean isLinuxSystem() {
        return usePlatformOptimization && super.isLinuxSystem();
    }

    public static class SlcBuilder extends SlcAcceptorBuilder<UdpNioSocketAcceptorPlus> {
        private SocketConfig config;
        private boolean loadIdle;


        public UdpNioSocketAcceptorPlus.SlcBuilder setConfig(SocketConfig config) {
            this.config = config;
            return this;
        }

        public void setLoadIdle(boolean loadIdle) {
            this.loadIdle = loadIdle;
        }

        @Override
        public UdpNioSocketAcceptorPlus build() {
            return new UdpNioSocketAcceptorPlus(this);
        }

    }
}