import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

public class Problem4_PlagiarismDetector {

    // HashMap<String, Set<DocumentId>> for n-gram → documents mapping
    static HashMap<String, Set<String>> ngramIndex = new HashMap<>();
    static HashMap<String, String> documents = new HashMap<>();
    static int N_GRAM_SIZE = 5;

    static void addDocument(String docId, String content) {
        documents.put(docId, content);
        List<String> ngrams = extractNgrams(content, N_GRAM_SIZE);
        for (String ngram : ngrams) {
            Set<String> docSet = ngramIndex.get(ngram);
            if (docSet == null) {
                docSet = new HashSet<>();
                ngramIndex.put(ngram, docSet);
            }
            docSet.add(docId);
        }
        System.out.println("Added document '" + docId + "' with " + ngrams.size() + " n-grams.");
    }

    // Compute hash for each n-gram window (sequence of n words)
    static List<String> extractNgrams(String content, int n) {
        List<String> ngrams = new ArrayList<>();
        String[] words = content.toLowerCase().split("\\s+");
        for (int i = 0; i <= words.length - n; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = i; j < i + n; j++) {
                if (j > i) sb.append(" ");
                sb.append(words[j]);
            }
            ngrams.add(sb.toString());
        }
        return ngrams;
    }

    // Count matching n-grams to calculate similarity
    static void analyzeDocument(String docId) {
        System.out.println("\nanalyzeDocument(\"" + docId + "\")");
        String content = documents.get(docId);
        if (content == null) {
            System.out.println("  Document not found!");
            return;
        }

        List<String> docNgrams = extractNgrams(content, N_GRAM_SIZE);
        System.out.println("  → Extracted " + docNgrams.size() + " n-grams");

        HashMap<String, Integer> matchCounts = new HashMap<>();
        for (String ngram : docNgrams) {
            Set<String> matchingDocs = ngramIndex.get(ngram);
            if (matchingDocs != null) {
                for (String otherDoc : matchingDocs) {
                    if (!otherDoc.equals(docId)) {
                        matchCounts.put(otherDoc, matchCounts.getOrDefault(otherDoc, 0) + 1);
                    }
                }
            }
        }

        if (matchCounts.isEmpty()) {
            System.out.println("  → No matches found. Document appears original.");
        } else {
            for (Map.Entry<String, Integer> entry : matchCounts.entrySet()) {
                int matchingNgrams = entry.getValue();
                double similarity = (matchingNgrams * 100.0) / docNgrams.size();
                String status = similarity > 50 ? "PLAGIARISM DETECTED" : similarity > 10 ? "suspicious" : "acceptable";
                System.out.println("  → Found " + matchingNgrams + " matching n-grams with \"" + entry.getKey() + "\"");
                System.out.println("  → Similarity: " + String.format("%.1f", similarity) + "% (" + status + ")");
            }
        }
    }

    static double compareDocuments(String docId1, String docId2) {
        String content1 = documents.get(docId1);
        String content2 = documents.get(docId2);
        if (content1 == null || content2 == null) {
            System.out.println("Document not found!");
            return 0.0;
        }

        List<String> ngrams1 = extractNgrams(content1, N_GRAM_SIZE);
        Set<String> ngramSet2 = new HashSet<>(extractNgrams(content2, N_GRAM_SIZE));

        int matches = 0;
        for (String ngram : ngrams1) {
            if (ngramSet2.contains(ngram)) matches++;
        }

        double similarity = (matches * 100.0) / ngrams1.size();
        System.out.println("\nCompare \"" + docId1 + "\" vs \"" + docId2 + "\":");
        System.out.println("  Matching n-grams: " + matches);
        System.out.println("  Similarity: " + String.format("%.1f", similarity) + "%");
        return similarity;
    }

    // Performance benchmark: hash lookup vs linear search
    static void performanceBenchmark() {
        System.out.println("\n--- Performance Benchmark: Hash vs Linear Search ---");

        List<String> testNgrams = new ArrayList<>();
        for (int i = 0; i < 100000; i++) {
            testNgrams.add("test ngram number " + i + " here");
        }

        HashSet<String> hashSet = new HashSet<>(testNgrams);
        long startTime = System.nanoTime();
        for (int i = 0; i < 10000; i++) hashSet.contains("test ngram number " + i + " here");
        long hashTime = System.nanoTime() - startTime;

        startTime = System.nanoTime();
        for (int i = 0; i < 100; i++) {
            String target = "test ngram number " + i + " here";
            for (String ngram : testNgrams) {
                if (ngram.equals(target)) break;
            }
        }
        long linearTime = System.nanoTime() - startTime;

        System.out.println("Hash lookup (10000 searches): " + (hashTime / 1000000) + "ms");
        System.out.println("Linear search (100 searches): " + (linearTime / 1000000) + "ms");
        System.out.println("Hash is approximately " + ((linearTime * 100) / (hashTime + 1)) + "x faster (normalized)");
    }

    public static void main(String[] args) {
        System.out.println("=== Plagiarism Detection System ===\n");

        addDocument("essay_089.txt",
                "The quick brown fox jumps over the lazy dog in the garden. " +
                "Machine learning is a branch of artificial intelligence that " +
                "focuses on building systems that learn from data. " +
                "Deep learning uses neural networks with many layers.");

        addDocument("essay_092.txt",
                "Machine learning is a branch of artificial intelligence that " +
                "focuses on building systems that learn from data. " +
                "Deep learning uses neural networks with many layers. " +
                "Natural language processing helps computers understand human language. " +
                "Machine learning is a branch of artificial intelligence that " +
                "focuses on building systems that learn from data and improve.");

        addDocument("essay_123.txt",
                "The history of computing began in the 19th century. " +
                "Machine learning is a branch of artificial intelligence that " +
                "focuses on building systems that learn from data. " +
                "Deep learning uses neural networks with many layers. " +
                "The quick brown fox jumps over the lazy dog in the garden.");

        addDocument("essay_200.txt",
                "Cooking is an art that requires patience and practice. " +
                "Italian cuisine is known for its use of fresh ingredients. " +
                "Pasta can be made from scratch using flour and eggs.");

        System.out.println();
        analyzeDocument("essay_123.txt");
        compareDocuments("essay_089.txt", "essay_092.txt");
        compareDocuments("essay_123.txt", "essay_200.txt");
        performanceBenchmark();
    }
}
