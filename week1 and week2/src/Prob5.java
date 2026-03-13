import java.util.*;
import java.util.concurrent.*;

class PageEvent {
    String url;
    String userId;
    String source;

    public PageEvent(String url, String userId, String source) {
        this.url = url;
        this.userId = userId;
        this.source = source;
    }
}

class RealTimeAnalytics {

    // page -> total visits
    private Map<String, Integer> pageViews = new HashMap<>();

    // page -> unique visitors
    private Map<String, Set<String>> uniqueVisitors = new HashMap<>();

    // source -> count
    private Map<String, Integer> trafficSources = new HashMap<>();

    // Process incoming event
    public void processEvent(PageEvent event) {

        // Update page views
        pageViews.put(event.url, pageViews.getOrDefault(event.url, 0) + 1);

        // Update unique visitors
        uniqueVisitors.putIfAbsent(event.url, new HashSet<>());
        uniqueVisitors.get(event.url).add(event.userId);

        // Update traffic source count
        trafficSources.put(event.source,
                trafficSources.getOrDefault(event.source, 0) + 1);
    }

    // Get top N pages
    private List<Map.Entry<String, Integer>> getTopPages(int n) {

        PriorityQueue<Map.Entry<String, Integer>> pq =
                new PriorityQueue<>(Map.Entry.comparingByValue());

        for (Map.Entry<String, Integer> entry : pageViews.entrySet()) {
            pq.add(entry);

            if (pq.size() > n) {
                pq.poll();
            }
        }

        List<Map.Entry<String, Integer>> result = new ArrayList<>();

        while (!pq.isEmpty()) {
            result.add(pq.poll());
        }

        Collections.reverse(result);
        return result;
    }

    // Print dashboard
    public void getDashboard() {

        System.out.println("\n===== REAL-TIME DASHBOARD =====");

        List<Map.Entry<String, Integer>> topPages = getTopPages(10);

        System.out.println("\nTop Pages:");

        int rank = 1;

        for (Map.Entry<String, Integer> entry : topPages) {

            String page = entry.getKey();
            int views = entry.getValue();
            int unique = uniqueVisitors.get(page).size();

            System.out.println(rank + ". " + page +
                    " - " + views + " views (" +
                    unique + " unique)");

            rank++;
        }

        System.out.println("\nTraffic Sources:");

        int total = trafficSources.values().stream().mapToInt(i -> i).sum();

        for (String source : trafficSources.keySet()) {

            int count = trafficSources.get(source);
            double percent = (count * 100.0) / total;

            System.out.println(source + ": " +
                    String.format("%.2f", percent) + "%");
        }

        System.out.println("===============================");
    }
}

class Main {

    public static void main(String[] args) {

        RealTimeAnalytics analytics = new RealTimeAnalytics();

        ScheduledExecutorService scheduler =
                Executors.newScheduledThreadPool(1);

        // Update dashboard every 5 seconds
        scheduler.scheduleAtFixedRate(() -> {
            analytics.getDashboard();
        }, 5, 5, TimeUnit.SECONDS);


        // Simulate incoming traffic
        String[] pages = {
                "/article/breaking-news",
                "/sports/championship",
                "/tech/ai-future",
                "/world/politics",
                "/entertainment/movie-review"
        };

        String[] sources = {"google", "facebook", "direct", "twitter"};

        Random random = new Random();

        int userCounter = 1;

        while (true) {

            String page = pages[random.nextInt(pages.length)];
            String source = sources[random.nextInt(sources.length)];
            String user = "user_" + random.nextInt(10000);

            PageEvent event = new PageEvent(page, user, source);

            analytics.processEvent(event);

            try {
                Thread.sleep(50); // simulate event stream
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}