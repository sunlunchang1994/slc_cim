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
package com.farsunset.cim.sdk.server.slc.handler;

import com.farsunset.cim.sdk.server.coder.AppMessageDecoder;
import com.farsunset.cim.sdk.server.coder.AppMessageEncoder;
import com.farsunset.cim.sdk.server.coder.WebMessageDecoder;
import com.farsunset.cim.sdk.server.coder.WebMessageEncoder;
import com.farsunset.cim.sdk.server.constant.CIMConstant;
import com.farsunset.cim.sdk.server.constant.ChannelAttr;
import com.farsunset.cim.sdk.server.handler.CIMRequestHandler;
import com.farsunset.cim.sdk.server.handler.LoggingHandler;
import com.farsunset.cim.sdk.server.model.Ping;
import com.farsunset.cim.sdk.server.model.SentBody;
import com.farsunset.cim.sdk.server.slc.utils.ChannelWriteTransform;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.stream.ChunkedWriteHandler;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.handler.timeout.IdleStateHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Sharable
@Deprecated
public class CIMNioSocketAcceptor extends SimpleChannelInboundHandler<SentBody> {
    protected static final Logger LOGGER = LoggerFactory.getLogger(CIMNioSocketAcceptor2.class);
    private static final int PONG_TIME_OUT_COUNT = 3;
    private final ThreadFactory bossThreadFactory;
    private final ThreadFactory workerThreadFactory;

    private EventLoopGroup appBossGroup;
    private EventLoopGroup appWorkerGroup;

    private EventLoopGroup webBossGroup;
    private EventLoopGroup webWorkerGroup;

    private final Integer appPort;
    private final Integer webPort;
    private final CIMRequestHandler outerRequestHandler;

    private final ChannelHandler loggingHandler = new LoggingHandler();

    private final boolean loadDeApp;
    private final boolean loadDeWeb;
    private final Map<String, ChannelHandler> appChannelHandlerMapByDeBefore;
    private final Map<String, ChannelHandler> appChannelHandlerMapByDeAfter;
    private final Map<String, ChannelHandler> webChannelHandlerMapByDeBefore;
    private final Map<String, ChannelHandler> webChannelHandlerMapByDeAfter;
    /**
     * 读空闲时间(秒)
     */
    private final int writeIdle = 45;
    //public final Duration writeIdle = Duration.ofSeconds(45);

    /**
     * 写接空闲时间(秒)
     */
    //public final Duration readIdle = Duration.ofSeconds(60);
    private final int readIdle = 60;

    public CIMNioSocketAcceptor(Builder builder) {
        this.webPort = builder.webPort;
        this.appPort = builder.appPort;
        this.outerRequestHandler = builder.outerRequestHandler;
        this.loadDeApp = builder.loadDeApp;
        this.loadDeWeb = builder.loadDeWeb;
        this.appChannelHandlerMapByDeBefore = builder.appChannelHandlerMapByDeBefore;
        this.appChannelHandlerMapByDeAfter = builder.appChannelHandlerMapByDeAfter;
        this.webChannelHandlerMapByDeBefore = builder.webChannelHandlerMapByDeBefore;
        this.webChannelHandlerMapByDeAfter = builder.webChannelHandlerMapByDeAfter;

        bossThreadFactory = r -> {
            Thread thread = new Thread(r);
            thread.setName("nio-boss-");
            return thread;
        };
        workerThreadFactory = r -> {
            Thread thread = new Thread(r);
            thread.setName("nio-worker-");
            return thread;
        };

    }

    private void createWebEventGroup() {
        webBossGroup = new NioEventLoopGroup(bossThreadFactory);
        webWorkerGroup = new NioEventLoopGroup(workerThreadFactory);
    }

    private void createAppEventGroup() {
        appBossGroup = new NioEventLoopGroup(bossThreadFactory);
        appWorkerGroup = new NioEventLoopGroup(workerThreadFactory);
    }

    public void bind() {

        if (appPort != null) {
            bindAppPort();
        }

        if (webPort != null) {
            bindWebPort();
        }
    }

    public void destroy(EventLoopGroup bossGroup, EventLoopGroup workerGroup) {
        if (bossGroup != null && !bossGroup.isShuttingDown() && !bossGroup.isShutdown()) {
            try {
                bossGroup.shutdownGracefully();
            } catch (Exception ignore) {
            }
        }

        if (workerGroup != null && !workerGroup.isShuttingDown() && !workerGroup.isShutdown()) {
            try {
                workerGroup.shutdownGracefully();
            } catch (Exception ignore) {
            }
        }
    }

    public void destroy() {
        this.destroy(appBossGroup, appWorkerGroup);
        this.destroy(webBossGroup, webWorkerGroup);
    }

    private void bindAppPort() {
        createAppEventGroup();
        ServerBootstrap bootstrap = createServerBootstrap(appBossGroup, appWorkerGroup);
        bootstrap.childHandler(new ChannelInitializer<SocketChannel>() {
            @Override
            public void initChannel(SocketChannel ch) {
                if (appChannelHandlerMapByDeBefore != null) {
                    for (Map.Entry<String, ChannelHandler> entry : appChannelHandlerMapByDeBefore.entrySet()) {
                        ch.pipeline().addLast(entry.getKey(), entry.getValue());
                    }
                }
                if (loadDeApp) {
                    ch.pipeline().addLast(new AppMessageDecoder());
                    ch.pipeline().addLast(new AppMessageEncoder());
                }
                if (appChannelHandlerMapByDeAfter != null) {
                    for (Map.Entry<String, ChannelHandler> entry : appChannelHandlerMapByDeAfter.entrySet()) {
                        ch.pipeline().addLast(entry.getKey(), entry.getValue());
                    }
                }
                ch.pipeline().addLast(loggingHandler);
                ch.pipeline().addLast(new IdleStateHandler(readIdle, writeIdle, 0, TimeUnit.SECONDS));
                //ch.pipeline().addLast(new IdleStateHandler(readIdle.getSeconds(), writeIdle.getSeconds(), 0, TimeUnit.SECONDS));
                ch.pipeline().addLast(CIMNioSocketAcceptor.this);
            }
        });

        ChannelFuture channelFuture = bootstrap.bind(appPort).syncUninterruptibly();
        channelFuture.channel().newSucceededFuture().addListener(future -> {
            String logBanner = "\n\n" +
                    "* * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * *\n" +
                    "*                                                                                   *\n" +
                    "*                                                                                   *\n" +
                    "*                   App Socket Server started on port %s.                         *\n" +
                    "*                                                                                   *\n" +
                    "*                                                                                   *\n" +
                    "* * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * *\n";
            LOGGER.info(logBanner, appPort);
        });
        channelFuture.channel().closeFuture().addListener(future -> this.destroy(appBossGroup, appWorkerGroup));
    }

    private void bindWebPort() {
        createWebEventGroup();
        ServerBootstrap bootstrap = createServerBootstrap(webBossGroup, webWorkerGroup);
        bootstrap.childHandler(new ChannelInitializer<SocketChannel>() {

            @Override
            public void initChannel(SocketChannel ch) {
                ch.pipeline().addLast(new HttpServerCodec());
                ch.pipeline().addLast(new ChunkedWriteHandler());
                ch.pipeline().addLast(new HttpObjectAggregator(65536));
                ch.pipeline().addLast(new WebSocketServerProtocolHandler("/", false));
                if (webChannelHandlerMapByDeBefore != null) {
                    for (Map.Entry<String, ChannelHandler> entry : webChannelHandlerMapByDeBefore.entrySet()) {
                        ch.pipeline().addLast(entry.getKey(), entry.getValue());
                    }
                }
                if (loadDeWeb) {
                    ch.pipeline().addLast(new WebMessageDecoder());
                    ch.pipeline().addLast(new WebMessageEncoder());
                }
                if (webChannelHandlerMapByDeAfter != null) {
                    for (Map.Entry<String, ChannelHandler> entry : webChannelHandlerMapByDeAfter.entrySet()) {
                        ch.pipeline().addLast(entry.getKey(), entry.getValue());
                    }
                }
                ch.pipeline().addLast(loggingHandler);
                ch.pipeline().addLast(new IdleStateHandler(readIdle, writeIdle, 0, TimeUnit.SECONDS));
                //ch.pipeline().addLast(new IdleStateHandler(readIdle.getSeconds(), writeIdle.getSeconds(), 0, TimeUnit.SECONDS));
                ch.pipeline().addLast(CIMNioSocketAcceptor.this);
            }

        });

        ChannelFuture channelFuture = bootstrap.bind(webPort).syncUninterruptibly();
        channelFuture.channel().newSucceededFuture().addListener(future -> {
            String logBanner = "\n\n" +
                    "* * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * *\n" +
                    "*                                                                                   *\n" +
                    "*                                                                                   *\n" +
                    "*                   Websocket Server started on port %s.                          *\n" +
                    "*                                                                                   *\n" +
                    "*                                                                                   *\n" +
                    "* * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * *\n";
            LOGGER.info(logBanner, webPort);
        });
        channelFuture.channel().closeFuture().addListener(future -> this.destroy(webBossGroup, webWorkerGroup));
    }

    private ServerBootstrap createServerBootstrap(EventLoopGroup bossGroup, EventLoopGroup workerGroup) {
        ServerBootstrap bootstrap = new ServerBootstrap();
        bootstrap.group(bossGroup, workerGroup);
        bootstrap.childOption(ChannelOption.TCP_NODELAY, true);
        bootstrap.childOption(ChannelOption.SO_KEEPALIVE, true);
        bootstrap.channel(NioServerSocketChannel.class);
        return bootstrap;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, SentBody body) {
        /*
         * 有业务层去处理其他的sentBody
         */
        outerRequestHandler.process(ctx.channel(), body);
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        ctx.channel().attr(ChannelAttr.ID).set(ctx.channel().id().asShortText());
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {

        if (ctx.channel().attr(ChannelAttr.UID) == null) {
            return;
        }

        SentBody body = new SentBody();
        body.setKey(CIMConstant.CLIENT_CONNECT_CLOSED);
        outerRequestHandler.process(ctx.channel(), body);
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) {

        if (!(evt instanceof IdleStateEvent)) {
            return;
        }

        IdleStateEvent idleEvent = (IdleStateEvent) evt;

        String uid = ctx.channel().attr(ChannelAttr.UID).get();

        /*
         * 关闭未认证的连接
         */
        if (idleEvent.state() == IdleState.WRITER_IDLE && uid == null) {
            ctx.close();
            return;
        }

        /*
         * 已经认证的连接发送心跳请求
         */
        if (idleEvent.state() == IdleState.WRITER_IDLE && uid != null) {

            Integer pingCount = ctx.channel().attr(ChannelAttr.PING_COUNT).get();
            ctx.channel().attr(ChannelAttr.PING_COUNT).set(pingCount == null ? 1 : pingCount + 1);

            ctx.channel().writeAndFlush(ChannelWriteTransform.transformWriteObj(ctx.channel(), Ping.getInstance()));

            return;
        }

        /*
         * 如果心跳请求发出30秒内没收到响应，则关闭连接
         */
        Integer pingCount = ctx.channel().attr(ChannelAttr.PING_COUNT).get();
        if (idleEvent.state() == IdleState.READER_IDLE && pingCount != null && pingCount >= PONG_TIME_OUT_COUNT) {
            ctx.close();
            LOGGER.info("{} pong timeout.", ctx.channel());
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        LOGGER.warn("EXCEPTION", cause);
    }


    public static class Builder {

        private Integer appPort;
        private Integer webPort;
        private CIMRequestHandler outerRequestHandler;
        private boolean loadDeApp = true;
        private boolean loadDeWeb = true;
        private final LinkedHashMap<String, ChannelHandler> appChannelHandlerMapByDeBefore = new LinkedHashMap<>();
        private final LinkedHashMap<String, ChannelHandler> appChannelHandlerMapByDeAfter = new LinkedHashMap<>();
        private final LinkedHashMap<String, ChannelHandler> webChannelHandlerMapByDeBefore = new LinkedHashMap<>();
        private final LinkedHashMap<String, ChannelHandler> webChannelHandlerMapByDeAfter = new LinkedHashMap<>();

        public Builder setAppPort(Integer appPort) {
            this.appPort = appPort;
            return this;
        }

        public Builder setWebsocketPort(Integer port) {
            this.webPort = port;
            return this;
        }

        /**
         * 设置应用层的sentBody处理handler
         */
        public Builder setOuterRequestHandler(CIMRequestHandler outerRequestHandler) {
            this.outerRequestHandler = outerRequestHandler;
            return this;
        }

        public Builder setLoadDeApp(boolean loadDeApp) {
            this.loadDeApp = loadDeApp;
            return this;
        }

        public Builder setLoadDeWeb(boolean loadDeWeb) {
            this.loadDeWeb = loadDeWeb;
            return this;
        }

        public Builder setAppChannelHandlerMapByDeBefore(LinkedHashMap<String, ChannelHandler> appChannelHandlerMapByDeBefore) {
            this.appChannelHandlerMapByDeBefore.clear();
            this.appChannelHandlerMapByDeBefore.putAll(appChannelHandlerMapByDeBefore);
            return this;
        }

        public Builder addAppChannelHandlerByDeBefore(String key, ChannelHandler channelHandler) {
            this.appChannelHandlerMapByDeBefore.put(key, channelHandler);
            return this;
        }

        public Builder setAppChannelHandlerMapByDeAfter(LinkedHashMap<String, ChannelHandler> appChannelHandlerMapByDeAfter) {
            this.appChannelHandlerMapByDeAfter.clear();
            this.appChannelHandlerMapByDeAfter.putAll(appChannelHandlerMapByDeAfter);
            return this;
        }

        public Builder addAppChannelHandlerByDeAfter(String key, ChannelHandler channelHandler) {
            this.appChannelHandlerMapByDeAfter.put(key, channelHandler);
            return this;
        }


        public Builder setWebChannelHandlerMapByDeAfter(LinkedHashMap<String, ChannelHandler> webChannelHandlerMapByDeAfter) {
            this.webChannelHandlerMapByDeAfter.clear();
            this.webChannelHandlerMapByDeAfter.putAll(webChannelHandlerMapByDeAfter);
            return this;
        }

        public Builder addWebChannelHandlerByDeAfter(String key, ChannelHandler channelHandler) {
            this.webChannelHandlerMapByDeAfter.put(key, channelHandler);
            return this;
        }

        public Builder setWebChannelHandlerMapByDeBefore(LinkedHashMap<String, ChannelHandler> webChannelHandlerMapByDeBefore) {
            this.webChannelHandlerMapByDeBefore.clear();
            this.webChannelHandlerMapByDeBefore.putAll(webChannelHandlerMapByDeBefore);
            return this;
        }

        public Builder addWebChannelHandlerByDeBefore(String key, ChannelHandler channelHandler) {
            this.webChannelHandlerMapByDeBefore.put(key, channelHandler);
            return this;
        }

        public CIMNioSocketAcceptor build() {
            return new CIMNioSocketAcceptor(this);
        }

    }

}
