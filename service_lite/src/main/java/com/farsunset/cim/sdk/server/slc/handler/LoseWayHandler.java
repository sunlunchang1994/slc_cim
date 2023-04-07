package com.farsunset.cim.sdk.server.slc.handler;

import android.util.Log;

import com.farsunset.cim.sdk.server.handler.CIMRequestHandler;
import com.farsunset.cim.sdk.server.model.SentBody;

import io.netty.channel.Channel;

/**
 * @author slc
 * @date 2020/11/24 18:44
 */
public class LoseWayHandler implements CIMRequestHandler {

    private static final String TAG = "LoseWayHandler";

    @Override
    public void process(Channel channel, SentBody sentBody) {
        Log.i(TAG,sentBody.toString());
    }
}
