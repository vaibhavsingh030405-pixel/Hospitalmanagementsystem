import java.io.*;
import java.nio.file.*;

/** File handling is separate from the business rules and UI. */
public final class DataStore {
    private final Path file;

    public DataStore(Path file) { this.file = file.toAbsolutePath(); }
    public boolean exists() { return Files.exists(file); }

    HospitalData load() throws IOException {
        // Load only an app-generated local file. Never use an untrusted serialized file.
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            Object obj = in.readObject();
            if (!(obj instanceof HospitalData)) throw new IOException("Invalid hospital data file.");
            return (HospitalData) obj;
        } catch (ClassNotFoundException ex) {
            throw new IOException("Data file format is not supported.", ex);
        }
    }

    void save(HospitalData data) throws IOException {
        Path parent = file.getParent();
        Files.createDirectories(parent);
        Path temp = Files.createTempFile(parent, "hospital-", ".tmp");
        try {
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp))) {
                out.writeObject(data);
            }
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
