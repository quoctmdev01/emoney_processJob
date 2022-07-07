package vn.paytech.database.oracle;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Hashtable;
import java.util.Properties;

import oracle.jdbc.pool.OracleConnectionCacheManager;
import oracle.jdbc.pool.OracleDataSource;
import oracle.ucp.UniversalConnectionPoolAdapter;
import oracle.ucp.UniversalConnectionPoolException;
import oracle.ucp.admin.UniversalConnectionPoolManager;
import oracle.ucp.admin.UniversalConnectionPoolManagerImpl;
import oracle.ucp.jdbc.PoolDataSource;
import oracle.ucp.jdbc.PoolDataSourceFactory;
import vn.paytech.config.DBConfig;

public class DbConnection {
	@Override
	public String toString() {
		return "DbConnection [db_driver=" + db_driver + ", db_url=" + db_url
				+ ", db_user=" + db_user + ", db_pass=" + db_pass
				+ ", poolName=" + poolName + ", Min_limit=" + Min_limit
				+ ", Max_Limit=" + Max_Limit + ", number_connection_pool="
				+ number_connection_pool + ", InitialLimit=" + InitialLimit
				+ ", ValidateConnection=" + ValidateConnection
				+ ", ConnectionWaitTimeout=" + ConnectionWaitTimeout + "]";
	}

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
		// this.number_connection_pool = number_connection_pool;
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

		if (DBConfig.usingUCP == false) {

			lstPool = new Hashtable<Integer, OracleDataSource>();
		} else {

			lstPoolUCP = new Hashtable<Integer, PoolDataSource>();
			try {
				ucpManager = UniversalConnectionPoolManagerImpl
						.getUniversalConnectionPoolManager();
			} catch (UniversalConnectionPoolException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		for (int i = 0; i < number_pool_connection; i++) {
			if (DBConfig.usingUCP == false) {
				OracleDataSource ods = null;
				ods = new OracleDataSource();
				ods.setURL(db_url);
				ods.setUser(db_user);
				ods.setPassword(db_pass);
				ods.setConnectionCachingEnabled(true);
				// ods.setMaxStatements(max_statement);
				ods.setConnectionCacheProperties(prop);
				if (FastConnectionFailoverEnabled) {
					ods.setFastConnectionFailoverEnabled(true);
					ods.setONSConfiguration(ONSConfiguration);
				}

				ods.setConnectionCacheName(poolName + i);

				occm = OracleConnectionCacheManager
						.getConnectionCacheManagerInstance();
				occm.createCache("occmcache_" + i, ods, prop);

				lstPool.put(i, ods);
			} else {
				PoolDataSource pool = null;
				pool = PoolDataSourceFactory.getPoolDataSource();
				pool.setConnectionPoolName(this.poolName + "_" + i);
				pool.setConnectionFactoryClassName(db_driver);
				pool.setURL(db_url);
				pool.setUser(db_user);
				pool.setPassword(db_pass);
				pool.setMinPoolSize(this.Min_limit);
				pool.setInitialPoolSize(InitialLimit);
				pool.setMaxIdleTime(max_idle);
				pool.setMaxPoolSize(Max_Limit);
				pool.setSQLForValidateConnection("select sysdate() from dual");
				pool.setValidateConnectionOnBorrow(true);
				pool.setInactiveConnectionTimeout(InactiveConnectionTimeout);
				pool.setConnectionWaitTimeout(ConnectionWaitTimeout);
				if (FastConnectionFailoverEnabled) {
					pool.setValidateConnectionOnBorrow(true);
					pool.setONSConfiguration(ONSConfiguration);
				}
				pool.setMaxStatements(max_statement);

				try {
					ucpManager
							.createConnectionPool((UniversalConnectionPoolAdapter) pool);
				} catch (UniversalConnectionPoolException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				lstPoolUCP.put(i, pool);
			}
		}
		nextPoolId = 0;

	}

	// private PooledConnection pool;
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
	// PoolDataSource pool = null;
	Hashtable<Integer, OracleDataSource> lstPool = null;
	Hashtable<Integer, PoolDataSource> lstPoolUCP = null;
	Integer nextPoolId = 0;
	OracleDataSource ods = null;
	OracleConnectionCacheManager occm;

	UniversalConnectionPoolManager ucpManager = null;

	public void refreshConnect() {
		System.out
				.println("-------------------------------------------------------");
		System.out.println("Start refreshConnect");
		if (DBConfig.usingUCP == false) {
			for (int i = 0; i < lstPool.size(); i++) {
				try {
					occm.refreshCache(
							"occmcache_" + i,
							OracleConnectionCacheManager.REFRESH_INVALID_CONNECTIONS);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			System.out.println("End refreshConnect");
			System.out
			.println("------------------------------------------------------------");
		}

	}

	public java.sql.Connection getConnection() throws Exception {
		if (DBConfig.usingUCP == false) {
			if (lstPool == null) {
				System.out.println("lstPool null");
				return null;
			}
			Connection conn = null;
			int re_try_time = 5;
			Exception ex = null;
			while (conn == null) {
				try {
					conn = lstPool.get(nextPoolId % number_connection_pool)
							.getConnection();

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
		} else {
			if (lstPoolUCP == null)
				return null;
			Connection conn = null;
			int re_try_time = 5;
			Exception ex = null;
			while (conn == null) {
				try {
					conn = lstPoolUCP.get(nextPoolId % number_connection_pool)
							.getConnection();
				} catch (Exception e1) {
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

	public void listCacheInfos() {
		for (int i = 0; i < number_connection_pool; i++)
			try {
				listCacheInfos(i);
			} catch (SQLException e) {
				e.printStackTrace();
			}
	}

	public void listCacheInfos(int id_of_pool) throws SQLException {

		OracleConnectionCacheManager occm = OracleConnectionCacheManager
				.getConnectionCacheManagerInstance();
		String CACHE_NAME = poolName + id_of_pool;
		System.out.println(occm.getNumberOfAvailableConnections(CACHE_NAME
				+ id_of_pool)
				+ " connections are available in cache " + CACHE_NAME);
		System.out.println(occm.getNumberOfActiveConnections(CACHE_NAME)
				+ " connections are active");

	}
}
