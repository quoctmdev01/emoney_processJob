package vn.paytech.config;

import java.util.ArrayList;

import org.jpos.iso.ISOException;
import org.jpos.iso.packager.GenericPackager;

import vn.paytech.config.MainConfig;
import vn.paytech.utilities.BaseConfig;

public class MainConfig extends BaseConfig {
	
	private final static String CONFIG_PATH 	= "config/application.cfg";
	public final static String kCoreByteCharset = "US-ASCII";
	public final static String TELCO 			= "VMS";
	//
	public static String 	REDIS_HOST 					= 	"";
	public static String 	REDIS_PASSWORD				= 	"";
	public static int 		REDIS_AUTH 					= 	0;
	public static int 		REDIS_PORT 					= 	6379;
	public static int 		REDIS_DB 					= 	0;
	public static int 		REDIS_TIMEOUT				= 	60;
	//
	public static ArrayList<String> ALERT_PHONE_RECEIVERS = new ArrayList<String>();
	public static ArrayList<String> ALERT_EMAIL_RECEIVERS = new ArrayList<String>();
	public static ArrayList<String> ALERT_EMAIL_PRIVATES  = new ArrayList<String>();
	public static String 	ALERT_USER 					= 	"";
	public static String 	ALERT_NAME					= 	"";
	public static String 	ALERT_PASS 					= 	"";
	public static String 	ALERT_HOST 					= 	"";
	public static String 	ALERT_PORT 					= 	"";
	//
	public static int 		DEBUG_CONSOLE 				= 	1;
	public static int 		DEBUG_FILE 					= 	1;
	public static int 		DEPLOY 						= 	0;

	//
	public static ArrayList<String> list_axis_fault_fail_msgs = new ArrayList<String>();
	public static int 		MAX_ROUND_PROCESS			= 	1;
	public static int 		MAX_THREAD_PROCESS			= 	1;
	public static int 		IS_RUNNING 					= 	1;
	//
	public static String 	ECOLLECT_MAIN_URL			= 	"";
	public static int 		ECOLLECT_MAIN_TIMEOUT		=	60;
	public static String 	CLIENT_ID					= 	"";
	public static String 	CLIENT_KEY					= 	"";
	//
	public static int 		TIME_LOAD_REQUESTS			=	30;
	public static int 		MAX_REQUEST_LOAD			=	10000;
	public static int 		LIMIT_TIMEOUT_REQUEST		=	1440;
	//
	public static int 		TIME_RELOAD_CONFIG			=	30;
	public static int 		TIME_LOAD_TRANSACTION		=	30;
	public static int 		TIME_RELOAD_TRANSACTION		=	10;
	public static int 		TIME_DELAY_PER_TRANSACTION	=	30;
	public static int 		MAX_TRANSACTION_LOAD		=	1000;
	//
	public static int 		ALLOW_REQ_PROCESSOR			=	1;
	public static int 		ALLOW_RCK_PROCESSOR			=	1;
	public static int 		ALLOW_RYT_PROCESSOR			=	1;
	public static int 		ALLOW_REV_PROCESSOR			=	1;
	//
	public static int 		LIMIT_NUMBER_REQ_PROCESS	=	1;
	public static int 		LIMIT_NUMBER_RCK_PROCESS	=	1;
	public static int 		LIMIT_NUMBER_RYT_PROCESS	=	1;
	public static int 		LIMIT_NUMBER_REV_PROCESS	=	1;
	//
	public static int 		MAX_ROUND_REQ_PROCESS		=	100;
	public static int 		MAX_THREAD_REQ_PROCESS		=	10;
	public static int 		MAX_ROUND_RCK_PROCESS		=	100;
	public static int 		MAX_THREAD_RCK_PROCESS		=	10;
	public static int 		MAX_ROUND_RYT_PROCESS		=	100;
	public static int 		MAX_THREAD_RYT_PROCESS		=	10;
	public static int 		MAX_ROUND_REV_PROCESS		=	100;
	public static int 		MAX_THREAD_REV_PROCESS		=	10;
	
	public static int		CHANNEL_LOCKED_DELAY		=	300;
	public static String 	CHANNEL_LOCKED_CODES		= 	"[409][409]";
	
	//
	public static String    MYPOINT_URL					=	"";
	public static String    MYPOINT_API_USER			=	"";
	public static String    MYPOINT_API_PASS			=	"";
	public static int		MYPOINT_TIMEOUT				=	60;
	public static int 		TIME_RELOAD_SCAN_REWARD		=	30;
	public static int 		TIME_RELOAD_REWARD			=	300;
	public static String    DAY_START_REWARD			=   "";
	public static int 		ALLOW_SCAN_PROCESSOR		=	1;
	public static int 		ALLOW_REWARD_PROCESSOR		=	1;
	public static int 		TIME_RETRY					=	1;
	public static String    PRODUCT_ID					=	"";
	public static String    SOURCE						=	"";
	public static int 		MAX_ROUND_SCAN_PROCESS		=	100;
	public static int 		MAX_THREAD_SCAN_PROCESS		=	100;
	public static int 		MAX_ROUND_REWARD_PROCESS	=	100;
	public static int 		MAX_THREAD_REWARD_PROCESS	=	100;
	public static int 		LIMIT_AMOUNT				=	100000000;
	
	public static int 		LIMIT_NUMBER_PEN_PROCESS	=	1;
	public static int 		TIME_RELOAD_EXEC_PAYMENT 	=	30;
	public static int 		ALLOW_PEN_PROCESSOR			=	1;
	public static int 		MAX_ROUND_PEN_PROCESS		=	100;
	public static int       TIME_DELAY_EXEC_PAYMENT		=	30;
	public static int 		MAX_EXEC_PAYMENT_LOAD		=	1000;
	
	public static String 	FORMATTER_DATETIME			=	"yyyyMMddHHmmss";
	public static int 		PROXY_GW_TIMEOUT			=	60;
	public static String 	URL_PROXY_GW				=	"";
	
	public static int 		ALLOW_VOC_PROCESSOR			=	1;
	public static int 		LIMIT_NUMBER_VOC_PROCESS	=	1500;
	public static int 		MAX_ROUND_VOC_PROCESS		=	100;
	public static int 		MAX_THREAD_VOC_PROCESS		=	10;
	
	public static int LIMIT_NUMBER_PEN_PINCODE_PROCESS	=	1;
	public static int 	TIME_DELAY_PER_PINCODE_EXPIRES	=	30;
	public static int 		MAX_PINCODE_EXPIRES_LOAD	=	1000;
	
	public static int 		TIME_RELOAD_PINCODE_EXPIRE	=	10;
	public static int MAX_ROUND_PEN_PINCODE_PROCESS		=	100;
	public static int MAX_THREAD_PEN_PINCODE_PROCESS    =	10;
	public static int 		ALLOW_PEN_PINCODE_PROCESSOR	=	1;
	
	public static int 		ALLOW_PAYMENT_AUTO_PROCESSOR	=	1;
	public static int 		TIME_RELOAD_PAYMENT_AUTO	=	300;
	public static int 		LIMIT_NOTI_TELE				=	3;
	public static int 		TIME_RELOAD_ACCOUNTS		=	30;
	public static int 		MINUTE_START_TIME_PAYMENT	=	5;
	public static int 		MINUTE_CONFIRM_TIME_PAYMENT	=	5;
	public static int 		MINUTE_START_TIME_RESET		=	5;
	
	
	public static String 	PROVIDER_HUB_URL			= 	"";
	public static int 		PROVIDER_HUB_TIMEOUT		=	60;
	
	public static int 		TIME_SLEEP_PAYMENT_AUTO				=	5;
	public static int 		TIME_RELOAD_ORDER_PAYMENT   		= 	30;
	public static int 		TIME_DELAY_ORDER_PAYMENT            = 	60;
	public static int		MAX_ORDER_PAYMENT_LOAD              = 	2500;

	public static int		ALLOW_SUC_SENDMAIL_PROCESSOR        = 	1;
	public static int		MAX_ROUND_SUC_SENDMAIL_PROCESSOR    = 	100;
	public static int		MAX_THREAD_SUC_SENDMAIL_PROCESSOR   = 	10;
	public static int		LIMIT_NUMBER_SUC_SENDMAIL_PROCESSOR = 	5;
	
	public static int		ALLOW_REA_SENDMAIL_PROCESSOR        = 	1;
	public static int		MAX_ROUND_REA_SENDMAIL_PROCESSOR    = 	100;
	public static int		MAX_THREAD_REA_SENDMAIL_PROCESSOR   = 	10;
	public static int		LIMIT_NUMBER_REA_SENDMAIL_PROCESSOR = 	5;
	
	public static int		REPORT_BOT_ID   					= 	10;
	public static int		REPORT_GROUP_ID 					= 	5;
	
	public static int		TIME_RELOAD_CONTRACT_REG       		= 	1;
	public static int		MAX_CONTRACT_REG_LOAD               = 	200;
	public static int		TIME_DELAY_CONTRACT_REG             = 	120;
	
	public static int		ALLOW_REGISTER_PROCESSOR            = 	1;
	public static int		MAX_ROUND_REGISTER_PROCESSOR    	= 	10;
	public static int		MAX_THREAD_REGISTER_PROCESSOR   	= 	5;
	public static int		LIMIT_NUMBER_REGISTER_PROCESSOR   	= 	5;
	
	public static int		ALLOW_UNREGISTER_PROCESSOR        	= 	1;
	public static int		MAX_ROUND_UNREGISTER_PROCESSOR    	= 	10;
	public static int		MAX_THREAD_UNREGISTER_PROCESSOR   	= 	5;
	public static int		LIMIT_NUMBER_UNREGISTER_PROCESSOR   = 	5;
	
	public static int		ALLOW_INQUIRY_PROCESSOR        		= 	1;
	public static int		MAX_ROUND_INQUIRY_PROCESSOR    		= 	10;
	public static int		MAX_THREAD_INQUIRY_PROCESSOR   		= 	5;
	public static int		LIMIT_NUMBER_INQUIRY_PROCESSOR   	= 	5;
	
	public static int TIME_RELOAD_CANCEL_LOG 					=   30;
	public static int MAX_CANCEL_LOG_LOAD 						=   200;
	public static int TIME_DELAY_CANCEL_LOG 					=   120;

	public static int ALLOW_INQUIRY_CANCEL_LOG 					=   1;
	public static int MAX_ROUND_INQUIRY_CANCEL_LOG 				= 	5;
	public static int MAX_THREAD_INQUIRY_CANCEL_LOG 			=	2;
	public static int LIMIT_NUMBER_INQUIRY_CANCEL_LOG 			=   100;
	
	
	public static int 	 MINUTE_SEND_TIME_MAIL					=	30;
	
	public static int    MINUTE_END_TIME_REA					=   30;
	public static int    PAYAUTO_MAX_BATCH_AMOUNT				=   700000;
	public static int    PAYAUTO_MAX_BATCH_COUNT				=   10;
	
	public static int    LIMIT_NUMBER_REQ_BILLING_JOB			=   10;
	public static int    MAX_BILLING_JOB_LOAD					=   1000;
	public static int 	 MAX_THREAD_REQ_BILLING_JOB_PROCESS		=	10;
	public static int 	 MAX_ROUND_REQ_BILLING_JOB_PROCESS		=	100;
			

			
		

			
			
			
	
	//
	@Override
	protected void getAllParas() {
		
		
		TIME_LOAD_REQUESTS 			= getInt("TIME_LOAD_REQUESTS", 						TIME_LOAD_REQUESTS);
		MAX_REQUEST_LOAD 			= getInt("MAX_REQUEST_LOAD", 						MAX_REQUEST_LOAD);
		LIMIT_TIMEOUT_REQUEST 		= getInt("LIMIT_TIMEOUT_REQUEST", 					LIMIT_TIMEOUT_REQUEST);
		CHANNEL_LOCKED_DELAY 		= getInt("CHANNEL_LOCKED_DELAY", 					CHANNEL_LOCKED_DELAY);
		CHANNEL_LOCKED_CODES 		= properties.getProperty("CHANNEL_LOCKED_CODES", 	CHANNEL_LOCKED_CODES).trim();
		//
		ECOLLECT_MAIN_URL 			= properties.getProperty("ECOLLECT_MAIN_URL", 		ECOLLECT_MAIN_URL).trim();
		ECOLLECT_MAIN_TIMEOUT 		= getInt("ECOLLECT_MAIN_TIMEOUT", 					ECOLLECT_MAIN_TIMEOUT);
		CLIENT_ID 					= properties.getProperty("CLIENT_ID", 		CLIENT_ID).trim();
		CLIENT_KEY 					= properties.getProperty("CLIENT_KEY", 		CLIENT_KEY).trim();
		//
		TIME_LOAD_TRANSACTION 		= getInt("TIME_LOAD_TRANSACTION", 			TIME_LOAD_TRANSACTION);
		TIME_RELOAD_TRANSACTION 	= getInt("TIME_RELOAD_TRANSACTION", 		TIME_RELOAD_TRANSACTION);
		TIME_DELAY_PER_TRANSACTION 	= getInt("TIME_DELAY_PER_TRANSACTION", 		TIME_DELAY_PER_TRANSACTION);
		MAX_TRANSACTION_LOAD 		= getInt("MAX_TRANSACTION_LOAD", 			MAX_TRANSACTION_LOAD);
		//
		LIMIT_NUMBER_REQ_PROCESS 	= getInt("LIMIT_NUMBER_REQ_PROCESS", 		LIMIT_NUMBER_REQ_PROCESS);
		LIMIT_NUMBER_RCK_PROCESS 	= getInt("LIMIT_NUMBER_RCK_PROCESS", 		LIMIT_NUMBER_RCK_PROCESS);
		LIMIT_NUMBER_RYT_PROCESS 	= getInt("LIMIT_NUMBER_RYT_PROCESS", 		LIMIT_NUMBER_RYT_PROCESS);
		LIMIT_NUMBER_REV_PROCESS 	= getInt("LIMIT_NUMBER_REV_PROCESS", 		LIMIT_NUMBER_REV_PROCESS);
		//
		ALLOW_REQ_PROCESSOR 		= getInt("ALLOW_REQ_PROCESSOR", 			ALLOW_REQ_PROCESSOR);
		ALLOW_RCK_PROCESSOR 		= getInt("ALLOW_RCK_PROCESSOR", 			ALLOW_RCK_PROCESSOR);
		ALLOW_RYT_PROCESSOR 		= getInt("ALLOW_RYT_PROCESSOR", 			ALLOW_RYT_PROCESSOR);
		ALLOW_REV_PROCESSOR 		= getInt("ALLOW_REV_PROCESSOR", 			ALLOW_REV_PROCESSOR);
		//
		MAX_ROUND_REQ_PROCESS 		= getInt("MAX_ROUND_REQ_PROCESS", 			MAX_ROUND_REQ_PROCESS);
		MAX_THREAD_REQ_PROCESS 		= getInt("MAX_THREAD_REQ_PROCESS", 			MAX_THREAD_REQ_PROCESS);
		MAX_ROUND_RCK_PROCESS 		= getInt("MAX_ROUND_RCK_PROCESS", 			MAX_ROUND_RCK_PROCESS);
		MAX_THREAD_RCK_PROCESS 		= getInt("MAX_THREAD_RCK_PROCESS", 			MAX_THREAD_RCK_PROCESS);
		MAX_ROUND_RYT_PROCESS 		= getInt("MAX_ROUND_RYT_PROCESS", 			MAX_ROUND_RYT_PROCESS);
		MAX_THREAD_RYT_PROCESS 		= getInt("MAX_THREAD_RYT_PROCESS", 			MAX_THREAD_RYT_PROCESS);
		MAX_ROUND_REV_PROCESS 		= getInt("MAX_ROUND_REV_PROCESS", 			MAX_ROUND_REV_PROCESS);
		MAX_THREAD_REV_PROCESS 		= getInt("MAX_THREAD_REV_PROCESS", 			MAX_THREAD_REV_PROCESS);
		//
		MAX_ROUND_PROCESS 			= getInt("MAX_ROUND_PROCESS", 				MAX_ROUND_PROCESS);
		MAX_THREAD_PROCESS 			= getInt("MAX_THREAD_PROCESS", 				MAX_THREAD_PROCESS);
		TIME_RELOAD_CONFIG 			= getInt("TIME_RELOAD_CONFIG", 				TIME_RELOAD_CONFIG);
		IS_RUNNING 					= getInt("IS_RUNNING", 						IS_RUNNING);
		//
		REDIS_HOST 					= properties.getProperty("REDIS_HOST", 		REDIS_HOST).trim();
		REDIS_PASSWORD 				= properties.getProperty("REDIS_PASSWORD", 	REDIS_PASSWORD).trim();
		REDIS_PORT	 				= getInt("REDIS_PORT", 						REDIS_PORT);
		REDIS_AUTH	 				= getInt("REDIS_AUTH", 						REDIS_AUTH);
		REDIS_DB	 				= getInt("REDIS_DB", 						REDIS_DB);
		REDIS_TIMEOUT 				= getInt("REDIS_TIMEOUT", 					REDIS_TIMEOUT);
		//
		DEBUG_CONSOLE 				= getInt("DEBUG_CONSOLE", 					DEBUG_CONSOLE);
		DEBUG_FILE 					= getInt("DEBUG_FILE", 						DEBUG_FILE);
		DEPLOY 						= getInt("DEPLOY", 							DEPLOY);
		//
		ALERT_PHONE_RECEIVERS 		= getList("ALERT_PHONE_RECEIVERS");
		ALERT_EMAIL_RECEIVERS 		= getList("ALERT_EMAIL_RECEIVERS"); // ALERT_EMAIL_PRIVATES
		ALERT_EMAIL_PRIVATES 		= getList("ALERT_EMAIL_PRIVATES"); // ALERT_EMAIL_PRIVATES
		ALERT_USER 					= properties.getProperty("ALERT_USER", 		ALERT_USER).trim();
		ALERT_NAME 					= properties.getProperty("ALERT_NAME", 		ALERT_NAME).trim();
		ALERT_PASS 					= properties.getProperty("ALERT_PASS", 		ALERT_PASS).trim();
		ALERT_HOST 					= properties.getProperty("ALERT_HOST", 		ALERT_HOST).trim();
		ALERT_PORT 					= properties.getProperty("ALERT_PORT", 		ALERT_PORT).trim();
		//
		list_axis_fault_fail_msgs 	= getList("list_axis_fault_fail_msgs");
		//
		MYPOINT_URL 				= properties.getProperty("MYPOINT_URL", 		MYPOINT_URL).trim();
		MYPOINT_API_USER 			= properties.getProperty("MYPOINT_API_USER", 	MYPOINT_URL).trim();
		MYPOINT_API_PASS 			= properties.getProperty("MYPOINT_API_PASS", 	MYPOINT_API_PASS).trim();
		MYPOINT_TIMEOUT 			= getInt("MYPOINT_TIMEOUT", 					MYPOINT_TIMEOUT);
		TIME_RELOAD_SCAN_REWARD		= getInt("TIME_RELOAD_SCAN_REWARD", 			TIME_RELOAD_SCAN_REWARD);
		DAY_START_REWARD			= properties.getProperty("DAY_START_REWARD", 	DAY_START_REWARD).trim();
		ALLOW_SCAN_PROCESSOR		= getInt("ALLOW_SCAN_PROCESSOR", 				ALLOW_SCAN_PROCESSOR);
		ALLOW_REWARD_PROCESSOR		= getInt("ALLOW_REWARD_PROCESSOR", 				ALLOW_REWARD_PROCESSOR);
		TIME_RETRY					= getInt("TIME_RETRY", 				     		TIME_RETRY);
		PRODUCT_ID					= properties.getProperty("PRODUCT_ID", 			PRODUCT_ID).trim();
		TIME_RELOAD_REWARD			= getInt("TIME_RELOAD_REWARD", 					TIME_RELOAD_REWARD);
		SOURCE						= properties.getProperty("SOURCE", 				SOURCE).trim();
		MAX_ROUND_SCAN_PROCESS		= getInt("MAX_ROUND_SCAN_PROCESS", 				MAX_ROUND_SCAN_PROCESS);
		MAX_THREAD_SCAN_PROCESS		= getInt("MAX_THREAD_SCAN_PROCESS", 			MAX_THREAD_SCAN_PROCESS);
		MAX_ROUND_REWARD_PROCESS	= getInt("MAX_ROUND_REWARD_PROCESS", 			MAX_ROUND_REWARD_PROCESS);
		MAX_THREAD_REWARD_PROCESS	= getInt("MAX_THREAD_REWARD_PROCESS", 			MAX_THREAD_REWARD_PROCESS);
		LIMIT_AMOUNT				= getInt("LIMIT_AMOUNT", 			 			LIMIT_AMOUNT);
		
		TIME_RELOAD_EXEC_PAYMENT	= getInt("TIME_RELOAD_EXEC_PAYMENT", 			TIME_RELOAD_EXEC_PAYMENT);
		ALLOW_PEN_PROCESSOR			= getInt("ALLOW_PEN_PROCESSOR", 				ALLOW_PEN_PROCESSOR);	
		MAX_ROUND_PEN_PROCESS		= getInt("MAX_ROUND_PEN_PROCESS", 				MAX_ROUND_PEN_PROCESS);	
		PROXY_GW_TIMEOUT			= getInt("PROXY_GW_TIMEOUT", 					PROXY_GW_TIMEOUT);	
		LIMIT_NUMBER_PEN_PROCESS	= getInt("LIMIT_NUMBER_PEN_PROCESS", 			LIMIT_NUMBER_PEN_PROCESS);	
		TIME_DELAY_EXEC_PAYMENT		= getInt("TIME_DELAY_EXEC_PAYMENT", 			TIME_DELAY_EXEC_PAYMENT);	
		MAX_EXEC_PAYMENT_LOAD		= getInt("MAX_EXEC_PAYMENT_LOAD", 				MAX_EXEC_PAYMENT_LOAD);	
		URL_PROXY_GW				= properties.getProperty("URL_PROXY_GW", 		URL_PROXY_GW).trim();
		
		ALLOW_VOC_PROCESSOR			= getInt("ALLOW_VOC_PROCESSOR", 				ALLOW_VOC_PROCESSOR);	
		LIMIT_NUMBER_VOC_PROCESS	= getInt("LIMIT_NUMBER_VOC_PROCESS", 			LIMIT_NUMBER_VOC_PROCESS);	
		MAX_ROUND_VOC_PROCESS		= getInt("MAX_ROUND_VOC_PROCESS", 				MAX_ROUND_VOC_PROCESS);	
		TIME_DELAY_PER_PINCODE_EXPIRES			= getInt("TIME_DELAY_PER_PINCODE_EXPIRES", 					TIME_DELAY_PER_PINCODE_EXPIRES);	
		LIMIT_NUMBER_PEN_PINCODE_PROCESS		= getInt("LIMIT_NUMBER_PEN_PINCODE_PROCESS", 				LIMIT_NUMBER_PEN_PINCODE_PROCESS);	
		MAX_PINCODE_EXPIRES_LOAD				= getInt("MAX_PINCODE_EXPIRES_LOAD", 						MAX_PINCODE_EXPIRES_LOAD);	
		TIME_RELOAD_PINCODE_EXPIRE				= getInt("TIME_RELOAD_PINCODE_EXPIRE", 						TIME_RELOAD_PINCODE_EXPIRE);	
		MAX_ROUND_PEN_PINCODE_PROCESS			= getInt("MAX_ROUND_PEN_PINCODE_PROCESS", 					MAX_ROUND_PEN_PINCODE_PROCESS);	
		MAX_THREAD_PEN_PINCODE_PROCESS			= getInt("MAX_THREAD_PEN_PINCODE_PROCESS", 					MAX_THREAD_PEN_PINCODE_PROCESS);	
		ALLOW_PEN_PINCODE_PROCESSOR				= getInt("ALLOW_PEN_PINCODE_PROCESSOR", 					ALLOW_PEN_PINCODE_PROCESSOR);
		
		ALLOW_PAYMENT_AUTO_PROCESSOR			= getInt("ALLOW_PAYMENT_AUTO_PROCESSOR",	ALLOW_PAYMENT_AUTO_PROCESSOR);	
		TIME_RELOAD_PAYMENT_AUTO				= getInt("TIME_RELOAD_PAYMENT_AUTO",		TIME_RELOAD_PAYMENT_AUTO);	
		LIMIT_NOTI_TELE							= getInt("LIMIT_NOTI_TELE", 				LIMIT_NOTI_TELE);	
		TIME_RELOAD_ACCOUNTS 					= getInt("TIME_RELOAD_ACCOUNTS", 			TIME_RELOAD_ACCOUNTS);
		MINUTE_START_TIME_PAYMENT 				= getInt("MINUTE_START_TIME_PAYMENT", 			MINUTE_START_TIME_PAYMENT);
		MINUTE_CONFIRM_TIME_PAYMENT 			= getInt("MINUTE_CONFIRM_TIME_PAYMENT", 		MINUTE_CONFIRM_TIME_PAYMENT);
		MINUTE_START_TIME_RESET 				= getInt("MINUTE_START_TIME_RESET", 			MINUTE_START_TIME_RESET);

		LIMIT_NOTI_TELE				= getInt("LIMIT_NOTI_TELE", 				LIMIT_NOTI_TELE);	
		TIME_RELOAD_ACCOUNTS 		= getInt("TIME_RELOAD_ACCOUNTS", 			TIME_RELOAD_ACCOUNTS);
		
		PROVIDER_HUB_URL			= 	properties.getProperty("PROVIDER_HUB_URL", 		PROVIDER_HUB_URL).trim();
		PROVIDER_HUB_TIMEOUT		=	getInt("PROVIDER_HUB_TIMEOUT", 					PROVIDER_HUB_TIMEOUT);
		
		TIME_RELOAD_ORDER_PAYMENT			= getInt("TIME_RELOAD_ORDER_PAYMENT", 			TIME_RELOAD_ORDER_PAYMENT);	
		TIME_DELAY_ORDER_PAYMENT			= getInt("TIME_DELAY_ORDER_PAYMENT", 			TIME_DELAY_ORDER_PAYMENT);	
		MAX_ORDER_PAYMENT_LOAD				= getInt("MAX_ORDER_PAYMENT_LOAD", 				MAX_ORDER_PAYMENT_LOAD);
		
		ALLOW_SUC_SENDMAIL_PROCESSOR		= getInt("ALLOW_SUC_SENDMAIL_PROCESSOR", 		ALLOW_SUC_SENDMAIL_PROCESSOR);	
		MAX_ROUND_SUC_SENDMAIL_PROCESSOR	= getInt("MAX_ROUND_SUC_SENDMAIL_PROCESSOR", 	MAX_ROUND_SUC_SENDMAIL_PROCESSOR);	
		MAX_THREAD_SUC_SENDMAIL_PROCESSOR	= getInt("MAX_THREAD_SUC_SENDMAIL_PROCESSOR", 	MAX_THREAD_SUC_SENDMAIL_PROCESSOR);	
		LIMIT_NUMBER_SUC_SENDMAIL_PROCESSOR	= getInt("LIMIT_NUMBER_SUC_SENDMAIL_PROCESSOR", LIMIT_NUMBER_SUC_SENDMAIL_PROCESSOR);
		
		ALLOW_REA_SENDMAIL_PROCESSOR		= getInt("ALLOW_REA_SENDMAIL_PROCESSOR", 		ALLOW_REA_SENDMAIL_PROCESSOR);	
		MAX_ROUND_REA_SENDMAIL_PROCESSOR	= getInt("MAX_ROUND_REA_SENDMAIL_PROCESSOR", 	MAX_ROUND_REA_SENDMAIL_PROCESSOR);	
		MAX_THREAD_REA_SENDMAIL_PROCESSOR	= getInt("MAX_THREAD_REA_SENDMAIL_PROCESSOR", 	MAX_THREAD_REA_SENDMAIL_PROCESSOR);	
		LIMIT_NUMBER_REA_SENDMAIL_PROCESSOR	= getInt("LIMIT_NUMBER_REA_SENDMAIL_PROCESSOR", LIMIT_NUMBER_REA_SENDMAIL_PROCESSOR);
		
		REPORT_BOT_ID						= getInt("REPORT_BOT_ID", 	REPORT_BOT_ID);	
		REPORT_GROUP_ID						= getInt("REPORT_GROUP_ID", REPORT_GROUP_ID);
		
		TIME_RELOAD_CONTRACT_REG			= getInt("TIME_RELOAD_CONTRACT_REG", 			TIME_RELOAD_CONTRACT_REG);	
		MAX_CONTRACT_REG_LOAD				= getInt("MAX_CONTRACT_REG_LOAD", 				MAX_CONTRACT_REG_LOAD);
		TIME_DELAY_CONTRACT_REG				= getInt("TIME_DELAY_CONTRACT_REG", 			TIME_DELAY_CONTRACT_REG);
		
		ALLOW_REGISTER_PROCESSOR			= getInt("ALLOW_REGISTER_PROCESSOR", 			ALLOW_REGISTER_PROCESSOR);	
		MAX_ROUND_REGISTER_PROCESSOR		= getInt("MAX_ROUND_REGISTER_PROCESSOR", 		MAX_ROUND_REGISTER_PROCESSOR);	
		MAX_THREAD_REGISTER_PROCESSOR		= getInt("MAX_THREAD_REGISTER_PROCESSOR", 		MAX_THREAD_REGISTER_PROCESSOR);	
		LIMIT_NUMBER_REGISTER_PROCESSOR		= getInt("LIMIT_NUMBER_REGISTER_PROCESSOR", 	LIMIT_NUMBER_REGISTER_PROCESSOR);	
			
		ALLOW_UNREGISTER_PROCESSOR			= getInt("ALLOW_UNREGISTER_PROCESSOR", 			ALLOW_UNREGISTER_PROCESSOR);	
		MAX_ROUND_REGISTER_PROCESSOR		= getInt("MAX_ROUND_REGISTER_PROCESSOR", 		MAX_ROUND_REGISTER_PROCESSOR);	
		MAX_THREAD_REGISTER_PROCESSOR		= getInt("MAX_THREAD_REGISTER_PROCESSOR", 		MAX_THREAD_REGISTER_PROCESSOR);	
		LIMIT_NUMBER_UNREGISTER_PROCESSOR	= getInt("LIMIT_NUMBER_UNREGISTER_PROCESSOR", 		LIMIT_NUMBER_UNREGISTER_PROCESSOR);	
		
		ALLOW_INQUIRY_PROCESSOR				= getInt("ALLOW_INQUIRY_PROCESSOR", 			ALLOW_INQUIRY_PROCESSOR);	
		MAX_ROUND_INQUIRY_PROCESSOR			= getInt("MAX_ROUND_INQUIRY_PROCESSOR", 		MAX_ROUND_INQUIRY_PROCESSOR);	
		MAX_THREAD_INQUIRY_PROCESSOR		= getInt("MAX_THREAD_INQUIRY_PROCESSOR", 		MAX_THREAD_INQUIRY_PROCESSOR);	
		LIMIT_NUMBER_INQUIRY_PROCESSOR		= getInt("LIMIT_NUMBER_INQUIRY_PROCESSOR", 		LIMIT_NUMBER_INQUIRY_PROCESSOR);	
		
		TIME_RELOAD_CANCEL_LOG				= getInt("TIME_RELOAD_CANCEL_LOG", 				TIME_RELOAD_CANCEL_LOG);	
		MAX_CANCEL_LOG_LOAD					= getInt("MAX_CANCEL_LOG_LOAD", 				MAX_CANCEL_LOG_LOAD);	
		TIME_DELAY_CANCEL_LOG				= getInt("TIME_DELAY_CANCEL_LOG", 				TIME_DELAY_CANCEL_LOG);	
		ALLOW_INQUIRY_CANCEL_LOG			= getInt("ALLOW_INQUIRY_CANCEL_LOG", 			ALLOW_INQUIRY_CANCEL_LOG);	
		MAX_ROUND_INQUIRY_CANCEL_LOG		= getInt("MAX_ROUND_INQUIRY_CANCEL_LOG", 		MAX_ROUND_INQUIRY_CANCEL_LOG);	
		MAX_THREAD_INQUIRY_CANCEL_LOG		= getInt("MAX_THREAD_INQUIRY_CANCEL_LOG", 		MAX_THREAD_INQUIRY_CANCEL_LOG);	
		LIMIT_NUMBER_INQUIRY_CANCEL_LOG		= getInt("LIMIT_NUMBER_INQUIRY_CANCEL_LOG", 	LIMIT_NUMBER_INQUIRY_CANCEL_LOG);	
		
		MINUTE_SEND_TIME_MAIL				= getInt("MINUTE_SEND_TIME_MAIL", 	MINUTE_SEND_TIME_MAIL);	
		MINUTE_END_TIME_REA					= getInt("MINUTE_END_TIME_REA", 	MINUTE_END_TIME_REA);	
		PAYAUTO_MAX_BATCH_AMOUNT            = getInt("PAYAUTO_MAX_BATCH_AMOUNT", 	PAYAUTO_MAX_BATCH_AMOUNT);	
		PAYAUTO_MAX_BATCH_COUNT             = getInt("PAYAUTO_MAX_BATCH_COUNT", 	PAYAUTO_MAX_BATCH_COUNT);
		LIMIT_NUMBER_REQ_BILLING_JOB        = getInt("LIMIT_NUMBER_REQ_BILLING_JOB", LIMIT_NUMBER_REQ_BILLING_JOB);
		MAX_BILLING_JOB_LOAD                = getInt("MAX_BILLING_JOB_LOAD", MAX_BILLING_JOB_LOAD);
		MAX_THREAD_REQ_BILLING_JOB_PROCESS  = getInt("MAX_THREAD_REQ_BILLING_JOB_PROCESS", MAX_THREAD_REQ_BILLING_JOB_PROCESS);
		MAX_ROUND_REQ_BILLING_JOB_PROCESS   = getInt("MAX_ROUND_REQ_BILLING_JOB_PROCESS", MAX_ROUND_REQ_BILLING_JOB_PROCESS);
		

	}	
	
	public static boolean recognizeAxisFaultIsFail(Exception e) {
		try {
			if (e == null || e.getMessage() == null)
				return false;
			if (list_axis_fault_fail_msgs == null
					|| list_axis_fault_fail_msgs.size() == 0) {
				if (e.getMessage().toLowerCase().contains("connection refused")
						|| e.getMessage().toLowerCase().contains("not found")
						|| e.getMessage().toLowerCase()
								.contains("internal server error")) {
					return true;
				}
			} else {
				for (int i = 0; i < list_axis_fault_fail_msgs.size(); i++) {
					if (e.getMessage().contains(list_axis_fault_fail_msgs.get(i)))
						return true;
				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return false;
	}

	protected static String kCorePathISO87 = "./config/iso87ascii.xml";
	protected static GenericPackager _packager = null;

	public static GenericPackager getPackager() throws ISOException {
		if (_packager == null) {
			_packager = new GenericPackager(kCorePathISO87);
		}
		return _packager;
	}

	/***************************** FOR INIT CLASS *****************************/
	public MainConfig(String configPath) {
		super(configPath);
		_shareInstance = this;
	}

	private static MainConfig _shareInstance = null;

	public static MainConfig shareInstance() {
		if (_shareInstance == null) {
			new MainConfig(CONFIG_PATH);
		}
		return _shareInstance;
	}

	static {
		MainConfig.shareInstance();
	}

}
