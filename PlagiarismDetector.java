import java.util.*;
public class PlagiarismDetector {
    private static final int N = 5;
    private HashMap<String, Set<String>> index = new HashMap<>();
    private HashMap<String, List<String>> documents = new HashMap<>();
    public void addDocument(String docId, String text) {
        List<String> ngrams = generateNGrams(text);
        documents.put(docId, ngrams);
        for (String gram : ngrams) {
            index.putIfAbsent(gram, new HashSet<>());
            index.get(gram).add(docId);
        }
    }
    private List<String> generateNGrams(String text) {
        List<String> ngrams = new ArrayList<>();
        String[] words = text.toLowerCase().split("\\s+");
        for (int i = 0; i <= words.length - N; i++) {
            StringBuilder gram = new StringBuilder();
            for (int j = 0; j < N; j++) {
                gram.append(words[i + j]).append(" ");
            }
            ngrams.add(gram.toString().trim());
        }
        return ngrams;
    }
    public void analyzeDocument(String docId, String text) {
        List<String> newDocNgrams = generateNGrams(text);
        HashMap<String, Integer> matchCount = new HashMap<>();
        for (String gram : newDocNgrams) {
            if (index.containsKey(gram)) {
                for (String existingDoc : index.get(gram)) {
                    matchCount.put(existingDoc,
                            matchCount.getOrDefault(existingDoc, 0) + 1);
                }
            }
        }
        System.out.println("Extracted " + newDocNgrams.size() + " n-grams");
        for (String doc : matchCount.keySet()) {
            int matches = matchCount.get(doc);
            double similarity =
                    (matches * 100.0) / newDocNgrams.size();
            System.out.println("Found " + matches + " matching n-grams with \"" + doc + "\"");
            System.out.println("Similarity: " + String.format("%.2f", similarity) + "%");
            if (similarity > 50) {
                System.out.println("PLAGIARISM DETECTED");
            }
            else if (similarity > 10) {
                System.out.println("Suspicious similarity");
            }
            System.out.println();
        }
    }
    public static void main(String[] args) {
        PlagiarismDetector detector = new PlagiarismDetector();
        String essay1 = "machine learning is a field of artificial intelligence " + "that allows systems to learn from data";
        String essay2 = "machine learning is a field of artificial intelligence " + "that allows computers to learn patterns from data";
        String essay3 = "the history of ancient civilizations is very important " + "for understanding human culture";
        detector.addDocument("essay_089.txt", essay1);
        detector.addDocument("essay_092.txt", essay2);
        detector.analyzeDocument("essay_123.txt", essay3);
    }
}