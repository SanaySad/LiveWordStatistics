package stats;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * YOUR CLASS: the words of the document and how many times each one is used.
 * The exact behaviour and the time target of every method are written in WordStats.
 */
public class LiveWordStats implements WordStats {

    // TODO: your own fields, nested classes and private helper methods (no java.util collections). 
    private class Node{
        private char character;
        private Entry entry;
        private Node[] children;


        public Node(char letter){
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


    public LiveWordStats() {
        size = 0;
        total = 0;
        root = new Node(null);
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
                    //sort heap
                }
                else{
                    Entry newEntry = new Entry(word);
                    node.entry = newEntry;
                    size++;
                    //add andd sort heap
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
        index = indexOf(letter);
        if(node.children[index] == null)
            throw new NoSuchElementException("doesn't exist");

        node = node.children[index];
            
        if(i == word.length() - 1){
            if(node.entry == null)
                throw new NoSuchElementException("doesn't exist");

            node.entry.count--;
            if(node.entry.count == 0){
                //remove from heap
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
            index = indexOf(letter);
            if(node.children[index]== null)
                return 0;

            node = node.children[index];
            
            if(i == word.length() - 1){
                if(node.entry == null)
                    return 0;

                return node.entry.count;
            } 

        }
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
}
