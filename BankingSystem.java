import java.sql.*;
import java.util.Scanner;

public class BankingSystem {
    public static void main(String[] args) {
        Connection con = null;
        Statement stmt = null;
        Scanner sc = new Scanner(System.in);

        try {
            // Load JDBC Driver
            Class.forName("oracle.jdbc.driver.OracleDriver");

            // Setting the connection
            String url = "jdbc:oracle:thin:@localhost:1521/XEPDB1";
            String user = "manohar";
            String password = "manohar123";

            con = DriverManager.getConnection(url, user, password);
            stmt = con.createStatement();

            int choice = 0;
            do {
                System.out.println("\n\n***** Banking Management System *****");
                System.out.println("Name: Manohar Sai Regd: 2241019242");
                System.out.println("1. Show Customer Records");
                System.out.println("2. Add Customer");
                System.out.println("3. Delete Customer");
                System.out.println("4. Update Customer");
                System.out.println("5. Show Account Details");
                System.out.println("6. Show Loan Details");
                System.out.println("7. Deposit Money");
                System.out.println("8. Withdraw Money");
                System.out.println("9. Exit");
                System.out.print("Enter your choice (1–9): ");

                try {
                    choice = sc.nextInt();
                    sc.nextLine(); 
                } catch (java.util.InputMismatchException e) {
                    System.out.println("Invalid input. Please enter a number between 1 and 9.");
                    sc.nextLine(); 
                    continue;
                }

                switch (choice) {
                    case 1:
                        showCustomerRecords(stmt);
                        break;
                    case 2:
                        addCustomer(sc, con);
                        break;
                    case 3:
                        deleteCustomer(sc, con);
                        break;
                    case 4:
                        updateCustomer(sc, con);
                        break;
                    case 5:
                        showAccountDetails(sc, con);
                        break;
                    case 6:
                        showLoanDetails(sc, con);
                        break;
                    case 7:
                        depositMoney(sc, con);
                        break;
                    case 8:
                        withdrawMoney(sc, con);
                        break;
                    case 9:
                        System.out.println("Exiting the program...");
                        break;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            } while (choice != 9);

        } catch (ClassNotFoundException e) {
            System.out.println("JDBC Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
        } finally {
            try {
                if (stmt != null) stmt.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                System.out.println("Error closing resources: " + e.getMessage());
            }
            sc.close();
        }
    }

    // Option 1: Show Customer Records
    public static void showCustomerRecords(Statement stmt) {
        try {
            ResultSet rs = stmt.executeQuery("SELECT * FROM Customer");
            System.out.println("\nCustomer Details:");
            System.out.printf("%-10s %-20s %-15s %-15s\n", "Cust_No", "Name", "Phone", "City");
            System.out.println("--------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-10s %-20s %-15s %-15s\n",
                        rs.getString("cust_no"),
                        rs.getString("name"),
                        rs.getString("phoneno"),
                        rs.getString("city"));
            }
            rs.close();
        } catch (SQLException e) {
            System.out.println("Error displaying customers: " + e.getMessage());
        }
    }

    // Option 2: Add Customer
    public static void addCustomer(Scanner sc, Connection con) {
        try {
            System.out.print("Enter Customer No: ");
            String custNo = sc.nextLine();
            System.out.print("Enter Name: ");
            String name = sc.nextLine();
            System.out.print("Enter Phone No: ");
            String phoneNo = sc.nextLine();
            System.out.print("Enter City: ");
            String city = sc.nextLine();

            String query = "INSERT INTO Customer (cust_no, name, phoneno, city) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setString(1, custNo);
            pstmt.setString(2, name);
            pstmt.setString(3, phoneNo);
            pstmt.setString(4, city);
            int rows = pstmt.executeUpdate();
            System.out.println(rows + " customer(s) added successfully.");
            pstmt.close();
        } catch (SQLException e) {
            System.out.println("Error adding customer: " + e.getMessage());
        }
    }

    // Option 3: Delete Customer
    public static void deleteCustomer(Scanner sc, Connection con) {
        try {
            System.out.print("Enter Customer No to delete: ");
            String custNo = sc.nextLine();

            String query = "DELETE FROM Customer WHERE cust_no = ?";
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setString(1, custNo);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Customer " + custNo + " deleted successfully.");
            } else {
                System.out.println("Customer " + custNo + " not found.");
            }
            pstmt.close();
        } catch (SQLException e) {
            System.out.println("Error deleting customer: " + e.getMessage());
        }
    }

    // Option 4: Update Customer
    public static void updateCustomer(Scanner sc, Connection con) {
        try {
            System.out.print("Enter Customer No to update: ");
            String custNo = sc.nextLine();

            String checkQuery = "SELECT * FROM Customer WHERE cust_no = ?";
            PreparedStatement checkPstmt = con.prepareStatement(checkQuery);
            checkPstmt.setString(1, custNo);
            ResultSet rs = checkPstmt.executeQuery();
            if (!rs.next()) {
                System.out.println("Customer " + custNo + " not found.");
                rs.close();
                checkPstmt.close();
                return;
            }
            rs.close();
            checkPstmt.close();

            System.out.println("1. Update Name");
            System.out.println("2. Update Phone No");
            System.out.println("3. Update City");
            System.out.print("Enter choice (1-3): ");
            int updateChoice;
            try {
                updateChoice = sc.nextInt();
                sc.nextLine(); 
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid choice.");
                sc.nextLine();
                return;
            }

            String query = "";
            String field = "";
            String value = "";
            switch (updateChoice) {
                case 1:
                    System.out.print("Enter new Name: ");
                    value = sc.nextLine();
                    query = "UPDATE Customer SET name = ? WHERE cust_no = ?";
                    field = "Name";
                    break;
                case 2:
                    System.out.print("Enter new Phone No: ");
                    value = sc.nextLine();
                    query = "UPDATE Customer SET phoneno = ? WHERE cust_no = ?";
                    field = "Phone No";
                    break;
                case 3:
                    System.out.print("Enter new City: ");
                    value = sc.nextLine();
                    query = "UPDATE Customer SET city = ? WHERE cust_no = ?";
                    field = "City";
                    break;
                default:
                    System.out.println("Invalid choice.");
                    return;
            }

            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setString(1, value);
            pstmt.setString(2, custNo);
            int rows = pstmt.executeUpdate();
            System.out.println(field + " updated successfully for customer " + custNo + ".");
            pstmt.close();
        } catch (SQLException e) {
            System.out.println("Error updating customer: " + e.getMessage());
        }
    }

    // Option 5: Show Account Details
    public static void showAccountDetails(Scanner sc, Connection con) {
    try {
        System.out.print("Enter Customer No: ");
        String custNo = sc.nextLine();

    String query = "SELECT c.cust_no, c.name, a.account_no, a.type, a.balance, " +
                   "b.branch_code, b.branch_name, b.branch_city " +
                   "FROM Customer c " +
                   "JOIN Account a ON c.cust_no = a.cust_no " +
                   "JOIN Branch b ON a.branch_code = b.branch_code " +
                   "WHERE c.cust_no = ?";
    PreparedStatement pstmt = con.prepareStatement(query);
    pstmt.setString(1, custNo);
    ResultSet rs = pstmt.executeQuery();

    boolean found = false;
    System.out.printf("%-10s %-20s %-12s %-10s %-10s %-12s %-20s %-15s\n",
            "Cust No", "Name", "Account No", "Type", "Balance", "Branch Code", "Branch Name", "Branch City");
    System.out.println("--------------------------------------------------------------------------------------------");

    while (rs.next()) {
        found = true;
        System.out.printf("%-10s %-20s %-12s %-10s %-10.2f %-12s %-20s %-15s\n",
                rs.getString("cust_no"),
                rs.getString("name"),
                rs.getString("account_no"),
                rs.getString("type"),
                rs.getDouble("balance"),
                rs.getString("branch_code"),
                rs.getString("branch_name"),
                rs.getString("branch_city"));
    }

    if (!found) {
        System.out.println("No account found for customer " + custNo + ".");
    }

    rs.close();
    pstmt.close();
} catch (SQLException e) {
    System.out.println("Error displaying account details: " + e.getMessage());
}
}

    // Option 6: Show Loan Details
    public static void showLoanDetails(Scanner sc, Connection con) {
        try {
            System.out.print("Enter Customer No: ");
            String custNo = sc.nextLine();

                String query = "SELECT c.cust_no, c.name, l.loan_no, l.loan_amount, " +
                   "b.branch_code, b.branch_name, b.branch_city " +
                   "FROM Customer c " +
                   "JOIN Loan l ON c.cust_no = l.cust_no " +
                   "JOIN Branch b ON l.branch_code = b.branch_code " +
                   "WHERE c.cust_no = ?";
    PreparedStatement pstmt = con.prepareStatement(query);
    pstmt.setString(1, custNo);
    ResultSet rs = pstmt.executeQuery();

    boolean found = false;
    System.out.printf("%-10s %-20s %-10s %-12s %-12s %-20s %-15s\n",
            "Cust No", "Name", "Loan No", "Loan Amount", "Branch Code", "Branch Name", "Branch City");
    System.out.println("--------------------------------------------------------------------------------------------");

    while (rs.next()) {
        found = true;
        System.out.printf("%-10s %-20s %-10s %-12.2f %-12s %-20s %-15s\n",
                rs.getString("cust_no"),
                rs.getString("name"),
                rs.getString("loan_no"),
                rs.getDouble("loan_amount"),
                rs.getString("branch_code"),
                rs.getString("branch_name"),
                rs.getString("branch_city"));
    }

    if (!found) {
        System.out.println("Congratulations! Customer " + custNo + " has no loans.");
    }

    rs.close();
    pstmt.close();
} catch (SQLException e) {
    System.out.println("Error displaying loan details: " + e.getMessage());
}

}

    // Option 7: Deposit Money
    public static void depositMoney(Scanner sc, Connection con) {
        try {
            System.out.print("Enter Account No: ");
            String accountNo = sc.nextLine();
            System.out.print("Enter Amount to Deposit: ");
            double amount;
            try {
                amount = sc.nextDouble();
                sc.nextLine(); 
                if (amount <= 0) {
                    System.out.println("Deposit amount must be positive.");
                    return;
                }
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid amount.");
                sc.nextLine();
                return;
            }

            String query = "UPDATE Account SET balance = balance + ? WHERE account_no = ?";
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setDouble(1, amount);
            pstmt.setString(2, accountNo);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Deposited " + amount + " to account " + accountNo + " successfully.");
            } else {
                System.out.println("Account " + accountNo + " not found.");
            }
            pstmt.close();
        } catch (SQLException e) {
            System.out.println("Error depositing money: " + e.getMessage());
        }
    }

    // Option 8: Withdraw Money
    public static void withdrawMoney(Scanner sc, Connection con) {
        try {
            System.out.print("Enter Account No: ");
            String accountNo = sc.nextLine();
            System.out.print("Enter Amount to Withdraw: ");
            double amount;
            try {
                amount = sc.nextDouble();
                sc.nextLine(); 
                if (amount <= 0) {
                    System.out.println("Withdrawal amount must be positive.");
                    return;
                }
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid amount.");
                sc.nextLine();
                return;
            }

            String checkQuery = "SELECT balance FROM Account WHERE account_no = ?";
            PreparedStatement checkPstmt = con.prepareStatement(checkQuery);
            checkPstmt.setString(1, accountNo);
            ResultSet rs = checkPstmt.executeQuery();
            if (!rs.next()) {
                System.out.println("Account " + accountNo + " not found.");
                rs.close();
                checkPstmt.close();
                return;
            }
            double balance = rs.getDouble("balance");
            rs.close();
            checkPstmt.close();

            if (balance < amount) {
                System.out.println("Insufficient balance. Current balance: " + balance);
                return;
            }

            String query = "UPDATE Account SET balance = balance - ? WHERE account_no = ?";
            PreparedStatement pstmt = con.prepareStatement(query);
            pstmt.setDouble(1, amount);
            pstmt.setString(2, accountNo);
            int rows = pstmt.executeUpdate();
            System.out.println("Withdrew " + amount + " from account " + accountNo + " successfully.");
            pstmt.close();
        } catch (SQLException e) {
            System.out.println("Error withdrawing money: " + e.getMessage());
        }
    }
}