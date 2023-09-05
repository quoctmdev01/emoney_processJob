package vn.paytech.processors;

import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;

import vn.paytech.commons.LogType;
import vn.paytech.config.MainConfig;
import vn.paytech.connect.MainAPI;
import vn.paytech.dao.TransactionDAO;
import vn.paytech.entities.Transaction;
import vn.paytech.utilities.FileLogger;

public class RYTProcessor extends Thread {
	
	private static RYTProcessor _shareInstance = null;
	public static RYTProcessor shareInstance() {
		if (_shareInstance == null)
			new RYTProcessor();
		return _shareInstance;
	}
	public RYTProcessor() {
		_shareInstance = this;
	}

	public static long last_time_scanned 	=	0;
	
	public void run() {

		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> RYTProcessor is starting up ...");
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(1000);
				if((new Date()).getTime() - last_time_scanned > MainConfig.TIME_RELOAD_TRANSACTION * 1000){
					last_time_scanned	=	(new Date()).getTime();
					if(MainConfig.ALLOW_RYT_PROCESSOR != 1) continue;
					//
					ArrayList<Transaction>		transactions	=	TransactionDAO.getTransactions("RYT");
					Hashtable<String, String> TEMP = new Hashtable<String, String>();
					int number_rounds	=	0;
					while(transactions.size() > 0){							
						
						if(number_rounds >= MainConfig.MAX_ROUND_RYT_PROCESS) transactions.clear();
						else number_rounds ++;
						if(MainProcessor.isRunning == false) break;
						//
						ArrayList<RequestThread> requests = new ArrayList<RequestThread>();	
						int i = 0;
						for (Transaction trans : transactions) {	
					
							if(i >= MainConfig.MAX_THREAD_RYT_PROCESS) break;
							if(TEMP.containsKey(trans.getTransactionId())) continue;
							//	CHANNEL LOCKED
							
							// QuocTM ADD try Catch
							//String channel	=	trans.getTarget().substring(0, 4);
							String channel	=	"";
							try {
								channel	=	trans.getTarget().substring(0, 4);
							}catch(Exception e) {
								e.printStackTrace();
								FileLogger.log(e, LogType.ERROR);
							}
							
							if(MainAPI.getCHANNELS().containsKey(channel) && trans.getPriority() >= 0 && (trans.getReloadCount() <= trans.getRetry())) {
								if((new Date()).getTime() - MainAPI.getCHANNELS().get(channel) <= MainConfig.CHANNEL_LOCKED_DELAY * 1000) continue;
							}
							RequestThread newRequest = new RequestThread(trans);
							requests.add(newRequest);
							TEMP.put(trans.getTransactionId(), "1");
							i++;
						}			
						//
						if(requests.size() <= 0) transactions.clear();
						else{
							
							System.out.println(">> RYT SIZE : " + requests.size());
							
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
		FileLogger.debug(">> RYTProcessor was stoped working ...");
		FileLogger.debug("-------------------------------------------------------");
	}
}
