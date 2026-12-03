import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HardTaskMain {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== 1. Generic MyArrayList & MyLinkedList with Wildcards ===");
        MyList<String> arrayList = new MyArrayList<>();
        arrayList.add("A");
        arrayList.add("C");
        arrayList.add(1, "B");
        arrayList.addAll(new String[]{"D", "E"});
        System.out.println("MyArrayList<String>: " + arrayList);
        System.out.println("Index of 'C': " + arrayList.indexOf("C") + ", removed [1]: " + arrayList.remove(1));

        // Upper-bounded wildcard: addAll(Collection<? extends E>)
        MyList<Number> numbers = new MyLinkedList<>();
        List<Integer> ints = Arrays.asList(10, 40);
        List<Double> doubles = Arrays.asList(20.5, 30.5);
        numbers.addAll(ints);
        numbers.addAll(1, doubles);
        numbers.set(3, 99);
        System.out.println("MyLinkedList<Number> after addAll(? extends Number): " + numbers);

        // Lower-bounded wildcard: copyTo(MyList<? super E>)
        MyList<Object> archive = new MyArrayList<>();
        numbers.copyTo(archive);
        System.out.println("Copied into MyArrayList<Object>: " + archive);
        System.out.println("Archive containsAll([10, 99]): " + archive.containsAll(Arrays.asList(10, 99)));

        System.out.println("\n=== 2. Generic MyLinkedHashSet with Wildcards ===");
        MyLinkedHashSet<Person> peopleSet = new MyLinkedHashSet<>();
        Person p1 = new Person("Diana", "Teslia", 20);
        Person p1Duplicate = new Person("Diana", "Teslia", 20);
        Person p2 = new Person("Oleh", "Koval", 21);
        Student s1 = new Student("Anna", "Melnyk", 19, "CS-21");

        peopleSet.add(p1);
        peopleSet.add(p2);
        boolean addedDuplicate = peopleSet.add(p1Duplicate);
        // Upper-bounded wildcard: adding Collection<Student> into MyLinkedHashSet<Person>
        peopleSet.addAll(Arrays.asList(s1));

        System.out.println("Was duplicate Person added: " + addedDuplicate);
        System.out.println("Elements in insertion order: " + peopleSet);

        // Lower-bounded wildcard: copyTo(MyLinkedHashSet<? super Person>)
        MyLinkedHashSet<Object> objectSet = new MyLinkedHashSet<>();
        peopleSet.copyTo(objectSet);
        System.out.println("Copied set size (MyLinkedHashSet<Object>): " + objectSet.size());

        System.out.println("\n=== 3. Generic MyCache<K, V> (LRU + TTL + Wildcards) ===");
        MyCache<Person, CharSequence> cache = new MyCache<>(3, 1000);
        cache.put(p1, "CS-21 Student");
        cache.put(p2, "Group Leader");

        // Upper-bounded wildcards: putAll(Map<? extends Person, ? extends CharSequence>)
        Map<Student, String> studentRoles = new LinkedHashMap<>();
        studentRoles.put(s1, "New Entry");
        cache.putAll(studentRoles);

        System.out.println("Retrieved from cache p1: " + cache.get(p1));

        Person p4 = new Person("Ivan", "Petrenko", 22);
        cache.put(p4, "Guest"); // Evicts p2 (least recently used)
        System.out.println("Is p2 still in cache after eviction: " + cache.containsKey(p2));
        System.out.println("Is p1 still in cache: " + cache.containsKey(p1));

        // Lower-bounded wildcards: copyActiveEntriesTo(Map<? super Person, ? super CharSequence>)
        Map<Object, Object> snapshot = new HashMap<>();
        cache.copyActiveEntriesTo(snapshot);
        System.out.println("Active entries snapshot size: " + snapshot.size());

        Thread.sleep(1100);
        System.out.println("p1 after TTL expired (1 sec): " + cache.get(p1));
    }
}
