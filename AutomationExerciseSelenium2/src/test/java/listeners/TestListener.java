package listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import utils.DriverFactory;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

public class TestListener implements ITestListener {

    private static ExtentReports extent;
    private ExtentTest test;

    @Override
    public void onStart(ITestContext context) {
        ExtentSparkReporter spark = new ExtentSparkReporter("target/ExtentReport.html");
        extent = new ExtentReports();
        extent.attachReporter(spark);
    }

    @Override
    public void onTestStart(ITestResult result) {
        test = extent.createTest(result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        test.log(Status.PASS, "Test passed: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        test.log(Status.SKIP, "Test skipped: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        test.log(Status.FAIL, "Test failed: " + result.getMethod().getMethodName());
        if (result.getThrowable() != null) {
            test.log(Status.FAIL, result.getThrowable());
        }

        WebDriver driver = DriverFactory.getDriver();
        if (driver == null) {
            return;
        }

        try {
            String url = driver.getCurrentUrl();
            String title = driver.getTitle();
            test.log(Status.INFO, "Failure URL: " + url);
            test.log(Status.INFO, "Failure title: " + title);
            System.out.println("FAILURE URL: " + url);
            System.out.println("FAILURE TITLE: " + title);
            Path sourcePath = Paths.get("target", "failure-page.html");
            Files.writeString(sourcePath, driver.getPageSource());
        } catch (Exception e) {
            test.log(Status.WARNING, "Could not read failure URL/title: " + e.getMessage());
        }

        try {
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path screenshotDir = Paths.get("target", "screenshots");
            Files.createDirectories(screenshotDir);

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            Path destination = screenshotDir.resolve(
                    result.getMethod().getMethodName() + "_" + timestamp + ".png"
            );
            Files.copy(source.toPath(), destination);
            test.addScreenCaptureFromPath(destination.toString());
        } catch (Exception e) {
            test.log(Status.WARNING, "Screenshot capture failed: " + e.getMessage());
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) {
            extent.flush();
        }
    }
}
