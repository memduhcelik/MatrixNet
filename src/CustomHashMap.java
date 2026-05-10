import java.util.LinkedList;

class Entry {
    String key;
    Host value;

    public Entry(String key, Host value) {
        this.key = key;
        this.value = value;
    }
}

public class CustomHashMap {
    private LinkedList<Entry>[] table;
    private int capacity = 4096;
    public int size = 0;

    @SuppressWarnings("unchecked")
    public CustomHashMap() {
        table = new LinkedList[capacity];
        for (int i = 0; i < capacity; i++) {
            table[i] = new LinkedList<>();
        }
    }

    private int hash(String key) {
        return Math.abs(key.hashCode() % capacity);
    }

    public void put(String key, Host host) {
        int index = hash(key);
        LinkedList<Entry> bucket = table[index];

        for (Entry entry : bucket) {
            if (entry.key.equals(key)) {
                entry.value = host;
                return;
            }
        }

        bucket.add(new Entry(key, host));
        size++;
    }

    public Host get(String key) {
        int index = hash(key);
        LinkedList<Entry> bucket = table[index];

        for (Entry entry : bucket) {
            if (entry.key.equals(key)) {
                return entry.value;
            }
        }
        return null;
    }

    public boolean containsKey(String key) {
        return get(key) != null;
    }

    public LinkedList<Host> values() {
        LinkedList<Host> allHosts = new LinkedList<>();
        for (LinkedList<Entry> bucket : table) {
            for (Entry entry : bucket) {
                allHosts.add(entry.value);
            }
        }
        return allHosts;
    }
}