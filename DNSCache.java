import java.util.*;
public class DNSCache {
    static class DNSEntry {
        String domain;
        String ipAddress;
        long expiryTime;
        DNSEntry(String domain, String ipAddress, long ttlSeconds) {
            this.domain = domain;
            this.ipAddress = ipAddress;
            this.expiryTime = System.currentTimeMillis() + ttlSeconds * 1000;
        }
        boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }
    }
    private final int MAX_SIZE = 5;
    private LinkedHashMap<String, DNSEntry> cache =
            new LinkedHashMap<String, DNSEntry>(16, 0.75f, true) {
                protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> eldest) {
                    return size() > MAX_SIZE;
                }
            };
    private int hits = 0;
    private int misses = 0;
    private String queryUpstreamDNS(String domain) {
        try {
            Thread.sleep(100); // simulate 100ms DNS lookup
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return "172.217.14." + new Random().nextInt(255);
    }
    public synchronized String resolve(String domain) {
        DNSEntry entry = cache.get(domain);
        if (entry != null) {
            if (!entry.isExpired()) {
                hits++;
                System.out.println("Cache HIT → " + entry.ipAddress);
                return entry.ipAddress;
            } else {
                System.out.println("Cache EXPIRED for " + domain);
                cache.remove(domain);
            }
        }
        misses++;
        System.out.println("Cache MISS → Querying upstream DNS...");
        String ip = queryUpstreamDNS(domain);
        DNSEntry newEntry = new DNSEntry(domain, ip, 5);
        cache.put(domain, newEntry);
        System.out.println(domain + " resolved to " + ip + " (TTL: 5s)");
        return ip;
    }
    public void getCacheStats() {

        int total = hits + misses;
        double hitRate = total == 0 ? 0 : (hits * 100.0) / total;

        System.out.println("Cache Hits: " + hits);
        System.out.println("Cache Misses: " + misses);
        System.out.println("Hit Rate: " + String.format("%.2f", hitRate) + "%");
    }
    public void startCleanupThread() {
        Thread cleaner = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(2000);
                    removeExpiredEntries();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });
        cleaner.setDaemon(true);
        cleaner.start();
    }
    private synchronized void removeExpiredEntries() {
        Iterator<Map.Entry<String, DNSEntry>> iterator = cache.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, DNSEntry> entry = iterator.next();
            if (entry.getValue().isExpired()) {
                System.out.println("Removing expired entry: " + entry.getKey());
                iterator.remove();
            }
        }
    }
    public static void main(String[] args) throws InterruptedException {
        DNSCache dnsCache = new DNSCache();
        dnsCache.startCleanupThread();
        dnsCache.resolve("google.com");
        dnsCache.resolve("google.com");
        Thread.sleep(6000);
        dnsCache.resolve("google.com");
        dnsCache.getCacheStats();
    }
}