import java.util.Objects;

public class MyCache {

    private static class CacheEntry {
        final Object key;
        Object value;
        final int hash;
        long expiresAtMillis;
        CacheEntry nextInBucket;
        CacheEntry prevOrder; 
        CacheEntry nextOrder; 

        CacheEntry(Object key, Object value, int hash, long expiresAtMillis, CacheEntry nextInBucket) {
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
    private final CacheEntry[] buckets;
    private CacheEntry head; 
    private CacheEntry tail; 
    private int size;

    public MyCache(int maxCapacity, long defaultTtlMillis) {
        if (maxCapacity <= 0 || defaultTtlMillis <= 0) {
            throw new IllegalArgumentException("Capacity and TTL must be greater than 0");
        }
        this.maxCapacity = maxCapacity;
        this.defaultTtlMillis = defaultTtlMillis;
        this.buckets = new CacheEntry[Math.max(16, maxCapacity * 2)];
        this.size = 0;
    }

    private int computeHash(Object key) {
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    private int getBucketIndex(int hash) {
        return hash & (buckets.length - 1);
    }

    public void put(Object key, Object value) {
        put(key, value, defaultTtlMillis);
    }

    public void put(Object key, Object value, long ttlMillis) {
        Objects.requireNonNull(key, "Cache key cannot be null");
        Objects.requireNonNull(value, "Cache value cannot be null");
        if (ttlMillis <= 0) {
            throw new IllegalArgumentException("TTL must be positive");
        }

        purgeExpiredEntries();

        int hash = computeHash(key);
        int index = getBucketIndex(hash);
        long expiresAt = System.currentTimeMillis() + ttlMillis;

        // If key already exists, update value, expiration time, and move to MRU head
        for (CacheEntry current = buckets[index]; current != null; current = current.nextInBucket) {
            if (current.hash == hash && current.key.equals(key)) {
                current.value = value;
                current.expiresAtMillis = expiresAt;
                moveToHead(current);
                return;
            }
        }

        // If cache is full, evict the least recently used entry (tail)
        if (size >= maxCapacity && tail != null) {
            removeEntry(tail);
        }

        CacheEntry newEntry = new CacheEntry(key, value, hash, expiresAt, buckets[index]);
        buckets[index] = newEntry;
        addToHead(newEntry);
        size++;
    }

    public Object get(Object key) {
        Objects.requireNonNull(key, "Cache key cannot be null");

        int hash = computeHash(key);
        int index = getBucketIndex(hash);

        for (CacheEntry current = buckets[index]; current != null; current = current.nextInBucket) {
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

    public boolean containsKey(Object key) {
        return get(key) != null;
    }

    public int size() {
        purgeExpiredEntries();
        return size;
    }

    private void purgeExpiredEntries() {
        CacheEntry current = tail;
        while (current != null) {
            CacheEntry prev = current.prevOrder;
            if (current.isExpired()) {
                removeEntry(current);
            }
            current = prev;
        }
    }

    private void addToHead(CacheEntry entry) {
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

    private void moveToHead(CacheEntry entry) {
        if (entry == head) return;
        unlinkOrder(entry);
        addToHead(entry);
    }

    private void unlinkOrder(CacheEntry entry) {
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

    private void removeEntry(CacheEntry target) {
        int index = getBucketIndex(target.hash);
        CacheEntry prev = null;
        CacheEntry current = buckets[index];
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
