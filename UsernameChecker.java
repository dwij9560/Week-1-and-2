import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class UsernameChecker {
    private ConcurrentHashMap<String, Integer> usernameMap;
    private ConcurrentHashMap<String, Integer> attemptCount;
    public UsernameChecker() {
        usernameMap = new ConcurrentHashMap<>();
        attemptCount = new ConcurrentHashMap<>();
    }
    public boolean checkAvailability(String username) {
        attemptCount.put(username,
                attemptCount.getOrDefault(username, 0) + 1);
        return !usernameMap.containsKey(username);
    }
    public void registerUser(String username, int userId) {
        if (!usernameMap.containsKey(username)) {
            usernameMap.put(username, userId);
            System.out.println("User registered: " + username);
        } else {
            System.out.println("Username already taken.");
        }
    }
    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            String candidate = username + i;
            if (!usernameMap.containsKey(candidate)) {
                suggestions.add(candidate);
            }
        }
        String dotVersion = username.replace("_", ".");
        if (!usernameMap.containsKey(dotVersion)) {
            suggestions.add(dotVersion);
        }
        return suggestions;
    }
    public String getMostAttempted() {
        String maxUser = null;
        int maxCount = 0;
        for (Map.Entry<String, Integer> entry : attemptCount.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                maxUser = entry.getKey();
            }
        }
        return maxUser + " (" + maxCount + " attempts)";
    }
    public static void main(String[] args) {

        UsernameChecker system = new UsernameChecker();
        system.registerUser("john_doe", 101);
        system.registerUser("alice", 102);
        System.out.println(system.checkAvailability("john_doe"));
        System.out.println(system.checkAvailability("jane_smith"));
        System.out.println(system.suggestAlternatives("john_doe"));
        system.checkAvailability("admin");
        system.checkAvailability("admin");
        system.checkAvailability("admin");
        system.checkAvailability("guest");
        system.checkAvailability("guest");
        System.out.println(system.getMostAttempted());
    }
}