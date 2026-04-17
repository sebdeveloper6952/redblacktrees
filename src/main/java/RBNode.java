public class RBNode<E> extends BinaryTree<E> {


    private Color color = Color.RED;

    public RBNode(E value) { super(value); }

    public Color getColor()         { return color; }
    public void  setColor(Color c)  { this.color = c; }

    @Override public RBNode<E> getParent() { return (RBNode<E>) super.getParent(); }
    @Override public RBNode<E> getLeft()   { return (RBNode<E>) super.getLeft();   }
    @Override public RBNode<E> getRight()  { return (RBNode<E>) super.getRight();  }
}