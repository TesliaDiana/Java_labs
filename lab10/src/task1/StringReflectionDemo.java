package task1;

import java.lang.reflect.Field;
import java.util.Scanner;

public class StringReflectionDemo {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // 1. String created as a string literal
        String literalString = "Original Literal Text";
        String programmaticReplacement = "Modified Literal Text";

        System.out.println("=== Part 1: String Literal ===");
        System.out.println("Before reflection: " + literalString);

        try {
            modifyStringValue(literalString, programmaticReplacement);
            System.out.println("After reflection:  " + literalString);
            System.out.println("Check string pool literal: " + "Original Literal Text");
        } catch (Exception e) {
            handleReflectionError(e);
            scanner.close();
            return;
        }

        // 2. String created from keyboard input
        System.out.println();
        System.out.println("=== Part 2: Keyboard Input String ===");
        System.out.print("Enter initial string: ");
        String keyboardString = scanner.nextLine();

        System.out.print("Enter replacement string: ");
        String keyboardReplacement = scanner.nextLine();

        System.out.println("Before reflection: " + keyboardString);

        try {
            modifyStringValue(keyboardString, keyboardReplacement);
            System.out.println("After reflection:  " + keyboardString);
        } catch (Exception e) {
            handleReflectionError(e);
        } finally {
            scanner.close();
        }
    }

    private static void modifyStringValue(String target, String replacement) throws Exception {
        Field valueField = String.class.getDeclaredField("value");
        valueField.setAccessible(true);

        if (valueField.getType() == char[].class) {
            // Java 8 internal representation: char[] value
            valueField.set(target, replacement.toCharArray());
        } else if (valueField.getType() == byte[].class) {
            // Java 9+ internal representation: byte[] value + byte coder
            byte[] replacementBytes = (byte[]) valueField.get(replacement);
            valueField.set(target, replacementBytes.clone());

            Field coderField = String.class.getDeclaredField("coder");
            coderField.setAccessible(true);
            byte replacementCoder = coderField.getByte(replacement);
            coderField.setByte(target, replacementCoder);
        } else {
            throw new UnsupportedOperationException("Unsupported String internal field type.");
        }

        resetCachedHash(target);
    }

    private static void resetCachedHash(String target) {
        try {
            Field hashField = String.class.getDeclaredField("hash");
            hashField.setAccessible(true);
            hashField.setInt(target, 0);
        } catch (Exception ignored) {
            // Ignore if field is absent
        }

        try {
            Field hashIsZeroField = String.class.getDeclaredField("hashIsZero");
            hashIsZeroField.setAccessible(true);
            hashIsZeroField.setBoolean(target, false);
        } catch (Exception ignored) {
            // Field exists only in Java 15+
        }
    }

    private static void handleReflectionError(Exception e) {
        System.err.println("Reflection failed: " + e.getMessage());
        if ("InaccessibleObjectException".equals(e.getClass().getSimpleName())) {
            System.err.println("Hint: On Java 9+, run with JVM flag:");
            System.err.println("  --add-opens java.base/java.lang=ALL-UNNAMED");
        }
    }
}
