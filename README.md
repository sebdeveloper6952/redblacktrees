# Red-Black Tree in Java, extending `BinarySearchTree<E>`

Since you already have a working `BinarySearchTree<E>` with predecessor-based deletion, the RBT becomes a subclass that overrides two methods and adds the fix-up machinery. This cuts roughly 30–40 lines versus building from scratch — mostly the `contains` / `get` / `size` / `clear` boilerplate and the insertion traversal.

## What we inherit vs. override

**Inherited unchanged**
- `isEmpty()`, `size()`, `clear()`, `count` bookkeeping
- `contains(E)`, `get(E)`
- `locate(root, value)` — reused as the descent for insertion
- The `OrderedStructure<E>` interface
- The `root` field (typed `BinaryTree<E>`; we cast at the few points it matters)

**Overridden**
- `add(E)` — must create an `RBNode<E>`, then call `insertFixup`
- `remove(E)` — RBT deletion needs color tracking and a fix-up pass; `removeTop` can't be reused because it doesn't expose which physical node was detached or what replaced it

**New**
- `RBNode<E> extends BinaryTree<E>` — adds `Color`
- `insertFixup`, `deleteFixup`, `transplant`, wrapped rotations

---

## `add(E)`

Insertion descends with the inherited `locate()`, then calls `insertFixup`. The overridden `newNode` factory means the node that lands in the tree is already an `RBNode`.

```java
@Override
public void add(E value) {
    RBNode<E> z = (RBNode<E>) newNode(value);

    if (root == null) {
        root = z;
        z.setColor(Color.BLACK);
        count++;
        return;
    }

    BinaryTree<E> loc = locate(root, value);
    int cmp = value.compareTo(loc.getValue());

    if (cmp == 0) return;  // duplicates ignored — adjust if your BST allows them
    if (cmp < 0) loc.setLeft(z);
    else         loc.setRight(z);

    count++;
    insertFixup(z);
}
```

Note: your `BinarySearchTree.add` has a special branch for equal values that inserts as the successor of the located node. RBT deduplicates here instead — standard choice. If you want to preserve the duplicate policy, mirror that branch and still call `insertFixup(z)` at the end.

### `insertFixup`

The only property a red insert can violate is **property 4** (red-red). Three cases (plus their mirrors), driven by the uncle's color:

- **Case 1** — uncle is RED → recolor parent + uncle BLACK, grandparent RED, move `z` up to the grandparent, continue.
- **Case 2** — uncle is BLACK, `z` is the "inner" child → rotate at the parent to turn it into case 3.
- **Case 3** — uncle is BLACK, `z` is the "outer" child → recolor parent BLACK + grandparent RED, rotate at the grandparent. Done.

```java
private void insertFixup(RBNode<E> z) {
    while (z != root && colorOf(z.getParent()) == Color.RED) {
        RBNode<E> parent = z.getParent();
        RBNode<E> grand  = parent.getParent();

        if (parent.isLeftChild()) {
            RBNode<E> uncle = grand.getRight();
            if (colorOf(uncle) == Color.RED) {                 // case 1
                setColor(parent, Color.BLACK);
                setColor(uncle,  Color.BLACK);
                setColor(grand,  Color.RED);
                z = grand;
            } else {
                if (z.isRightChild()) {                        // case 2
                    z = parent;
                    rotateLeft(z);
                    parent = z.getParent();
                    grand  = parent.getParent();
                }
                setColor(parent, Color.BLACK);                 // case 3
                setColor(grand,  Color.RED);
                rotateRight(grand);
            }
        } else { // mirror
            RBNode<E> uncle = grand.getLeft();
            if (colorOf(uncle) == Color.RED) {                 // case 1
                setColor(parent, Color.BLACK);
                setColor(uncle,  Color.BLACK);
                setColor(grand,  Color.RED);
                z = grand;
            } else {
                if (z.isLeftChild()) {                         // case 2
                    z = parent;
                    rotateRight(z);
                    parent = z.getParent();
                    grand  = parent.getParent();
                }
                setColor(parent, Color.BLACK);                 // case 3
                setColor(grand,  Color.RED);
                rotateLeft(grand);
            }
        }
    }
    ((RBNode<E>) root).setColor(Color.BLACK);
}
```

---

## `remove(E)` — predecessor-based

Your BST removes via the in-order **predecessor** (rightmost node in the left subtree). We match that choice here — fix-up doesn't care which side you pick, it just cares about `x` (the node that took the removed node's place) and `xParent`.

### The algorithm

Given a node `z` to delete:

- **`z` has no left child** → transplant `z` with `z.right`. Physically removed node is `z`; its color matters.
- **`z` has no right child** → transplant `z` with `z.left`. Removed node is `z`.
- **`z` has two children** → find the predecessor `y = max(z.left)`. Move `y` into `z`'s place. The physically removed node is `y`, and **`y.getLeft()` takes `y`'s old position** — the predecessor has no right child by construction, which is exactly what makes this work. `y` inherits `z`'s color, so the local black-count at `z`'s slot is unchanged; only `y`'s original position lost a node.

If the removed node was black, we owe a fix-up; if it was red, we're done.

### Code

```java
@Override
public E remove(E value) {
    if (root == null) return null;

    BinaryTree<E> loc = locate(root, value);
    if (!loc.getValue().equals(value)) return null;

    RBNode<E> z = (RBNode<E>) loc;
    E removedValue = z.getValue();

    RBNode<E> y = z;
    Color yOriginalColor = y.getColor();
    RBNode<E> x;        // node that takes y's old position (may be null)
    RBNode<E> xParent;  // parent of x after the transplant

    if (z.getLeft() == null) {
        x = z.getRight();
        xParent = z.getParent();
        transplant(z, z.getRight());
    } else if (z.getRight() == null) {
        x = z.getLeft();
        xParent = z.getParent();
        transplant(z, z.getLeft());
    } else {
        // Predecessor: rightmost of left subtree. Has no right child.
        y = max(z.getLeft());
        yOriginalColor = y.getColor();
        x = y.getLeft();                       // only left child (or null) can exist

        if (y.getParent() == z) {
            xParent = y;                       // x (possibly null) will hang off y
        } else {
            xParent = y.getParent();
            transplant(y, y.getLeft());
            RBNode<E> zl = z.getLeft();
            y.setLeft(zl);
        }

        transplant(z, y);
        RBNode<E> zr = z.getRight();
        y.setRight(zr);
        y.setColor(z.getColor());              // y adopts z's color
    }

    if (yOriginalColor == Color.BLACK) {
        deleteFixup(x, xParent);
    }

    count--;
    return removedValue;
}

private RBNode<E> max(RBNode<E> n) {
    while (n.getRight() != null) n = n.getRight();
    return n;
}
```

Compared to the successor-based version, the only differences are `max` instead of `min`, `left` instead of `right` in the predecessor branch, and `y.getLeft()` (not `y.getRight()`) as `x`. Fix-up is unchanged.

### `deleteFixup`

Removed node was black → every path through its slot has one fewer black. We model that as `x` carrying an "extra black" and redistribute by walking up.

Four sibling-driven cases (mirrored for right-sided `x`):

- **Case 1** — sibling `w` is RED → recolor `w` BLACK + parent RED, rotate at parent; new sibling is black, fall through.
- **Case 2** — `w` is BLACK with two BLACK children → recolor `w` RED, move the deficit up to the parent, loop.
- **Case 3** — `w` is BLACK, "far" child BLACK, "near" child RED → rotate at `w` to turn into case 4.
- **Case 4** — `w` is BLACK, "far" child RED → recolor, rotate at parent, paint far child BLACK. Done.

The tricky bit: `x` may be `null`, so we pass `xParent` explicitly and update it whenever `x` moves up.

```java
private void deleteFixup(RBNode<E> x, RBNode<E> xParent) {
    while (x != root && colorOf(x) == Color.BLACK) {
        boolean xIsLeft = (xParent != null) && (x == xParent.getLeft());

        if (xIsLeft) {
            RBNode<E> w = xParent.getRight();

            if (colorOf(w) == Color.RED) {                            // case 1
                setColor(w, Color.BLACK);
                setColor(xParent, Color.RED);
                rotateLeft(xParent);
                w = xParent.getRight();
            }

            if (colorOf(w.getLeft())  == Color.BLACK &&
                colorOf(w.getRight()) == Color.BLACK) {               // case 2
                setColor(w, Color.RED);
                x = xParent;
                xParent = x.getParent();
            } else {
                if (colorOf(w.getRight()) == Color.BLACK) {           // case 3
                    setColor(w.getLeft(), Color.BLACK);
                    setColor(w, Color.RED);
                    rotateRight(w);
                    w = xParent.getRight();
                }
                setColor(w, xParent.getColor());                      // case 4
                setColor(xParent, Color.BLACK);
                setColor(w.getRight(), Color.BLACK);
                rotateLeft(xParent);
                x = (RBNode<E>) root;
                xParent = null;
            }
        } else {
            RBNode<E> w = xParent.getLeft();

            if (colorOf(w) == Color.RED) {
                setColor(w, Color.BLACK);
                setColor(xParent, Color.RED);
                rotateRight(xParent);
                w = xParent.getLeft();
            }

            if (colorOf(w.getRight()) == Color.BLACK &&
                colorOf(w.getLeft())  == Color.BLACK) {
                setColor(w, Color.RED);
                x = xParent;
                xParent = x.getParent();
            } else {
                if (colorOf(w.getLeft()) == Color.BLACK) {
                    setColor(w.getRight(), Color.BLACK);
                    setColor(w, Color.RED);
                    rotateLeft(w);
                    w = xParent.getLeft();
                }
                setColor(w, xParent.getColor());
                setColor(xParent, Color.BLACK);
                setColor(w.getLeft(), Color.BLACK);
                rotateRight(xParent);
                x = (RBNode<E>) root;
                xParent = null;
            }
        }
    }
    setColor(x, Color.BLACK);
}
```

---

## Validator (for tests)

Drop this into `RedBlackTree` to sanity-check every operation in a stress test:

```java
public boolean isValid() {
    if (root == null) return true;
    RBNode<E> r = (RBNode<E>) root;
    if (r.getColor() != Color.BLACK) return false;
    return blackHeight(r) != -1;
}

private int blackHeight(RBNode<E> n) {
    if (n == null) return 1;

    if (colorOf(n) == Color.RED &&
        (colorOf(n.getLeft()) == Color.RED || colorOf(n.getRight()) == Color.RED))
        return -1;                                    // property 4

    int lh = blackHeight(n.getLeft());
    int rh = blackHeight(n.getRight());
    if (lh == -1 || rh == -1 || lh != rh) return -1;  // property 5

    return lh + (colorOf(n) == Color.BLACK ? 1 : 0);
}
```

A solid stress test: insert a shuffled `[0, n)`, assert `isValid()` + `inOrder()` is sorted + `size() == n` after each step, then delete in a second shuffle, asserting the same after each removal. Run up to a few thousand and you'll flush out any mirrored-case typo.

---