package ds;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * General tree on a linked structure (Goodrich 8.3.3).
 *
 * Rules (checked by SelfCheck):
 *  - addChild adds the new position as the LAST child of p;
 *  - remove(p) is allowed only if p has at most one child: that child takes p's place
 *    (same place among p's siblings; if p was the root, the child becomes the root);
 *    otherwise IllegalArgumentException. A removed position is no longer valid.
 *  - Time: root, parent, numChildren, isRoot, size, set, addRoot, addChild, remove: O(1);
 *    children(p): O(number of children); depth(p): O(depth);
 *    height(p): O(size of the subtree); every traversal: O(n) in total.
 *  - NO RECURSION in depth, height and the traversals: a tree may be 100 000 levels deep.
 *
 * You may use DynamicArray and LinkedPositionalList; java.util collections are not allowed.
 */
public class LinkedTree<E> implements Tree<E> {

    /** One position of the tree. */
    private static class Node<E> implements Position<E> {
        private E element;
        private Node<E> parent;                                     // null for the root
        private final PositionalList<Node<E>> children = new LinkedPositionalList<>();
        private Position<Node<E>> inParent;      // this node's place in parent.children
        private LinkedTree<E> owner;                                // null after removal

        Node(E element, Node<E> parent, LinkedTree<E> owner) {
            this.element = element;
            this.parent = parent;
            this.owner = owner;
        }

        @Override
        public E getElement() {
            if (owner == null) {
                throw new IllegalStateException("this position is no longer valid");
            }
            return element;
        }
    }

    private Node<E> root;
    private int size;

    public LinkedTree() {
        root = null;
        size = 0;
    }

    // ------------------------------------------------------------ helpers

    @SuppressWarnings("unchecked")
    private Node<E> validate(Position<E> p) {
        if (!(p instanceof Node) || ((Node<E>) p).owner != this) {
            throw new IllegalArgumentException("not a valid position of this tree");
        }
        return (Node<E>) p;
    }

    /** A read-only view of a list of nodes as positions. */
    private static <E> Iterable<Position<E>> view(PositionalList<Node<E>> list) {
        return () -> new Iterator<Position<E>>() {
            private final Iterator<Node<E>> walk = list.iterator();

            @Override
            public boolean hasNext() {
                return walk.hasNext();
            }

            @Override
            public Position<E> next() {
                return walk.next();
            }
        };
    }

    /** Positions collected in a DynamicArray, as an Iterable. */
    private static <E> Iterable<Position<E>> view(DynamicArray<Position<E>> array) {
        return array;
    }

    // ------------------------------------------------------------ queries

    @Override
    public Position<E> root() {
        return root;
    }

    @Override
    public Position<E> parent(Position<E> p) {
        return validate(p).parent;
    }

    @Override
    public Iterable<Position<E>> children(Position<E> p) {
        return view(validate(p).children);
    }

    @Override
    public int numChildren(Position<E> p) {
        return validate(p).children.size();
    }

    @Override
    public boolean isInternal(Position<E> p) {
        return numChildren(p) > 0;
    }

    @Override
    public boolean isExternal(Position<E> p) {
        return numChildren(p) == 0;
    }

    @Override
    public boolean isRoot(Position<E> p) {
        return validate(p) == root;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /** True if p is a valid position of this tree (never throws). */
    public boolean contains(Position<E> p) {
        return p instanceof Node && ((Node<?>) p).owner == this;
    }

    @Override
    public int depth(Position<E> p) {
        int d = 0;
        for (Node<E> n = validate(p).parent; n != null; n = n.parent) {
            d++;
        }
        return d;
    }

    @Override
    public int height(Position<E> p) {
        // breadth-first, one level at a time: the number of levels below p is the height
        PositionalList<Node<E>> level = new LinkedPositionalList<>();
        level.addLast(validate(p));
        int h = -1;
        while (!level.isEmpty()) {
            h++;
            PositionalList<Node<E>> next = new LinkedPositionalList<>();
            for (Node<E> n : level) {
                for (Node<E> c : n.children) {
                    next.addLast(c);
                }
            }
            level = next;
        }
        return h;
    }

    // ------------------------------------------------------------ updates

    /** Adds the root of an empty tree. @throws IllegalStateException if it has a root */
    public Position<E> addRoot(E e) {
        if (root != null) {
            throw new IllegalStateException("the tree already has a root");
        }
        root = new Node<>(e, null, this);
        size = 1;
        return root;
    }

    /** Adds e as the last child of p and returns its position. */
    public Position<E> addChild(Position<E> p, E e) {
        Node<E> parent = validate(p);
        Node<E> child = new Node<>(e, parent, this);
        child.inParent = parent.children.addLast(child);
        size++;
        return child;
    }

    /** Replaces the element at p and returns the old element. */
    public E set(Position<E> p, E e) {
        Node<E> n = validate(p);
        E old = n.element;
        n.element = e;
        return old;
    }

    /**
     * Removes p, which must have at most one child; that child takes p's place.
     * @throws IllegalArgumentException if p has two or more children
     */
    public E remove(Position<E> p) {
        Node<E> n = validate(p);
        if (n.children.size() > 1) {
            throw new IllegalArgumentException("cannot remove a position with 2+ children");
        }
        Node<E> child = n.children.isEmpty() ? null : n.children.first().getElement();
        if (n == root) {
            root = child;
            if (child != null) {
                child.parent = null;
                child.inParent = null;
            }
        } else if (child == null) {
            n.parent.children.remove(n.inParent);
        } else {
            n.parent.children.set(n.inParent, child);      // the child takes p's place
            child.inParent = n.inParent;
            child.parent = n.parent;
        }
        size--;
        E old = n.element;
        n.element = null;
        n.parent = null;
        n.inParent = null;
        n.owner = null;                                    // p is not valid any more
        return old;
    }

    // -------------------------------------------------------- traversals (no recursion)

    @Override
    public Iterator<E> iterator() {
        Iterator<Position<E>> walk = positions().iterator();
        return new Iterator<E>() {
            @Override
            public boolean hasNext() {
                return walk.hasNext();
            }

            @Override
            public E next() {
                return walk.next().getElement();
            }
        };
    }

    @Override
    public Iterable<Position<E>> positions() {
        // lazy preorder with an explicit stack: children are pushed last-to-first
        return () -> new Iterator<Position<E>>() {
            private final DynamicArray<Node<E>> stack = new DynamicArray<>();

            {
                if (root != null) {
                    stack.addLast(root);
                }
            }

            @Override
            public boolean hasNext() {
                return !stack.isEmpty();
            }

            @Override
            public Position<E> next() {
                if (stack.isEmpty()) {
                    throw new NoSuchElementException();
                }
                Node<E> n = stack.remove(stack.size() - 1);
                PositionalList<Node<E>> kids = n.children;
                for (Position<Node<E>> c = kids.last(); c != null; c = kids.before(c)) {
                    stack.addLast(c.getElement());
                }
                return n;
            }
        };
    }

    @Override
    public Iterable<Position<E>> postorder() {
        // root-first walk that visits children right-to-left, written backwards = postorder
        DynamicArray<Node<E>> stack = new DynamicArray<>();
        DynamicArray<Position<E>> reversed = new DynamicArray<>();
        if (root != null) {
            stack.addLast(root);
        }
        while (!stack.isEmpty()) {
            Node<E> n = stack.remove(stack.size() - 1);
            reversed.addLast(n);
            for (Node<E> c : n.children) {
                stack.addLast(c);
            }
        }
        DynamicArray<Position<E>> result = new DynamicArray<>();
        for (int k = reversed.size() - 1; k >= 0; k--) {
            result.addLast(reversed.get(k));
        }
        return view(result);
    }

    @Override
    public Iterable<Position<E>> breadthFirst() {
        // lazy, with a queue (a positional list: add at the end, take from the front)
        return () -> new Iterator<Position<E>>() {
            private final PositionalList<Node<E>> queue = new LinkedPositionalList<>();

            {
                if (root != null) {
                    queue.addLast(root);
                }
            }

            @Override
            public boolean hasNext() {
                return !queue.isEmpty();
            }

            @Override
            public Position<E> next() {
                if (queue.isEmpty()) {
                    throw new NoSuchElementException();
                }
                Node<E> n = queue.remove(queue.first());
                for (Node<E> c : n.children) {
                    queue.addLast(c);
                }
                return n;
            }
        };
    }
}
