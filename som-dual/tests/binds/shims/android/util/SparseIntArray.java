package android.util;

import java.util.ArrayList;
import java.util.TreeMap;

/** The PC's stand-in for Android's SparseIntArray: only what MainActivity.Binds calls, keys in order as Android's are. */
public class SparseIntArray {
    private final TreeMap<Integer, Integer> m = new TreeMap<Integer, Integer>();
    public void put(int k, int v) { m.put(k, v); }
    public int get(int k) { return get(k, 0); }
    public int get(int k, int d) { Integer v = m.get(k); return v == null ? d : v; }
    public void delete(int k) { m.remove(k); }
    public void clear() { m.clear(); }
    public int size() { return m.size(); }
    public int keyAt(int i) { return new ArrayList<Integer>(m.keySet()).get(i); }
    public int valueAt(int i) { return new ArrayList<Integer>(m.values()).get(i); }
    public void removeAt(int i) { m.remove(keyAt(i)); }
}
