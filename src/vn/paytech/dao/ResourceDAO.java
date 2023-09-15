package vn.paytech.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.database.mysql.BaseDAO;
import vn.paytech.entities.Execution;
import vn.paytech.entities.ExecutionPayment;
import vn.paytech.entities.Resource;
import vn.paytech.utilities.FileLogger;

public class ResourceDAO extends BaseDAO{
	

	private static ResourceDAO _shareInstance = null;

	public static ResourceDAO shareInstance() {
		if (_shareInstance == null) {
		}
		return _shareInstance;
	}

	public ResourceDAO() {
		_shareInstance = this;
		// loadAccounts();
	}
	
	public static Resource getResource(String resourceId) {
		
		Connection conn = null;
		Statement command = null;
		ResultSet rs = null;
		Resource res = new Resource();
		
		res.setStatus(Suggest.SYSTEM_BUSY);
		try {
			String sql = "SELECT * FROM TBL_ACCOUNT_RESOURCES WHERE RESOURCE_ID  = '"+resourceId+"' AND CALLBACK  = 1";
			conn = getConnection();
			command = conn.prepareStatement(sql);
			rs = command.executeQuery(sql);
			if (rs.next()){		
				
				res.setResourceId(rs.getString("RESOURCE_ID"));
				res.setAccountId(rs.getString("ACCOUNT_ID"));
				res.setEntityId(rs.getString("ENTITY_ID"));
				res.setIssuerId(rs.getString("ISSUER_ID"));
				try {
					res.setIssuerName(rs.getString("ISSUER_NAME"));
				} catch (Exception e) {
				}
				try {
					res.setAccountName(rs.getString("ACCOUNT_NAME"));
				} catch (Exception e) {
				}
				res.setAccountNumber(rs.getString("ACCOUNT_NUMBER"));
				res.setType(rs.getString("TYPE"));
				res.setMethodId(rs.getString("METHOD_ID"));
				res.setProviderId(rs.getString("PROVIDER_ID"));
				res.setActive(rs.getInt("ACTIVE"));
				res.setCallBack(rs.getInt("CALLBACK"));
				res.setMappingId(rs.getString("MAPPING_ID"));
				res.setAmount(rs.getLong("AMOUNT"));
				
				res.setStatus(Suggest.SUCCESS);
			}
			else
				res.setStatus(Suggest.ACCOUNT_NOT_EXIST);
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.ERROR);
		} finally {
			releaseConnection(conn, command, rs);	
		}
		return res;
	}
	
	public static String updateStatusNotify(Execution exec) {
		
		Connection conn = null;
		CallableStatement proc = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();
			//
			//stmt.addBatch("UPDATE TBL_EXECUTION_PAYMENTS SET CALLBACK = '100', RELOAD_TIME = NOW() WHERE REQUEST_ID = '"+exec.getExecutionPayment().getRequestId()+"' AND STATUS = 'SUC' AND CALLBACK = '099'");
			ExecutionPayment exePayment = exec.getExecutionPayment();
			if (exePayment.getCallback().equals("100")) {
				stmt.addBatch("UPDATE TBL_EXECUTION_PAYMENTS SET CALLBACK = '"+exePayment.getCallback()+"', RELOAD_COUNT =  0, RELOAD_TIME = NOW() WHERE REQUEST_ID = '"+exePayment.getRequestId()+"' AND STATUS = 'SUC' AND CALLBACK = '099'");
			}
			else if (exePayment.getCallback().equals("099") && exePayment.getReloadCount() > 200) {
				stmt.addBatch("UPDATE TBL_EXECUTION_PAYMENTS SET CALLBACK = '"+exePayment.getCallback()+"', RELOAD_COUNT =  '"+exePayment.getReloadCount()+"' ,RELOAD_TIME = NOW() WHERE REQUEST_ID = '"+exePayment.getRequestId()+"' AND STATUS = 'SUC' AND CALLBACK = '099'");
			}
			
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
	
	static {
		ResourceDAO.shareInstance();
	}
}
