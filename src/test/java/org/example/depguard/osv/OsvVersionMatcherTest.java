package org.example.depguard.osv;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OsvVersionMatcherTest {

    private final OsvVersionMatcher matcher = new OsvVersionMatcher();

    @Test
    void shouldIdentifyVersionWithinFixedRange() {

        OsvRange range = new OsvRange();

        OsvEvent introduced = new OsvEvent();
        introduced.setIntroduced("2.13.0");

        OsvEvent fixed = new OsvEvent();
        fixed.setFixed("2.15.0");

        range.setEvents(List.of(introduced, fixed));

        assertTrue(matcher.isAffectedByRange("2.14.1", range));
        assertFalse(matcher.isAffectedByRange("2.15.0", range));
        assertFalse(matcher.isAffectedByRange("2.12.0", range));
    }

    @Test
    void shouldIdentifyVersionWithinLastAffectedRange() {

        OsvRange range = new OsvRange();

        OsvEvent introduced = new OsvEvent();
        introduced.setIntroduced("2.13.0");

        OsvEvent lastAffected = new OsvEvent();
        lastAffected.setLastAffected("2.14.1");

        range.setEvents(List.of(introduced, lastAffected));

        assertTrue(matcher.isAffectedByRange("2.14.1", range));
        assertFalse(matcher.isAffectedByRange("2.14.2", range));
        assertFalse(matcher.isAffectedByRange("2.12.0", range));
    }

    @Test
    void shouldHandleMultipleAffectedRanges() {

        OsvRange range = new OsvRange();

        OsvEvent e1 = new OsvEvent();
        e1.setIntroduced("2.0.0");

        OsvEvent e2 = new OsvEvent();
        e2.setFixed("2.5.0");

        OsvEvent e3 = new OsvEvent();
        e3.setIntroduced("2.8.0");

        OsvEvent e4 = new OsvEvent();
        e4.setFixed("2.10.0");

        range.setEvents(List.of(e1, e2, e3, e4));

        assertTrue(matcher.isAffectedByRange("2.3.0", range));
        assertFalse(matcher.isAffectedByRange("2.6.0", range));
        assertTrue(matcher.isAffectedByRange("2.9.0", range));
        assertFalse(matcher.isAffectedByRange("2.10.0", range));
    }

    @Test
    void shouldMatchPackageAndAffectedVersion() {

        OsvAffected affected = new OsvAffected();

        OsvAffectedPackage packageInfo = new OsvAffectedPackage();
        packageInfo.setName("org.apache.logging.log4j:log4j-core");
        packageInfo.setEcosystem("Maven");

        affected.setPackageInfo(packageInfo);
        affected.setVersions(List.of("2.14.1", "2.14.2"));

        assertTrue(matcher.isAffected(
                "org.apache.logging.log4j:log4j-core",
                "2.14.1",
                affected
        ));
    }

    @Test
    void shouldRejectDifferentPackage() {

        OsvAffected affected = new OsvAffected();

        OsvAffectedPackage packageInfo = new OsvAffectedPackage();
        packageInfo.setName("org.ops4j.pax.logging:pax-logging-log4j2");

        affected.setPackageInfo(packageInfo);

        assertFalse(matcher.isAffected(
                "org.apache.logging.log4j:log4j-core",
                "2.14.1",
                affected
        ));
    }

    @Test
    void shouldMatchVersionUsingAffectedRanges() {

        OsvAffected affected = new OsvAffected();

        OsvAffectedPackage packageInfo = new OsvAffectedPackage();
        packageInfo.setName("org.apache.logging.log4j:log4j-core");

        affected.setPackageInfo(packageInfo);

        OsvEvent introduced = new OsvEvent();
        introduced.setIntroduced("2.13.0");

        OsvEvent fixed = new OsvEvent();
        fixed.setFixed("2.15.0");

        OsvRange range = new OsvRange();
        range.setEvents(List.of(introduced, fixed));

        affected.setRanges(List.of(range));

        assertTrue(matcher.isAffected(
                "org.apache.logging.log4j:log4j-core",
                "2.14.1",
                affected
        ));

        assertFalse(matcher.isAffected(
                "org.apache.logging.log4j:log4j-core",
                "2.15.0",
                affected
        ));
    }

    @Test
    void shouldHandleLimitEvent() {

        OsvRange range = new OsvRange();

        OsvEvent introduced = new OsvEvent();
        introduced.setIntroduced("2.0.0");

        OsvEvent limit = new OsvEvent();
        limit.setLimit("2.5.0");

        range.setEvents(List.of(introduced, limit));

        assertTrue(matcher.isAffectedByRange("2.3.0", range));
        assertFalse(matcher.isAffectedByRange("2.5.0", range));
    }

    @Test
    void shouldReturnFalseWhenAffectedIsNull() {
        assertFalse(matcher.isAffected(
                "org.apache.logging.log4j:log4j-core",
                "2.14.1",
                null
        ));
    }

    @Test
    void shouldReturnFalseWhenRangeHasNoEvents() {
        OsvRange range = new OsvRange();

        assertFalse(matcher.isAffectedByRange("2.14.1", range));
    }

}