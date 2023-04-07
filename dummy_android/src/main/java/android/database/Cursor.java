package android.database;

/**
 * @author slc
 * @date 2022/03/30 下午 3:49
 */
public interface Cursor {

    public void setKey(String key);

    public void setValue(String value);

    public boolean moveToFirst();

    public String getString(int index);

    public void close();
}
