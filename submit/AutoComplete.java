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
        super();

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
            // do nothing; empty tree is acceptable
        }
    }

    /**
     * Returns the number of words that were loaded.
     *
     * @return number of words in the tree
     */
    public int numWords()
    {
        return wordCount;
    }

    /**
     * Checks if a word is in the tree.
     *
     * @param w word to check
     * @return true if found, false otherwise
     */
    public boolean validSpelling(String w)
    {
        return contains(w);
    }

    /**
     * Builds a map linking the next possible letter after the prefix
     * to the number of words that use that letter.
     *
     * @param list list of autocomplete results
     * @param prefix the prefix checked
     * @return HashMap of next letter -> count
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
     * Returns words that start with the given prefix.
     * Results are sorted by increasing word length.
     *
     * @param pre prefix to search for
     * @param limit maximum number of words; negative returns all
     * @return list of matching words
     */
    public ArrayList<String> autocomplete(String pre, int limit)
    {
        ArrayList<String> results = new ArrayList<String>();

        // call the recursive helper using the tree root
        autocomplete(getRoot(), pre, results);

        // sort by word length (shortest first)
        Collections.sort(results, new Comparator<String>() {
            public int compare(String a, String b) {
                return a.length() - b.length();
            }
        });

        if (limit < 0 || limit >= results.size()) {
            return results;
        }

        return new ArrayList<String>(results.subList(0, limit));
    }

    /**
     * Recursive helper that traverses the AVL tree and collects
     * words that start with the prefix.
     *
     * @param node current tree node
     * @param pre prefix being checked
     * @param lst list where matches are stored
     */
    private void autocomplete(Node<String> node, String pre,
        ArrayList<String> lst)
    {
        if (node == null) {
            return;
        }

        String value = node.getValue();
        int cmp = pre.compareTo(value);

        if (cmp <= 0) {
            autocomplete(node.getLeft(), pre, lst);
        }

        if (value.startsWith(pre)) {
            lst.add(value);
        }

        if (cmp >= 0 || value.startsWith(pre)) {
            autocomplete(node.getRight(), pre, lst);
        }
    }
}
