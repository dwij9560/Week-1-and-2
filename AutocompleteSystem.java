import java.util.*;
public class AutocompleteSystem {
    static class TrieNode {
        HashMap<Character, TrieNode> children = new HashMap<>();
        boolean isEnd = false;
    }
    private TrieNode root = new TrieNode();
    private HashMap<String, Integer> frequencyMap = new HashMap<>();
    public void insertQuery(String query) {
        TrieNode node = root;
        for (char c : query.toCharArray()) {
            node.children.putIfAbsent(c, new TrieNode());
            node = node.children.get(c);
        }
        node.isEnd = true;
        frequencyMap.put(query, frequencyMap.getOrDefault(query, 0) + 1);
    }
    public void search(String prefix) {
        TrieNode node = root;
        for (char c : prefix.toCharArray()) {
            if (!node.children.containsKey(c)) {
                System.out.println("No suggestions found.");
                return;
            }
            node = node.children.get(c);
        }
        List<String> results = new ArrayList<>();
        dfs(node, prefix, results);
        PriorityQueue<String> pq = new PriorityQueue<>((a, b) -> frequencyMap.get(a) - frequencyMap.get(b));
        for (String query : results) {
            pq.add(query);
            if (pq.size() > 10)
                pq.poll();
        }
        List<String> top = new ArrayList<>();
        while (!pq.isEmpty())
            top.add(pq.poll());
        Collections.reverse(top);
        int rank = 1;
        for (String q : top) {
            System.out.println(rank + ". " + q + " (" + frequencyMap.get(q) + " searches)");
            rank++;
        }
    }
    private void dfs(TrieNode node, String prefix, List<String> results) {
        if (node.isEnd)
            results.add(prefix);
        for (char c : node.children.keySet()) {
            dfs(node.children.get(c), prefix + c, results);
        }
    }
    public void updateFrequency(String query) {
        frequencyMap.put(query,
                frequencyMap.getOrDefault(query, 0) + 1);
        insertQuery(query);
        System.out.println(query + " → Frequency: "
                + frequencyMap.get(query));
    }
    public static void main(String[] args) {
        AutocompleteSystem system = new AutocompleteSystem();
        system.insertQuery("java tutorial");
        system.insertQuery("javascript");
        system.insertQuery("java download");
        system.insertQuery("java tutorial");
        system.insertQuery("java tutorial");
        system.insertQuery("java 21 features");
        System.out.println("Search results for 'jav':");
        system.search("jav");
        System.out.println("\nUpdating frequency:");
        system.updateFrequency("java 21 features");
    }
}