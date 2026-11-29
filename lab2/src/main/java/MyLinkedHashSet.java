import java.util.Objects;

public class MyLinkedHashSet {

    private static class Entry {
        final Object value;
        final int hash;
        Entry nextInBucket;
        Entry before;     
        Entry after;      

        Entry(Object value, int hash, Entry nextInBucket) {
            this.value = value;
            this.hash = hash;
            this.nextInBucket = nextInBucket;
        }
    }

    private Entry[] buckets;
    private Entry head; 
    private Entry tail; 
    private int size;

    public MyLinkedHashSet() {
        this.buckets = new Entry[16];
        this.size = 0;
    }

    private int computeHash(Object key) {
        if (key == null) return 0;
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    private int getBucketIndex(int hash, int length) {
        return hash & (length - 1);
    }

    public boolean add(Object e) {
        int hash = computeHash(e);
        int index = getBucketIndex(hash, buckets.length);

        // Check if the element already exists 
        for (Entry current = buckets[index]; current != null; current = current.nextInBucket) {
            if (current.hash == hash && Objects.equals(current.value, e)) {
                return false;
            }
        }

        Entry newEntry = new Entry(e, hash, buckets[index]);
        buckets[index] = newEntry;
        linkLast(newEntry);
        size++;

        if (size > buckets.length * 0.75) {
            resize();
        }
        return true;
    }

    private void linkLast(Entry entry) {
        if (tail == null) {
            head = tail = entry;
        } else {
            tail.after = entry;
            entry.before = tail;
            tail = entry;
        }
    }

    private void unlink(Entry entry) {
        Entry prev = entry.before;
        Entry next = entry.after;

        if (prev == null) {
            head = next;
        } else {
            prev.after = next;
            entry.before = null;
        }

        if (next == null) {
            tail = prev;
        } else {
            next.before = prev;
            entry.after = null;
        }
    }

    private void resize() {
        Entry[] newBuckets = new Entry[buckets.length * 2];
        for (Entry current = head; current != null; current = current.after) {
            int newIndex = getBucketIndex(current.hash, newBuckets.length);
            current.nextInBucket = newBuckets[newIndex];
            newBuckets[newIndex] = current;
        }
        buckets = newBuckets;
    }

    public boolean contains(Object o) {
        int hash = computeHash(o);
        int index = getBucketIndex(hash, buckets.length);
        for (Entry current = buckets[index]; current != null; current = current.nextInBucket) {
            if (current.hash == hash && Objects.equals(current.value, o)) {
                return true;
            }
        }
        return false;
    }

    public boolean remove(Object o) {
        int hash = computeHash(o);
        int index = getBucketIndex(hash, buckets.length);
        Entry prev = null;
        Entry current = buckets[index];

        while (current != null) {
            if (current.hash == hash && Objects.equals(current.value, o)) {
                if (prev == null) {
                    buckets[index] = current.nextInBucket;
                } else {
                    prev.nextInBucket = current.nextInBucket;
                }
                unlink(current);
                size--;
                return true;
            }
            prev = current;
            current = current.nextInBucket;
        }
        return false;
    }

    public int size() {
        return size;
    }

    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Entry current = head; current != null; current = current.after) {
            result[i++] = current.value;
        }
        return result;
    }
}
