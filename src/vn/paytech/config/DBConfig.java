package vn.paytech.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import vn.paytech.config.rootConfig;

public class DBConfig{

	/* ================================================== */
	public static int MaxStatementsLimit = 0;

	public static String ONSConfiguration = null;

	public static boolean FastConnectionFailoverEnabled = false;

	public static int InactiveConnectionTimeout = 0;

	public static String db_driver = "oracle.jdbc.driver.OracleDriver";

	public static String db_url = "jdbc:oracle:thin:@//192.168.0.239:1521/DB239";

	public static String db_user = "mobile_topup_test";

	public static String db_pass = "mobiletopuptest";
	
	
	public static String poolName = "CardChargingGW";

	public static int min_limit = 2;

	public static int max_limit = 50;
	
	public static int  number_pool_connection = 5;

	public static int initial_limit = 2;

	public static int ConnectionWaitTimeout = 5;
	
	public static int TransactionTimeout = 30;	
	
	public static int Querytimer = 10000;
	
	public static int getConnectionRetryTime = 5;
	
	public static Boolean ValidateConnection = true;

	private static Properties properties = new Properties();
	
	public static rootConfig root = new rootConfig();
	
	public static String InactivityTimeout = "60";
	public static String TimeToLiveTimeout = "60";
	public static String AbandonedConnectionTimeout = "60";
	public static String PropertyCheckInterval = "60";
	
	public static int max_idle						= 60;
	public static int inactive_connection_timeout	= 60; 
	public static int max_statement					= 1000;

	public static int TimeToRefreshPool = 100;//second 
		
	public static boolean usingUCP;
			
	public static int connectTimeout = 60000;//second 
	public static int socketTimeout = 60000;//second 
	
	public static void loadProperties() throws IOException {

		String fileName = root.getRoot() + "/config/database.cfg";
		try
		{
			FileInputStream propsFile = new FileInputStream(fileName);
			properties.load(propsFile);
			propsFile.close();

			db_driver = properties.getProperty("db_driver", db_driver);
			db_url = properties.getProperty("db_url", db_url);
			db_user = properties.getProperty("db_user", db_user);
			db_pass = properties.getProperty("db_pass", db_pass);
						
			connectTimeout = getIntProperty("connectTimeout", connectTimeout);
			socketTimeout = getIntProperty("socketTimeout", socketTimeout);
			
			poolName = properties.getProperty("poolName", poolName);
			min_limit = getIntProperty("min_limit", min_limit);
			max_limit = getIntProperty("max_limit", max_limit);
			number_pool_connection = getIntProperty("number_pool_connection", number_pool_connection);
				
			initial_limit = getIntProperty("initial_limit", initial_limit);
			ConnectionWaitTimeout = getIntProperty("ConnectionWaitTimeout",		ConnectionWaitTimeout);
			ValidateConnection = getBoolProperty("ValidateConnection",			ValidateConnection);
			
			max_idle 						= getIntProperty("max_idle", max_idle);
			inactive_connection_timeout 	= getIntProperty("inactive_connection_timeout", inactive_connection_timeout);
			max_statement 					= getIntProperty("max_statement", max_statement);
									
			Querytimer = getIntProperty("Querytimer", Querytimer);
			
			getConnectionRetryTime = getIntProperty("getConnectionRetryTime", getConnectionRetryTime);
			
			MaxStatementsLimit = getIntProperty("MaxStatementsLimit", MaxStatementsLimit);

			ONSConfiguration = properties.getProperty("ONSConfiguration", ONSConfiguration);

			FastConnectionFailoverEnabled = getBoolProperty("FastConnectionFailoverEnabled", FastConnectionFailoverEnabled);

			InactiveConnectionTimeout = getIntProperty("InactiveConnectionTimeout", InactiveConnectionTimeout);
			
			usingUCP = getBoolProperty("usingUCP", usingUCP);
			
			InactivityTimeout = properties.getProperty("InactivityTimeout", InactivityTimeout);			
			TimeToLiveTimeout = properties.getProperty("TimeToLiveTimeout", TimeToLiveTimeout);
			AbandonedConnectionTimeout = properties.getProperty("AbandonedConnectionTimeout",AbandonedConnectionTimeout);
			PropertyCheckInterval = properties.getProperty("PropertyCheckInterval",PropertyCheckInterval);
			TimeToRefreshPool = getIntProperty("TimeToRefreshPool", TimeToRefreshPool);
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}

	static int getIntProperty(String propName, int defaultValue) {
		return Integer.parseInt(properties.getProperty(propName, Integer
				.toString(defaultValue)));
	}
	

	static boolean getBoolProperty(String propName, boolean defaultValue) {
		if (properties.getProperty(propName).equalsIgnoreCase("true")) return true;
		else if (properties.getProperty(propName).equalsIgnoreCase("false")) return false;
		else return defaultValue;
	}

	static {
		try {
			loadProperties();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}	
}
