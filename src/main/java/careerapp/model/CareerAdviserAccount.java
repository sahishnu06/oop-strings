package careerapp.model;

/** A career adviser user, who manages careers and learning resources. */
public class CareerAdviserAccount extends UserAccount {

    public CareerAdviserAccount(int id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash);
    }

    public CareerAdviserAccount(String name, String email, String passwordHash) {
        this(0, name, email, passwordHash);
    }

    @Override
    public Role getRole() {
        return Role.ADVISER;
    }
}
