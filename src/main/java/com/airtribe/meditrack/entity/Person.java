package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.interfaces.Searchable;
import java.io.Serializable;

/**
 * Person — abstract base for all human entities in the system.
 * Demonstrates: encapsulation, abstraction, serialization.
 */
public abstract class Person implements Serializable {

    private static final long serialVersionUID = 1L;

    // Encapsulated fields — private, accessed via getters/setters
    private String id;
    private String name;
    private int    age;
    private String phone;
    private String email;

    /**
     * Constructor chaining: all concrete Person subclasses call super().
     */
    public Person(String id, String name, int age, String phone, String email) {
        this.id    = id;
        this.name  = name;
        this.age   = age;
        this.phone = phone;
        this.email = email;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getId()    { return id;    }
    public String getName()  { return name;  }
    public int    getAge()   { return age;   }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }

    // ── Setters (validated externally via Validator) ──────────────────────────

    public void setName(String name)   { this.name  = name;  }
    public void setAge(int age)        { this.age   = age;   }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }

    /**
     * Abstract method — every Person subtype must provide a display string.
     */
    public abstract String getDisplayInfo();

    /**
     * Abstract method — subclasses generate their bill differently (polymorphism).
     */
    public abstract double generateBill();

    @Override
    public String toString() {
        return String.format("[%s] %s | Age: %d | Phone: %s | Email: %s",
                id, name, age, phone, email);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Person)) return false;
        Person p = (Person) o;
        return id.equals(p.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
