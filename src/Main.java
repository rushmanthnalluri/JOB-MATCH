import algorithms.*;
import db.DatabaseStore;
import graphs.*;
import java.io.*;
import java.sql.SQLException;
import java.util.*;
import models.*;
import sorting.*;
import trees.*;





public class Main {

    
    static List<Employer>    employers    = new ArrayList<>();
    static List<Candidate>   candidates   = new ArrayList<>();
    static List<Job>         jobs         = new ArrayList<>();
    static List<Application> applications = new ArrayList<>();
    static List<Skill>       skills       = new ArrayList<>();
    static List<Interview>   interviews   = new ArrayList<>();

    static final String DATA_DIR = "data/";
    static Scanner sc = new Scanner(System.in);

    
    
    
    public static void main(String[] args) {
        if (args.length == 0 || !"--cli".equalsIgnoreCase(args[0])) {
            launchGui();
            return;
        }

        showHeader();
        loadData();
        initSlots();
        runMenu();
        saveData();
        System.out.println("\n  Data saved. Thank you for using JobMatch!");
    }

    static void launchGui() {
        loadData();
        initSlots();
        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeelClassName());
            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException |
                     javax.swing.UnsupportedLookAndFeelException ignored) {
            }
            new JobMatchGUI().setVisible(true);
        });
    }

    
    
    
    static void showHeader() {
        System.out.println();
        System.out.println("  JOBMATCH - Recruitment CLI");
        System.out.println("  Simple job and candidate management.");
        System.out.println();
    }

    
    
    
    static void runMenu() {
        while (true) {
            System.out.println("\n  MAIN MENU");
            System.out.println("  1. Employer Portal");
            System.out.println("  2. Candidate Portal");
            System.out.println("  3. Admin Dashboard");
            System.out.println("  4. System Tools");
            System.out.println("  0. Exit");
            System.out.print("  Choice: ");
            int ch = readInt();
            switch (ch) {
                case 1: empMenu(); break;
                case 2: candMenu(); break;
                case 3: adminMenu(); break;
                case 4: dsaMenu(); break;
                case 0: return;
                default: System.out.println("  Invalid choice.");
            }
        }
    }

    
    
    
    static void empMenu() {
        while (true) {
            System.out.println("\n  EMPLOYER PORTAL");
            System.out.println("  1. Add employer");
            System.out.println("  2. Add job");
            System.out.println("  3. My jobs");
            System.out.println("  4. All employers");
            System.out.println("  5. Rank candidates");
            System.out.println("  6. All applications");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int ch = readInt();
            switch (ch) {
                case 1: addEmp(); break;
                case 2: addJob(); break;
                case 3: showJobs(); break;
                case 4: showEmpList(); break;
                case 5: rankCandidates(); break;
                case 6: showApps(); break;
                case 0: return;
                default: System.out.println("  Invalid choice.");
            }
        }
    }

    static void addEmp() {
        System.out.println("\n  Add employer");
        String newId = "E" + String.format("%03d", employers.size() + 1);
        System.out.print("  Name: "); String name = sc.nextLine().trim();
        System.out.print("  Company: "); String company = sc.nextLine().trim();
        System.out.print("  Email: "); String email = sc.nextLine().trim();
        System.out.print("  Industry: "); String industry = sc.nextLine().trim();
        employers.add(new Employer(newId, name, company, email, industry));
        System.out.println("  Added: " + newId);
    }

    static void addJob() {
        System.out.println("\n  Add job");
        System.out.print("  Employer ID: ");
        String empId = sc.nextLine().trim();
        String newId = "J" + String.format("%03d", jobs.size() + 1);
        System.out.print("  Title: "); String title = sc.nextLine().trim();
        System.out.print("  Company: "); String company = sc.nextLine().trim();
        System.out.print("  Required skills (comma separated): ");
        String[] reqSkills = sc.nextLine().trim().split(",");
        System.out.print("  Min salary: "); int minS = readInt();
        System.out.print("  Max salary: "); int maxS = readInt();
        System.out.print("  Location: "); String loc = sc.nextLine().trim();
        String date = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
        Job j = new Job(newId, empId, title, company, reqSkills, minS, maxS, loc, date);
        jobs.add(j);
        TreeStructures.jobAVL.insert(minS, title + " @ " + company);
        System.out.println("  Added: " + newId);
    }

    static void showJobs() {
        System.out.print("\n  Employer ID: ");
        String empId = sc.nextLine().trim();
        System.out.println("\n  Jobs for " + empId + ":");
        boolean found = false;
        for (Job j : jobs) {
            if (j.employerId.equalsIgnoreCase(empId)) {
                System.out.println("    " + j);
                found = true;
            }
        }
        if (!found) System.out.println("  No jobs found.");
    }

    static void showEmpList() {
        System.out.println("\n  Employers (" + employers.size() + "):");
        for (Employer e : employers) System.out.println("    " + e);
    }

    static void showApps() {
        System.out.println("\n  Applications (" + applications.size() + "):");
        for (Application a : applications) System.out.println("    " + a);
    }

    static void rankCandidates() {
        System.out.print("\n  Job ID: ");
        String jobId = sc.nextLine().trim();
        Job target = null;
        for (Job j : jobs) if (j.id.equalsIgnoreCase(jobId)) { target = j; break; }
        if (target == null) { System.out.println("  Job not found."); return; }
        List<Candidate> ranked = SortingAlgorithms.rankCandidates(
                new ArrayList<>(candidates), target.title, target.requiredSkills);
        System.out.println("\n  Candidates for " + target.title + ":");
        int rank = 1;
        for (Candidate c : ranked) {
            int score = c.computeMatchScore(target);
            System.out.printf("  #%d %d%% %s%n", rank++, score, c);
        }
    }

    
    
    
    static void candMenu() {
        while (true) {
            System.out.println("\n  CANDIDATE PORTAL");
            System.out.println("  1. Add candidate");
            System.out.println("  2. Job list");
            System.out.println("  3. Search jobs");
            System.out.println("  4. Apply");
            System.out.println("  5. My applications");
            System.out.println("  6. Skill match");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int ch = readInt();
            switch (ch) {
                case 1: addCand(); break;
                case 2: showJobsList(); break;
                case 3: searchJobs(); break;
                case 4: applyJob(); break;
                case 5: showMyApps(); break;
                case 6: GreedyDP.demonstrateLCS(sc, candidates, jobs); break;
                case 0: return;
                default: System.out.println("  Invalid choice.");
            }
        }
    }

    static void addCand() {
        System.out.println("\n  Add candidate");
        String newId = "C" + String.format("%03d", candidates.size() + 1);
        System.out.print("  Name: "); String name = sc.nextLine().trim();
        System.out.print("  Email: "); String email = sc.nextLine().trim();
        System.out.print("  Skills (comma separated): ");
        String[] skillArr = sc.nextLine().trim().split(",");
        System.out.print("  Experience: "); int exp = readInt();
        System.out.print("  Salary: "); int sal = readInt();
        Candidate c = new Candidate(newId, name, email, skillArr, exp, sal);
        candidates.add(c);
        int numId = Integer.parseInt(newId.substring(1));
        TreeStructures.candidateBST.insert(numId, name + " [" + email + "]");
        System.out.println("  Added: " + newId);
    }

    static void showJobsList() {
        System.out.println("\n  Job listings (" + jobs.size() + "):");
        for (Job j : jobs) System.out.println("    " + j);
    }

    static void searchJobs() {
        System.out.print("\n  Min salary: "); int lo = readInt();
        System.out.print("  Max salary: "); int hi = readInt();
        if (TreeStructures.jobAVL.isEmpty()) TreeStructures.loadJobsIntoAVL(jobs);
        List<String> results = TreeStructures.jobAVL.rangeSearch(lo, hi);
        System.out.println("\n  Jobs between " + lo + " and " + hi + ":");
        if (results.isEmpty()) System.out.println("  None found.");
        else for (String r : results) System.out.println("    " + r);
    }

    static void applyJob() {
        System.out.print("\n  Candidate ID: "); String cId = sc.nextLine().trim();
        System.out.print("  Job ID: "); String jId = sc.nextLine().trim();
        Candidate cand = null; Job job = null;
        for (Candidate c : candidates) if (c.id.equalsIgnoreCase(cId)) { cand = c; break; }
        for (Job j : jobs) if (j.id.equalsIgnoreCase(jId)) { job = j; break; }
        if (cand == null) { System.out.println("  Candidate not found."); return; }
        if (job == null) { System.out.println("  Job not found."); return; }
        int score = cand.computeMatchScore(job);
        applications.add(new Application(cId, jId, "Applied", score));
        System.out.println("  Applied. Score: " + score + "%");
    }

    static void showMyApps() {
        System.out.print("\n  Candidate ID: "); String cId = sc.nextLine().trim();
        boolean found = false;
        System.out.println("\n  Applications for " + cId + ":");
        for (Application a : applications) {
            if (a.candidateId.equalsIgnoreCase(cId)) {
                System.out.println("    " + a);
                found = true;
            }
        }
        if (!found) System.out.println("  No applications found.");
    }

    
    
    
    static void adminMenu() {
        while (true) {
            System.out.println("\n  ADMIN DASHBOARD");
            System.out.println("  1. Salary analytics");
            System.out.println("  2. Application counts");
            System.out.println("  3. Skill graph");
            System.out.println("  4. Stats");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int ch = readInt();
            switch (ch) {
                case 1: MultiWayTrees.demonstrateSegmentTree(sc, jobs); break;
                case 2: MultiWayTrees.demonstrateFenwickTree(sc, applications); break;
                case 3: GraphTraversals.demonstrateMST(sc, skills); break;
                case 4: stats(); break;
                case 0: return;
                default: System.out.println("  Invalid choice.");
            }
        }
    }

    static void stats() {
        System.out.println("\n  SYSTEM SUMMARY");
        System.out.println("  Employers   : " + employers.size());
        System.out.println("  Candidates  : " + candidates.size());
        System.out.println("  Job listings: " + jobs.size());
        System.out.println("  Applications: " + applications.size());
        System.out.println("  Skills      : " + skills.size());
        System.out.println("  Interviews  : " + interviews.size());

        if (!applications.isEmpty()) {
            int total = 0;
            for (Application a : applications) total += a.matchScore;
            System.out.printf("  Average match score: %.1f%%%n", (double) total / applications.size());
        }
    }

    
    
    
    static void dsaMenu() {
        while (true) {
            System.out.println("\n  SYSTEM TOOLS");
            System.out.println("  1. Candidate index tools");
            System.out.println("  2. Skill network tools");
            System.out.println("  3. Candidate sorting tools");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");
            int ch = readInt();
            switch (ch) {
                case 1: TreeStructures.demonstrateBST(sc, candidates); break;
                case 2: GraphTraversals.demonstrateBFSDFS(sc, skills); break;
                case 3: SortingAlgorithms.runBenchmark(candidates); break;
                case 0: return;
                default: System.out.println("  Invalid choice.");
            }
        }
    }

    
    
    
    static void loadData() {
        System.out.println("  Loading data...");
        if (DatabaseStore.isConfigured()) {
            try {
                DatabaseStore.loadAll(employers, candidates, jobs, applications, skills);
                System.out.println("  Data loaded from PostgreSQL.");
                if (isDatabaseEmpty()) {
                    System.out.println("  PostgreSQL database is empty. Seeding it from data files...");
                    loadFileData();
                    DatabaseStore.saveAll(employers, candidates, jobs, applications, skills);
                    System.out.println("  Starter data saved to PostgreSQL.");
                }
            } catch (SQLException | RuntimeException e) {
                System.out.println("  [WARN] Database load failed: " + e.getMessage());
                System.out.println("  Loading data files instead.");
                loadFileData();
            }
        } else {
            loadFileData();
        }
        System.out.println("  Data loaded.");
        TreeStructures.loadCandidatesIntoBST(candidates);
        TreeStructures.loadJobsIntoAVL(jobs);
    }

    static void loadFileData() {
        loadEmployers();
        loadCandidates();
        loadJobs();
        loadApplications();
        loadSkills();
    }

    static boolean isDatabaseEmpty() {
        return employers.isEmpty() && candidates.isEmpty() && jobs.isEmpty()
                && applications.isEmpty() && skills.isEmpty();
    }

    static void loadEmployers() {
        employers.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(DATA_DIR + "employers.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|");
                if (p.length >= 5) employers.add(new Employer(p[0], p[1], p[2], p[3], p[4]));
            }
        } catch (IOException e) { System.out.println("  [WARN] Cannot read employers.txt: " + e.getMessage()); }
    }

    static void loadCandidates() {
        candidates.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(DATA_DIR + "candidates.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|");
                if (p.length >= 6) {
                    String[] skillArr = p[3].split(";");
                    candidates.add(new Candidate(p[0], p[1], p[2], skillArr,
                            Integer.parseInt(p[4].trim()), Integer.parseInt(p[5].trim())));
                }
            }
        } catch (IOException e) { System.out.println("  [WARN] Cannot read candidates.txt: " + e.getMessage()); }
    }

    static void loadJobs() {
        jobs.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(DATA_DIR + "jobs.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|");
                if (p.length >= 9) {
                    String[] reqSkills = p[4].split(";");
                    jobs.add(new Job(p[0], p[1], p[2], p[3], reqSkills,
                            Integer.parseInt(p[5].trim()), Integer.parseInt(p[6].trim()), p[7], p[8]));
                }
            }
        } catch (IOException e) { System.out.println("  [WARN] Cannot read jobs.txt: " + e.getMessage()); }
    }

    static void loadApplications() {
        applications.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(DATA_DIR + "applications.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|");
                if (p.length >= 4) {
                    applications.add(new Application(p[0], p[1], p[2], Integer.parseInt(p[3].trim())));
                }
            }
        } catch (IOException e) { System.out.println("  [WARN] Cannot read applications.txt: " + e.getMessage()); }
    }

    static void loadSkills() {
        skills.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(DATA_DIR + "skills.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|");
                if (p.length >= 4) {
                    String[] related = p[3].split(";");
                    skills.add(new Skill(p[0], p[1], p[2], related));
                }
            }
        } catch (IOException e) { System.out.println("  [WARN] Cannot read skills.txt: " + e.getMessage()); }
    }

    
    
    
    static void saveData() {
        if (DatabaseStore.isConfigured()) {
            try {
                DatabaseStore.saveAll(employers, candidates, jobs, applications, skills);
                System.out.println("  Data saved to PostgreSQL.");
                return;
            } catch (SQLException | RuntimeException e) {
                System.out.println("  [WARN] Database save failed: " + e.getMessage());
                System.out.println("  Saving data files instead.");
            }
        }
        saveFileData();
        System.out.println("  Data saved.");
    }

    static void saveFileData() {
        saveEmployers();
        saveCandidates();
        saveJobs();
        saveApplications();
    }

    static void saveEmployers() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_DIR + "employers.txt"))) {
            for (Employer e : employers)
                pw.println(e.id + "|" + e.name + "|" + e.company + "|" + e.email + "|" + e.industry);
        } catch (IOException e) { System.out.println("  [WARN] Save employers failed."); }
    }

    static void saveCandidates() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_DIR + "candidates.txt"))) {
            for (Candidate c : candidates)
                pw.println(c.id + "|" + c.name + "|" + c.email + "|" +
                        String.join(";", c.skills) + "|" + c.experience + "|" + c.expectedSalary);
        } catch (IOException e) { System.out.println("  [WARN] Save candidates failed."); }
    }

    static void saveJobs() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_DIR + "jobs.txt"))) {
            for (Job j : jobs)
                pw.println(j.id + "|" + j.employerId + "|" + j.title + "|" + j.company + "|" +
                        String.join(";", j.requiredSkills) + "|" + j.minSalary + "|" +
                        j.maxSalary + "|" + j.location + "|" + j.postedDate);
        } catch (IOException e) { System.out.println("  [WARN] Save jobs failed."); }
    }

    static void saveApplications() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_DIR + "applications.txt"))) {
            for (Application a : applications)
                pw.println(a.candidateId + "|" + a.jobId + "|" + a.status + "|" + a.matchScore);
        } catch (IOException e) { System.out.println("  [WARN] Save applications failed."); }
    }

    
    
    
    static void initSlots() {
        interviews.clear();
        int[][] slots = { {8,10},{9,11},{10,12},{11,13},{12,14},{13,15},
                          {14,16},{9,14},{11,16},{15,17} };
        String[] cids = {"C001","C002","C003","C004","C005","C006","C007","C008","C009","C010"};
        String[] jids = {"J001","J002","J003","J004","J005","J001","J002","J003","J004","J005"};
        for (int i = 0; i < slots.length; i++) {
            interviews.add(new Interview("I" + String.format("%03d", i + 1),
                    cids[i], jids[i], slots[i][0], slots[i][1]));
        }
    }

    
    
    
    static int readInt() {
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
