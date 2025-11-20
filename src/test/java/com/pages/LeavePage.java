package com.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class LeavePage {

	private WebDriver driver;

	private By from_date = By.cssSelector("input.oxd-input.oxd-input--active");


	public LeavePage(WebDriver driver) {
		this.driver = driver;
	}

	// Locators
	private By leave = By.xpath("//span[text()='Leave']");

	public void navigateToLeaveModule() {
		driver.findElement(leave).click();
	}
	public void From_date() {
		WebElement dateInput = driver.findElement(from_date);
		dateInput.clear();
		dateInput.sendKeys("2025-01-05");
	}

}
