package edu.sst.independentmakersmarketplace.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "seller_profiles")
public class SellerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "shop_name",
            nullable = false,
            length = 100)
    private String shopName;

    @Column(name = "email",
            nullable = false,
            unique = true,
            length = 255)
    private String email;

    @Column(name = "description", length = 1000)
    private String description;

    // Maker categories, stored lower-cased in their own table (one row per tag).
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "seller_profile_tags",
            joinColumns = @JoinColumn(name = "profile_id")
    )
    @Column(name = "tag", nullable = false, length = 50)
    @OrderBy
    private Set<String> tags = new LinkedHashSet<>();

    // Inverse side of Product.owner: a profile can own many listings.
    @OneToMany(
            mappedBy = "owner",
            fetch = FetchType.LAZY
    )
    private List<Product> products = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Empty Constructor (No - arg constructor) --> Required by JPA
    public SellerProfile() {}

    // ─── Getters and Setters ─────────────────────────────────────
    public Long getId() {
        return id;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<String> getTags() {
        return tags;
    }

    // Replaces the contents of the managed collection instead of swapping the
    // reference, so Hibernate keeps tracking the same collection instance.
    public void setTags(Set<String> tags) {
        this.tags.clear();
        if (tags != null) {
            this.tags.addAll(tags);
        }
    }

    public List<Product> getProducts() {
        return products;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
