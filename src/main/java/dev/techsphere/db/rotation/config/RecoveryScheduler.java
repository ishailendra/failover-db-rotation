package dev.techsphere.db.rotation.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.Duration;
import java.util.concurrent.ScheduledFuture;

@Component
public class RecoveryScheduler {

    private final FailoverRoutingDataSource routingDataSource;
    private final DataSource primaryDataSource;
    private final TaskScheduler scheduler;

    private ScheduledFuture<?> recoveryTask;

    @Value("${failover.recovery.interval-minutes:5}")
    private int recoveryIntervalMinutes;

    public RecoveryScheduler(FailoverRoutingDataSource routingDataSource, DataSource primaryDataSource) {
        this.routingDataSource = routingDataSource;
        this.primaryDataSource = primaryDataSource;
        this.scheduler = createScheduler();
    }

    @PostConstruct
    void init() {
        System.out.println("RecoveryScheduler initialized with " + recoveryIntervalMinutes + " min interval.");
    }

    private TaskScheduler createScheduler() {
        ThreadPoolTaskScheduler taskScheduler = new ThreadPoolTaskScheduler();
        taskScheduler.setPoolSize(1);
        taskScheduler.setThreadNamePrefix("primary-db-recovery-");
        taskScheduler.initialize();
        return taskScheduler;
    }

    public synchronized void startRecoveryChecks() {
        if (recoveryTask != null && !recoveryTask.isCancelled()) {
            System.out.println("Recovery scheduler already running...");
            return;
        }
        System.out.println("Starting recovery scheduler (every " + recoveryIntervalMinutes + " mins)...");
        recoveryTask = scheduler.scheduleAtFixedRate(this::checkPrimaryDb,
                Duration.ofMinutes(recoveryIntervalMinutes));
    }

    private void checkPrimaryDb() {
        try (Connection conn = primaryDataSource.getConnection();
             var stmt = conn.createStatement()) {

            // For Oracle: lightweight validation query
            stmt.executeQuery("SELECT 1");// FROM DUAL

            System.out.println("✅ Primary DB is back online! Switching back...");
            routingDataSource.switchToPrimary();
            stopRecoveryChecks();

        } catch (Exception ex) {
            System.err.println("Primary DB still down: " + ex.getMessage());
        }
    }


    public synchronized void stopRecoveryChecks() {
        if (recoveryTask != null) {
            System.out.println("Stopping recovery scheduler...");
            recoveryTask.cancel(true);
            recoveryTask = null;
        }
    }
}
