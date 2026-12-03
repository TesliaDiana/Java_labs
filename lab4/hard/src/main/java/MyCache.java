import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;

public class MyCache<K, V> {

    private static class CacheEntry<K, V> {
        final K key;
        V value;
        final int hash;
        long expiresAtMillis;
        CacheEntry<K, V> nextInBucket;
        CacheEntry<K, V> prevOrder;
        CacheEntry<K, V> nextOrder;

        CacheEntry(K key, V value, int hash, long expiresAtMillis, CacheEntry<K, V> nextInBucket) {
            this.key = key;
            this.value = value;
            this.hash = hash;
            this.expiresAtMillis = expiresAtMillis;
            this.nextInBucket = nextInBucket;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiresAtMillis;
        }
    }

    private final int maxCapacity;
    private final long defaultTtlMillis;
    private final CacheEntry<K, V>[] buckets;
    private CacheEntry<K, V> head;
    private CacheEntry<K, V> tail;
    private int size;

    @SuppressWarnings("unchecked")
    public MyCache(int maxCapacity, long defaultTtlMillis) {
        if (maxCapacity <= 0 || defaultTtlMillis <= 0) {
            throw new IllegalArgumentException("Capacity and TTL must be greater than 0");
        }
        this.maxCapacity = maxCapacity;
        this.defaultTtlMillis = defaultTtlMillis;
        int bucketCapacity = nextPowerOfTwo(Math.max(16, maxCapacity * 2));
        this.buckets = (CacheEntry<K, V>[]) new CacheEntry<?, ?>[bucketCapacity];
        this.size = 0;
    }

    private static int nextPowerOfTwo(int value) {
        int n = value - 1;
        n |= n >>> 1;
        n |= n >>> 2;
        n |= n >>> 4;
        n |= n >>> 8;
        n |= n >>> 16;
        return (n < 0) ? 1 : (n >= (1 << 30)) ? (1 << 30) : n + 1;
    }

    private int computeHash(K key) {
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    private int getBucketIndex(int hash) {
        return hash & (buckets.length - 1);
    }

    public void put(K key, V value) {
        put(key, value, defaultTtlMillis);
    }

    public void put(K key, V value, long ttlMillis) {
        Objects.requireNonNull(key, "Cache key cannot be null");
        Objects.requireNonNull(value, "Cache value cannot be null");
        if (ttlMillis <= 0) {
            throw new IllegalArgumentException("TTL must be positive");
        }

        purgeExpiredEntries();

        int hash = computeHash(key);
        int index = getBucketIndex(hash);
        long expiresAt = System.currentTimeMillis() + ttlMillis;

        for (CacheEntry<K, V> current = buckets[index]; current != null; current = current.nextInBucket) {
            if (current.hash == hash && current.key.equals(key)) {
                current.value = value;
                current.expiresAtMillis = expiresAt;
                moveToHead(current);
                return;
            }
        }

        if (size >= maxCapacity && tail != null) {
            removeEntry(tail);
        }

        CacheEntry<K, V> newEntry = new CacheEntry<>(key, value, hash, expiresAt, buckets[index]);
        buckets[index] = newEntry;
        addToHead(newEntry);
        size++;
    }

    public void putAll(Map<? extends K, ? extends V> entries) {
        putAll(entries, defaultTtlMillis);
    }

    public void putAll(Map<? extends K, ? extends V> entries, long ttlMillis) {
        Objects.requireNonNull(entries, "Entries map cannot be null");
        for (Map.Entry<? extends K, ? extends V> entry : entries.entrySet()) {
            put(entry.getKey(), entry.getValue(), ttlMillis);
        }
    }

    public V get(K key) {
        Objects.requireNonNull(key, "Cache key cannot be null");

        int hash = computeHash(key);
        int index = getBucketIndex(hash);

        for (CacheEntry<K, V> current = buckets[index]; current != null; current = current.nextInBucket) {
            if (current.hash == hash && current.key.equals(key)) {
                if (current.isExpired()) {
                    removeEntry(current);
                    return null;
                }
                moveToHead(current);
                return current.value;
            }
        }
        return null;
    }

    public boolean containsKey(K key) {
        Objects.requireNonNull(key, "Cache key cannot be null");

        int hash = computeHash(key);
        int index = getBucketIndex(hash);

        for (CacheEntry<K, V> current = buckets[index]; current != null; current = current.nextInBucket) {
            if (current.hash == hash && current.key.equals(key)) {
                if (current.isExpired()) {
                    removeEntry(current);
                    return false;
                }
                return true;
            }
        }
        return false;
    }

    public void copyActiveEntriesTo(Map<? super K, ? super V> destination) {
        Objects.requireNonNull(destination, "Destination map cannot be null");
        purgeExpiredEntries();
        for (CacheEntry<K, V> current = head; current != null; current = current.nextOrder) {
            destination.put(current.key, current.value);
        }
    }

    public void forEachActive(BiConsumer<? super K, ? super V> action) {
        Objects.requireNonNull(action, "Action cannot be null");
        purgeExpiredEntries();
        for (CacheEntry<K, V> current = head; current != null; current = current.nextOrder) {
            action.accept(current.key, current.value);
        }
    }

    public int size() {
        purgeExpiredEntries();
        return size;
    }

    private void purgeExpiredEntries() {
        CacheEntry<K, V> current = tail;
        while (current != null) {
            CacheEntry<K, V> prev = current.prevOrder;
            if (current.isExpired()) {
                removeEntry(current);
            }
            current = prev;
        }
    }

    private void addToHead(CacheEntry<K, V> entry) {
        entry.prevOrder = null;
        entry.nextOrder = head;
        if (head != null) {
            head.prevOrder = entry;
        }
        head = entry;
        if (tail == null) {
            tail = entry;
        }
    }

    private void moveToHead(CacheEntry<K, V> entry) {
        if (entry == head) {
            return;
        }
        unlinkOrder(entry);
        addToHead(entry);
    }

    private void unlinkOrder(CacheEntry<K, V> entry) {
        if (entry.prevOrder != null) {
            entry.prevOrder.nextOrder = entry.nextOrder;
        } else {
            head = entry.nextOrder;
        }
        if (entry.nextOrder != null) {
            entry.nextOrder.prevOrder = entry.prevOrder;
        } else {
            tail = entry.prevOrder;
        }
    }

    private void removeEntry(CacheEntry<K, V> target) {
        int index = getBucketIndex(target.hash);
        CacheEntry<K, V> prev = null;
        CacheEntry<K, V> current = buckets[index];
        while (current != null) {
            if (current == target) {
                if (prev == null) {
                    buckets[index] = current.nextInBucket;
                } else {
                    prev.nextInBucket = current.nextInBucket;
                }
                break;
            }
            prev = current;
            current = current.nextInBucket;
        }
        unlinkOrder(target);
        size--;
    }
}
