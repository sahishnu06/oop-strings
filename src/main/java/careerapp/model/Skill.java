package careerapp.model;

import java.util.Locale;
import java.util.Objects;

/**
 * A skill such as "Java" or "Communication". Skill names are unique, so two
 * Skill objects with the same name (ignoring case) are equal. That lets a
 * Skill be used safely as a key in a {@code Map<Skill, Integer>}.
 */
public class Skill {

    /** Proficiency scale used everywhere in the app. */
    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 5;

    private int id;
    private String name;
    private String category;   // "type" in the class diagram

    public Skill(int id, String name, String category) {
        this.id = id;
        this.name = name;
        this.category = category;
    }

    public Skill(String name, String category) {
        this(0, name, category);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Skill other)) return false;
        return name != null && other.name != null
                && name.toLowerCase(Locale.ROOT).equals(other.name.toLowerCase(Locale.ROOT));
    }

    @Override
    public int hashCode() {
        return Objects.hash(name == null ? null : name.toLowerCase(Locale.ROOT));
    }

    @Override
    public String toString() {
        return name;
    }
}
