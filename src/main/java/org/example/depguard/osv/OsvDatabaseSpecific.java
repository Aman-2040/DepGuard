package org.example.depguard.osv;

import com.fasterxml.jackson.annotation.JsonProperty;

public class OsvDatabaseSpecific {

    @JsonProperty("database_specific")
    private OsvDatabaseSpecific databaseSpecific;
    private String severity;

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }
}