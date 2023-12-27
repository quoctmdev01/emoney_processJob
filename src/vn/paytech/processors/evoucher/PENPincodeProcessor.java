package vn.paytech.processors.evoucher;

import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;
import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.config.MainConfig;
import vn.paytech.dao.PincodeExpiresDAO;
import vn.paytech.dao.TransactionDAO;
import vn.paytech.entities.PincodeExpires;
import vn.paytech.entities.Transaction;
import vn.paytech.processors.MainProcessor;
import vn.paytech.utilities.FileLogger;

public class PENPincodeProcessor extends Thread {
	
	private static PENPincodeProcessor _shareInstance = null;
	public static PENPincodeProcessor shareInstance() {
		if (_shareInstance == null)
			new PENPincodeProcessor();
		return _shareInstance;
	}
	public PENPincodeProcessor() {
		_shareInstance = this;
	}

	public static long last_time_scanned 	=	0;
	
	public void run() {

		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> PENPincodeProcessor is starting up ...");
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(1000);
				if((new Date()).getTime() - last_time_scanned > MainConfig.TIME_RELOAD_PINCODE_EXPIRE * 1000){
					last_time_scanned	=	(new Date()).getTime();
					if(MainConfig.ALLOW_PEN_PINCODE_PROCESSOR != 1) continue;
					//
					ArrayList<PincodeExpires>		pincodeExpires	=	PincodeExpiresDAO.getPincodeExpires("PEN");
					Hashtable<String, String> TEMP = new Hashtable<String, String>();
					int number_rounds	=	0;
					while(pincodeExpires.size() > 0){							
						
						if(number_rounds >= MainConfig.MAX_ROUND_PEN_PINCODE_PROCESS) pincodeExpires.clear();
						else number_rounds ++;
						if(MainProcessor.isRunning == false) break;
						//
						ArrayList<RequestThread> requests = new ArrayList<RequestThread>();	
						int i = 0;
						for (PincodeExpires pincodes : pincodeExpires) {	
					
							if(i >= MainConfig.MAX_THREAD_PEN_PINCODE_PROCESS) break;
							if(TEMP.containsKey(pincodes.getTransactionId())) continue;
							
							// GET [Transaction]
							Transaction tran = TransactionDAO.getTransactionById(pincodes.getTransactionId());
							
							// check transaction
							if (tran.getStatus().equalsIgnoreCase("SUC") == false) 
								continue;
							
							
							RequestThread newRequest = new RequestThread(tran, pincodes);
							requests.add(newRequest);
							TEMP.put(pincodes.getTransactionId(), "1");
							i++;
						}			
						//
						if(requests.size() <= 0) pincodeExpires.clear();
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
		FileLogger.debug(">> PENPincodeProcessor was stoped working ...");
		FileLogger.debug("-------------------------------------------------------");
	}
}
