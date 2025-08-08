package vn.paytech.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Statement;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.database.mysql.BaseDAO;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.OrderBatch;
import vn.paytech.utilities.FileLogger;

public class OrderBatchDAO extends BaseDAO {

	public static String insert(ExecPaymentAuto execPaymentAutos) {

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
		            "(BATCH_ID, BATCH_TYPE, BILL_STATUS, START_BILL_TIME, BILL_COUNT, " +
		            " RECON_STATUS, START_RECON_TIME, RECON_COUNT, " +
		            " ACCOUNT_ID, LEADER, MANAGER, PARTNER_ID) " +
		            "VALUES ('"
		            + orderBatch.getBatchId()   + "', '"
		            + orderBatch.getBatchType() + "', '"
		            + orderBatch.getBillStatus()+ "', '"
		            + orderBatch.getStartBillTime()  + "', "
		            + orderBatch.getBillCount() + ", '"
		            + orderBatch.getReconStatus()+ "', '"
		            + orderBatch.getStartReconTime()  + "', "
		            + orderBatch.getRecontCount()+ ", '"
		            + orderBatch.getAcountId()  + "', '"
		            + orderBatch.getLeader()    + "', '"
		            + orderBatch.getManager()   + "', '"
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
				sql = "UPDATE TBL_ORDER_PAYMENTS SET RECON_TIME = now(), RECON_COUNT ="+execPaymentAuto.getReconCount()+", RECON_STATUS = '"+execPaymentAuto.getReconStatus()+"'  WHERE ORDER_ID = '"+execPaymentAuto.getOrderId()+"' AND STATUS = '"+execPaymentAuto.getStatus()+"'";

			}if (execPaymentAuto.getStatus().equals("REA")) {
				sql = "UPDATE TBL_ORDER_PAYMENTS SET BILL_TIME = now(), BILL_COUNT  ="+execPaymentAuto.getBillCount()+", BILL_STATUS = '"+execPaymentAuto.getBillStatus()+"'  WHERE BATCH_ID = '"+execPaymentAuto.getOrderBatch().getBatchId()+"' AND BILL_STATUS = '000'";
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

}
