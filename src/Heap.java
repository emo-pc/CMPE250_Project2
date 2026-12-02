import java.util.ArrayList;
//Generic Heap class
public class Heap<T extends HeapItem<T>> {
    public Object[] heap;
    public int size;
    private boolean isMaxHeap;//true if max heap, false if minheap

    public Heap(boolean isMaxHeap) {
        this.heap = new Object[16];
        this.size = 0;
        this.isMaxHeap = isMaxHeap;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    @SuppressWarnings("unchecked")
    public T getAt(int index) {
        return (T) heap[index];
    }

    //return element at the root
    public T peek() {
        if (size == 0) return null;
        return getAt(1);
    }

    //which one has a priority according to type of heap
    private boolean higherPriority(T a, T b) {
        if (isMaxHeap) {
            return a.compareTo(b) > 0;
        }
        else {
            return a.compareTo(b) < 0;
        }
    }

    //resize to prevent overflow
    private void ensureCapacity() {
        if (size+1>=heap.length) {
            Object[] newHeap=new Object[heap.length*2];
            for (int i=1;i<=size;i++){
                newHeap[i]=heap[i];
            }
            heap=newHeap;
        }
    }

    private void swap(int i, int j) {
        T a = getAt(i);
        T b = getAt(j);
        heap[i] = b;
        heap[j] = a;
        b.heapIndex = i;
        a.heapIndex = j;
    }

    public void percolateUp(int idx) {
        while (idx>1) {
            int parent=idx/2;
            //if el at idx has higher priority than parent -> swap
            if (higherPriority(getAt(idx),getAt(parent))) {
                swap(idx,parent);
                idx=parent;
            }
            else {
                break;
            }
        }
    }

    public void percolateDown(int idx) {
        while (2*idx<=size) {
            int left=2*idx;
            int right=left+1;
            int best=left;
            //if right has higher priority than left then consider right
            if (right<=size&&higherPriority(getAt(right),getAt(left))) {
                best=right;
            }
            //if best(prior child) has higher priority -> swap
            if (higherPriority(getAt(best),getAt(idx))) {
                swap(idx,best);
                idx=best;
            }
            else {
                break;
            }
        }
    }

    public void add(T item) {
        //add to the last idx of array
        ensureCapacity();
        size++;
        heap[size]=item;
        item.heapIndex=size;
        //then percolate up
        percolateUp(size);
    }

    //removes from index
    private T removeAt(int index) {
        T removed=getAt(index);
        T last=getAt(size);
        heap[size]=null;
        size--;
        //put last el in heap to idx of removed
        if (index<=size) {
            heap[index]=last;
            last.heapIndex=index;
            //then check up and down
            percolateUp(index);
            percolateDown(index);
        }
        removed.heapIndex=-1;
        return removed;
    }

    //removes from element
    public void remove(T item) {
        int idx=item.heapIndex;
        if (idx>=1&&idx<=size&&heap[idx]==item) {
            removeAt(idx);
        }
    }

    //delete-Max-Min
    public T poll() {
        if (size == 0) return null;
        return removeAt(1);
    }

    public ArrayList<T> toList() {
        ArrayList<T> list = new ArrayList<>(size);
        for (int i = 1; i <= size; i++) {
            list.add(getAt(i));
        }
        return list;
    }
}
