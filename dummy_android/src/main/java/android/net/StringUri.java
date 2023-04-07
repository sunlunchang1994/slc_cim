package android.net;

/**
 * @author slc
 * @date 2022/03/30 下午 3:42
 */
public  class StringUri extends Uri{
    private String uriStr;

    public StringUri() {
    }

    public StringUri(String uriStr) {
        this.uriStr = uriStr;
    }

    public String getUriStr() {
        return uriStr;
    }

    public static StringUri parse(String uriStr){
        return new StringUri(uriStr);
    }

}
