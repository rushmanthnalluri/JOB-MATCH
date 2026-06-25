package models;

public class Employer {
    public String id, name, company, email, industry;

    public Employer(String id, String name, String company, String email, String industry) {
        this.id = id; this.name = name; this.company = company;
        this.email = email; this.industry = industry;
    }

    @Override public String toString() {
        return String.format("[%s] %-20s | %-25s | %s | %s",
                id, name, company, industry, email);
    }
}
