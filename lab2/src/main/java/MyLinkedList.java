import java.util.Objects;

public class MyLinkedList implements MyList {

    private static class Node {
        Object item;
        Node prev;
        Node next;

        Node(Node prev, Object item, Node next) {
            this.prev = prev;
            this.item = item;
            this.next = next;
        }
    }

    private Node head;
    private Node tail;
    private int size;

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

    // Optimized node lookup: traverse from head or tail depending on which is closer
    private Node getNode(int index) {
        checkIndex(index);
        if (index < (size >> 1)) {
            Node current = head;
            for (int i = 0; i < index; i++) {
                current = current.next;
            }
            return current;
        } else {
            Node current = tail;
            for (int i = size - 1; i > index; i--) {
                current = current.prev;
            }
            return current;
        }
    }

    @Override
    public void add(Object e) {
        Node oldTail = tail;
        Node newNode = new Node(oldTail, e, null);
        tail = newNode;
        if (oldTail == null) {
            head = newNode;
        } else {
            oldTail.next = newNode;
        }
        size++;
    }

    @Override
    public void add(int index, Object element) {
        checkIndexForAdd(index);
        if (index == size) {
            add(element);
            return;
        }
        Node successor = getNode(index);
        Node predecessor = successor.prev;
        Node newNode = new Node(predecessor, element, successor);
        successor.prev = newNode;
        if (predecessor == null) {
            head = newNode;
        } else {
            predecessor.next = newNode;
        }
        size++;
    }

    @Override
    public void addAll(Object[] c) {
        addAll(size, c);
    }

    @Override
    public void addAll(int index, Object[] c) {
        checkIndexForAdd(index);
        Objects.requireNonNull(c, "Array cannot be null");
        if (c.length == 0) return;

        Node successor = (index == size) ? null : getNode(index);
        Node predecessor = (successor == null) ? tail : successor.prev;

        for (Object item : c) {
            Node newNode = new Node(predecessor, item, null);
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
        size += c.length;
    }

    @Override
    public Object get(int index) {
        return getNode(index).item;
    }

    @Override
    public Object remove(int index) {
        Node target = getNode(index);
        Object oldItem = target.item;
        Node prev = target.prev;
        Node next = target.next;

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
    public void set(int index, Object element) {
        getNode(index).item = element;
    }

    @Override
    public int indexOf(Object o) {
        int index = 0;
        for (Node current = head; current != null; current = current.next) {
            if (Objects.equals(o, current.item)) {
                return index;
            }
            index++;
        }
        return -1;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Node current = head; current != null; current = current.next) {
            result[i++] = current.item;
        }
        return result;
    }
}
