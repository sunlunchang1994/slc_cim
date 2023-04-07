package android.util;

import java.util.HashMap;
import java.util.Map;

/**
 * @author slc
 * @date 2022/03/30 下午 3:33
 */
public class ArrayMap<K, V> extends HashMap<K, V> {
    public ArrayMap(int initialCapacity, float loadFactor) {
        super(initialCapacity, loadFactor);
    }

    public ArrayMap(int initialCapacity) {
        super(initialCapacity);
    }

    public ArrayMap() {
    }

    public ArrayMap(Map<? extends K, ? extends V> m) {
        super(m);
    }
}
