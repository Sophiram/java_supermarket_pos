package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

// ── User ─────────────────────────────────────
public class User {
    private int id;
    private String username;
    private String password;
    private String fullName;
    private String role;
    private boolean active;

    public User() {}
    public User(int id, String username, String fullName, String role) {
        this.id = id; this.username = username;
        this.fullName = fullName; this.role = role;
    }

    public int getId()           { return id; }
    public void setId(int id)   { this.id = id; }

    public String getUsername()              { return username; }
    public void setUsername(String u)        { this.username = u; }

    public String getPassword()              { return password; }
    public void setPassword(String p)        { this.password = p; }

    public String getFullName()              { return fullName; }
    public void setFullName(String n)        { this.fullName = n; }

    public String getRole()                  { return role; }
    public void setRole(String r)            { this.role = r; }

    public boolean isActive()                { return active; }
    public void setActive(boolean a)         { this.active = a; }

    public boolean isAdmin()                 { return "admin".equals(role); }

    @Override public String toString()       { return fullName + " (" + role + ")"; }
}