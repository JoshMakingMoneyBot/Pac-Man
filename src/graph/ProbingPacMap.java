package graph;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * A map with keys of type 'K' and values of type `V`, implemented using a hash table with linear
 * probing. 
 */
public class ProbingPacMap<K, V> implements PacMap<K, V> {
    /**
     * Represents an association of a key `key` (of type `K`) with a value `value` (of type `V`).
     */
    private record Entry<K, V>(K key, V value) { }

    /**
     * Represents a tombstone. If an entry at index `i` is removed, element `i` will be replaced
     * by a reference to this object. Tombstones count toward the load factor, and are cleared when
     * the hash table is resized.
     */
    @SuppressWarnings("rawtypes")
    private static final Entry TOMBSTONE = new Entry<>(null, null);

    /**
     * The initial capacity of the hash table for new instances of `ProbingPacMap`.
     */
    private static final int INITIAL_CAPACITY = 16;

    /**
     * The maximum load factor (inclusive) that is allowed in the `entries` hash table. If the load
     * factor ever exceeds this maximum, then the hash table length must be immediately doubled to
     * reduce the load factor. Must have `0 < maxLoadFactor < 1`.
     */
    public static final double MAX_LOAD_FACTOR = 0.5;

    /**
     * The number of keys currently associated with values in this map
     */
    private int size;


    /**
     * The probing hash table backing this map. Indices (i.e., buckets) that don't currently store an
     * entry (possibly a TOMBSTONE) are `null`. If this map contains an entry with a key whose hash
     * code maps to index `i`, then the (unique) entry containing that key is reachable via linear
     * search starting at index `i` (wrapping around the array if necessary) without encountering
     * `null`.
     */
    private Entry<K, V>[] entries;


    /**
     * Create a new empty `ProbingPacMap`.
     */
    @SuppressWarnings("unchecked")
    public ProbingPacMap() {
        entries = new Entry[INITIAL_CAPACITY];
        size = 0;
    }

    /**
     * Returns the number of keys currently associated with values in this map. Runs in O(1) time.
     */
    @Override
    public int size() {
        return size;
    }

    /**
     * Returns the current load factor of the hash table backing this map. Runs in O(1) time.
     */
    private double loadFactor() {
        return size/ (double) entries.length;
    }


    /**
     * If `key` is a key in this map, return the index in `entries` for this key. Otherwise, returns
     * the first index of a `null` or tombstone entry in the table at or after the index
     * corresponding to the key's hash code (wrapping around).
     */
    private int findEntry(K key) {
        int hashCode = key.hashCode();
        int hashIndex = Math.abs(hashCode % entries.length);
        int tombStone = -1;
        for (int linearProbeI = 0; linearProbeI < entries.length; linearProbeI++) {
            int nextIndex = (hashIndex + linearProbeI) % entries.length;
            Entry<K, V> entry = entries[nextIndex];
            if (entry == null) {
                if (tombStone != -1) {
                    return tombStone;
                }
                return nextIndex;
            }
            if (entry == TOMBSTONE && tombStone == -1) {
                tombStone = nextIndex;
                continue;
            }
            if (java.util.Objects.equals(entry.key(), key)) {
                return nextIndex;
            }
        }
        return tombStone;
    }

    @Override
    public boolean containsKey(K key) {
        int entryI = findEntry(key);
        if(entryI == -1){
            return false;
        }
        if(entries[entryI] == null || entries[entryI] == TOMBSTONE){
            return false;
        }
        return true;
    }

    @Override
    public V get(K key) {
        int index = findEntry(key);
        if (index == -1) {
            throw new NoSuchElementException();
        }
        if(entries[index] == null || entries[index] == TOMBSTONE){
            throw new NoSuchElementException();
        }
        return entries[index].value();
    }

    @Override
    public void put(K key, V value) {
        int index = findEntry(key);
        if (index == -1) {
            throw new NoSuchElementException("Problem with findEntry or resize");
        }
        if (entries[index] == null || entries[index] == TOMBSTONE) {
            entries[index] = new Entry<>(key, value);
            size += 1;
            checkResize();
            return;
        }
        if (java.util.Objects.equals(entries[index].key(), key)) {
            entries[index] = new Entry<>(key, value);
            return;
        }
    }
    /**
     * Checks if the array needs to be resized and calls a helper method that resizes the array if needed
     */
    private void checkResize(){
        if(((double) size / entries.length) >= MAX_LOAD_FACTOR){
            resize();
        }
    }

    /**
     * Doubles the size of the array and then re-hashes the keys of all entries to get the new index of said entry in the
     * new array, placing said entry in its proper index in the new array.
     */
    private void resize(){
        int newCapacity = entries.length * 2;
        int newCount = 0;
        Entry<K, V>[] newEntries = new Entry[newCapacity];
        for(int i = 0; i < entries.length; i ++){
            Entry<K, V> currentEntry = entries[i];
            if(currentEntry != null && currentEntry != TOMBSTONE){
                int hashCode = entries[i].key().hashCode();
                int hashIndex = Math.abs(hashCode % newEntries.length);
                for(int linearProbeI = 0; linearProbeI < newCapacity; linearProbeI++){
                    int nextIndex = (hashIndex + linearProbeI) % newCapacity;
                    Entry<K, V> currentNewEntry = newEntries[nextIndex];
                    if(currentNewEntry == null){
                        newEntries[nextIndex] = new Entry<>(currentEntry.key(),currentEntry.value());
                        newCount +=1;
                        break;
                    }
                }
            }
        }
        entries = newEntries;
        size = newCount;
    }

    @Override
    @SuppressWarnings("unchecked")
    public V remove(K key) {
        int index = findEntry(key);
        if(entries[index] != null && entries[index] != TOMBSTONE && java.util.Objects.equals(entries[index].key(), key)){
            V value = entries[index].value();
            entries[index] = (Entry<K, V>) TOMBSTONE;
            size -=1;
            return value;
        }
        throw new NoSuchElementException();
    }

    @Override
    public Iterator<K> iterator() {
        return new ProbingPacMapIterator();
    }

    /**
     * An iterator over the keys in this hash table. This map must not be structurally
     * modified while any such iterators are alive.
     */
    private class ProbingPacMapIterator implements Iterator<K> {

        /**
         * The index of the entry in `entries` containing the next value to yield, or
         * `entries.length` if all values have been yielded.
         */
        private int iNext;

        /**
         * Create a new iterator over this dictionary's keys.
         */
        ProbingPacMapIterator() {
            iNext = 0;
            findNext();
        }

        /**
         * Set `iNext` to the first index `i` not less than the current value of `iNext` such that
         * `entries[i] != null` and 'entries[i] != TOMBSTONE', or set it to `entries.length` if 
         * there are no remaining non-null and non-tombstone entries.  Note that if `iNext` is 
         * already the index of a non-null and non-tombstone entry, then it will not be changed.
         */
        private void findNext() {
            while (iNext < entries.length && (entries[iNext] == null || entries[iNext] == TOMBSTONE)) {
                iNext += 1;
            }
        }

        @Override
        public boolean hasNext() {
            return iNext < entries.length;
        }

        @Override
        public K next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            K ans = entries[iNext].key;
            iNext += 1;
            findNext();
            return ans;
        }
    }
}