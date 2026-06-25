
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import models.Application;
import models.Candidate;
import models.Employer;
import models.Job;
import models.Skill;
import sorting.SortingAlgorithms;
import trees.TreeStructures;

@SuppressWarnings({ "serial", "this-escape" })
public class JobMatchGUI extends JFrame {
    private static final Color APP_BG = new Color(245, 247, 250);
    private static final Color PANEL_BG = Color.WHITE;
    private static final Color TEXT = new Color(31, 41, 55);
    private static final Color MUTED = new Color(107, 114, 128);
    private static final Color BORDER = new Color(226, 232, 240);
    private static final Color TABLE_HEADER = new Color(248, 250, 252);
    private static final Color ROW_ALT = new Color(249, 250, 251);
    private static final Color SELECTED = new Color(219, 234, 254);
    private static final Color ACCENT_DARK = new Color(29, 78, 216);

    private final JLabel summaryLabel = new JLabel();
    private final JLabel statusLabel = new JLabel("Ready");
    private final JTextArea dashboardText = new JTextArea();
    private final JTextArea adminText = new JTextArea();
    private final JLabel employersStat = new JLabel();
    private final JLabel candidatesStat = new JLabel();
    private final JLabel jobsStat = new JLabel();
    private final JLabel applicationsStat = new JLabel();
    private final JLabel averageStat = new JLabel();

    private final DefaultTableModel candidateModel = tableModel("ID", "Name", "Email", "Skills", "Experience", "Expected Salary");
    private final DefaultTableModel jobModel = tableModel("ID", "Employer", "Title", "Company", "Skills", "Salary Range", "Location", "Posted");
    private final DefaultTableModel employerModel = tableModel("ID", "Name", "Company", "Email", "Industry");
    private final DefaultTableModel applicationModel = tableModel("Candidate", "Job", "Status", "Match");
    private final DefaultTableModel skillModel = tableModel("ID", "Name", "Category", "Related Skills");
    private final DefaultTableModel rankModel = tableModel("Rank", "Candidate", "Experience", "Expected Salary", "Match");
    private final DefaultTableModel statusModel = tableModel("Status", "Applications");
    private final DefaultTableModel salaryBandModel = tableModel("Salary Band", "Jobs");
    private final DefaultTableModel skillCategoryModel = tableModel("Skill Category", "Skills");

    private final JTable candidateTable = table(candidateModel);
    private final JTable jobTable = table(jobModel);
    private final JTable employerTable = table(employerModel);
    private final JTable applicationTable = table(applicationModel);
    private final JTable skillTable = table(skillModel);
    private final JTable rankTable = table(rankModel);
    private final JTable statusTable = table(statusModel);
    private final JTable salaryBandTable = table(salaryBandModel);
    private final JTable skillCategoryTable = table(skillCategoryModel);

    private final JComboBox<String> employerIdCombo = new JComboBox<>();
    private final JComboBox<String> applyCandidateCombo = new JComboBox<>();
    private final JComboBox<String> applyJobCombo = new JComboBox<>();
    private JTabbedPane tabs;

    public JobMatchGUI() {
        super("JobMatch - Recruitment Manager");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setPreferredSize(new Dimension(1240, 760));
        styleCombo(employerIdCombo);
        styleCombo(applyCandidateCombo);
        styleCombo(applyJobCombo);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        root.setBackground(APP_BG);
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildTabs(), BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveAndClose();
            }
        });

        refreshAll();
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setBackground(APP_BG);

        JLabel title = new JLabel("JobMatch");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel("Recruitment data manager");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 0));
        titleBox.setBackground(APP_BG);
        titleBox.add(title);
        titleBox.add(subtitle);

        JButton save = primaryButton("Save");
        save.addActionListener(e -> {
            Main.saveData();
            setStatus("Saved data to the data folder.");
            message("Saved", "Data saved to the data folder.");
        });

        JButton reload = secondaryButton("Reload");
        reload.addActionListener(e -> {
            Main.loadData();
            Main.initSlots();
            refreshAll();
            setStatus("Reloaded data from disk.");
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(APP_BG);
        summaryLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 8));
        summaryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        actions.add(summaryLabel);
        actions.add(reload);
        actions.add(save);

        header.add(titleBox, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JPanel buildStatusBar() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(APP_BG);
        footer.setBorder(BorderFactory.createEmptyBorder(2, 2, 0, 2));
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(MUTED);
        footer.add(statusLabel, BorderLayout.WEST);
        return footer;
    }

    private JTabbedPane buildTabs() {
        tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.setBackground(PANEL_BG);
        tabs.addTab("Dashboard", buildDashboardTab());
        tabs.addTab("Admin Dashboard", buildAdminTab());
        tabs.addTab("Candidates", buildCandidatesTab());
        tabs.addTab("Jobs", buildJobsTab());
        tabs.addTab("Applications", buildApplicationsTab());
        tabs.addTab("Employers", buildEmployersTab());
        tabs.addTab("Skills", tablePanel(skillTable));
        return tabs;
    }

    private JPanel buildDashboardTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(APP_BG);

        JPanel menu = new JPanel(new BorderLayout(0, 12));
        menu.setPreferredSize(new Dimension(360, 10));
        menu.setBackground(PANEL_BG);
        menu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));

        JLabel menuTitle = new JLabel("MAIN MENU");
        menuTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        menuTitle.setForeground(TEXT);

        JPanel menuButtons = new JPanel(new GridLayout(5, 1, 0, 10));
        menuButtons.setBackground(PANEL_BG);
        menuButtons.add(menuButton("1. Employer Portal", "Employers, jobs, candidate ranking", () -> selectTab("Employers")));
        menuButtons.add(menuButton("2. Candidate Portal", "Candidates, applications, job matching", () -> selectTab("Candidates")));
        menuButtons.add(menuButton("3. Admin Dashboard", "Counts, match quality, recent activity", () -> selectTab("Admin Dashboard")));
        menuButtons.add(menuButton("4. System Tools", "Skills index and reference data", () -> selectTab("Skills")));
        menuButtons.add(menuButton("0. Exit", "Save data and close JobMatch", this::saveAndClose));

        menu.add(menuTitle, BorderLayout.NORTH);
        menu.add(menuButtons, BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout(12, 12));
        right.setBackground(APP_BG);

        JPanel stats = new JPanel(new GridLayout(0, 2, 10, 10));
        stats.setBackground(APP_BG);
        stats.add(statCard("Employers", employersStat));
        stats.add(statCard("Candidates", candidatesStat));
        stats.add(statCard("Jobs", jobsStat));
        stats.add(statCard("Applications", applicationsStat));
        stats.add(statCard("Avg. Match", averageStat));

        dashboardText.setEditable(false);
        dashboardText.setFont(new Font("Consolas", Font.PLAIN, 14));
        dashboardText.setForeground(TEXT);
        dashboardText.setBackground(PANEL_BG);
        dashboardText.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        right.add(stats, BorderLayout.NORTH);
        right.add(wrapWithTitle("Top application matches", new JScrollPane(dashboardText)), BorderLayout.CENTER);

        panel.add(menu, BorderLayout.WEST);
        panel.add(right, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildAdminTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(APP_BG);

        adminText.setEditable(false);
        adminText.setFont(new Font("Consolas", Font.PLAIN, 14));
        adminText.setForeground(TEXT);
        adminText.setBackground(PANEL_BG);
        adminText.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel tables = new JPanel(new GridLayout(1, 3, 10, 10));
        tables.setBackground(APP_BG);
        tables.setPreferredSize(new Dimension(100, 220));
        tables.add(wrapWithTitle("Application counts", new JScrollPane(statusTable)));
        tables.add(wrapWithTitle("Salary analytics", new JScrollPane(salaryBandTable)));
        tables.add(wrapWithTitle("Skill graph summary", new JScrollPane(skillCategoryTable)));

        panel.add(wrapWithTitle("Admin dashboard", new JScrollPane(adminText)), BorderLayout.CENTER);
        panel.add(tables, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildCandidatesTab() {
        JPanel form = formPanel("Add candidate");
        JTextField name = field();
        JTextField email = field();
        JTextField skills = field();
        JTextField experience = field();
        JTextField salary = field();
        addField(form, "Name", name);
        addField(form, "Email", email);
        addField(form, "Skills", skills);
        addField(form, "Experience", experience);
        addField(form, "Expected Salary", salary);

        JButton add = primaryButton("Add Candidate");
        add.addActionListener(e -> {
            try {
                Candidate c = new Candidate(nextId("C", Main.candidates), value(name), value(email),
                        splitList(value(skills)), parseInt(experience, "experience"), parseInt(salary, "expected salary"));
                Main.candidates.add(c);
                TreeStructures.candidateBST.insert(numericId(c.id), c.name + " [" + c.email + "]");
                clear(name, email, skills, experience, salary);
                refreshAll();
                setStatus("Added candidate " + c.id + ".");
            } catch (IllegalArgumentException ex) {
                error(ex.getMessage());
            }
        });
        form.add(add, formButtonConstraints());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        controls.setBackground(PANEL_BG);
        JButton byName = button("Sort Name");
        JButton byExp = button("Sort Experience");
        JButton bySalary = button("Sort Salary");
        byName.addActionListener(e -> sortCandidates(Comparator.comparing(c -> c.name.toLowerCase())));
        byExp.addActionListener(e -> sortCandidates(Comparator.comparingInt(c -> c.experience)));
        bySalary.addActionListener(e -> sortCandidates(Comparator.comparingInt(c -> c.expectedSalary)));
        controls.add(byName);
        controls.add(byExp);
        controls.add(bySalary);

        JPanel left = new JPanel(new BorderLayout());
        left.setBackground(PANEL_BG);
        left.add(controls, BorderLayout.NORTH);
        left.add(new JScrollPane(candidateTable), BorderLayout.CENTER);

        return split(left, form, 780);
    }

    private JPanel buildJobsTab() {
        JPanel form = formPanel("Add job");
        JTextField title = field();
        JTextField company = field();
        JTextField skills = field();
        JTextField minSalary = field();
        JTextField maxSalary = field();
        JTextField location = field();
        addField(form, "Employer", employerIdCombo);
        addField(form, "Title", title);
        addField(form, "Company", company);
        addField(form, "Required Skills", skills);
        addField(form, "Min Salary", minSalary);
        addField(form, "Max Salary", maxSalary);
        addField(form, "Location", location);

        JButton add = primaryButton("Add Job");
        add.addActionListener(e -> {
            try {
                String employerId = selected(employerIdCombo);
                if (employerId.isEmpty()) throw new IllegalArgumentException("Add an employer before creating a job.");
                Job j = new Job(nextId("J", Main.jobs), employerId, value(title), value(company), splitList(value(skills)),
                        parseInt(minSalary, "minimum salary"), parseInt(maxSalary, "maximum salary"), value(location),
                        new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
                if (j.minSalary > j.maxSalary) throw new IllegalArgumentException("Minimum salary cannot be greater than maximum salary.");
                Main.jobs.add(j);
                TreeStructures.jobAVL.insert(j.minSalary, j.title + " @ " + j.company);
                clear(title, company, skills, minSalary, maxSalary, location);
                refreshAll();
                setStatus("Added job " + j.id + ".");
            } catch (IllegalArgumentException ex) {
                error(ex.getMessage());
            }
        });
        form.add(add, formButtonConstraints());

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        tools.setBackground(PANEL_BG);
        JTextField lo = field(8);
        JTextField hi = field(8);
        JButton search = button("Search Salary");
        JButton showAll = button("Show All Jobs");
        JButton rank = button("Rank Selected Job");
        search.addActionListener(e -> {
            try {
                showSalaryMatches(parseInt(lo, "minimum salary"), parseInt(hi, "maximum salary"));
            } catch (IllegalArgumentException ex) {
                error(ex.getMessage());
            }
        });
        showAll.addActionListener(e -> {
            loadJobs();
            setStatus("Showing all jobs.");
        });
        rank.addActionListener(e -> rankSelectedJob());
        tools.add(new JLabel("Min"));
        tools.add(lo);
        tools.add(new JLabel("Max"));
        tools.add(hi);
        tools.add(search);
        tools.add(showAll);
        tools.add(rank);

        JPanel left = new JPanel(new BorderLayout(0, 8));
        left.setBackground(PANEL_BG);
        left.add(tools, BorderLayout.NORTH);
        left.add(new JScrollPane(jobTable), BorderLayout.CENTER);
        left.add(wrapWithTitle("Candidate ranking", new JScrollPane(rankTable)), BorderLayout.SOUTH);
        return split(left, form, 780);
    }

    private JPanel buildApplicationsTab() {
        JPanel form = formPanel("Apply to job");
        addField(form, "Candidate", applyCandidateCombo);
        addField(form, "Job", applyJobCombo);

        JButton apply = primaryButton("Apply");
        apply.addActionListener(e -> {
            try {
                Candidate c = findCandidate(selected(applyCandidateCombo));
                Job j = findJob(selected(applyJobCombo));
                if (c == null || j == null) throw new IllegalArgumentException("Choose a valid candidate and job.");
                if (applicationExists(c.id, j.id)) throw new IllegalArgumentException("This candidate has already applied to this job.");
                int score = c.computeMatchScore(j);
                Main.applications.add(new Application(c.id, j.id, "Applied", score));
                refreshAll();
                setStatus("Added application: " + c.id + " -> " + j.id + ".");
                message("Application Added", c.name + " applied to " + j.title + " with " + score + "% match.");
            } catch (IllegalArgumentException ex) {
                error(ex.getMessage());
            }
        });
        form.add(apply, formButtonConstraints());

        JButton filter = button("Show Selected Candidate");
        filter.addActionListener(e -> filterApplications(selected(applyCandidateCombo)));
        JButton all = button("Show All");
        all.addActionListener(e -> loadApplications(null));

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        tools.setBackground(PANEL_BG);
        tools.add(filter);
        tools.add(all);

        JPanel left = new JPanel(new BorderLayout());
        left.setBackground(PANEL_BG);
        left.add(tools, BorderLayout.NORTH);
        left.add(new JScrollPane(applicationTable), BorderLayout.CENTER);
        return split(left, form, 780);
    }

    private JPanel buildEmployersTab() {
        JPanel form = formPanel("Add employer");
        JTextField name = field();
        JTextField company = field();
        JTextField email = field();
        JTextField industry = field();
        addField(form, "Name", name);
        addField(form, "Company", company);
        addField(form, "Email", email);
        addField(form, "Industry", industry);

        JButton add = primaryButton("Add Employer");
        add.addActionListener(e -> {
            try {
                Main.employers.add(new Employer(nextId("E", Main.employers), value(name), value(company), value(email), value(industry)));
                clear(name, company, email, industry);
                refreshAll();
                setStatus("Added employer.");
            } catch (IllegalArgumentException ex) {
                error(ex.getMessage());
            }
        });
        form.add(add, formButtonConstraints());

        return split(new JScrollPane(employerTable), form, 780);
    }

    private void refreshAll() {
        loadCandidates(Main.candidates);
        loadJobs();
        loadEmployers();
        loadApplications(null);
        loadSkills();
        loadCombos();
        loadDashboard();
        loadAdminDashboard();
    }

    private void loadDashboard() {
        int average = 0;
        if (!Main.applications.isEmpty()) {
            int total = 0;
            for (Application a : Main.applications) total += a.matchScore;
            average = total / Main.applications.size();
        }
        summaryLabel.setText(String.format("%d candidates | %d jobs | %d applications",
                Main.candidates.size(), Main.jobs.size(), Main.applications.size()));
        summaryLabel.setForeground(MUTED);
        employersStat.setText(String.valueOf(Main.employers.size()));
        candidatesStat.setText(String.valueOf(Main.candidates.size()));
        jobsStat.setText(String.valueOf(Main.jobs.size()));
        applicationsStat.setText(String.valueOf(Main.applications.size()));
        averageStat.setText(average + "%");

        StringBuilder sb = new StringBuilder();
        List<Application> topMatches = Main.applications.stream()
                .sorted((a, b) -> Integer.compare(b.matchScore, a.matchScore))
                .limit(8)
                .collect(Collectors.toList());
        if (topMatches.isEmpty()) {
            sb.append("No applications yet.");
        } else {
            topMatches.forEach(a -> sb.append(String.format("%-5s -> %-5s  %3d%%  %s%n",
                        a.candidateId, a.jobId, a.matchScore, a.status)));
        }
        dashboardText.setText(sb.toString());
        dashboardText.setCaretPosition(0);
    }

    private void loadAdminDashboard() {
        int averageMatch = 0;
        if (!Main.applications.isEmpty()) {
            int total = 0;
            for (Application a : Main.applications) total += a.matchScore;
            averageMatch = total / Main.applications.size();
        }

        int minSalary = 0;
        int maxSalary = 0;
        int salaryTotal = 0;
        if (!Main.jobs.isEmpty()) {
            minSalary = Main.jobs.get(0).minSalary;
            maxSalary = Main.jobs.get(0).maxSalary;
            for (Job job : Main.jobs) {
                minSalary = Math.min(minSalary, job.minSalary);
                maxSalary = Math.max(maxSalary, job.maxSalary);
                salaryTotal += (job.minSalary + job.maxSalary) / 2;
            }
        }
        int avgSalary = Main.jobs.isEmpty() ? 0 : salaryTotal / Main.jobs.size();

        StringBuilder sb = new StringBuilder();
        sb.append("ADMIN DASHBOARD\n\n");
        sb.append(String.format("Employers       : %d%n", Main.employers.size()));
        sb.append(String.format("Candidates      : %d%n", Main.candidates.size()));
        sb.append(String.format("Job listings    : %d%n", Main.jobs.size()));
        sb.append(String.format("Applications    : %d%n", Main.applications.size()));
        sb.append(String.format("Skills          : %d%n", Main.skills.size()));
        sb.append(String.format("Interviews      : %d%n", Main.interviews.size()));
        sb.append(String.format("Average match   : %d%%%n", averageMatch));
        sb.append(String.format("Salary range    : %s - %s%n", money(minSalary), money(maxSalary)));
        sb.append(String.format("Average package : %s%n", money(avgSalary)));
        adminText.setText(sb.toString());
        adminText.setCaretPosition(0);

        loadStatusCounts();
        loadSalaryBands();
        loadSkillCategories();
    }

    private void loadStatusCounts() {
        statusModel.setRowCount(0);
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Application application : Main.applications) {
            counts.merge(application.status, 1, Integer::sum);
        }
        if (counts.isEmpty()) {
            statusModel.addRow(new Object[] { "No applications", 0 });
            return;
        }
        counts.forEach((status, count) -> statusModel.addRow(new Object[] { status, count }));
    }

    private void loadSalaryBands() {
        salaryBandModel.setRowCount(0);
        int under8 = 0;
        int from8To12 = 0;
        int from12To16 = 0;
        int above16 = 0;
        for (Job job : Main.jobs) {
            if (job.minSalary < 800000) under8++;
            else if (job.minSalary < 1200000) from8To12++;
            else if (job.minSalary < 1600000) from12To16++;
            else above16++;
        }
        salaryBandModel.addRow(new Object[] { "Below Rs.8,00,000", under8 });
        salaryBandModel.addRow(new Object[] { "Rs.8,00,000 - Rs.11,99,999", from8To12 });
        salaryBandModel.addRow(new Object[] { "Rs.12,00,000 - Rs.15,99,999", from12To16 });
        salaryBandModel.addRow(new Object[] { "Rs.16,00,000 and above", above16 });
    }

    private void loadSkillCategories() {
        skillCategoryModel.setRowCount(0);
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Skill skill : Main.skills) {
            counts.merge(skill.category, 1, Integer::sum);
        }
        if (counts.isEmpty()) {
            skillCategoryModel.addRow(new Object[] { "No skills", 0 });
            return;
        }
        counts.forEach((category, count) -> skillCategoryModel.addRow(new Object[] { category, count }));
    }

    private void loadCandidates(List<Candidate> candidates) {
        candidateModel.setRowCount(0);
        for (Candidate c : candidates) {
            candidateModel.addRow(new Object[] {
                    c.id, c.name, c.email, String.join(", ", c.skills), c.experience, money(c.expectedSalary)
            });
        }
    }

    private void loadJobs() {
        jobModel.setRowCount(0);
        for (Job j : Main.jobs) {
            jobModel.addRow(new Object[] {
                    j.id, j.employerId, j.title, j.company, String.join(", ", j.requiredSkills),
                    money(j.minSalary) + " - " + money(j.maxSalary), j.location, j.postedDate
            });
        }
    }

    private void loadEmployers() {
        employerModel.setRowCount(0);
        for (Employer e : Main.employers) {
            employerModel.addRow(new Object[] { e.id, e.name, e.company, e.email, e.industry });
        }
    }

    private void loadApplications(String candidateId) {
        applicationModel.setRowCount(0);
        for (Application a : Main.applications) {
            if (candidateId == null || a.candidateId.equalsIgnoreCase(candidateId)) {
                applicationModel.addRow(new Object[] { a.candidateId, a.jobId, a.status, a.matchScore + "%" });
            }
        }
    }

    private void loadSkills() {
        skillModel.setRowCount(0);
        for (Skill s : Main.skills) {
            skillModel.addRow(new Object[] { s.id, s.name, s.category, String.join(", ", s.related) });
        }
    }

    private void loadCombos() {
        reloadCombo(employerIdCombo, Main.employers.stream().map(e -> e.id + " - " + e.company).collect(Collectors.toList()));
        reloadCombo(applyCandidateCombo, Main.candidates.stream().map(c -> c.id + " - " + c.name).collect(Collectors.toList()));
        reloadCombo(applyJobCombo, Main.jobs.stream().map(j -> j.id + " - " + j.title).collect(Collectors.toList()));
    }

    private void sortCandidates(Comparator<Candidate> comparator) {
        List<Candidate> sorted = new ArrayList<>(Main.candidates);
        SortingAlgorithms.mergeSort(sorted, comparator);
        loadCandidates(sorted);
        setStatus("Sorted candidates.");
    }

    private void rankSelectedJob() {
        int row = jobTable.getSelectedRow();
        if (row < 0) {
            error("Select a job first.");
            return;
        }
        String id = String.valueOf(jobTable.getValueAt(jobTable.convertRowIndexToModel(row), 0));
        Job job = findJob(id);
        if (job == null) {
            error("Selected job was not found.");
            return;
        }
        rankModel.setRowCount(0);
        List<Candidate> ranked = SortingAlgorithms.rankCandidates(new ArrayList<>(Main.candidates), job.title, job.requiredSkills);
        int rank = 1;
        for (Candidate c : ranked) {
            rankModel.addRow(new Object[] { rank++, c.name + " (" + c.id + ")", c.experience, money(c.expectedSalary), c.computeMatchScore(job) + "%" });
        }
        setStatus("Ranked candidates for " + job.id + ".");
    }

    private void showSalaryMatches(int lo, int hi) {
        if (lo > hi) throw new IllegalArgumentException("Minimum salary cannot be greater than maximum salary.");
        List<Job> matches = Main.jobs.stream()
                .filter(j -> j.minSalary >= lo && j.minSalary <= hi)
                .collect(Collectors.toList());
        loadJobs();
        if (matches.isEmpty()) {
            setStatus("No jobs found in the salary range.");
            message("Salary Search", "No jobs found in that salary range.");
            return;
        }
        jobModel.setRowCount(0);
        for (Job j : matches) {
            jobModel.addRow(new Object[] {
                    j.id, j.employerId, j.title, j.company, String.join(", ", j.requiredSkills),
                    money(j.minSalary) + " - " + money(j.maxSalary), j.location, j.postedDate
            });
        }
        setStatus("Showing " + matches.size() + " jobs in the salary range.");
    }

    private void filterApplications(String candidateId) {
        if (candidateId.isEmpty()) {
            error("Choose a candidate first.");
            return;
        }
        loadApplications(candidateId);
        setStatus("Filtered applications for " + candidateId + ".");
    }

    private Candidate findCandidate(String id) {
        for (Candidate c : Main.candidates) {
            if (c.id.equalsIgnoreCase(id)) return c;
        }
        return null;
    }

    private Job findJob(String id) {
        for (Job j : Main.jobs) {
            if (j.id.equalsIgnoreCase(id)) return j;
        }
        return null;
    }

    private boolean applicationExists(String candidateId, String jobId) {
        for (Application application : Main.applications) {
            if (application.candidateId.equalsIgnoreCase(candidateId)
                    && application.jobId.equalsIgnoreCase(jobId)) {
                return true;
            }
        }
        return false;
    }

    private void selectTab(String title) {
        int index = tabs.indexOfTab(title);
        if (index >= 0) {
            tabs.setSelectedIndex(index);
        }
    }

    private void saveAndClose() {
        Main.saveData();
        dispose();
        System.exit(0);
    }

    private void setStatus(String text) {
        statusLabel.setText(text);
    }

    private static DefaultTableModel tableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(TABLE_HEADER);
        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setReorderingAllowed(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setGridColor(BORDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(SELECTED);
        table.setSelectionForeground(TEXT);
        table.setShowVerticalLines(false);
        table.setDefaultRenderer(Object.class, new CleanTableCellRenderer());
        return table;
    }

    private static JPanel tablePanel(JTable table) {
        JPanel panel = panel(new BorderLayout());
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private static JPanel panel(BorderLayout layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(PANEL_BG);
        panel.setBorder(BorderFactory.createLineBorder(BORDER));
        return panel;
    }

    private static JPanel formPanel(String title) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(PANEL_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(TEXT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        panel.add(label, gbc);
        return panel;
    }

    private static JPanel split(Component left, Component right, int divider) {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setResizeWeight(1.0);
        split.setDividerLocation(divider);
        split.setDividerSize(8);
        split.setContinuousLayout(true);
        split.setBorder(null);
        right.setPreferredSize(new Dimension(420, 10));
        JPanel panel = panel(new BorderLayout());
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private static JPanel wrapWithTitle(String title, Component component) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_BG);
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        panel.add(label, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    private static JTextField field() {
        return field(18);
    }

    private static JTextField field(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 32));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return field;
    }

    private static JButton button(String label) {
        return secondaryButton(label);
    }

    private static JButton primaryButton(String label) {
        JButton button = new JButton(label);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(ACCENT_DARK);
        button.setBackground(PANEL_BG);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_DARK),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(buttonSize(button, 140));
        return button;
    }

    private static JButton secondaryButton(String label) {
        JButton button = new JButton(label);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(TEXT);
        button.setBackground(PANEL_BG);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(buttonSize(button, 96));
        return button;
    }

    private static JButton menuButton(String title, String detail, Runnable action) {
        JButton button = new JButton("<html><div style='font-size:13px;'><b>" + title + "</b></div>"
                + "<div style='font-size:10px;color:#6b7280;'>" + detail + "</div></html>");
        button.setHorizontalAlignment(JButton.LEFT);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        button.setForeground(TEXT);
        button.setBackground(PANEL_BG);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.addActionListener(e -> action.run());
        return button;
    }

    private static void addField(JPanel panel, String label, Component input) {
        int row = (panel.getComponentCount() + 1) / 2;
        GridBagConstraints labelGbc = new GridBagConstraints();
        labelGbc.gridx = 0;
        labelGbc.gridy = row;
        labelGbc.anchor = GridBagConstraints.WEST;
        labelGbc.insets = new Insets(6, 0, 6, 12);
        JLabel jLabel = new JLabel(label);
        jLabel.setForeground(MUTED);
        jLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(jLabel, labelGbc);

        GridBagConstraints inputGbc = new GridBagConstraints();
        inputGbc.gridx = 1;
        inputGbc.gridy = labelGbc.gridy;
        inputGbc.weightx = 1;
        inputGbc.fill = GridBagConstraints.HORIZONTAL;
        inputGbc.insets = new Insets(6, 0, 6, 0);
        panel.add(input, inputGbc);
    }

    private static GridBagConstraints formButtonConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 1;
        gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.gridwidth = 1;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.anchor = GridBagConstraints.NORTHEAST;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(14, 0, 0, 0);
        return gbc;
    }

    private static Dimension buttonSize(JButton button, int minWidth) {
        Dimension preferred = button.getPreferredSize();
        return new Dimension(Math.max(preferred.width, minWidth), 32);
    }

    private static void reloadCombo(JComboBox<String> combo, List<String> values) {
        Object selected = combo.getSelectedItem();
        combo.removeAllItems();
        for (String value : values) combo.addItem(value);
        if (selected != null && values.contains(selected.toString())) {
            combo.setSelectedItem(selected);
        } else if (!values.isEmpty()) {
            combo.setSelectedIndex(0);
        }
    }

    private static void styleCombo(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setPreferredSize(new Dimension(220, 32));
        combo.setBackground(PANEL_BG);
    }

    private static JPanel statCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(4, 8));
        card.setBackground(PANEL_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLabel.setForeground(MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(TEXT);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private static String selected(JComboBox<String> combo) {
        Object item = combo.getSelectedItem();
        if (item == null) return "";
        String text = String.valueOf(item);
        int split = text.indexOf(" - ");
        return split >= 0 ? text.substring(0, split).trim() : text.trim();
    }

    private static String value(JTextField field) {
        String text = field.getText().trim();
        if (text.isEmpty()) throw new IllegalArgumentException("Required field is empty.");
        return text;
    }

    private static int parseInt(JTextField field, String label) {
        try {
            return Integer.parseInt(value(field));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid number for " + label + ".");
        }
    }

    private static String[] splitList(String text) {
        return Arrays.stream(text.split("[,;]"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);
    }

    private static void clear(JTextField... fields) {
        for (JTextField field : fields) field.setText("");
    }

    private static String money(int amount) {
        return String.format("Rs.%,d", amount);
    }

    private static int numericId(String id) {
        return Integer.parseInt(id.replaceAll("[^0-9]", ""));
    }

    private static <T> String nextId(String prefix, List<T> items) {
        int max = 0;
        for (T item : items) {
            String id = "";
            if (item instanceof Candidate candidate) id = candidate.id;
            if (item instanceof Job job) id = job.id;
            if (item instanceof Employer employer) id = employer.id;
            if (id.startsWith(prefix)) max = Math.max(max, numericId(id));
        }
        return prefix + String.format("%03d", max + 1);
    }

    private void message(String title, String text) {
        JOptionPane.showMessageDialog(this, text, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String text) {
        JOptionPane.showMessageDialog(this, text, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class CleanTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            if (isSelected) {
                component.setBackground(SELECTED);
                component.setForeground(TEXT);
            } else {
                component.setBackground(row % 2 == 0 ? PANEL_BG : ROW_ALT);
                component.setForeground(TEXT);
            }
            return component;
        }
    }
}
