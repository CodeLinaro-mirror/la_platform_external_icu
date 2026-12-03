/* GENERATED SOURCE. DO NOT MODIFY. */
// © 2016 and later: Unicode, Inc. and others.
// License & terms of use: http://www.unicode.org/copyright.html

package android.icu.dev.test.impl;

import static org.junit.Assert.*;

import android.icu.util.ULocale;
import android.icu.util.UResourceBundle;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.MissingResourceException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import android.icu.testsharding.MainTestShard;

@MainTestShard
@RunWith(JUnit4.class)
public class ResourceBundleWrapperCachingTest {
    // BEGIN Android-added: Directory resource URLs return null on Android APK/DEX classloaders,
    // so delegate resource lookup to the test class using a resource path prefix.
    private static ClassLoader createPrefixedClassLoader(String prefix) {
        return new ClassLoader(null) {
            @Override
            protected URL findResource(String name) {
                String rel = name.startsWith("/") ? name.substring(1) : name;
                return ResourceBundleWrapperCachingTest.class.getResource(prefix + rel);
            }
        };
    }
    // END Android-added

    @Test
    public void testCacheOnDifferentClassloaders() {
        // Loading first bundle
        // Android-changed: Use prefix-delegating ClassLoader instead of directory URLClassLoader.
        {
            var firstCL = createPrefixedClassLoader("/android/icu/dev/test/locale/first/");
            // Making sure that resources are available
            assertNotNull(firstCL.getResource("localization.properties"));
            assertNotNull(firstCL.getResource("localization_de.properties"));

            // Getting the bundle. Since RootType here will be JAVA,
            // ResourceBundleWrapper is chosen by UResourceBundle#instantiateBundle as
            // implementation
            // Passed locale here should not matter
            var bundle = UResourceBundle.getBundleInstance("localization", ULocale.GERMAN, firstCL);

            // Only 'First' should be present
            assertEquals("Dies ist eine erste Zeile", bundle.getString("First"));
            // 'Second' is not in the first bundle
            assertThrows(MissingResourceException.class, () -> bundle.getString("Second"));
        }

        // Loading second bundle
        // Android-changed: Use prefix-delegating ClassLoader instead of directory URLClassLoader.
        try {
            var secondFL = createPrefixedClassLoader("/android/icu/dev/test/locale/second/");
            // Making sure that resources are available
            assertNotNull(secondFL.getResource("localization.properties"));
            assertNotNull(secondFL.getResource("localization_de.properties"));

            // Making sure that second bundle has `Second` in the localization file (unlike the
            // first one)
            try (var is = secondFL.getResourceAsStream("localization.properties")) {
                assertTrue(
                        new String(is.readAllBytes(), StandardCharsets.UTF_8)
                                .contains("Second=This is a second line"));
            }

            // Getting the bundle, same as the first one
            var bundle =
                    UResourceBundle.getBundleInstance("localization", ULocale.GERMAN, secondFL);

            assertEquals("Dies ist eine erste Zeile", bundle.getString("First"));
            // Must contain 'Second' and not throw MissingResourceException if cached properly (no
            // clash between first and second)
            assertEquals("Dies ist eine zweite Zeile", bundle.getString("Second"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
