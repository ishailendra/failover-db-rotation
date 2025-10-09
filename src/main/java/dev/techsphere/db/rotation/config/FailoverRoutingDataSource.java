package dev.techsphere.db.rotation.config;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

import java.util.concurrent.atomic.AtomicReference;

public class FailoverRoutingDataSource extends AbstractRoutingDataSource {

    private final AtomicReference<String> current = new AtomicReference<>("PRIMARY");

    @Override
    protected Object determineCurrentLookupKey() {
        return current.get();
    }

    public void switchToPrimary() {
        current.set("PRIMARY");
    }

    public void switchToSecondary() {
        current.set("SECONDARY");
    }

    public boolean isPrimary() {
        return "PRIMARY".equals(current.get());
    }

    public String getCurrent() {
        return current.get();
    }
}
