package org.bank.service;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Scanner;

import org.bank.dao.CustomerDAO;
import org.bank.dto.CustomerDetails;
import org.bank.dto.TransactionDetails;
import org.bank.exception.CustomerInvalidDataException;

public class CustomerService {

	CustomerDAO customerDAO = new CustomerDAO();
	Scanner sc = new Scanner(System.in);
	TransactionService transactionService = new TransactionService();

	public void customerRegistration() {

		List<CustomerDetails> allCustomersDetails = customerDAO.getAllCustomerDetils();

		// Taking Input,Validation & Setting Values

		CustomerDetails customerdetails = new CustomerDetails();
//------------------------------------------------------------------------------------------
		System.out.println("Enter Customer Name ");
		String cname = sc.next();
		for (char ch : cname.toCharArray()) {
			if (!Character.isLetter(ch) && ch != ' ') {
				throw new CustomerInvalidDataException("Invalid Customer Name");
			}
		}
		customerdetails.setCustomername(cname);
//------------------------------------------------------------------------------------------
		System.out.println("Enter Customer Email Id ");
		while (true) {
			try {
				String cemailid = sc.next();
				if (cemailid.endsWith("@gmail.com")) {
					long emailIdcount = allCustomersDetails.stream()
							.filter((customer) -> customer.getCustomeremailid().equals(cemailid)).count();
					if (emailIdcount > 0) {
						throw new CustomerInvalidDataException("Already Email Id Existed ");
					} else {
						customerdetails.setCustomeremailid(cemailid);
						break;
					}
				} else {
					throw new CustomerInvalidDataException("Invalid Email Id ");
				}
			} catch (CustomerInvalidDataException e) {
				System.out.println(e.getExceptionmsg());
				System.out.println("Re-Enter Valid Email Id");
			}
		}
//------------------------------------------------------------------------------------------
		System.out.println("Enter Customer Mobile Number ");
		while (true) {
			try {
				long cmobilenumber = sc.nextLong();
				if (cmobilenumber >= 6000000000l && cmobilenumber <= 9999999999l) {
					long cmobilecount = allCustomersDetails.stream()
							.filter((customer) -> customer.getCustomermobilenumber() == (cmobilenumber)).count();
					if (cmobilecount > 0) {
						throw new CustomerInvalidDataException("Already Mobile Number Existed ");
					} else {
						customerdetails.setCustomermobilenumber(cmobilenumber);
						break;
					}
				} else {
					throw new CustomerInvalidDataException("Invalid Mobile Number");
				}
			} catch (CustomerInvalidDataException e) {
				System.out.println(e.getExceptionmsg());
				System.out.println("Re-Enter Valid Mobile Number ");
			}
		}
//------------------------------------------------------------------------------------------
		System.out.println("Enter Customer Aadhar Number ");
		while (true) {
			try {
				long caadharnumber = sc.nextLong();
				if (caadharnumber >= 100000000000l && caadharnumber <= 999999999999l) {
					long cAadharcount = allCustomersDetails.stream()
							.filter((customer) -> customer.getAadharnumber() == (caadharnumber)).count();
					if (cAadharcount > 0) {
						throw new CustomerInvalidDataException("Already AadharNumber Existed ");
					} else {
						customerdetails.setAadharnumber(caadharnumber);
						break;
					}

				} else {
					throw new CustomerInvalidDataException("Invalid Aadhar Number");
				}
			} catch (CustomerInvalidDataException e) {
				System.out.println(e.getExceptionmsg());
				System.out.println("Re-Enter Valid Aadhar Number ");
			}
		}
//------------------------------------------------------------------------------------------
		System.out.println("Enter Customer Pan Number ");
		while (true) {
			try {
				String cpannumber = sc.next();
				if (cpannumber.length() != 10) {
					throw new CustomerInvalidDataException("Invalid PAN: Must be exactly 10 characters.");
				}
				for (int i = 0; i < 5; i++) {
					if (!Character.isUpperCase(cpannumber.charAt(i))) {
						throw new CustomerInvalidDataException(
								"Invalid PAN: First 5 characters must be uppercase letters.");
					}
				}
				for (int i = 5; i < 9; i++) {
					if (!Character.isDigit(cpannumber.charAt(i))) {
						throw new CustomerInvalidDataException("Invalid PAN: Characters 6 to 9 must be digits.");
					}
				}
				if (!Character.isUpperCase(cpannumber.charAt(9))) {
					throw new CustomerInvalidDataException("Invalid PAN: Last character must be an uppercase letter.");
				}
				long cPancount = allCustomersDetails.stream()
						.filter((customer) -> customer.getPannumber().equals(cpannumber)).count();
				if (cPancount > 0) {
					throw new CustomerInvalidDataException("Already PanNumber Existed ");
				} else {
					customerdetails.setPannumber(cpannumber);
					break;
				}
			} catch (CustomerInvalidDataException e) {
				System.out.println(e.getExceptionmsg());
				System.out.println("Re-Enter Valid Pan Number ");
			}
		}
//------------------------------------------------------------------------------------------
		System.out.println("Enter Customer Gender ");
		String cgender = sc.next();
		if (cgender.equalsIgnoreCase("Male") || cgender.equalsIgnoreCase("Female")
				|| cgender.equalsIgnoreCase("Others")) {
			customerdetails.setGender(cgender);
		} else {
			throw new CustomerInvalidDataException("Invalid Gender");
		}
//------------------------------------------------------------------------------------------
		System.out.println("Enter Customer Date Of Birth ");
		String cdob = sc.next();
		customerdetails.setDateofbirth(Date.valueOf(cdob));
//------------------------------------------------------------------------------------------
		System.out.println("Enter Customer Address ");
		String caddress = sc.next();
		customerdetails.setAddress(caddress);
//------------------------------------------------------------------------------------------
		System.out.println("Enter Amount ");
		double amount = sc.nextDouble();
		if (amount > 0) {
			customerdetails.setAmount(amount);
		} else {
			throw new CustomerInvalidDataException("Invalid Amount ");
		}
//------------------------------------------------------------------------------------------

		// Insert Method Call
		if (customerDAO.insertCustomerDetails(customerdetails)) {
			System.out.println("Registration Successfull...");
		} else {
			System.out.println("Server Error 500");
		}
	}

//------------------------------------------------------------------------------------------		
	// Pending Details call
	public List<CustomerDetails> getAllPendingDetails(String status) {
		return customerDAO.selectCustomerDetailsByUsingStatus(status);
	}

//------------------------------------------------------------------------------------------
	// AddPending Data(Account Number , Pin , IFSC Code, Change Status)
	public void updatePendingDetails(CustomerDetails customerDetails) {
		if (customerDAO.updateCustomerPendingDetails(customerDetails)) {
			System.out.println("Updation Successfull...");
		} else {
			System.out.println("Error While Updation");
		}
	}

//------------------------------------------------------------------------------------------
	public void customerLogin() {

		System.out.println("Enter Customer Email Id Or MobileNo :");
		String cEmailOrMobileNo = sc.next();
		CustomerDAO customerDAO = new CustomerDAO();
		String status = customerDAO.selectCustomerStatusByUsingEmailIdOrMobileNo(cEmailOrMobileNo);

		try {
			if (status.equalsIgnoreCase("Accept")) {
				System.out.println("Enter Customer Pin:");
				int cPin = sc.nextInt();
				if (customerDAO.selectCustomerDetailsByUsingEmailIdOrMobileNoAndPin(cEmailOrMobileNo, cPin)) {
					System.out.println("Login Successfull...\n");
					customerOperations(cPin);
				} else {
					System.out.println("Invalid  Pin");
				}
			} else {
				System.out.println("Customer Account Status Is Still Pending");
			}
		} catch (NullPointerException e) {
			System.out.println("Email Id or MobileNo Doesn't Exists");

		}

	}

//-------------------------------------------------------------------------------------------
	public void customerOperations(int cPin) {
		boolean start = true;
		while (start) {
			System.out.println("Enter \n 1.For Debit " + "\n 2.For Credit " + "\n 3.For Check Balance "
					+ "\n 4.For Check Statement " + "\n 5.For Mobile Transaction " + "\n 6.For Change PIN "
					+ "\n 7.For Close Account" + "\n 8.For Exit");

			switch (sc.nextInt()) {
			case 1:
				System.out.println("Debit");
				debitOperation(cPin);
				break;
			case 2:
				System.out.println("Credit");
				creditOperation(cPin);
				break;
			case 3:
				System.out.println("Check Balance");
				checkBalance(cPin);
				break;
			case 4:
				System.out.println("Check Statement");
				getStatement(cPin);
				break;
			case 5:
				System.out.println("Mobile Transaction");
				break;
			case 6:
				System.out.println("Change PIN");
				changePin(cPin);
				break;
			case 7:
				System.out.println("Close Account");
				break;
			case 8:
				System.out.println("Exit");
				System.out.println("\nLogout Successful\n");
				start = false;
				break;
			default:
				break;
			}
			System.out.println();
		}
	}

//---------------------------------------------------------------------------------------------

	public void debitOperation(int cPin) {
		System.out.println("Enter Your Account Number");
		long accNo = sc.nextLong();
		CustomerDetails customerDetails = customerDAO.selectCustomerDeatilsByUsingAccountNo(accNo);
		if (customerDetails != null && customerDetails.getPinnumber() == cPin) {
			System.out.println("Enter Amount");
			double cAmount = sc.nextDouble();
			double databaseAmount = customerDetails.getAmount();
			if (cAmount <= databaseAmount) {
				double balanceAmount = databaseAmount - cAmount;
				boolean update = customerDAO.UpdateBalanceAmountUsingAccountNumber(balanceAmount, accNo);
				if (update) {
					System.out.println(cAmount + " Debited Successfully..");
					System.out.println("Your Bank Balance is: " + balanceAmount);
					TransactionDetails transactionDetails = new TransactionDetails();
					transactionDetails.setTransactionType("DEBIT");
					transactionDetails.setTransactionAmount(cAmount);
					transactionDetails.setTranscationDate(LocalDate.now());
					transactionDetails.setTransactionTime(LocalTime.now());
					transactionDetails.setAccountNumber(accNo);
					transactionDetails.setBalanceAmount(balanceAmount);
					transactionDetails.setRaccountNumber(accNo);
					transactionService.addTransactionDetails(transactionDetails);
				} else {
					System.out.println("Under Process...");
				}
			} else {
				System.out.println("In-Sufficient Balance");
			}
		} else {
			System.out.println("Invalid Account Number");
		}
	}

//---------------------------------------------------------------------------------------------

	public void creditOperation(int cPin) {
		System.out.println("Enter Your Account Number");
		long accNo = sc.nextLong();
		CustomerDetails customerDetails = customerDAO.selectCustomerDeatilsByUsingAccountNo(accNo);
		if (customerDetails != null && customerDetails.getPinnumber() == cPin) {
			System.out.println("Enter Amount");
			double cAmount = sc.nextDouble();
			double databaseAmount = customerDetails.getAmount();
			double balanceAmount = databaseAmount + cAmount;
			boolean update = customerDAO.UpdateBalanceAmountUsingAccountNumber(balanceAmount, accNo);
			if (update) {
				System.out.println(cAmount + " Credited Successfully..");
				System.out.println("Your Bank Balance is: " + balanceAmount);
				TransactionDetails transactionDetails = new TransactionDetails();
				transactionDetails.setTransactionType("CREDIT");
				transactionDetails.setTransactionAmount(cAmount);
				transactionDetails.setTranscationDate(LocalDate.now());
				transactionDetails.setTransactionTime(LocalTime.now());
				transactionDetails.setAccountNumber(accNo);
				transactionDetails.setBalanceAmount(balanceAmount);
				transactionDetails.setRaccountNumber(accNo);
				transactionService.addTransactionDetails(transactionDetails);
			} else {
				System.out.println("Under Process...");
			}

		} else {
			System.out.println("Invalid Account Number");
		}
	}

//------------------------------------------------------------------------------------------------

	public void getStatement(int cPin) {
		System.out.println("Enter Account Number ");
		long accNo = sc.nextLong();
		CustomerDetails customerDetails = customerDAO.selectCustomerDeatilsByUsingAccountNo(accNo);
		if (customerDetails != null && customerDetails.getPinnumber() == cPin) {
			transactionService.checkStatementDetails(accNo);
		} else {
			System.out.println("Invalid Account Number");
		}
	}
	
//------------------------------------------------------------------------------------------------
	
	public void checkBalance(int cPin) {
		System.out.println("Enter Account Number ");
		long accNo = sc.nextLong();
		CustomerDetails customerDetails = customerDAO.selectCustomerBalanceByUsingAccountNo(accNo);
		if (customerDetails != null && customerDetails.getPinnumber() == cPin) {
			System.out.println("\nAccount Balance : "+ customerDetails.getAmount());
		} else {
			System.out.println("Invalid Account Number");
		}
	}

//------------------------------------------------------------------------------------------------

	public void changePin(int cPin) {

		System.out.println("Enter Account Number ");
		long accNo = sc.nextLong();
		CustomerDetails customerDetails = customerDAO.selectCustomerDeatilsByUsingAccountNo(accNo);
		if (customerDetails != null && customerDetails.getPinnumber() == cPin) {
			while (true) {
				System.out.println("Enter New PIN Number ");
				int newPin = sc.nextInt();
				if (cPin != newPin) {
					System.out.println("Confirm New PIN Number ");
					int cNewPin = sc.nextInt();
					if (cNewPin == newPin) {
						if (customerDAO.UpdatePinNUmUsingCurrentPin(newPin, accNo, cPin)) {
							customerDetails.setPinnumber(newPin);
							System.out.println("Pin Changed Succussfully");
							break;
						} else {
							System.out.println("Server Error");
						}
					} else {
						System.out.println("Entered PIN Aren't Matching");
					}
				}
				else {
					System.out.println("Old PIN Can't Be New PIN");
				}
			}

		} else {
			System.out.println("Invalid Account Number");
		}

	}
	
	public void checkBalance(int pin) {
		System.out.println("Enter the Account Number");
		long accno = sc.nextLong();
		CustomerDetails customerDetails = customerDAO.checkBalanceByUsingPin(accno);
		if (customerDetails != null && pin == customerDetails.getPinNumber()) {
			System.out.println("Account Balance: "+customerDetails.getAmount());
		}else {
			System.out.println("Invalid Account");
		}
	}
	public void requestForClosingAccount(int pin) {
		System.out.println("Enter the Account Number");
		long accno = sc.nextLong();
		System.out.println("Did you withdrew all your amount?[Yes/No]");
		String response=sc.next();
		if(response.equalsIgnoreCase("Yes")) {
			if(customerDAO.updateStatusByUsingAccnoAndPin(accno, pin)) {
				System.out.println("Your closing Account Request has sent successfully.Thank You for Using Our Service");
			}else {
				System.out.println("Server Error");
			}
		}else {
			System.out.println("At first Collect all your amount from your account. After your account is removed you cannot get your money back.");
		}
	}
	
	public void displayColsedAccountUser() {
		List<CustomerDetails> cDetails = customerDAO.selectCustomerAccClosingRequest();
		for (CustomerDetails i : cDetails) {
			System.out.println("-------------------------------*");
			System.out.println(i);
		}
	}
	
	public boolean deleteCustomerDetails(long accno) {
		if(customerDAO.deleteCustomerDetailsByUsingStatus(accno)) {
			return true;
		}else {
			return false;
		}
	}
	public void mobileTransaction(int pin) {
		System.out.println("Enter your Mobile Number");
		long mobno=sc.nextLong();
		System.out.println("Enter Your Account Number");
		long cAccno=sc.nextLong();
		CustomerDetails customerDetails=customerDAO.selectCustomerByUsingMobileNumber(pin, mobno,cAccno);
		if(customerDetails!=null) {
			System.out.println("Enter Reciver Mobile Number");
			long rmobno=sc.nextLong();
			CustomerDetails reciverDetails=customerDAO.selectReciverByUsingMobileNumber(rmobno);
			System.out.println("Enter the Amount to transfer: ");
			double cAmount=sc.nextDouble();
			double dbAmount=customerDetails.getAmount();
			if(dbAmount>=cAmount) {
				dbAmount=dbAmount-cAmount;
				boolean update=customerDAO.updateBalanceAmountByUsingAccountNumber(dbAmount, cAccno);
				if(update) {
					System.out.println("Don't go back. Processing your Transaction...");
					System.out.println("Your Bank Balance is: "+dbAmount);
					TransactionDetails transactionDetails=new TransactionDetails();
					transactionDetails.setTransactionType("Mobile Transaction");
					transactionDetails.setTransactionAmount(cAmount);
					transactionDetails.setTranscationDate(LocalDate.now());
					transactionDetails.setTransactionTime(LocalTime.now());
					transactionDetails.setAccountNumber(cAccno);
					transactionDetails.setBalanceAmount(dbAmount);
					transactionDetails.setRaccountNumber(reciverDetails.getAccountNumber());
					transactionService.addTransactionDetails(transactionDetails);
				}else {
					System.out.println("Something Went wrong. Please try Again later...");
				}
			}else {
				System.out.println("Insufficent Bank Balance");
			}
			if(reciverDetails!=null) {
				double rdbAmount=cAmount+reciverDetails.getAmount();
				boolean rUpdate=customerDAO.updateBalanceAmountByUsingAccountNumber(rdbAmount, rmobno);
				if(rUpdate) {
					System.out.println(cAmount+"Money Send Successfully...");
				}
			}else {
				System.out.println(cAmount+"Money Send Successfully...");
			}
		}else {
			System.out.println("Invalid Mobile Number");
		}
	}
}
