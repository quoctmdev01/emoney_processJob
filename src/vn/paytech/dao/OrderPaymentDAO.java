/**
 * 
 */
package vn.paytech.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.config.MainConfig;
import vn.paytech.database.mysql.BaseDAO;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.utilities.FileLogger;

/**
 * 
 */
public class OrderPaymentDAO extends BaseDAO {
	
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
				sql = "UPDATE TBL_ORDER_PAYMENTS SET BILL_TIME = now(), BILL_COUNT  ="+execPaymentAuto.getBillCount()+", BILL_STATUS = '"+execPaymentAuto.getBillStatus()+"'  WHERE ORDER_ID = '"+execPaymentAuto.getOrderId()+"' AND STATUS = '"+execPaymentAuto.getStatus()+"'";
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
	
	public static ArrayList<ExecPaymentAuto> getOrderPaymentsForSendMail(String status) {
		
		ArrayList<ExecPaymentAuto> orderPayments = new ArrayList<ExecPaymentAuto>();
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
			String sql = "SELECT * FROM TBL_ORDER_PAYMENTS WHERE "+replace_sql.toString()+" LIMIT " + MainConfig.MAX_ORDER_PAYMENT_LOAD;
			
//			System.out.println(">> SQL: " + sql);
			
			conn = getConnection();
			command = conn.prepareStatement(sql);
			rs = command.executeQuery(sql);
			while (rs.next()) {
				try {
					ExecPaymentAuto order	=	new ExecPaymentAuto();
					//
					order.setOrderId(rs.getString("ORDER_ID"));
					order.setPartnerId(rs.getString("PARTNER_ID"));
					order.setAccountId(rs.getString("ACCOUNT_ID"));
					order.setStatus(rs.getString("STATUS"));
					
					order.setBillStatus(rs.getString("BILL_STATUS"));
					order.setBillCount(rs.getInt("BILL_COUNT"));
					
					order.setReconStatus(rs.getString("RECON_STATUS"));
					order.setReconCount(rs.getInt("RECON_COUNT"));
					try {
						order.setSendTime(rs.getTimestamp("SEND_TIME").getTime());
					} catch (Exception e) {
					}
					
					try {
						order.setStatus(rs.getString("STATUS"));
					} catch (Exception e) {
					}
					
					
					orderPayments.add(order);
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
				sql = "UPDATE TBL_ORDER_PAYMENTS SET BILL_TIME = now(), BILL_COUNT = BILL_COUNT + 1  WHERE ORDER_ID = '"+execPaymentAuto.getOrderId()+"' AND BILL_STATUS = '"+execPaymentAuto.getBillStatus()+"'";
			}else if ("099".equals(execPaymentAuto.getReconStatus())) {
				sql = "UPDATE TBL_ORDER_PAYMENTS SET RECON_TIME = now(), RECON_COUNT = RECON_COUNT + 1  WHERE ORDER_ID = '"+execPaymentAuto.getOrderId()+"' AND RECON_STATUS = '"+execPaymentAuto.getReconStatus()+"'";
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
	
	public static String updateStatusSendMailReconcile(ExecPaymentAuto execPaymentAuto) {
		
		Connection conn = null;
		CallableStatement proc = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();
			
			String sql = "UPDATE TBL_ORDER_PAYMENTS SET RECON_TIME = now(), RECON_STATUS = '"+execPaymentAuto.getReconStatus()+"'  WHERE ORDER_ID = '"+execPaymentAuto.getOrderId()+"' AND STATUS = '"+execPaymentAuto.getStatus()+"'";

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
	
	public static String updateStatusSendMailFee(ExecPaymentAuto execPaymentAuto) {
		
		Connection conn = null;
		CallableStatement proc = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();
			
			String sql = "UPDATE TBL_ORDER_PAYMENTS SET BILL_TIME = now(), BILL_STATUS = '"+execPaymentAuto.getBillStatus()+"'  WHERE ORDER_ID = '"+execPaymentAuto.getOrderId()+"' AND STATUS = '"+execPaymentAuto.getStatus()+"'";
			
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
	
	public static boolean existsAnyInStatuses(String batchId, String... statuses) {
        if (batchId == null || batchId.trim().isEmpty() || statuses == null || statuses.length == 0) {
            return false;
        }

        StringBuilder in = new StringBuilder();
        for (int i = 0; i < statuses.length; i++) {
            if (i > 0) in.append(",");
            in.append("?");
        }

        String sql = "SELECT 1 FROM TBL_ORDER_PAYMENTS " +
                     "WHERE BATCH_ID = ? AND UPPER(STATUS) IN (" + in + ") LIMIT 1";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int idx = 1;
            ps.setString(idx++, batchId);
            for (String st : statuses) {
                ps.setString(idx++, st == null ? null : st.toUpperCase());
            }

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // có ít nhất 1 dòng => tồn tại
            }
        } catch (SQLException e) {
            // log rõ ràng để tra cứu
            System.err.println("[DB-ERROR] existsAnyInStatuses | batchId=" + batchId +
                               " | sqlState=" + e.getSQLState() +
                               " | code=" + e.getErrorCode() +
                               " | msg=" + e.getMessage());
            try { FileLogger.log(e.getStackTrace(), LogType.ERROR); } catch (Exception ignore) {}
            
            return true; 
        }
    }

}
