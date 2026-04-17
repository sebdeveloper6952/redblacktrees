public class RedBlackTree<E extends Comparable<E>> extends BinarySearchTree<E> {
    @Override
    protected BinaryTree<E> newNode(E value) {
        return new RBNode<>(value);
    }

    // null is BLACK (property 3).
    private static <E> Color colorOf(RBNode<E> n) {
        return n == null ? Color.BLACK : n.getColor();
    }

    private static <E> void setColor(RBNode<E> n, Color c) {
        if (n != null) n.setColor(c);
    }

    // Wrap BinaryTree.rotateLeft/Right so root stays anchored.
    private void rotateLeft(RBNode<E> x) {
        x.rotateLeft();
        if (root == x) root = x.getParent();
    }

    private void rotateRight(RBNode<E> x) {
        x.rotateRight();
        if (root == x) root = x.getParent();
    }

    // Replace subtree rooted at u with subtree rooted at v (v may be null).
    private void transplant(RBNode<E> u, RBNode<E> v) {
        RBNode<E> p = u.getParent();
        if (p == null) {
            root = v;
            if (v != null) v.setParent(null);
        } else if (u.isLeftChild()) {
            if (v == null) p.setLeft(null);
            else           p.setLeft(v);
        } else {
            if (v == null) p.setRight(null);
            else           p.setRight(v);
        }
    }

    // ... add, remove, fixups below
}