package org.example.depguard.osv;

import java.util.List;

public class OsvQueryResponse {

    private List<OsvVulnerability> vulns;

    public List<OsvVulnerability> getVulns() {
        return vulns;
    }

    public void setVulns(List<OsvVulnerability> vulns) {
        this.vulns = vulns;
    }
}