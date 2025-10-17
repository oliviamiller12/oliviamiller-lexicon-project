import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Scanner;
import java.util.Set;
import java.util.HashSet;

/**
 * An implementation of the Lexicon interface.
 * 
 * @author Olivia Miller
 * @version 2025/04/24
 */
public final class LexiconTrie implements Lexicon {

    /**
     * The root element of this LexiconTrie.
     */
    private LexiconNode root;

    /**
     * The number of words in the LexiconTrie.
     */
    private int numWords = 0;

    /**
     * Constructs a new lexicon with no words.
     */
    public LexiconTrie() {
       this.root = new LexiconNode(' ', false);
    }

    /**
     * Helper method which traces the path of the letters in a given word
     * through this LexiconTrie, adding nodes for any letters which are not
     * found.
     *
     * @param word The word to add to the LexiconTrie.
     * @param currentNode The node we are currently on.
     * @return true after the entire word has been added.
     */
    private boolean addLetters(String word, LexiconNode currentNode) {
        if (word.isEmpty()) {
            currentNode.setIsWord(true);
            return true;
        }
        if (currentNode.getChild(word.charAt(0)) == null) {
            LexiconNode newChild = new LexiconNode(word.charAt(0), false);
            currentNode.addChild(newChild);
        }
        LexiconNode nextLetter = currentNode.getChild(word.charAt(0));
        return addLetters(word.substring(1), nextLetter);
    }
    
    /**
     * Adds a word to the lexicon.
     *
     * @param word the word to add to the lexicon
     * @return true if the word was added, false if already present
     */
    @Override
    public boolean addWord(String word) {
        word = word.toLowerCase();
        if (this.containsWord(word)) {
            return false;
        }
        this.numWords++;
        return addLetters(word, this.root);
    }

    /**
     * Adds words from a file to the lexicon.
     *
     * @param filename the file to read words from
     * @return the number of words added, or -1 if file not found
     */
    @Override
    public int addWordsFromFile(String filename) {
        Scanner scan;
        int wordsAdded = 0;
        try {
            scan = new Scanner(new File(filename));
        } catch (FileNotFoundException e) {
            return -1;
        }
        while (scan.hasNextLine()) {
            addWord(scan.nextLine().toLowerCase());
            wordsAdded++;
        }
        scan.close();
        return wordsAdded;
    }

    /**
     * Helper method which traces the path of the letters in a given word
     * through this LexiconTrie, then traces back up to clean up unneeded nodes.
     *
     * @param word The word to remove from the LexiconTrie.
     * @param prevNode The previous node in the traversal.
     * @param currentNode The node we are currently on.
     */
    private void removeLetters(String word, LexiconNode prevNode,
                               LexiconNode currentNode) {
        if (word.isEmpty() && currentNode == null) {
            return;
        }
        if (word.isEmpty()) {
            removeLetters("", currentNode, null);
        } else {
            LexiconNode nextNode = currentNode.getChild(word.charAt(0));
            removeLetters(word.substring(1), currentNode, nextNode);
        }
        if (!currentNode.hasChildren() && !currentNode.isWord()) {
            prevNode.removeChild(currentNode.letter());
        }
    }

    /**
     * Removes a word from the lexicon.
     *
     * @param word the word to remove
     * @return true if the word was removed, false if not in lexicon
     */
    @Override
    public boolean removeWord(String word) {
        LexiconNode lastNode = traverseNodes(word, this.root);
        char lastChar = word.charAt(word.length() - 1);
        if (lastNode == null || lastNode.letter() != lastChar
                || !lastNode.isWord()) {
            return false;
        }
        lastNode.setIsWord(false);
        removeLetters(word, null, this.root);
        this.numWords--;
        return true;
    }

    /**
     * Returns the number of words in the lexicon.
     *
     * @return the number of words in the lexicon
     */
    @Override
    public int numWords() {
        return this.numWords;
    }

    /**
     * Helper method which traces the path of the letters in a given word or
     * prefix through this LexiconTrie.
     *
     * @param word The given word or prefix
     * @param currentNode The node we are currently on.
     * @return The last LexiconNode found (null if word or prefix not in this
     * trie)
     */
    private LexiconNode traverseNodes(String word, LexiconNode currentNode) {
        if (word.isEmpty() || currentNode == null) {
            return currentNode;
        }
        LexiconNode nextLetter = currentNode.getChild(word.charAt(0));
        return traverseNodes(word.substring(1), nextLetter);
    }

    /**
     * Checks if a word is in the lexicon.
     *
     * @param word the word to check
     * @return true if the word is in the lexicon, false otherwise
     */
    @Override
    public boolean containsWord(String word) {
        LexiconNode lastNode = traverseNodes(word, this.root);
        return lastNode != null && lastNode.isWord();
    }

    /**
     * Checks if a prefix is in the lexicon.
     *
     * @param prefix the prefix to check
     * @return true if the prefix is in the lexicon, false otherwise
     */
    @Override
    public boolean containsPrefix(String prefix) {
        LexiconNode lastNode = traverseNodes(prefix, this.root);
        return lastNode != null;
    }

    /**
     * Helper method which builds an ArrayList of all the words present in this
     * LexiconTrie.
     *
     * @param current The current node in the traversal.
     * @param prefix All letters traced through so far.
     * @param words The list of all words in the LexiconTrie.
     */
    private void listWords(LexiconNode current, String prefix,
                           ArrayList<String> words) {
        if (current.isWord()) {
            words.add(prefix);
        }
        if (!current.hasChildren()) {
            return;
        }
        for (char c : current.childChars()) {
            listWords(current.getChild(c), prefix + c, words);
        }
    }

    /**
     * Returns an iterator over the words in the lexicon.
     *
     * @return an iterator over the words in the lexicon
     */
    @Override
    public Iterator<String> iterator() {
        ArrayList<String> words = new ArrayList<>();
        listWords(this.root, "", words);
        return words.iterator();
    }

    /**
     * Traverses the LexiconTrie to find words within the edit distance of the
     * given target word.
     *
     * @param target The target word to suggest corrections for.
     * @param maxDistance The maximum edit distance allowed.
     * @param prefix All the letters from the root to the current node.
     * @param suggestions The list of suggested correction words.
     * @param current The current LexiconNode in the traversal.
     */
    private void getSuggestions(String target, int maxDistance,
                                       String prefix, Set<String> suggestions,
                                       LexiconNode current) {
        if (maxDistance < 0) {
            return;
        }
        if (prefix.length() == target.length()) {
            if (current.isWord()) {
                suggestions.add(prefix);
            }
            return;
        }
        for (char c : current.childChars()) {
            if (c == target.charAt(prefix.length())) {
                getSuggestions(target, maxDistance, prefix + c,
                        suggestions, current.getChild(c));
            } else {
                getSuggestions(target, maxDistance - 1,
                        prefix + c, suggestions, current.getChild(c));
            }
        }
    }

    /**
     * Suggests corrections for a word based on edit distance.
     *
     * @param target      the target word to suggest corrections for
     * @param maxDistance the maximum edit distance allowed
     * @return a set of suggested corrections
     */
    @Override
    public Set<String> suggestCorrections(String target, int maxDistance) {
        Set<String> suggestions = new HashSet<>();
        getSuggestions(target, maxDistance, "", suggestions, this.root);
        return suggestions;
    }

    /**
     * Traverses the LexiconTrie to find words which match the given regular
     * expression pattern.
     *
     * @param pattern The given regex pattern to match.
     * @param prefix All letters from the root to the current node.
     * @param matches The list of matching words.
     * @param current The current LexiconNode in the traversal.
     */
    public void findMatches(String pattern, String prefix, Set<String> matches,
                            LexiconNode current) {
        if (pattern.isEmpty()) {
            if (current.isWord()) {
                matches.add(prefix);
            }
            return;
        } else if (pattern.length() == 1 && pattern.charAt(0) == '*'
                && !current.hasChildren()) {
            matches.add(prefix);
        }
        for (char c : current.childChars()) {
            if (c == pattern.charAt(0)) {
                findMatches(pattern.substring(1), prefix + c,
                        matches, current.getChild(c));
            } else if (pattern.charAt(0) == '_') {
                findMatches(pattern.substring(1), prefix + c,
                        matches, current.getChild(c));
            } else if (pattern.charAt(0) == '*') {
                findMatches(pattern, prefix + c, matches, current.getChild(c));
                findMatches(pattern.substring(1), prefix,
                        matches, current);
            } else if (pattern.charAt(0) == '?') {
                findMatches(pattern.substring(1), prefix + c,
                        matches, current.getChild(c));
                findMatches(pattern.substring(1), prefix, matches, current);
            }
        }
    }

    /**
     * Matches words against a regular expression pattern.
     *
     * @param pattern the regex pattern to match
     * @return a set of words that match the pattern
     */
    @Override
    public Set<String> matchRegex(String pattern) {
        Set<String> matches = new HashSet<>();
        findMatches(pattern, "", matches, this.root);
        return matches;
    }
}
