package trees;
import models.Candidate;
import models.Job;

import java.util.*;











public class TreeStructures {

    
    
    

    
    static class BSTNode {
        int key; String data;
        BSTNode left, right;
        BSTNode(int k, String d) { key = k; data = d; }
    }

    public static class BST {
        BSTNode root;

        
        public void insert(int key, String data) { root = ins(root, key, data); }
        private BSTNode ins(BSTNode n, int key, String data) {
            if (n == null) return new BSTNode(key, data);
            if (key < n.key)      n.left  = ins(n.left,  key, data);
            else if (key > n.key) n.right = ins(n.right, key, data);
            else                  n.data  = data;          
            return n;
        }

        
        public String search(int key) {
            BSTNode n = root;
            while (n != null) {
                if (key == n.key) return n.data;
                n = (key < n.key) ? n.left : n.right;
            }
            return null;
        }

        
        public void delete(int key) { root = del(root, key); }
        private BSTNode del(BSTNode n, int key) {
            if (n == null) return null;
            if      (key < n.key) n.left  = del(n.left,  key);
            else if (key > n.key) n.right = del(n.right, key);
            else {
                if (n.left  == null) return n.right;
                if (n.right == null) return n.left;
                BSTNode succ = minNode(n.right);
                n.key = succ.key; n.data = succ.data;
                n.right = del(n.right, succ.key);
            }
            return n;
        }
        private BSTNode minNode(BSTNode n) { while (n.left != null) n = n.left; return n; }

        
        public List<String> inOrder()   { List<String> r=new ArrayList<>(); inO(root,r);  return r; }
        public List<String> preOrder()  { List<String> r=new ArrayList<>(); preO(root,r); return r; }
        public List<String> postOrder() { List<String> r=new ArrayList<>(); postO(root,r);return r; }
        private void inO (BSTNode n,List<String>r){if(n==null)return;inO(n.left,r);r.add("["+n.key+":"+n.data+"]");inO(n.right,r);}
        private void preO(BSTNode n,List<String>r){if(n==null)return;r.add("["+n.key+":"+n.data+"]");preO(n.left,r);preO(n.right,r);}
        private void postO(BSTNode n,List<String>r){if(n==null)return;postO(n.left,r);postO(n.right,r);r.add("["+n.key+":"+n.data+"]");}

        public int height() { return ht(root); }
        private int ht(BSTNode n) { return n==null?0:1+Math.max(ht(n.left),ht(n.right)); }

        public boolean isEmpty() { return root == null; }

        
        public void printTree() {
            if (root == null) { System.out.println("  (empty tree)"); return; }
            printT(root, "", true);
        }
        private void printT(BSTNode n, String pfx, boolean isLeft) {
            if (n == null) return;
            System.out.println(pfx + (isLeft ? "+-- " : "+-- ") + n.key + " : " + n.data);
            printT(n.left,  pfx + (isLeft ? "|   " : "    "), true);
            printT(n.right, pfx + (isLeft ? "|   " : "    "), false);
        }
    }

    
    
    

    static class AVLNode {
        int key, height; String data;
        AVLNode left, right;
        AVLNode(int k, String d) { key=k; data=d; height=1; }
    }

    public static class AVLTree {
        AVLNode root;
        private int rotCount = 0;

        private int ht(AVLNode n)  { return n==null?0:n.height; }
        private int bf(AVLNode n)  { return n==null?0:ht(n.left)-ht(n.right); }
        private void upH(AVLNode n){ n.height=1+Math.max(ht(n.left),ht(n.right)); }

        
        private AVLNode rRight(AVLNode y) {
            rotCount++;
            AVLNode x=y.left, T2=x.right;
            x.right=y; y.left=T2; upH(y); upH(x); return x;
        }
        
        private AVLNode rLeft(AVLNode x) {
            rotCount++;
            AVLNode y=x.right, T2=y.left;
            y.left=x; x.right=T2; upH(x); upH(y); return y;
        }

        private AVLNode balance(AVLNode n) {
            upH(n);
            int b = bf(n);
            if (b > 1) {
                if (bf(n.left) < 0) { n.left = rLeft(n.left); }
                return rRight(n);
            }
            if (b < -1) {
                if (bf(n.right) > 0) { n.right = rRight(n.right); }
                return rLeft(n);
            }
            return n;
        }

        
        public void insert(int key, String data) { root = ins(root, key, data); }
        private AVLNode ins(AVLNode n, int key, String data) {
            if (n == null) return new AVLNode(key, data);
            if      (key < n.key) n.left  = ins(n.left,  key, data);
            else if (key > n.key) n.right = ins(n.right, key, data);
            else { n.data = data; return n; }
            return balance(n);
        }

        
        public void delete(int key) { root = del(root, key); }
        private AVLNode del(AVLNode n, int key) {
            if (n == null) return null;
            if      (key < n.key) n.left  = del(n.left,  key);
            else if (key > n.key) n.right = del(n.right, key);
            else {
                if (n.left==null||n.right==null) n=(n.left!=null)?n.left:n.right;
                else { AVLNode s=minN(n.right); n.key=s.key; n.data=s.data; n.right=del(n.right,s.key); }
            }
            return n==null ? null : balance(n);
        }
        private AVLNode minN(AVLNode n){while(n.left!=null)n=n.left;return n;}

        
        public String search(int key) {
            AVLNode n=root;
            while(n!=null){
                if(key==n.key) return n.data;
                n=(key<n.key)?n.left:n.right;
            }
            return null;
        }

        
        public List<String> rangeSearch(int lo, int hi) {
            List<String> res = new ArrayList<>();
            rangeS(root, lo, hi, res); return res;
        }
        private void rangeS(AVLNode n, int lo, int hi, List<String> res) {
            if (n == null) return;
            if (n.key > lo) rangeS(n.left,  lo, hi, res);
            if (n.key >= lo && n.key <= hi) res.add("[Rs." + n.key + " -> " + n.data + "]");
            if (n.key < hi) rangeS(n.right, lo, hi, res);
        }

        
        public List<String> inOrder() {
            List<String> r = new ArrayList<>();
            inO(root, r); return r;
        }
        private void inO(AVLNode n, List<String> r) {
            if (n==null) return;
            inO(n.left, r);
            r.add("["+n.key+":"+n.data+" h="+n.height+" bf="+bf(n)+"]");
            inO(n.right, r);
        }

        public int getRotationCount() { return rotCount; }
        public boolean isEmpty()      { return root == null; }

        public void printTree() {
            if (root==null){ System.out.println("  (empty)"); return; }
            printT(root, "", true);
        }
        private void printT(AVLNode n, String pfx, boolean isLeft) {
            if (n==null) return;
            System.out.println(pfx+(isLeft?"+-- ":"+-- ")+n.key+":"+n.data
                    +" [h="+n.height+", bf="+bf(n)+"]");
            printT(n.left,  pfx+(isLeft?"|   ":"    "), true);
            printT(n.right, pfx+(isLeft?"|   ":"    "), false);
        }
    }

    
    
    
    public static BST     candidateBST = new BST();
    public static AVLTree jobAVL       = new AVLTree();

    public static void loadCandidatesIntoBST(List<Candidate> candidates) {
        for (Candidate c : candidates) {
            try {
                int id = Integer.parseInt(c.id.replaceAll("[^0-9]", ""));
                candidateBST.insert(id, c.name + " [" + c.email + "]");
            } catch (NumberFormatException ignored) {}
        }
        System.out.println("  [OK] Loaded " + candidates.size() + " candidate profiles.");
    }

    public static void loadJobsIntoAVL(List<Job> jobs) {
        for (Job j : jobs)
            jobAVL.insert(j.minSalary, j.title + " @ " + j.company);
        System.out.println("  [OK] Loaded " + jobs.size() + " job listings.");
    }

    
    
    
    public static void demonstrateBST(Scanner sc, List<Candidate> candidates) {
        System.out.println("\n  Candidate Profile Index");
        if (candidateBST.isEmpty()) loadCandidatesIntoBST(candidates);

        while (true) {
            System.out.println("\n  Candidate Index Options:");
            System.out.println("  1. Insert Candidate");
            System.out.println("  2. Search by ID");
            System.out.println("  3. Delete by ID");
            System.out.println("  4. View candidates in sorted order");
            System.out.println("  5. View candidates from index start");
            System.out.println("  6. View candidates from index end");
            System.out.println("  7. Print index structure");
            System.out.println("  8. Index height");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int ch = safeInt(sc);
            switch (ch) {
                case 1:
                    System.out.print("  Candidate ID (number): "); int cid = safeInt(sc);
                    System.out.print("  Name: "); String cn = sc.nextLine().trim();
                    candidateBST.insert(cid, cn);
                    System.out.println("  [OK] Inserted [" + cid + " -> " + cn + "]");
                    break;
                case 2:
                    System.out.print("  Search ID: "); int sid = safeInt(sc);
                    String r = candidateBST.search(sid);
                    System.out.println(r != null ? "  [OK] Found: " + r : "  [X] Not found");
                    break;
                case 3:
                    System.out.print("  Delete ID: "); int did = safeInt(sc);
                    candidateBST.delete(did);
                    System.out.println("  [OK] Deleted ID " + did);
                    break;
                case 4: System.out.println("  Sorted candidates: " + candidateBST.inOrder());   break;
                case 5: System.out.println("  Start-first view: " + candidateBST.preOrder());  break;
                case 6: System.out.println("  End-first view: " + candidateBST.postOrder()); break;
                case 7: candidateBST.printTree(); break;
                case 8: System.out.println("  Height = " + candidateBST.height()); break;
                case 0: return;
                default: System.out.println("  Invalid choice.");
            }
        }
    }

    
    
    
    public static void demonstrateAVL(Scanner sc, List<Job> jobs) {
        System.out.println("\n  Job Salary Index");
        if (jobAVL.isEmpty()) loadJobsIntoAVL(jobs);

        while (true) {
            System.out.println("\n  Salary Index Options:");
            System.out.println("  1. Insert Job");
            System.out.println("  2. Search by Salary");
            System.out.println("  3. Delete by Salary");
            System.out.println("  4. View jobs sorted by salary");
            System.out.println("  5. Range Search (salary range)");
            System.out.println("  6. Print salary index structure");
            System.out.println("  7. Total index balancing steps");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int ch = safeInt(sc);
            switch (ch) {
                case 1:
                    System.out.print("  Salary: "); int sal = safeInt(sc);
                    System.out.print("  Title : "); String jt = sc.nextLine().trim();
                    jobAVL.insert(sal, jt);
                    System.out.println("  [OK] Inserted");
                    break;
                case 2:
                    System.out.print("  Salary to search: "); int ss = safeInt(sc);
                    String rs = jobAVL.search(ss);
                    System.out.println(rs != null ? "  [OK] " + rs : "  [X] Not found");
                    break;
                case 3:
                    System.out.print("  Salary to delete: "); int ds = safeInt(sc);
                    jobAVL.delete(ds);
                    System.out.println("  [OK] Deleted salary " + ds);
                    break;
                case 4: System.out.println("  Jobs sorted by salary: " + jobAVL.inOrder()); break;
                case 5:
                    System.out.print("  Min salary: "); int lo = safeInt(sc);
                    System.out.print("  Max salary: "); int hi = safeInt(sc);
                    List<String> found = jobAVL.rangeSearch(lo, hi);
                    System.out.println("  Jobs in Rs." + lo + "-Rs." + hi + ": " + found);
                    break;
                case 6: jobAVL.printTree(); break;
                case 7: System.out.println("  Total index balancing steps: " + jobAVL.getRotationCount()); break;
                case 0: return;
                default: System.out.println("  Invalid choice.");
            }
        }
    }

    
    
    
    public static void showBSTvsAVL() {
        System.out.println("\n  BST vs AVL - Comparison Table");
        System.out.println("  Feature             | BST              | AVL");
        System.out.println("  --------------------|------------------|-------------------");
        System.out.println("  Insert              | O(n) worst       | O(log n) always");
        System.out.println("  Search              | O(n) worst       | O(log n) always");
        System.out.println("  Delete              | O(n) worst       | O(log n) always");
        System.out.println("  Balance             | Not guaranteed   | Self-balancing");
        System.out.println("  Height              | O(n) worst       | O(log n) always");
        System.out.println("  Rotations           | None             | LL / RR / LR / RL");
        System.out.println("  Space               | O(n)             | O(n)");
        System.out.println("  Best use case       | Random data      | Frequent queries");

        
        System.out.println("\n  [DEMO] Inserting 1..8 in order (worst case for plain BST):");
        BST demoBST = new BST(); AVLTree demoAVL = new AVLTree();
        for (int i = 1; i <= 8; i++) { demoBST.insert(i,"N"+i); demoAVL.insert(i,"N"+i); }
        System.out.println("\n  BST (degenerates to linked list):");
        demoBST.printTree();
        System.out.println("\n  AVL (stays balanced, " + demoAVL.getRotationCount() + " rotations):");
        demoAVL.printTree();
        System.out.println("\n  BST height = " + demoBST.height() + "  (n=8, linear!)");
        System.out.println("  AVL height = " + demoBST.height() + " (still approximately log2(8) = 3)");
    }

    
    private static int safeInt(Scanner sc) {
        while (true) {
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.print("  Enter a valid number: "); }
        }
    }
}
