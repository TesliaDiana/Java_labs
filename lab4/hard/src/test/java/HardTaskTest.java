import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.RandomAccess;
import java.util.function.Supplier;

public class HardTaskTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Running Custom Collections 2.0 Test Suite ===");

        testListImplementation("MyArrayList", MyArrayList::new);
        testListImplementation("MyLinkedList", MyLinkedList::new);
        testArrayListRandomAccess();
        testListWildcards();
        testLinkedHashSet();
        testCache();

        System.out.println("--------------------------------------------------");
        System.out.println("Tests passed: " + passed + ", failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testListImplementation(String name, Supplier<MyList<String>> factory) {
        test(name + " - add, get, set, remove, indexOf, toArray", () -> {
            MyList<String> list = factory.get();
            assertTrue(list.isEmpty(), "List should start empty");
            list.add("A");
            list.add("C");
            list.add(1, "B");
            list.addAll(new String[]{"D", "E"});
            list.addAll(0, new String[]{"START"});
            assertEquals(6, list.size(), "Size after inserts");
            assertEquals("START", list.get(0), "Element at 0");
            assertEquals("B", list.remove(2), "Removed element at 2");
            list.set(2, "C_UPDATED");
            assertEquals(2, list.indexOf("C_UPDATED"), "Index of updated element");

            String[] typed = list.toArray(new String[0]);
            assertEquals(5, typed.length, "Typed array length");
            assertEquals("E", typed[4], "Last element in typed array");
        });

        test(name + " - self addAll and self copyTo safety", () -> {
            MyList<String> list = factory.get();
            list.addAll(Arrays.asList("x", "y"));
            list.addAll(list);
            assertEquals(4, list.size(), "Size after self addAll");
            list.copyTo(list);
            assertEquals(8, list.size(), "Size after self copyTo");
        });

        test(name + " - bounds exceptions", () -> {
            MyList<String> list = factory.get();
            assertThrows(IndexOutOfBoundsException.class, () -> list.get(0));
            assertThrows(IndexOutOfBoundsException.class, () -> list.add(1, "bad"));
            assertThrows(NullPointerException.class, () -> list.addAll((List<String>) null));
        });
    }

    private static void testArrayListRandomAccess() {
        test("MyArrayList - implements RandomAccess", () -> {
            MyList<Integer> list = new MyArrayList<>();
            assertTrue(list instanceof RandomAccess, "MyArrayList must implement RandomAccess");
        });
    }

    private static void testListWildcards() {
        test("MyList - upper, lower, and unbounded wildcards", () -> {
            MyList<Person> people = new MyArrayList<>();
            List<Student> students = Arrays.asList(
                    new Student("Anna", "Melnyk", 19, "CS-21"),
                    new Student("Max", "Bondar", 20, "CS-21")
            );
            assertTrue(people.addAll(students), "addAll(Collection<? extends Person>)");
            assertEquals(2, people.size(), "People count");

            MyList<Object> objects = new MyLinkedList<>();
            people.copyTo(objects);
            assertEquals(2, objects.size(), "copyTo(MyList<? super Person>)");
            assertTrue(objects.containsAll(students), "containsAll(Collection<?>)");
        });
    }

    private static void testLinkedHashSet() {
        test("MyLinkedHashSet - uniqueness, order, resize, and wildcards", () -> {
            MyLinkedHashSet<Person> set = new MyLinkedHashSet<>();
            Person p1 = new Person("Diana", "Teslia", 20);
            Person p1Dup = new Person("Diana", "Teslia", 20);
            Student s1 = new Student("Oleh", "Koval", 21, "CS-22");

            assertTrue(set.add(p1), "Add first person");
            assertTrue(!set.add(p1Dup), "Duplicate person rejected");
            assertTrue(set.addAll(Arrays.asList(s1)), "addAll(Collection<? extends Person>)");
            assertEquals(2, set.size(), "Set size");

            Person[] arr = set.toArray(new Person[0]);
            assertEquals(p1, arr[0], "Insertion order preserved [0]");
            assertEquals(s1, arr[1], "Insertion order preserved [1]");

            MyLinkedHashSet<Object> superSet = new MyLinkedHashSet<>();
            set.copyTo(superSet);
            assertTrue(superSet.containsAll(Arrays.asList(p1, s1)), "containsAll on copied superSet");

            for (int i = 0; i < 30; i++) {
                set.add(new Person("User" + i, "Test", 18 + i));
            }
            assertEquals(32, set.size(), "Size after triggering bucket resize");
            assertTrue(set.remove(p1), "Remove existing element");
            assertTrue(!set.contains(p1), "Removed element absent");
        });
    }

    private static void testCache() throws InterruptedException {
        test("MyCache - null rejection, LRU eviction, wildcards", () -> {
            MyCache<Person, CharSequence> cache = new MyCache<>(2, 500);
            Person p1 = new Person("Diana", "Teslia", 20);
            Student s1 = new Student("Oleh", "Koval", 21, "CS-21");
            Person p3 = new Person("Anna", "Melnyk", 19);

            assertThrows(NullPointerException.class, () -> cache.put(null, "val"));
            assertThrows(NullPointerException.class, () -> cache.put(p1, null));

            cache.put(p1, "First");
            Map<Student, String> batch = new HashMap<>();
            batch.put(s1, "Second");
            cache.putAll(batch);

            // Access p1 so s1 becomes LRU
            assertEquals("First", cache.get(p1), "Get p1");
            cache.put(p3, "Third");

            assertTrue(!cache.containsKey(s1), "LRU entry s1 evicted");
            assertTrue(cache.containsKey(p1), "MRU entry p1 kept");
            assertTrue(cache.containsKey(p3), "Newest entry p3 kept");

            Map<Object, Object> exported = new HashMap<>();
            cache.copyActiveEntriesTo(exported);
            assertEquals(2, exported.size(), "Exported active entries");
        });

        test("MyCache - TTL expiration", () -> {
            MyCache<String, Integer> shortCache = new MyCache<>(5, 120);
            shortCache.put("token", 777);
            assertEquals(777, shortCache.get("token"), "Entry active before TTL");
            try {
                Thread.sleep(160);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new AssertionError("Interrupted during TTL test");
            }
            assertEquals(null, shortCache.get("token"), "Entry expired after TTL");
            assertEquals(0, shortCache.size(), "Size after expiration purge");
        });
    }

    private static void test(String name, Runnable body) {
        try {
            body.run();
            System.out.println("[PASS] " + name);
            passed++;
        } catch (Throwable t) {
            System.out.println("[FAIL] " + name + " -> " + t.getMessage());
            failed++;
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " (expected: " + expected + ", actual: " + actual + ")");
        }
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable action) {
        try {
            action.run();
        } catch (Throwable actual) {
            if (expectedType.isInstance(actual)) {
                return;
            }
            throw new AssertionError("Expected " + expectedType.getSimpleName()
                    + ", but got " + actual.getClass().getSimpleName());
        }
        throw new AssertionError("Expected " + expectedType.getSimpleName() + " to be thrown");
    }
}
