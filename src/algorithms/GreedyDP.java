package algorithms;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;

import models.Candidate;
import models.Interview;
import models.Job;









public class GreedyDP {

    
    
    
    public static void demonstrateActivitySelection(Scanner sc, List<Interview> interviews) {
        System.out.println("\n  Interview Slot Scheduler");
        
        if (interviews.isEmpty()) {
            System.out.println("  No interviews loaded.");
            return;
        }

        
        List<Interview> sorted = new ArrayList<>(interviews);
        sorted.sort(Comparator.comparingInt(i -> i.endTime));

        List<Interview> selected = new ArrayList<>();
        
        selected.add(sorted.get(0));
        int lastEndTime = sorted.get(0).endTime;

        for (int i = 1; i < sorted.size(); i++) {
            Interview curr = sorted.get(i);
            if (curr.startTime >= lastEndTime) {
                selected.add(curr);
                lastEndTime = curr.endTime;
            }
        }

        System.out.println("\n  All Interview Slots (Sorted by End Time):");
        for (Interview i : sorted) {
            System.out.printf("    %-5s: Candidate %-5s for Job %-5s | %02d:00 - %02d:00%n", 
                    i.id, i.candidateId, i.jobId, i.startTime, i.endTime);
        }

        System.out.println("\n  [OK] Optimally Scheduled Non-overlapping Interviews (" + selected.size() + "):");
        System.out.println("  " + "-".repeat(70));
        for (Interview i : selected) {
            System.out.printf("    -> [%-5s] Candidate:%-5s Job:%-5s | Slot: %02d:00 - %02d:00%n",
                    i.id, i.candidateId, i.jobId, i.startTime, i.endTime);
        }
        System.out.println("  " + "-".repeat(70));
    }


    
    
    
    static class ResumeSkill {
        String name;
        int value; 
        int weight; 
        ResumeSkill(String n, int v, int w) {
            this.name = n; this.value = v; this.weight = w;
        }
    }

    public static void demonstrateFractionalKnapsack(Scanner sc) {
        System.out.println("\n  Resume Space Optimizer");

        List<ResumeSkill> skills = new ArrayList<>();
        skills.add(new ResumeSkill("Core Java Skill Profile", 100, 20));
        skills.add(new ResumeSkill("System Design Frameworks", 120, 30));
        skills.add(new ResumeSkill("Certifications List", 60, 10));
        skills.add(new ResumeSkill("Past Work Projects Details", 90, 15));

        System.out.println("  Available Resume Sections to Include:");
        for (ResumeSkill s : skills) {
            System.out.printf("    - %-25s | Impact Value: %3d | Space Weight: %2d lines | Ratio: %.2f%n",
                    s.name, s.value, s.weight, (double) s.value / s.weight);
        }

        System.out.print("\n  Enter Maximum Resume Space Limit (lines, e.g. 40): ");
        int capacity = safeInt(sc);

        
        skills.sort((s1, s2) -> Double.compare((double) s2.value / s2.weight, (double) s1.value / s1.weight));

        double totalValue = 0;
        int currentWeight = 0;

        System.out.println("\n  Recommended Resume Sections:");
        System.out.println("  " + "-".repeat(75));

        for (ResumeSkill s : skills) {
            if (currentWeight + s.weight <= capacity) {
                currentWeight += s.weight;
                totalValue += s.value;
                System.out.printf("    [100%%] Included: %-25s | Weight: %2d | Added Value: %3d%n", s.name, s.weight, s.value);
            } else {
                int remaining = capacity - currentWeight;
                double fraction = (double) remaining / s.weight;
                double addedVal = s.value * fraction;
                totalValue += addedVal;
                System.out.printf("    [%3.1f%%] Included: %-25s | Weight: %2d | Added Value: %3.1f (Fractional)%n", 
                        fraction * 100, s.name, remaining, addedVal);
                break;
            }
        }
        System.out.println("  " + "-".repeat(75));
        System.out.printf("  [OK] Total Optimized Resume Impact Value: %.2f%n", totalValue);
    }


    
    
    
    static class HuffmanNode implements Comparable<HuffmanNode> {
        char ch;
        int freq;
        HuffmanNode left, right;
        HuffmanNode(char ch, int freq) {
            this.ch = ch; this.freq = freq;
        }
        HuffmanNode(int freq, HuffmanNode left, HuffmanNode right) {
            this.freq = freq; this.left = left; this.right = right;
        }
        @Override public int compareTo(HuffmanNode o) {
            return Integer.compare(this.freq, o.freq);
        }
    }

    public static void demonstrateHuffman(Scanner sc) {
        System.out.println("\n  Text Compression Preview");
        
        System.out.print("  Enter text to compress (e.g. JOBMATCH_RECRUITMENT): ");
        String text = sc.nextLine().trim();
        if (text.isEmpty()) text = "JOBMATCH_RECRUITMENT";

        
        Map<Character, Integer> freqMap = new HashMap<>();
        for (char c : text.toCharArray()) {
            freqMap.put(c, freqMap.getOrDefault(c, 0) + 1);
        }

        PriorityQueue<HuffmanNode> pq = new PriorityQueue<>();
        for (Map.Entry<Character, Integer> entry : freqMap.entrySet()) {
            pq.add(new HuffmanNode(entry.getKey(), entry.getValue()));
        }

        while (pq.size() > 1) {
            HuffmanNode left = pq.poll();
            HuffmanNode right = pq.poll();
            pq.add(new HuffmanNode(left.freq + right.freq, left, right));
        }

        HuffmanNode root = pq.poll();
        Map<Character, String> codes = new HashMap<>();
        generateHuffmanCodes(root, "", codes);

        System.out.println("\n  Compression Codes:");
        System.out.println("  " + "-".repeat(30));
        for (Map.Entry<Character, String> entry : codes.entrySet()) {
            System.out.printf("    Character '%c' -> Code: %s%n", entry.getKey(), entry.getValue());
        }
        System.out.println("  " + "-".repeat(30));

        
        StringBuilder encoded = new StringBuilder();
        for (char c : text.toCharArray()) {
            encoded.append(codes.get(c));
        }

        int origBits = text.length() * 8;
        int compBits = encoded.length();
        double ratio = (double) compBits / origBits * 100;

        System.out.println("  Original Text  : " + text);
        System.out.println("  Encoded Binary : " + encoded);
        System.out.println("  Original Size  : " + origBits + " bits");
        System.out.println("  Compressed Size: " + compBits + " bits");
        System.out.printf("  [OK] Compression Ratio: %.2f%%%n", ratio);
    }

    private static void generateHuffmanCodes(HuffmanNode node, String code, Map<Character, String> codes) {
        if (node == null) return;
        if (node.left == null && node.right == null) {
            codes.put(node.ch, code);
            return;
        }
        generateHuffmanCodes(node.left, code + "0", codes);
        generateHuffmanCodes(node.right, code + "1", codes);
    }


    
    
    
    public static void demonstrateCoinChange(Scanner sc) {
        System.out.println("\n  Skill Credit Calculator");
        
        int[] notes = {2000, 500, 200, 100, 50, 20, 10, 5, 2, 1};
        System.out.println("  Standard Credit Notes Available: " + Arrays.toString(notes));
        System.out.print("  Enter Total Skill Credits required: ");
        int amount = safeInt(sc);

        int remaining = amount;
        Map<Integer, Integer> count = new LinkedHashMap<>();

        for (int note : notes) {
            if (remaining >= note) {
                int qty = remaining / note;
                count.put(note, qty);
                remaining %= note;
            }
        }

        System.out.println("\n  Recommended Distribution:");
        System.out.println("  " + "-".repeat(45));
        int totalNotes = 0;
        for (Map.Entry<Integer, Integer> entry : count.entrySet()) {
            System.out.printf("    Rs.%-4d Notes : %d%n", entry.getKey(), entry.getValue());
            totalNotes += entry.getValue();
        }
        System.out.println("  " + "-".repeat(45));
        System.out.println("  [OK] Total Notes Used: " + totalNotes);
    }


    
    
    
    static class Certification {
        String name;
        int cost;
        int value;
        Certification(String n, int c, int v) {
            this.name = n; this.cost = c; this.value = v;
        }
    }

    public static void demonstrate01Knapsack(Scanner sc) {
        System.out.println("\n  Certification Planner");

        List<Certification> certs = new ArrayList<>();
        certs.add(new Certification("Oracle Java Professional (OCP)", 15, 80));
        certs.add(new Certification("AWS Solution Architect", 20, 100));
        certs.add(new Certification("Certified Kubernetes Admin (CKA)", 30, 140));
        certs.add(new Certification("Scrum Alliance Master", 10, 50));

        System.out.println("  Available Professional Certifications:");
        for (int i = 0; i < certs.size(); i++) {
            Certification c = certs.get(i);
            System.out.printf("    %d. %-32s | Cost (Days): %2d | Value: %3d%n",
                    i + 1, c.name, c.cost, c.value);
        }

        System.out.print("\n  Enter Maximum Days Available for certification (e.g. 40): ");
        int maxW = safeInt(sc);

        int N = certs.size();
        int[][] dp = new int[N + 1][maxW + 1];

        for (int i = 1; i <= N; i++) {
            Certification cert = certs.get(i - 1);
            for (int w = 0; w <= maxW; w++) {
                if (cert.cost <= w) {
                    dp[i][w] = Math.max(dp[i - 1][w], dp[i - 1][w - cert.cost] + cert.value);
                } else {
                    dp[i][w] = dp[i - 1][w];
                }
            }
        }

        
        List<Certification> selected = new ArrayList<>();
        int w = maxW;
        for (int i = N; i > 0; i--) {
            if (dp[i][w] != dp[i - 1][w]) {
                Certification cert = certs.get(i - 1);
                selected.add(cert);
                w -= cert.cost;
            }
        }

        System.out.println("\n  [OK] Best Combination Selected:");
        System.out.println("  " + "-".repeat(70));
        for (Certification c : selected) {
            System.out.printf("    -> %-35s | Cost: %2d days | Value Boost: %3d%n", c.name, c.cost, c.value);
        }
        System.out.println("  " + "-".repeat(70));
        System.out.println("  [OK] Total Optimized Value Boost achieved: " + dp[N][maxW]);
    }


    
    
    
    public static void demonstrateLCS(Scanner sc, List<Candidate> candidates, List<Job> jobs) {
        System.out.println("\n  Candidate Skill Match");
        
        System.out.print("  Enter candidate skills: ");
        String a = sc.nextLine().trim();
        System.out.print("  Enter job required skills: ");
        String b = sc.nextLine().trim();

        if (a.isEmpty()) a = "Java,Python,SQL,AWS";
        if (b.isEmpty()) b = "JavaScript,Python,Docker,SQL";

        int m = a.length();
        int n = b.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }

        
        StringBuilder sb = new StringBuilder();
        int i = m, j = n;
        while (i > 0 && j > 0) {
            if (a.charAt(i - 1) == b.charAt(j - 1)) {
                sb.append(a.charAt(i - 1));
                i--; j--;
            } else if (dp[i - 1][j] >= dp[i][j - 1]) {
                i--;
            } else {
                j--;
            }
        }
        String lcs = sb.reverse().toString();

        System.out.println("\n  Match analysis complete.");
        System.out.println("  Common sequence length: " + dp[m][n]);
        System.out.println("  Common sequence: \"" + lcs + "\"");
    }


    
    
    
    public static void demonstrateLIS(Scanner sc) {
        System.out.println("\n  Salary Growth Pattern");
        
        
        int[] salaries = {8, 12, 10, 15, 14, 20, 18, 30, 25};
        System.out.println("  Career Salary Steps Data (LPA): " + Arrays.toString(salaries));

        int n = salaries.length;
        int[] dp = new int[n];
        Arrays.fill(dp, 1);

        for (int i = 1; i < n; i++) {
            for (int j = 0; j < i; j++) {
                if (salaries[i] > salaries[j]) {
                    dp[i] = Math.max(dp[i], dp[j] + 1);
                }
            }
        }

        int lisLength = 0;
        for (int val : dp) {
            if (val > lisLength) lisLength = val;
        }

        System.out.println("\n  Growth path length: " + lisLength);
        System.out.println("  One such progression pathway is of size " + lisLength + ".");
    }


    
    
    
    public static void demonstrateEditDistance(Scanner sc) {
        System.out.println("\n  Fuzzy Skill Matching");
        
        System.out.print("  Enter String 1: ");
        String s1 = sc.nextLine().trim();
        System.out.print("  Enter String 2: ");
        String s2 = sc.nextLine().trim();

        if (s1.isEmpty()) s1 = "Javacript";
        if (s2.isEmpty()) s2 = "JavaScript";

        int m = s1.length();
        int n = s2.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 0; i <= m; i++) dp[i][0] = i;
        for (int j = 0; j <= n; j++) dp[0][j] = j;

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(
                            dp[i - 1][j - 1], 
                            Math.min(
                                    dp[i - 1][j],   
                                    dp[i][j - 1]    
                            )
                    );
                }
            }
        }

        System.out.println("\n  Edit Distance between \"" + s1 + "\" and \"" + s2 + "\" is: " + dp[m][n]);
        System.out.println("  Fuzzy Match Similarity: " + (100 - (dp[m][n] * 100 / Math.max(m, n))) + "%");
    }


    
    
    
    public static void demonstrateMatrixChain(Scanner sc) {
        System.out.println("\n  Assessment Stage Optimizer");
        
        
        int[] arr = {10, 20, 30, 40, 30};
        System.out.println("  Assessment Stage Matrix Chain Dimensions: " + Arrays.toString(arr));

        int n = arr.length;
        int[][] m = new int[n][n];

        
        for (int i = 1; i < n; i++) m[i][i] = 0;

        
        for (int L = 2; L < n; L++) {
            for (int i = 1; i < n - L + 1; i++) {
                int j = i + L - 1;
                m[i][j] = Integer.MAX_VALUE;
                for (int k = i; k <= j - 1; k++) {
                    int q = m[i][k] + m[k + 1][j] + arr[i - 1] * arr[k] * arr[j];
                    if (q < m[i][j]) {
                        m[i][j] = q;
                    }
                }
            }
        }

        System.out.println("\n  [OK] Minimum multiplication scalar computations required: " + m[1][n - 1]);
    }


    
    
    
    public static void greedyVsDPComparison() {
        System.out.println("\n  Optimization Strategy Comparison");
        System.out.println("\n  Fast Local Choice Strategy:");
        System.out.println("    - Makes the locally optimal choice at each stage.");
        System.out.println("    - Fast, O(N log N) or O(N), but does not guarantee global optimum for all problems.");
        System.out.println("    - Works when each immediate best choice supports the final result.");
        System.out.println("    - Examples: resume space planning, compression, and route planning.");
        System.out.println("\n  Complete Planning Strategy:");
        System.out.println("    - Explores all subproblems and stores their results to avoid redundant calculations.");
        System.out.println("    - Guarantees the globally optimal solution.");
        System.out.println("    - Useful when smaller decisions repeat across the larger problem.");
        System.out.println("    - Complexity is typically O(N*W) or O(N^2), slower but complete.");
        System.out.println("    - Examples: certification planning, skill matching, and fuzzy text matching.");
    }

    private static int safeInt(Scanner sc) {
        while (true) {
            try {
                String line = sc.nextLine().trim();
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.print("  [!] Please enter a valid number: ");
            }
        }
    }
}
