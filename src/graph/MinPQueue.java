package graph;

import java.util.ArrayList;
import java.util.NoSuchElementException;

/**
 * A min priority queue of distinct elements of type `KeyType` associated with (extrinsic) double
 * priorities. Supports updating the priorities of elements currently in the queue, and guarantees
 * O(log N) performance for all modifying operations, where N is the queue size.
 */
public class MinPQueue<KeyType> {

    /**
     * Pairs an element `key` with its associated priority `priority`.
     */


    private record Entry<KeyType>(KeyType key, double priority) { }


    /**
     * ArrayList representing a binary min-heap of element-priority pairs.  Satisfies
     * `heap.get(i).priority() >= heap.get((i-1)/2).priority()` for all `i` in `[1..heap.size())`.
     */

    private final ArrayList<Entry<KeyType>> heap;

    /**
     * Associates each element in the queue with its index in `heap`.  Satisfies
     * `heap.get(index.get(e)).key().equals(e)` if `e` is an element in the queue.
     * Only maps elements that are in the queue (`index.size() == heap.size()`).
     */
    private final PacMap<KeyType, Integer> index;


    /**
     * Create an empty queue.
     */
    public MinPQueue() {
        index = new ProbingPacMap<>();
        heap = new ArrayList<>();
    }

    /**
     * Return whether this queue contains no elements.
     */
    public boolean isEmpty() {
        return heap.isEmpty();
    }

    /**
     * Return the number of elements contained in this queue.
     */
    public int size() {
        return heap.size();
    }

    /**
     * Return an element associated with the smallest priority in this queue.  This is the same
     * element that would be removed by a call to `remove()` (assuming no mutations in between).
     * Throws a `NoSuchElementException` if this queue is empty.
     */
    public KeyType peek() {
        // Propagate exception from `List::getFirst()` if empty.
        return heap.getFirst().key();
    }

    /**
     * Return the minimum priority associated with an element in this queue.  Throws
     * a `NoSuchElementException` if this queue is empty.
     */
    public double minPriority() {
        return heap.getFirst().priority();
    }

    /**
     * Swap the `Entry`s at indices `i` and `j` in `heap`, updating `index` accordingly.  Requires
     * `0 <= i,j < heap.size()`.
     */
    private void swap(int i, int j) {
        if (i == j){
            return;
        }
        Entry<KeyType>  iEntry = heap.get(i);
        Entry<KeyType>  jEntry = heap.get(j);
        heap.set(i, jEntry);
        heap.set(j, iEntry);
        index.put(iEntry.key(), j);
        index.put(jEntry.key(), i);
    }

    /**
     * Restores the min heap invariant by moving the entry at 'index' towards the root
     * Movement determined by if its parent violates the min heap invariant (parent's priority is greater than the priority
     * of the entry. Requires  0 <= index < heap.size()
     */
    private void bubbleUp(int index){
        int parentIndex = (index-1) / 2;
        while(index > 0 && heap.get(parentIndex).priority() > heap.get(index).priority()){
            swap(parentIndex, index);
            index = parentIndex;
            parentIndex = (index-1) / 2;
        }
    }

    /**
     * Restores the min heap invariant by moving the entry at 'index' towards the bottom
     * Movement determined by if its children violate the min heap invariant (the entries priority is greater than the priority
     * of its children. Requires  0 <= index < heap.size()
     */
    private void bubbleDown(int index){
        int leftChildIndex = 2*index+1;
        int rightChildIndex = 2*index+2;
        while((leftChildIndex < heap.size() && heap.get(leftChildIndex).priority() < heap.get(index).priority()) ||
                (rightChildIndex < heap.size() && heap.get(rightChildIndex).priority() < heap.get(index).priority())){

            if(heap.get(leftChildIndex).priority() < heap.get(index).priority()){
                if(rightChildIndex < heap.size() && heap.get(rightChildIndex).priority() >= heap.get(leftChildIndex).priority()) {
                    swap(index, leftChildIndex);
                    index = leftChildIndex;
                }
                else{
                    if(rightChildIndex < heap.size()){
                        swap(index, rightChildIndex);
                        index = rightChildIndex;
                    }
                    else{
                        swap(index, leftChildIndex);
                        index = leftChildIndex;
                    }
                }
            }
            else{
                if(rightChildIndex < heap.size() && heap.get(rightChildIndex).priority() <= heap.get(leftChildIndex).priority()) {
                    swap(index, rightChildIndex);
                    index = rightChildIndex;
                }
            }
            leftChildIndex = 2*index+1;
            rightChildIndex = 2*index+2;
        }
    }


    /**
     * Add element `key` to this queue, associated with priority `priority`.  Requires `key` is not
     * contained in this queue.
     */
    private void add(KeyType key, double priority) {
        Entry<KeyType> newElement = new Entry<>(key, priority);
        heap.add(newElement);
        index.put(key, heap.size()-1);
        bubbleUp(index.get(key));
    }

    /**
     * Change the priority associated with element `key` to `priority`.  Requires that `key` is
     * contained in this queue.
     */
    private void update(KeyType key, double priority) {
        assert index.containsKey(key);
        Entry<KeyType> updatedElement = new Entry<>(key, priority);
        int indexToUpdate = index.get(key);
        double previousPriority = heap.get(indexToUpdate).priority();
        heap.set(indexToUpdate, updatedElement);
        if(priority < previousPriority){
            bubbleUp(indexToUpdate);
        }
        else{
            bubbleDown(indexToUpdate);
        }
    }

    /**
     * If `key` is already contained in this queue, change its associated priority to `priority`.
     * Otherwise, add it to this queue with that priority.
     */
    public void addOrUpdate(KeyType key, double priority) {
        if (!index.containsKey(key)) {
            add(key, priority);
        } else {
            update(key, priority);
        }
    }

    /**
     * Remove and return the element associated with the smallest priority in this queue.  If
     * multiple elements are tied for the smallest priority, an arbitrary one will be removed.
     * Throws NoSuchElementException if this queue is empty.
     */
    public KeyType remove() {
        KeyType topElement = heap.getFirst().key();
        Entry<KeyType> lastElement = heap.getLast();

        index.remove(topElement);
        if(heap.size() == 1){
            heap.removeLast();
            return topElement;
        }

        heap.set(0, lastElement);
        index.put(lastElement.key(), 0);
        heap.removeLast();
        bubbleDown(0);

        return topElement;
    }
    //  public KeyType remove() {
    //        KeyType topElement = heap.getFirst().key();
    //        Entry<KeyType> lastElement = heap.getLast();
    //        heap.set(0, lastElement);
    //        heap.removeLast();
    //        index.remove(heap.get(0).key()); //new addition
    //        if(!heap.isEmpty()){
    //            bubbleDown(0);
    //        }
    //        //bubbleDown(0); originial before the if statmenet
    //        return topElement;
    //    }
}
