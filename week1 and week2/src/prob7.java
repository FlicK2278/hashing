import java.util.*;

class TrieNode {
    Map<Character, TrieNode> children;
    boolean isEndOfQuery;
    String query;
    int frequency;

    public TrieNode() {
        children = new HashMap<>();
        isEndOfQuery = false;
        query = null;
        frequency = 0;
    }
}

public class prob7 {

    private TrieNode root;
    private Map<String, Integer> queryFrequency;

    public prob7() {
        root = new TrieNode();
        queryFrequency = new HashMap<>();
    }

    public void insertQuery(String query) {
        queryFrequency.put(query, queryFrequency.getOrDefault(query, 0) + 1);
        int freq = queryFrequency.get(query);

        TrieNode node = root;
        for (char c : query.toCharArray()) {
            node.children.putIfAbsent(c, new TrieNode());
            node = node.children.get(c);
        }
        node.isEndOfQuery = true;
        node.query = query;
        node.frequency = freq;
    }

    public void updateFrequency(String query) {
        insertQuery(query);
    }

    public List<String> getSuggestions(String prefix, int k) {
        TrieNode node = root;
        for (char c : prefix.toCharArray()) {
            if (!node.children.containsKey(c)) return new ArrayList<>();
            node = node.children.get(c);
        }

        PriorityQueue<TrieNode> heap = new PriorityQueue<>(
                (a, b) -> a.frequency - b.frequency // min-heap
        );

        dfs(node, heap, k);

        List<String> result = new ArrayList<>();
        while (!heap.isEmpty()) {
            result.add(heap.poll().query + " (" + heap.peek() + ")");
        }
        Collections.reverse(result);
        return result;
    }

    private void dfs(TrieNode node, PriorityQueue<TrieNode> heap, int k) {
        if (node.isEndOfQuery) {
            heap.offer(node);
            if (heap.size() > k) heap.poll();
        }
        for (TrieNode child : node.children.values()) {
            dfs(child, heap, k);
        }
    }

    public static void main(String[] args) {
        prob7 autocomplete = new prob7();

        autocomplete.insertQuery("java tutorial");
        autocomplete.insertQuery("javascript");
        autocomplete.insertQuery("java download");
        autocomplete.insertQuery("java 21 features");

        autocomplete.updateFrequency("java tutorial");
        autocomplete.updateFrequency("java tutorial");
        autocomplete.updateFrequency("javascript");

        System.out.println("Suggestions for 'jav': ");
        List<String> suggestions = autocomplete.getSuggestions("jav", 10);
        for (String s : suggestions) {
            System.out.println(s);
        }
    }
}
