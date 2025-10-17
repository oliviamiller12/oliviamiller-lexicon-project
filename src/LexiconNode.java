import java.util.Iterator;
import java.util.ArrayList;

/**
 * A node in the Lexicon trie data structure.
 * Each node represents a letter and keeps track of its children.
 * 
 * @author Olivia Miller
 * @version 2025/04/24
 */
public final class LexiconNode implements Iterable<LexiconNode> {

    /**
     * The character represented by this node.
     */
    private char letter;

    /**
     * Whether this node marks the end of a word.
     */
    private boolean isWord;

    /**
     * The children of this node, ordered alphabetically.
     */
    private ArrayList<LexiconNode> children;

    /**
     * Constructs a new LexiconNode.
     *
     * @param c    the character represented by this node
     * @param word whether this node marks the end of a word
     */
    public LexiconNode(char c, boolean word) {
        this.letter = c;
        this.isWord = word;
        this.children = new ArrayList<>();
    }

    /**
     * Determines if this node marks the end of a word.
     *
     * @return true if this node marks the end of a word, false otherwise
     */
    public boolean isWord() {
        return this.isWord;
    }

    /**
     * Returns the character represented by this node.
     *
     * @return the character represented by this node
     */
    public char letter() {
        return this.letter;
    }

    /**
     * Sets whether this node marks the end of a word.
     *
     * @param word true if this node marks the end of a word, false otherwise
     */
    public void setIsWord(boolean word) {
        this.isWord = word;
    }

    /**
     * Returns an iterator over the children of this node.
     *
     * @return an iterator over the children of this node
     */
    @Override
    public Iterator<LexiconNode> iterator() {
        return this.children.iterator();
    }

    /**
     * Determines if this node has any children.
     *
     * @return true if this node has children, false otherwise
     */
    public boolean hasChildren() {
        return !this.children.isEmpty();
    }

    /**
     * Returns the number of children this node has.
     *
     * @return the number of children this node has
     */
    public int numChildren() {
        return this.children.size();
    }

    /**
     * Adds a child to this node, maintaining alphabetical order.
     *
     * @param node the child to add
     */
    public void addChild(LexiconNode node) {
        int i;
        for (i = 0; i < this.children.size(); i++) {
            if (this.children.get(i).letter() >= node.letter()) {
                break;
            }
        }
        this.children.add(i, node);
    }

    /**
     * Returns an ArrayList of the characters corresponding with this
     * LexiconNode's children.
     *
     * @return The ArrayList of chars.
     */
    public ArrayList<Character> childChars() {
        ArrayList<Character> chars = new ArrayList<>();
        for (LexiconNode child : this) {
            chars.add(child.letter());
        }
        return chars;
    }

    /**
     * Returns the child node corresponding to the given character.
     *
     * @param c the character to look for
     * @return the child node, or null if no such child exists
     */
    public LexiconNode getChild(char c) {
        for (LexiconNode node : this) {
            if (node.letter() == c) {
                return node;
            }
        }
        return null;
    }

    /**
     * Removes the child node corresponding to the given character.
     *
     * @param c the character of the child to remove
     */
    public void removeChild(char c) {
        if (this.hasChildren()) {
            int i;
            for (i = 0; i < this.children.size(); i++) {
                if (this.children.get(i).letter() == c) {
                    break;
                }
            }
            if (i == this.children.size()) {
                System.out.println("Child does not exist.");
            } else {
                this.children.remove(i);
            }
        }
    }
}
