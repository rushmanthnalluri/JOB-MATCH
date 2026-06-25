package sorting;
import models.Candidate;
import models.Job;

import java.util.*;













public class SortingAlgorithms {

    
    
    
    public static void mergeSort(List<Candidate> list, Comparator<Candidate> comp) {
        if (list.size() < 2) return;
        int mid = list.size() / 2;
        List<Candidate> left = new ArrayList<>(list.subList(0, mid));
        List<Candidate> right = new ArrayList<>(list.subList(mid, list.size()));
        
        mergeSort(left, comp);
        mergeSort(right, comp);
        merge(list, left, right, comp);
    }

    private static void merge(List<Candidate> list, List<Candidate> left, List<Candidate> right, Comparator<Candidate> comp) {
        int i = 0, j = 0, k = 0;
        while (i < left.size() && j < right.size()) {
            if (comp.compare(left.get(i), right.get(j)) <= 0) {
                list.set(k++, left.get(i++));
            } else {
                list.set(k++, right.get(j++));
            }
        }
        while (i < left.size()) list.set(k++, left.get(i++));
        while (j < right.size()) list.set(k++, right.get(j++));
    }


    
    
    
    public static void quickSort(List<Candidate> list, Comparator<Candidate> comp) {
        if (list == null || list.size() < 2) return;
        qSort(list, 0, list.size() - 1, comp);
    }

    private static void qSort(List<Candidate> list, int low, int high, Comparator<Candidate> comp) {
        if (low < high) {
            int pIdx = partitionRandomHoare(list, low, high, comp);
            qSort(list, low, pIdx, comp);
            qSort(list, pIdx + 1, high, comp);
        }
    }

    private static int partitionRandomHoare(List<Candidate> list, int low, int high, Comparator<Candidate> comp) {
        
        int rand = low + new Random().nextInt(high - low + 1);
        swap(list, low, rand);
        Candidate pivot = list.get(low);

        int i = low - 1;
        int j = high + 1;

        while (true) {
            do { i++; } while (comp.compare(list.get(i), pivot) < 0);
            do { j--; } while (comp.compare(list.get(j), pivot) > 0);
            if (i >= j) return j;
            swap(list, i, j);
        }
    }

    private static void swap(List<Candidate> list, int i, int j) {
        Candidate temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }


    
    
    
    public static void heapSort(List<Candidate> list, Comparator<Candidate> comp) {
        int n = list.size();
        
        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(list, n, i, comp);
        }
        
        for (int i = n - 1; i > 0; i--) {
            swap(list, 0, i);
            heapify(list, i, 0, comp);
        }
    }

    private static void heapify(List<Candidate> list, int n, int i, Comparator<Candidate> comp) {
        int largest = i;
        int l = 2 * i + 1;
        int r = 2 * i + 2;

        if (l < n && comp.compare(list.get(l), list.get(largest)) > 0) largest = l;
        if (r < n && comp.compare(list.get(r), list.get(largest)) > 0) largest = r;

        if (largest != i) {
            swap(list, i, largest);
            heapify(list, n, largest, comp);
        }
    }


    
    
    
    public static List<Candidate> countingSortBySalary(List<Candidate> list) {
        if (list.isEmpty()) return list;

        
        int min = list.get(0).expectedSalary;
        int max = list.get(0).expectedSalary;
        for (Candidate c : list) {
            if (c.expectedSalary < min) min = c.expectedSalary;
            if (c.expectedSalary > max) max = c.expectedSalary;
        }

        
        int range = max - min + 1;
        if (range > 10000000) {
            
            quickSort(list, Comparator.comparingInt(c -> c.expectedSalary));
            return list;
        }

        int[] count = new int[range];
        for (Candidate c : list) {
            count[c.expectedSalary - min]++;
        }

        for (int i = 1; i < range; i++) {
            count[i] += count[i - 1];
        }

        Candidate[] output = new Candidate[list.size()];
        for (int i = list.size() - 1; i >= 0; i--) {
            Candidate c = list.get(i);
            output[count[c.expectedSalary - min] - 1] = c;
            count[c.expectedSalary - min]--;
        }

        return Arrays.asList(output);
    }


    
    
    
    public static void radixSortByExperience(List<Candidate> list) {
        if (list.isEmpty()) return;

        
        int max = list.get(0).experience;
        for (Candidate c : list) {
            if (c.experience > max) max = c.experience;
        }

        
        for (int exp = 1; max / exp > 0; exp *= 10) {
            countingSortForRadix(list, exp);
        }
    }

    private static void countingSortForRadix(List<Candidate> list, int exp) {
        int n = list.size();
        Candidate[] output = new Candidate[n];
        int[] count = new int[10];

        for (int i = 0; i < n; i++) {
            int digit = (list.get(i).experience / exp) % 10;
            count[digit]++;
        }

        for (int i = 1; i < 10; i++) {
            count[i] += count[i - 1];
        }

        for (int i = n - 1; i >= 0; i--) {
            int digit = (list.get(i).experience / exp) % 10;
            output[count[digit] - 1] = list.get(i);
            count[digit]--;
        }

        for (int i = 0; i < n; i++) {
            list.set(i, output[i]);
        }
    }


    
    
    
    public static List<Candidate> rankCandidates(List<Candidate> candidates, String targetTitle, String[] requiredSkills) {
        
        Job dummyJob = new Job("temp", "temp", targetTitle, "temp", requiredSkills, 0, 0, "temp", "temp");
        
        
        Comparator<Candidate> scoreDescComp = (c1, c2) -> {
            int score1 = c1.computeMatchScore(dummyJob);
            int score2 = c2.computeMatchScore(dummyJob);
            return Integer.compare(score2, score1); 
        };

        
        mergeSort(candidates, scoreDescComp);
        return candidates;
    }


    
    
    
    public static void demonstrateSorting(Scanner sc, List<Candidate> candidates) {
        System.out.println("\n  Candidate Sorting");

        if (candidates.isEmpty()) {
            System.out.println("  No candidates loaded.");
            return;
        }

        while (true) {
            System.out.println("\n  Sorting Options:");
            System.out.println("  1. Sort by Expected Salary (Merge Sort)");
            System.out.println("  2. Sort by Experience (Quick Sort - Hoare)");
            System.out.println("  3. Sort by Name (Heap Sort)");
            System.out.println("  4. Sort by Salary Range (Counting Sort)");
            System.out.println("  5. Sort by Experience digits (Radix Sort)");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int ch = safeInt(sc);
            List<Candidate> temp = new ArrayList<>(candidates);

            switch (ch) {
                case 1:
                    mergeSort(temp, Comparator.comparingInt(c -> c.expectedSalary));
                    System.out.println("\n  [OK] Sorted by Expected Salary (Ascending):");
                    for (Candidate c : temp) System.out.println("    " + c);
                    break;
                case 2:
                    quickSort(temp, Comparator.comparingInt(c -> c.experience));
                    System.out.println("\n  [OK] Sorted by Experience years (Ascending):");
                    for (Candidate c : temp) System.out.println("    " + c);
                    break;
                case 3:
                    heapSort(temp, Comparator.comparing(c -> c.name));
                    System.out.println("\n  [OK] Sorted by Name alphabetically:");
                    for (Candidate c : temp) System.out.println("    " + c);
                    break;
                case 4:
                    temp = countingSortBySalary(temp);
                    System.out.println("\n  [OK] Sorted by Expected Salary (Counting Sort):");
                    for (Candidate c : temp) System.out.println("    " + c);
                    break;
                case 5:
                    radixSortByExperience(temp);
                    System.out.println("\n  [OK] Sorted by Experience years (Radix Sort):");
                    for (Candidate c : temp) System.out.println("    " + c);
                    break;
                case 0:
                    return;
                default:
                    System.out.println("  Invalid choice.");
            }
        }
    }


    
    
    
    public static void runBenchmark(List<Candidate> originalCandidates) {
        System.out.println("\n  Sorting Performance Check");
        
        int benchmarkSize = 5000;
        System.out.println("  Generating " + benchmarkSize + " dummy candidates for benchmark...");
        
        List<Candidate> dataset = new ArrayList<>();
        Random rand = new Random();
        String[] skillSet = {"Java", "Python", "React", "AWS", "SQL"};

        for (int i = 0; i < benchmarkSize; i++) {
            dataset.add(new Candidate(
                    "C" + i,
                    "Candidate_" + i,
                    "cand_" + i + "@email.com",
                    skillSet,
                    rand.nextInt(20), 
                    300000 + rand.nextInt(2700000) 
            ));
        }

        System.out.println("  Running benchmarks (sorting by expected salary)...");

        
        List<Candidate> ds1 = new ArrayList<>(dataset);
        long t1 = System.nanoTime();
        mergeSort(ds1, Comparator.comparingInt(c -> c.expectedSalary));
        long t2 = System.nanoTime();
        double tMerge = (t2 - t1) / 1e6;

        
        List<Candidate> ds2 = new ArrayList<>(dataset);
        long t3 = System.nanoTime();
        quickSort(ds2, Comparator.comparingInt(c -> c.expectedSalary));
        long t4 = System.nanoTime();
        double tQuick = (t4 - t3) / 1e6;

        
        List<Candidate> ds3 = new ArrayList<>(dataset);
        long t5 = System.nanoTime();
        heapSort(ds3, Comparator.comparingInt(c -> c.expectedSalary));
        long t6 = System.nanoTime();
        double tHeap = (t6 - t5) / 1e6;

        
        List<Candidate> ds4 = new ArrayList<>(dataset);
        long t7 = System.nanoTime();
        countingSortBySalary(ds4);
        long t8 = System.nanoTime();
        double tCount = (t8 - t7) / 1e6;

        
        List<Candidate> ds5 = new ArrayList<>(dataset);
        long t9 = System.nanoTime();
        radixSortByExperience(ds5);
        long t10 = System.nanoTime();
        double tRadix = (t10 - t9) / 1e6;

        System.out.println("\n  Performance Results on " + benchmarkSize + " elements:");
        System.out.println("  " + "-".repeat(60));
        System.out.printf("  %-25s : %10.2f ms   (Complexity: O(N log N))%n", "Merge Sort", tMerge);
        System.out.printf("  %-25s : %10.2f ms   (Complexity: O(N log N))%n", "Quick Sort", tQuick);
        System.out.printf("  %-25s : %10.2f ms   (Complexity: O(N log N))%n", "Heap Sort", tHeap);
        System.out.printf("  %-25s : %10.2f ms   (Complexity: O(N + K))%n", "Counting Sort", tCount);
        System.out.printf("  %-25s : %10.2f ms   (Complexity: O(N * d) - sorting exp)%n", "Radix Sort", tRadix);
        System.out.println("  " + "-".repeat(60));
        System.out.println("\n  Observations:");
        System.out.println("  - Counting Sort is extremely fast when range K is within limits.");
        System.out.println("  - Quick Sort performs very well with random pivot partitioning.");
        System.out.println("  - Merge Sort is stable and consistent, whereas Heap Sort runs in-place.");
    }

    private static int safeInt(Scanner sc) {
        while (true) {
            try {
                String line = sc.nextLine().trim();
                return Integer.parseInt(line);
            } catch (Exception e) {
                System.out.print("  [!] Please enter a valid number: ");
            }
        }
    }
}
