import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class DynamicClassLoader extends ClassLoader {
    private final Path classesDir;

    public DynamicClassLoader(Path classesDir) {
        super(DynamicClassLoader.class.getClassLoader());
        this.classesDir = classesDir;
    }

    @Override
    public Class<?> loadClass(String name) throws ClassNotFoundException {
        if ("TestModule".equals(name)) {
            Class<?> loaded = findLoadedClass(name);
            if (loaded != null) {
                return loaded;
            }
            return findClass(name);
        }
        return super.loadClass(name);
    }

    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        try {
            Path classFile = classesDir.resolve(name + ".class");
            byte[] classBytes = Files.readAllBytes(classFile);
            return defineClass(name, classBytes, 0, classBytes.length);
        } catch (IOException e) {
            throw new ClassNotFoundException("Failed to load class: " + name, e);
        }
    }
}
