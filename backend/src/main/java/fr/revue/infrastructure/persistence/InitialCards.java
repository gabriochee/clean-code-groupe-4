package fr.revue.infrastructure.persistence;

import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Metric;
import fr.revue.domain.model.card.ModulePath;
import fr.revue.domain.model.card.Tag;
import fr.revue.domain.model.card.Threshold;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class InitialCards {

    private InitialCards() {
    }

    public static List<Card> all() {
        return List.of(
                card("src/order/OrderService.ts", Metric.CYCLOMATIC_COMPLEXITY, "10", "back", "domain"),
                card("src/order/OrderController.ts", Metric.FUNCTION_LENGTH, "30", "back", "api"),
                card("src/payment/PaymentService.ts", Metric.TEST_COVERAGE, "80", "back", "domain"),
                card("src/payment/PaymentGateway.ts", Metric.PARAMETER_COUNT, "4", "back", "infrastructure"),
                card("src/components/Cart.tsx", Metric.DUPLICATION_RATE, "5", "front"));
    }

    private static Card card(String module, Metric metric, String threshold, String... tags) {
        return Card.create(
                new ModulePath(module),
                metric,
                new Threshold(new BigDecimal(threshold)),
                toTags(tags));
    }

    private static Set<Tag> toTags(String... tags) {
        return Arrays.stream(tags)
                .map(Tag::new)
                .collect(Collectors.toUnmodifiableSet());
    }
}
