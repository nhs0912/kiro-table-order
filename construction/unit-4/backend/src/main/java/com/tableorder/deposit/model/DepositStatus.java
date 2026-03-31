package com.tableorder.deposit.model;

import java.util.Map;
import java.util.Set;

public enum DepositStatus {
    NOT_COLLECTED,
    COLLECTED,
    REFUNDED,
    FORFEITED;

    private static final Map<DepositStatus, Set<DepositStatus>> VALID_TRANSITIONS = Map.of(
            NOT_COLLECTED, Set.of(COLLECTED),
            COLLECTED, Set.of(REFUNDED, FORFEITED)
    );

    public boolean canTransitionTo(DepositStatus target) {
        Set<DepositStatus> allowed = VALID_TRANSITIONS.get(this);
        return allowed != null && allowed.contains(target);
    }
}
