package vn.paytech.processors.mypoint;

import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;

import com.sun.corba.se.impl.encoding.TypeCodeInputStream;

import vn.paytech.commons.ErrorCode.StatusReward;
import vn.paytech.commons.ErrorCode.Type;
import vn.paytech.commons.LogType;
import vn.paytech.commons.StatusCode;
import vn.paytech.config.MainConfig;
import vn.paytech.dao.MyPointRewardDAO;
import vn.paytech.dao.TransactionDAO;
import vn.paytech.entities.Transaction;
import vn.paytech.processors.MainProcessor;
import vn.paytech.utilities.DateTimeTool;
import vn.paytech.utilities.FileLogger;


/**
 * @author Admin
 * Get Data From Table [TBL_TRANSACTIONS]
 *
 */

public class ScanProcessor extends Thread {
	
	private static ScanProcessor _shareInstance = null;
	public static ScanProcessor shareInstance() {
		if (_shareInstance == null)
			new ScanProcessor();
		return _shareInstance;
	}
	public ScanProcessor() {
		_shareInstance = this;
	}

	public static long last_time_scanned 	=	0;
	
	public void run() {

		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> ScanProcessor is starting up ...");
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(1000);
				if((new Date()).getTime() - last_time_scanned > MainConfig.TIME_RELOAD_SCAN_REWARD * 1000){
					last_time_scanned	=	(new Date()).getTime();
					boolean isStart = DateTimeTool.isStartRewardMypoint();
					if (MainConfig.ALLOW_SCAN_PROCESSOR != 1 || !isStart)
						continue;
					//
					ArrayList<Transaction> transactions = TransactionDAO.getTransactionsToReward(StatusReward.SUC.name(), Type.AIRTIME.name());
					Hashtable<String, String> TEMP = new Hashtable<String, String>();
					int number_rounds	=	0;
					while(transactions.size() > 0){							
						
						if(number_rounds >= MainConfig.MAX_ROUND_SCAN_PROCESS) transactions.clear();
						else number_rounds ++;
						if(MainProcessor.isRunning == false) break;
						//
						int i = 0;
						for (Transaction trans : transactions) {	
					
							if(i >= MainConfig.MAX_THREAD_SCAN_PROCESS) break;
							if(TEMP.containsKey(trans.getTransactionId())) continue;
							//Insert to table [TBL_MYPOINT_REWARDS]
							MyPointRewardDAO.insertMyPointReward(trans);
							//
							TEMP.put(trans.getTransactionId(), "1");
							i++;
						}			
						//
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
				FileLogger.log(e, LogType.ERROR);
			}
		}
		FileLogger.debug(">> ScanProcessor was stoped working ...");
		FileLogger.debug("-------------------------------------------------------");
	}
}
