package rbtree;

import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        RedBlackTree tree = new RedBlackTree();
        boolean running = true;

        System.out.println("=== Red-Black Tree Console Application ===");

        while (running) {
            printMenu();
            System.out.print("Select an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleRandomArray(scanner, tree, false);
                    break;
                case "2":
                    handleRandomArray(scanner, tree, true);
                    break;
                case "3":
                    handleManualInsert(scanner, tree);
                    break;
                case "4":
                    handleDelete(scanner, tree);
                    break;
                case "5":
                    displayTreeState(tree);
                    break;
                case "6":
                    displayTraversals(tree);
                    break;
                case "7":
                    tree.clear();
                    System.out.println("Tree cleared.");
                    break;
                case "0":
                    running = false;
                    System.out.println("Exiting application.");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n--- Menu ---");
        System.out.println("1. Fill tree with random numbers (unsorted order)");
        System.out.println("2. Fill tree with random numbers (sorted ascending order)");
        System.out.println("3. Insert number(s) manually from keyboard");
        System.out.println("4. Delete a number from tree");
        System.out.println("5. Display tree & validate invariants");
        System.out.println("6. Show tree traversals (In-Order, Pre-Order, Post-Order)");
        System.out.println("7. Clear tree");
        System.out.println("0. Exit");
    }

    private static void handleRandomArray(Scanner scanner, RedBlackTree tree, boolean sorted) {
        System.out.print("Enter number of elements (e.g., 10): ");
        String input = scanner.nextLine().trim();
        int count;
        try {
            count = Integer.parseInt(input);
            if (count <= 0) {
                System.out.println("Count must be a positive integer.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid integer format.");
            return;
        }

        int[] numbers = generateUniqueRandomArray(count);
        if (sorted) {
            Arrays.sort(numbers);
        }

        tree.clear();
        System.out.println("Insertion order (" + (sorted ? "sorted ascending" : "random") + "): " + Arrays.toString(numbers));

        for (int num : numbers) {
            tree.insert(num);
        }

        displayTreeState(tree);
        displayTraversals(tree);
    }

    private static int[] generateUniqueRandomArray(int count) {
        Random random = new Random();
        int maxVal = Math.max(99, count * 5);
        int[] result = new int[count];
        boolean[] used = new boolean[maxVal + 1];
        int index = 0;

        while (index < count) {
            int value = random.nextInt(maxVal) + 1;
            if (!used[value]) {
                used[value] = true;
                result[index++] = value;
            }
        }
        return result;
    }

    private static void handleManualInsert(Scanner scanner, RedBlackTree tree) {
        System.out.print("Enter integer(s) separated by spaces: ");
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) {
            System.out.println("No input provided.");
            return;
        }

        String[] tokens = line.split("\\s+");
        for (String token : tokens) {
            try {
                int value = Integer.parseInt(token);
                boolean inserted = tree.insert(value);
                if (inserted) {
                    System.out.println("Inserted: " + value);
                } else {
                    System.out.println("Skipped duplicate: " + value);
                }
            } catch (NumberFormatException e) {
                System.out.println("Ignored invalid token: " + token);
            }
        }
        displayTreeState(tree);
    }

    private static void handleDelete(Scanner scanner, RedBlackTree tree) {
        if (tree.isEmpty()) {
            System.out.println("Tree is empty.");
            return;
        }
        System.out.print("Enter integer to delete: ");
        String input = scanner.nextLine().trim();
        try {
            int value = Integer.parseInt(input);
            boolean deleted = tree.delete(value);
            if (deleted) {
                System.out.println("Deleted: " + value);
                displayTreeState(tree);
            } else {
                System.out.println("Value not found: " + value);
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid integer format.");
        }
    }

    private static void displayTreeState(RedBlackTree tree) {
        System.out.println("\nTree structure (R = right child, L = left child, (R)/(B) = Red/Black):");
        tree.printTree();
        System.out.println("Red-Black invariants valid: " + tree.isValidRedBlackTree());
    }

    private static void displayTraversals(RedBlackTree tree) {
        System.out.println("In-Order   (sorted): " + tree.inOrder());
        System.out.println("Pre-Order          : " + tree.preOrder());
        System.out.println("Post-Order         : " + tree.postOrder());
    }
}
