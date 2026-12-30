import java.util.NoSuchElementException;

/**
 * A performant max heap where every parent node has up to 2^childExponent children.
 */
public class PowerOfTwoMaxHeap {
    private static final int DEFAULT_CAPACITY = 16;

    private final int childExponent;
    private final int childrenPerParent;
    private int[] heap;
    private int size;

    /**
     * Constructs an empty PowerOfTwoMaxHeap.
     *
     * @param childExponent The exponent determining the branching factor (2^childExponent children per parent).
     *                      Must be between 0 and 30 inclusive to prevent integer overflow.
     */
    public PowerOfTwoMaxHeap(int childExponent) {
        if (childExponent < 0 || childExponent >= 31) {
            throw new IllegalArgumentException("childExponent must be between 0 and 30 inclusive.");
        }
        this.childExponent = childExponent;
        this.childrenPerParent = 1 << childExponent; // 2^childExponent
        this.heap = new int[DEFAULT_CAPACITY];
        this.size = 0;
    }

    /**
     * Inserts a new value into the heap while preserving the max-heap property.
     *
     * @param value The integer value to insert.
     */
    public void insert(int value) {
        ensureCapacity();
        heap[size] = value;
        siftUp(size);
        size++;
    }

    /**
     * Removes and returns the maximum element (root) from the heap.
     *
     * @return The largest integer in the heap.
     * @throws NoSuchElementException if the heap is empty.
     */
    public int popMax() {
        if (size == 0) {
            throw new NoSuchElementException("Heap is empty.");
        }
        int max = heap[0];
        size--;
        if (size > 0) {
            heap[0] = heap[size];
            siftDown(0);
        }
        return max;
    }

    public int peekMax() {
        if (size == 0) {
            throw new NoSuchElementException("Heap is empty.");
        }
        return heap[0];
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    private void siftUp(int index) {
        int value = heap[index];
        while (index > 0) {
            int parentIndex = (index - 1) >>> childExponent; // Fast division by 2^childExponent
            int parentValue = heap[parentIndex];
            if (value <= parentValue) {
                break;
            }
            heap[index] = parentValue;
            index = parentIndex;
        }
        heap[index] = value;
    }

    private void siftDown(int index) {
        int value = heap[index];
        while (true) {
            // Use long to prevent integer overflow when childExponent is large
            long firstChildLong = ((long) index << childExponent) + 1;
            if (firstChildLong >= size) {
                break;
            }

            int firstChild = (int) firstChildLong;
            int lastChild = (int) Math.min(size - 1, firstChildLong + childrenPerParent - 1);

            int maxChildIndex = firstChild;
            int maxChildValue = heap[firstChild];

            for (int child = firstChild + 1; child <= lastChild; child++) {
                if (heap[child] > maxChildValue) {
                    maxChildValue = heap[child];
                    maxChildIndex = child;
                }
            }

            if (value >= maxChildValue) {
                break;
            }

            heap[index] = maxChildValue;
            index = maxChildIndex;
        }
        heap[index] = value;
    }

    private void ensureCapacity() {
        if (size == heap.length) {
            int newCapacity = heap.length << 1;
            int[] newHeap = new int[newCapacity];
            System.arraycopy(heap, 0, newHeap, 0, size);
            heap = newHeap;
        }
    }

    // Quick test runner covering small, standard, and large values of childExponent
    public static void main(String[] args) {
        int[] testExponents = {0, 1, 2, 5, 10, 20};
        for (int exp : testExponents) {
            PowerOfTwoMaxHeap pq = new PowerOfTwoMaxHeap(exp);
            int[] sampleData = {42, 17, 99, 3, 56, 99, -10, 0, 1000, 23};

            for (int val : sampleData) {
                pq.insert(val);
            }

            int prev = Integer.MAX_VALUE;
            while (!pq.isEmpty()) {
                int curr = pq.popMax();
                if (curr > prev) {
                    throw new AssertionError("Heap property violated for exponent " + exp);
                }
                prev = curr;
            }
            System.out.println("Passed test for childExponent = " + exp + " (2^" + exp + " children/parent)");
        }
    }
}