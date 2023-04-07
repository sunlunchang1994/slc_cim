package android.util;

/**
 * @author slc
 * @date 2022/03/30 下午 3:29
 */
public class Log {
    public static int i(String tag, String msg) {
        System.out.println(tag + ": " + msg);
        return 0;
    }

    public static int e(String tag, String msg) {
        System.out.println(tag + ": " + msg);
        return 0;
    }
    public static int e(String tag, String msg,Throwable e) {
        System.out.println(tag + ": " + msg);
        return 0;
    }

    public static int w(String tag, String msg) {
        System.out.println(tag + ": " + msg);
        return 0;
    }

    public static int d(String tag, String msg) {
        System.out.println(tag + ": " + msg);
        return 0;
    }
}
