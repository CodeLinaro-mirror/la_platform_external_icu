/* GENERATED SOURCE. DO NOT MODIFY. */
// © 2026 and later: Unicode, Inc. and others.
// License & terms of use: http://www.unicode.org/copyright.html
package android.icu.dev.test.util;

import android.icu.text.CollationElementIterator;
import android.icu.text.Collator;
import android.icu.text.RuleBasedCollator;
import android.icu.util.ULocale;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import android.icu.testsharding.MainTestShard;

/** Concurrency regression tests for CollationTailoring. */
@MainTestShard
@RunWith(JUnit4.class)
public class CollationConcurrencyTest extends ConcurrencyTest {

    /** Concurrent getMaxExpansion() must see the volatile maxExpansions field. */
    @Test
    public void testCollationMaxExpansionsConcurrent() throws Exception {
        String[] localeIDs = {"en", "de", "ja", "zh", "ko", "fr"};
        runConcurrent(
                "CollationMaxExpansions",
                tid -> {
                    for (int i = 0; i < ITERATIONS; i++) {
                        String localeID = localeIDs[(tid + i) % localeIDs.length];
                        RuleBasedCollator col =
                                (RuleBasedCollator) Collator.getInstance(new ULocale(localeID));
                        assertNotNull("Collator should not be null for " + localeID, col);
                        // getCollationElementIterator triggers initMaxExpansions()
                        // which reads/writes the volatile maxExpansions field
                        CollationElementIterator cei =
                                col.getCollationElementIterator("test string");
                        int ce = cei.next();
                        assertTrue(
                                "should produce at least one collation element",
                                ce != CollationElementIterator.NULLORDER);
                        int maxExp = cei.getMaxExpansion(ce);
                        assertTrue("max expansion should be positive", maxExp > 0);
                    }
                });
    }
}
