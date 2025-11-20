package com.stepDefinations;

import com.base.DriverManager;
import com.pages.LoginPage;
import utils.ExcelUtils;
import io.cucumber.java.en.*;
import com.pages.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.time.Duration;

public class MainSteps {

	private WebDriver driver = DriverManager.getDriver();
	private LoginPage loginPage = new LoginPage(driver);
	private AdminPage adminPage = new AdminPage(driver);
	private PIMPage PIMPage = new PIMPage(driver);
	private LeavePage LeavePage = new LeavePage(driver);

	private ExcelUtils excelUtils;
	private int currentRow;

	// -------------------- LOGIN SCENARIO --------------------

	@Given("the user launches the Chrome browser")
	public void launch_browser() {
		// DriverManager handles browser setup
	}

	@And("navigates to the OrangeHRM login page")
	public void navigate_to_login_page() {
		driver.get("https://opensource-demo.orangehrmlive.com/");
	}

	@When("the user enters credentials from Excel row {int}")
	public void enter_credentials_from_excel(int rowNum) {
		this.currentRow = rowNum;
		try {
			excelUtils = new ExcelUtils("src/test/resources/Excel_data/Login_data.xlsx", "Sheet1");
			String username = excelUtils.getCellData(rowNum, 0);
			String password = excelUtils.getCellData(rowNum, 1);
			loginPage.enterUsername(username);
			loginPage.enterPassword(password);
		} catch (Exception e) {
			throw new RuntimeException("Failed to read Excel data: " + e.getMessage());
		}
	}

	@And("clicks the login button")
	public void click_login_button() {
		loginPage.clickLogin();
	}

	@Then("error message should be shown")
	public void verify_error_message() {
		String expected = excelUtils.getCellData(currentRow, 2);
		String actual = loginPage.getErrorMessage().isEmpty() ? "No error message" : "Login Failed";

		writeLoginResultToExcel(expected, actual);
	}

	@Then("the user should be redirected to the OrangeHRM dashboard")
	public void verify_dashboard_redirection() {
		String expected = excelUtils.getCellData(currentRow, 2);
		String actual;

		try {
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
			wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h6[text()='Dashboard']")));
			actual = "Login Successful";
		} catch (Exception e) {
			actual = "Login Failed";
		}

		writeLoginResultToExcel(expected, actual);
	}

	private void writeLoginResultToExcel(String expected, String actual) {
		try {
			excelUtils.setCellData(actual, currentRow, 3); // Actual Outcome
			String result = actual.equalsIgnoreCase(expected) ? "Pass" : "Fail";
			excelUtils.setCellData(result, currentRow, 4); // Test Result
			excelUtils.saveChanges();
			excelUtils.closeWorkbook();
		} catch (IOException e) {
			System.err.println("Failed to write result to Excel: " + e.getMessage());
		}

		if (!actual.equalsIgnoreCase(expected)) {
			throw new AssertionError("Expected: " + expected + ", but got: " + actual);
		}
	}

	// -------------------- ADMIN SEARCH SCENARIO --------------------

	@Given("the user is logged into OrangeHRM and on the dashboard")
	public void login_as_admin() {
		driver.get("https://opensource-demo.orangehrmlive.com/");
		loginPage.enterUsername("Admin");
		loginPage.enterPassword("admin123");
		loginPage.clickLogin();
	}

	@When("the user navigates to the Admin module")
	public void navigate_to_admin_module() {
		adminPage.navigateToAdminModule();
	}

	@When("enters Admin search details from Excel row {int} in {string}")
	public void enter_admin_search_details(int rowNum, String sheetName) {
		this.currentRow = rowNum;
		try {
			excelUtils = new ExcelUtils("src/test/resources/Excel_data/Admin_data.xlsx", "Sheet1");
			String username = excelUtils.getCellData(rowNum, 0);
			String role = excelUtils.getCellData(rowNum, 1);
			String status = excelUtils.getCellData(rowNum, 3);
			String employeeName = driver.findElement(By.xpath("//*[contains(@class, 'oxd-userdropdown-name')]")).getText();

			excelUtils.setCellData(employeeName, currentRow, 2);

			adminPage.enterUsername(username);
			adminPage.selectUserRole(role);
			adminPage.enterEmployeeName(employeeName);
			adminPage.selectStatus(status);
		} catch (Exception e) {
			throw new RuntimeException("Failed to read Excel data: " + e.getMessage());
		}
	}

	@When("clicks the Search button")
	public void click_search_button() {
		adminPage.clickSearch();
	}

	@Then("matching user records should be displayed based on the criteria")
	public void verify_admin_search_result() {
		try {
			Thread.sleep(3000);
			boolean isVisible = adminPage.isResultDisplayed();
			String outcome = isVisible ? "Pass" : "Fail";
			excelUtils.setCellData(outcome, currentRow, 4);
			excelUtils.saveChanges();
		} catch (Exception e) {
			try {
				excelUtils.setCellData("Fail", currentRow, 4);
				excelUtils.saveChanges();
			} catch (IOException ioException) {
				throw new RuntimeException("Failed to write result to Excel: " + ioException.getMessage());
			}
			System.out.println("Error verifying result visibility: " + e.getMessage());
		}
	}

	@When("the user navigates to the PIM module")
	public void the_user_navigates_to_the_pim_module() {
		PIMPage.navigateToPIMModule();
	}

	@When("enters employee search details from Excel row {int} in {string}")
	public void enters_employee_search_details_from_excel_row_in(Integer rowNum, String sheetName) {
		this.currentRow = rowNum;
		try {
			excelUtils = new ExcelUtils("src/test/resources/Excel_data/PIM_data.xlsx", "Sheet1");
			String empName = driver.findElement(By.xpath("//*[contains(@class, 'oxd-userdropdown-name')]")).getText();
			excelUtils.setCellData(empName, currentRow, 1); // Write dynamic name to column 0

			String empId = excelUtils.getCellData(rowNum, 2);
			String status = excelUtils.getCellData(rowNum, 3);
			String jobTitle = excelUtils.getCellData(rowNum, 4);

			PIMPage.enterEmployeeName(empName);
			PIMPage.enterEmployeeId(empId);
			PIMPage.selectEmploymentStatus(status);
			PIMPage.selectJobTitle(jobTitle);

		} catch (Exception e) {
			throw new RuntimeException("Failed to read Excel data: " + e.getMessage());
		}
	}

	@Then("matching employee records should be displayed based on the criteria")
	public void matching_employee_records_should_be_displayed_based_on_the_criteria() {
		try {
			Thread.sleep(3000); // Wait for results to load

			WebElement resultElement = driver.findElement(By.xpath("/html/body/div/div[1]/div[2]/div[2]/div/div[2]/div[2]/div/span"));
			String resultText = resultElement.getText().trim();

			// Write the visible result text to Excel
			excelUtils.setCellData(resultText, currentRow, 5); // Assuming column 5 is "Result"
			excelUtils.saveChanges();
		} catch (Exception e) {
			try {
				excelUtils.setCellData("Error fetching result", currentRow, 5);
				excelUtils.saveChanges();
			} catch (IOException ioException) {
				throw new RuntimeException("Failed to write result to Excel: " + ioException.getMessage());
			}
			System.out.println("Error capturing result text: " + e.getMessage());
		}
	}
	
	
	// -------------------- Leave SCENARIO --------------------
	@When("the user navigates to the Leave tab")
	public void navigates_to_the_leave_tab() {
		LeavePage.navigateToLeaveModule();
	}

	@When("selects date range, leave status, leave type, employee name, and sub unit")
	public void selects_date_range_leave_status_leave_type_employee_name_and_sub_unit() {
		LeavePage.From_date();

	}

	@Then("matching leave records should be displayed if available")
	public void matching_leave_records_should_be_displayed_if_available() {

	}
}