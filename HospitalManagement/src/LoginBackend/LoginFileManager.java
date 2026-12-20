package LoginBackend;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


public class LoginFileManager {

    private static final Path FILE = Paths.get("Users.csv");

    public static void loadUsers() {
        loginManger.getUsers().clear();
        boolean hadContent = false;

        if (Files.exists(FILE)) {
            try (BufferedReader reader = Files.newBufferedReader(FILE)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    hadContent = true;
                    try {
                        loginManger.addUser(parseUser(line));
                    } catch (RuntimeException ex) {
                        System.getLogger(LoginFileManager.class.getName())
                                .log(System.Logger.Level.WARNING, "Skipped bad user line: " + line, ex);
                    }
                }
            } catch (IOException ex) {
                System.getLogger(LoginFileManager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                return;     // could not read it: do not touch the file
            }
        }

        // First run (no file, or an empty one): create a default admin so somebody can log in.
        // If the file has content that could not be read, we do NOT overwrite it.
        if (loginManger.getUsers().isEmpty() && !hadContent) {
            loginManger.register("admin", "admin123", 1);
        }
    }

    public static void saveUsers() {
        try (BufferedWriter writer = Files.newBufferedWriter(FILE)) {
            for (User u : loginManger.getUsers()) {
                writer.write(u.getUsername() + "," + u.getUserPass() + "," + u.getLevel());
                writer.newLine();
            }
        } catch (IOException ex) {
            System.getLogger(LoginFileManager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    private static User parseUser(String line) {
        String[] parts = line.split(",");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Expected 3 fields");
        }
        String username = parts[0].trim();
        if (username.isEmpty()) {
            throw new IllegalArgumentException("Empty username");
        }
        return new User(username, parts[1].trim(), Integer.parseInt(parts[2].trim()));
    }
}