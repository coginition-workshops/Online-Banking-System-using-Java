/******************************************************************************
*	Program Author: Devin for CSCI 6810 Java and the Internet	              *
*	Date: February, 2026													  *
*******************************************************************************/
package com.mishra;

import java.lang.*;
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.LocalDate;
import java.util.Random;

public class CardPayment {
    private String CardNumber, CardHolderName, ExpiryDate, CVV, CustomerID;
    private float Amount = -1;
    private String PaymentStatus;

    public CardPayment(String cardNumber, String cardHolderName, String expiryDate, String cvv, String customerID, String amount) {
        CardNumber = cardNumber;
        CardHolderName = cardHolderName;
        ExpiryDate = expiryDate;
        CVV = cvv;
        CustomerID = customerID;
        Amount = Float.parseFloat(amount);
    }

    public boolean validateCard() {
        if (CardNumber == null || CardNumber.length() < 13 || CardNumber.length() > 19) {
            return false;
        }
        if (CVV == null || CVV.length() < 3 || CVV.length() > 4) {
            return false;
        }
        if (ExpiryDate == null || ExpiryDate.length() != 5) {
            return false;
        }
        if (CardHolderName == null || CardHolderName.trim().isEmpty()) {
            return false;
        }
        if (Amount <= 0) {
            return false;
        }
        return true;
    }

    public String getMaskedCardNumber() {
        if (CardNumber == null || CardNumber.length() < 4) {
            return "****";
        }
        String lastFour = CardNumber.substring(CardNumber.length() - 4);
        return "**** **** **** " + lastFour;
    }

    public String processPayment() {
        String transactionNumber = "";
        boolean done = true;

        if (!validateCard()) {
            PaymentStatus = "FAILED - Invalid card details";
            return "";
        }

        try {
            DBConnection ToDB = new DBConnection();
            Connection DBConn = ToDB.openConn();
            Statement Stmt = DBConn.createStatement();
            String SQL_Command;

            while (done) {
                Random rand = new Random();
                int n = rand.nextInt(9999) + 1000;
                transactionNumber = "CP" + Integer.toString(n);
                SQL_Command = "SELECT TransactionNumber FROM Transactions WHERE TransactionNumber ='" + transactionNumber + "'";
                ResultSet Rslt = Stmt.executeQuery(SQL_Command);
                done = Rslt.next();
            }

            if (!done) {
                LocalTime nowTime = java.time.LocalTime.now();
                LocalDate nowDate = java.time.LocalDate.now();
                DateTimeFormatter formatterTime = DateTimeFormatter.ofPattern("HH:mm:ss");
                DateTimeFormatter formatterDate = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                String TransactionTime = nowTime.format(formatterTime);
                String TransactionDate = nowDate.format(formatterDate);

                SQL_Command = "INSERT INTO Transactions(TransactionNumber, TransactionType, TransactionAmount, TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID)" +
                        " VALUES ('" + transactionNumber + "','Card Payment','" + Amount + "','" + TransactionTime + "', '" + TransactionDate + "', '" + getMaskedCardNumber() + "', 'Merchant', '" + CustomerID + "')";
                Stmt.executeUpdate(SQL_Command);
                PaymentStatus = "SUCCESS";
            }

            Stmt.close();
            ToDB.closeConn();
        } catch (java.sql.SQLException e) {
            PaymentStatus = "FAILED - Database error";
            System.out.println("SQLException: " + e);
            while (e != null) {
                System.out.println("SQLState: " + e.getSQLState());
                System.out.println("Message: " + e.getMessage());
                System.out.println("Vendor: " + e.getErrorCode());
                e = e.getNextException();
                System.out.println("");
            }
        } catch (java.lang.Exception e) {
            PaymentStatus = "FAILED - System error";
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }

        return transactionNumber;
    }

    public String getPaymentStatus() {
        return PaymentStatus;
    }

    public float getAmount() {
        return Amount;
    }
}
