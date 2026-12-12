package stats;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import ds.DynamicArray;

/**
 * YOUR CLASS: the words of the document and how many times each one is used.
 * The exact behaviour and the time target of every method are written in WordStats.
 */
public class LiveWordStats implements WordStats {

    // TODO: your own fields, nested classes and private helper methods (no java.util collections). 
    private class Node{
        private Character character;
        private Entry entry;
        private Node[] children;


        public Node(Character letter){
            character = letter;
            children = new Node[36];
            entry = null;
        }

    }
    private class Entry{
        private int count;
        private String text;
        private int heapIndex;

        public Entry(String word){
            count = 1;
            heapIndex = -1;
            text = word;
        }

    }

    private int size;
    private int total;
    private Node root;
    private HeapTree heap;

    public LiveWordStats() {
        size = 0;
        total = 0;
        root = new Node(null);
        heap = new HeapTree();
    }
    //-----------------------helper method-----------------
    private int indexOf(char c) {
        if (c >= '0' && c <= '9') {
            return c - '0';          // '0' -> 0 ... '9' -> 9
        }
        return c - 'a' + 10;         // 'a' -> 10 ... 'z' -> 35
    }

    private void isValid(String word) {
        if (word == null || word.isEmpty()) 
            throw new IllegalArgumentException("invalid word");
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9');
            if (!ok) {
                throw new IllegalArgumentException("invalid word");
            }
        }
    }



    @Override
    public void add(String word) {
        isValid(word);
        Node node = root;
        int index;

        for(int i = 0; i < word.length(); i++ ){
            char letter = word.charAt(i);
            index = indexOf(letter);
            if(node.children[index] == null){
                Node newNode = new Node(letter);
                node.children[index] = newNode;
                node = newNode;
            }
            else{
                node = node.children[index] ;
            }

            if(i == word.length() - 1){
                if(node.entry != null){
                    node.entry.count++;
                    heap.upHeap(node.entry.heapIndex);
                }
                else{
                    Entry newEntry = new Entry(word);
                    node.entry = newEntry;
                    heap.add(newEntry);
                    size++;
                }
            }
            
        }

        total++;

    }

    @Override
    public void remove(String word) {
      isValid(word);
      Node node = root;
      for(int i = 0; i < word.length(); i++){

        char letter = word.charAt(i);
        int index = indexOf(letter);
        if(node.children[index] == null)
            throw new NoSuchElementException("doesn't exist");

        node = node.children[index];
            
        if(i == word.length() - 1){
            if(node.entry == null)
                throw new NoSuchElementException("doesn't exist");

            node.entry.count--;
            heap.downHeap(node.entry.heapIndex);
            if(node.entry.count == 0){
                heap.remove(node.entry.heapIndex);
                node.entry = null;
                size--;
            }
            total--;
        }

      }
    }

    @Override
    public int count(String word) {
        isValid(word);
        Node node = root;
        for(int i = 0; i < word.length(); i++ ){
            char letter = word.charAt(i);
            int index = indexOf(letter);
            if(node.children[index]== null)
                break;

            node = node.children[index];
            
            if(i == word.length() - 1){
                if(node.entry == null)
                    break;

                return node.entry.count;
            } 
        }
        return 0;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public int total() {
        return total;
    }

    @Override
    public Iterator<WordCount> iterator() {
        return new OrderIterator();
    }

    // ------------------------------------------------------------ the list in order

    /**
     * Gives the words in the order of the list, one row for each call of next().
     * It only reads the structure; it never changes it.
     */
    private class OrderIterator implements Iterator<WordCount> {

        OrderIterator() {
            // TODO: initialise your fields
        }

        @Override
        public boolean hasNext() {
            // TODO
            throw new UnsupportedOperationException("not implemented yet");
        }

        @Override
        public WordCount next() {
            // TODO
            throw new UnsupportedOperationException("not implemented yet");
        }
    }

    private class HeapTree{
        private DynamicArray<Entry> heap;
        public HeapTree(){
            heap = new DynamicArray<>();
        }
        public void add(Entry entry){
            heap.addLast(entry);
            entry.heapIndex = heap.size() - 1;
            upHeap(heap.size() - 1);
        }
        public void upHeap(int index){
            while(index > 0){
                int parentIndex = (index - 1) / 2;
                if(heap.get(index).count <= heap.get(parentIndex).count) break;
                swap(index, parentIndex);
                index = parentIndex;
            }
        }
        public void downHeap(int index){
            int size = heap.size();
            while(2 * index + 1 < size){
                int leftChildIndex = 2 * index + 1;
                int rightChildIndex = 2 * index + 2;
                int largestIndex = index;

                if(leftChildIndex < size && heap.get(leftChildIndex).count > heap.get(largestIndex).count){
                    largestIndex = leftChildIndex;
                }
                if(rightChildIndex < size && heap.get(rightChildIndex).count > heap.get(largestIndex).count){
                    largestIndex = rightChildIndex;
                }
                if(largestIndex == index) break;
                swap(index, largestIndex);
                index = largestIndex;
            }
        }
        private void swap(int index1, int index2){
            Entry temp = heap.get(index1);
            heap.set(index1, heap.get(index2));
            heap.set(index2, temp);
            heap.get(index1).heapIndex = index1;
            heap.get(index2).heapIndex = index2;
        }
        public void remove(int index){
            int lastIndex = heap.size() - 1;
            if(index != lastIndex){
                swap(index, lastIndex);
                heap.remove(lastIndex);
                downHeap(index);
            }
            else{
                heap.remove(lastIndex);
            }
        }
        public int size(){
            return heap.size();
        }
    }
}
