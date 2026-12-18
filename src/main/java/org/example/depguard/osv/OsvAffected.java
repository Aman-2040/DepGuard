package org.example.depguard.osv;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class OsvAffected {

    @JsonProperty("package")
    private OsvAffectedPackage packageInfo;
    private List<String> versions;
    private List<OsvRange> ranges;

    public OsvAffectedPackage getPackageInfo() {
        return packageInfo;
    }

    public void setPackageInfo(OsvAffectedPackage packageInfo) {
        this.packageInfo = packageInfo;
    }

    public List<String> getVersions() {
        return versions;
    }

    public void setVersions(List<String> versions) {
        this.versions = versions;
    }

    public List<OsvRange> getRanges() {
        return ranges;
    }

    public void setRanges(List<OsvRange> ranges) {
        this.ranges = ranges;
    }
}