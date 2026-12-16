package net.fhirfactory.harmonia.processing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** PF-001 verifies exact Topic value semantics and constructor validity. */
class Pf001TopicSemanticsTest {

    /** PF-001-01 preserves all supplied characters and uses exact value equality. */
    @Test
    @DisplayName("PF-001-01 Preserve exact Topic identity")
    void pf001_01_preserveExactIdentity() {
        Topic original = new Topic(new String(" Pay/v1 "));
        Topic equal = new Topic(new String(" Pay/v1 "));
        HashMap<Topic, String> lookup = new HashMap<>();
        lookup.put(original, "found");

        assertEquals(" Pay/v1 ", original.value());
        assertEquals(original, equal);
        assertEquals(equal, original);
        assertEquals(original.hashCode(), equal.hashCode());
        assertEquals("found", lookup.get(equal));
        for (String variant : new String[]{"pay/v1", "Pay/v1", " Pay/V1 ", " Pay/v2 "}) {
            Topic distinct = new Topic(new String(variant));
            assertNotEquals(original, distinct);
            assertNull(lookup.get(distinct), "variant must not find original identity: " + variant);
        }
    }

    /** PF-001-02 rejects null and blank identity while accepting adjacent nonblank text. */
    @Test
    @DisplayName("PF-001-02 Reject missing Topic identity")
    void pf001_02_rejectMissingIdentity() {
        for (String invalid : new String[]{null, "", " ", "\t\n", "\u2003"}) {
            assertThrows(IllegalArgumentException.class, () -> new Topic(invalid), String.valueOf(invalid));
        }
        assertEquals("x", new Topic("x").value());
    }
}