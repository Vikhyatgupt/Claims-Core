package com.example.backend.calculation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.backend.calculation.service.RoundingRule;
import org.junit.jupiter.api.Test;


class RoundingRuleTest {

    @Test
    void halfRoundsUpAndBelowHalfRoundsDown() {
        assertEquals(1, RoundingRule.divideHalfUp(1, 2));
        assertEquals(0, RoundingRule.divideHalfUp(49, 100));
        assertEquals(1, RoundingRule.divideHalfUp(50, 100));
        assertEquals(1, RoundingRule.divideHalfUp(2, 3));
        assertEquals(0, RoundingRule.divideHalfUp(1, 3));
    }

    @Test
    void reducedLineIsRoundedToTheWholePaise() {
        
        assertEquals(166_667, RoundingRule.scaleByRatio(250_000, 400_000, 600_000));
    }

    @Test
    void coPayIsRoundedToTheNearestRupee() {
        
        assertEquals(50_100, RoundingRule.coPayToWholeRupee(100_100, 50));
        
        assertEquals(50_000, RoundingRule.coPayToWholeRupee(100_098, 50));
        
        assertEquals(533_300, RoundingRule.coPayToWholeRupee(2_666_740, 20));
    }
}