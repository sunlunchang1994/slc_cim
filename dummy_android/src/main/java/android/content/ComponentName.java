package android.content;

import io.reactivex.annotations.NonNull;

/**
 * @author slc
 * @date 2022/03/30 下午 8:33
 */
public class ComponentName {
    private final String mPackage;
    private final String mClass;

    public ComponentName(String mPackage, String mClass) {
        this.mPackage = mPackage;
        this.mClass = mClass;
    }

    public @NonNull
    String getPackageName() {
        return mPackage;
    }

    public @NonNull
    String getClassName() {
        return mClass;
    }

}
