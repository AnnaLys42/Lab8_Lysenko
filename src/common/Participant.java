package common;

import java.io.Serializable;
import java.util.Objects;

public class Participant implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private String email;
    private String affiliation;
    private String presentationTitle;

    public Participant() {}

    public Participant(String name, String email, String affiliation, String presentationTitle) {
        this.name = name;
        this.email = email;
        this.affiliation = affiliation;
        this.presentationTitle = presentationTitle;
    }

    // Геттери
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getAffiliation() { return affiliation; }
    public String getPresentationTitle() { return presentationTitle; }

    // Сеттери
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setAffiliation(String affiliation) { this.affiliation = affiliation; }
    public void setPresentationTitle(String presentationTitle) { this.presentationTitle = presentationTitle; }

    @Override
    public String toString() {
        return String.format("%s (%s) - %s: %s", name, email, affiliation, presentationTitle);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Participant that = (Participant) o;
        return Objects.equals(email, that.email);
    }

    @Override
    public int hashCode() { return Objects.hash(email); }
}