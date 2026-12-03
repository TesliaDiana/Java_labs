import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class MyLinkedHashSet<E> implements Iterable<E> {

    private static class Entry<E> {
        final E value;
        final int hash;
        Entry<E> nextInBucket;
        Entry<E> before;
        Entry<E> after;

        Entry(E value, int hash, Entry<E> nextInBucket) {
            this.value = value;
            this.hash = hash;
            this.nextInBucket = nextInBucket;
        }
    }

    private Entry<E>[] buckets;
    private Entry<E> head;
    private Entry<E> tail;
    private int size;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        this.buckets = (Entry<E>[]) new Entry<?>[16];
        this.size = 0;
    }

    public MyLinkedHashSet(Collection<? extends E> c) {
        this();
        addAll(c);
    }

    private int computeHash(Object key) {
        if (key == null) {
            return 0;
        }
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    private int getBucketIndex(int hash, int length) {
        return hash & (length - 1);
    }

    public boolean add(E e) {
        int hash = computeHash(e);
        int index = getBucketIndex(hash, buckets.length);

        for (Entry<E> current = buckets[index]; current != null; current = current.nextInBucket) {
            if (current.hash == hash && Objects.equals(current.value, e)) {
                return false;
            }
        }

        Entry<E> newEntry = new Entry<>(e, hash, buckets[index]);
        buckets[index] = newEntry;
        linkLast(newEntry);
        size++;

        if (size > buckets.length * 0.75) {
            resize();
        }
        return true;
    }

    public boolean addAll(Collection<? extends E> c) {
        Objects.requireNonNull(c, "Collection cannot be null");
        boolean modified = false;
        for (E element : c) {
            if (add(element)) {
                modified = true;
            }
        }
        return modified;
    }

    public boolean addAll(MyList<? extends E> list) {
        Objects.requireNonNull(list, "List cannot be null");
        boolean modified = false;
        for (E element : list) {
            if (add(element)) {
                modified = true;
            }
        }
        return modified;
    }

    public void copyTo(MyLinkedHashSet<? super E> destination) {
        Objects.requireNonNull(destination, "Destination set cannot be null");
        if (destination == this) {
            return;
        }
        for (Entry<E> current = head; current != null; current = current.after) {
            destination.add(current.value);
        }
    }

    private void linkLast(Entry<E> entry) {
        if (tail == null) {
            head = tail = entry;
        } else {
            tail.after = entry;
            entry.before = tail;
            tail = entry;
        }
    }

    private void unlink(Entry<E> entry) {
        Entry<E> prev = entry.before;
        Entry<E> next = entry.after;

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

    @SuppressWarnings("unchecked")
    private void resize() {
        Entry<E>[] newBuckets = (Entry<E>[]) new Entry<?>[buckets.length * 2];
        for (Entry<E> current = head; current != null; current = current.after) {
            int newIndex = getBucketIndex(current.hash, newBuckets.length);
            current.nextInBucket = newBuckets[newIndex];
            newBuckets[newIndex] = current;
        }
        buckets = newBuckets;
    }

    public boolean contains(Object o) {
        int hash = computeHash(o);
        int index = getBucketIndex(hash, buckets.length);
        for (Entry<E> current = buckets[index]; current != null; current = current.nextInBucket) {
            if (current.hash == hash && Objects.equals(current.value, o)) {
                return true;
            }
        }
        return false;
    }

    public boolean containsAll(Collection<?> c) {
        Objects.requireNonNull(c, "Collection cannot be null");
        for (Object item : c) {
            if (!contains(item)) {
                return false;
            }
        }
        return true;
    }

    public boolean remove(Object o) {
        int hash = computeHash(o);
        int index = getBucketIndex(hash, buckets.length);
        Entry<E> prev = null;
        Entry<E> current = buckets[index];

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

    public boolean isEmpty() {
        return size == 0;
    }

    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Entry<E> current = head; current != null; current = current.after) {
            result[i++] = current.value;
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        Objects.requireNonNull(a, "Target array cannot be null");
        if (a.length < size) {
            a = (T[]) Array.newInstance(a.getClass().getComponentType(), size);
        }
        int i = 0;
        Object[] result = a;
        for (Entry<E> current = head; current != null; current = current.after) {
            result[i++] = current.value;
        }
        if (a.length > size) {
            a[size] = null;
        }
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Entry<E> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public E next() {
                if (current == null) {
                    throw new NoSuchElementException();
                }
                E value = current.value;
                current = current.after;
                return value;
            }
        };
    }

    @Override
    public String toString() {
        return Arrays.toString(toArray());
    }
}
