package android.net;

/**
 * @author slc
 * @date 2022/03/29 上午 11:22
 */
public class NetworkInfo {
    private boolean connected;

    public boolean isConnected() {
        return connected;
    }

    public void setConnected(boolean connected) {
        this.connected = connected;
    }
}
