package model;

public class User {

    public enum Role {
        ADMIN, USER
    }

    private long id;
    private String email;
    private String passwordHash;  // hashé avec BCrypt si LOCAL
    private String provider;      // "LOCAL" ou "GOOGLE"
    private Role role;            // ADMIN ou USER
    private String name;
    private String pictureUrl;

    // ---- Constructeurs ----
    public User() {}

    public User(long id, String email, String provider, Role role, String name, String pictureUrl) {
        this.id = id;
        this.email = email;
        this.provider = provider;
        this.role = role;
        this.name = name;
        this.pictureUrl = pictureUrl;
    }

    public User(String email, String passwordHash, String provider, Role role, String name) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.provider = provider;
        this.role = role;
        this.name = name;
    }

    // ---- Getters / Setters ----
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPictureUrl() {
        return pictureUrl;
    }

    public void setPictureUrl(String pictureUrl) {
        this.pictureUrl = pictureUrl;
    }

    // ---- Utilitaire ----
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", provider='" + provider + '\'' +
                ", role=" + role +
                ", name='" + name + '\'' +
                ", pictureUrl='" + pictureUrl + '\'' +
                '}';
    }
}
