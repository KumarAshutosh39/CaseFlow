package org.bank.service;

import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.stream.Collectors;

import org.bank.dao.AdminDAO;
import org.bank.dao.CustomerDAO;
import org.bank.dto.CustomerDetails;

public class AdminService {
	Scanner sc = new Scanner(System.in);
	AdminDAO admindao = new AdminDAO();
	CustomerDAO customerDAO = new CustomerDAO();
	List<CustomerDetails> allCustomersDetails = customerDAO.getAllCustomerDetils();
	CustomerService customerService = new CustomerService();

	public void adminLogin() {

		System.out.println("Enter Admin Email Id:");
		String aemail = sc.next();

		System.out.println("Enter Admin Password:");
		String apassword = sc.next();

		if (admindao.selectAdminDetailsByUsingEmailIdAndPassword(aemail, apassword)) {
			System.out.println("Login Successfull...\n");
			System.out.println("Enter \n1.To Get All Customer Details " + "\n2.To Accept Pending Details "
					+ "\n3.To Get All Account Requests");
			switch (sc.nextInt()) {
			case 1:
				System.out.println("Get All Customer Details");
				break;
			case 2:
				System.out.println("Accept Pending Details");
				aceptPandingDetails();
				break;
			case 3:
				System.out.println("Get All Account Requests");
				break;
			default:
				System.out.println("Invalid Requset...");
				break;
			}
		} else {
			System.out.println("Invalid Email Id or Password");
		}
	}

//------------------------------------------------------------------------------------------------

	public List<CustomerDetails> displayAllPendingDetails() {

		System.out.println("Enter Status ");
		String status =sc.next();
		List<CustomerDetails> allPendingList = customerService.getAllPendingDetails(status);
		if (allPendingList.equals(null)) {
			System.out.println("No Customer Details Status Is Pending");
		} else {
			System.out.println("Customer Details (Status : Pending)");
			System.out.println("------------------------------------------");
			for (CustomerDetails customerDetails : allPendingList) {

				String oldNum = Long.toString(customerDetails.getCustomermobilenumber());
				String encryptMobNo = oldNum.substring(0, 3) + "****" + oldNum.substring(7);

				System.out.println("Customer Name : " + customerDetails.getCustomername());
				System.out.println("Customer Emailid : " + customerDetails.getCustomeremailid());
				System.out.println("Customer MobileNumber : " + encryptMobNo);
				System.out.println("Customer Gender : " + customerDetails.getGender());
				System.out.println("Customer Address : " + customerDetails.getAddress());
				System.out.println("Customer Amount : " + customerDetails.getAmount());
				System.out.println("-------------------------------------------------");
			}
		}

		System.out.println("Enter Email Id");
		String cemailid = sc.next();
		List<CustomerDetails> list = allPendingList.stream()
									.filter((customer) -> customer.getCustomeremailid()
									.equals(cemailid))
									.collect(Collectors.toList());

		return list;
	}
	
//------------------------------------------------------------------------------------------------
		
	public void aceptPandingDetails() {
		CustomerDetails customerDetails=displayAllPendingDetails().get(0);
		Random random= new Random();
		
		while(true) {
			int ac= random.nextInt(10000000);
			if(ac<1000000) {
				ac+=1000000;
			}
			int accountNumber=ac;
			long count=allCustomersDetails.stream().filter((customer)->customer.getAccountnumber()==accountNumber).count();
			if(count==0) {
				customerDetails.setAccountnumber(accountNumber);
				break;
			}
			
		}
		while(true) {
			int pi=random.nextInt(10000);
			if(pi<1000) {
				pi+=1000;
			}
			int pin=pi;
			long count=allCustomersDetails.stream().filter((customer)->customer.getPinnumber()==pin).count();
			if(count==0) {
				customerDetails.setPinnumber(pin);
				break;
			}
			
		}
		customerDetails.setIfsccode("M16BANK007");
		customerDetails.setStatus("ACCEPT");
		System.out.println(customerDetails);
		
		customerService.updatePendingDetails(customerDetails);
	}
	
	
}
