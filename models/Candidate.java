package models;

public class Candidate {
    public String id, name, email;
    public String[] skills;
    public int experience, expectedSalary;

    public Candidate(String id, String name, String email,
              String[] skills, int experience, int expectedSalary) {
        this.id = id; this.name = name; this.email = email;
        this.skills = skills;
        this.experience = experience; this.expectedSalary = expectedSalary;
    }

    public int computeMatchScore(Job job) {
        if (job.requiredSkills.length == 0) return 0;
        int count = 0;
        for (String mine : skills)
            for (String req : job.requiredSkills)
                if (mine.trim().equalsIgnoreCase(req.trim())) { count++; break; }
        return count * 100 / job.requiredSkills.length;
    }

    @Override public String toString() {
        return String.format("[%s] %-20s | %2d yrs | Rs.%,d/yr | Skills: %s",
                id, name, experience, expectedSalary, String.join(", ", skills));
    }
}
