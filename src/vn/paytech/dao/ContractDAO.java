package vn.paytech.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.config.MainConfig;
import vn.paytech.database.mysql.BaseDAO;
import vn.paytech.entities.ContractReg;
import vn.paytech.entities.PaymentAuto;
import vn.paytech.utilities.FileLogger;

public class ContractDAO extends BaseDAO{
	
	
	public static ArrayList<PaymentAuto> getPartnerPayments(String status) {
		
		ArrayList<PaymentAuto> paymentAutos = new ArrayList<PaymentAuto>();
		Connection conn = null;
		Statement command = null;
		ResultSet rs = null;
		try {
			String replace_status = "", replace_count = "";
			if(status.equalsIgnoreCase("REQ")) {
				replace_status 	= "STATUS = 'REQ'";
				replace_count 	= "RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_REQ_PROCESS;
			}
			else if(status.equalsIgnoreCase("RCK")) {
				replace_status 	= "STATUS = 'RCK'";
				replace_count 	= "RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_RCK_PROCESS;
			}
			else if(status.equalsIgnoreCase("RYT")) {
				replace_status 	= "STATUS = 'RYT'";
				replace_count 	= "RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_RYT_PROCESS;
			}
			else if(status.equalsIgnoreCase("REV")) {
				replace_status 	= "STATUS = 'REV'";
				replace_count 	= "RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_REV_PROCESS;
			}
			else if(status.equalsIgnoreCase("VOC")) {
				replace_status 	= "STATUS = 'VOC'";
				replace_count 	= "RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_VOC_PROCESS;
			}

			//String sql = "SELECT * FROM TBL_TRANSACTIONS WHERE "+replace_status+" AND "+replace_count+" AND RELOAD_TIME <= DATE_SUB(current_timestamp, INTERVAL "+MainConfig.TIME_DELAY_PER_TRANSACTION+" SECOND) ORDER BY RELOAD_TIME ASC LIMIT " + MainConfig.MAX_TRANSACTION_LOAD;
//			String sql = "SELECT A.PARTNER_ID, A.CONFIG_ID, A.SERVICE_TYPE, A.PRODUCT_TYPE, A.PRIORITY, A.TRANSFER_FLAG, A.EMAIL, B.CONFIG_NAME, B.CYCLE_TYPE, B.DAY_OF_WEEK, B.DAY_OF_MONTH, B.START_TIME, B.QUERY_TIME, B.QUERY_CHECK, B.CONFIRM_TIME, B.CONFIRM_CHECK " + 
//					"FROM TBL_TEMPLATE_MAPPINGS A LEFT JOIN TBL_TEMPLATE_CONFIGS B ON B.CONFIG_ID = A.CONFIG_ID " + 
//					"WHERE " + 
//					"A.ACTIVE = 1 AND " + 
//					"B.ACTIVE = 1 AND " + 
//					"A.SERVICE_TYPE = 'PAYMENT' " + 
//					"ORDER BY A.PRIORITY DESC";
			
			String sql = "WITH RankedRecords AS (" + 
					"    SELECT " + 
					"        A.PARTNER_ID, A.CONFIG_ID, A.SERVICE_TYPE, A.PRODUCT_TYPE, A.PRIORITY, A.TRANSFER_FLAG, A.EMAIL, " + 
					"        B.CONFIG_NAME, B.CYCLE_TYPE, B.DAY_OF_WEEK, B.DAY_OF_MONTH, B.START_TIME, " + 
					"        ROW_NUMBER() OVER (PARTITION BY A.PARTNER_ID ORDER BY A.PRIORITY DESC) AS RowNum " + 
					"    FROM " + 
					"        TBL_TEMPLATE_MAPPINGS A " + 
					"    LEFT JOIN " + 
					"        TBL_TEMPLATE_CONFIGS B ON B.CONFIG_ID = A.CONFIG_ID " + 
					"    WHERE " + 
					"        A.ACTIVE = 1 AND " + 
					"        B.ACTIVE = 1 AND " + 
					"        A.SERVICE_TYPE = 'PAYMENT' " + 
					")" + 
					"SELECT * " + 
					"FROM RankedRecords " + 
					"WHERE RowNum = 1 " + 
					"ORDER BY PRIORITY DESC";
			
			conn = getConnection();
			command = conn.prepareStatement(sql);
			rs = command.executeQuery(sql);
			while (rs.next()) {
				try {
					PaymentAuto paymentAuto	=	new PaymentAuto();
					//
					paymentAuto.setPartnerId(rs.getString("PARTNER_ID"));
					paymentAuto.setConfigId(rs.getInt("CONFIG_ID"));
					
					paymentAuto.setServiceType(rs.getString("SERVICE_TYPE"));
					paymentAuto.setProductType(rs.getString("PRODUCT_TYPE"));
					paymentAuto.setPriority(rs.getInt("PRIORITY"));
					paymentAuto.setTransferFlag(rs.getInt("TRANSFER_FLAG"));					
					paymentAuto.setConfigName(rs.getString("CONFIG_NAME"));
					paymentAuto.setCycleType(rs.getString("CYCLE_TYPE"));
					paymentAuto.setDayOfWeek(rs.getString("DAY_OF_WEEK"));
					paymentAuto.setDayOfMonth(rs.getString("DAY_OF_MONTH"));
					paymentAuto.setStartTime(rs.getDate("START_TIME"));
					
					try {
						paymentAuto.setEmails(rs.getString("EMAIL"));
					} catch (Exception e) {
					}
					
					
					//
					paymentAutos.add(paymentAuto);
				} catch (Exception e) {
					e.printStackTrace();
					FileLogger.log(e, LogType.ERROR);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		} finally {
			releaseConnection(conn, command, rs);	
		}
		return paymentAutos;
	}
	
	
	public static ArrayList<ContractReg> getContractRegs(String status) {
		
		ArrayList<ContractReg> contractRegs = new ArrayList<ContractReg>();
		Connection conn = null;
		Statement command = null;
		ResultSet rs = null;
		try {
			String replace_status = "", replace_count = "";
			if(status.equalsIgnoreCase("REQ")) {
				replace_status 	= "STATUS = 'REQ'";
				replace_count 	= "RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_REQ_PROCESS;
			}
			else if(status.equalsIgnoreCase("RCK")) {
				replace_status 	= "STATUS = 'RCK'";
				replace_count 	= "RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_RCK_PROCESS;
			}
			else if(status.equalsIgnoreCase("RYT")) {
				replace_status 	= "STATUS = 'RYT'";
				replace_count 	= "RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_RYT_PROCESS;
			}
			else if(status.equalsIgnoreCase("REV")) {
				replace_status 	= "STATUS = 'REV'";
				replace_count 	= "RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_REV_PROCESS;
			}
			else if(status.equalsIgnoreCase("VOC")) {
				replace_status 	= "STATUS = 'VOC'";
				replace_count 	= "RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_VOC_PROCESS;
			}
			
			String sql = "SELECT A.*, B.TYPE CONTRACT_TYPE, B.`STATUS` CONTRACT_STATUS\r\n" + 
						"	FROM TBL_CONTRACT_REGS A\r\n" + 
						"		LEFT JOIN TBL_CONTRACTS B ON B.CONTRACT_ID = A.CONTRACT_ID\r\n" + 
						"		LEFT JOIN TBL_ACCOUNTS C ON C.ACCOUNT_ID = A.ACCOUNT_ID	\r\n" + 
						"	WHERE\r\n" + 
						"		C.PARTNER_ID = 'thuongnv_dl' AND\r\n" + 
						"		A.STATUS = 1 AND \r\n" + 
						"		C.ACTIVE = 1";
			
			conn = getConnection();
			command = conn.prepareStatement(sql);
			rs = command.executeQuery(sql);
			while (rs.next()) {
				try {
					ContractReg contractReg	=	new ContractReg();
					//
					contractReg.setFollowId(rs.getString("FOLLOW_ID"));
					contractReg.setContractId(rs.getString("CONTRACT_ID"));
					contractReg.setAccountId(rs.getString("ACCOUNT_ID"));
					contractReg.setType(rs.getInt("TYPE"));
					contractReg.setStatus(rs.getInt("STATUS"));
					
					//
					contractRegs.add(contractReg);
				} catch (Exception e) {
					e.printStackTrace();
					FileLogger.log(e, LogType.ERROR);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		} finally {
			releaseConnection(conn, command, rs);	
		}
		return contractRegs;
	}

	
//	public static ArrayList<Transaction> getTransactionsToReward(String status, String type) {
//		
//		ArrayList<Transaction> transactions = new ArrayList<Transaction>();
//		Connection conn = null;
//		PreparedStatement command = null;
//		ResultSet rs = null;
//		try {
//			StringBuilder sql = new StringBuilder();
//			sql.append("SELECT * FROM TBL_TRANSACTIONS WHERE 1=1 ");
//			sql.append("AND TYPE   				=   ? ");
//			sql.append("AND STATUS  			=   ? ");
//			sql.append("AND DATE(CREATED_TIME)  =   DATE(NOW()) ");
//			sql.append("AND TRANSACTION_ID  NOT IN  (SELECT TRANSACTION_ID FROM TBL_MYPOINT_REWARDS) ");
//			sql.append("AND PRODUCT_ID 		    IN  (?)");
//					
//			conn = getConnection();
//			command = conn.prepareStatement(sql.toString());
//			command.setString(1, type);
//			command.setString(2, status);
//			command.setString(3, MainConfig.PRODUCT_ID);
//			command.execute();
//			
//			rs = command.executeQuery();
//			while (rs.next()) {
//				try {
//					Transaction trans	=	new Transaction();
//					//
//					trans.setTransactionId(rs.getString("TRANSACTION_ID"));
//					trans.setOrderId(rs.getString("ORDER_ID"));
//					trans.setRefer(rs.getString("REFER"));
//					trans.setAccountId(rs.getString("ACCOUNT_ID"));
//					trans.setPartnerId(rs.getString("PARTNER_ID"));
//					//
//					trans.setProviderId(rs.getString("PROVIDER_ID"));
//					trans.setProductId(rs.getString("PRODUCT_ID"));
//					trans.setType(rs.getString("TYPE"));
//					try {
//						trans.setTarget(rs.getString("TARGET"));
//					} catch (Exception e) {
//					}
//					trans.setAmount(rs.getLong("AMOUNT"));
//					trans.setQuantity(rs.getLong("QUANTITY"));
//					//
//					trans.setFix(rs.getDouble("FIX"));
//					trans.setRate(rs.getDouble("RATE"));
//					trans.setStatus(rs.getString("STATUS"));
//					try {
//						trans.setMessage(rs.getString("MESSAGE"));
//						trans.setReason(rs.getString("REASON"));
//					} catch (Exception e) {
//					}
//					//
//					trans.setQueryAmount(rs.getLong("QUERY_AMOUNT"));
//					trans.setPaymentAmount(rs.getLong("PAYMENT_AMOUNT"));
//					trans.setReverseAmount(rs.getLong("REVERSE_AMOUNT"));
//					trans.setPriority(rs.getInt("PRIORITY"));
//					trans.setReloadCount(rs.getInt("RELOAD_COUNT"));
//					trans.setReloadTime(rs.getTimestamp("RELOAD_TIME").getTime());
//					//
//					transactions.add(trans);
//				} catch (Exception e) {
//					e.printStackTrace();
//					FileLogger.log(e, LogType.ERROR);
//				}
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//			FileLogger.log(e, LogType.ERROR);
//		} finally {
//			releaseConnection(conn, command, rs);	
//		}
//		return transactions;
//	}
	
//	public static Transaction getTransactionById(String transactionId) {
//		
//		Connection conn = null;
//		Statement command = null;
//		ResultSet rs = null;
//		
//		Transaction transaction	=	new Transaction();
//		transaction.setStatus(Suggest.SYSTEM_BUSY);
//		try {
//			String sql = "SELECT * FROM TBL_TRANSACTIONS WHERE TRANSACTION_ID = '"+transactionId+"'";
//			conn = getConnection();
//			command = conn.prepareStatement(sql);
//			rs = command.executeQuery(sql);
//			if (rs.next()){				
//				transaction.setTransactionId(rs.getString("TRANSACTION_ID"));
//				transaction.setOrderId(rs.getString("ORDER_ID"));
//				transaction.setRefer(rs.getString("REFER"));
//				transaction.setAccountId(rs.getString("ACCOUNT_ID"));
//				transaction.setPartnerId(rs.getString("PARTNER_ID"));
//				//
//				transaction.setProviderId(rs.getString("PROVIDER_ID"));
//				transaction.setProductId(rs.getString("PRODUCT_ID"));
//				transaction.setType(rs.getString("TYPE"));
//				try {
//					transaction.setTarget(rs.getString("TARGET"));
//				} catch (Exception e) {
//				}
//				transaction.setAmount(rs.getLong("AMOUNT"));
//				transaction.setQuantity(rs.getLong("QUANTITY"));
//				//
//				transaction.setFix(rs.getDouble("FIX"));
//				transaction.setRate(rs.getDouble("RATE"));
//				transaction.setStatus(rs.getString("STATUS"));
//				//
//				transaction.setQueryAmount(rs.getLong("QUERY_AMOUNT"));
//				transaction.setPaymentAmount(rs.getLong("PAYMENT_AMOUNT"));
//				transaction.setReverseAmount(rs.getLong("REVERSE_AMOUNT"));
//				transaction.setReloadCount(rs.getInt("RELOAD_COUNT"));
//				transaction.setReloadTime(rs.getTimestamp("RELOAD_TIME").getTime());
//				//
//				transaction.setRetry(rs.getInt("RETRY"));
//			}
//			else
//				transaction.setStatus(Suggest.TRANSACTION_ID_INVALID);
//		} catch (Exception e) {
//			e.printStackTrace();
//			FileLogger.log(e.getStackTrace(), LogType.ERROR);
//		} finally {
//			releaseConnection(conn, command, rs);	
//		}
//		return transaction;
//	}
	
}
