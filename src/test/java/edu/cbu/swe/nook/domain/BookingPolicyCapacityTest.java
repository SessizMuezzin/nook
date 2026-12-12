package edu.cbu.swe.nook.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/** NOOK-17 / SR-20 (member kit M-1): the group size must not exceed the room's capacity. */
class BookingPolicyCapacityTest {

    private static final Room A3 = new Room("A-3", "Group room A-3", RoomType.STUDY_ROOM, 4);
    private final BookingPolicy policy = new BookingPolicy(BookingRules.defaults());

    @Test
    void groupExactlyAsLargeAsTheRoomFits() {
        assertThatCode(() -> policy.checkCapacity(A3, 4)).doesNotThrowAnyException();
    }

    @Test
    void oneMorePersonThanTheCapacityIsRejected() {
        assertThatThrownBy(() -> policy.checkCapacity(A3, 5))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.OVER_CAPACITY);
    }

    @Test
    void singlePersonFits() {
        assertThatCode(() -> policy.checkCapacity(A3, 1)).doesNotThrowAnyException();
    }

    @Test
    void groupOfZeroIsInvalid() {
        assertThatThrownBy(() -> policy.checkCapacity(A3, 0))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.INVALID_GROUP_SIZE);
    }
}
