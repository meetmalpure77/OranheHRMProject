package com.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class PIMPage {
    private WebDriver driver;

    // Navigation
    private By PIMMenu = By.xpath("//a[@href='/web/index.php/pim/viewPimModule']");

    // Search form fields
    private By employeeNameField = By.xpath("//label[text()='Employee Name']/following::input[1]");
    private By employeeIdField = By.xpath("//label[text()='Employee Id']/following::input[1]");
    private By employmentStatusDropdown = By.xpath("//label[text()='Employment Status']/following::div[contains(@class, 'oxd-select-text')]");
    private By jobTitleDropdown = By.xpath("//label[text()='Job Title']/following::div[contains(@class, 'oxd-select-text')]");
    private By firstSuggestion = By.xpath("//div[@role='listbox']//div[contains(@class, 'oxd-autocomplete-option')]");
    private By getDropdownOption(String value) {
        return By.xpath("//div[@role='listbox']//span[text()='" + value + "']");
    }

    private By searchButton = By.xpath("//button[@type='submit']");
    private By resultCard = By.xpath("//div[contains(@class, 'oxd-table-card')]");

    public PIMPage(WebDriver driver) {
        this.driver = driver;
    }

    public void navigateToPIMModule() {
        driver.findElement(PIMMenu).click();
    }

    public void enterEmployeeName(String name) throws InterruptedException {
        WebElement field = driver.findElement(employeeNameField);
        field.click();
        field.sendKeys(name);
        Thread.sleep(2000);
        driver.findElement(firstSuggestion).click();
    }

    public void enterEmployeeId(String id) {
        WebElement field = driver.findElement(employeeIdField);
        field.clear();
        field.sendKeys(id);
    }

    public void selectEmploymentStatus(String status) {
        driver.findElement(employmentStatusDropdown).click();
        driver.findElement(getDropdownOption(status)).click();
    }

    public void selectJobTitle(String title) {
        driver.findElement(jobTitleDropdown).click();
//        driver.findElement(dropdownOption.apply(title)).click();
        driver.findElement(getDropdownOption(title)).click();
    }

    public void clickSearch() {
        driver.findElement(searchButton).click();
    }

    public boolean isResultDisplayed() {
        return driver.findElement(resultCard).isDisplayed();
    }
}