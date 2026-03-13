import java.util.*;

public class Prob4 {

    HashMap<String, Set<String>> index = new HashMap<>();

    public List<String> generateNgrams(String text, int n) {

        String[] words = text.split(" ");
        List<String> ngrams = new ArrayList<>();

        for (int i = 0; i <= words.length - n; i++) {

            StringBuilder gram = new StringBuilder();

            for (int j = 0; j < n; j++) {
                gram.append(words[i + j]).append(" ");
            }

            ngrams.add(gram.toString().trim());
        }

        return ngrams;
    }

    public void addDocument(String docId, String text) {

        for (String gram : generateNgrams(text, 5)) {

            index.putIfAbsent(gram, new HashSet<>());
            index.get(gram).add(docId);
        }
    }

    public double checkSimilarity(String text) {

        List<String> grams = generateNgrams(text, 5);

        int matches = 0;

        for (String gram : grams) {
            if (index.containsKey(gram))
                matches++;
        }

        return (matches * 100.0) / grams.size();
    }

    public static void main(String[] args) {

        Prob4 detector = new Prob4();

        detector.addDocument("essay1",
                "this is a simple plagiarism detection example system");

        double similarity = detector.checkSimilarity(
                "this is a plagiarism detection example");

        System.out.println("Similarity: " + similarity + "%");
    }
}
