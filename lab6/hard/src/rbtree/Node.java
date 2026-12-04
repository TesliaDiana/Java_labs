package rbtree;

public class Node {
    int data;
    Color color;
    Node left;
    Node right;
    Node parent;

    public Node() {
        this.data = 0;
        this.color = Color.BLACK;
        this.left = this;
        this.right = this;
        this.parent = this;
    }

    public Node(int data, Node nil) {
        this.data = data;
        this.color = Color.RED;
        this.left = nil;
        this.right = nil;
        this.parent = nil;
    }
}
