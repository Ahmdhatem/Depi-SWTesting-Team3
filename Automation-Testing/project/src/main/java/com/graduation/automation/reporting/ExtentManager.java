package com.graduation.automation.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.graduation.automation.config.TestConfig;

public final class ExtentManager {

    private static ExtentReports extent;

    private ExtentManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            ExtentSparkReporter sparkReporter =
                    new ExtentSparkReporter(TestConfig.reportPath().toString());

            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);

            extent.setSystemInfo("Project", TestConfig.reportProject());
            extent.setSystemInfo("Tester", TestConfig.reportAuthor());
            extent.setSystemInfo("Type", "UI Automation");
        }
        return extent;
    }
}
