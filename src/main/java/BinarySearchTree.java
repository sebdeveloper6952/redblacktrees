public class BinarySearchTree<E extends Comparable<E>> implements OrderedStructure<E> {
    protected BinaryTree<E> root;
    protected int count = 0;

    public BinarySearchTree() {}

    @Override
    public boolean isEmpty() {
        return count == 0;
    }

    @Override
    public void clear() {
        root = null;
        count = 0;
    }

    @Override
    public int size() {
        return count;
    }

    protected BinaryTree<E> newNode(E value) {
        return new BinaryTree<>(value);
    }

    @Override
    public void add(E value) {
        BinaryTree<E> newNode = newNode(value);

        if (root == null) {
            root = newNode;
        } else {
            BinaryTree<E> insertLocation = locate(root, value);

            if (insertLocation.getValue().compareTo(value) < 0) {
                insertLocation.setRight(newNode);
            } else {
                if (insertLocation.getLeft() != null) {
                    predecessor(insertLocation).setRight(newNode);
                } else {
                    insertLocation.setLeft(newNode);
                }
            }
        }

        count++;
    }

    @Override
    public boolean contains(E value) {
        if (root == null) return false;

        BinaryTree<E> possibleLocation = locate(root, value);

        return possibleLocation.getValue().equals(value);
    }

    @Override
    public E get(E value) {
        if (root == null) return null;

        BinaryTree<E> possibleLocation =  locate(root, value);
        if (value.equals(possibleLocation.getValue()))
            return possibleLocation.getValue();

        return null;
    }

    @Override
    public E remove(E value) {
        if (root == null) return null;

        BinaryTree<E> location = locate(root, value);
        if (!location.getValue().equals(value)) return null;

        if (location == root) {
            root = removeTop(root);
        } else {
            BinaryTree<E> predecessor = removeTop(location);
            if (location.isLeftChild()) location.getParent().setLeft(predecessor);
            else location.getParent().setRight(predecessor);
        }

        count--;

        return location.getValue();
    }

    protected BinaryTree<E> removeTop(BinaryTree<E> tree) {
        BinaryTree<E> left = tree.getLeft();
        BinaryTree<E> right = tree.getRight();

        tree.setLeft(null);
        tree.setRight(null);

        // case A
        if (left == null) return right;
        // case B
        if (right == null) return left;

        // case C
        BinaryTree<E> predecessor = left.getRight();
        if (predecessor == null) {
            left.setRight(right);
            return left;
        }

        // general case
        BinaryTree<E> parent = left;
        while (predecessor.getRight() != null) {
            parent = predecessor;
            predecessor = predecessor.getRight();
        }

        parent.setRight(predecessor.getLeft());
        predecessor.setLeft(left);
        predecessor.setRight(right);
        return predecessor;
    }

    protected BinaryTree<E> locate(BinaryTree<E> root, E value) {
        if (root.getValue() == value) return root;

        BinaryTree<E> child;
        if (value.compareTo(root.getValue()) <= 0) child = root.getLeft();
        else child = root.getRight();

        if (child == null) return root;
        return locate(child, value);
    }

    protected BinaryTree<E> predecessor(BinaryTree<E> root) {
        BinaryTree<E> result = root.getLeft();

        while (result.getRight() != null) {
            result = result.getRight();
        }

        return result;
    }
}
