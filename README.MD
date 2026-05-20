# Banking Management System (BMS.java)

This repository contains `BMS.java`, a simple command-line banking management application built in Java. It connects to a MySQL database and provides a console menu for account management, deposits, withdrawals, transfers, and transaction history.

## Overview

`BMS.java` is a single-class Java program that uses JDBC to interact with a MySQL database. The program maintains one shared `Connection` object and one shared `Scanner` for reading user input.

The user interface is a looped text menu that accepts option numbers and delegates behavior to dedicated static methods.

## Key Features

- Create a new bank account
- Login authentication using email and password
- View account balance
- Deposit money into an account
- Withdraw money from an account
- Transfer funds between accounts
- View account details
- Delete an account
- Update account name or password
- View transaction history

## How It Works

### Database Connection

At startup, `BMS.java` establishes a JDBC connection to a MySQL server using configured credentials:

- JDBC URL: `jdbc:mysql://localhost:3306/bankingmanagementsystem`
- User: `root`
- Password: `Yash@2003`

If the connection succeeds, the program prints a success message and shows the menu.

### Main Loop

The `main()` method presents a repeating menu of operations. The user's numeric choice is read from `System.in` and routed via a `switch` statement to one of the methods:

- `createAccount(Scanner sc)`
- `login(Scanner sc)`
- `viewBalance(Scanner sc)`
- `deposit(Scanner sc)`
- `withdraw(Scanner sc)`
- `transfer(Scanner sc)`
- `accountDetails(Scanner sc)`
- `deleteAccount(Scanner sc)`
- `updateAccountInfo(Scanner sc)`
- `viewTransactionHistory(Scanner sc)`

The menu continues until the user selects the Exit option.

## Method Behavior

### `createAccount(Scanner sc)`

- Prompts for name, email, password, and initial deposit.
- Inserts a new record into the `users` table.
- Prints a success message if the insert succeeds.

### `login(Scanner sc)`

- Prompts for email and password.
- Queries the `users` table for a matching row.
- Prints a welcome message on success, or an error message if authentication fails.

### `viewBalance(Scanner sc)`

- Prompts for email and password.
- Queries the `balance` value for the authenticated user.
- Prints the current balance or a not-found message.

### `deposit(Scanner sc)`

- Prompts for email, password, and deposit amount.
- Updates the user balance by adding the deposit.
- Writes a corresponding `transactions` record.
- Prints the new balance.

### `withdraw(Scanner sc)`

- Prompts for email, password, and withdrawal amount.
- Updates the user balance by subtracting the withdrawal.
- Writes a corresponding `transactions` record.
- Prints the new balance.

### `transfer(Scanner sc)`

- Prompts for sender email/password, recipient email, and transfer amount.
- Validates the sender's balance and recipient existence.
- Deducts the amount from the sender and credits the recipient.
- Inserts a sender-side `transactions` record.
- Prints the sender's updated balance.

### `accountDetails(Scanner sc)`

- Prompts for email and password.
- Returns account fields from the `users` table.
- Prints account number, name, email, and balance.

### `deleteAccount(Scanner sc)`

- Prompts for email and password.
- Deletes the authenticated user from the `users` table.
- Prints a success or failure message.

### `updateAccountInfo(Scanner sc)`

- Prompts for email, password, new name, and new password.
- Loads existing user values first.
- Keeps unchanged fields when the user enters a blank value.
- Updates the `users` table for the authenticated user.

### `viewTransactionHistory(Scanner sc)`

- Prompts for email and password.
- Finds the user's `account_no`.
- Queries the `transactions` table for that account.
- Prints each transaction's ID, type, amount, and timestamp.

## Database Schema Assumptions

The code expects a MySQL schema with at least these tables:

### `users`

- `account_no` (primary key, presumably auto-increment)
- `name`
- `email`
- `password`
- `balance`

### `transactions`

- `transaction_id` or `id` (primary key)
- `account_no` (foreign key to `users`)
- `type`
- `amount`
- `date` or `timestamp`

The program uses prepared statements for SQL input, which is good for parameter binding and SQL safety.

## Notes and Recommendations

- The application is a command-line utility and expects the MySQL database to be available locally.
- Passwords are stored and compared in plain text. For production use, password hashing is strongly recommended.
- The code currently uses `System.out.print` for all output, so newline handling should be managed explicitly if line breaks are desired.
- Transactions are not wrapped in a JDBC transaction boundary, so a transfer spanning two updates is not atomic.
- Error handling is basic and prints stack traces for exceptions.

## Compile and Run

Build and run from the project directory with the MySQL JDBC driver on the classpath:

```powershell
javac BMS.java
java -classpath ".;mysql-connector-j-9.7.0.jar" BMS
```

Adjust the driver JAR name and database credentials as needed.
