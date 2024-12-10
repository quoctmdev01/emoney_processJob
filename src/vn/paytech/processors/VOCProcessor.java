package vn.paytech.processors;

import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.config.MainConfig;
import vn.paytech.dao.TransactionDAO;
import vn.paytech.entities.ExecutionProduct;
import vn.paytech.entities.Transaction;
import vn.paytech.utilities.FileLogger;

public class VOCProcessor extends Thread {
	
	private static VOCProcessor _shareInstance = null;
	public static VOCProcessor shareInstance() {
		if (_shareInstance == null)
			new VOCProcessor();
		return _shareInstance;
	}
	public VOCProcessor() {
		_shareInstance = this;
	}

	public static long last_time_scanned 	=	0;
	
	public void run() {

		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> VOCProcessor is starting up ...");
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(1000);
				if((new Date()).getTime() - last_time_scanned > MainConfig.TIME_RELOAD_TRANSACTION * 1000){
					last_time_scanned	=	(new Date()).getTime();
					if(MainConfig.ALLOW_VOC_PROCESSOR != 1) continue;
					//
					ArrayList<Transaction>		transactions	=	TransactionDAO.getTransactions("VOC");
					Hashtable<String, String> TEMP = new Hashtable<String, String>();
					int number_rounds	=	0;
					while(transactions.size() > 0){							
						
						if(number_rounds >= MainConfig.MAX_ROUND_VOC_PROCESS) transactions.clear();
						else number_rounds ++;
						if(MainProcessor.isRunning == false) break;
						//
						ArrayList<RequestThread> requests = new ArrayList<RequestThread>();	
						int i = 0;
						for (Transaction trans : transactions) {	
					
							if(i >= MainConfig.MAX_THREAD_VOC_PROCESS) break;
							if(TEMP.containsKey(trans.getTransactionId())) continue;
							
							// get requestId in TBL_EXECUTION_PRODUCTS
							ExecutionProduct executionProduct = TransactionDAO.getExecutionProduct(trans.getTransactionId());
							if (executionProduct.getStatus() == Suggest.TRANSACTION_ID_INVALID) {
								continue;
							}
							trans.setRequestId(executionProduct.getRequestId());
							
							RequestThread newRequest = new RequestThread(trans);
							requests.add(newRequest);
							TEMP.put(trans.getTransactionId(), "1");
							i++;
						}			
						//
						if(requests.size() <= 0) transactions.clear();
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
