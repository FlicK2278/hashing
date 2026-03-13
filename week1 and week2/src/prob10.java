import java.util.*;

public class prob10 {

    static class VideoData {
        String videoId;
        String data;

        public VideoData(String videoId, String data) {
            this.videoId = videoId;
            this.data = data;
        }

        @Override
        public String toString() {
            return "[Video:" + videoId + "]";
        }
    }

    static class LRUCache<K, V> extends LinkedHashMap<K, V> {
        private final int capacity;

        public LRUCache(int capacity) {
            super(capacity, 0.75f, true);
            this.capacity = capacity;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return size() > capacity;
        }
    }

    private final LRUCache<String, VideoData> l1Cache;
    private final LRUCache<String, String> l2Cache; // Key, FilePath
    private final Map<String, Integer> accessCounts;
    private final int PROMOTION_THRESHOLD = 10;

    private long l1Hits = 0, l2Hits = 0, l3Hits = 0, totalRequests = 0;

    public prob10() {
        this.l1Cache = new LRUCache<>(10000); // 10k L1
        this.l2Cache = new LRUCache<>(100000); // 100k L2
        this.accessCounts = new HashMap<>();
    }

    public String getVideo(String videoId) {
        totalRequests++;

        if (l1Cache.containsKey(videoId)) {
            l1Hits++;
            System.out.println("L1 Cache HIT: " + videoId);
            return l1Cache.get(videoId).data;
        }

        if (l2Cache.containsKey(videoId)) {
            l2Hits++;
            System.out.println("L1 MISS -> L2 HIT: " + videoId);
            String videoData = l2Cache.get(videoId); // Mock SSD read

            accessCounts.put(videoId, accessCounts.getOrDefault(videoId, 0) + 1);
            if (accessCounts.get(videoId) > PROMOTION_THRESHOLD) {
                l1Cache.put(videoId, new VideoData(videoId, videoData));
            }
            return videoData;
        }

        System.out.println("L1/L2 MISS -> L3 (DB) HIT: " + videoId);
        l3Hits++;
        String dbData = "DataFor" + videoId; // Simulating DB Fetch

        l2Cache.put(videoId, dbData);
        return dbData;
    }

    public void getStatistics() {
        System.out.println("\n--- Cache Statistics ---");
        System.out.println("Total Requests: " + totalRequests);
        System.out.println("L1 Hits: " + l1Hits + " (" + (totalRequests == 0 ? 0 : (l1Hits * 100 / totalRequests)) + "%)");
        System.out.println("L2 Hits: " + l2Hits + " (" + (totalRequests == 0 ? 0 : (l2Hits * 100 / totalRequests)) + "%)");
        System.out.println("L3 Hits: " + l3Hits + " (" + (totalRequests == 0 ? 0 : (l3Hits * 100 / totalRequests)) + "%)");
        System.out.println("------------------------");
    }

    public static void main(String[] args) {
        prob10 system = new prob10();

        system.getVideo("vid1");
        system.getVideo("vid1");

        for (int i = 0; i < 12; i++) system.getVideo("popular_vid");

        system.getVideo("popular_vid");
        system.getStatistics();
    }
}
