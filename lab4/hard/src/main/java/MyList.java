import java.util.Collection;

public interface MyList<E> extends Iterable<E> {

    void add(E e);

    void add(int index, E element);

    void addAll(E[] c);

    void addAll(int index, E[] c);

    boolean addAll(Collection<? extends E> c);

    boolean addAll(int index, Collection<? extends E> c);

    boolean addAll(MyList<? extends E> other);

    void copyTo(MyList<? super E> destination);

    E get(int index);

    E remove(int index);

    void set(int index, E element);

    int indexOf(Object o);

    boolean contains(Object o);

    boolean containsAll(Collection<?> c);

    int size();

    boolean isEmpty();

    Object[] toArray();

    <T> T[] toArray(T[] a);
}
