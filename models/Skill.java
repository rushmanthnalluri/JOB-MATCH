package models;

public class Skill {
    public String id, name, category;
    public String[] related;

    public Skill(String id, String name, String category, String[] related) {
        this.id = id; this.name = name; this.category = category; this.related = related;
    }

    @Override public String toString() {
        return String.format("[%s] %-20s | %-15s | Related: %s",
                id, name, category, String.join(", ", related));
    }
}
