import java.util.LinkedList;

class IndexMapEntry {
    String key;
    int index;

    IndexMapEntry(String key, int index) {
        this.key = key;
        this.index = index;
    }
}

public class IndexMap {

    @SuppressWarnings("unchecked")
    private LinkedList<IndexMapEntry>[] table = new LinkedList[4096];

    public IndexMap() {
        for (int i = 0; i < 4096; i++) {
            table[i] = new LinkedList<>();
        }
    }

    private int hash(String k) {
        return Math.abs(k.hashCode() % 4096);
    }

    public void put(String key, int idx) {
        int h = hash(key);
        LinkedList<IndexMapEntry> bucket = table[h];

        for (IndexMapEntry e : bucket) {
            if (e.key.equals(key)) {
                e.index = idx;
                return;
            }
        }
        bucket.add(new IndexMapEntry(key, idx));
    }

    public int get(String key) {
        int h = hash(key);
        LinkedList<IndexMapEntry> bucket = table[h];

        for (IndexMapEntry e : bucket) {
            if (e.key.equals(key)) return e.index;
        }
        return -1;
    }
}
