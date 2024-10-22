/**
 * 
 */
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
			//
			String sql = "UPDATE TBL_ORDER_PAYMENTS SET SEND_TIME = now(), SEND_COUNT ="+execPaymentAuto.getSendCount()+", SEND_MAIL = '"+execPaymentAuto.getSendMail()+"'  WHERE ORDER_ID = '"+execPaymentAuto.getOrderId()+"' AND STATUS = '"+execPaymentAuto.getStatus()+"'";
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
			String replace_status = "", replace_count = "";
			if(status.equalsIgnoreCase("REA")) {
				replace_status 	= "STATUS = 'REA'";
				replace_count 	= "SEND_COUNT <= " + MainConfig.LIMIT_NUMBER_REA_SENDMAIL_PROCESSOR;
			}
			else if(status.equalsIgnoreCase("SUC")) {
				replace_status 	= "STATUS = 'SUC'";
				replace_count 	= "SEND_COUNT <= " + MainConfig.LIMIT_NUMBER_SUC_SENDMAIL_PROCESSOR;
			}
			String sql = "SELECT * FROM TBL_ORDER_PAYMENTS WHERE SEND_MAIL ='099' AND "+replace_status+" AND "+replace_count+" AND SEND_TIME <= DATE_SUB(current_timestamp, INTERVAL "+MainConfig.TIME_DELAY_ORDER_PAYMENT+" SECOND) ORDER BY SEND_TIME ASC LIMIT " + MainConfig.MAX_ORDER_PAYMENT_LOAD;
			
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
					order.setSendCount(rs.getInt("SEND_COUNT"));
					order.setSendMail(rs.getString("SEND_MAIL"));
					try {
						order.setSendTime(rs.getTimestamp("SEND_TIME").getTime());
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
			//
			String sql = "UPDATE TBL_ORDER_PAYMENTS SET SEND_TIME = now(), SEND_COUNT = SEND_COUNT + 1  WHERE ORDER_ID = '"+execPaymentAuto.getOrderId()+"' AND STATUS = '"+execPaymentAuto.getStatus()+"'";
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
