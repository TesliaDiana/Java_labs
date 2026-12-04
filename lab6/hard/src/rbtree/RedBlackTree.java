package rbtree;

import java.util.ArrayList;
import java.util.List;

public class RedBlackTree {
    private final Node nil;
    private Node root;

    public RedBlackTree() {
        this.nil = new Node();
        this.root = this.nil;
    }

    public boolean isEmpty() {
        return root == nil;
    }

    public void clear() {
        root = nil;
    }

    public boolean contains(int key) {
        return searchNode(key) != nil;
    }

    private Node searchNode(int key) {
        Node current = root;
        while (current != nil) {
            if (key == current.data) {
                return current;
            } else if (key < current.data) {
                current = current.left;
            } else {
                current = current.right;
            }
        }
        return nil;
    }

    private void leftRotate(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != nil) {
            y.left.parent = x;
        }
        y.parent = x.parent;
        if (x.parent == nil) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }
        y.left = x;
        x.parent = y;
    }

    private void rightRotate(Node y) {
        Node x = y.left;
        y.left = x.right;
        if (x.right != nil) {
            x.right.parent = y;
        }
        x.parent = y.parent;
        if (y.parent == nil) {
            root = x;
        } else if (y == y.parent.right) {
            y.parent.right = x;
        } else {
            y.parent.left = x;
        }
        x.right = y;
        y.parent = x;
    }

    public boolean insert(int key) {
        Node parent = nil;
        Node current = root;

        while (current != nil) {
            parent = current;
            if (key == current.data) {
                return false; // Duplicate values are not inserted
            } else if (key < current.data) {
                current = current.left;
            } else {
                current = current.right;
            }
        }

        Node newNode = new Node(key, nil);
        newNode.parent = parent;

        if (parent == nil) {
            root = newNode;
        } else if (newNode.data < parent.data) {
            parent.left = newNode;
        } else {
            parent.right = newNode;
        }

        insertFixup(newNode);
        return true;
    }

    private void insertFixup(Node z) {
        while (z.parent.color == Color.RED) {
            if (z.parent == z.parent.parent.left) {
                Node uncle = z.parent.parent.right;
                if (uncle.color == Color.RED) {
                    // Case 1: Uncle is RED -> recolor
                    z.parent.color = Color.BLACK;
                    uncle.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {
                        // Case 2: Triangle formation -> left rotate
                        z = z.parent;
                        leftRotate(z);
                    }
                    // Case 3: Line formation -> recolor and right rotate
                    z.parent.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    rightRotate(z.parent.parent);
                }
            } else {
                Node uncle = z.parent.parent.left;
                if (uncle.color == Color.RED) {
                    // Case 1 (mirror): Uncle is RED -> recolor
                    z.parent.color = Color.BLACK;
                    uncle.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        // Case 2 (mirror): Triangle formation -> right rotate
                        z = z.parent;
                        rightRotate(z);
                    }
                    // Case 3 (mirror): Line formation -> recolor and left rotate
                    z.parent.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    leftRotate(z.parent.parent);
                }
            }
        }
        root.color = Color.BLACK;
    }

    private void transplant(Node u, Node v) {
        if (u.parent == nil) {
            root = v;
        } else if (u == u.parent.left) {
            u.parent.left = v;
        } else {
            u.parent.right = v;
        }
        v.parent = u.parent;
    }

    private Node minimum(Node node) {
        while (node.left != nil) {
            node = node.left;
        }
        return node;
    }

    public boolean delete(int key) {
        Node z = searchNode(key);
        if (z == nil) {
            return false;
        }

        Node y = z;
        Color yOriginalColor = y.color;
        Node x;

        if (z.left == nil) {
            x = z.right;
            transplant(z, z.right);
        } else if (z.right == nil) {
            x = z.left;
            transplant(z, z.left);
        } else {
            y = minimum(z.right);
            yOriginalColor = y.color;
            x = y.right;
            if (y.parent == z) {
                x.parent = y;
            } else {
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color;
        }

        if (yOriginalColor == Color.BLACK) {
            deleteFixup(x);
        }
        nil.parent = nil;
        return true;
    }

    private void deleteFixup(Node x) {
        while (x != root && x.color == Color.BLACK) {
            if (x == x.parent.left) {
                Node sibling = x.parent.right;
                if (sibling.color == Color.RED) {
                    // Case 1: Sibling is RED
                    sibling.color = Color.BLACK;
                    x.parent.color = Color.RED;
                    leftRotate(x.parent);
                    sibling = x.parent.right;
                }
                if (sibling.left.color == Color.BLACK && sibling.right.color == Color.BLACK) {
                    // Case 2: Both sibling's children are BLACK
                    sibling.color = Color.RED;
                    x = x.parent;
                } else {
                    if (sibling.right.color == Color.BLACK) {
                        // Case 3: Sibling's right child is BLACK, left is RED
                        sibling.left.color = Color.BLACK;
                        sibling.color = Color.RED;
                        rightRotate(sibling);
                        sibling = x.parent.right;
                    }
                    // Case 4: Sibling's right child is RED
                    sibling.color = x.parent.color;
                    x.parent.color = Color.BLACK;
                    sibling.right.color = Color.BLACK;
                    leftRotate(x.parent);
                    x = root;
                }
            } else {
                Node sibling = x.parent.left;
                if (sibling.color == Color.RED) {
                    // Case 1 (mirror)
                    sibling.color = Color.BLACK;
                    x.parent.color = Color.RED;
                    rightRotate(x.parent);
                    sibling = x.parent.left;
                }
                if (sibling.right.color == Color.BLACK && sibling.left.color == Color.BLACK) {
                    // Case 2 (mirror)
                    sibling.color = Color.RED;
                    x = x.parent;
                } else {
                    if (sibling.left.color == Color.BLACK) {
                        // Case 3 (mirror)
                        sibling.right.color = Color.BLACK;
                        sibling.color = Color.RED;
                        leftRotate(sibling);
                        sibling = x.parent.left;
                    }
                    // Case 4 (mirror)
                    sibling.color = x.parent.color;
                    x.parent.color = Color.BLACK;
                    sibling.left.color = Color.BLACK;
                    rightRotate(x.parent);
                    x = root;
                }
            }
        }
        x.color = Color.BLACK;
    }

    public List<Integer> inOrder() {
        List<Integer> result = new ArrayList<>();
        inOrderHelper(root, result);
        return result;
    }

    private void inOrderHelper(Node node, List<Integer> result) {
        if (node == nil) {
            return;
        }
        inOrderHelper(node.left, result);
        result.add(node.data);
        inOrderHelper(node.right, result);
    }

    public List<Integer> preOrder() {
        List<Integer> result = new ArrayList<>();
        preOrderHelper(root, result);
        return result;
    }

    private void preOrderHelper(Node node, List<Integer> result) {
        if (node == nil) {
            return;
        }
        result.add(node.data);
        preOrderHelper(node.left, result);
        preOrderHelper(node.right, result);
    }

    public List<Integer> postOrder() {
        List<Integer> result = new ArrayList<>();
        postOrderHelper(root, result);
        return result;
    }

    private void postOrderHelper(Node node, List<Integer> result) {
        if (node == nil) {
            return;
        }
        postOrderHelper(node.left, result);
        postOrderHelper(node.right, result);
        result.add(node.data);
    }

    public void printTree() {
        if (root == nil) {
            System.out.println("(empty tree)");
            return;
        }
        printNode(root, "", true, "ROOT");
    }

    private void printNode(Node node, String prefix, boolean isTail, String branchLabel) {
        if (node == nil) {
            return;
        }
        String colorTag = (node.color == Color.RED) ? "R" : "B";
        System.out.println(prefix + (isTail ? "\\-- " : "|-- ") + branchLabel + ": " + node.data + "(" + colorTag + ")");

        boolean hasRight = node.right != nil;
        boolean hasLeft = node.left != nil;
        String childPrefix = prefix + (isTail ? "    " : "|   ");

        if (hasRight && hasLeft) {
            printNode(node.right, childPrefix, false, "R");
            printNode(node.left, childPrefix, true, "L");
        } else if (hasRight) {
            printNode(node.right, childPrefix, true, "R");
        } else if (hasLeft) {
            printNode(node.left, childPrefix, true, "L");
        }
    }

    public boolean isValidRedBlackTree() {
        if (root == nil) {
            return true;
        }
        if (root.color != Color.BLACK) {
            return false;
        }
        return checkSubtree(root, Long.MIN_VALUE, Long.MAX_VALUE) != -1;
    }

    private int checkSubtree(Node node, long min, long max) {
        if (node == nil) {
            return 1; // NIL leaf counts as 1 black node
        }
        if (node.data <= min || node.data >= max) {
            return -1; // BST invariant violated
        }
        if (node.color == Color.RED && (node.left.color == Color.RED || node.right.color == Color.RED)) {
            return -1; // Red-Red invariant violated
        }

        int leftBlackHeight = checkSubtree(node.left, min, node.data);
        int rightBlackHeight = checkSubtree(node.right, node.data, max);

        if (leftBlackHeight == -1 || rightBlackHeight == -1 || leftBlackHeight != rightBlackHeight) {
            return -1; // Black-height invariant violated
        }

        return leftBlackHeight + (node.color == Color.BLACK ? 1 : 0);
    }
}
