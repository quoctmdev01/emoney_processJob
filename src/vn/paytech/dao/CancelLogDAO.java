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
import vn.paytech.entities.CancelLog;
import vn.paytech.utilities.FileLogger;

public class CancelLogDAO extends BaseDAO {
	
public static String resetCancelLog(CancelLog cancelLog) {
		
		Connection conn = null;
		CallableStatement proc = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();
			//
			String sql = "UPDATE TBL_CANCEL_LOGS SET RELOAD_COUNT = RELOAD_COUNT + 1, RELOAD_TIME = NOW() WHERE REQUEST_ID = '"+cancelLog.getRequestId()+"' AND STATUS = '"+cancelLog.getStatus()+"'";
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

	public static ArrayList<CancelLog> getCancelLogs(String status) {

		ArrayList<CancelLog> cancelLogs = new ArrayList<CancelLog>();
		Connection conn = null;
		Statement command = null;
		ResultSet rs = null;
		try {
			String replace_status = "", replace_count = "";
			if (status.equalsIgnoreCase("PEN")) {
				replace_status = "L.IS_FINAL = 0 AND L.TYPE ='VOID'";
				replace_count = "L.RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_INQUIRY_CANCEL_LOG;
			} 
			
			String sql = "SELECT L.*, T.ORDER_ID, T.ACCOUNT_ID, T.PARTNER_ID " +
                    "FROM TBL_CANCEL_LOGS L " +
                    "JOIN TBL_TRANSACTIONS T ON L.TRANSACTION_ID = T.TRANSACTION_ID " +
                    "WHERE " + replace_status + " AND " + replace_count +
                    " AND L.RELOAD_TIME <= DATE_SUB(current_timestamp(), INTERVAL " + MainConfig.TIME_DELAY_CANCEL_LOG + " SECOND) " +
                    "ORDER BY L.RELOAD_TIME ASC " +
                    "LIMIT " + MainConfig.MAX_CANCEL_LOG_LOAD;

			System.out.println(">> SQL: " + sql);

			conn = getConnection();
			command = conn.prepareStatement(sql);
			rs = command.executeQuery(sql);
			while (rs.next()) {
				try {
					CancelLog cancelLog = new CancelLog();
					//
					cancelLog.setRequestId(rs.getString("REQUEST_ID"));
					cancelLog.setType(rs.getString("TYPE"));
					cancelLog.setTransactionId(rs.getString("TRANSACTION_ID"));
					cancelLog.setStatus(rs.getString("STATUS"));
					cancelLog.setMessage(rs.getString("MESSAGE"));
					cancelLog.setResponseCode(rs.getString("RESPONSE_CODE"));
					cancelLog.setResponseReason(rs.getString("RESPONSE_REASON"));
					cancelLog.setIsFinal(rs.getInt("IS_FINAL"));
					cancelLog.setReloadCount(rs.getInt("RELOAD_COUNT"));
					cancelLog.setReloadTime(rs.getTimestamp("RELOAD_TIME").getTime());
					cancelLog.setOrderId(rs.getString("ORDER_ID"));
					cancelLog.setAccountId(rs.getString("ACCOUNT_ID"));
					cancelLog.setPartnerId(rs.getString("PARTNER_ID"));
					//
					cancelLogs.add(cancelLog);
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
		return cancelLogs;
	}

}
