package com.farsunset.cim.sdk.server.slc.handler;

import com.farsunset.cim.sdk.server.handler.CIMRequestHandler;
import com.farsunset.cim.sdk.server.model.SentBody;
import io.netty.channel.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author slc
 * @date 2020/11/24 18:44
 */
public class LoseWayHandler implements CIMRequestHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoseWayHandler.class);
    private static final String TAG = "LoseWayHandler";

    @Override
    public void process(Channel channel, SentBody sentBody) {
        LOGGER.info(TAG, sentBody);
    }
}
