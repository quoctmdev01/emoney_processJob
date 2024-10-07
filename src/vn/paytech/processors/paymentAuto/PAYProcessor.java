/**
 * 
 */
package vn.paytech.processors.paymentAuto;

import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;
import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.config.MainConfig;
import vn.paytech.dao.ContractDAO;
import vn.paytech.dao.ExecutionPaymentDAO;
import vn.paytech.dao.ResourceDAO;
import vn.paytech.entities.ContractReg;
import vn.paytech.entities.Execution;
import vn.paytech.entities.ExecutionPayment;
import vn.paytech.entities.PaymentAuto;
import vn.paytech.entities.Resource;
import vn.paytech.processors.MainProcessor;
import vn.paytech.utilities.FileLogger;

/**
 * @author Admin
 *
 */
public class PAYProcessor extends Thread {
	
	private static PAYProcessor _shareInstance = null;
	public static PAYProcessor shareInstance() {
		if (_shareInstance == null)
			new PAYProcessor();
		return _shareInstance;
	}
	public PAYProcessor() {
		_shareInstance = this;
	}

	public static long last_time_scanned 	=	0;
	
	public void run() {
		
		/*
		-> 	List đối tác 
		-> 	Đối tác cụ thể	
		->	List hợp đồng 
		->	Tạo đơn hàng 	
		->	Đánh dấu đối tác đã quét
		*/

		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> PAYProcessor is starting up ...");
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(1000);
				if((new Date()).getTime() - last_time_scanned > MainConfig.TIME_RELOAD_EXEC_PAYMENT * 1000){
					last_time_scanned	=	(new Date()).getTime();
					if(MainConfig.ALLOW_PEN_PROCESSOR != 1) continue;
					//
					ArrayList<PaymentAuto>		paymentAutos	=	ContractDAO.getPartnerPayments("099");
					Hashtable<String, String> TEMP = new Hashtable<String, String>();
					int number_rounds	=	0;
					if(paymentAutos.size() > 0){
						
						if(number_rounds >= MainConfig.MAX_ROUND_PEN_PROCESS) paymentAutos.clear();
						else number_rounds ++;
						if(MainProcessor.isRunning == false) break;
						//
						ArrayList<RequestThread> requests = new ArrayList<RequestThread>();	
						int i = 0;
						for (PaymentAuto execPayment : paymentAutos) {
					
							if (i >= MainConfig.MAX_THREAD_RCK_PROCESS)
								break;
							
							ArrayList<ContractReg>	 contractRegs = ContractDAO.getContractRegs(execPayment.getPartnerId());
							
							
							if(paymentAutos.size() > 0){
								
								for (ContractReg contractReg : contractRegs) {
									
									System.out.println("contractReg.getContractId(): "+ contractReg.getContractId());
								}
							}
							
							
//							Execution exce = new Execution();
//							exce.setExecutionPayment(execPayment);
//							exce.setResource(res);
//							exce.setStatusDeposit(statusDeposit);
//							
//							RequestThread newRequest = new RequestThread(exce);
//							requests.add(newRequest);
//							TEMP.put(execPayment.getRequestId(), "1");
//							i++;
						}			
						//
						if(requests.size() <= 0) paymentAutos.clear();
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
