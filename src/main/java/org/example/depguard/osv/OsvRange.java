package org.example.depguard.osv;

import java.util.List;

public class OsvRange {

    private String type;
    private List<OsvEvent> events;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<OsvEvent> getEvents() {
        return events;
    }

    public void setEvents(List<OsvEvent> events) {
        this.events = events;
    }
}