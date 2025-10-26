package org.bank.service;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

import org.bank.dao.TransactionDAO;
import org.bank.dto.CustomerDetails;
import org.bank.dto.TransactionDetails;

public class TransactionService {
	TransactionDAO transactionDAO = new TransactionDAO();
	Scanner sc = new Scanner(System.in);

//------------------------------------------------------------------------------------------------------------
	public void addTransactionDetails(TransactionDetails transactionDetails) {
		if (transactionDAO.insertTransactionDetails(transactionDetails)) {
			System.out.println("Your Data is Updated");
		} else {
			System.out.println("Server Error 500");
		}
	}

//--------------------------------------------------------------------------------------------------------------	
	public void checkStatementDetails(long accNo) {
		List<TransactionDetails> alltransactionDetails = transactionDAO.getTransactionDetails(accNo);
		try {
			alltransactionDetails.stream().forEach((list) -> {
				System.out.println("Transaction Details:");
				System.out.println("------------------------------");
				System.out.println("Transaction ID: " + list.getTransactionId());
				System.out.println("Transaction Type: " + list.getTransactionType());
				System.out.println("Transaction Amount: " + list.getTransactionAmount());
				System.out.println("Transaction Date: " + list.getTranscationDate());
				System.out.println("Transaction Time: " + list.getTransactionTime());
				System.out.println("Account Number: " + list.getAccountNumber());
				System.out.println("Balance Amount: " + list.getBalanceAmount());
				System.out.println("Receiving Account Number: " + list.getRaccountNumber());
				System.out.println("------------------------------");
			});
		} catch (Exception e) {
			System.out.println("No Statement Found");
		}
	}

}