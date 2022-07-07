package vn.paytech.processors;

import java.util.Date;

import vn.paytech.config.DBConfig;
import vn.paytech.config.MainConfig;
import vn.paytech.utilities.FileLogger;

public class ReloadProcessor extends Thread {
	private static ReloadProcessor _shareInstance 	= 	null;
	
	public static ReloadProcessor shareInstance() {
		if (_shareInstance == null)
			new ReloadProcessor();
		return _shareInstance;
	}
	public ReloadProcessor() {
		_shareInstance = this;
	}
	
	// public static long last_time_reset_flags 			=	0;
	// public static long last_time_reload_codes			=	0;
	public static long last_time_reload_configs			=	0;
	
	@Override
	public void run() {

		try {
			DBConfig.loadProperties();
			MainConfig.shareInstance().loadProperties();
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		FileLogger.debug(">> ReloadProcessor is AVAILABLE ...");
		
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(1000);
				
				// Config
				if((new Date()).getTime() - last_time_reload_configs > MainConfig.TIME_RELOAD_CONFIG * 1000){
					last_time_reload_configs	=	(new Date()).getTime();
					MainConfig.shareInstance().loadProperties();
				}
				if(MainConfig.IS_RUNNING == 0) MainProcessor.isRunning = false;
				
				/*
				// TU Flag
				if((new Date()).getTime() - last_time_reset_flags > MainConfig.TIME_RELOAD_FLAGS * 1000){
					last_time_reset_flags	=	(new Date()).getTime();
					Redis.setTU();
				}
				
				// Codes
				if((new Date()).getTime() - last_time_reload_codes > MainConfig.TIME_RELOAD_CODES * 1000){
					last_time_reload_codes	=	(new Date()).getTime();
					ErrCodeDAO.loadErrCodes();
				}
				*/
				
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		FileLogger.debug(">> ReloadProcessor has STOP working ...");	
		MainProcessor.isRunning = false;
	}
}
