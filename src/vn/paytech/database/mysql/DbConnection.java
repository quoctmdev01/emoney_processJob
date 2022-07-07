package vn.paytech.database.mysql;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Hashtable;
import java.util.Properties;

import com.mysql.cj.jdbc.MysqlDataSource;

import vn.paytech.config.DBConfig;

public class DbConnection {
	
	public DbConnection(String db_driver, String db_url, String db_user,
			String db_pass, int min_limit, int maxLimit, int max_idle,
			int initial_limit, int InactiveConnectionTimeout,
			String validateConnection, int connectionWaitTimeout,
			int max_statement, int number_pool_connection,
			String ONSConfiguration, boolean FastConnectionFailoverEnabled,
			String poolName) throws SQLException {
		super();
		this.db_driver = db_driver;
		this.db_url = db_url;
		this.db_user = db_user;
		this.db_pass = db_pass;
		this.Min_limit = min_limit;
		this.Max_Limit = maxLimit;
		this.InitialLimit = initial_limit;
		this.ValidateConnection = validateConnection;
		this.ConnectionWaitTimeout = connectionWaitTimeout;
		this.poolName = poolName;
		number_connection_pool = number_pool_connection;

		Properties prop = new Properties();
		prop.setProperty("MinLimit", Min_limit + "");
		prop.setProperty("InitialLimit", InitialLimit + "");
		prop.setProperty("MaxLimit", maxLimit + "");
		prop.setProperty("ValidateConnection", ValidateConnection);
		prop.setProperty("ConnectionWaitTimeout", ConnectionWaitTimeout + "");
		prop.setProperty("MaxStatementsLimit", max_statement + "");
		prop.setProperty("InactivityTimeout", DBConfig.InactivityTimeout);
		prop.setProperty("TimeToLiveTimeout", DBConfig.TimeToLiveTimeout);
		prop.setProperty("AbandonedConnectionTimeout",
				DBConfig.AbandonedConnectionTimeout);
		prop.setProperty("PropertyCheckInterval",
				DBConfig.PropertyCheckInterval);
		
		lstPool = new Hashtable<Integer, MysqlDataSource>();
		
		for (int i = 0; i < number_pool_connection; i++) {
			
			try {
				
				MysqlDataSource mySQLDS = new MysqlDataSource();
				mySQLDS.setURL(db_url);
				mySQLDS.setUser(db_user);
				mySQLDS.setPassword(db_pass);
				mySQLDS.setConnectTimeout(DBConfig.connectTimeout);
				mySQLDS.setSocketTimeout(DBConfig.socketTimeout);
				
				// ---
				lstPool.put(i, mySQLDS);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		nextPoolId = 0;
	}

	String db_driver;
	String db_url;
	String db_user;
	String db_pass;
	String poolName;
	int Min_limit;
	int Max_Limit;
	int number_connection_pool;
	int InitialLimit;
	String ValidateConnection;
	int ConnectionWaitTimeout;

	Hashtable<Integer, MysqlDataSource> lstPool = null;
	Integer nextPoolId = 0;

	public void refreshConnect() {
		System.out.println("-------------------------------------------------------");
		System.out.println("Start refreshConnect");
		for (int i = 0; i < lstPool.size(); i++) {
			
		}
		System.out.println("End refreshConnect");
		System.out.println("------------------------------------------------------------");
	}

	public java.sql.Connection getConnection() throws Exception {
		
		if (lstPool == null) {
			System.out.println("lstPool null");
			return null;
		}
		Connection conn = null;
		int re_try_time = 5;
		Exception ex = null;
		while (conn == null) {
			try {
				conn = lstPool.get(nextPoolId % number_connection_pool).getConnection();
			} catch (Exception e1) {
				e1.printStackTrace();
				conn = null;
				ex = e1;
			}
			nextPoolId++;
			if (nextPoolId >= number_connection_pool)
				nextPoolId = 0;
			try {
				Thread.sleep(50);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			re_try_time--;
			if (re_try_time < 0)
				break;
		}

		if (conn != null)
			return conn;
		else {
			if (ex != null)
				throw ex;
			else
				return null;
		}
	}

	public void releaseConnection(java.sql.Connection conn) {
		if (conn != null) {
			try {
				conn.close();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

//	public void listCacheInfos() {
//		for (int i = 0; i < number_connection_pool; i++)
//			try {
//				listCacheInfos(i);
//			} catch (SQLException e) {
//				e.printStackTrace();
//			}
//	}
//
//	public void listCacheInfos(int id_of_pool) throws SQLException {
//
//		OracleConnectionCacheManager occm = OracleConnectionCacheManager
//				.getConnectionCacheManagerInstance();
//		String CACHE_NAME = poolName + id_of_pool;
//		System.out.println(occm.getNumberOfAvailableConnections(CACHE_NAME
//				+ id_of_pool)
//				+ " connections are available in cache " + CACHE_NAME);
//		System.out.println(occm.getNumberOfActiveConnections(CACHE_NAME)
//				+ " connections are active");
//
//	}
}
