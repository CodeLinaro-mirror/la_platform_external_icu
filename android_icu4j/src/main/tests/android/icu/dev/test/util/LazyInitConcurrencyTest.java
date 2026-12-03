/* GENERATED SOURCE. DO NOT MODIFY. */
// © 2026 and later: Unicode, Inc. and others.
// License & terms of use: http://www.unicode.org/copyright.html
package android.icu.dev.test.util;

import android.icu.lang.CharacterProperties;
import android.icu.lang.UProperty;
import android.icu.text.LocaleDisplayNames;
import android.icu.text.LocaleDisplayNames.DialectHandling;
import android.icu.text.MeasureFormat;
import android.icu.text.PluralRules;
import android.icu.text.SimpleDateFormat;
import android.icu.text.StringPrep;
import android.icu.util.Measure;
import android.icu.util.MeasureUnit;
import android.icu.util.Region;
import android.icu.util.ULocale;
import android.icu.util.UResourceBundle;
import java.util.Date;
import java.util.Enumeration;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import android.icu.testsharding.MainTestShard;

/**
 * Concurrency regression tests for lazy initialization patterns: volatile DCL, ConcurrentHashMap
 * caches, and AtomicReferenceArray.
 */
@MainTestShard
@RunWith(JUnit4.class)
public class LazyInitConcurrencyTest extends ConcurrencyTest {

    @Test
    public void testPluralRulesForLocaleConcurrent() throws Exception {
        ULocale[] locales = {
            ULocale.ENGLISH,
            ULocale.FRENCH,
            ULocale.GERMAN,
            ULocale.JAPANESE,
            new ULocale("ar"),
            new ULocale("ru")
        };
        runConcurrent(
                "PluralRulesForLocale",
                tid -> {
                    for (int i = 0; i < ITERATIONS; i++) {
                        ULocale loc = locales[(tid + i) % locales.length];
                        PluralRules rules = PluralRules.forLocale(loc);
                        assertNotNull("PluralRules should not be null for " + loc, rules);
                    }
                });
    }

    @Test
    public void testMeasureFormatConcurrent() throws Exception {
        runConcurrent(
                "MeasureFormat",
                tid -> {
                    MeasureFormat fmt =
                            MeasureFormat.getInstance(
                                    ULocale.ENGLISH, MeasureFormat.FormatWidth.WIDE);
                    MeasureUnit[] units = {
                        MeasureUnit.METER,
                        MeasureUnit.KILOMETER,
                        MeasureUnit.KILOGRAM,
                        MeasureUnit.CELSIUS
                    };
                    for (int i = 0; i < ITERATIONS; i++) {
                        MeasureUnit unit = units[(tid + i) % units.length];
                        String result = fmt.format(new Measure(42, unit));
                        assertNotNull("MeasureFormat result should not be null", result);
                        assertFalse("MeasureFormat result should not be empty", result.isEmpty());
                    }
                });
    }

    @Test
    public void testRegionGetInstanceConcurrent() throws Exception {
        String[] codes = {"US", "DE", "JP", "CN", "FR", "GB", "BR", "IN"};
        runConcurrent(
                "RegionGetInstance",
                tid -> {
                    for (int i = 0; i < ITERATIONS; i++) {
                        String code = codes[(tid + i) % codes.length];
                        Region region = Region.getInstance(code);
                        assertNotNull("Region should not be null for " + code, region);
                        assertEquals("Region code should match", code, region.toString());
                    }
                });
    }

    @Test
    public void testSimpleDateFormatDefaultPatternConcurrent() throws Exception {
        runConcurrent(
                "SimpleDateFormatDefaultPattern",
                tid -> {
                    for (int i = 0; i < ITERATIONS; i++) {
                        SimpleDateFormat sdf = new SimpleDateFormat();
                        assertNotNull("SimpleDateFormat should not be null", sdf);
                        String result = sdf.format(new Date());
                        assertNotNull("format result should not be null", result);
                    }
                });
    }

    @Test
    public void testLocaleDisplayNamesConcurrent() throws Exception {
        ULocale[] locales = {ULocale.ENGLISH, ULocale.FRENCH, ULocale.GERMAN, ULocale.JAPANESE};
        runConcurrent(
                "LocaleDisplayNames",
                tid -> {
                    for (int i = 0; i < ITERATIONS; i++) {
                        ULocale loc = locales[(tid + i) % locales.length];
                        LocaleDisplayNames ldn =
                                LocaleDisplayNames.getInstance(loc, DialectHandling.STANDARD_NAMES);
                        assertNotNull("LocaleDisplayNames should not be null", ldn);
                        String name = ldn.localeDisplayName(ULocale.US);
                        assertNotNull("Display name should not be null", name);
                        assertFalse("Display name should not be empty", name.isEmpty());
                    }
                });
    }

    @Test
    public void testCharacterPropertiesConcurrent() throws Exception {
        runConcurrent(
                "CharacterProperties",
                tid -> {
                    for (int i = 0; i < ITERATIONS; i++) {
                        int prop = (tid + i) % (UProperty.BINARY_LIMIT);
                        try {
                            android.icu.text.UnicodeSet set =
                                    CharacterProperties.getBinaryPropertySet(prop);
                            assertNotNull("getBinaryPropertySet should not return null", set);
                        } catch (IllegalArgumentException e) {
                            // Some properties may not be supported
                        }
                    }
                });
    }

    @Test
    public void testStringPrepGetInstanceConcurrent() throws Exception {
        runConcurrent(
                "StringPrepGetInstance",
                tid -> {
                    for (int i = 0; i < ITERATIONS; i++) {
                        int profile = (tid + i) % 8;
                        try {
                            StringPrep prep = StringPrep.getInstance(profile);
                            assertNotNull(
                                    "StringPrep should not be null for profile " + profile, prep);
                        } catch (IllegalArgumentException e) {
                            // Some profiles may not be supported
                        }
                    }
                });
    }

    /**
     * Concurrent ResourceBundleWrapper.initKeysVector() calls on shared parent bundles could cause
     * ArrayIndexOutOfBoundsException from concurrent ArrayList.add().
     *
     * <p>See https://github.com/eclipse-birt/birt/issues/2394
     */
    @Test
    public void testResourceBundleWrapperConcurrent() throws Exception {
        String[] locales = {"en", "de", "fr", "ja", "zh", "ko", "es", "it"};
        runConcurrent(
                "ResourceBundleWrapper",
                tid -> {
                    for (int i = 0; i < ITERATIONS; i++) {
                        String locale = locales[(tid + i) % locales.length];
                        UResourceBundle bundle =
                                UResourceBundle.getBundleInstance(
                                        "android.icu.impl.data.HolidayBundle", locale);
                        Enumeration<String> keys = bundle.getKeys();
                        while (keys.hasMoreElements()) {
                            keys.nextElement();
                        }
                    }
                });
    }
}
