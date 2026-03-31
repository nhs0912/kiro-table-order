package com.tableorder.deposit.service;

import com.tableorder.deposit.model.DepositStatus;
import net.jqwik.api.*;

import java.util.Map;
import java.util.Set;

/**
 * PBT: 보증금 상태 전이 속성 테스트
 */
class DepositStatusPropertyTest {

    private static final Map<DepositStatus, Set<DepositStatus>> VALID_TRANSITIONS = Map.of(
            DepositStatus.NOT_COLLECTED, Set.of(DepositStatus.COLLECTED),
            DepositStatus.COLLECTED, Set.of(DepositStatus.REFUNDED, DepositStatus.FORFEITED)
    );

    /**
     * Property 3: 유효 전이는 항상 성공
     */
    @Property
    void validTransitionsAlwaysSucceed(
            @ForAll("validTransitionPairs") DepositTransitionPair pair) {
        assert pair.from().canTransitionTo(pair.to())
                : String.format("%s → %s 전이가 실패했습니다", pair.from(), pair.to());
    }

    /**
     * Property 4: 무효 전이는 항상 거부
     */
    @Property
    void invalidTransitionsAlwaysRejected(
            @ForAll("invalidTransitionPairs") DepositTransitionPair pair) {
        assert !pair.from().canTransitionTo(pair.to())
                : String.format("%s → %s 전이가 허용되었습니다", pair.from(), pair.to());
    }

    /**
     * Property 5: REFUNDED/FORFEITED는 종료 상태 (더 이상 전이 불가)
     */
    @Property
    void terminalStatesCannotTransition(
            @ForAll("terminalStates") DepositStatus terminal,
            @ForAll("allStatuses") DepositStatus target) {
        assert !terminal.canTransitionTo(target)
                : String.format("종료 상태 %s에서 %s로 전이가 허용되었습니다", terminal, target);
    }

    @Provide
    Arbitrary<DepositTransitionPair> validTransitionPairs() {
        return Arbitraries.of(
                new DepositTransitionPair(DepositStatus.NOT_COLLECTED, DepositStatus.COLLECTED),
                new DepositTransitionPair(DepositStatus.COLLECTED, DepositStatus.REFUNDED),
                new DepositTransitionPair(DepositStatus.COLLECTED, DepositStatus.FORFEITED)
        );
    }

    @Provide
    Arbitrary<DepositTransitionPair> invalidTransitionPairs() {
        return Arbitraries.of(
                new DepositTransitionPair(DepositStatus.NOT_COLLECTED, DepositStatus.REFUNDED),
                new DepositTransitionPair(DepositStatus.NOT_COLLECTED, DepositStatus.FORFEITED),
                new DepositTransitionPair(DepositStatus.REFUNDED, DepositStatus.COLLECTED),
                new DepositTransitionPair(DepositStatus.REFUNDED, DepositStatus.NOT_COLLECTED),
                new DepositTransitionPair(DepositStatus.FORFEITED, DepositStatus.COLLECTED),
                new DepositTransitionPair(DepositStatus.FORFEITED, DepositStatus.REFUNDED)
        );
    }

    @Provide
    Arbitrary<DepositStatus> terminalStates() {
        return Arbitraries.of(DepositStatus.REFUNDED, DepositStatus.FORFEITED);
    }

    @Provide
    Arbitrary<DepositStatus> allStatuses() {
        return Arbitraries.of(DepositStatus.values());
    }

    record DepositTransitionPair(DepositStatus from, DepositStatus to) {}
}
