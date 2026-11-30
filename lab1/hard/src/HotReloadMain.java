import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

public class HotReloadMain {

    private static final Path DYNAMIC_DIR = Paths.get("dynamic");
    private static final File SOURCE_FILE = DYNAMIC_DIR.resolve("TestModule.java").toFile();
    private static final String CLASS_NAME = "TestModule";

    public static void main(String[] args) throws Exception {
        if (!SOURCE_FILE.exists()) {
            System.out.println("Error: Source file not found: " + SOURCE_FILE.getAbsolutePath());
            return;
        }

        long lastModified = 0;
        Object t = null;

        System.out.println("Program started. Watching file: " + SOURCE_FILE.getAbsolutePath());
        System.out.println("Edit TestModule.java and save it without stopping the program.\n");

        while (true) {
            long currentModified = SOURCE_FILE.lastModified();

            if (currentModified != lastModified) {
                if (lastModified != 0) {
                    System.out.println("\n>>> Changes detected in TestModule.java! Recompiling and reloading...");
                    Thread.sleep(200);
                    currentModified = SOURCE_FILE.lastModified();
                }

                if (compileSource(SOURCE_FILE)) {
                    try {
                        DynamicClassLoader loader = new DynamicClassLoader(DYNAMIC_DIR);
                        Class<?> moduleClass = loader.loadClass(CLASS_NAME);
                        t = moduleClass.getDeclaredConstructor().newInstance();
                        lastModified = currentModified;
                    } catch (Exception e) {
                        System.out.println("Error loading class: " + e.getMessage());
                    }
                } else {
                    System.out.println("Compilation error! Please check the syntax in TestModule.java.");
                    lastModified = currentModified;
                }
            }

            if (t != null) {
                System.out.println(t);
            }

            Thread.sleep(2000);
        }
    }

    private static boolean compileSource(File sourceFile) {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException(
                "Java compiler not found. Make sure you run the project using a JDK, not a JRE."
            );
        }
        int result = compiler.run(
            null, null, null,
            "-d", DYNAMIC_DIR.toString(),
            sourceFile.getPath()
        );
        return result == 0;
    }
}
