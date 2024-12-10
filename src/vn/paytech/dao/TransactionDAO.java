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
import vn.paytech.entities.ExecutionProduct;
import vn.paytech.entities.Transaction;
import vn.paytech.utilities.FileLogger;

public class TransactionDAO extends BaseDAO{
	
	
	public static String resetTransaction(Transaction trans) {
		
		Connection conn = null;
		CallableStatement proc = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();
			//
			String sql = "UPDATE TBL_TRANSACTIONS SET RELOAD_COUNT = RELOAD_COUNT + 1, RELOAD_TIME = NOW() WHERE TRANSACTION_ID = '"+trans.getTransactionId()+"' AND STATUS = '"+trans.getStatus()+"'";
			stmt.addBatch(sql);
			System.out.println(">> SQL: " + sql);
			//
			int[] count = stmt.executeBatch();
			boolean execute	= true;
			for (int i = 0; i < count.length; i++) {
				if(count[i] <= 0) {execute = false; break;}
			}
			if(!execute){
				conn.rollback();
				result = Suggest.FAIL;
			}
			else{
				conn.commit();
				result	=	Suggest.SUCCESS;
			}
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.ERROR);
			try {
				if(conn != null) conn.rollback();
			} catch (Exception e2) {
				e2.printStackTrace();
				FileLogger.log(e2.getStackTrace(), LogType.ERROR);
			}
		} finally {
			releaseConnection(conn, proc, null);
		}
		return result;
	}
	
	public static ArrayList<Transaction> getTransactions(String status) {
		
		ArrayList<Transaction> transactions = new ArrayList<Transaction>();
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
			String sql = "SELECT * FROM TBL_TRANSACTIONS WHERE "+replace_status+" AND "+replace_count+" AND RELOAD_TIME <= DATE_SUB(current_timestamp, INTERVAL "+MainConfig.TIME_DELAY_PER_TRANSACTION+" SECOND) ORDER BY RELOAD_TIME ASC LIMIT " + MainConfig.MAX_TRANSACTION_LOAD;
			
			System.out.println(">> SQL: " + sql);
			
			conn = getConnection();
			command = conn.prepareStatement(sql);
			rs = command.executeQuery(sql);
			while (rs.next()) {
				try {
					Transaction trans	=	new Transaction();
					//
					trans.setTransactionId(rs.getString("TRANSACTION_ID"));
					trans.setOrderId(rs.getString("ORDER_ID"));
					trans.setRefer(rs.getString("REFER"));
					trans.setAccountId(rs.getString("ACCOUNT_ID"));
					trans.setPartnerId(rs.getString("PARTNER_ID"));
					//
					trans.setProviderId(rs.getString("PROVIDER_ID"));
					trans.setProductId(rs.getString("PRODUCT_ID"));
					trans.setType(rs.getString("TYPE"));
					try {
						trans.setTarget(rs.getString("TARGET"));
					} catch (Exception e) {
					}
					trans.setAmount(rs.getLong("AMOUNT"));
					trans.setQuantity(rs.getLong("QUANTITY"));
					//
					trans.setFix(rs.getDouble("FIX"));
					trans.setRate(rs.getDouble("RATE"));
					trans.setStatus(rs.getString("STATUS"));
					try {
						trans.setMessage(rs.getString("MESSAGE"));
						trans.setReason(rs.getString("REASON"));
					} catch (Exception e) {
					}
					//
					trans.setQueryAmount(rs.getLong("QUERY_AMOUNT"));
					trans.setPaymentAmount(rs.getLong("PAYMENT_AMOUNT"));
					trans.setReverseAmount(rs.getLong("REVERSE_AMOUNT"));
					trans.setPriority(rs.getInt("PRIORITY"));
					trans.setReloadCount(rs.getInt("RELOAD_COUNT"));
					trans.setRetry(rs.getInt("RETRY"));
					trans.setReloadTime(rs.getTimestamp("RELOAD_TIME").getTime());
					//
					transactions.add(trans);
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
		return transactions;
	}
	
	public static ArrayList<Transaction> getTransactionsToReward(String status, String type) {
		
		ArrayList<Transaction> transactions = new ArrayList<Transaction>();
		Connection conn = null;
		PreparedStatement command = null;
		ResultSet rs = null;
		try {
			StringBuilder sql = new StringBuilder();
			sql.append("SELECT * FROM TBL_TRANSACTIONS WHERE 1=1 ");
			sql.append("AND TYPE   				=   ? ");
			sql.append("AND STATUS  			=   ? ");
			sql.append("AND DATE(CREATED_TIME)  =   DATE(NOW()) ");
			sql.append("AND TRANSACTION_ID  NOT IN  (SELECT TRANSACTION_ID FROM TBL_MYPOINT_REWARDS) ");
			sql.append("AND PRODUCT_ID 		    IN  (?)");
					
			conn = getConnection();
			command = conn.prepareStatement(sql.toString());
			command.setString(1, type);
			command.setString(2, status);
			command.setString(3, MainConfig.PRODUCT_ID);
			command.execute();
			
			rs = command.executeQuery();
			while (rs.next()) {
				try {
					Transaction trans	=	new Transaction();
					//
					trans.setTransactionId(rs.getString("TRANSACTION_ID"));
					trans.setOrderId(rs.getString("ORDER_ID"));
					trans.setRefer(rs.getString("REFER"));
					trans.setAccountId(rs.getString("ACCOUNT_ID"));
					trans.setPartnerId(rs.getString("PARTNER_ID"));
					//
					trans.setProviderId(rs.getString("PROVIDER_ID"));
					trans.setProductId(rs.getString("PRODUCT_ID"));
					trans.setType(rs.getString("TYPE"));
					try {
						trans.setTarget(rs.getString("TARGET"));
					} catch (Exception e) {
					}
					trans.setAmount(rs.getLong("AMOUNT"));
					trans.setQuantity(rs.getLong("QUANTITY"));
					//
					trans.setFix(rs.getDouble("FIX"));
					trans.setRate(rs.getDouble("RATE"));
					trans.setStatus(rs.getString("STATUS"));
					try {
						trans.setMessage(rs.getString("MESSAGE"));
						trans.setReason(rs.getString("REASON"));
					} catch (Exception e) {
					}
					//
					trans.setQueryAmount(rs.getLong("QUERY_AMOUNT"));
					trans.setPaymentAmount(rs.getLong("PAYMENT_AMOUNT"));
					trans.setReverseAmount(rs.getLong("REVERSE_AMOUNT"));
					trans.setPriority(rs.getInt("PRIORITY"));
					trans.setReloadCount(rs.getInt("RELOAD_COUNT"));
					trans.setReloadTime(rs.getTimestamp("RELOAD_TIME").getTime());
					//
					transactions.add(trans);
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
		return transactions;
	}
	
	public static Transaction getTransactionById(String transactionId) {
		
		Connection conn = null;
		Statement command = null;
		ResultSet rs = null;
		
		Transaction transaction	=	new Transaction();
		transaction.setStatus(Suggest.SYSTEM_BUSY);
		try {
			String sql = "SELECT * FROM TBL_TRANSACTIONS WHERE TRANSACTION_ID = '"+transactionId+"'";
			conn = getConnection();
			command = conn.prepareStatement(sql);
			rs = command.executeQuery(sql);
			if (rs.next()){				
				transaction.setTransactionId(rs.getString("TRANSACTION_ID"));
				transaction.setOrderId(rs.getString("ORDER_ID"));
				transaction.setRefer(rs.getString("REFER"));
				transaction.setAccountId(rs.getString("ACCOUNT_ID"));
				transaction.setPartnerId(rs.getString("PARTNER_ID"));
				//
				transaction.setProviderId(rs.getString("PROVIDER_ID"));
				transaction.setProductId(rs.getString("PRODUCT_ID"));
				transaction.setType(rs.getString("TYPE"));
				try {
					transaction.setTarget(rs.getString("TARGET"));
				} catch (Exception e) {
				}
				transaction.setAmount(rs.getLong("AMOUNT"));
				transaction.setQuantity(rs.getLong("QUANTITY"));
				//
				transaction.setFix(rs.getDouble("FIX"));
				transaction.setRate(rs.getDouble("RATE"));
				transaction.setStatus(rs.getString("STATUS"));
				//
				transaction.setQueryAmount(rs.getLong("QUERY_AMOUNT"));
				transaction.setPaymentAmount(rs.getLong("PAYMENT_AMOUNT"));
				transaction.setReverseAmount(rs.getLong("REVERSE_AMOUNT"));
				transaction.setReloadCount(rs.getInt("RELOAD_COUNT"));
				transaction.setReloadTime(rs.getTimestamp("RELOAD_TIME").getTime());
				//
				transaction.setRetry(rs.getInt("RETRY"));
			}
			else
				transaction.setStatus(Suggest.TRANSACTION_ID_INVALID);
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.ERROR);
		} finally {
			releaseConnection(conn, command, rs);	
		}
		return transaction;
	}
	
public static ExecutionProduct getExecutionProduct(String transactionId) {
		
		Connection conn = null;
		Statement command = null;
		ResultSet rs = null;
		
		ExecutionProduct transaction	=	new ExecutionProduct();
		transaction.setStatus(Suggest.SYSTEM_BUSY);
		try {
			String sql = "SELECT * FROM TBL_EXECUTION_PRODUCTS WHERE TRANSACTION_ID = '"+transactionId+"' AND TYPE ='VOID' AND STATUS ='PEN' ORDER BY CREATED_TIME DESC LIMIT 1";
			conn = getConnection();
			command = conn.prepareStatement(sql);
			rs = command.executeQuery(sql);
			if (rs.next()){				
				transaction.setTransactionId(rs.getString("TRANSACTION_ID"));
				transaction.setRequestId(rs.getString("REQUEST_ID"));
			}
			else
				transaction.setStatus(Suggest.TRANSACTION_ID_INVALID);
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.ERROR);
		} finally {
			releaseConnection(conn, command, rs);	
		}
		return transaction;
	}
	
}
