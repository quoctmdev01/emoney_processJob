/**
 * 
 */
package vn.paytech.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.config.MainConfig;
import vn.paytech.database.mysql.BaseDAO;
import vn.paytech.entities.MyPointReward;
import vn.paytech.entities.Transaction;
import vn.paytech.utilities.FileLogger;

/**
 * @author Admin
 *
 */
public class MyPointRewardDAO extends BaseDAO {

	public static ArrayList<MyPointReward> getMyPointRewards() {
		
		ArrayList<MyPointReward> myPointRewards = new ArrayList<MyPointReward>();
		Connection conn = null;
		PreparedStatement command = null;
		ResultSet rs = null;
		try {
			String sql = "SELECT * FROM TBL_MYPOINT_REWARDS WHERE 1=1 AND STATUS IN (?,?) AND DATE(CREATED_TIME) = DATE(NOW()) AND RETRY <=? ";
			
			conn = getConnection();
			command = conn.prepareStatement(sql);
			command.setString(1, "APP");
			command.setString(2, "PEN");
			command.setInt(3, MainConfig.TIME_RETRY);
			command.execute();
			
			rs = command.executeQuery();
			while (rs.next()) {
				try {
					MyPointReward myPointReward	=	new MyPointReward();
					//
					myPointReward.setTransactionId(rs.getString("TRANSACTION_ID"));
					myPointReward.setStatus(rs.getString("STATUS"));
					myPointReward.setRetry(rs.getInt("RETRY"));
					myPointReward.setData(rs.getString("DATA"));
					myPointReward.setReason(rs.getString("REASON"));
					myPointReward.setAccountId(rs.getString("ACCOUNT_ID"));
					myPointReward.setTarget(rs.getString("TARGET"));
					myPointReward.setAmount(rs.getLong("AMOUNT"));
					myPointReward.setReloadTime(rs.getDate("RELOAD_TIME"));
					myPointReward.setCreatedTime(rs.getDate("CREATED_TIME"));
					myPointReward.setUpdatedTime(rs.getDate("UPDATED_TIME"));
					//
					myPointRewards.add(myPointReward);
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
		return myPointRewards;
	}
	
	
	public static String insertMyPointReward(Transaction trans) {

		Connection conn = null;
		CallableStatement proc = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			PreparedStatement pstmt;
			//
			String sql = "INSERT INTO TBL_MYPOINT_REWARDS(TRANSACTION_ID,STATUS,ACCOUNT_ID,TARGET,AMOUNT) VALUES (?,?,?,?,?)";
			
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, trans.getTransactionId());
			pstmt.setString(2, "APP");
			pstmt.setString(3, trans.getAccountId());
			pstmt.setString(4, trans.getTarget());
			pstmt.setLong(5, trans.getAmount());
			pstmt.execute();
			
			//
			conn.commit();
			result = Suggest.SUCCESS;
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.ERROR);
			try {
				if(conn != null) 
					conn.rollback();
				result = Suggest.FAIL;
			} catch (Exception e2) {
				e2.printStackTrace();
				FileLogger.log(e2.getStackTrace(), LogType.ERROR);
			}
		} finally {
			releaseConnection(conn, proc, null);
		}
		return result;
	}
	
	public static String updateMyPointReward(MyPointReward reward) {

		Connection conn = null;
		CallableStatement proc = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			PreparedStatement pstmt;
			//
			String sql = "UPDATE TBL_MYPOINT_REWARDS SET STATUS=?, RETRY=?, DATA=?, REASON =? , RELOAD_TIME=current_timestamp(), UPDATED_TIME=current_timestamp() WHERE TRANSACTION_ID=? ";
			
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, reward.getStatus());
			pstmt.setInt(2, reward.getRetry());
			pstmt.setString(3, reward.getData());
			pstmt.setString(4, reward.getReason());
			pstmt.setString(5, reward.getTransactionId());
			pstmt.execute();
			
			//
			conn.commit();
			result = Suggest.SUCCESS;
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.ERROR);
			try {
				if(conn != null) 
					conn.rollback();
				result = Suggest.FAIL;
			} catch (Exception e2) {
				e2.printStackTrace();
				FileLogger.log(e2.getStackTrace(), LogType.ERROR);
			}
		} finally {
			releaseConnection(conn, proc, null);
		}
		return result;
	}
	
	public static long sumAmount(String status) {
		long amount=0L;
		
		Connection conn = null;
		PreparedStatement command = null;
		ResultSet rs = null;
		try {
			String sql = "SELECT SUM(AMOUNT) AS TOTAL_AMOUT FROM TBL_MYPOINT_REWARDS WHERE STATUS=? AND DATE(CREATED_TIME) = DATE(NOW())";
			
			conn = getConnection();
			command = conn.prepareStatement(sql);
			command.setString(1, status);
			command.execute();
			
			rs = command.executeQuery();
			while (rs.next()) {
				try {
					
					amount = rs.getLong("TOTAL_AMOUT");
					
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
		return amount;
	}
	
}
