package org.example.depguard.osv;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OsvServiceTest {

    @Test
    void shouldReturnVulnerabilities() {

        OsvService osvService = new OsvService();

        OsvQueryRequest request = new OsvQueryRequest();

        OsvQueryRequest.PackageInfo packageInfo =
                new OsvQueryRequest.PackageInfo();

        packageInfo.setName("org.apache.logging.log4j:log4j-core");
        packageInfo.setEcosystem("Maven");

        request.setPackageInfo(packageInfo);
        request.setVersion("2.14.1");

        OsvQueryResponse response =
                osvService.checkVulnerability(request);

        assertNotNull(response);
        assertNotNull(response.getVulns());
        assertFalse(response.getVulns().isEmpty());

        System.out.println("Vulnerabilities found: " +
                response.getVulns().size());

        response.getVulns().forEach(v ->
                System.out.println(v.getId() + " - " + v.getSummary()));
    }
}