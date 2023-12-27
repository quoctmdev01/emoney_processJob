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
import vn.paytech.entities.PincodeExpires;
import vn.paytech.entities.Transaction;
import vn.paytech.utilities.FileLogger;

/**
 * @author Admin
 *
 */
public class PincodeExpiresDAO extends BaseDAO {

	public static PincodeExpires getPincodeExpires(Transaction transaction) {

		Connection conn = null;
		Statement command = null;
		ResultSet rs = null;

		PincodeExpires pincodeExpires = new PincodeExpires();
		pincodeExpires.setStatus(Suggest.SYSTEM_BUSY);
		try {
			String sql = "SELECT * FROM TBL_PINCODE_EXPIRES WHERE TRANSACTION_ID = '" + transaction.getTransactionId()
					+ "'";
			conn = getConnection();
			command = conn.prepareStatement(sql);
			rs = command.executeQuery(sql);
			if (rs.next()) {
				pincodeExpires.setTransactionId(rs.getString("TRANSACTION_ID"));
				pincodeExpires.setExpTime(rs.getDate("EXP_TIME"));
				pincodeExpires.setStatus(rs.getString("STATUS"));
				pincodeExpires.setLoaSpace(rs.getInt("LOA_SPACE"));
				pincodeExpires.setLoaTime(rs.getString("LOA_TIME"));

				//
			} else
				pincodeExpires.setStatus(Suggest.TRANSACTION_ID_NOT_EXIST);
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.ERROR);
		} finally {
			releaseConnection(conn, command, rs);
		}
		return pincodeExpires;
	}

	public static String resetPincodeExpires(PincodeExpires pincodeExpires) {
		
		Connection conn = null;
		CallableStatement proc = null;
		PreparedStatement stmt = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			
			String query = "UPDATE TBL_PINCODE_EXPIRES SET RELOAD = RELOAD+1, UPDATED_TIME = NOW() , LOA_TIME = NOW()  WHERE TRANSACTION_ID = ? AND STATUS = ?";
			
			stmt = conn.prepareStatement(query);
			stmt.setString(1, pincodeExpires.getTransactionId());
			stmt.setString(2, pincodeExpires.getStatus());
			
			int count = stmt.executeUpdate();
			if (count <= 0) {
				conn.rollback();
				result = Suggest.FAIL;
			} else {

				conn.commit();
				result = Suggest.SUCCESS;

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
	
	public static ArrayList<PincodeExpires> getPincodeExpires(String status) {
		
		ArrayList<PincodeExpires> pincodeExpires = new ArrayList<PincodeExpires>();
		Connection conn = null;
		Statement command = null;
		ResultSet rs = null;
		try {
			String replace_status = "", replace_count = "";
			if(status.equalsIgnoreCase("PEN")) {
				replace_status 	= "STATUS = 'PEN'";
				replace_count 	= "RELOAD <= " + MainConfig.LIMIT_NUMBER_PEN_PINCODE_PROCESS;
			}
			
			String sql = "SELECT * FROM TBL_PINCODE_EXPIRES WHERE "+replace_status+" AND "+replace_count+" AND LOA_TIME <= DATE_SUB(current_timestamp, INTERVAL "+MainConfig.TIME_DELAY_PER_PINCODE_EXPIRES+" SECOND) ORDER BY LOA_TIME ASC LIMIT " + MainConfig.MAX_PINCODE_EXPIRES_LOAD;
			
			System.out.println(">> SQL: " + sql);
			
			conn = getConnection();
			command = conn.prepareStatement(sql);
			rs = command.executeQuery(sql);
			while (rs.next()) {
				try {
					PincodeExpires pincode	=	new PincodeExpires();
					//
					pincode.setTransactionId(rs.getString("TRANSACTION_ID"));
					pincode.setExpTime(rs.getDate("EXP_TIME"));
					pincode.setStatus(rs.getString("STATUS"));
					pincode.setReload(rs.getInt("RELOAD"));
					pincode.setLoaTime(rs.getString("LOA_TIME"));
					
					//
					pincodeExpires.add(pincode);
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
		return pincodeExpires;
	}

}
