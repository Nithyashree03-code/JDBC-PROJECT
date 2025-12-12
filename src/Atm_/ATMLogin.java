package Atm_;

import java.sql.*;
import java.util.Scanner;

public class ATMLogin {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
//USERS LOGIN PAGE- Prompts the user to enter their username and password.
        		//- These credentials are used to authenticate against the database.

        System.out.print("Enter username: ");
        String inputUser = sc.nextLine();

        System.out.print("Enter password: ");
        String inputPass = sc.nextLine();
        
//MYSQL CONNECTION SET THE ROOT- Defines connection parameters to MySQL.
        			// - Loads the JDBC driver and connects using DriverManager.getConnection().

        String url = "jdbc:mysql://localhost:3306/atm_db";
        String dbUser = "root";
        String dbPass = "";

        try {
//            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, dbUser,dbPass);
//QUERY STATMENT FOR USER IDENTIFICATION
//            - Uses a PreparedStatement to prevent SQL injection.
//            - Executes the query to check if the user exists.
//            - If a match is found, rs.next() returns true.
        	//- The SQL query is built by concatenating the user input directly into the string.
        	//- This allows the query to run without placeholders (?), but it’s not safe for real-world use.

            String query = "SELECT * FROM users WHERE username = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(query);//, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);
            stmt.setString(1, inputUser);
            stmt.setString(2, inputPass);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println(" Login successful. Welcome, " + inputUser + " !");

                
                boolean running = true;
                while (running) { // Display menu and handle user choices
                	//- Displays a menu with 6 options.
                	//- Keeps running until the user chooses to exit.
            

                    System.out.println("\n===== ATM MENU =====");
                    System.out.println("1. Set PIN");
                    System.out.println("2. Change PIN");
                    System.out.println("3. Deposit");
                    System.out.println("4. Withdraw");
                    System.out.println("5. Check Balance");
                    System.out.println("6. Exit");
                    System.out.print("Choose an option: ");
                    
                    int choice = sc.nextInt();

                    switch (choice) {
//                    - This retrieves the value of the pin column from the current row in the ResultSet.
//                    - For example, if the user’s PIN in the database is 1234, this will return 1234.
//                    - If the PIN is not set yet, it might be stored as 0.

                        case 1:
                            if (rs.getInt("pin") == 0) {
                                System.out.print("Set your 4-digit PIN: ");
                                int newPin = sc.nextInt();
                                rs.updateInt("pin", newPin);
                                rs.updateRow();
                                System.out.println(" PIN set successfully.");
                            } else {
                                System.out.println(" PIN already set. Use option 2 to change.");
                            }
                            break;

                        case 2:
                            System.out.print("Enter current PIN: ");
                            
                            int currentPin = sc.nextInt();
                            
                            if (currentPin == rs.getInt("pin")) {
                                System.out.print("Enter new PIN: ");
                                int newPin = sc.nextInt();
                                rs.updateInt("pin", newPin);
                                rs.updateRow();
                                System.out.println(" PIN changed successfully.");
                            } else {
                                System.out.println(" Incorrect PIN.");
                            }
                            break;

                        case 3:
                            if (!verifyPin(sc, rs)) break;
                            System.out.print("Enter deposit amount: ₹");
                            double deposit = sc.nextDouble();
                            double newBalance = rs.getDouble("balance") + deposit;
                            rs.updateDouble("balance", newBalance);
                            rs.updateRow();
                            System.out.println(" ₹" + deposit + " deposited.");
                            break;

                        case 4:
                            if (!verifyPin(sc, rs)) break;
                            System.out.print("Enter withdrawal amount: ₹");
                            double withdraw = sc.nextDouble();
                            double currentBalance = rs.getDouble("balance");
                            if (withdraw <= currentBalance) {
                                rs.updateDouble("balance", currentBalance - withdraw);
                                rs.updateRow();
                                System.out.println("\u20B9" + withdraw + " withdrawn.");
                            } else {
                                System.out.println(" Insufficient balance.");
                            }
                            break;

                        case 5:
                            if (!verifyPin(sc, rs)) break;
                            System.out.println(" Current Balance: ₹" + rs.getDouble("balance"));
                            break;

                        case 6:
                            System.out.println(" Thank you for using ATM. Goodbye!");
                            running = false;
                            break;

                        default:
                            System.out.println(" Invalid option. Try again.");
                    }
                }
            } else {
                System.out.println(" Invalid credentials. Access denied.");
            }

            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            System.out.println("⚠️ Database error: " + e.getMessage());
        }

        sc.close();
    }

    private static boolean verifyPin(Scanner sc, ResultSet rs) throws SQLException {
        if (rs.getInt("pin") == 0) {
            System.out.println(" PIN not set. Use option 1.");
            return false;
        }
        System.out.print("Enter PIN: ");
        int enteredPin = sc.nextInt();
        if (enteredPin != rs.getInt("pin")) {
            System.out.println(" Incorrect PIN.");
            return false;
        }
        return true;
    }
}