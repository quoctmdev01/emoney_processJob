package vn.paytech.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Time;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.config.MainConfig;
import vn.paytech.database.mysql.BaseDAO;
import vn.paytech.entities.ContractReg;
import vn.paytech.entities.ExecContractReg;
import vn.paytech.entities.ExecPaymentAuto;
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
			
//			String sql = "WITH RankedRecords AS (" + 
//					"    SELECT " + 
//					"        A.ID, A.ACCOUNT_ID, A.PARTNER_ID, A.CONFIG_ID, A.SERVICE_TYPE, A.PRODUCT_TYPE, A.PRIORITY, A.SCAN_STATUS, A.SCAN_REASON, A.LAST_RUN_TIME, A.NEXT_RUN_TIME, A.TRANSFER_FLAG, A.EMAIL_TO, A.EMAIL_CC, A.EMAIL_BCC, " + 
//					"        B.CONFIG_NAME, B.CYCLE_TYPE, B.DAY_OF_WEEK, B.DAY_OF_MONTH, B.START_TIME, B.CONFIRM_TIME, B.CONFIRM_WEEK_DAY, B.CONFIRM_MONTH_DAY, " + 
//					"        ROW_NUMBER() OVER (PARTITION BY A.ACCOUNT_ID ORDER BY A.PRIORITY DESC) AS RowNum " + 
//					"    FROM " + 
//					"        TBL_TEMPLATE_MAPPINGS A " + 
//					"    LEFT JOIN " + 
//					"        TBL_TEMPLATE_CONFIGS B ON B.CONFIG_ID = A.CONFIG_ID " + 
//					"    WHERE " + 
//					"        A.ACTIVE = 1 AND " + 
//					"        B.ACTIVE = 1 AND " + 
//					"        A.SERVICE_TYPE = 'PAYMENT' " + 
//					")" + 
//					"SELECT * " + 
//					"FROM RankedRecords " + 
//					"WHERE RowNum = 1 " + 
//					"ORDER BY PRIORITY DESC";
			
			String sql = "WITH RankedRecords AS (" + 
					"    SELECT " + 
					"        A.ID, A.ACCOUNT_ID, A.PARTNER_ID, A.CONFIG_ID, A.SERVICE_TYPE, A.PRODUCT_TYPE, A.PRIORITY, A.SCAN_STATUS, A.SCAN_REASON, A.LAST_RUN_TIME, A.NEXT_RUN_TIME, A.TRANSFER_FLAG, A.EMAIL_TO, A.EMAIL_CC, A.EMAIL_BCC, " + 
					"        B.CONFIG_NAME, B.CYCLE_TYPE, B.DAY_OF_WEEK, B.DAY_OF_MONTH, B.READY_TIME,B.START_TIME, B.CONFIRM_TIME, B.CONFIRM_WEEK_DAY, B.CONFIRM_MONTH_DAY, C.LEADER, C.MANAGER, B.END_TIME, B.BILL_TIME, B.RECON_TIME," + 
					"        ROW_NUMBER() OVER (PARTITION BY A.ACCOUNT_ID ORDER BY A.PRIORITY DESC) AS RowNum " + 
					"    FROM " + 
					"        TBL_TEMPLATE_MAPPINGS A " + 
					"    INNER JOIN TBL_TEMPLATE_CONFIGS B ON B.CONFIG_ID = A.CONFIG_ID " + 
					"    INNER JOIN TBL_ACCOUNTS C ON C.ACCOUNT_ID = A.ACCOUNT_ID " + 
					"    WHERE " + 
					"        A.ACTIVE = 1 AND " + 
					"        B.ACTIVE = 1 AND " + 
					"        C.ACTIVE = 1 AND " + 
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
					
					paymentAuto.setMappingId(rs.getInt("ID"));
					paymentAuto.setAccountId(rs.getString("ACCOUNT_ID"));
					paymentAuto.setPartnerId(rs.getString("PARTNER_ID"));
					paymentAuto.setConfigId(rs.getInt("CONFIG_ID"));					
					paymentAuto.setServiceType(rs.getString("SERVICE_TYPE"));
					paymentAuto.setProductType(rs.getString("PRODUCT_TYPE"));
					paymentAuto.setPriority(rs.getInt("PRIORITY"));
					paymentAuto.setScanStatus(rs.getString("SCAN_STATUS"));
					paymentAuto.setScanReason(rs.getString("SCAN_REASON"));
					paymentAuto.setLastRunTime(rs.getDate("LAST_RUN_TIME"));
					paymentAuto.setNextRunTime(rs.getDate("NEXT_RUN_TIME"));					
					paymentAuto.setTransferFlag(rs.getInt("TRANSFER_FLAG"));					
					paymentAuto.setConfigName(rs.getString("CONFIG_NAME"));
					paymentAuto.setCycleType(rs.getString("CYCLE_TYPE"));
					paymentAuto.setLeader(rs.getString("LEADER"));
					paymentAuto.setManager(rs.getString("MANAGER"));
					
					String dayOfWeekStr = rs.getString("DAY_OF_WEEK");
					// Kiểm tra nếu giá trị không null và hợp lệ
					if (dayOfWeekStr != null && !dayOfWeekStr.isEmpty()) {
					    try {
					        // Chuyển chuỗi thành DayOfWeek (chuỗi phải là MONDAY, TUESDAY, ...)
					        DayOfWeek dayOfWeek = DayOfWeek.valueOf(dayOfWeekStr.toUpperCase());
					        paymentAuto.setDayOfWeek(dayOfWeek);
					    } catch (IllegalArgumentException e) {
					        System.err.println("Invalid dayOfWeekStr: " + dayOfWeekStr);
					    }
					}
					
					String confirmWeekDayStr = rs.getString("CONFIRM_WEEK_DAY");
					// Kiểm tra nếu giá trị không null và hợp lệ
					if (confirmWeekDayStr != null && !confirmWeekDayStr.isEmpty()) {
					    try {
					        // Chuyển chuỗi thành DayOfWeek (chuỗi phải là MONDAY, TUESDAY, ...)
					        DayOfWeek confirmWeekDay = DayOfWeek.valueOf(confirmWeekDayStr.toUpperCase());
					        paymentAuto.setConfirmWeekDay(confirmWeekDay);
					    } catch (IllegalArgumentException e) {
					        System.err.println("Invalid confirmWeekDayStr: " + confirmWeekDayStr);
					    }
					}
					
					try {
						paymentAuto.setDayOfMonth(rs.getInt("DAY_OF_MONTH"));
					} catch (Exception e) {}
					try {
						paymentAuto.setConfirmMonthDay(rs.getInt("CONFIRM_MONTH_DAY"));
					} catch (Exception e) {}
					
					Time startTime1 	= 	rs.getTime("START_TIME");
					if (startTime1 != null) {
					    LocalTime startTime = startTime1.toLocalTime();
					    paymentAuto.setStartTime(startTime);
					}
					
					Time confirmTime 	= 	rs.getTime("CONFIRM_TIME");
					if (confirmTime != null) {
					    LocalTime startConfirmTime 	= 	confirmTime.toLocalTime();
					    paymentAuto.setConfirmTime(startConfirmTime);
					}
					
					Time endTime 	= 	rs.getTime("END_TIME");
					if (endTime != null) {
					    LocalTime endTimeLocalTime 	= 	endTime.toLocalTime();
					    paymentAuto.setEndTime(endTimeLocalTime);
					}
					
					try {
						 paymentAuto.setBillTime(rs.getTime("BILL_TIME"));
					} catch (Exception e) {
					}
					try {
						paymentAuto.setReconTime(rs.getTime("RECON_TIME"));
					} catch (Exception e) {
					}
					
					Time readyTime 	= 	rs.getTime("READY_TIME");
					if (readyTime != null) {
					    LocalTime readyTimeLocalTime = readyTime.toLocalTime();
					    paymentAuto.setReadyTime(readyTimeLocalTime);
					}
					
					
					try {
						paymentAuto.setEmailTo(rs.getString("EMAIL_TO"));
					} catch (Exception e) {}
					try {
						paymentAuto.setEmailCC(rs.getString("EMAIL_CC"));
					} catch (Exception e) {}
					try {
						paymentAuto.setEmailBCC(rs.getString("EMAIL_BCC"));
					} catch (Exception e) {}
					
					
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
		PreparedStatement command = null;
		ResultSet rs = null;
		try {
			// Bổ sung ORDER BY để sắp xếp theo độ ưu tiên giảm dần và thời gian tạo tăng dần
			String sql = "SELECT A.*, B.TYPE CONTRACT_TYPE, B.ISSUER_ID, B.PRODUCT_ID, B.`STATUS` CONTRACT_STATUS\r\n" + 
					"	FROM TBL_CONTRACT_REGS A\r\n" + 
					"		INNER JOIN TBL_CONTRACTS B ON B.CONTRACT_ID = A.CONTRACT_ID\r\n" + 
					"	WHERE\r\n" + 						
					"		A.STATUS = 'APP' AND\r\n" + 
					"		A.ACCOUNT_ID = ? AND\r\n" +  
					"		A.ACTIVE = 1 AND\r\n" +
					"		A.SCAN_STATUS = 'NEW'\r\n" +
					"	ORDER BY A.PRIORITY DESC, A.CREATED_TIME ASC"; 
			
			conn = getConnection();
			command = conn.prepareStatement(sql);
			command.setString(1, accountId);
			
			rs = command.executeQuery();
			while (rs.next()) {
				try {
					ContractReg contractReg	=	new ContractReg();
					//
					contractReg.setFollowId(rs.getString("FOLLOW_ID"));
					contractReg.setContractId(rs.getString("CONTRACT_ID"));
					contractReg.setAccountId(rs.getString("ACCOUNT_ID"));
					contractReg.setType(rs.getInt("TYPE"));
					contractReg.setStatus(rs.getString("STATUS"));
					contractReg.setScanStatus(rs.getString("SCAN_STATUS"));
					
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
	
	public static String insertOrderPayment(ExecPaymentAuto execPaymentAutos) {

		Connection conn = null;
		CallableStatement proc = null;
		String result = Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			
			OrderPayment orderPayment = execPaymentAutos.getOrderPayment();
			//OrderBatch orderBatch = execPaymentAutos.getOrderBatch();
			if (conn == null)
				return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();

			stmt.addBatch("INSERT INTO TBL_ORDER_PAYMENTS (ORDER_ID, PARTNER_ID, ACCOUNT_ID, STATUS, REASON, LEADER, MANAGER, BATCH_ID) VALUES('"
							+ orderPayment.getOrderId() + "', '" + orderPayment.getPartnerId() + "', '" + orderPayment.getAccountId() + "', "
							+" '" + orderPayment.getStatus() + "', '" + orderPayment.getReason() +"', '" + orderPayment.getLeader() +"', '" + orderPayment.getManager() +"', '"+orderPayment.getBatchId()+"')");
			
			//stmt.addBatch("UPDATE TBL_TEMPLATE_MAPPINGS SET SCAN_STATUS = 'PRC', SCAN_REASON = 'Đang xử lý', LAST_RUN_TIME = NOW() WHERE ID = "+orderPayment.getMappingId());
//			stmt.addBatch(
//		            "INSERT INTO TBL_ORDER_BATCHES " +
//		            "(BATCH_ID, BATCH_TYPE, BILL_STATUS, START_BILL_TIME, BILL_COUNT, " +
//		            " RECON_STATUS, START_RECON_TIME, RECON_COUNT, " +
//		            " ACCOUNT_ID, LEADER, MANAGER, PARTNER_ID) " +
//		            "VALUES ('"
//		            + orderBatch.getBatchId()   + "', '"
//		            + orderBatch.getBatchType() + "', '"
//		            + orderBatch.getBillStatus()+ "', '"
//		            + orderBatch.getStartBillTime()  + "', "
//		            + orderBatch.getBillCount() + ", '"
//		            + orderBatch.getReconStatus()+ "', '"
//		            + orderBatch.getStartReconTime()  + "', "
//		            + orderBatch.getRecontCount()+ ", '"
//		            + orderBatch.getAcountId()  + "', '"
//		            + orderBatch.getLeader()    + "', '"
//		            + orderBatch.getManager()   + "', '"
//		            + orderBatch.getPartnerId() + "')"
//		        );
			
			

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
			if(exec.getStatus().equalsIgnoreCase("SUC") || exec.getStatus().equalsIgnoreCase("REJ") || exec.getStatus().equalsIgnoreCase("FAI")) {
				
//				sql = "UPDATE TBL_ORDER_PAYMENTS SET STATUS = '"+exec.getStatus()+"', REASON = '"+exec.getReason()+"', RELOAD_COUNT = 0, UPDATED_TIME = NOW() WHERE ORDER_ID = '"+exec.getOrderId()+"' AND STATUS = '"+exec.getOldStatus()+"'";
				
				stmt.addBatch("UPDATE TBL_ORDER_PAYMENTS SET STATUS = '"+exec.getStatus()+"', REASON = '"+exec.getReason()+"', RELOAD_COUNT = 0, UPDATED_TIME = NOW() WHERE ORDER_ID = '"+exec.getOrderId()+"' AND STATUS = '"+exec.getOldStatus()+"'");
				System.out.println(">> UPD TBL_ORDER_PAYMENTS: "+ exec.getOrderId() +" ["+"UPDATE TBL_ORDER_PAYMENTS SET STATUS = '"+exec.getStatus()+"', REASON = '"+exec.getReason()+"', RELOAD_COUNT = 0, UPDATED_TIME = NOW() WHERE ORDER_ID = '"+exec.getOrderId()+"' AND STATUS = '"+exec.getOldStatus()+"'"+"]");
				
				//stmt.addBatch("UPDATE TBL_TEMPLATE_MAPPINGS SET SCAN_STATUS = 'SUC', SCAN_REASON = 'Hoàn thành', LAST_RUN_TIME = NOW() WHERE ID = "+exec.getMappingId() + " AND SCAN_STATUS = 'PRC'");
				//System.out.println(">> UPD TBL_TEMPLATE_MAPPINGS: "+ exec.getOrderId() +" ["+"UPDATE TBL_TEMPLATE_MAPPINGS SET SCAN_STATUS = 'SUC', SCAN_REASON = 'Hoàn thành', LAST_RUN_TIME = NOW() WHERE ID = "+exec.getMappingId() + " AND SCAN_STATUS = 'PRC'"+"]");
				
				if(exec.isUpdateContractReg()) {
					stmt.addBatch("UPDATE TBL_CONTRACT_REGS A JOIN TBL_CONTRACT_BILLING_JOBS B ON A.CONTRACT_ID = B.CONTRACT_ID AND A.ACCOUNT_ID = B.ACCOUNT_ID SET A.SCAN_STATUS = 'SUC', A.UPDATED_TIME = now() WHERE B.ORDER_ID = '"+exec.getOrderId()+"' AND A.SCAN_STATUS = 'PRC';");
					System.out.println(">> UPD TBL_TEMPLATE_MAPPINGS: "+ exec.getOrderId() +" ["+"UPDATE TBL_CONTRACT_REGS A JOIN TBL_CONTRACT_BILLING_JOBS B ON A.CONTRACT_ID = B.CONTRACT_ID AND A.ACCOUNT_ID = B.ACCOUNT_ID SET A.SCAN_STATUS = 'SUC', A.UPDATED_TIME = now() WHERE B.ORDER_ID = '"+exec.getOrderId()+"' AND A.SCAN_STATUS = 'PRC'"+"]");

				}
						
				
			}
			else if(exec.getStatus().equalsIgnoreCase("REA")) {
				
//				sql = "UPDATE TBL_ORDER_PAYMENTS SET STATUS = '"+exec.getStatus()+"', REASON = '"+exec.getReason()+"', RELOAD_COUNT = 0, UPDATED_TIME = NOW() WHERE ORDER_ID = '"+exec.getOrderId()+"' AND STATUS = '"+exec.getOldStatus()+"'";
				
				stmt.addBatch("UPDATE TBL_ORDER_PAYMENTS SET STATUS = '"+exec.getStatus()+"', REASON = '"+exec.getReason()+"', RELOAD_COUNT = 0, UPDATED_TIME = NOW() WHERE ORDER_ID = '"+exec.getOrderId()+"' AND STATUS = '"+exec.getOldStatus()+"'");
				System.out.println(">> UPD TBL_ORDER_PAYMENTS: "+ exec.getOrderId() +" ["+"UPDATE TBL_ORDER_PAYMENTS SET STATUS = '"+exec.getStatus()+"', REASON = '"+exec.getReason()+"', RELOAD_COUNT = 0, UPDATED_TIME = NOW() WHERE ORDER_ID = '"+exec.getOrderId()+"' AND STATUS = '"+exec.getOldStatus()+"'"+"]");
				
			}
			else if(exec.getStatus().equalsIgnoreCase("FINISH")) {

//				stmt.addBatch("UPDATE TBL_ORDER_PAYMENTS SET STATUS = 'SUC', REASON = '"+exec.getReason()+"', RELOAD_COUNT = 0, UPDATED_TIME = NOW() WHERE ORDER_ID = '"+exec.getOrderId()+"' AND STATUS = '"+exec.getOldStatus()+"'");
//				System.out.println(">> UPD TBL_ORDER_PAYMENTS: "+ exec.getOrderId() +" ["+"UPDATE TBL_ORDER_PAYMENTS SET STATUS = '"+exec.getStatus()+"', REASON = '"+exec.getReason()+"', RELOAD_COUNT = 0, UPDATED_TIME = NOW() WHERE ORDER_ID = '"+exec.getOrderId()+"' AND STATUS = '"+exec.getOldStatus()+"'"+"]");
				
				stmt.addBatch("UPDATE TBL_ORDER_BATCHES SET STATUS = 'SUC', REASON ='"+exec.getReason()+"'   WHERE BATCH_ID = '"+exec.getBatchId()+"' AND STATUS = 'PRC'");

				//stmt.addBatch("UPDATE TBL_TEMPLATE_MAPPINGS SET SCAN_STATUS = 'SUC', SCAN_REASON = 'Hoàn thành', LAST_RUN_TIME = NOW() WHERE ID = "+ + " AND SCAN_STATUS = 'REC'");
				
//				if(exec.isUpdateContractReg()) {
//					stmt.addBatch("UPDATE TBL_CONTRACT_REGS A JOIN TBL_CONTRACT_BILLING_JOBS B ON A.CONTRACT_ID = B.CONTRACT_ID AND A.ACCOUNT_ID = B.ACCOUNT_ID SET A.SCAN_STATUS = 'SUC', A.UPDATED_TIME = now() WHERE B.ORDER_ID = '"+exec.getOrderId()+"' AND A.SCAN_STATUS = 'PRC';");
//					System.out.println(">> UPD TBL_TEMPLATE_MAPPINGS: "+ exec.getOrderId() +" ["+"UPDATE TBL_CONTRACT_REGS A JOIN TBL_CONTRACT_BILLING_JOBS B ON A.CONTRACT_ID = B.CONTRACT_ID AND A.ACCOUNT_ID = B.ACCOUNT_ID SET A.SCAN_STATUS = 'SUC', A.UPDATED_TIME = now() WHERE B.ORDER_ID = '"+exec.getOrderId()+"' AND A.SCAN_STATUS = 'PRC'"+"]");
//
//				}
				
				
			}
			else {
//				sql = "UPDATE TBL_ORDER_PAYMENTS SET STATUS = '"+exec.getStatus()+"', REASON = '"+exec.getReason()+"', RELOAD_COUNT = RELOAD_COUNT + 1, RELOAD_TIME = NOW() WHERE ORDER_ID = '"+exec.getOrderId()+"' AND STATUS = '"+exec.getOldStatus()+"'";
				
				stmt.addBatch("UPDATE TBL_ORDER_PAYMENTS SET STATUS = '"+exec.getStatus()+"', REASON = '"+exec.getReason()+"', RELOAD_COUNT = RELOAD_COUNT + 1, RELOAD_TIME = NOW() WHERE ORDER_ID = '"+exec.getOrderId()+"' AND STATUS = '"+exec.getOldStatus()+"'");
				System.out.println(">> UPD TBL_ORDER_PAYMENTS: "+ exec.getOrderId() +" ["+"UPDATE TBL_ORDER_PAYMENTS SET STATUS = '"+exec.getStatus()+"', REASON = '"+exec.getReason()+"', RELOAD_COUNT = RELOAD_COUNT + 1, RELOAD_TIME = NOW() WHERE ORDER_ID = '"+exec.getOrderId()+"' AND STATUS = '"+exec.getOldStatus()+"'"+"]");
				
			}			
			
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
	
	public static String updateStatusJob(PaymentAuto exec) {
		
		Connection conn = null;
		CallableStatement proc = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();
			String sql = "";
			
			if(
				(exec.getScanStatus().equalsIgnoreCase("NEW") == true && exec.getOldScanStatus().equalsIgnoreCase("SUC") == true)					
			) {
				stmt.addBatch("UPDATE TBL_TEMPLATE_MAPPINGS SET SCAN_STATUS = '"+exec.getScanStatus()+"', SCAN_REASON = '"+exec.getScanReason()+"' WHERE ID = "+exec.getMappingId() + " AND SCAN_STATUS = '"+exec.getOldScanStatus()+"'");
				stmt.addBatch("UPDATE TBL_CONTRACT_REGS SET SCAN_STATUS = 'NEW', UPDATED_TIME = NOW() WHERE ACCOUNT_ID  = '"+exec.getAccountId()+"' AND SCAN_STATUS = 'SUC'");
			}else{
				stmt.addBatch("UPDATE TBL_TEMPLATE_MAPPINGS SET SCAN_STATUS = '"+exec.getScanStatus()+"', SCAN_REASON = '"+exec.getScanReason()+"', LAST_RUN_TIME = NOW() WHERE ID = "+exec.getMappingId() + " AND SCAN_STATUS = '"+exec.getOldScanStatus()+"'");
				
				stmt.addBatch("UPDATE TBL_CONTRACT_REGS SET SCAN_STATUS = 'NEW', UPDATED_TIME = NOW() WHERE ACCOUNT_ID  = '"+exec.getAccountId()+"' AND SCAN_STATUS = 'SUC'");
			}
			
			FileLogger.log(">> updateStatusJob: ["+sql+"]", LogType.AUTOPAYMENT);
				
			//stmt.addBatch(sql);
			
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
							"WHERE "+statusPayment+" ORDER BY A.PRIORITY ASC, A.CREATED_TIME ASC";
			
			 System.out.println("getOrderPayments -> status: "+status + " | sql: "+ sql);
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
					//orderPayment.setMappingId(rs.getInt("MAPPING_ID"));
					//orderPayment.setConfigId(rs.getInt("CONFIG_ID"));
					orderPayment.setStatus(rs.getString("STATUS"));
					orderPayment.setReloadCount(rs.getInt("RELOAD_COUNT"));
					orderPayment.setReloadTime(rs.getDate("RELOAD_TIME"));		
					
					orderPayment.setBillStatus(rs.getString("BILL_STATUS"));
					orderPayment.setBillTime(rs.getDate("BILL_TIME"));
					orderPayment.setBillCount(rs.getInt("BILL_COUNT"));
					
					orderPayment.setReconStatus(rs.getString("RECON_STATUS"));
					orderPayment.setReconTime(rs.getDate("RECON_TIME"));
					orderPayment.setReconCount(rs.getInt("RECON_COUNT"));
					
					orderPayment.setOrderStatus(rs.getString("ORDER_STATUS"));
					orderPayment.setQueryAmount(rs.getLong("QUERY_AMOUNT"));
					orderPayment.setPaymentAmount(rs.getLong("PAYMENT_AMOUNT"));
					orderPayment.setTotalAmount(rs.getLong("TOTAL_AMOUNT"));
					
					orderPayment.setBatchId(rs.getString("BATCH_ID"));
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
	
	
	public static ArrayList<ContractReg> getContractRegForControl(String status) {

		ArrayList<ContractReg> contractRegs = new ArrayList<ContractReg>();
		Connection conn = null;
		Statement command = null;
		ResultSet rs = null;
		try {
			StringBuilder replace_sql =  new StringBuilder();
			if(status.equalsIgnoreCase("REGISTER")) {
				replace_sql.append(" SYN_DATA = 1");
				replace_sql.append(" AND REG_FLG = 0");
				//replace_sql.append(" AND ACTIVE = 1");
				replace_sql.append(" AND RELOAD_COUNT <= "+MainConfig.LIMIT_NUMBER_REGISTER_PROCESSOR);
			}
			else if(status.equalsIgnoreCase("UN_REGISTER")) {
				replace_sql.append(" SYN_DATA = 2");
				replace_sql.append(" AND REG_FLG =1");
				//replace_sql.append(" AND ACTIVE = 1");
				replace_sql.append(" AND (LINK_ID <> null OR LINK_ID <> 'null')");
				replace_sql.append(" AND RELOAD_COUNT <= "+MainConfig.LIMIT_NUMBER_UNREGISTER_PROCESSOR);
			}
			else if(status.equalsIgnoreCase("INQUIRY")) {
				replace_sql.append(" SYN_DATA = 1");
				replace_sql.append(" AND REG_FLG =3");
				//replace_sql.append(" AND ACTIVE = 1");
				replace_sql.append(" AND RELOAD_COUNT <= "+MainConfig.LIMIT_NUMBER_INQUIRY_PROCESSOR);
			}
			String sql = "SELECT * FROM TBL_CONTRACT_REGS WHERE "+replace_sql.toString()+" AND RELOAD_TIME <= DATE_SUB(current_timestamp, INTERVAL "+MainConfig.TIME_DELAY_CONTRACT_REG+" SECOND) ORDER BY RELOAD_TIME ASC LIMIT " + MainConfig.MAX_CONTRACT_REG_LOAD;

			// System.out.println(">> SQL: " + sql);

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
					contractReg.setSynData(rs.getInt("SYN_DATA"));
					contractReg.setRegFlg(rs.getInt("REG_FLG"));
					contractReg.setLinkId(rs.getString("LINK_ID"));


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
	
	public static String updateContractRegForControl(ExecContractReg execContractReg) {

		Connection conn = null;
		CallableStatement proc = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();

			ContractReg contractReg = execContractReg.getContractReg();

			if(execContractReg.getStatus().equalsIgnoreCase("REGISTER") && execContractReg.getCode().equals(Suggest.SUCCESS)) {

				stmt.addBatch("UPDATE TBL_CONTRACT_REGS SET REG_FLG = "+contractReg.getRegFlg() +", "
															+ "LINK_ID = '"+execContractReg.getLinkId()+"', "
															+ "RELOAD_COUNT = 0, "
															+ "UPDATED_TIME = NOW(), "
															+ "REASON = '"+execContractReg.getReason()+"' "
															+ "WHERE FOLLOW_ID = '"+contractReg.getFollowId()+"'");
				
				stmt.addBatch("UPDATE TBL_CONTRACTS SET OWNER_NAME = '"+execContractReg.getCustomerName() +"', "
															+ "ADDRESS = '"+execContractReg.getAddress()+"', "
															+ "UPDATED_TIME = NOW(), "
															+ "PRODUCT_ID = '"+execContractReg.getProductId()+"'"
															+ "WHERE CONTRACT_ID = '"+contractReg.getContractId() +"' ");

			}
			else if (execContractReg.getStatus().equalsIgnoreCase("REGISTER") && execContractReg.getCode().equals(Suggest.FAIL)) {
				
				stmt.addBatch("UPDATE TBL_CONTRACT_REGS SET REG_FLG = "+contractReg.getRegFlg()+", "
															+ "UPDATED_TIME = NOW(), "
															+ "REASON = '"+execContractReg.getReason()+"' "
															+ "WHERE FOLLOW_ID = '"+contractReg.getFollowId()+"' ");
			
			}
			else if (execContractReg.getStatus().equalsIgnoreCase("REGISTER") && execContractReg.getCode().equals(Suggest.WAITING_INQUIRY)) {
				
				stmt.addBatch("UPDATE TBL_CONTRACT_REGS SET REG_FLG = "+contractReg.getRegFlg() +", "
															+ "RELOAD_COUNT = 0, "
															+ "UPDATED_TIME = NOW(), "
															+ "REASON = '"+execContractReg.getReason()+"' "
															+ "WHERE FOLLOW_ID = '"+contractReg.getFollowId()+"'");
			
			}
			else if (execContractReg.getStatus().equalsIgnoreCase("INQUIRY") && execContractReg.getCode().equals(Suggest.SUCCESS)) {
				
				stmt.addBatch("UPDATE TBL_CONTRACT_REGS SET REG_FLG = "+contractReg.getRegFlg() +", "
															+ "LINK_ID = '"+execContractReg.getLinkId()+"', "
															+ "RELOAD_COUNT = 0, "
															+ "UPDATED_TIME = NOW(), "
															+ "REASON = '"+execContractReg.getReason()+"' "
															+ "WHERE FOLLOW_ID = '"+contractReg.getFollowId()+"'");
				
				stmt.addBatch("UPDATE TBL_CONTRACTS SET OWNER_NAME = '"+execContractReg.getCustomerName() +"', "
															+ "ADDRESS = '"+execContractReg.getAddress()+"', "
															+ "UPDATED_TIME = NOW(), "
															+ "PRODUCT_ID = '"+execContractReg.getProductId()+"'"
															+ "WHERE CONTRACT_ID = '"+contractReg.getContractId() +"' ");
			
			}
			else if (execContractReg.getStatus().equalsIgnoreCase("INQUIRY") && execContractReg.getCode().equals(Suggest.FAIL)) {
				
				stmt.addBatch("UPDATE TBL_CONTRACT_REGS SET REG_FLG = "+contractReg.getRegFlg()+", "
															+ "UPDATED_TIME = NOW(), "
															+ "REASON = '"+execContractReg.getReason()+"' "
															+ "WHERE FOLLOW_ID = '"+contractReg.getFollowId()+"' ");
			
			}

			else if(execContractReg.getStatus().equalsIgnoreCase("UN_REGISTER") && execContractReg.getCode().equals(Suggest.FAIL)) {

				stmt.addBatch("UPDATE TBL_CONTRACT_REGS SET REG_FLG = "+contractReg.getRegFlg()+", "
															+ "UPDATED_TIME = NOW(), "
															+ "REASON = '"+execContractReg.getReason()+"' "
															+ "WHERE FOLLOW_ID = '"+contractReg.getFollowId()+"' ");

			}
			else if(execContractReg.getStatus().equalsIgnoreCase("UN_REGISTER") && execContractReg.getCode().equals(Suggest.SUCCESS)) {

				stmt.addBatch("UPDATE TBL_CONTRACT_REGS SET REG_FLG = "+contractReg.getRegFlg()+", "
															+ "RELOAD_COUNT = 0, "
															+ "UPDATED_TIME = NOW(), "
															+ "REASON = '"+execContractReg.getReason()+"' "
															+ "WHERE FOLLOW_ID = '"+contractReg.getFollowId()+"' ");
			}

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
	
	public static String resetContractRegForControl(ExecContractReg execContractReg) {

		Connection conn = null;
		CallableStatement proc = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();

			ContractReg contractReg = execContractReg.getContractReg();

			String sql = "UPDATE TBL_CONTRACT_REGS SET RELOAD_COUNT = RELOAD_COUNT + 1, RELOAD_TIME = NOW() WHERE FOLLOW_ID = '"+contractReg.getFollowId()+"' AND SYN_DATA = '"+contractReg.getSynData()+"' AND REG_FLG ='"+contractReg.getRegFlg()+"'";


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
	
	public static String updateScanStatus(ContractReg contractReg) {

		Connection conn = null;
		CallableStatement proc = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();
			//
			String sql = "UPDATE TBL_CONTRACT_REGS SET SCAN_STATUS = 'PRC', RELOAD_TIME = NOW() WHERE FOLLOW_ID = '"+contractReg.getFollowId()+"' AND SCAN_STATUS = '"+contractReg.getScanStatus()+"'";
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
	
	public static ArrayList<OrderPayment> getOrderPaymentsByAccountId(String status, String accountId, String batchId) {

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
					"WHERE "+statusPayment+" AND B.ACCOUNT_ID = '"+accountId+"' AND A.BATCH_ID = '"+batchId+"' ORDER BY A.PRIORITY ASC, A.CREATED_TIME ASC";

			System.out.println("getOrderPayments -> status: "+status + " | sql: "+ sql);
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
//					orderPayment.setMappingId(rs.getInt("MAPPING_ID"));
//					orderPayment.setConfigId(rs.getInt("CONFIG_ID"));
					orderPayment.setStatus(rs.getString("STATUS"));
					orderPayment.setReloadCount(rs.getInt("RELOAD_COUNT"));
					orderPayment.setReloadTime(rs.getDate("RELOAD_TIME"));		

					orderPayment.setBillStatus(rs.getString("BILL_STATUS"));
					orderPayment.setBillTime(rs.getDate("BILL_TIME"));
					orderPayment.setBillCount(rs.getInt("BILL_COUNT"));

					orderPayment.setReconStatus(rs.getString("RECON_STATUS"));
					orderPayment.setReconTime(rs.getDate("RECON_TIME"));
					orderPayment.setReconCount(rs.getInt("RECON_COUNT"));

					orderPayment.setOrderStatus(rs.getString("ORDER_STATUS"));
					orderPayment.setQueryAmount(rs.getLong("QUERY_AMOUNT"));
					orderPayment.setPaymentAmount(rs.getLong("PAYMENT_AMOUNT"));
					orderPayment.setTotalAmount(rs.getLong("TOTAL_AMOUNT"));

					orderPayment.setBatchId(rs.getString("BATCH_ID"));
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
