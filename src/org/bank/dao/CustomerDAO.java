package org.bank.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.bank.dto.CustomerDetails;
import org.bank.util.JdbcConnections;

public class CustomerDAO {

	private static final String insert_customer_details = "INSERT INTO customer_details (Customer_Name, Customer_EmailID, Customer_Mobile_Number, "
			+ "Customer_Aadhar_Number,Customer_PAN_Number, "
			+ " Customer_Gender, Customer_Address,Customer_Status,Customer_Date_Of_Birth,Customer_Amount) VALUES(?,?,?,?,?,?,?,?,?,?)";

	private static final String select_all_customer = "select*from customer_details";
	private static final String select_by_using_status = "select * from customer_details where Customer_Status=?";
	private static final String update_customer_pending_details = "update customer_details set Customer_Account_Number=?,Customer_PIN=?,Customer_IFSC_Code=?,Customer_Status=? where Customer_EmailID=?";
	private static final String customer_login = "select * from customer_details where (Customer_EmailID=? OR Customer_Mobile_Number=?)  and Customer_PIN=? ";
	private static final String select_status_by_MobNo_Or_Email="select Customer_Status From customer_details where (Customer_EmailID=? OR Customer_Mobile_Number=?)";
	private static final String select_customer_deatils_by_using_accountNo="select * from customer_details where Customer_Account_Number=? ";
	private static final String select_custome_Balance_by_using_accountNo="select Customer_Amount , Customer_PIN from customer_details where Customer_Account_Number=? ";
	private static final String update_balance_amount_by_using_accNo="update customer_details set Customer_Amount=? where Customer_Account_Number=?";
	private static final String update_pin_by_using_pin="update customer_details set Customer_PIN=? where Customer_Account_Number=? AND Customer_PIN=?";


	public boolean insertCustomerDetails(CustomerDetails customerdetails) {
		// Insertion
		try {
			Connection connection = JdbcConnections.forMySqlConnection();
			PreparedStatement preparedStatement = connection.prepareStatement(insert_customer_details);

			// Setting The Values
			preparedStatement.setString(1, customerdetails.getCustomername());
			preparedStatement.setString(2, customerdetails.getCustomeremailid());
			preparedStatement.setLong(3, customerdetails.getCustomermobilenumber());
			preparedStatement.setLong(4, customerdetails.getAadharnumber());
			preparedStatement.setString(5, customerdetails.getPannumber());
			preparedStatement.setString(6, customerdetails.getGender());
			preparedStatement.setString(7, customerdetails.getAddress());
			preparedStatement.setString(8, "Pending");
			preparedStatement.setDate(9, customerdetails.getDateofbirth());
			preparedStatement.setDouble(10, customerdetails.getAmount());

			int result = preparedStatement.executeUpdate();
			if (result != 0)
				return true;
			else
				return false;

		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	public List<CustomerDetails> getAllCustomerDetils() {

		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			Connection connection = DriverManager
					.getConnection("jdbc:mysql://localhost:3306/m16_bank_management_system?user=root&password=root");
			PreparedStatement preparedStatement = connection.prepareStatement(select_all_customer);
			ResultSet resultSet = preparedStatement.executeQuery();

			List<CustomerDetails> listofcustomers = new ArrayList<CustomerDetails>();

			if (resultSet.isBeforeFirst()) {

				while (resultSet.next()) {
					CustomerDetails customerDetils = new CustomerDetails();
					customerDetils.setAadharnumber(resultSet.getLong("Customer_Aadhar_Number"));
					customerDetils.setCustomeremailid(resultSet.getNString("Customer_EmailID"));
					customerDetils.setCustomermobilenumber(resultSet.getLong("Customer_Mobile_Number"));
					customerDetils.setPannumber(resultSet.getString("Customer_PAN_Number"));

					listofcustomers.add(customerDetils);
				}
				return listofcustomers;
			} else {
				return null;
			}

		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
			return null;
		}

	}

	public List<CustomerDetails> selectCustomerDetailsByUsingStatus(String status) {
		/* select * from customer_details where Customer_Status=? */
		try {
			Connection connection = JdbcConnections.forMySqlConnection();
			PreparedStatement preparedStatement = connection.prepareStatement(select_by_using_status);
			preparedStatement.setString(1, status);
			ResultSet resultSet = preparedStatement.executeQuery();
			List<CustomerDetails> listOfCustomerDetails = new ArrayList<CustomerDetails>();
			if (resultSet.isBeforeFirst()) {
				while (resultSet.next()) {
					CustomerDetails customerDetails = new CustomerDetails();
					customerDetails.setCustomername(resultSet.getString("Customer_Name"));
					customerDetails.setStatus(resultSet.getString("Customer_Status"));
					customerDetails.setGender(resultSet.getString("Customer_Gender"));
					customerDetails.setDateofbirth(resultSet.getDate("Customer_Date_Of_Birth"));
					customerDetails.setAddress(resultSet.getString("Customer_Address"));
					customerDetails.setAmount(resultSet.getDouble("Customer_Amount"));
					customerDetails.setAadharnumber(resultSet.getLong("Customer_Aadhar_Number"));
					customerDetails.setCustomeremailid(resultSet.getString("Customer_EmailId"));
					customerDetails.setCustomermobilenumber(resultSet.getLong("Customer_Mobile_NUmber"));
					customerDetails.setPannumber(resultSet.getString("Customer_PAN_Number"));

					listOfCustomerDetails.add(customerDetails);
				}
				return listOfCustomerDetails;
			} else {
				return null;
			}
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
			return null;
		}
	}
	
	public boolean updateCustomerPendingDetails(CustomerDetails customerdetails) {
		try {
			Connection connection = JdbcConnections.forMySqlConnection();
			PreparedStatement preparedStatement = connection.prepareStatement(update_customer_pending_details);

			// Setting The Values
			preparedStatement.setLong(1, customerdetails.getAccountnumber());
			preparedStatement.setInt(2, customerdetails.getPinnumber());
			preparedStatement.setString(3, customerdetails.getIfsccode());
			preparedStatement.setString(4, customerdetails.getStatus());
			preparedStatement.setString(5, customerdetails.getCustomeremailid());
			
			int result = preparedStatement.executeUpdate();
			if (result != 0)
				return true;
			else
				return false;

		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
			return false;
		}
	}
	
	public boolean selectCustomerDetailsByUsingEmailIdOrMobileNoAndPin(String emailOrMobileNo, int pin) {

		try {
			Connection connection = JdbcConnections.forMySqlConnection();
			PreparedStatement preparedStatement = connection.prepareStatement(customer_login);
			preparedStatement.setString(1, emailOrMobileNo);
			preparedStatement.setString(2, emailOrMobileNo);
			preparedStatement.setInt(3, pin);
			ResultSet resultSet = preparedStatement.executeQuery();
			if (resultSet.next()) {
				return true;
			} else {
				return false;
			}
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
			return false;
		}

	}
	
	public String selectCustomerStatusByUsingEmailIdOrMobileNo(String emailOrMobileNo) {

		try {
			Connection connection = JdbcConnections.forMySqlConnection();
			PreparedStatement preparedStatement = connection.prepareStatement(select_status_by_MobNo_Or_Email);
			preparedStatement.setString(1, emailOrMobileNo);
			preparedStatement.setString(2, emailOrMobileNo);
			ResultSet resultSet = preparedStatement.executeQuery();
			if (resultSet.next()) {
				return resultSet.getString("Customer_Status");
			} else {
				return null;
			}
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
			return null;
		}

	}
	
	public CustomerDetails selectCustomerDeatilsByUsingAccountNo (Long accNo) {
		try {
			Connection connection = JdbcConnections.forMySqlConnection();
			PreparedStatement preparedStatement = connection.prepareStatement(select_customer_deatils_by_using_accountNo);
			preparedStatement.setLong(1, accNo);
			ResultSet resultSet = preparedStatement.executeQuery();
			if (resultSet.next()) {
				CustomerDetails customerDetails=new CustomerDetails();
				customerDetails.setAmount(resultSet.getDouble("Customer_Amount"));
				customerDetails.setPinnumber(resultSet.getInt("Customer_PIN"));
				return customerDetails;
			} else {
				return null;
			}
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
			return null;
		}
	}
	
	public CustomerDetails selectCustomerBalanceByUsingAccountNo (Long accNo) {
		try {
			Connection connection = JdbcConnections.forMySqlConnection();
			PreparedStatement preparedStatement = connection.prepareStatement(select_custome_Balance_by_using_accountNo);
			preparedStatement.setLong(1, accNo);
			ResultSet resultSet = preparedStatement.executeQuery();
			if (resultSet.next()) {
				CustomerDetails customerDetails=new CustomerDetails();
				customerDetails.setAmount(resultSet.getDouble("Customer_Amount"));
				customerDetails.setPinnumber(resultSet.getInt("Customer_PIN"));
				return customerDetails;
			} else {
				return null;
			}
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
			return null;
		}
	}
	public boolean UpdateBalanceAmountUsingAccountNumber(double balanceAmount,long accNo) {
		try {
			Connection connection = JdbcConnections.forMySqlConnection();
			PreparedStatement preparedStatement = connection.prepareStatement(update_balance_amount_by_using_accNo);
			preparedStatement.setDouble(1, balanceAmount);
			preparedStatement.setLong(2, accNo);
			int result = preparedStatement.executeUpdate();
			if (result!=0) {
				return true;
			} else {
				return false;
			}
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
			return false;
		}
	}
	
	public boolean UpdatePinNUmUsingCurrentPin(int newPin,long accNo,int oldPin) {
		try {
			Connection connection = JdbcConnections.forMySqlConnection();
			PreparedStatement preparedStatement = connection.prepareStatement(update_pin_by_using_pin);
			preparedStatement.setDouble(1, newPin);
			preparedStatement.setLong(2, accNo);
			preparedStatement.setDouble(3, oldPin);
			int result = preparedStatement.executeUpdate();
			if (result!=0) {
				return true;
			} else {
				return false;
			}
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
			return false;
		}
	}
	
	public CustomerDetails checkBalanceByUsingPin(long accno) {
		try {
			Connection connection = JdbcConnections.forMySqlConnection();
			PreparedStatement preparedStatement=connection.prepareStatement(select_balance_by_using_accno);
			
			preparedStatement.setLong(1, accno);
			ResultSet resultSet=preparedStatement.executeQuery();
			CustomerDetails customerDetails=new CustomerDetails();
			if(resultSet.next()) {
				customerDetails.setPinNumber(resultSet.getInt("Customer_PIN"));
				customerDetails.setAmount(resultSet.getDouble("Customer_Amount"));
				return customerDetails;
			}else {
				return null;
			}
		} catch (ClassNotFoundException | SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return null;
		}
	}
	
	public boolean updateStatusByUsingAccnoAndPin(long accno,int pin) {
		try {
			Connection connection=JdbcConnections.forMySqlConnection();
			PreparedStatement preparedStatement=connection.prepareStatement(update_status_by_using_accno_and_pin);
			preparedStatement.setString(1, "CLOSED");
			preparedStatement.setLong(2, accno);
			preparedStatement.setInt(3, pin);
			
			int result=preparedStatement.executeUpdate();
			if(result!=0) {
				return true;
			}else {
				return false;
			}
			
		} catch (ClassNotFoundException | SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return false;
		}
	}
	public List<CustomerDetails> selectCustomerAccClosingRequest() {
		try {
			Connection connection=JdbcConnections.forMySqlConnection();
			PreparedStatement preparedStatement=connection.prepareStatement(select_customer_by_using_status);
			preparedStatement.setString(1, "CLOSED");
			ResultSet resultSet=preparedStatement.executeQuery();
			List<CustomerDetails> listOfCustomers=new ArrayList<CustomerDetails>();
			if(resultSet.isBeforeFirst()) {
				while(resultSet.next()) {
					CustomerDetails customerDetails=new CustomerDetails();
					customerDetails.setCustomerId(resultSet.getInt("Customer_Id"));
					customerDetails.setCustomerName(resultSet.getString("Customer_Name"));
					customerDetails.setStatus(resultSet.getString("Customer_Status"));
					customerDetails.setGender(resultSet.getString("Customer_Gender"));
					customerDetails.setDateOfBirth(resultSet.getDate("Customer_Date_Of_Birth"));
					customerDetails.setAddress(resultSet.getString("Customer_Address"));
					customerDetails.setAmount(resultSet.getDouble("Customer_Amount"));
					customerDetails.setAadharNumber(resultSet.getLong("Customer_Aadhar_Number"));
					customerDetails.setCustomerEmailId(resultSet.getString("Customer_EmailId"));
					customerDetails.setCustomerMobileNumber(resultSet.getLong("Customer_Mobile_NUmber"));
					customerDetails.setPanNumber(resultSet.getString("Customer_PAN_Number"));
					customerDetails.setAccountNumber(resultSet.getLong("Customer_Account_Number"));
					customerDetails.setPinNumber(resultSet.getInt("Customer_PIN"));
					customerDetails.setIfsccode(resultSet.getString("Customer_IFSC_Code"));
					
					listOfCustomers.add(customerDetails);
				}
				return listOfCustomers;
			}else {
				return null;
			}
		} catch (ClassNotFoundException | SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return null;
		}
	}
	public boolean deleteCustomerDetailsByUsingStatus(long accno) {
		try {
			Connection connection=JdbcConnections.forMySqlConnection();
			PreparedStatement preparedStatement=connection.prepareStatement(delete_customer_by_using_status_and_email);
			preparedStatement.setString(1, "CLOSED");
			preparedStatement.setLong(2, accno);
			int result=preparedStatement.executeUpdate();
			if(result>0) {
				return true;
			}else {
				return false;
			}
		} catch (ClassNotFoundException | SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return false;
		}
		
	}
	
	public CustomerDetails selectCustomerByUsingMobileNumber(int pin,long mobile,long accon) {
		try {
			Connection connection = JdbcConnections.forMySqlConnection();
			PreparedStatement preparedStatement=connection.prepareStatement(select_customer_by_using_mobno);
			
			preparedStatement.setLong(1, mobile);
			preparedStatement.setInt(2, pin);
			preparedStatement.setLong(3, accon);
			ResultSet resultSet=preparedStatement.executeQuery();
			
			if(resultSet.next()) {
				CustomerDetails customerDetails=new CustomerDetails();
				customerDetails.setCustomerId(resultSet.getInt("Customer_Id"));
				customerDetails.setCustomerName(resultSet.getString("Customer_Name"));
				customerDetails.setStatus(resultSet.getString("Customer_Status"));
				customerDetails.setGender(resultSet.getString("Customer_Gender"));
				customerDetails.setDateOfBirth(resultSet.getDate("Customer_Date_Of_Birth"));
				customerDetails.setAddress(resultSet.getString("Customer_Address"));
				customerDetails.setAmount(resultSet.getDouble("Customer_Amount"));
				customerDetails.setAadharNumber(resultSet.getLong("Customer_Aadhar_Number"));
				customerDetails.setCustomerEmailId(resultSet.getString("Customer_EmailId"));
				customerDetails.setCustomerMobileNumber(resultSet.getLong("Customer_Mobile_NUmber"));
				customerDetails.setPanNumber(resultSet.getString("Customer_PAN_Number"));
				customerDetails.setAccountNumber(resultSet.getLong("Customer_Account_Number"));
				customerDetails.setPinNumber(resultSet.getInt("Customer_PIN"));
				customerDetails.setIfsccode(resultSet.getString("Customer_IFSC_Code"));
				
				return customerDetails;
			}else {
				return null;
			}
			
		} catch (ClassNotFoundException | SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return null;
		}
	}
	
	public CustomerDetails selectReciverByUsingMobileNumber(long mobile) {
		try {
			Connection connection = JdbcConnections.forMySqlConnection();
			PreparedStatement preparedStatement=connection.prepareStatement(select_recever_by_using_mobno);
			
			preparedStatement.setLong(1, mobile);
			ResultSet resultSet=preparedStatement.executeQuery();
			
			if(resultSet.next()) {
				CustomerDetails customerDetails=new CustomerDetails();
				customerDetails.setCustomerId(resultSet.getInt("Customer_Id"));
				customerDetails.setCustomerName(resultSet.getString("Customer_Name"));
				customerDetails.setStatus(resultSet.getString("Customer_Status"));
				customerDetails.setGender(resultSet.getString("Customer_Gender"));
				customerDetails.setDateOfBirth(resultSet.getDate("Customer_Date_Of_Birth"));
				customerDetails.setAddress(resultSet.getString("Customer_Address"));
				customerDetails.setAmount(resultSet.getDouble("Customer_Amount"));
				customerDetails.setAadharNumber(resultSet.getLong("Customer_Aadhar_Number"));
				customerDetails.setCustomerEmailId(resultSet.getString("Customer_EmailId"));
				customerDetails.setCustomerMobileNumber(resultSet.getLong("Customer_Mobile_NUmber"));
				customerDetails.setPanNumber(resultSet.getString("Customer_PAN_Number"));
				customerDetails.setAccountNumber(resultSet.getLong("Customer_Account_Number"));
				customerDetails.setPinNumber(resultSet.getInt("Customer_PIN"));
				customerDetails.setIfsccode(resultSet.getString("Customer_IFSC_Code"));
				
				return customerDetails;
			}else {
				return null;
			}
			
		} catch (ClassNotFoundException | SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return null;
		}
	}

}
