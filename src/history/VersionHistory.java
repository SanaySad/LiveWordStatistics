package history;

import ds.DynamicArray;
import ds.LinkedPositionalList;
import ds.LinkedTree;
import ds.Position;
import ds.PositionalList;
import editor.Editor;

import java.util.Iterator;

/**
 * Version history of a document (see the History interface for the exact rules).
 * The versions must be kept in your ds.LinkedTree. You may also use DynamicArray and
 * LinkedPositionalList; java.util collections are not allowed in this class.
 */
public class VersionHistory implements History {

    /** What the tree stores for one version. It is also the Version object handed out. */
    private static class Entry implements Version {
        final int id;
        Edit edit;                         // null for the first version
        final int level;                   // depth when made; depth = level - root level
        Position<Entry> pos;               // this version's position in the tree
        Position<Entry> inTime;            // this version's position in the byTime list
        Entry redo;                        // branch redo() follows; null = newest branch
        VersionHistory owner;              // null after the version is removed

        Entry(int id, Edit edit, int level, VersionHistory owner) {
            this.id = id;
            this.edit = edit;
            this.level = level;
            this.owner = owner;
        }

        @Override
        public int id() {
            return id;
        }

        @Override
        public Edit edit() {
            return edit;
        }

        @Override
        public String toString() {
            return "v" + id;
        }
    }

    private final LinkedTree<Entry> tree = new LinkedTree<>();
    private final PositionalList<Entry> byTime = new LinkedPositionalList<>(); // oldest 1st
    private Entry current;
    private int nextId = 1;
    private int limit = 1000;

    public VersionHistory() {
        Entry e = new Entry(nextId++, null, 0, this);
        e.pos = tree.addRoot(e);
        e.inTime = byTime.addLast(e);
        current = e;
    }

    // ------------------------------------------------------------ helpers

    private Entry validate(Version v) {
        if (!(v instanceof Entry) || ((Entry) v).owner != this) {
            throw new IllegalArgumentException("not a version kept in this history: " + v);
        }
        return (Entry) v;
    }

    private Entry root() {
        return tree.root().getElement();
    }

    /** The base of e, or null for the first version. */
    private Entry baseOf(Entry e) {
        Position<Entry> p = tree.parent(e.pos);
        return p == null ? null : p.getElement();
    }

    /** A view of tree positions as versions. */
    private static Iterable<Version> versions(Iterable<Position<Entry>> positions) {
        return () -> new Iterator<Version>() {
            private final Iterator<Position<Entry>> walk = positions.iterator();

            @Override
            public boolean hasNext() {
                return walk.hasNext();
            }

            @Override
            public Version next() {
                return walk.next().getElement();
            }
        };
    }

    /** The branch redo() would follow from e, or null. */
    private Entry redoTarget(Entry e) {
        if (e.redo != null) {
            return e.redo;
        }
        Entry newest = null;
        for (Position<Entry> c : tree.children(e.pos)) {
            newest = c.getElement();               // the last child is the newest
        }
        return newest;
    }

    private boolean removable(Entry e) {
        return e != current
            && (tree.isExternal(e.pos)
                || (tree.isRoot(e.pos) && tree.numChildren(e.pos) == 1));
    }

    /** Removes old versions until size() <= limit. */
    private void prune() {
        while (tree.size() > limit) {
            Entry victim = null;
            for (Entry e : byTime) {               // oldest first
                if (removable(e)) {
                    victim = e;
                    break;
                }
            }
            removeVersion(victim);
        }
    }

    private void removeVersion(Entry e) {
        Entry base = baseOf(e);
        if (base == null) {                  // first version: its only branch becomes first
            Entry next = tree.children(e.pos).iterator().next().getElement();
            next.edit = null;
        } else if (base.redo == e) {
            base.redo = null;
        }
        tree.remove(e.pos);                        // a leaf, or the root with one child
        byTime.remove(e.inTime);
        e.owner = null;
        e.redo = null;
    }

    // ------------------------------------------------------------ looking at the history

    @Override
    public Version first() {
        return root();
    }

    @Override
    public Version current() {
        return current;
    }

    @Override
    public Version base(Version v) {
        return baseOf(validate(v));
    }

    @Override
    public Iterable<Version> branches(Version v) {
        return versions(tree.children(validate(v).pos));
    }

    @Override
    public int branchCount(Version v) {
        return tree.numChildren(validate(v).pos);
    }

    @Override
    public Iterable<Version> byTime() {
        return () -> new Iterator<Version>() {
            private final Iterator<Entry> walk = byTime.iterator();

            @Override
            public boolean hasNext() {
                return walk.hasNext();
            }

            @Override
            public Version next() {
                return walk.next();
            }
        };
    }

    @Override
    public int size() {
        return tree.size();
    }

    @Override
    public int depth(Version v) {
        return validate(v).level - root().level;   // O(1); tree.depth would be O(depth)
    }

    @Override
    public Version commonBase(Version a, Version b) {
        Entry x = validate(a);
        Entry y = validate(b);
        while (x.level > y.level) {
            x = baseOf(x);
        }
        while (y.level > x.level) {
            y = baseOf(y);
        }
        while (x != y) {                           // same depth: climb together
            x = baseOf(x);
            y = baseOf(y);
        }
        return x;
    }

    // ------------------------------------------------------------ changing the history

    @Override
    public Version record(Edit e) {
        if (e == null) {
            throw new IllegalArgumentException("edit is null");
        }
        Entry n = new Entry(nextId++, e, current.level + 1, this);
        n.pos = tree.addChild(current.pos, n);
        n.inTime = byTime.addLast(n);
        current.redo = n;
        current = n;
        prune();
        return n;
    }

    @Override
    public boolean canUndo() {
        return !tree.isRoot(current.pos);
    }

    @Override
    public boolean canRedo() {
        return tree.isInternal(current.pos);
    }

    @Override
    public void undo(Editor editor) {
        Entry base = baseOf(current);
        if (base == null) {
            return;
        }
        current.edit.revert(editor);
        base.redo = current;                       // redo comes back here
        current = base;
    }

    @Override
    public void redo(Editor editor) {
        Entry next = redoTarget(current);
        if (next == null) {
            return;
        }
        next.edit.apply(editor);
        current.redo = next;
        current = next;
    }

    @Override
    public void goTo(Version target, Editor editor) {
        Entry t = validate(target);
        Entry meet = (Entry) commonBase(current, t);
        while (current != meet) {                  // up: undo to the common base
            undo(editor);
        }
        DynamicArray<Entry> down = new DynamicArray<>();    // used as a stack
        for (Entry n = t; n != meet; n = baseOf(n)) {
            down.addLast(n);
        }
        while (!down.isEmpty()) {                  // down: redo, nearest to meet first
            Entry n = down.remove(down.size() - 1);
            n.edit.apply(editor);
            baseOf(n).redo = n;
            current = n;
        }
    }

    @Override
    public int limit() {
        return limit;
    }

    @Override
    public void setLimit(int k) {
        if (k < 2) {
            throw new IllegalArgumentException("the limit must be at least 2");
        }
        limit = k;
        prune();
    }

    // ------------------------------------------------------------ optional part

    @Override
    public String describe() {
        // preorder with an explicit stack; a marker ")" closes the branches of a version
        StringBuilder sb = new StringBuilder();
        DynamicArray<Object> stack = new DynamicArray<>();
        stack.addLast(tree.root());
        while (!stack.isEmpty()) {
            Object top = stack.remove(stack.size() - 1);
            if (top instanceof String) {           // ")" or ", "
                sb.append((String) top);
                continue;
            }
            @SuppressWarnings("unchecked")
            Position<Entry> p = (Position<Entry>) top;
            sb.append(p.getElement().id);
            if (tree.isInternal(p)) {
                sb.append(" (");
                stack.addLast(")");
                DynamicArray<Position<Entry>> kids = new DynamicArray<>();
                for (Position<Entry> c : tree.children(p)) {
                    kids.addLast(c);
                }
                for (int k = kids.size() - 1; k >= 0; k--) {
                    stack.addLast(kids.get(k));
                    if (k > 0) {
                        stack.addLast(", ");
                    }
                }
            }
        }
        return sb.toString();
    }
}
