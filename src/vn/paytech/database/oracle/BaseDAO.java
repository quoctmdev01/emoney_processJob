package vn.paytech.database.oracle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import vn.paytech.database.oracle.DbPool;

/**
 * @author bolidexxxx
 *	- Base Data Access Object, base class used to getConnection and releaseConnection.
 */
public class BaseDAO {
	
	DbPool dbPool;
	public static long last_time_alert = 0;
	
	public static Connection getConnection(){
		try {
			Connection conn = DbPool.getConnection();
			
			if(conn == null){
				Thread.sleep(1000);
				conn = DbPool.getConnection();
				if(conn == null){
					// send email
//					InterfaceSMS.sendEmail(MainConfig.EMAIL_RECEIVERS, "[CDV] VMS Center cảnh báo", "Không lấy được pool kết nối với database ...");
//					// Send alert				
//					if((new Date()).getTime() - last_time_alert >= MainConfig.TIME_ALERT_CONTINUE * 1000)
//						InterfaceSMS.sendSMS(MainConfig.SMS_RECEIVERS, "VMS Center: get connection pool fail ...");
				}
			}
			
			return conn;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	
	public static void releaseConnection(Connection conn, Statement statement, ResultSet rs){
		try{
			try{
				if (rs != null)
					rs.close();
			} catch (Exception e) {
			}
			try{
				if (statement != null)
					statement.close();
			} catch (Exception e) {
			}
			if (conn != null)
				DbPool.releaseConnection(conn);
		}catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static long getDBSysDate(){
		Connection conn = null;
		ResultSet rs = null;
		PreparedStatement statement = null;
		long sysDate = -1;
		try {
			String sql = "SELECT SYSDATE as CURRENT_SYS_DATE FROM DUAL";
			conn = getConnection();
			statement = conn.prepareStatement(sql);
			rs = statement.executeQuery();
			if (rs != null){
				while (rs.next()){
					sysDate = rs.getTimestamp("CURRENT_SYS_DATE").getTime();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (conn != null){
				releaseConnection(conn, statement, rs);
			}	
		}
		return sysDate;
	}

	public static void refreshConnectionPool(){	
	}
}

