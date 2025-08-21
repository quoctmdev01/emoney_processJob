package vn.paytech.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalTime;
import java.util.ArrayList;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.config.MainConfig;
import vn.paytech.database.mysql.BaseDAO;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.OrderBatch;
import vn.paytech.utilities.DateTimeTool;
import vn.paytech.utilities.FileLogger;

public class OrderBatchDAO extends BaseDAO {
	
	public static OrderBatch getOneOrderBatch(String accountId, String batchType, String status) {
		
		Connection conn = null;
		Statement command = null;
		ResultSet rs = null;
		
		OrderBatch orderBatch	=	new OrderBatch();
		orderBatch.setResult(Suggest.SYSTEM_BUSY);
		try {
			String sql = "SELECT A.* FROM \r\n" + 
					"`TBL_ORDER_BATCHES` A\r\n" + 
					"WHERE ACCOUNT_ID = '"+accountId+"' AND BATCH_TYPE = '"+batchType+"' AND STATUS = '"+status+"' ORDER BY A.CREATED_TIME ASC LIMIT 1";
	
			System.out.println("getOrderBatchs -> accountId: "+accountId + " | sql: "+ sql);
			
			conn = getConnection();
			command = conn.prepareStatement(sql);
			rs = command.executeQuery(sql);
			if (rs.next()){				
				orderBatch.setBatchId(rs.getString("BATCH_ID"));
				orderBatch.setBatchType(rs.getString("BATCH_TYPE"));
				orderBatch.setCycleType(rs.getString("CYCLE_TYPE"));
				orderBatch.setStatus(rs.getString("STATUS"));
				
				orderBatch.setBillStatus(rs.getString("BILL_STATUS"));
				orderBatch.setBillTime(rs.getTime("BILL_TIME"));
				orderBatch.setBillCount(rs.getInt("BILL_COUNT"));
				
				orderBatch.setReconStatus(rs.getString("RECON_STATUS"));
				orderBatch.setReconTime(rs.getTime("RECON_TIME"));
				orderBatch.setReconCount(rs.getInt("RECON_COUNT"));
				
				orderBatch.setPartnerId(rs.getString("PARTNER_ID"));
				orderBatch.setManager(rs.getString("MANAGER"));
				orderBatch.setLeader(rs.getString("LEADER"));
				orderBatch.setAcountId(rs.getString("ACCOUNT_ID"));
				
//				orderBatch.setStartTime(rs.getTime("START_TIME"));
//				orderBatch.setEndTime(rs.getTime("END_TIME"));
//				orderBatch.setStartBillTime(rs.getTime("START_BILL_TIME"));
//				orderBatch.setConfirmTime(rs.getTime("CONFIRM_TIME"));
//				orderBatch.setStartReconTime(rs.getTime("START_RECON_TIME"));
				
				
				Time startTime 	= 	rs.getTime("START_TIME");
				if (startTime != null) {
				    LocalTime startTime1 = startTime.toLocalTime();
				    orderBatch.setStartTime(startTime1);
				}
				
				Time endTime 	= 	rs.getTime("END_TIME");
				if (endTime != null) {
				    LocalTime endTime1 = endTime.toLocalTime();
				    orderBatch.setEndTime(endTime1);
				}
				
				Time startBillTime 	= 	rs.getTime("START_BILL_TIME");
				if (startBillTime != null) {
				    LocalTime startBillTime1 = startBillTime.toLocalTime();
				    orderBatch.setStartBillTime(startBillTime1);
				}
				
				Time confirmTime 	= 	rs.getTime("CONFIRM_TIME");
				if (confirmTime != null) {
				    LocalTime confirmTime1 = confirmTime.toLocalTime();
				    orderBatch.setConfirmTime(confirmTime1);
				}
				
				Time startReconTime 	= 	rs.getTime("START_RECON_TIME");
				if (startReconTime != null) {
				    LocalTime startReconTime1 = startReconTime.toLocalTime();
				    orderBatch.setStartReconTime(startReconTime1);
				}
				
				Time readyTime 	= 	rs.getTime("READY_TIME");
				if (readyTime != null) {
				    LocalTime readyTimeLocalTime = readyTime.toLocalTime();
				    orderBatch.setReadyTime(readyTimeLocalTime);
				}
				
				
				orderBatch.setResult(Suggest.SUCCESS);
				
			}
			else
				orderBatch.setResult(Suggest.ORDER_ID_WRONG);
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.ERROR);
		} finally {
			releaseConnection(conn, command, rs);	
		}
		return orderBatch;
	}
	
//	public static ArrayList<OrderBatch> getOrderBatchs(String accountId, String batchType, String status) {
//		
//		ArrayList<OrderBatch> orderBatchs = new ArrayList<OrderBatch>();
//		Connection conn 	= null;
//		Statement command 	= null;
//		ResultSet rs 		= null;
//		try {
//			
//			String sql = "SELECT A.* FROM \r\n" + 
//							"`TBL_ORDER_BATCHES` A\r\n" + 
//							"WHERE ACCOUNT_ID = '"+accountId+"' AND BATCH_TYPE = '"+batchType+"' AND STATUS = '"+status+"' ORDER BY A.CREATED_TIME ASC";
//			
//			 System.out.println("getOrderBatchs -> accountId: "+accountId + " | sql: "+ sql);
//			conn = getConnection();
//			command = conn.prepareStatement(sql);
//			rs = command.executeQuery(sql);
//			while (rs.next()) {
//				try {
//					OrderBatch orderBatch	=	new OrderBatch();
//					//
//					orderBatch.setBatchId(rs.getString("BATCH_ID"));
//					orderBatch.setBatchType(rs.getString("BATCH_TYPE"));
//					orderBatch.setBillStatus(rs.getString("BILL_STATUS"));
//					orderBatch.setBillTime(rs.getTime("BILL_TIME"));
//					orderBatch.setBillCount(rs.getInt("BILL_COUNT"));
//					
//					orderBatch.setReconStatus(rs.getString("RECON_STATUS"));
//					orderBatch.setReconTime(rs.getTime("RECON_TIME"));
//					orderBatch.setReconCount(rs.getInt("RECON_COUNT"));
//					
//					
//					orderBatch.setPartnerId(rs.getString("PARTNER_ID"));
//					orderBatch.setManager(rs.getString("MANAGER"));
//					orderBatch.setLeader(rs.getString("LEADER"));
//					orderBatch.setAcountId(rs.getString("ACCOUNT_ID"));
//					
//					orderBatch.setStartTime(rs.getTime("START_TIME"));
//					orderBatch.setEndTime(rs.getTime("END_TIME"));
//					orderBatch.setStartBillTime(rs.getTime("START_BILL_TIME"));
//					orderBatch.setConfirmTime(rs.getTime("CONFIRM_TIME"));
//					orderBatch.setStartReconTime(rs.getTime("START_RECON_TIME"));
//					
//					//
//					orderBatchs.add(orderBatch);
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
//		return orderBatchs;
//	}

	public static String insertOrderBatch(ExecPaymentAuto execPaymentAutos) {

		Connection conn = null;
		CallableStatement proc = null;
		String result = Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			
			OrderBatch orderBatch = execPaymentAutos.getOrderBatch();
			if (conn == null)
				return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();

			//stmt.addBatch("UPDATE TBL_TEMPLATE_MAPPINGS SET SCAN_STATUS = 'PRC', SCAN_REASON = 'Đang xử lý', LAST_RUN_TIME = NOW() WHERE ID = "+orderPayment.getMappingId());
			stmt.addBatch(
		            "INSERT INTO TBL_ORDER_BATCHES " +
		            "(BATCH_ID, BATCH_TYPE, STATUS,BILL_STATUS, START_BILL_TIME, BILL_COUNT, " +
		            " RECON_STATUS, START_RECON_TIME, RECON_COUNT, " +
		            " ACCOUNT_ID, LEADER, MANAGER, CYCLE_TYPE, START_TIME, CONFIRM_TIME, END_TIME, PARTNER_ID) " +
		            "VALUES ('"
		            + orderBatch.getBatchId()   + "', '"
		            + orderBatch.getBatchType() + "', '"
		            + orderBatch.getStatus() + "', '"
		            + orderBatch.getBillStatus()+ "', '"
		            + execPaymentAutos.getBillTime()  + "', "
		            + orderBatch.getBillCount() + ", '"
		            + orderBatch.getReconStatus()+ "', '"
		            + execPaymentAutos.getReconTime()  + "', "
		            + orderBatch.getReconCount()+ ", '"
		            + orderBatch.getAcountId()  + "', '"
		            + orderBatch.getLeader()    + "', '"
		            + orderBatch.getManager()   + "', '"
		            + execPaymentAutos.getCycleType()   + "', '"
		            + DateTimeTool.toSqlTimeOrEod(execPaymentAutos.getStartTime())  + "', '"
		            + DateTimeTool.toSqlTimeOrEod(execPaymentAutos.getConfirmTime())   + "', '"
		            + DateTimeTool.toSqlTimeOrEod(execPaymentAutos.getEndTime())   + "', '"
		            + orderBatch.getPartnerId() + "')"
		        );
			
			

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
	
	public static String updateStatusSendMail(ExecPaymentAuto execPaymentAuto) {

		Connection conn = null;
		CallableStatement proc = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();

			String sql = "";
			if (execPaymentAuto.getStatus().equals("SUC")) {
				//
				sql = "UPDATE TBL_ORDER_BATCHES SET RECON_TIME = now(), RECON_COUNT ="+execPaymentAuto.getReconCount()+", RECON_STATUS = '"+execPaymentAuto.getReconStatus()+"'  WHERE BATCH_ID = '"+execPaymentAuto.getOrderBatch().getBatchId()+"' AND RECON_STATUS = '000'";

			}if (execPaymentAuto.getStatus().equals("REA")) {
				sql = "UPDATE TBL_ORDER_BATCHES SET BILL_TIME = now(), BILL_COUNT  ="+execPaymentAuto.getBillCount()+", BILL_STATUS = '"+execPaymentAuto.getBillStatus()+"'  WHERE BATCH_ID = '"+execPaymentAuto.getOrderBatch().getBatchId()+"' AND BILL_STATUS = '000'";
			}

			stmt.addBatch(sql);
			//			System.out.println(">> SQL: " + sql);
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
	
	public static ArrayList<ExecPaymentAuto> getOrderBatch(String status) {

		ArrayList<ExecPaymentAuto> orderBatch = new ArrayList<ExecPaymentAuto>();
		Connection conn = null;
		Statement command = null;
		ResultSet rs = null;
		try {
			StringBuilder replace_sql =  new StringBuilder();
			if(status.equalsIgnoreCase("REA")) {
				//replace_sql.append(" STATUS = 'REA'");
				replace_sql.append(" BILL_COUNT <= " + MainConfig.LIMIT_NUMBER_REA_SENDMAIL_PROCESSOR);
				replace_sql.append(" AND BILL_STATUS = '099'");
				replace_sql.append(" AND BILL_TIME <= DATE_SUB(current_timestamp, INTERVAL "+MainConfig.TIME_DELAY_ORDER_PAYMENT+" SECOND)");
				replace_sql.append(" ORDER BY BILL_TIME ASC");
			}
			else if(status.equalsIgnoreCase("SUC")) {
				//replace_sql.append(" STATUS = 'SUC'");
				replace_sql.append(" RECON_COUNT  <= " + MainConfig.LIMIT_NUMBER_SUC_SENDMAIL_PROCESSOR);
				replace_sql.append(" AND RECON_STATUS = '099'");
				replace_sql.append(" AND RECON_TIME <= DATE_SUB(current_timestamp, INTERVAL "+MainConfig.TIME_DELAY_ORDER_PAYMENT+" SECOND)");
				replace_sql.append(" ORDER BY RECON_TIME ASC");
			}
			else if (status.equalsIgnoreCase("PRC")) {
				replace_sql.append(" STATUS  = '" + status + "'");
				replace_sql.append(" ORDER BY CREATED_TIME ASC");
			}
			String sql = "SELECT * FROM TBL_ORDER_BATCHES WHERE "+replace_sql.toString()+" LIMIT " + MainConfig.MAX_ORDER_PAYMENT_LOAD;

			//			System.out.println(">> SQL: " + sql);

			conn = getConnection();
			command = conn.prepareStatement(sql);
			rs = command.executeQuery(sql);
			while (rs.next()) {
				try {
					ExecPaymentAuto order	=	new ExecPaymentAuto();
					//
					order.setOrderId(rs.getString("BATCH_ID"));
					order.setPartnerId(rs.getString("PARTNER_ID"));
					order.setAccountId(rs.getString("ACCOUNT_ID"));
					order.setStatus(rs.getString("STATUS"));

					order.setBillStatus(rs.getString("BILL_STATUS"));
					order.setBillCount(rs.getInt("BILL_COUNT"));

					order.setReconStatus(rs.getString("RECON_STATUS"));
					order.setReconCount(rs.getInt("RECON_COUNT"));
					order.setCycleType(rs.getString("CYCLE_TYPE"));
					order.setMappingId(rs.getInt("MAPPING_ID"));
					try {
						order.setSendTime(rs.getTimestamp("SEND_TIME").getTime());
					} catch (Exception e) {
					}
					
					Time startBillTime 	= 	rs.getTime("START_BILL_TIME");
					if (startBillTime != null) {
					    LocalTime startBillTimeLocalTime = startBillTime.toLocalTime();
					    order.setStartBillTime(startBillTimeLocalTime);
					}
					
					Time startReconTime 	= 	rs.getTime("START_RECON_TIME");
					if (startReconTime != null) {
					    LocalTime startReconTimeLocalTime = startReconTime.toLocalTime();
					    order.setStartReconTime(startReconTimeLocalTime);
					}
					
					Time startTime1 	= 	rs.getTime("START_TIME");
					if (startTime1 != null) {
					    LocalTime startTime = startTime1.toLocalTime();
					    order.setStartTime(startTime);
					}
					
					Time confirmTime 	= 	rs.getTime("CONFIRM_TIME");
					if (confirmTime != null) {
					    LocalTime startConfirmTime 	= 	confirmTime.toLocalTime();
					    order.setConfirmTime(startConfirmTime);
					}
					
					Time endTime 	= 	rs.getTime("END_TIME");
					if (endTime != null) {
					    LocalTime endTimeLocalTime 	= 	endTime.toLocalTime();
					    order.setEndTime(endTimeLocalTime);
					}



					orderBatch.add(order);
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
		return orderBatch;
	}
	
	public static String updateStatusSendMailFee(ExecPaymentAuto execPaymentAuto) {

		Connection conn = null;
		CallableStatement proc = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();

			String sql = "UPDATE TBL_ORDER_BATCHES SET BILL_TIME = now(), BILL_STATUS = '"+execPaymentAuto.getBillStatus()+"'  WHERE BATCH_ID = '"+execPaymentAuto.getOrderId()+"' AND STATUS = '"+execPaymentAuto.getStatus()+"'";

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
	
	public static String updateStatusSendMailReconcile(ExecPaymentAuto execPaymentAuto) {

		Connection conn = null;
		CallableStatement proc = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();

			stmt.addBatch("UPDATE TBL_ORDER_BATCHES SET RECON_TIME = now(), RECON_STATUS = '"+execPaymentAuto.getReconStatus()+"', STATUS = '"+execPaymentAuto.getStatus()+"'  WHERE BATCH_ID = '"+execPaymentAuto.getOrderId()+"' AND STATUS = '"+execPaymentAuto.getOldStatus()+"'");

			if (execPaymentAuto.getCycleType().equalsIgnoreCase("MANUAL")) {
				stmt.addBatch("UPDATE TBL_TEMPLATE_MAPPINGS SET SCAN_STATUS = 'SUC', SCAN_REASON = 'Hoàn thành', LAST_RUN_TIME = NOW() WHERE ID = "+execPaymentAuto.getMappingId() + " AND SCAN_STATUS = 'REC'");
				//System.out.println(">> UPD TBL_TEMPLATE_MAPPINGS: "+ exec.getOrderId() +" ["+"UPDATE TBL_TEMPLATE_MAPPINGS SET SCAN_STATUS = 'SUC', SCAN_REASON = 'Hoàn thành', LAST_RUN_TIME = NOW() WHERE ID = "+exec.getMappingId() + " AND SCAN_STATUS = 'PRC'"+"]");

			}
			
			//			System.out.println(">> SQL: " + sql);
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
	
	public static String resetStatusSendMail(ExecPaymentAuto execPaymentAuto) {

		Connection conn = null;
		CallableStatement proc = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();

			String sql ="";

			if ("099".equals(execPaymentAuto.getBillStatus())) {
				sql = "UPDATE TBL_ORDER_BATCHES SET BILL_TIME = now(), BILL_COUNT = BILL_COUNT + 1  WHERE BATCH_ID = '"+execPaymentAuto.getOrderId()+"' AND BILL_STATUS = '"+execPaymentAuto.getBillStatus()+"'";
			}else if ("099".equals(execPaymentAuto.getReconStatus())) {
				sql = "UPDATE TBL_ORDER_BATCHES SET RECON_TIME = now(), RECON_COUNT = RECON_COUNT + 1  WHERE BATCH_ID = '"+execPaymentAuto.getOrderId()+"' AND RECON_STATUS = '"+execPaymentAuto.getReconStatus()+"'";
			}

			//
			stmt.addBatch(sql);
			//			System.out.println(">> SQL: " + sql);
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
	
	public static OrderBatch getOrderBatchByBatchId(String batchId) {
		
		
		return null;
	}


}
