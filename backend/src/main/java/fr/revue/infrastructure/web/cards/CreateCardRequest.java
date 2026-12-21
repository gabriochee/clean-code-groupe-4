package fr.revue.infrastructure.web.cards;

import fr.revue.domain.exception.InvalidInputException;
import fr.revue.domain.model.card.Metric;
import fr.revue.domain.model.card.ModulePath;
import fr.revue.domain.model.card.Tag;
import fr.revue.domain.model.card.Threshold;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public record CreateCardRequest(String module, Metric metric, BigDecimal threshold, List<String> tags) {

    public ModulePath modulePath() {
        return new ModulePath(module);
    }

    public Metric requiredMetric() {
        if (metric == null) {
            throw new InvalidInputException("Metric is required");
        }
        return metric;
    }

    public Threshold requiredThreshold() {
        return new Threshold(threshold);
    }

    public Set<Tag> cardTags() {
        if (tags == null) {
            return Set.of();
        }
        return tags.stream()
                .map(Tag::new)
                .collect(Collectors.toUnmodifiableSet());
    }
}
