package dev.techsphere.db.rotation.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.sql.SQLNonTransientConnectionException;
import java.sql.SQLTransientConnectionException;

@Aspect
@Component
public class FailoverAspect {

    private final FailoverRoutingDataSource routingDataSource;

    public FailoverAspect(FailoverRoutingDataSource routingDataSource) {
        this.routingDataSource = routingDataSource;
    }

    @Around("""
            execution(* javax.sql.DataSource.getConnection(..))
            || execution(* org.springframework.orm.jpa.EntityManagerFactoryUtils.doGetTransactionalEntityManager(..))
            || execution(* org.springframework.jdbc.datasource.DataSourceUtils.doGetConnection(..))
            """)
    public Object handleFailover(ProceedingJoinPoint pjp) throws Throwable {
        try {
            return pjp.proceed();
        } catch (Exception ex) {
            if (isConnectionFailure(ex) && routingDataSource.isPrimary()) {
                System.err.println("Detected DB1 failure! Switching to DB2...");
                routingDataSource.switchToSecondary();
            } else if (isConnectionFailure(ex) && !routingDataSource.isPrimary()) {
                System.err.println("Detected DB2 failure! Switching to DB1...");
                routingDataSource.switchToPrimary();
            }
            throw ex;
        }
    }

    private boolean isConnectionFailure(Throwable ex) {
        Throwable cause = ex;
        while (cause != null) {
            if (cause instanceof SQLTransientConnectionException ||
                    cause instanceof SQLNonTransientConnectionException ||
                    cause.getMessage().toLowerCase().contains("connection") ||
                    cause.getMessage().toLowerCase().contains("timeout")) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }
}
