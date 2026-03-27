package com.pharmaledger.listeners;

import com.pharmaledger.services.AlertSchedulerService;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Starts the auto alert scheduler when the application loads.
 * Runs every 30 seconds (for testing; change to 60*60*1000 for production).
 */
@WebListener
public class AlertSchedulerListener implements ServletContextListener {

    private static final long INTERVAL_MS = 30 * 1000; // 30 seconds
    private final AtomicReference<Timer> timerRef = new AtomicReference<>();

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        Timer timer = new Timer("PharmaLedger-AlertScheduler", true);
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                new AlertSchedulerService().run();
            }
        }, 5_000, INTERVAL_MS); // First run after 5s, then every 30s
        timerRef.set(timer);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        Timer t = timerRef.getAndSet(null);
        if (t != null) t.cancel();
    }
}
