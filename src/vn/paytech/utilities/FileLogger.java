/*
 * Copyright (c) by VNPT EPAY. All rights reversal
 * @author: Tung Zom
 * @date: May 19, 2011
 * @file: FileLogger.java
 */
package vn.paytech.utilities;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.text.SimpleDateFormat;
import java.util.Date;






import com.thoughtworks.xstream.XStream;

import vn.paytech.utilities.Debug;
import vn.paytech.commons.LogType;
import vn.paytech.config.MainConfig;
import vn.paytech.config.rootConfig;


public class FileLogger {

	private static boolean VERBOSE = false;
	private static final String LOG_DIRECTORY = rootConfig.shareInstance().getRoot() + "log";
	private static String LOG_FOLDER = "ERROR";
	private static String file_name = "error";
	
	public static String getLogDirectory() {
		return LOG_DIRECTORY;
	}

	/**
	 * Exist.
	 * 
	 * @param path
	 *            the path
	 * @return the boolean
	 */
	public static Boolean exist(String path) {
		File f = new File(path);
		Boolean tmp = f.exists();
		f = null;
		return tmp;
	}

	/**
	 * Creates the directory.
	 * 
	 * @param path
	 *            the path
	 */
	public static void createDirectory(String path) {
		if (!exist(path)) {
			(new File(path)).mkdirs();
		}
	}
	
	public static String objectToXML(Object obj) {
		XStream xstream = new XStream();
		String xmlString = xstream.toXML(obj);
		return xmlString;
	}
	
	public static Object xmlToObject(String xmlString)
	{
		XStream xstream = new XStream();
		return xstream.fromXML(xmlString);
	}
	
	public synchronized static void log(Object obj, int logType) {
		try{
			String prefix = "";
			String data = "";
			switch (logType) {
			case LogType.ERROR:			
				LOG_FOLDER = "ERROR";
				file_name = "Error";
				break;
			case LogType.MAIN:			
				LOG_FOLDER = "MAIN";
				file_name = "Main";
				break;
			
			case LogType.EXECUTE:			
				LOG_FOLDER = "EXECUTE";
				file_name = "Execute";
				break;
			case LogType.EMAIL:			
				LOG_FOLDER = "EMAIL";
				file_name = "Email";
				break;
			case LogType.REGION:			
				LOG_FOLDER = "REGION";
				file_name = "Region";
				break;	
			case LogType.PING:			
				LOG_FOLDER = "PING";
				file_name = "Ping";
				break;
			case LogType.PORTAL:			
				LOG_FOLDER = "PORTAL";
				file_name = "Portal";
				break;	
			case LogType.CALLBACK:			
				LOG_FOLDER = "CALLBACK";
				file_name = "Callback";
				break;
			case LogType.AUTOPAYMENT:			
				LOG_FOLDER = "AUTOPAYMENT";
				file_name = "AutoPayment";
				break;
			case LogType.PROVIDER_HUB:			
				LOG_FOLDER = "PROVIDER_HUB";
				file_name = "PROVIDER_HUB";
				break;
			default:
				break;
			}
			if (obj instanceof String) {
				data = (String)obj;
			} else {
				data = objectToXML(obj);
			}		
			log(prefix + data);
		} catch (Exception e) {
			Debug.showMessage("FileLogger:log: Exception: " + e.getMessage());
			e.printStackTrace();
		}
		
	} 


	/**
	 * Log.
	 * 
	 * @param str
	 *            the str
	 */
	private synchronized static void log(String str) {
		try {
			Date date = new Date();
			String apm = "AM";
			SimpleDateFormat formatter = new SimpleDateFormat("yyyy");

			String year = formatter.format(date);

			formatter.applyPattern("MM");
			String month = formatter.format(date);

			formatter.applyPattern("dd");
			String day = formatter.format(date);

			formatter.applyPattern("HH");
			String hour = formatter.format(date);
			try {
				if(Integer.parseInt(hour) > 12) apm = "PM";
			} catch (Exception e) {
				// TODO: handle exception
			}
			formatter.applyPattern("hh:mm:ss");
			String path = LOG_DIRECTORY + File.separator + LOG_FOLDER + File.separator + year + File.separatorChar + month;			
			createDirectory(path);
			String fileName = file_name + "_" + day + ".txt";
			//
			FileOutputStream fos = new FileOutputStream(path + File.separatorChar + fileName, true);
			Writer out = new OutputStreamWriter(fos, "UTF8");
			out.write(formatter.format(date) + " " + apm + "  " + str + "\r\n\r\n");
			out.close();

			if (VERBOSE) {
				Debug.showMessage(str);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public static void debug(String message) {
		if(MainConfig.DEBUG_CONSOLE==1)
			System.out.println(message);
		if(MainConfig.DEBUG_FILE==1)
			log(message, LogType.EXECUTE);
	}
}
