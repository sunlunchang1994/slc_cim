package com.farsunset.cim.sdk.server.slc.constant;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * @author slc
 * @date 30/8/2021 下午 2:57
 */
public interface SlcCIMConstant {
    String SYSTEM_ID = "0";
    String VALUE_PONG = "pong";
    String VALUE_PING = "ping";
    String HANDLER_LOSE_WAY = "lose_way";//消失的类型的处理器标识

    Charset DEF_CHARSET = StandardCharsets.UTF_8;
}
