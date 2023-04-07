package android.os;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * @author slc
 * @date 2022/03/30 下午 4:26
 */
public class LocaleList {
    private static LocaleList localeList = new LocaleList();
    private static List<Locale> defaultList = new ArrayList<>();

    static {
        defaultList.add(Locale.getDefault());
    }

    public static LocaleList getDefault() {
        return localeList;
    }

    public Locale get(int index) {
        return defaultList.get(index);
    }
}
