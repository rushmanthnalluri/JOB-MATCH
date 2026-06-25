package graphs;

import java.util.*;













public class ShortestPaths {

    
    static class Edge {
        String src, dest;
        int weight;
        Edge(String src, String dest, int weight) {
            this.src = src; this.dest = dest; this.weight = weight;
        }
    }

    
    private static final String[] SKILLS = {
        "Java", "Spring Boot", "Microservices", "Docker", "Kubernetes",
        "JavaScript", "TypeScript", "React", "Node.js", "SQL", "NoSQL", "Deep Learning"
    };

    
    private static Map<String, List<Edge>> adjList = new HashMap<>();
    private static List<Edge> allEdges = new ArrayList<>();

    static {
        
        for (String s : SKILLS) {
            adjList.put(s, new ArrayList<>());
        }
        
        
        addEdge("Java", "Spring Boot", 20);
        addEdge("Spring Boot", "Microservices", 30);
        addEdge("Java", "Microservices", 60); 
        addEdge("Microservices", "Docker", 15);
        addEdge("Docker", "Kubernetes", 25);
        addEdge("JavaScript", "TypeScript", 10);
        addEdge("TypeScript", "React", 15);
        addEdge("JavaScript", "React", 20);
        addEdge("React", "Node.js", 25);
        addEdge("JavaScript", "Node.js", 30);
        addEdge("Node.js", "NoSQL", 15);
        addEdge("SQL", "NoSQL", 20);
        addEdge("NoSQL", "Docker", 20);
        addEdge("Java", "SQL", 15);
        addEdge("TypeScript", "Node.js", 15);
    }

    private static void addEdge(String src, String dest, int w) {
        Edge e = new Edge(src, dest, w);
        adjList.putIfAbsent(src, new ArrayList<>());
        adjList.putIfAbsent(dest, new ArrayList<>());
        adjList.get(src).add(e);
        allEdges.add(e);
    }

    
    
    
    public static void demonstrateDijkstra(Scanner sc) {
        System.out.println("\n  Career Path Finder");
        
        System.out.print("  Enter Starting Skill (e.g. Java, JavaScript): ");
        String start = matchSkill(sc.nextLine().trim());
        System.out.print("  Enter Target Role/Skill (e.g. Kubernetes, React): ");
        String target = matchSkill(sc.nextLine().trim());

        if (start == null || target == null) {
            System.out.println("  [!] Invalid start or target skill name.");
            return;
        }

        runDijkstra(start, target);
    }

    static class DijkstraNode implements Comparable<DijkstraNode> {
        String vertex;
        int dist;
        DijkstraNode(String v, int d) {
            this.vertex = v; this.dist = d;
        }
        @Override public int compareTo(DijkstraNode o) {
            return Integer.compare(this.dist, o.dist);
        }
    }

    private static void runDijkstra(String start, String target) {
        PriorityQueue<DijkstraNode> pq = new PriorityQueue<>();
        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> parent = new HashMap<>();
        Set<String> visited = new HashSet<>();

        for (String s : adjList.keySet()) {
            dist.put(s, Integer.MAX_VALUE);
        }

        dist.put(start, 0);
        pq.add(new DijkstraNode(start, 0));

        while (!pq.isEmpty()) {
            DijkstraNode curr = pq.poll();
            String u = curr.vertex;

            if (visited.contains(u)) continue;
            visited.add(u);

            if (u.equals(target)) break;

            for (Edge e : adjList.getOrDefault(u, new ArrayList<>())) {
                if (!visited.contains(e.dest)) {
                    int newDist = dist.get(u) + e.weight;
                    if (newDist < dist.get(e.dest)) {
                        dist.put(e.dest, newDist);
                        parent.put(e.dest, u);
                        pq.add(new DijkstraNode(e.dest, newDist));
                    }
                }
            }
        }

        if (dist.get(target) == Integer.MAX_VALUE) {
            System.out.println("\n  [X] No career learning path from " + start + " to " + target);
        } else {
            List<String> path = new ArrayList<>();
            String step = target;
            while (step != null) {
                path.add(0, step);
                step = parent.get(step);
            }
            System.out.println("\n  [OK] Career Learning Path Found:");
            System.out.println("    " + String.join(" -> ", path));
            System.out.println("    Total estimated learning hours required: " + dist.get(target) + " hrs");
        }
    }


    
    
    
    public static void demonstrateBellmanFord(Scanner sc) {
        System.out.println("\n  Skill Synergy Finder");
        
        System.out.print("  Enter Starting Skill (e.g. Java): ");
        String start = matchSkill(sc.nextLine().trim());
        System.out.print("  Enter Target Skill (e.g. Kubernetes): ");
        String target = matchSkill(sc.nextLine().trim());

        if (start == null || target == null) {
            System.out.println("  [!] Invalid skill name.");
            return;
        }

        
        
        List<Edge> edgesWithSynergy = new ArrayList<>(allEdges);
        
        for (int i = 0; i < edgesWithSynergy.size(); i++) {
            Edge old = edgesWithSynergy.get(i);
            if (old.src.equals("Microservices") && old.dest.equals("Docker")) {
                edgesWithSynergy.set(i, new Edge("Microservices", "Docker", -5)); 
            } else if (old.src.equals("TypeScript") && old.dest.equals("React")) {
                edgesWithSynergy.set(i, new Edge("TypeScript", "React", -8)); 
            }
        }

        runBellmanFord(edgesWithSynergy, start, target);
    }

    private static void runBellmanFord(List<Edge> edges, String start, String target) {
        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> parent = new HashMap<>();

        for (String s : adjList.keySet()) {
            dist.put(s, 1000000); 
        }
        dist.put(start, 0);

        int V = adjList.size();
        
        for (int i = 1; i < V; i++) {
            for (Edge e : edges) {
                if (dist.get(e.src) != 1000000 && dist.get(e.src) + e.weight < dist.get(e.dest)) {
                    dist.put(e.dest, dist.get(e.src) + e.weight);
                    parent.put(e.dest, e.src);
                }
            }
        }

        
        boolean cycle = false;
        for (Edge e : edges) {
            if (dist.get(e.src) != 1000000 && dist.get(e.src) + e.weight < dist.get(e.dest)) {
                cycle = true;
                break;
            }
        }

        if (cycle) {
            System.out.println("\n  [!] Alert: Skill Network contains an infinite synergy loop (Negative Cycle)!");
            System.out.println("      Learning these skills would theoretically take negative infinite time!");
            return;
        }

        if (dist.get(target) == 1000000) {
            System.out.println("\n  [X] No learning path from " + start + " to " + target);
        } else {
            List<String> path = new ArrayList<>();
            String step = target;
            while (step != null) {
                path.add(0, step);
                step = parent.get(step);
            }
            System.out.println("\n  [OK] Career Path Found with Synergies (Negative weights):");
            System.out.println("    " + String.join(" -> ", path));
            System.out.println("    Estimated net learning effort: " + dist.get(target) + " units");
        }
    }


    
    
    
    public static void demonstrateFloydWarshall(Scanner sc) {
        System.out.println("\n  Skill Distance Matrix");

        int V = SKILLS.length;
        int[][] dist = new int[V][V];
        String[][] path = new String[V][V];

        
        for (int i = 0; i < V; i++) {
            for (int j = 0; j < V; j++) {
                if (i == j) {
                    dist[i][j] = 0;
                } else {
                    dist[i][j] = 1000000; 
                }
                path[i][j] = "";
            }
        }

        
        for (Edge e : allEdges) {
            int uIdx = getSkillIdx(e.src);
            int vIdx = getSkillIdx(e.dest);
            if (uIdx != -1 && vIdx != -1) {
                dist[uIdx][vIdx] = e.weight;
            }
        }

        
        for (int k = 0; k < V; k++) {
            for (int i = 0; i < V; i++) {
                for (int j = 0; j < V; j++) {
                    if (dist[i][k] != 1000000 && dist[k][j] != 1000000
                            && dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                    }
                }
            }
        }

        
        System.out.println("\n  All-Pairs Shortest Paths Matrix (Units of learning hours):");
        System.out.println("  " + "-".repeat(80));
        System.out.print("  Skill      ");
        for (int i = 0; i < Math.min(6, V); i++) {
            System.out.printf("| %-10.10s ", SKILLS[i]);
        }
        System.out.println("|");
        System.out.println("  " + "-".repeat(80));
        
        for (int i = 0; i < Math.min(6, V); i++) {
            System.out.printf("  %-10.10s ", SKILLS[i]);
            for (int j = 0; j < Math.min(6, V); j++) {
                int d = dist[i][j];
                if (d == 1000000) {
                    System.out.printf("| %-10s ", "INF");
                } else {
                    System.out.printf("| %-10d ", d);
                }
            }
            System.out.println("|");
        }
        System.out.println("  " + "-".repeat(80));
    }


    
    
    
    public static void compareAlgorithms() {
        System.out.println("\n  Path Finder Performance Check");

        int iterations = 10000;
        String start = "Java";
        String target = "Kubernetes";

        System.out.println("  Running path checks " + iterations + " times...");

        
        long t1 = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            runDijkstraDry(start, target);
        }
        long t2 = System.nanoTime();
        double dijkstraTime = (t2 - t1) / 1e6;

        
        long t3 = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            runBellmanFordDry(allEdges, start, target);
        }
        long t4 = System.nanoTime();
        double bfTime = (t4 - t3) / 1e6;

        
        long t5 = System.nanoTime();
        for (int i = 0; i < iterations / 100; i++) {
            runFloydWarshallDry();
        }
        long t6 = System.nanoTime();
        double fwTime = ((t6 - t5) / 1e6) * 100; 

        System.out.println("\n  Performance Results (" + iterations + " runs):");
        System.out.println("  " + "-".repeat(50));
        System.out.printf("  %-25s : %10.2f ms%n", "Fast path finder", dijkstraTime);
        System.out.printf("  %-25s : %10.2f ms%n", "Synergy-aware finder", bfTime);
        System.out.printf("  %-25s : %10.2f ms%n", "All-pairs finder", fwTime);
        System.out.println("  " + "-".repeat(50));
        System.out.println("\n  Conclusion: use the fast path finder for normal single-target searches.");
        System.out.println("  Use the synergy-aware finder when shortcuts or credits are present.");
        System.out.println("  Use the all-pairs finder when many skill pairs must be compared.");
    }

    private static void runDijkstraDry(String start, String target) {
        PriorityQueue<DijkstraNode> pq = new PriorityQueue<>();
        Map<String, Integer> dist = new HashMap<>();
        for (String s : adjList.keySet()) dist.put(s, Integer.MAX_VALUE);
        dist.put(start, 0);
        pq.add(new DijkstraNode(start, 0));
        while (!pq.isEmpty()) {
            DijkstraNode curr = pq.poll();
            String u = curr.vertex;
            if (u.equals(target)) break;
            for (Edge e : adjList.getOrDefault(u, new ArrayList<>())) {
                int newDist = dist.get(u) + e.weight;
                if (newDist < dist.get(e.dest)) {
                    dist.put(e.dest, newDist);
                    pq.add(new DijkstraNode(e.dest, newDist));
                }
            }
        }
    }

    private static void runBellmanFordDry(List<Edge> edges, String start, String target) {
        Map<String, Integer> dist = new HashMap<>();
        for (String s : adjList.keySet()) dist.put(s, 1000000);
        dist.put(start, 0);
        int V = adjList.size();
        for (int i = 1; i < V; i++) {
            for (Edge e : edges) {
                if (dist.get(e.src) != 1000000 && dist.get(e.src) + e.weight < dist.get(e.dest)) {
                    dist.put(e.dest, dist.get(e.src) + e.weight);
                }
            }
        }
    }

    private static void runFloydWarshallDry() {
        int V = SKILLS.length;
        int[][] dist = new int[V][V];
        for (int i = 0; i < V; i++) {
            for (int j = 0; j < V; j++) {
                dist[i][j] = (i == j) ? 0 : 1000000;
            }
        }
        for (Edge e : allEdges) {
            int u = getSkillIdx(e.src);
            int v = getSkillIdx(e.dest);
            if (u != -1 && v != -1) dist[u][v] = e.weight;
        }
        for (int k = 0; k < V; k++) {
            for (int i = 0; i < V; i++) {
                for (int j = 0; j < V; j++) {
                    if (dist[i][k] != 1000000 && dist[k][j] != 1000000
                            && dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                    }
                }
            }
        }
    }


    
    private static String matchSkill(String input) {
        for (String s : SKILLS) {
            if (s.equalsIgnoreCase(input)) return s;
        }
        return null;
    }

    private static int getSkillIdx(String name) {
        for (int i = 0; i < SKILLS.length; i++) {
            if (SKILLS[i].equalsIgnoreCase(name)) return i;
        }
        return -1;
    }
}
