package vn.paytech.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;


public class BaseDAO {
	
	DbPool dbPool;

	public static Connection getConnection(){
		try {
			Connection conn = DbPool.getConnection();
			
			if(conn == null){
				Thread.sleep(1000);
				conn = DbPool.getConnection();
				if(conn == null){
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
	
	public static void releaseConnection(Connection conn, PreparedStatement statement, ResultSet rs){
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
			String sql = "SELECT SYSDATE() AS CURRENT_SYS_DATE";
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

