import java.util.LinkedList;

public class LocationHashTable {
    private static class Entry {
        String key;
        int graphIndex;

        Entry(String key, int graphIndex) {
            this.key = key;
            this.graphIndex = graphIndex;
        }
    }

    private LinkedList<Entry>[] buckets;
    private int size;
    private int collisions;

    @SuppressWarnings("unchecked")
    public LocationHashTable(int capacity) {
        buckets = new LinkedList[Math.max(7, capacity)];
        for (int i = 0; i < buckets.length; i++) {
            buckets[i] = new LinkedList<>();
        }
    }

    // Custom polynomial rolling hash function for strings
    public int hash(String key) {
        long hash = 5381;
        for (int i = 0; i < key.length(); i++) {
            hash = ((hash << 5) + hash) + key.charAt(i);
            hash &= 0x7fffffffL;
        }
        return (int) (hash % buckets.length);
    }

    public void put(String key, int graphIndex) {
        int idx = hash(key);
        LinkedList<Entry> bucket = buckets[idx];
        for (Entry e : bucket) {
            if (e.key.equals(key)) {
                e.graphIndex = graphIndex;
                return;
            }
        }
        if (!bucket.isEmpty()) {
            collisions++;
        }
        bucket.add(new Entry(key, graphIndex));
        size++;
    }

    public Integer getIndex(String key) {
        int idx = hash(key);
        for (Entry e : buckets[idx]) {
            if (e.key.equals(key)) {
                return e.graphIndex;
            }
        }
        return null;
    }

    public void remove(String key) {
        int idx = hash(key);
        buckets[idx].removeIf(e -> {
            if (e.key.equals(key)) {
                size--;
                return true;
            }
            return false;
        });
    }

    public void rebuild(java.util.List<Location> locations) {
        int targetCap = Math.max(11, locations.size() * 2 + 1);
        @SuppressWarnings("unchecked")
        LinkedList<Entry>[] next = new LinkedList[targetCap];
        for (int i = 0; i < targetCap; i++) {
            next[i] = new LinkedList<>();
        }
        buckets = next;
        size = 0;
        collisions = 0;
        for (int i = 0; i < locations.size(); i++) {
            put(locations.get(i).getName(), i);
        }
    }

    public double loadFactor() {
        return (double) size / buckets.length;
    }

    public void display() {
        System.out.println("\n--- Location Hash Table (Separate Chaining) ---");
        for (int i = 0; i < buckets.length; i++) {
            System.out.print("Bucket [" + i + "]: ");
            if (buckets[i].isEmpty()) {
                System.out.println("EMPTY");
            } else {
                for (Entry e : buckets[i]) {
                    System.out.print("[" + e.key + " -> idx " + e.graphIndex + "] ");
                }
                System.out.println();
            }
        }
        System.out.printf("Entries: %d | Buckets: %d | Collisions: %d | Load Factor: %.2f%n",
                size, buckets.length, collisions, loadFactor());
    }
}