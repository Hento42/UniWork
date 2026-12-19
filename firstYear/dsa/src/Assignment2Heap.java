class MinHeap {
    private queue[] heap;
    private int pointer;

    public MinHeap(int mLen) {
        heap = new queue[mLen];
        pointer = 0;
    }

    public boolean isEmpty() {return (pointer == 0);}

    private int parent(int i) {return (i - 1) / 2;}

    private int leftChild(int i) {return 2 * i + 1;}

    private int rightChild(int i) {return 2 * i + 2;}

    private void swap(int i, int j) {
        queue temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    public void insert(queue value) {
        heap[pointer] = value;
        int cInd = pointer;
        pointer++;

        while (cInd > 0 && heap[cInd].peek() < heap[(parent(cInd))].peek()) {
            swap(cInd, parent(cInd));
            cInd = parent(cInd);
        }
    }

    public int getMin() {

        int min = heap[0].dequeue();
        boolean empty = heap[0].isEmpty();

        if (pointer != 0) {
            if (empty) {
                queue lastElement = heap[pointer - 1];
                heap[0] = lastElement;
                pointer --;
                heap[pointer] = null;
            }

            int cInd = 0;
            boolean swapMade = true;
            while (swapMade) {
                swapMade = false;
                int left = leftChild(cInd);
                int right = rightChild(cInd);
                int smallest = cInd;

                if (left < (pointer) && heap[left].peek() < heap[smallest].peek()) {
                    smallest = left;
                }
                if (right < (pointer) && heap[right].peek() < heap[smallest].peek()) {
                    smallest = right;
                }

                if (smallest != cInd) {
                    swap(cInd, smallest);
                    cInd = smallest;
                    swapMade = true;
                }
            }
        }
        return min;
    }
}

class queue {
    private int[] data;
    private int front;
    private int size;

    public queue(int[] values){
        this.data = values;
        front = 0;
        size = this.data.length;
    }

    public int dequeue() {
        int item = data[front];
        front ++;
        size --;
        return item;
    }

    public int peek() {return data[front];}

    public boolean isEmpty() {return size == 0;}
}

public class Assignment2Heap {
    public static int[] sortMatrix(int[][] matrix) {

        int count = 0;
        int len = 0;
        for (int i = 0; i < matrix.length; i++) {
            len += matrix[i].length;
        }

        if (len > 0) {
            MinHeap minHeap = new MinHeap(len);
            for (int i = 0; i < matrix.length; i++) {
                minHeap.insert(new queue(matrix[i]));
            }

            int[] sorted = new int[len];
            while (!minHeap.isEmpty()) {
                sorted[count] = minHeap.getMin();
                count++;
            }
            return sorted;
        }
        else {
            return new int[0];
        }
    }
}
