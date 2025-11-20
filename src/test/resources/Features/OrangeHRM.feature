@OrangeHRM
Feature: OrangeHRM Functional Scenarios

  @OpenBrowser
  Scenario: Launch Chrome and open OrangeHRM
    Given the user launches the Chrome browser
    And navigates to the OrangeHRM login page

  # 1. Login Attempts Using Excel Data
  @LoginDataDriven
  Scenario Outline: Login with credentials from Excel
    When the user enters credentials from Excel row <rowNum>
    And clicks the login button
    Then <outcome>

    Examples:
      | rowNum | outcome                                                  |
      | 1      | error message should be shown                            |
      | 2      | the user should be redirected to the OrangeHRM dashboard |

  # 2. Admin Module Search Using Excel Data
  @AdminSearch
  Scenario Outline: Search users in Admin module
    Given the user is logged into OrangeHRM and on the dashboard
    When the user navigates to the Admin module
    And enters Admin search details from Excel row <rowNum> in "Admin_data"
    And clicks the Search button
    Then matching user records should be displayed based on the criteria

    Examples:
      | rowNum |
      | 1      |
      | 2      |

  # 3. PIM Module Search Using Excel Data
  @PIMSearch
  Scenario Outline: Search employees in PIM module
    Given the user is logged into OrangeHRM and on the dashboard
    When the user navigates to the PIM module
    And enters employee search details from Excel row <rowNum> in "PIM_data"
    And clicks the Search button
    Then matching employee records should be displayed based on the criteria

    Examples:
      | rowNum |
      | 1      |

  # 4. Leave Records Search with Filters
  @LeaveSearch
  Scenario: Filter and search leave records
    Given the user is logged into OrangeHRM and on the dashboard
    When the user navigates to the Leave List tab
    And fills in the following leave filters from Excel row <rowNum> in "LeaveList_data":
    | From Date     |
    | To Date       |
    | Leave Status  |
    | Leave Type    |
    | Employee Name |
    | Sub Unit      |
    | Include Past Employees |
    And clicks the Search button
