package ru.kobzev.qa.support;

import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;

public abstract class UiTest<D extends WebDriver> {
    protected D driver;

    @AfterMethod(alwaysRun = true)
    public void closeSession(ITestResult result) {
        if (driver == null) {
            return;
        }
        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                FailureArtifacts.save(driver, result);
            }
        } finally {
            try {
                driver.quit();
            } finally {
                driver = null;
            }
        }
    }
}
