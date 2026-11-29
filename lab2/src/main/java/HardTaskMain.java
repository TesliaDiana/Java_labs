import java.util.Arrays;

public class HardTaskMain {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== 1. Testing MyArrayList and MyLinkedList ===");
        MyList arrayList = new MyArrayList();
        arrayList.add("A");
        arrayList.add("C");
        arrayList.add(1, "B");
        arrayList.addAll(new Object[]{"D", "E"});
        System.out.println("MyArrayList: " + Arrays.toString(arrayList.toArray()));
        System.out.println("Index of 'C': " + arrayList.indexOf("C") + ", removed [1]: " + arrayList.remove(1));

        MyList linkedList = new MyLinkedList();
        linkedList.addAll(new Object[]{10, 40});
        linkedList.addAll(1, new Object[]{20, 30});
        linkedList.set(3, 99);
        System.out.println("MyLinkedList: " + Arrays.toString(linkedList.toArray()));

        System.out.println("\n=== 2. Testing MyLinkedHashSet (uniqueness + insertion order) ===");
        MyLinkedHashSet set = new MyLinkedHashSet();
        Person p1 = new Person("Diana", "Teslia", 20);
        Person p1Duplicate = new Person("Diana", "Teslia", 20);
        Person p2 = new Person("Oleh", "Koval", 21);

        set.add(p1);
        set.add(p2);
        boolean addedDuplicate = set.add(p1Duplicate); 
        System.out.println("Was duplicate Person added: " + addedDuplicate);
        System.out.println("Elements in insertion order: " + Arrays.toString(set.toArray()));

        System.out.println("\n=== 3. Testing MyCache (LRU eviction + TTL + null prohibition) ===");
        MyCache cache = new MyCache(2, 1000);
        cache.put(p1, "CS-21 Student");
        cache.put(p2, "Group Leader");

        System.out.println("Retrieved from cache p1: " + cache.get(p1));

        Person p3 = new Person("Anna", "Melnyk", 19);
        cache.put(p3, "New Entry");
        System.out.println("Is p2 still in cache after eviction: " + cache.containsKey(p2));
        System.out.println("Is p1 still in cache: " + cache.containsKey(p1));

        Thread.sleep(1100);
        System.out.println("p1 after TTL expired (1 sec): " + cache.get(p1));
    }
}
