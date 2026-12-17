package com.sdet.api.base;

import org.testng.annotations.AfterMethod;

public abstract class BaseTest {

    /** Runs after every test, even a failed one. */
    @AfterMethod(alwaysRun = true)
    public void cleanUp() {
        Cleanup.runAll();
    }
}
