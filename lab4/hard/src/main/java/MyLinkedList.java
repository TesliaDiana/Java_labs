import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class MyLinkedList<E> implements MyList<E> {

    private static class Node<E> {
        E item;
        Node<E> prev;
        Node<E> next;

        Node(Node<E> prev, E item, Node<E> next) {
            this.prev = prev;
            this.item = item;
            this.next = next;
        }
    }

    private Node<E> head;
    private Node<E> tail;
    private int size;

    public MyLinkedList() {
    }

    public MyLinkedList(Collection<? extends E> c) {
        addAll(c);
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    private void checkIndexForAdd(int index) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index for insertion: " + index + ", Size: " + size);
        }
    }

    private Node<E> getNode(int index) {
        checkIndex(index);
        if (index < (size >> 1)) {
            Node<E> current = head;
            for (int i = 0; i < index; i++) {
                current = current.next;
            }
            return current;
        } else {
            Node<E> current = tail;
            for (int i = size - 1; i > index; i--) {
                current = current.prev;
            }
            return current;
        }
    }

    @Override
    public void add(E e) {
        Node<E> oldTail = tail;
        Node<E> newNode = new Node<>(oldTail, e, null);
        tail = newNode;
        if (oldTail == null) {
            head = newNode;
        } else {
            oldTail.next = newNode;
        }
        size++;
    }

    @Override
    public void add(int index, E element) {
        checkIndexForAdd(index);
        if (index == size) {
            add(element);
            return;
        }
        Node<E> successor = getNode(index);
        Node<E> predecessor = successor.prev;
        Node<E> newNode = new Node<>(predecessor, element, successor);
        successor.prev = newNode;
        if (predecessor == null) {
            head = newNode;
        } else {
            predecessor.next = newNode;
        }
        size++;
    }

    @Override
    public void addAll(E[] c) {
        addAll(size, c);
    }

    @Override
    public void addAll(int index, E[] c) {
        checkIndexForAdd(index);
        Objects.requireNonNull(c, "Array cannot be null");
        if (c.length == 0) {
            return;
        }
        insertElementsAt(index, c);
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        return addAll(size, c);
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        checkIndexForAdd(index);
        Objects.requireNonNull(c, "Collection cannot be null");
        Object[] incoming = c.toArray();
        if (incoming.length == 0) {
            return false;
        }
        insertElementsAt(index, incoming);
        return true;
    }

    @Override
    public boolean addAll(MyList<? extends E> other) {
        Objects.requireNonNull(other, "Source list cannot be null");
        Object[] incoming = other.toArray();
        if (incoming.length == 0) {
            return false;
        }
        insertElementsAt(size, incoming);
        return true;
    }

    @SuppressWarnings("unchecked")
    private void insertElementsAt(int index, Object[] items) {
        Node<E> successor = (index == size) ? null : getNode(index);
        Node<E> predecessor = (successor == null) ? tail : successor.prev;

        for (Object item : items) {
            Node<E> newNode = new Node<>(predecessor, (E) item, null);
            if (predecessor == null) {
                head = newNode;
            } else {
                predecessor.next = newNode;
            }
            predecessor = newNode;
        }

        if (successor == null) {
            tail = predecessor;
        } else {
            predecessor.next = successor;
            successor.prev = predecessor;
        }
        size += items.length;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void copyTo(MyList<? super E> destination) {
        Objects.requireNonNull(destination, "Destination list cannot be null");
        Object[] snapshot = toArray();
        for (Object item : snapshot) {
            destination.add((E) item);
        }
    }

    @Override
    public E get(int index) {
        return getNode(index).item;
    }

    @Override
    public E remove(int index) {
        Node<E> target = getNode(index);
        E oldItem = target.item;
        Node<E> prev = target.prev;
        Node<E> next = target.next;

        if (prev == null) {
            head = next;
        } else {
            prev.next = next;
            target.prev = null;
        }

        if (next == null) {
            tail = prev;
        } else {
            next.prev = prev;
            target.next = null;
        }

        target.item = null;
        size--;
        return oldItem;
    }

    @Override
    public void set(int index, E element) {
        getNode(index).item = element;
    }

    @Override
    public int indexOf(Object o) {
        int index = 0;
        for (Node<E> current = head; current != null; current = current.next) {
            if (Objects.equals(o, current.item)) {
                return index;
            }
            index++;
        }
        return -1;
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        Objects.requireNonNull(c, "Collection cannot be null");
        for (Object item : c) {
            if (!contains(item)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Node<E> current = head; current != null; current = current.next) {
            result[i++] = current.item;
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        Objects.requireNonNull(a, "Target array cannot be null");
        if (a.length < size) {
            a = (T[]) Array.newInstance(a.getClass().getComponentType(), size);
        }
        int i = 0;
        Object[] result = a;
        for (Node<E> current = head; current != null; current = current.next) {
            result[i++] = current.item;
        }
        if (a.length > size) {
            a[size] = null;
        }
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node<E> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public E next() {
                if (current == null) {
                    throw new NoSuchElementException();
                }
                E value = current.item;
                current = current.next;
                return value;
            }
        };
    }

    @Override
    public String toString() {
        return Arrays.toString(toArray());
    }
}
