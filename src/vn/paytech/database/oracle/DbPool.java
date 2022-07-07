/*
 * DB RAC
 */
package vn.paytech.database.oracle;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import oracle.jdbc.pool.OracleConnectionCacheManager;
import vn.paytech.config.DBConfig;
import vn.paytech.database.oracle.DbConnection;

public class DbPool {

	/** The dbc. */
	// public static DBConfig dbc = new DBConfig();

	/** The Constant CACHE_NAME. */
	private final static String CACHE_NAME = "MYCACHE";

	/** The ods. */
	private static DbConnection dbcnn = null;
	// private static final Logger logger = Logger.getLogger(DBPool.class);

	static {
		// logger.info("Initialisation OracleDataSource");
		try {

			// DbConnection(String db_driver, String db_url, String
			// db_user,String db_pass, int min_limit, int maxLimit, int
			// max_idle,
			// int initial_limit, int InactiveConnectionTimeout,
			// String validateConnection, int connectionWaitTimeout,
			// int max_statement, String poolName)
			dbcnn = new DbConnection(DBConfig.db_driver, DBConfig.db_url,
					DBConfig.db_user, DBConfig.db_pass, DBConfig.min_limit,
					DBConfig.max_limit, DBConfig.max_idle,
					DBConfig.initial_limit, DBConfig.InactiveConnectionTimeout,
					DBConfig.ValidateConnection.toString(),
					DBConfig.ConnectionWaitTimeout,
					DBConfig.MaxStatementsLimit,
					DBConfig.number_pool_connection, DBConfig.ONSConfiguration,
					DBConfig.FastConnectionFailoverEnabled, DBConfig.poolName);

			// caching parms
			// ods.setConnectionCachingEnabled(true);
			// ods.setConnectionCacheName(CACHE_NAME);
			// Properties cacheProps = new Properties();
			// cacheProps.setProperty("MinLimit", dbc.min_limit + "");
			// cacheProps.setProperty("MaxLimit", dbc.max_limit + "");
			// cacheProps.setProperty("InitialLimit", dbc.initial_limit + "");
			// cacheProps.setProperty("ConnectionWaitTimeout",
			// dbc.ConnectionWaitTimeout + "");
			// cacheProps.setProperty("ValidateConnection",
			// dbc.ValidateConnection
			// + "");
			//
			// ods.setConnectionCacheProperties(cacheProps);

		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	/**
	 * private constructor for static class.
	 */
	private DbPool() {
	}

	public static Connection getConnection(){
		if (dbcnn == null) {
			System.out.println("OracleDataSource is null.");
		}
		Connection conn = null;		
		try {
			conn = dbcnn.getConnection();		
		} catch (Exception e) {
			e.printStackTrace();
		}
		return conn;
	}
	
	public static void refreshConnection()
	{
		if(dbcnn != null)
			dbcnn.refreshConnect();
	}

	/**
	 * Gets the connection.
	 * 
	 * @param env
	 *            the env
	 * @return the connection
	 * @throws SQLException
	 *             the sQL exception
	 */
	public static Connection getConnection(String env){
		//System.out.println("Request connection for " + env);
		if (dbcnn == null) {
			System.out.println("OracleDataSource is null.");
		}
		Connection conn = null;

		try {
			conn = dbcnn.getConnection();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return conn;
	}

	/**
	 * Close pooled connections.
	 * 
	 * @throws SQLException
	 *             the sQL exception
	 */

	/**
	 * List cache infos.
	 * 
	 * @throws SQLException
	 *             the sQL exception
	 */
	public static void listCacheInfos() throws SQLException {
		OracleConnectionCacheManager occm = OracleConnectionCacheManager
				.getConnectionCacheManagerInstance();
		System.out.println(occm.getNumberOfAvailableConnections(CACHE_NAME)
				+ " connections are available in cache " + CACHE_NAME);
		System.out.println(occm.getNumberOfActiveConnections(CACHE_NAME)
				+ " connections are active");

	}

	/**
	 * Release connection.
	 * 
	 * @param conn
	 *            the conn
	 * @param preStmt
	 *            the pre stmt
	 */
	public static void releaseConnection(Connection conn,
			PreparedStatement preStmt) {
		dbcnn.releaseConnection(conn);
	}

	/**
	 * Release connection.
	 * 
	 * @param conn
	 *            the conn
	 * @param preStmt
	 *            the pre stmt
	 * @param rs
	 *            the rs
	 */
	public static void releaseConnection(Connection conn,
			PreparedStatement preStmt, ResultSet rs) {

		releaseConnection(conn, preStmt);
	}

	/**
	 * Release connection.
	 * 
	 * @param conn
	 *            the conn
	 * @param preStmt
	 *            the pre stmt
	 */
	public static void releaseConnection(Connection conn,
			CallableStatement preStmt) {
		try {
			if (preStmt != null)
				preStmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		dbcnn.releaseConnection(conn);
	}


	public static void releaseConnection(Connection conn,
			CallableStatement preStmt, ResultSet rs) {
		try {
			if (rs != null) {
				rs.close();
			}
			releaseConnection(conn, preStmt);
		} catch (SQLException ex) {
			ex.printStackTrace();
		}
	}

	public static void releaseConnection(Connection conn,
			PreparedStatement preStmt, Statement stmt, ResultSet rs) {

		try {
			if (stmt != null) {
				stmt.close();
			}
			releaseConnection(conn, preStmt, rs);
		} catch (SQLException ex) {
			ex.printStackTrace();
		}
		try {
			if (rs != null) {
				rs.close();
			}
		} catch (SQLException ex) {
			ex.printStackTrace();
		}
	}

	public static void releaseConnection(Connection conn) {
		try {
			dbcnn.releaseConnection(conn);
		} finally {
			conn = null;
		}
	}
}
