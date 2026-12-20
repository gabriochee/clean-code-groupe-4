package fr.revue.domain.service;

import fr.revue.domain.model.card.Level;
import fr.revue.domain.model.review.Conformity;

public class LevelProgressionPolicy {

    public Level nextLevel(Level current, Conformity effectiveConformity) {
        if (current.isStabilized()) {
            return current;
        }
        return switch (effectiveConformity) {
            case CONFORM -> current.promote();
            case MINOR_DEVIATION -> current.demote();
            case MAJOR_DEVIATION -> Level.initial();
        };
    }
}
