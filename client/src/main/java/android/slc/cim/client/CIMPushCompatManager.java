package android.slc.cim.client;

/**
 * @Description:
 * @Author: sunlunchang
 * @CreateDate: 2022/03/30 下午 2:55
 */
public class CIMPushCompatManager {

    public static boolean isBind() {
        return CIMCacheCompatManager.getBind();
    }

    public static void setBind(boolean bind) {
        CIMCacheCompatManager.setBind(bind);
    }
}
