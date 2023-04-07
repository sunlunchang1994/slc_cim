package com.farsunset.cim.sdk.server.slc.constant;

import io.netty.util.AttributeKey;

public interface SlcChannelAttr {
    AttributeKey<String> WRITE_TYPE = AttributeKey.valueOf("write_type");
}
