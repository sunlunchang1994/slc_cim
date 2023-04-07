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
package com.farsunset.cim.sdk.server.slc.coder;

import com.farsunset.cim.sdk.server.constant.ChannelAttr;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import io.netty.util.internal.ObjectUtil;

import com.farsunset.cim.sdk.server.slc.constant.SlcCIMConstant;
import java.nio.charset.Charset;
import java.util.List;

/**
 * 服务端接收消息路由解码，通过消息类型分发到不同的真正解码器
 * 复制自StringMessageDecoder
 */
@ChannelHandler.Sharable
public class AppTextMessageDecoder extends MessageToMessageDecoder<ByteBuf> {
    private final TextMessageDecoderDelegate textMessageDecoderDelegate = new TextMessageDecoderDelegate();

    private final Charset charset;

    /**
     * Creates a new instance with the current system character set.
     */
    public AppTextMessageDecoder() {
        this(SlcCIMConstant.DEF_CHARSET);
    }

    /**
     * Creates a new instance with the specified character set.
     */
    public AppTextMessageDecoder(Charset charset) {
        this.charset = ObjectUtil.checkNotNull(charset, "charset");
    }

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf msg, List<Object> out) {
        ctx.channel().attr(ChannelAttr.PING_COUNT).set(null);
        String text = msg.toString(charset);
        textMessageDecoderDelegate.decoder(ctx, text, out);
    }

}
