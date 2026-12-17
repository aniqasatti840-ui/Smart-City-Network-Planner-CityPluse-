/** Module 1: our own hash table (separate chaining). Key = location name, value = graph index. */
public class LocationTable {
    private static class Entry {
        String name; int index; Entry next;
        Entry(String name, int index) { this.name = name; this.index = index; }
    }

    private final Entry[] buckets;
    private int size = 0;

    public LocationTable(int capacity) { buckets = new Entry[capacity]; }

    /** Own string hash: polynomial rolling hash (base 31), case-insensitive. */
    public int hash(String key) {
        long h = 0;
        for (char c : key.toLowerCase().toCharArray()) {
            h = (h * 31 + c) % buckets.length;
        }
        return (int) h;
    }

    public boolean put(String name, int index) {
        if (get(name) != -1) return false;           // already exists
        int b = hash(name);
        Entry e = new Entry(name, index);
        e.next = buckets[b];                         // insert at head of chain
        buckets[b] = e;
        size++;
        return true;
    }

    public int get(String name) {
        for (Entry e = buckets[hash(name)]; e != null; e = e.next)
            if (e.name.equalsIgnoreCase(name)) return e.index;
        return -1;
    }

    public boolean remove(String name) {
        int b = hash(name);
        Entry prev = null;
        for (Entry e = buckets[b]; e != null; prev = e, e = e.next) {
            if (e.name.equalsIgnoreCase(name)) {
                if (prev == null) buckets[b] = e.next; else prev.next = e.next;
                size--;
                return true;
            }
        }
        return false;
    }

    public int collisions() {
        int c = 0;
        for (Entry head : buckets) {
            int len = 0;
            for (Entry e = head; e != null; e = e.next) len++;
            if (len > 1) c += len - 1;
        }
        return c;
    }

    public double loadFactor() { return (double) size / buckets.length; }

    public void display() {
        System.out.println("Hash table (capacity " + buckets.length + ", separate chaining)");
        for (int i = 0; i < buckets.length; i++) {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("Bucket %2d: ", i));
            if (buckets[i] == null) sb.append("(empty)");
            for (Entry e = buckets[i]; e != null; e = e.next) {
                sb.append(e.name).append("[").append(e.index).append("]");
                if (e.next != null) sb.append(" -> ");
            }
            System.out.println(sb);
        }
        System.out.println("Entries: " + size + " | Collisions: " + collisions()
                + " | Load factor: " + String.format("%.2f", loadFactor()));
    }
}
