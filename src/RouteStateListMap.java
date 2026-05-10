import java.util.LinkedList;
import java.util.ArrayList;

class RSListEntry {
    String key;
    ArrayList<RouteState> list;

    public RSListEntry(String key, ArrayList<RouteState> list) {
        this.key = key;
        this.list = list;
    }
}

public class RouteStateListMap {

    private LinkedList<RSListEntry>[] table;
    private int capacity = 4096;
    public int size = 0;

    @SuppressWarnings("unchecked")
    public RouteStateListMap() {
        table = new LinkedList[capacity];
        for (int i = 0; i < capacity; i++) {
            table[i] = new LinkedList<>();
        }
    }

    private int hash(String key) {
        return Math.abs(key.hashCode() % capacity);
    }

    public void put(String key, ArrayList<RouteState> list) {
        int index = hash(key);
        LinkedList<RSListEntry> bucket = table[index];

        for (RSListEntry e : bucket) {
            if (e.key.equals(key)) {
                e.list = list;
                return;
            }
        }

        bucket.add(new RSListEntry(key, list));
        size++;
    }

    public ArrayList<RouteState> get(String key) {
        int index = hash(key);
        LinkedList<RSListEntry> bucket = table[index];

        for (RSListEntry e : bucket) {
            if (e.key.equals(key)) {
                return e.list;
            }
        }
        return null;
    }

    public ArrayList<RouteState> getOrCreate(String key) {
        ArrayList<RouteState> list = get(key);
        if (list != null) return list;

        list = new ArrayList<>();
        put(key, list);
        return list;
    }

    public boolean containsKey(String key) {
        return get(key) != null;
    }
}
