import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import itsc2214.*;

/**
 * Uses an AVL tree to store words from a file.
 * The tree is a balanced BST for fast searching.
 */
public class AutoComplete extends AVLTree<String> {

    // number of words loaded from the file
    private int wordCount = 0;

    /**
     * Constructor. Loads the file and inserts words into the AVL tree.
     * If the file is missing, the tree stays empty.
     *
     * @param filename name of the word file
     */
    public AutoComplete(String filename)
    {
        // call the superclass constructor
        super();

        // load the contents of the file
        try {
            Scanner sc = new Scanner(new File(filename));
            while (sc.hasNext()) {
                String word = sc.next().trim();
                if (!word.isEmpty()) {
                    add(word);
                    wordCount++;
                }
            }
            sc.close();
        } catch (FileNotFoundException e) {
            // catch a FileNotFound exception and don't fail
            // (leave the tree empty and wordCount = 0)
        }
    }

    /**
     * Returns number of words loaded from the file.
     *
     * @return number of words in the tree
     */
    public int numWords()
    {
        return wordCount;
    }

    /**
     * Checks if w exists in the tree.
     *
     * @param w word to check
     * @return true if w is in the tree, false otherwise
     */
    public boolean validSpelling(String w)
    {
        return contains(w);
    }

    /**
     * Given a list of words that share a prefix, build a map from the
     * next letter after the prefix to how many words have that letter.
     *
     * @param list   list of words (usually from autocomplete)
     * @param prefix common prefix
     * @return map of next letter -> count
     */
    public HashMap<Character, Integer> possibleNextLetter(
            ArrayList<String> list, String prefix)
    {
        HashMap<Character, Integer> map = new HashMap<Character, Integer>();
        int n = prefix.length();

        for (String w : list) {
            if (w.length() > n && w.startsWith(prefix)) {
                char next = w.charAt(n);
                Integer count = map.get(next);
                if (count == null) {
                    map.put(next, 1);
                } else {
                    map.put(next, count + 1);
                }
            }
        }

        return map;
    }

    /**
     * Returns a list of words that start with the given prefix.
     * Results are sorted in increasing order of word length.
     * If limit is negative, all results are returned.
     *
     * @param pre   prefix to search for
     * @param limit maximum number of words to return; negative means no limit
     * @return list of matching words
     */
    public ArrayList<String> autocomplete(String pre, int limit)
    {
        ArrayList<String> results = new ArrayList<String>();

        // call the recursive version below
        autocomplete(getRoot(), pre, results);

        // sort the results in increasing order of word length
        Collections.sort(results, new Comparator<String>() {
            public int compare(String a, String b) {
                return a.length() - b.length();
            }
        });

        // return only the first 'limit' results
        if (limit < 0 || limit >= results.size()) {
            return results;
        }

        return new ArrayList<String>(results.subList(0, limit));
    }

    /**
     * Recursive traversal of the tree looking for words that start with pre,
     * accumulating them in lst.
     *
     * @param node current AVL node
     * @param pre  prefix we are matching
     * @param lst  list to store matches
     */
    private void autocomplete(AVLNode<String> node, String pre,
        ArrayList<String> lst)
    {
        if (node == null) {
            return;
        }

        String value = node.getValue();
        int cmp = pre.compareTo(value);

        // Look on the left side if prefix is <= this value
        if (cmp <= 0) {
            autocomplete(node.getLeft(), pre, lst);
        }

        // If this value starts with the prefix, add it
        if (value.startsWith(pre)) {
            lst.add(value);
        }

        // Look on the right side if prefix is >= this value,
        // or if we matched here (because longer words may be there)
        if (cmp >= 0 || value.startsWith(pre)) {
            autocomplete(node.getRight(), pre, lst);
        }
    }
}
