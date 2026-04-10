package com.studentportal.listeners;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.ISuiteListener;
import org.testng.ISuite;

/**
 * TestNG listener for suite-level logging.
 * Registered in testng.xml under &lt;listeners&gt;.
 */
public class TestNGListener implements ITestListener, ISuiteListener {

    private static final Logger log = LogManager.getLogger(TestNGListener.class);

    // ── Suite ─────────────────────────────────────────────────────────────────

    @Override
    public void onStart(ISuite suite) {
        log.info("╔══════════════════════════════════════════════════════════╗");
        log.info("║  Suite START: {}",  suite.getName());
        log.info("╚══════════════════════════════════════════════════════════╝");
    }

    @Override
    public void onFinish(ISuite suite) {
        log.info("╔══════════════════════════════════════════════════════════╗");
        log.info("║  Suite FINISH: {}", suite.getName());
        log.info("╚══════════════════════════════════════════════════════════╝");
    }

    // ── Test ──────────────────────────────────────────────────────────────────

    @Override
    public void onTestStart(ITestResult result) {
        log.info("► TEST START : {}", result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("✓ TEST PASS  : {} ({}ms)",
            result.getName(), elapsed(result));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log.error("✗ TEST FAIL  : {} ({}ms) — {}",
            result.getName(), elapsed(result),
            result.getThrowable() != null ? result.getThrowable().getMessage() : "no exception");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("⊘ TEST SKIP  : {}", result.getName());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private long elapsed(ITestResult r) {
        return r.getEndMillis() - r.getStartMillis();
    }
}
