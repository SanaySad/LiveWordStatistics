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
        HeapTree candidatesHeap;

        OrderIterator() {
            candidatesHeap = new HeapTree();
            if(heap.size() > 0){
                candidatesHeap.add(heap.data.get(0));
            }
        }

        @Override
        public boolean hasNext() {
            if(candidatesHeap.size() > 0) return true;
            else return false;
        }

        @Override
        public WordCount next() {
            if(!hasNext()) throw new NoSuchElementException("no more elements");
            Entry entry = candidatesHeap.data.get(0);
            WordCount wordCount = new WordCount(entry.text, entry.count);
            candidatesHeap.remove(0);

            int leftChildIndex = 2 * entry.heapIndex + 1;
            int rightChildIndex = 2 * entry.heapIndex + 2;

            if(leftChildIndex < heap.size()){
                candidatesHeap.add(heap.data.get(leftChildIndex));
            }
            if(rightChildIndex < heap.size()){
                candidatesHeap.add(heap.data.get(rightChildIndex));
            }

            return wordCount;
        }
    }

    private class HeapTree{
        private DynamicArray<Entry> data;
        public HeapTree(){
            data = new DynamicArray<>();
        }
        public void add(Entry entry){
            data.addLast(entry);
            entry.heapIndex = data.size() - 1;
            upHeap(data.size() - 1);
        }
        public void upHeap(int index){
            while(index > 0){
                int parentIndex = (index - 1) / 2;
                if(data.get(index).count < data.get(parentIndex).count) break;
                else if(data.get(index).count == data.get(parentIndex).count && isPriorAlphabetically(data.get(index).text, data.get(parentIndex).text)) break;
                swap(index, parentIndex);
                index = parentIndex;
            }
        }
        public void downHeap(int index){
            int size = data.size();
            while(2 * index + 1 < size){
                int leftChildIndex = 2 * index + 1;
                int rightChildIndex = 2 * index + 2;
                int largestIndex = index;

                if(leftChildIndex < size && data.get(leftChildIndex).count > data.get(largestIndex).count){
                    largestIndex = leftChildIndex;
                }
                else if(leftChildIndex < size && data.get(leftChildIndex).count == data.get(largestIndex).count && isPriorAlphabetically(data.get(largestIndex).text, data.get(leftChildIndex).text)){
                    largestIndex = leftChildIndex;
                }
                if(rightChildIndex < size && data.get(rightChildIndex).count > data.get(largestIndex).count){
                    largestIndex = rightChildIndex;
                }
                else if(rightChildIndex < size && data.get(rightChildIndex).count == data.get(largestIndex).count && isPriorAlphabetically(data.get(largestIndex).text, data.get(rightChildIndex).text)){
                    largestIndex = rightChildIndex;
                }
                if(largestIndex == index) break;

                swap(index, largestIndex);
                index = largestIndex;
            }
        }
        private void swap(int index1, int index2){
            Entry temp = data.get(index1);
            data.set(index1, data.get(index2));
            data.set(index2, temp);
            data.get(index1).heapIndex = index1;
            data.get(index2).heapIndex = index2;
        }
        public void remove(int index){
            int lastIndex = data.size() - 1;
            if(index != lastIndex){
                swap(index, lastIndex);
                data.remove(lastIndex);

                if (index > 0 && data.get(index).count > data.get((int)(index - 1) / 2).count){
                    upHeap(index);
                }
                else
                    downHeap(index);
            }
            else{
                data.remove(lastIndex);
            }
        }
        public int size(){
            return data.size();
        }

        private boolean isPriorAlphabetically(String word1, String word2){
            for(int i =0; i < Math.min(word1.length(), word2.length()); i++){
                if(word1.charAt(i) < word2.charAt(i)) return true;
                else if(word1.charAt(i) > word2.charAt(i)) return false;
            }
            return true;
        }
    }
}
