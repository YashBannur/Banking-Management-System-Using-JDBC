import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Scanner;
import java.sql.ResultSet;

class BMS {
    public static Connection c = null;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String url = "jdbc:mysql://localhost:3306/bankingmanagementsystem";
        String user = "root";
        String password = "Yash@2003";

        try {
            c = DriverManager.getConnection(url, user, password);
            System.out.print("Connection established Successfully");
        } catch (Exception e) {
            e.printStackTrace();
        }

        while (true) {
            System.out.println("\n===== BANKING MANAGEMENT SYSTEM =====");
            System.out.println("1. Create Account");
            System.out.println("2. Login");
            System.out.println("3. View Balance");
            System.out.println("4. Deposit");
            System.out.println("5. Withdraw");
            System.out.println("6. Transfer Money");
            System.out.println("7. Account Details");
            System.out.println("8. Delete Account");
            System.out.println("9. Update Account Info");
            System.out.println("10. Transaction History");
            System.out.println("11. Exit");

            System.out.println("Please enter your choice: ");

            int choice = sc.nextInt();
            sc.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    createAccount(sc);
                    break;

                case 2:
                    login(sc);
                    break;

                case 3:
                    viewBalance(sc);
                    break;

                case 4:
                    deposit(sc);
                    break;

                case 5:
                    withdraw(sc);
                    break;

                case 6:
                    transfer(sc);
                    break;

                case 7:
                    accountDetails(sc);
                    break;

                case 8:
                    deleteAccount(sc);
                    break;

                case 9:
                    updateAccountInfo(sc);
                    break;

                case 10:
                    viewTransactionHistory(sc);
                    break;

                case 11:
                    System.out.print("Exiting...");
                    sc.close();
                    return;
            }
        }

    }

    public static void createAccount(Scanner sc) {

        // Code to create a new account
        System.out.print("Please enter your name: ");
        String name = sc.nextLine();
        System.out.print("Please enter your email: ");
        String email = sc.nextLine();
        System.out.print("Please enter your password: ");
        String password = sc.nextLine();
        System.out.print("Please enter your initial deposit amount: ");
        double initialDeposit = sc.nextDouble();

        try {
            String sql = "insert into users(name,email,password,balance) values(?,?,?,?)";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setDouble(4, initialDeposit);
            ps.executeUpdate();
            ps.close();
            System.out.print("Account created successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public static void login(Scanner sc) {
        // Code to handle user login
        System.out.print("Please enter your email: ");
        String email = sc.nextLine();
        System.out.print("Please enter your password: ");
        String password = sc.nextLine();

        try {
            String sql = "select * from users where email=? and password=?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("Login successful welcome " + rs.getString("name"));
            } else {
                System.out.println("Invalid email or Password please try again");
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public static void viewBalance(Scanner sc) {
        // Code to display account balance
        System.out.print("Please enter your email: ");
        String email = sc.nextLine();
        System.out.print("Please enter your password: ");
        String password = sc.nextLine();

        try {
            String sql = "select balance from users where email=? and password=?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.print("Your Account Balance is: " + rs.getString("balance"));
            } else {
                System.out.print("No account found with that email/password.");
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public static void deposit(Scanner sc) {
        // Code to handle deposits
        System.out.print("Please enter your email: ");
        String email = sc.nextLine();
        System.out.print("Please enter your password: ");
        String password = sc.nextLine();
        System.out.print("Please Enter the amount you want to deposit: ");
        double amount = sc.nextDouble();
        sc.nextLine();

        try {
            String sql = "update users set balance = balance + ? where email=? and password=?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setDouble(1, amount);
            ps.setString(2, email);
            ps.setString(3, password);
            int rows = ps.executeUpdate();
            ps.close();

            if (rows == 0) {
                System.out.print("Deposit failed: invalid email or password.");
                return;
            }

            PreparedStatement balancePs = c.prepareStatement("select balance from users where email=? and password=?");
            balancePs.setString(1, email);
            balancePs.setString(2, password);
            ResultSet rs = balancePs.executeQuery();
            if (rs.next()) {
                System.out.print("Amount deposited successfully!");
                System.out.print("Your new balance is: " + rs.getString("balance"));
            }
            rs.close();
            balancePs.close();

            PreparedStatement accPs = c.prepareStatement("select account_no from users where email=? and password=?");
            accPs.setString(1, email);
            accPs.setString(2, password);
            ResultSet accRs = accPs.executeQuery();
            int accNo = 0;
            if (accRs.next()) {
                accNo = accRs.getInt("account_no");
            }
            accRs.close();
            accPs.close();

            if (accNo != 0) {
                String tsql = "INSERT INTO transactions(account_no,type,amount) VALUES(?,?,?)";
                PreparedStatement tps = c.prepareStatement(tsql);
                tps.setInt(1, accNo);
                tps.setString(2, "Deposit");
                tps.setDouble(3, amount);
                tps.executeUpdate();
                tps.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void withdraw(Scanner sc) {
        // Code to handle withdrawals
        System.out.print("Please enter your email: ");
        String email = sc.nextLine();
        System.out.print("Please enter your password: ");
        String password = sc.nextLine();
        System.out.print("Please Enter the Amount you want to withdraw: ");
        double amount = sc.nextDouble();
        sc.nextLine();

        try {
            String sql = "update users set balance = balance - ? where email = ? and password = ?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setDouble(1, amount);
            ps.setString(2, email);
            ps.setString(3, password);
            int rows = ps.executeUpdate();
            ps.close();

            if (rows == 0) {
                System.out.print("Withdrawal failed: invalid email or password.");
                return;
            }

            PreparedStatement balancePs = c.prepareStatement("select balance from users where email=? and password=?");
            balancePs.setString(1, email);
            balancePs.setString(2, password);
            ResultSet rs = balancePs.executeQuery();
            if (rs.next()) {
                System.out.print("Amount withdrawn successfully!");
                System.out.print("Your new balance is: " + rs.getString("balance"));
            }
            rs.close();
            balancePs.close();

            PreparedStatement accPs = c.prepareStatement("select account_no from users where email=? and password=?");
            accPs.setString(1, email);
            accPs.setString(2, password);
            ResultSet accRs = accPs.executeQuery();
            int accNo = 0;
            if (accRs.next()) {
                accNo = accRs.getInt("account_no");
            }
            accRs.close();
            accPs.close();

            if (accNo != 0) {
                String tsql = "INSERT INTO transactions(account_no,type,amount) VALUES(?,?,?)";
                PreparedStatement tps = c.prepareStatement(tsql);
                tps.setInt(1, accNo);
                tps.setString(2, "Withdraw");
                tps.setDouble(3, amount);
                tps.executeUpdate();
                tps.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void transfer(Scanner sc) {
        // Code to handle fund transfers
        System.out.print("Please enter your email: ");
        String senderEmail = sc.nextLine();
        System.out.print("Please enter your password: ");
        String senderPassword = sc.nextLine();
        System.out.print("Please enter the recipient's email: ");
        String recipientEmail = sc.nextLine();
        System.out.print("Please enter the amount to transfer: ");
        double amount = sc.nextDouble();
        sc.nextLine();

        try {
            String balanceSql = "select balance from users where email=? and password=?";
            PreparedStatement balancePs = c.prepareStatement(balanceSql);
            balancePs.setString(1, senderEmail);
            balancePs.setString(2, senderPassword);
            ResultSet balanceRs = balancePs.executeQuery();
            if (!balanceRs.next()) {
                System.out.print("Transfer failed: invalid sender email or password.");
                balanceRs.close();
                balancePs.close();
                return;
            }

            double senderBalance = balanceRs.getDouble("balance");
            balanceRs.close();
            balancePs.close();

            if (senderBalance < amount) {
                System.out.print("Transfer failed: insufficient funds.");
                return;
            }

            String recipientSql = "select account_no from users where email=?";
            PreparedStatement recipientPs = c.prepareStatement(recipientSql);
            recipientPs.setString(1, recipientEmail);
            ResultSet recipientRs = recipientPs.executeQuery();
            int recipientAccNo = 0;
            if (recipientRs.next()) {
                recipientAccNo = recipientRs.getInt("account_no");
            }
            recipientRs.close();
            recipientPs.close();

            if (recipientAccNo == 0) {
                System.out.print("Transfer failed: recipient account not found.");
                return;
            }

            String senderSql = "update users set balance = balance - ? where email=? and password=?";
            PreparedStatement senderPs = c.prepareStatement(senderSql);
            senderPs.setDouble(1, amount);
            senderPs.setString(2, senderEmail);
            senderPs.setString(3, senderPassword);
            int senderRows = senderPs.executeUpdate();
            senderPs.close();

            if (senderRows == 0) {
                System.out.print("Transfer failed: invalid sender email or password.");
                return;
            }

            String creditSql = "update users set balance = balance + ? where email=?";
            PreparedStatement creditPs = c.prepareStatement(creditSql);
            creditPs.setDouble(1, amount);
            creditPs.setString(2, recipientEmail);
            int recipientRows = creditPs.executeUpdate();
            creditPs.close();

            if (recipientRows == 0) {
                System.out.print("Transfer failed: recipient account not found.");
                return;
            }

            String senderAccSql = "select account_no from users where email=? and password=?";
            PreparedStatement senderAccPs = c.prepareStatement(senderAccSql);
            senderAccPs.setString(1, senderEmail);
            senderAccPs.setString(2, senderPassword);
            ResultSet senderAccRs = senderAccPs.executeQuery();
            int senderAccNo = 0;
            if (senderAccRs.next()) {
                senderAccNo = senderAccRs.getInt("account_no");
            }
            senderAccRs.close();
            senderAccPs.close();

            if (senderAccNo != 0) {
                String tsql = "INSERT INTO transactions(account_no,type,amount) VALUES(?,?,?)";
                PreparedStatement tps = c.prepareStatement(tsql);
                tps.setInt(1, senderAccNo);
                tps.setString(2, "Transfer");
                tps.setDouble(3, amount);
                tps.executeUpdate();
                tps.close();
            }

            System.out.print("Amount transferred successfully!");
            String newBalanceSql = "select balance from users where email=? and password=?";
            PreparedStatement newBalancePs = c.prepareStatement(newBalanceSql);
            newBalancePs.setString(1, senderEmail);
            newBalancePs.setString(2, senderPassword);
            ResultSet newBalanceRs = newBalancePs.executeQuery();
            if (newBalanceRs.next()) {
                System.out.print("Your new balance is: " + newBalanceRs.getString("balance"));
            }
            newBalanceRs.close();
            newBalancePs.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void accountDetails(Scanner sc) {
        // Code to display account details

        System.out.print("Please Enter Your email: ");
        String email = sc.nextLine();
        System.out.print("Please Enter Your Password: ");
        String password = sc.nextLine();

        try {
            String sql = "select * from users where email=? and password=?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.print("Account Number: " + rs.getInt("account_no"));
                System.out.print("Name: " + rs.getString("name"));
                System.out.print("Email: " + rs.getString("email"));
                System.out.print("Balance: " + rs.getDouble("balance"));
            } else {
                System.out.print("No account found with that email/password.");
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void deleteAccount(Scanner sc) {
        // Code to handle account deletion

        System.out.print("Please Enter Your email: ");
        String email = sc.nextLine();
        System.out.print("Please Enter Your Password: ");
        String password = sc.nextLine();

        try {
            String sql = "delete from users where email=? and password=?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);
            int rows = ps.executeUpdate();
            ps.close();

            if (rows > 0) {
                System.out.print("Account deleted successfully.");
            } else {
                System.out.print("Account deletion failed: invalid email or password.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void updateAccountInfo(Scanner sc) {
        // Code to handle updating account information

        System.out.print("Please Enter Your email: ");
        String email = sc.nextLine();
        System.out.print("Please Enter Your Password: ");
        String password = sc.nextLine();
        System.out.print("Enter new name (leave blank to keep unchanged): ");
        String newName = sc.nextLine();
        System.out.print("Enter new password (leave blank to keep unchanged): ");
        String newPassword = sc.nextLine();

        try {
            String currentSql = "select name, password from users where email=? and password=?";
            PreparedStatement currentPs = c.prepareStatement(currentSql);
            currentPs.setString(1, email);
            currentPs.setString(2, password);
            ResultSet currentRs = currentPs.executeQuery();
            if (!currentRs.next()) {
                System.out.print("Account update failed: invalid email or password.");
                currentRs.close();
                currentPs.close();
                return;
            }

            String existingName = currentRs.getString("name");
            String existingPassword = currentRs.getString("password");
            currentRs.close();
            currentPs.close();

            if (newName.isEmpty()) {
                newName = existingName;
            }
            if (newPassword.isEmpty()) {
                newPassword = existingPassword;
            }

            String sql = "update users set name = ?, password = ? where email = ? and password = ?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, newName);
            ps.setString(2, newPassword);
            ps.setString(3, email);
            ps.setString(4, password);
            int rows = ps.executeUpdate();
            ps.close();

            if (rows > 0) {
                System.out.print("Account information updated successfully.");
            } else {
                System.out.print("Account update failed: invalid email or password.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void viewTransactionHistory(Scanner sc) {
        // Code to display transaction history
        System.out.print("Please Enter Your email: ");
        String email = sc.nextLine();
        System.out.print("Please Enter Your Password: ");
        String password = sc.nextLine();

        try {
            String accSql = "select account_no from users where email=? and password=?";
            PreparedStatement accPs = c.prepareStatement(accSql);
            accPs.setString(1, email);
            accPs.setString(2, password);
            ResultSet accRs = accPs.executeQuery();
            int accNo = 0;
            if (accRs.next()) {
                accNo = accRs.getInt("account_no");
            }
            accRs.close();
            accPs.close();

            if (accNo != 0) {
                String tsql = "select * from transactions where account_no=?";
                PreparedStatement tps = c.prepareStatement(tsql);
                tps.setInt(1, accNo);
                ResultSet tsRs = tps.executeQuery();
                System.out.print("Transaction History:");
                while (tsRs.next()) {
                    System.out.print("ID: " + tsRs.getInt("transaction_id") + ", Type: " + tsRs.getString("type")
                            + ", Amount: " + tsRs.getDouble("amount") + ", Timestamp: "
                            + tsRs.getTimestamp("date"));
                }
                tsRs.close();
                tps.close();
            } else {
                System.out.print("No account found with that email/password.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /*
     * Create Account
     * Deposit Money
     * Withdraw Money
     * Check Balance
     * Transfer Money
     * View Account Details
     * Delete Account
     * Update Account Information
     * View Transaction History
     * Login Authentication
     */
}
