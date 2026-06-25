package models;

public class Job {
    public String id, employerId, title, company, location, postedDate;
    public String[] requiredSkills;
    public int minSalary, maxSalary;

    public Job(String id, String employerId, String title, String company,
        String[] requiredSkills, int minSalary, int maxSalary,
        String location, String postedDate) {
        this.id = id; this.employerId = employerId; this.title = title;
        this.company = company; this.requiredSkills = requiredSkills;
        this.minSalary = minSalary; this.maxSalary = maxSalary;
        this.location = location; this.postedDate = postedDate;
    }

    @Override public String toString() {
        return String.format("[%s] %-30s @ %-25s | Rs.%,d-Rs.%,d | %s | Posted: %s",
                id, title, company, minSalary, maxSalary, location, postedDate);
    }
}
