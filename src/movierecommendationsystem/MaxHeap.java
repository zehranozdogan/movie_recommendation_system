package movierecommendationsystem;

// Kendi max-heap'imiz. Dizi yerine bagli dugumler kullaniyoruz (proje sarti: array yok).
// Root her zaman en buyuk elemani tutar.
public class MaxHeap<T extends Comparable<T>> {

    private static class HeapNode<T> {
        T value;
        HeapNode<T> left;
        HeapNode<T> right;
        HeapNode<T> parent;

        HeapNode(T value, HeapNode<T> parent) {
            this.value = value;
            this.parent = parent;
            this.left = null;
            this.right = null;
        }
    }

    private HeapNode<T> root;
    private int size;

    public MaxHeap() {
        root = null;
        size = 0;
    }

    // Linked dugum yapisi kapasite gerektirmez; bu constructor imza uyumlulugu icin korundu.
    public MaxHeap(int initialCapacity) {
        this();
    }

    public void insert(T value) {
        size++;
        if (root == null) {
            root = new HeapNode<>(value, null);
            return;
        }
        HeapNode<T> parent = findNode(size / 2);
        HeapNode<T> newNode = new HeapNode<>(value, parent);
        if (parent.left == null) {
            parent.left = newNode;
        } else {
            parent.right = newNode;
        }
        bubbleUp(newNode);
    }

    public T extractMax() {
        if (isEmpty()) {
            return null;
        }
        T maxValue = root.value;
        if (size == 1) {
            root = null;
            size--;
            return maxValue;
        }
        HeapNode<T> lastNode = findNode(size);
        root.value = lastNode.value;
        if (lastNode.parent.right == lastNode) {
            lastNode.parent.right = null;
        } else {
            lastNode.parent.left = null;
        }
        size--;
        heapifyDown(root);
        return maxValue;
    }

    public T peek() {
        return (root == null) ? null : root.value;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    // i. dugumu bul: i'nin bitleri kokten yolu verir (0 = sol, 1 = sag)
    private HeapNode<T> findNode(int i) {
        if (i == 1) {
            return root;
        }
        int bits = 0;
        int temp = i;
        while (temp > 0) {
            bits++;
            temp >>= 1;
        }
        HeapNode<T> current = root;
        for (int b = bits - 2; b >= 0; b--) {
            int bit = (i >> b) & 1;
            if (bit == 0) {
                current = current.left;
            } else {
                current = current.right;
            }
            if (current == null) {
                break;
            }
        }
        return current;
    }

    private void bubbleUp(HeapNode<T> node) {
        while (node.parent != null
                && node.value.compareTo(node.parent.value) > 0) {
            T tmp = node.value;
            node.value = node.parent.value;
            node.parent.value = tmp;
            node = node.parent;
        }
    }

    private void heapifyDown(HeapNode<T> node) {
        while (true) {
            HeapNode<T> largest = node;
            if (node.left != null
                    && node.left.value.compareTo(largest.value) > 0) {
                largest = node.left;
            }
            if (node.right != null
                    && node.right.value.compareTo(largest.value) > 0) {
                largest = node.right;
            }
            if (largest == node) {
                break;
            }
            T tmp = node.value;
            node.value = largest.value;
            largest.value = tmp;
            node = largest;
        }
    }
}