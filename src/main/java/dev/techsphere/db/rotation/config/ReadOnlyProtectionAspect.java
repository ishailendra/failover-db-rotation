package dev.techsphere.db.rotation.config;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ReadOnlyProtectionAspect {

    private final FailoverRoutingDataSource routingDataSource;

    public ReadOnlyProtectionAspect(FailoverRoutingDataSource routingDataSource) {
        this.routingDataSource = routingDataSource;
    }

    @Before("execution(* org.springframework.data.repository.CrudRepository.save*(..)) || " +
            "execution(* org.springframework.data.repository.CrudRepository.delete*(..)) || " +
            "execution(* org.springframework.data.jpa.repository.JpaRepository.save*(..)) || " +
            "execution(* org.springframework.data.jpa.repository.JpaRepository.delete*(..))")
    public void preventWritesOnReadOnlyDb() {
        if ("SECONDARY".equals(routingDataSource.getCurrent())) {
            throw new IllegalStateException("Write operation blocked — current DB is read-only failover!");
        }
    }
}
