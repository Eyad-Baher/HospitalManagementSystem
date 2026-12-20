package LoginBackend;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

public class loginManger {

    public static ArrayList<User> users = new ArrayList<>();

    private static User correctUser;      

    public static ArrayList<User> getUsers() {
        return users;
    }

    public static void setUsers(ArrayList<User> users) {
        loginManger.users = users;
    }

    public static User getCorrectUser() {
        return correctUser;
    }

    public static void setCorrectUser(User correctUser) {
        loginManger.correctUser = correctUser;
    }

    public static void addUser(User u) {
        users.add(u);
    }

    public static User findUser(String username) {
        if (username == null) {
            return null;
        }
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                return u;
            }
        }
        return null;
    }

    public static boolean login(String username, String password) {
        User u = findUser(username);
        if (u != null && password != null && u.getUserPass().equals(password)) {
            correctUser = u;
            return true;
        }
        return false;
    }

    public static void logout() {
        correctUser = null;
    }

    public static boolean isLoggedIn() {
        return correctUser != null;
    }

    public static boolean register(String username, String password, int level) {
        if (username == null || password == null) {
            return false;
        }
        username = username.trim();
        if (username.isEmpty() || password.isEmpty() || username.contains(",")) {
            return false;
        }
        if (findUser(username) != null) {
            return false;
        }
        addUser(new User(username, password, level));
        LoginFileManager.saveUsers();
        return true;
    }


}