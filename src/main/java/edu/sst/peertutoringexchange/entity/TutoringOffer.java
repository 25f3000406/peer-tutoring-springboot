package edu.sst.peertutoringexchange.entity;

import jakarta.persistence.*;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "tutoring_offers")
public class TutoringOffer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private TutorProfile owner;

    @ElementCollection
    @CollectionTable(name = "tutoring_offers_tags", joinColumns = @JoinColumn(name = "record_id"))
    @Column(name = "tag", nullable = false, length = 80)
    private Set<String> tags = new LinkedHashSet<>();

    protected TutoringOffer() {}

    public TutoringOffer(String title, String description, TutorProfile owner, Set<String> tags) {
        this.title = title;
        this.description = description;
        this.owner = owner;
        this.tags.addAll(tags);
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public TutorProfile getOwner() { return owner; }
    public void setOwner(TutorProfile owner) { this.owner = owner; }
    public Set<String> getTags() { return tags; }

    public void setTags(Set<String> tags) {
        this.tags.clear();
        this.tags.addAll(tags);
    }
}
