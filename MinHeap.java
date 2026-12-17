/** Binary min-heap of (vertex, key, from) items. Used by Prim and Dijkstra. */
public class MinHeap {
    public static class Item {
        int v, from; double key;
        Item(int v, double key, int from) { this.v = v; this.key = key; this.from = from; }
    }

    private Item[] a = new Item[16];
    private int size = 0;

    public boolean isEmpty() { return size == 0; }

    public void insert(int v, double key, int from) {
        if (size == a.length) a = java.util.Arrays.copyOf(a, size * 2);
        a[size] = new Item(v, key, from);
        siftUp(size++);
    }

    public Item extractMin() {
        Item min = a[0];
        a[0] = a[--size];
        a[size] = null;
        if (size > 0) siftDown(0);
        return min;
    }

    private void siftUp(int i) {
        while (i > 0) {
            int p = (i - 1) / 2;
            if (a[p].key <= a[i].key) break;
            swap(p, i); i = p;
        }
    }

    private void siftDown(int i) {
        while (true) {
            int l = 2 * i + 1, r = l + 1, m = i;
            if (l < size && a[l].key < a[m].key) m = l;
            if (r < size && a[r].key < a[m].key) m = r;
            if (m == i) return;
            swap(m, i); i = m;
        }
    }

    private void swap(int i, int j) { Item t = a[i]; a[i] = a[j]; a[j] = t; }
}
