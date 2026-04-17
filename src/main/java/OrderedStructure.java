public interface OrderedStructure<E extends Comparable<E>> {
    boolean isEmpty();

    void clear();

    int size();

    void add(E value);

    boolean contains(E value);

    E get(E value);

    E remove(E value);
}
