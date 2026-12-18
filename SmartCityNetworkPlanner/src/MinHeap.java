import java.util.ArrayList;
import java.util.List;

public class MinHeap {
    public static class EdgeNode implements Comparable<EdgeNode> {
        public final int from;
        public final int to;
        public final double weight;

        public EdgeNode(int from, int to, double weight) {
            this.from = from;
            this.to = to;
            this.weight = weight;
        }

        @Override
        public int compareTo(EdgeNode o) {
            return Double.compare(this.weight, o.weight);
        }
    }

    private final List<EdgeNode> heap = new ArrayList<>();

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public void push(EdgeNode node) {
        heap.add(node);
        siftUp(heap.size() - 1);
    }

    public EdgeNode pop() {
        EdgeNode top = heap.get(0);
        EdgeNode last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            siftDown(0);
        }
        return top;
    }

    private void siftUp(int i) {
        while (i > 0) {
            int p = (i - 1) / 2;
            if (heap.get(i).compareTo(heap.get(p)) < 0) {
                swap(i, p);
                i = p;
            } else {
                break;
            }
        }
    }

    private void siftDown(int i) {
        int n = heap.size();
        while (true) {
            int smallest = i;
            int l = 2 * i + 1;
            int r = 2 * i + 2;
            if (l < n && heap.get(l).compareTo(heap.get(smallest)) < 0) smallest = l;
            if (r < n && heap.get(r).compareTo(heap.get(smallest)) < 0) smallest = r;
            if (smallest != i) {
                swap(i, smallest);
                i = smallest;
            } else {
                break;
            }
        }
    }

    private void swap(int i, int j) {
        EdgeNode tmp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, tmp);
    }
}