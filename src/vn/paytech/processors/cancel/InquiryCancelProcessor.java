package vn.paytech.processors.cancel;

import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;

import vn.paytech.commons.LogType;
import vn.paytech.config.MainConfig;
import vn.paytech.dao.CancelLogDAO;
import vn.paytech.entities.CancelLog;
import vn.paytech.processors.MainProcessor;
import vn.paytech.utilities.FileLogger;

public class InquiryCancelProcessor extends Thread {
	
	private static InquiryCancelProcessor _shareInstance = null;
	public static InquiryCancelProcessor shareInstance() {
		if (_shareInstance == null)
			new InquiryCancelProcessor();
		return _shareInstance;
	}
	public InquiryCancelProcessor() {
		_shareInstance = this;
	}

	public static long last_time_scanned 	=	0;
	
	public void run() {

		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> INQUIRY PENProcessor is starting up ...");
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(1000);
				if((new Date()).getTime() - last_time_scanned > MainConfig.TIME_RELOAD_CANCEL_LOG * 1000){
					last_time_scanned	=	(new Date()).getTime();
					if(MainConfig.ALLOW_INQUIRY_CANCEL_LOG != 1) continue;
					//
					ArrayList<CancelLog>		cancelLogs	=	CancelLogDAO.getCancelLogs("PEN");
					Hashtable<String, String> TEMP = new Hashtable<String, String>();
					int number_rounds	=	0;
					while(cancelLogs.size() > 0){							
						
						if(number_rounds >= MainConfig.MAX_ROUND_INQUIRY_CANCEL_LOG) cancelLogs.clear();
						else number_rounds ++;
						if(MainProcessor.isRunning == false) break;
						//
						ArrayList<RequestThread> requests = new ArrayList<RequestThread>();	
						int i = 0;
						for (CancelLog cancelLog : cancelLogs) {	
					
							if(i >= MainConfig.MAX_THREAD_INQUIRY_CANCEL_LOG) break;
							if(TEMP.containsKey(cancelLog.getRequestId())) continue;
							
							
							RequestThread newRequest = new RequestThread(cancelLog);
							requests.add(newRequest);
							TEMP.put(cancelLog.getRequestId(), "1");
							i++;
						}			
						//
						if(requests.size() <= 0) cancelLogs.clear();
						else{
							for (RequestThread reqProcess : requests) {
								reqProcess.start();
							}
							for (RequestThread reqProcess : requests) {
								reqProcess.join();
							}
						}
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
				FileLogger.log(e, LogType.ERROR);
			}
		}
		FileLogger.debug(">> RCKProcessor was stoped working ...");
		FileLogger.debug("-------------------------------------------------------");
	}
}
