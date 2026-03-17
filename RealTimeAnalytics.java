import java.util.*;
public class RealTimeAnalytics {
    private HashMap<String, Integer> pageViews = new HashMap<>();
    private HashMap<String, Set<String>> uniqueVisitors = new HashMap<>();
    private HashMap<String, Integer> trafficSources = new HashMap<>();
    public void processEvent(String url, String userId, String source) {
        pageViews.put(url, pageViews.getOrDefault(url, 0) + 1);
        uniqueVisitors.putIfAbsent(url, new HashSet<>());
        uniqueVisitors.get(url).add(userId);
        trafficSources.put(source,
                trafficSources.getOrDefault(source, 0) + 1);
    }
    public void getDashboard() {
        System.out.println("Top Pages:");
        List<Map.Entry<String, Integer>> list =
                new ArrayList<>(pageViews.entrySet());
        list.sort((a, b) -> b.getValue() - a.getValue());
        int rank = 1;
        for (Map.Entry<String, Integer> entry : list) {
            if (rank > 10) break;
            String page = entry.getKey();
            int views = entry.getValue();
            int unique = uniqueVisitors.get(page).size();
            System.out.println(rank + ". " + page + " - " + views + " views (" + unique + " unique)");
            rank++;
        }
        System.out.println("\nTraffic Sources:");
        int total = 0;
        for (int count : trafficSources.values()) total += count;
        for (String source : trafficSources.keySet()) {
            int count = trafficSources.get(source);
            double percent = (count * 100.0) / total;
            System.out.println(source + ": " +
                    String.format("%.2f", percent) + "%");
        }
    }
    public static void main(String[] args) {
        RealTimeAnalytics analytics = new RealTimeAnalytics();
        analytics.processEvent("/article/breaking-news", "user_123", "Google");
        analytics.processEvent("/article/breaking-news", "user_456", "Facebook");
        analytics.processEvent("/sports/championship", "user_123", "Direct");
        analytics.processEvent("/article/breaking-news", "user_789", "Google");
        analytics.processEvent("/sports/championship", "user_888", "Google");
        analytics.getDashboard();
    }
}