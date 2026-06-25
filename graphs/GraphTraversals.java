package graphs;
import models.Skill;
import java.util.*;
















public class GraphTraversals {

    
    static class SkillGraph {
        Map<String, List<Edge>> adjList = new HashMap<>();

        static class Edge {
            String dest;
            int weight;
            Edge(String dest, int weight) {
                this.dest = dest;
                this.weight = weight;
            }
        }

        void addVertex(String label) {
            adjList.putIfAbsent(label, new ArrayList<>());
        }

        void addEdge(String src, String dest, int weight, boolean bidirectional) {
            addVertex(src);
            addVertex(dest);
            adjList.get(src).add(new Edge(dest, weight));
            if (bidirectional) {
                adjList.get(dest).add(new Edge(src, weight));
            }
        }

        List<String> getVertices() {
            return new ArrayList<>(adjList.keySet());
        }
    }

    
    private static SkillGraph undirectedSkillGraph = new SkillGraph();
    private static SkillGraph directedSkillGraph = new SkillGraph();

    
    private static void buildGraphs(List<Skill> skills) {
        undirectedSkillGraph.adjList.clear();
        directedSkillGraph.adjList.clear();

        
        for (Skill s : skills) {
            undirectedSkillGraph.addVertex(s.name);
            directedSkillGraph.addVertex(s.name);
        }

        
        
        
        
        
        for (Skill s : skills) {
            for (String rel : s.related) {
                String target = rel.trim();
                if (target.isEmpty()) continue;

                
                boolean exists = false;
                for (Skill other : skills) {
                    if (other.name.equalsIgnoreCase(target)) {
                        target = other.name; 
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    undirectedSkillGraph.addVertex(target);
                    directedSkillGraph.addVertex(target);
                }

                int weight = 3; 
                String sNameLower = s.name.toLowerCase();
                String targetLower = target.toLowerCase();
                
                if (sNameLower.contains("java") && targetLower.contains("spring")) weight = 2;
                else if (sNameLower.contains("javascript") && targetLower.contains("react")) weight = 1;
                else if (sNameLower.contains("react") && targetLower.contains("typescript")) weight = 1;
                else if (sNameLower.contains("dsa") && targetLower.contains("algorithm")) weight = 2;
                else if (sNameLower.contains("machine learning") && targetLower.contains("deep learning")) weight = 4;
                else if (sNameLower.contains("docker") && targetLower.contains("kubernetes")) weight = 2;
                else if (sNameLower.contains("spring boot") && targetLower.contains("microservices")) weight = 3;

                
                undirectedSkillGraph.addEdge(s.name, target, weight, true);
                
                
                directedSkillGraph.addEdge(s.name, target, weight, false);
            }
        }
    }

    
    
    
    public static void demonstrateBFSDFS(Scanner sc, List<Skill> skills) {
        System.out.println("\n  Skill Network Explorer");
        buildGraphs(skills);

        List<String> vertices = undirectedSkillGraph.getVertices();
        if (vertices.isEmpty()) {
            System.out.println("  No skills data available.");
            return;
        }

        while (true) {
            System.out.println("\n  Skill Network Options:");
            System.out.println("  1. Find Shortest Path by Hop Distance (BFS)");
            System.out.println("  2. Discover Connected Skill Clusters (DFS)");
            System.out.println("  3. List All Skills in Network");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int ch = safeInt(sc);
            switch (ch) {
                case 1:
                    System.out.print("  Enter Source Skill: ");
                    String src = sc.nextLine().trim();
                    System.out.print("  Enter Destination Skill: ");
                    String dest = sc.nextLine().trim();
                    
                    
                    String realSrc = findMatch(src, vertices);
                    String realDest = findMatch(dest, vertices);

                    if (realSrc == null || realDest == null) {
                        System.out.println("  [!] One or both skills not found in network.");
                    } else {
                        runBFS(realSrc, realDest);
                    }
                    break;
                case 2:
                    runDFSComponents();
                    break;
                case 3:
                    System.out.println("  Skills in Network (" + vertices.size() + "):");
                    for (int i = 0; i < vertices.size(); i++) {
                        System.out.print(vertices.get(i) + (i == vertices.size() - 1 ? "" : ", "));
                        if ((i + 1) % 6 == 0) System.out.println();
                    }
                    System.out.println();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("  Invalid choice.");
            }
        }
    }

    private static String findMatch(String name, List<String> vertices) {
        for (String v : vertices) {
            if (v.equalsIgnoreCase(name)) return v;
        }
        return null;
    }

    private static void runBFS(String start, String target) {
        Map<String, String> parent = new HashMap<>();
        Queue<String> q = new LinkedList<>();
        Set<String> visited = new HashSet<>();

        q.add(start);
        visited.add(start);
        boolean found = false;

        while (!q.isEmpty()) {
            String curr = q.poll();
            if (curr.equals(target)) {
                found = true;
                break;
            }

            for (SkillGraph.Edge e : undirectedSkillGraph.adjList.getOrDefault(curr, new ArrayList<>())) {
                if (!visited.contains(e.dest)) {
                    visited.add(e.dest);
                    parent.put(e.dest, curr);
                    q.add(e.dest);
                }
            }
        }

        if (found) {
            List<String> path = new ArrayList<>();
            String step = target;
            while (step != null) {
                path.add(0, step);
                step = parent.get(step);
            }
            System.out.println("\n  [OK] Path found: " + String.join(" -> ", path));
            System.out.println("    Hop count: " + (path.size() - 1));
        } else {
            System.out.println("  [X] No skill pathway exists between " + start + " and " + target);
        }
    }

    private static void runDFSComponents() {
        Set<String> visited = new HashSet<>();
        List<List<String>> components = new ArrayList<>();

        for (String v : undirectedSkillGraph.getVertices()) {
            if (!visited.contains(v)) {
                List<String> comp = new ArrayList<>();
                dfsVisit(v, visited, comp);
                components.add(comp);
            }
        }

        System.out.println("\n  Discovered " + components.size() + " Connected Skill Areas:");
        int id = 1;
        for (List<String> comp : components) {
            System.out.println("    Cluster #" + id++ + " (" + comp.size() + " skills): " + comp);
        }
    }

    private static void dfsVisit(String u, Set<String> visited, List<String> comp) {
        visited.add(u);
        comp.add(u);
        for (SkillGraph.Edge e : undirectedSkillGraph.adjList.getOrDefault(u, new ArrayList<>())) {
            if (!visited.contains(e.dest)) {
                dfsVisit(e.dest, visited, comp);
            }
        }
    }


    
    
    
    public static void demonstrateMST(Scanner sc, List<Skill> skills) {
        System.out.println("\n  Skill Connection Planner");

        if (undirectedSkillGraph.getVertices().isEmpty() && !skills.isEmpty()) {
            buildGraphs(skills);
        }
        
        List<String> vertices = undirectedSkillGraph.getVertices();
        if (vertices.isEmpty()) {
            System.out.println("  Graph empty. No skills data available.");
            return;
        }

        while (true) {
            System.out.println("\n  Skill Connection Options:");
            System.out.println("  1. Build low-cost skill connection plan");
            System.out.println("  2. Build connection plan from one starting skill");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int ch = safeInt(sc);
            switch (ch) {
                case 1:
                    runKruskals();
                    break;
                case 2:
                    runPrims();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("  Invalid choice.");
            }
        }
    }

    
    static class DSU {
        Map<String, String> parent = new HashMap<>();
        
        void makeSet(String val) {
            parent.put(val, val);
        }

        String find(String i) {
            if (parent.get(i).equals(i)) return i;
            
            String root = find(parent.get(i));
            parent.put(i, root);
            return root;
        }

        void union(String i, String j) {
            String rootI = find(i);
            String rootJ = find(j);
            if (!rootI.equals(rootJ)) {
                parent.put(rootI, rootJ);
            }
        }
    }

    static class KruskalEdge implements Comparable<KruskalEdge> {
        String u, v;
        int w;
        KruskalEdge(String u, String v, int w) {
            this.u = u; this.v = v; this.w = w;
        }
        @Override public int compareTo(KruskalEdge o) {
            return Integer.compare(this.w, o.w);
        }
    }

    private static void runKruskals() {
        List<KruskalEdge> edges = new ArrayList<>();
        Set<String> uniqueEdges = new HashSet<>();

        for (String u : undirectedSkillGraph.getVertices()) {
            for (SkillGraph.Edge e : undirectedSkillGraph.adjList.getOrDefault(u, new ArrayList<>())) {
                String key = u.compareTo(e.dest) < 0 ? u + "|" + e.dest : e.dest + "|" + u;
                if (!uniqueEdges.contains(key)) {
                    uniqueEdges.add(key);
                    edges.add(new KruskalEdge(u, e.dest, e.weight));
                }
            }
        }

        Collections.sort(edges);

        DSU dsu = new DSU();
        for (String v : undirectedSkillGraph.getVertices()) {
            dsu.makeSet(v);
        }

        List<KruskalEdge> mst = new ArrayList<>();
        int totalWeight = 0;

        for (KruskalEdge edge : edges) {
            if (!dsu.find(edge.u).equals(dsu.find(edge.v))) {
                dsu.union(edge.u, edge.v);
                mst.add(edge);
                totalWeight += edge.w;
            }
        }

        System.out.println("\n  Skill Connection Plan:");
        System.out.println("  " + "-".repeat(50));
        for (KruskalEdge edge : mst) {
            System.out.printf("    %-20s --[%2d]-- %-20s%n", edge.u, edge.w, edge.v);
        }
        System.out.println("  " + "-".repeat(50));
        System.out.println("  [OK] Total cost of spanning tree: " + totalWeight);
    }

    
    static class PrimNode implements Comparable<PrimNode> {
        String vertex;
        String parent;
        int key;
        PrimNode(String v, String p, int k) {
            this.vertex = v; this.parent = p; this.key = k;
        }
        @Override public int compareTo(PrimNode o) {
            return Integer.compare(this.key, o.key);
        }
    }

    private static void runPrims() {
        List<String> vertices = undirectedSkillGraph.getVertices();
        if (vertices.isEmpty()) return;

        String start = vertices.get(0);
        PriorityQueue<PrimNode> pq = new PriorityQueue<>();
        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> parent = new HashMap<>();
        Set<String> inMST = new HashSet<>();

        for (String v : vertices) {
            dist.put(v, Integer.MAX_VALUE);
        }

        dist.put(start, 0);
        pq.add(new PrimNode(start, null, 0));
        int totalWeight = 0;

        System.out.println("\n  Skill Connection Build:");
        System.out.println("  " + "-".repeat(50));

        while (!pq.isEmpty()) {
            PrimNode node = pq.poll();
            String u = node.vertex;

            if (inMST.contains(u)) continue;
            inMST.add(u);

            if (node.parent != null) {
                System.out.printf("    %-20s --[%2d]-- %-20s%n", node.parent, node.key, u);
                totalWeight += node.key;
            }

            for (SkillGraph.Edge e : undirectedSkillGraph.adjList.getOrDefault(u, new ArrayList<>())) {
                String v = e.dest;
                if (!inMST.contains(v) && e.weight < dist.get(v)) {
                    dist.put(v, e.weight);
                    parent.put(v, u);
                    pq.add(new PrimNode(v, u, e.weight));
                }
            }
        }
        System.out.println("  " + "-".repeat(50));
        System.out.println("  [OK] Total cost of spanning tree (Prim's): " + totalWeight);
    }


    
    
    
    public static void demonstrateTopologicalSort(Scanner sc) {
        System.out.println("\n  Skill Learning Order");

        List<String> vertices = directedSkillGraph.getVertices();
        if (vertices.isEmpty()) {
            System.out.println("  Graph empty. Please populate graph first.");
            return;
        }

        
        Map<String, Integer> indegree = new HashMap<>();
        for (String v : vertices) {
            indegree.put(v, 0);
        }

        for (String u : vertices) {
            for (SkillGraph.Edge e : directedSkillGraph.adjList.getOrDefault(u, new ArrayList<>())) {
                indegree.put(e.dest, indegree.getOrDefault(e.dest, 0) + 1);
            }
        }

        Queue<String> q = new LinkedList<>();
        for (String v : vertices) {
            if (indegree.get(v) == 0) {
                q.add(v);
            }
        }

        List<String> topoOrder = new ArrayList<>();
        while (!q.isEmpty()) {
            String u = q.poll();
            topoOrder.add(u);

            for (SkillGraph.Edge e : directedSkillGraph.adjList.getOrDefault(u, new ArrayList<>())) {
                int nextIndeg = indegree.get(e.dest) - 1;
                indegree.put(e.dest, nextIndeg);
                if (nextIndeg == 0) {
                    q.add(e.dest);
                }
            }
        }

        if (topoOrder.size() != vertices.size()) {
            System.out.println("\n  [!] Skill Network contains circular dependencies!");
            System.out.println("      Cannot find a valid topological learning order.");
        } else {
            System.out.println("\n  [OK] Recommended Learning Prerequisite Path (Topological Order):");
            for (int i = 0; i < topoOrder.size(); i++) {
                System.out.print((i + 1) + ". " + topoOrder.get(i) + (i == topoOrder.size() - 1 ? "" : " -> "));
                if ((i + 1) % 4 == 0) System.out.println();
            }
            System.out.println();
        }
    }


    
    
    
    public static void demonstrateSCC(Scanner sc) {
        System.out.println("\n  Skill Group Discovery");
        
        List<String> vertices = directedSkillGraph.getVertices();
        if (vertices.isEmpty()) {
            System.out.println("  Graph empty. Please populate graph first.");
            return;
        }

        
        Stack<String> stack = new Stack<>();
        Set<String> visited = new HashSet<>();
        for (String v : vertices) {
            if (!visited.contains(v)) {
                fillOrderDFS(v, visited, stack);
            }
        }

        
        SkillGraph transpose = getTransposeGraph();

        
        visited.clear();
        List<List<String>> sccList = new ArrayList<>();
        while (!stack.isEmpty()) {
            String v = stack.pop();
            if (!visited.contains(v)) {
                List<String> component = new ArrayList<>();
                dfsSCC(v, visited, component, transpose);
                sccList.add(component);
            }
        }

        System.out.println("\n  Discovered " + sccList.size() + " Strongly Connected Skill Areas (SCCs):");
        int count = 1;
        for (List<String> scc : sccList) {
            System.out.println("    SCC Group #" + count++ + " (" + scc.size() + " skills): " + scc);
        }
    }

    private static void fillOrderDFS(String u, Set<String> visited, Stack<String> stack) {
        visited.add(u);
        for (SkillGraph.Edge e : directedSkillGraph.adjList.getOrDefault(u, new ArrayList<>())) {
            if (!visited.contains(e.dest)) {
                fillOrderDFS(e.dest, visited, stack);
            }
        }
        stack.push(u);
    }

    private static SkillGraph getTransposeGraph() {
        SkillGraph trans = new SkillGraph();
        for (String u : directedSkillGraph.getVertices()) {
            trans.addVertex(u);
        }
        for (String u : directedSkillGraph.getVertices()) {
            for (SkillGraph.Edge e : directedSkillGraph.adjList.getOrDefault(u, new ArrayList<>())) {
                trans.addEdge(e.dest, u, e.weight, false);
            }
        }
        return trans;
    }

    private static void dfsSCC(String u, Set<String> visited, List<String> comp, SkillGraph trans) {
        visited.add(u);
        comp.add(u);
        for (SkillGraph.Edge e : trans.adjList.getOrDefault(u, new ArrayList<>())) {
            if (!visited.contains(e.dest)) {
                dfsSCC(e.dest, visited, comp, trans);
            }
        }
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
