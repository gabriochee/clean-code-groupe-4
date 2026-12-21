package fr.revue.domain.model.card;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class Card {

    private final UUID id;
    private final ModulePath module;
    private final Metric metric;
    private final Threshold threshold;
    private final Set<Tag> tags;
    private final Level level;
    private final LocalDate lastReviewDate;

    private Card(
            UUID id,
            ModulePath module,
            Metric metric,
            Threshold threshold,
            Set<Tag> tags,
            Level level,
            LocalDate lastReviewDate) {
        this.id = Objects.requireNonNull(id);
        this.module = Objects.requireNonNull(module);
        this.metric = Objects.requireNonNull(metric);
        this.threshold = Objects.requireNonNull(threshold);
        this.tags = Set.copyOf(tags);
        this.level = Objects.requireNonNull(level);
        this.lastReviewDate = lastReviewDate;
    }

    public static Card create(ModulePath module, Metric metric, Threshold threshold, Set<Tag> tags) {
        return new Card(UUID.randomUUID(), module, metric, threshold, tags, Level.initial(), null);
    }

    public UUID id() {
        return id;
    }

    public ModulePath module() {
        return module;
    }

    public Metric metric() {
        return metric;
    }

    public Threshold threshold() {
        return threshold;
    }

    public Set<Tag> tags() {
        return tags;
    }

    public Level level() {
        return level;
    }

    public Optional<LocalDate> lastReviewDate() {
        return Optional.ofNullable(lastReviewDate);
    }

    public Card reviewed(Level newLevel, LocalDate reviewedOn) {
        return new Card(id, module, metric, threshold, tags, newLevel, Objects.requireNonNull(reviewedOn));
    }

    public boolean hasAnyTagOf(Set<Tag> searchedTags) {
        return searchedTags.stream().anyMatch(tags::contains);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Card card && id.equals(card.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
