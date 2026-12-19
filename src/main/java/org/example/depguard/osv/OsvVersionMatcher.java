package org.example.depguard.osv;

import org.apache.maven.artifact.versioning.ComparableVersion;
import org.springframework.stereotype.Component;

@Component
public class OsvVersionMatcher {

    private int compareVersions(String v1, String v2) {
        return new ComparableVersion(v1)
                .compareTo(new ComparableVersion(v2));
    }

    private boolean isWithinRange(
            String version,
            String introduced,
            String fixed) {

        boolean afterIntroduced = introduced == null ||
                compareVersions(version, introduced) >= 0;

        boolean beforeFixed = fixed == null ||
                compareVersions(version, fixed) < 0;

        return afterIntroduced && beforeFixed;
    }

    boolean isAffectedByRange(String version, OsvRange range) {

        if (range == null || range.getEvents() == null ||
                range.getEvents().isEmpty()) {
            return false;
        }

        String introduced = null;

        for (OsvEvent event : range.getEvents()) {

            if (event.getIntroduced() != null) {
                introduced = event.getIntroduced();
            }

            if (event.getFixed() != null) {
                if (isWithinRange(version, introduced, event.getFixed())) {
                    return true;
                }
                introduced = null;
            }

            if (event.getLimit() != null) {
                if (isWithinRange(version, introduced, event.getLimit())) {
                    return true;
                }
                introduced = null;
            }

            if (event.getLastAffected() != null) {
                boolean afterIntroduced = introduced == null ||
                        compareVersions(version, introduced) >= 0;

                boolean beforeOrAtLastAffected =
                        compareVersions(version, event.getLastAffected()) <= 0;

                if (afterIntroduced && beforeOrAtLastAffected) {
                    return true;
                }

                introduced = null;
            }
        }

        return introduced != null &&
                compareVersions(version, introduced) >= 0;
    }

    public boolean isAffected(
            String dependencyName,
            String installedVersion,
            OsvAffected affected) {

        if (affected == null || dependencyName == null ||
                installedVersion == null) {
            return false;
        }

        if (affected.getPackageInfo() == null ||
                !dependencyName.equals(affected.getPackageInfo().getName())) {
            return false;
        }

        if (affected.getVersions() != null &&
                affected.getVersions().contains(installedVersion)) {
            return true;
        }

        if (affected.getRanges() != null) {
            for (OsvRange range : affected.getRanges()) {
                if (isAffectedByRange(installedVersion, range)) {
                    return true;
                }
            }
        }

        return false;
    }
}