package vn.paytech.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.config.MainConfig;
import vn.paytech.database.mysql.BaseDAO;
import vn.paytech.entities.ContractReg;
import vn.paytech.entities.ExecutionPayment;
import vn.paytech.entities.OrderPayment;
import vn.paytech.entities.PaymentAuto;
import vn.paytech.utilities.FileLogger;

public class ContractDAO extends BaseDAO{
	
	
	public static ArrayList<PaymentAuto> getPartnerPayments() {
		
		ArrayList<PaymentAuto> paymentAutos = new ArrayList<PaymentAuto>();
		Connection conn = null;
		Statement command = null;
		ResultSet rs = null;
		try {
//			String replace_status = "", replace_count = "";
//			if(status.equalsIgnoreCase("REQ")) {
//				replace_status 	= "STATUS = 'REQ'";
//				replace_count 	= "RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_REQ_PROCESS;
//			}
//			else if(status.equalsIgnoreCase("RCK")) {
//				replace_status 	= "STATUS = 'RCK'";
//				replace_count 	= "RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_RCK_PROCESS;
//			}
//			else if(status.equalsIgnoreCase("RYT")) {
//				replace_status 	= "STATUS = 'RYT'";
//				replace_count 	= "RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_RYT_PROCESS;
//			}
//			else if(status.equalsIgnoreCase("REV")) {
//				replace_status 	= "STATUS = 'REV'";
//				replace_count 	= "RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_REV_PROCESS;
//			}
//			else if(status.equalsIgnoreCase("VOC")) {
//				replace_status 	= "STATUS = 'VOC'";
//				replace_count 	= "RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_VOC_PROCESS;
//			}
			
			String sql = "WITH RankedRecords AS (" + 
					"    SELECT " + 
					"        A.PARTNER_ID, A.ACCOUNT_ID, A.CONFIG_ID, A.SERVICE_TYPE, A.PRODUCT_TYPE, A.PRIORITY, A.TRANSFER_FLAG, A.EMAIL, " + 
					"        B.CONFIG_NAME, B.CYCLE_TYPE, B.DAY_OF_WEEK, B.DAY_OF_MONTH, B.START_TIME, " + 
					"        ROW_NUMBER() OVER (PARTITION BY A.ACCOUNT_ID ORDER BY A.PRIORITY DESC) AS RowNum " + 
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
					paymentAuto.setAccountId(rs.getString("ACCOUNT_ID"));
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
	
	
	public static ArrayList<ContractReg> getContractRegs(String accountId) {
		
		ArrayList<ContractReg> contractRegs = new ArrayList<ContractReg>();
		Connection conn = null;
		Statement command = null;
		ResultSet rs = null;
		try {
			String sql = "SELECT A.*, B.TYPE CONTRACT_TYPE, B.ISSUER_ID, B.PRODUCT_ID, B.`STATUS` CONTRACT_STATUS\r\n" + 
						"	FROM TBL_CONTRACT_REGS A\r\n" + 
						"		LEFT JOIN TBL_CONTRACTS B ON B.CONTRACT_ID = A.CONTRACT_ID\r\n" + 
						"	WHERE\r\n" + 
						"		A.ACCOUNT_ID = '"+accountId+"' AND\r\n" + 
						"		A.STATUS = 'APP' AND\r\n" + 
						"		A.ACTIVE = 1";
			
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
					contractReg.setStatus(rs.getString("STATUS"));
					
					try {
						contractReg.setIssuerId(rs.getString("ISSUER_ID"));
					} catch (Exception e) {}
					try {
						contractReg.setProductId(rs.getString("PRODUCT_ID"));
					} catch (Exception e) {
					}
					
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
	
	public static String insert(OrderPayment order) {

		Connection conn = null;
		CallableStatement proc = null;
		String result = Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if (conn == null)
				return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();

			stmt.addBatch(
					"INSERT INTO TBL_ORDER_PAYMENTS (ORDER_ID, PARTNER_ID, ACCOUNT_ID, CONFIG_ID, STATUS, REASON) VALUES('"
							+ order.getOrderId() + "', '" + order.getPartnerId() + "', '" + order.getAccountId() + "', "
							+ order.getConfigId() + ", '" + order.getStatus() + "', '" + order.getReason() +"')");

			int[] count = stmt.executeBatch();
			boolean execute = true;
			for (int i = 0; i < count.length; i++) {
				if (count[i] <= 0) {
					execute = false;
					break;
				}
			}
			if (!execute) {
				conn.rollback();
				result = Suggest.FAIL;
			} else {
				conn.commit();
				result = Suggest.SUCCESS;
			}
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.ERROR);
			if (e.getMessage().contains("Duplicate entry"))
				result = Suggest.ORDER_ID_OR_TRANSACTION_ID_DUPLICATED;
			else
				result = Suggest.PENDING;
			try {
				if (conn != null)
					conn.rollback();
			} catch (Exception e2) {
				e2.printStackTrace();
				FileLogger.log(e2.getStackTrace(), LogType.ERROR);
			}
		} finally {
			releaseConnection(conn, proc, null);
		}
		return result;
	}
	
	public static String updateOrderPayment(OrderPayment exec) {
		
		Connection conn = null;
		CallableStatement proc = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();
			String sql = "";
			//
			
//			if(exec.getOrderStatus().equalsIgnoreCase("REA") == true && exec.getStatus().equalsIgnoreCase("REQ") == true) {
//				sql = "UPDATE TBL_ORDER_PAYMENTS SET STATUS = '"+exec.getStatus()+"', RELOAD_COUNT = 0, RELOAD_TIME = NOW() WHERE ORDER_ID = '"+exec.getOrderId()+"' AND STATUS = '"+exec.getOldStatus()+"'";
//				stmt.addBatch(sql);
//			}else {
//				sql = "UPDATE TBL_ORDER_PAYMENTS SET RELOAD_COUNT = RELOAD_COUNT + 1, RELOAD_TIME = NOW() WHERE ORDER_ID = '"+exec.getOrderId()+"' AND STATUS = '"+exec.getOldStatus()+"'";
//				stmt.addBatch(sql);
//			}
			
			sql = "UPDATE TBL_ORDER_PAYMENTS SET STATUS = '"+exec.getStatus()+"', RELOAD_COUNT = RELOAD_COUNT + 1, RELOAD_TIME = NOW() WHERE ORDER_ID = '"+exec.getOrderId()+"' AND STATUS = '"+exec.getOldStatus()+"'";
			System.out.println("sql: "+ sql);
			stmt.addBatch(sql);
			
			
			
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
	
	public static ArrayList<OrderPayment> getOrderPayments(String status) {
		
		ArrayList<OrderPayment> orderPayments = new ArrayList<OrderPayment>();
		Connection conn 	= null;
		Statement command 	= null;
		ResultSet rs 		= null;
		try {
			String statusPayment = "";
			if(status.equalsIgnoreCase("REQ")) {
				statusPayment 	= "A.`STATUS` IN ('NEW', 'REQ')";
			}
			else if(status.equalsIgnoreCase("REA")) {
				statusPayment 	= "A.`STATUS` = 'REA'";
			}
			else if(status.equalsIgnoreCase("APP")) {
				statusPayment 	= "A.`STATUS` = 'APP'";
			}
			
			String sql = "SELECT A.*, B.`STATUS` ORDER_STATUS, B.QUERY_AMOUNT, B.PAYMENT_AMOUNT, B.TOTAL_AMOUNT FROM \r\n" + 
							"`TBL_ORDER_PAYMENTS` A\r\n" + 
							"LEFT JOIN TBL_ORDERS B ON A.ORDER_ID = B.ORDER_ID\r\n" + 
							"WHERE "+statusPayment+" ORDER BY A.CREATED_TIME ASC";
			
			System.out.println("getOrderPayments: "+ sql);
			conn = getConnection();
			command = conn.prepareStatement(sql);
			rs = command.executeQuery(sql);
			while (rs.next()) {
				try {
					OrderPayment orderPayment	=	new OrderPayment();
					//
					orderPayment.setOrderId(rs.getString("ORDER_ID"));
					orderPayment.setPartnerId(rs.getString("PARTNER_ID"));
					orderPayment.setAccountId(rs.getString("ACCOUNT_ID"));
					orderPayment.setConfigId(rs.getInt("CONFIG_ID"));
					orderPayment.setStatus(rs.getString("STATUS"));
					orderPayment.setReloadCount(rs.getInt("RELOAD_COUNT"));
					orderPayment.setReloadCount(rs.getInt("RELOAD_COUNT"));
					orderPayment.setReloadTime(rs.getDate("RELOAD_TIME"));					
					orderPayment.setSendMail(rs.getInt("SEND_MAIL"));
					
					orderPayment.setOrderStatus(rs.getString("ORDER_STATUS"));
					orderPayment.setQueryAmount(rs.getLong("QUERY_AMOUNT"));
					orderPayment.setPaymentAmount(rs.getLong("PAYMENT_AMOUNT"));
					orderPayment.setTotalAmount(rs.getLong("TOTAL_AMOUNT"));
					//
					orderPayments.add(orderPayment);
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
		return orderPayments;
	}
	
}
