package ru.nsu.egorov.hashtable.resize;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ResizePolicyTest {

    @Test
    void defaultPolicyCalculatesThresholdsCorrectly() {
        ResizePolicy policy = new ResizePolicy();

        assertEquals(16, policy.initialCapacity());
        assertFalse(policy.shouldExpand(11, 16));
        assertTrue(policy.shouldExpand(12, 16));
        assertEquals(32, policy.expandedCapacity(16));

        assertFalse(policy.shouldShrink(2, 16));
        assertFalse(policy.shouldShrink(9, 32));
        assertTrue(policy.shouldShrink(8, 32));
        assertEquals(16, policy.shrunkCapacity(32));
        assertEquals(16, policy.shrunkCapacity(16));
    }

    @Test
    void invalidParametersThrowException() {
        assertThrows(IllegalArgumentException.class, () -> new ResizePolicy(0, 0.75));
        assertThrows(IllegalArgumentException.class, () -> new ResizePolicy(-4, 0.75));
        assertThrows(IllegalArgumentException.class, () -> new ResizePolicy(16, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new ResizePolicy(16, -0.5));
        assertThrows(IllegalArgumentException.class, () -> new ResizePolicy(16, 1.5));
        assertThrows(IllegalArgumentException.class, () -> new ResizePolicy(16, Double.NaN));
    }
}