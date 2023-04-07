package android.text;

/**
 * @author slc
 * @date 2022/03/30 下午 4:19
 */
public class TextUtils {
    public static boolean isEmpty( CharSequence str) {
        return str == null || str.length() == 0;
    }
}
