import java.util.ArrayList;
import java.util.LinkedList;

public class CustomPriorityQueue {
    private ArrayList<RouteState> heap = new ArrayList<>();

    public boolean isEmpty() { return heap.isEmpty(); }
    public int size() { return heap.size(); }


    private int comparePaths(LinkedList<String> pathA, LinkedList<String> pathB) {
        int length = pathA.size();
        for (int i = 0; i < length; i++) {
            int comparison = pathA.get(i).compareTo(pathB.get(i));
            if (comparison != 0) {
                return comparison;
            }
        }
        return 0;
    }

    private int compareStates(RouteState a, RouteState b) {
        if (a.totalLatency != b.totalLatency)
            return Long.compare(a.totalLatency, b.totalLatency);

        if (a.segmentCount != b.segmentCount)
            return Integer.compare(a.segmentCount, b.segmentCount);

        LinkedList<String> pa = reconstructPath(a);
        LinkedList<String> pb = reconstructPath(b);

        int min = Math.min(pa.size(), pb.size());
        for (int i = 0; i < min; i++) {
            int cmp = pa.get(i).compareTo(pb.get(i));
            if (cmp != 0) return cmp;
        }
        return Integer.compare(pa.size(), pb.size());
    }

    private LinkedList<String> reconstructPath(RouteState state) {
        LinkedList<String> path = new LinkedList<>();
        RouteState cur = state;
        while (cur != null) {
            path.addFirst(cur.host.hostId);
            cur = cur.parent;
        }
        return path;
    }


    public void add(RouteState state) {
        heap.add(state);
        siftUp(heap.size() - 1);
    }

    public RouteState poll() {
        if (isEmpty()) return null;

        RouteState min = heap.get(0);

        RouteState last = heap.remove(heap.size() - 1);
        if (!isEmpty()) {
            heap.set(0, last);
            siftDown(0);
        }

        return min;
    }

    private void siftUp(int index) {
        while (index > 0) {
            int parentIndex = (index - 1) / 2;
            RouteState current = heap.get(index);
            RouteState parent = heap.get(parentIndex);

            if (compareStates(current, parent) < 0) {
                swap(index, parentIndex);
                index = parentIndex;
            } else {
                break;
            }
        }
    }

    private void siftDown(int index) {
        int size = heap.size();
        while (index < size) {
            int leftChildIndex = 2 * index + 1;
            int rightChildIndex = 2 * index + 2;
            int smallest = index;

            if (leftChildIndex < size && compareStates(heap.get(leftChildIndex), heap.get(smallest)) < 0) {
                smallest = leftChildIndex;
            }

            if (rightChildIndex < size && compareStates(heap.get(rightChildIndex), heap.get(smallest)) < 0) {
                smallest = rightChildIndex;
            }

            if (smallest != index) {
                swap(index, smallest);
                index = smallest;
            } else {
                break;
            }
        }
    }

    private void swap(int i, int j) {
        RouteState temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }
}