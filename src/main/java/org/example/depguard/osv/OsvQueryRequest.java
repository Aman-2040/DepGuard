package org.example.depguard.osv;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.example.depguard.dependency.Dependency;

public class OsvQueryRequest {

    @JsonProperty("package")
    private PackageInfo packageInfo;

    private String version;

    public PackageInfo getPackageInfo() {
        return packageInfo;
    }

    public void setPackageInfo(PackageInfo packageInfo) {
        this.packageInfo = packageInfo;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public static class PackageInfo {

        private String name;
        private String ecosystem;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEcosystem() {
            return ecosystem;
        }

        public void setEcosystem(String ecosystem) {
            this.ecosystem = ecosystem;
        }
    }

    public static OsvQueryRequest fromDependency(Dependency dependency) {

        OsvQueryRequest request = new OsvQueryRequest();

        PackageInfo packageInfo = new PackageInfo();
        packageInfo.setName(dependency.getName());
        packageInfo.setEcosystem("Maven");

        request.setPackageInfo(packageInfo);
        request.setVersion(dependency.getVersion());

        return request;
    }

}