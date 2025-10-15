/*
package dev.techsphere.db.rotation.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Arrays;

*/
/**
 * Combined read-only protection for failover datasource setups.
 * Blocks any write operations when current datasource = secondary (read-only DB).
 *//*

@Aspect
@Component
public class ReadOnlyProtectionAspect {

    private final FailoverRoutingDataSource routingDataSource;

    public ReadOnlyProtectionAspect(FailoverRoutingDataSource routingDataSource) {
        this.routingDataSource = routingDataSource;
    }

    // --------------------------------------------------------------------
    // 1 JPA / Repository level protection
    // --------------------------------------------------------------------
    @Before("execution(* org.springframework.data.repository.CrudRepository.save*(..)) || " +
            "execution(* org.springframework.data.repository.CrudRepository.delete*(..)) || " +
            "execution(* org.springframework.data.jpa.repository.JpaRepository.save*(..)) || " +
            "execution(* org.springframework.data.jpa.repository.JpaRepository.delete*(..)) || " +
            "execution(* org.springframework.data.jpa.repository.JpaRepository.flush(..)) || " +
            "execution(* org.springframework.data.jpa.repository.JpaRepository.saveAll(..))")
    public void blockJpaWrites() {
        if (isSecondaryActive()) {
            throw new IllegalStateException(
                    "[READ-ONLY] Write operation blocked — current datasource is secondary (failover, read-only)."
            );
        }
    }

    // --------------------------------------------------------------------
    // 2 JDBC / Native query / JdbcTemplate protection
    // --------------------------------------------------------------------
    @Around("execution(* org.springframework.jdbc.core.JdbcTemplate.update*(..)) || " +
            "execution(* org.springframework.jdbc.core.JdbcTemplate.batchUpdate*(..)) || " +
            "execution(* java.sql.Statement.execute*(..)) || " +
            "execution(* java.sql.PreparedStatement.execute*(..)) || " +
            "execution(* java.sql.PreparedStatement.executeUpdate(..))")
    public Object blockJdbcWrites(ProceedingJoinPoint pjp) throws Throwable {
        if (isSecondaryActive()) {
            // Try to extract SQL argument if available
            String sql = extractSqlFromArgs(pjp.getArgs());

            if (isWriteSql(sql)) {
                throw new IllegalStateException(
                        "[READ-ONLY] SQL blocked on secondary DB: " + sql
                );
            }
        }
        return pjp.proceed();
    }

    // --------------------------------------------------------------------
    //  Helper methods
    // --------------------------------------------------------------------
    private boolean isSecondaryActive() {
        return "secondary".equalsIgnoreCase(routingDataSource.getCurrent());
    }

    private String extractSqlFromArgs(Object[] args) {
        if (args == null || args.length == 0) return "";
        Object first = args[0];
        if (first instanceof String) {
            return ((String) first).trim().toUpperCase();
        }
        return "";
    }

    private boolean isWriteSql(String sql) {
        if (sql == null) return false;
        return Arrays.stream(new String[]{"INSERT", "UPDATE", "DELETE", "MERGE", "CREATE", "ALTER", "DROP"})
                .anyMatch(sql::startsWith);
    }
}
*/
