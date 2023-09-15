/**
 * 
 */
package vn.paytech.processors.virtualAccount;

import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;
import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.config.MainConfig;
import vn.paytech.dao.ExecutionPaymentDAO;
import vn.paytech.dao.ResourceDAO;
import vn.paytech.entities.Execution;
import vn.paytech.entities.ExecutionPayment;
import vn.paytech.entities.Resource;
import vn.paytech.processors.MainProcessor;
import vn.paytech.utilities.FileLogger;

/**
 * @author Admin
 *
 */
public class PENProcessor extends Thread {
	
	private static PENProcessor _shareInstance = null;
	public static PENProcessor shareInstance() {
		if (_shareInstance == null)
			new PENProcessor();
		return _shareInstance;
	}
	public PENProcessor() {
		_shareInstance = this;
	}

	public static long last_time_scanned 	=	0;
	
	public void run() {

		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> PENProcessor is starting up ...");
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(1000);
				if((new Date()).getTime() - last_time_scanned > MainConfig.TIME_RELOAD_EXEC_PAYMENT * 1000){
					last_time_scanned	=	(new Date()).getTime();
					if(MainConfig.ALLOW_PEN_PROCESSOR != 1) continue;
					//
					ArrayList<ExecutionPayment>		executionPayments	=	ExecutionPaymentDAO.getExecutionPayments("099");
					Hashtable<String, String> TEMP = new Hashtable<String, String>();
					int number_rounds	=	0;
					while(executionPayments.size() > 0){							
						
						if(number_rounds >= MainConfig.MAX_ROUND_PEN_PROCESS) executionPayments.clear();
						else number_rounds ++;
						if(MainProcessor.isRunning == false) break;
						//
						ArrayList<RequestThread> requests = new ArrayList<RequestThread>();	
						int i = 0;
						for (ExecutionPayment execPayment : executionPayments) {	
					
							if (i >= MainConfig.MAX_THREAD_RCK_PROCESS)
								break;
							if (TEMP.containsKey(execPayment.getRequestId()))
								continue;
							
							// Resource
							String requestId = execPayment.getResourceId();
							Resource res = ResourceDAO.getResource(requestId);
							
							if(res.getStatus()!= Suggest.SUCCESS)
								continue;

							// Kiểm tra số lần deposit theo accountNumber
							int countDeposit = ExecutionPaymentDAO.getCountExcuPayment(res.getResourceId());
							if (countDeposit == 0)
								continue;
							
							
							// Check amount
							String statusDeposit = "PEN";

							if ("ONLY".equals(res.getType())) {
								if (countDeposit >= 2)
									statusDeposit = Suggest.DEPOSIT_SAI_DIEU_KIEN;
								
								else if (res.getAmount() == execPayment.getPaymentAmount())
									statusDeposit = Suggest.DEPOSIT_SUC;
								
								else if (res.getAmount() != execPayment.getPaymentAmount())
									statusDeposit = Suggest.DEPOSIT_SAI_TIEN;

							} else if ("MANY".equals(res.getType())) {
								if (res.getAmount() == execPayment.getPaymentAmount())
									statusDeposit = Suggest.DEPOSIT_SUC;
							}
							
							Execution exce = new Execution();
							exce.setExecutionPayment(execPayment);
							exce.setResource(res);
							exce.setStatusDeposit(statusDeposit);
							
							RequestThread newRequest = new RequestThread(exce);
							requests.add(newRequest);
							TEMP.put(execPayment.getRequestId(), "1");
							i++;
						}			
						//
						if(requests.size() <= 0) executionPayments.clear();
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
		FileLogger.debug(">> PENProcessor was stoped working ...");
		FileLogger.debug("-------------------------------------------------------");
	}

}
