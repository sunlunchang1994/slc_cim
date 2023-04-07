package android.net;

/**
 * @author slc
 * @date 2022/03/30 下午 3:42
 */
public abstract class Uri {
    private String uriStr;

    public Uri() {
    }

    public Uri(String uriStr) {
        this.uriStr = uriStr;
    }

    public String getUriStr() {
        return uriStr;
    }

    public static Uri parse(String uriStr){
        return new StringUri(uriStr);
    }

}
