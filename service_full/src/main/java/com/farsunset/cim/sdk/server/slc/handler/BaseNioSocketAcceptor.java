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

import com.farsunset.cim.acceptor.config.SocketConfig;
import com.farsunset.cim.auth.BlacklistHandler;
import com.farsunset.cim.constant.CIMConstant;
import com.farsunset.cim.constant.ChannelAttr;
import com.farsunset.cim.handler.LoggingHandler;
import com.farsunset.cim.model.Ping;
import com.farsunset.cim.model.SentBody;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

abstract public class BaseNioSocketAcceptor extends SimpleChannelInboundHandler<SentBody> {

    protected final Logger logger = LoggerFactory.getLogger(getClass());

    protected final ChannelHandler defaultLoggingHandler = new LoggingHandler();

    protected final SocketConfig socketConfig;

    protected final BlacklistHandler blacklistHandler;

    protected final boolean usePlatformOptimization;

    protected BaseNioSocketAcceptor(SocketConfig socketConfig, boolean usePlatformOptimization) {

        this.socketConfig = socketConfig;

        this.usePlatformOptimization = usePlatformOptimization;

        this.blacklistHandler = new BlacklistHandler(socketConfig.getBlacklistPredicate());
    }


    /**
     * 执行启动SOCKET服务
     */
    public abstract void bind();


    /**
     * 执行注销SOCKET服务
     */
    public abstract void destroy();

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, SentBody body) {
        /*
         * 由业务层去处理其他的sentBody
         */
        if (socketConfig.getOuterRequestHandler() != null) {
            socketConfig.getOuterRequestHandler().process(ctx.channel(), body);
        }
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

        if (socketConfig.getOuterRequestHandler() == null) {
            return;
        }

        SentBody body = new SentBody();
        body.setKey(CIMConstant.CLIENT_CONNECT_CLOSED);
        socketConfig.getOuterRequestHandler().process(ctx.channel(), body);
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

            ctx.channel().writeAndFlush(Ping.getInstance());

            return;
        }

        /*
         * 如果心跳请求发出（readIdle-writeIdle）秒内没收到响应，则关闭连接
         */
        Integer pingCount = ctx.channel().attr(ChannelAttr.PING_COUNT).get();
        if (idleEvent.state() == IdleState.READER_IDLE && pingCount != null && pingCount >= socketConfig.getMaxPongTimeout()) {
            ctx.close();
            logger.info("{} pong timeout.", ctx.channel());
        }
    }

    protected final boolean isLinuxSystem() {
        if (!usePlatformOptimization) {
            return false;
        }
        String osName = System.getProperty("os.name").toLowerCase();
        return osName.contains("linux");
    }
}
