/**
 * 
 */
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
import vn.paytech.entities.ExecutionPayment;
import vn.paytech.utilities.FileLogger;

/**
 * @author Admin
 *
 */
public class ExecutionPaymentDAO extends BaseDAO {
	
public static String resetExecPayment(ExecutionPayment exec) {
		
		Connection conn = null;
		CallableStatement proc = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();
			//
			stmt.addBatch("UPDATE TBL_EXECUTION_PAYMENTS SET RELOAD_COUNT = RELOAD_COUNT + 1, RELOAD_TIME = NOW() WHERE REQUEST_ID = '"+exec.getRequestId()+"' AND STATUS = '"+exec.getStatus()+"' AND CALLBACK = '"+exec.getCallback()+"'");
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
	
	
	public static ArrayList<ExecutionPayment> getExecutionPayments(String callBack) {
		
		ArrayList<ExecutionPayment> executionPayments = new ArrayList<ExecutionPayment>();
		Connection conn = null;
		Statement command = null;
		ResultSet rs = null;
		try {
			String replace_status = "", replace_count = "", replace_callBack = "", replace_type = "", replace_method ="";
			if(callBack.equalsIgnoreCase("099")) {
				replace_status 	= "STATUS = 'SUC'";
				replace_callBack= "CALLBACK = '099'";
				replace_type    = "TYPE = 'DEPOSIT'";
				replace_method  = "METHOD_ID ='VA'";
				replace_count 	= "RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_PEN_PROCESS;
			}
			
			String sql = "SELECT * FROM TBL_EXECUTION_PAYMENTS WHERE "+replace_method+" AND "+replace_type+" AND "+replace_status+" AND "+replace_count+" AND "+replace_callBack+" AND RELOAD_TIME <= DATE_SUB(current_timestamp, INTERVAL "+MainConfig.TIME_DELAY_EXEC_PAYMENT+" SECOND) ORDER BY RELOAD_TIME ASC LIMIT " + MainConfig.MAX_TRANSACTION_LOAD;
			
			// System.out.println(">> SQL: " + sql);
			
			conn = getConnection();
			command = conn.prepareStatement(sql);
			rs = command.executeQuery(sql);
			while (rs.next()) {
				try {
					ExecutionPayment execPayment	=	new ExecutionPayment();
					//
					execPayment.setRequestId(rs.getString("REQUEST_ID"));
					execPayment.setResourceId(rs.getString("RESOURCE_ID"));
					execPayment.setAccountId(rs.getString("ACCOUNT_ID"));
					execPayment.setPartnerId(rs.getString("PARTNER_ID"));
					
					execPayment.setType(rs.getString("TYPE"));
					execPayment.setMethodId(rs.getString("METHOD_ID"));
					execPayment.setProviderId(rs.getString("PROVIDER_ID"));
					
					execPayment.setReloadCount(rs.getInt("RELOAD_COUNT"));
					execPayment.setCallback(rs.getString("CALLBACK"));
					execPayment.setPaymentAmount(rs.getLong("PAYMENT_AMOUNT"));
					execPayment.setStatus(rs.getString("STATUS"));
					//
					executionPayments.add(execPayment);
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
		return executionPayments;
	}
	
	public static int getCountExcuPayment(String resoureId) {

		int count = 0;

		Connection conn = null;
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {

			String sql = "SELECT COUNT(REQUEST_ID) FROM TBL_EXECUTION_PAYMENTS where RESOURCE_ID = '" + resoureId + "'";

			conn = getConnection();
			stmt = conn.prepareStatement(sql);
			rs = stmt.executeQuery();
			
			if (rs.next()) {
				count = rs.getInt(1);
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		} finally {
			releaseConnection(conn, stmt, rs);
		}
		return count;
	}

}
