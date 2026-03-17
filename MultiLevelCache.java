import java.util.*;
public class MultiLevelCache {
    private LinkedHashMap<String, String> L1 =
            new LinkedHashMap<String, String>(10000, 0.75f, true) {
                protected boolean removeEldestEntry(Map.Entry<String, String> e) {
                    return size() > 10000;
                }
            };
    private LinkedHashMap<String, String> L2 =
            new LinkedHashMap<String, String>(100000, 0.75f, true) {
                protected boolean removeEldestEntry(Map.Entry<String, String> e) {
                    return size() > 100000;
                }
            };
    private HashMap<String, String> database = new HashMap<>();
    private HashMap<String, Integer> accessCount = new HashMap<>();
    int L1Hits = 0, L2Hits = 0, L3Hits = 0;
    public void addVideo(String videoId, String data) {
        database.put(videoId, data);
    }
    public String getVideo(String videoId) {
        if (L1.containsKey(videoId)) {
            L1Hits++;
            System.out.println("L1 Cache HIT (0.5ms)");
            return L1.get(videoId);
        }
        System.out.println("L1 Cache MISS");
        if (L2.containsKey(videoId)) {
            L2Hits++;
            System.out.println("L2 Cache HIT (5ms)");
            String data = L2.get(videoId);
            L1.put(videoId, data);
            System.out.println("Promoted to L1");
            return data;
        }
        System.out.println("L2 Cache MISS");
        if (database.containsKey(videoId)) {
            L3Hits++;
            System.out.println("L3 Database HIT (150ms)");
            String data = database.get(videoId);
            L2.put(videoId, data);
            accessCount.put(videoId, accessCount.getOrDefault(videoId, 0) + 1);
            System.out.println("Added to L2 (access count: " + accessCount.get(videoId) + ")");
            return data;
        }
        System.out.println("Video not found.");
        return null;
    }
    public void getStatistics() {
        int total = L1Hits + L2Hits + L3Hits;
        double L1Rate = total == 0 ? 0 : (L1Hits * 100.0) / total;
        double L2Rate = total == 0 ? 0 : (L2Hits * 100.0) / total;
        double L3Rate = total == 0 ? 0 : (L3Hits * 100.0) / total;
        System.out.println("L1: Hit Rate " + String.format("%.2f", L1Rate) + "%");
        System.out.println("L2: Hit Rate " + String.format("%.2f", L2Rate) + "%");
        System.out.println("L3: Hit Rate " + String.format("%.2f", L3Rate) + "%");
        System.out.println("Overall Requests: " + total);
    }
    public static void main(String[] args) {
        MultiLevelCache cache = new MultiLevelCache();
        cache.addVideo("video_123", "Video Data A");
        cache.addVideo("video_999", "Video Data B");
        cache.getVideo("video_123");
        cache.getVideo("video_123");
        cache.getVideo("video_999");
        cache.getStatistics();
    }
}