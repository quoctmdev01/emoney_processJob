package vn.paytech.processors.paymentAuto.control;

import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;

import vn.paytech.commons.LogType;
import vn.paytech.config.MainConfig;
import vn.paytech.dao.ContractDAO;
import vn.paytech.entities.ContractReg;
import vn.paytech.entities.ExecContractReg;
import vn.paytech.processors.MainProcessor;
import vn.paytech.utilities.FileLogger;


/**
 * Gửi đăng ký theo dõi sản lượng
 * TBL_CONTRACT_REGS
 * SYN_DATA  = 2
 * REG_FLG  = 0
 */
public class UnregisterProcessor extends Thread {
	
	private static UnregisterProcessor _shareInstance = null;
	public static UnregisterProcessor shareInstance() {
		if (_shareInstance == null)
			new UnregisterProcessor();
		return _shareInstance;
	}
	
	public UnregisterProcessor() {
		_shareInstance = this;
	}

	public static long last_time_scanned 	=	0;
	
	public void run() {
		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> UnregisterProcessor is starting up ...");
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(1000);
				if((new Date()).getTime() - last_time_scanned > MainConfig.TIME_RELOAD_CONTRACT_REG * 1000){
					last_time_scanned	=	(new Date()).getTime();
					if(MainConfig.ALLOW_UNREGISTER_PROCESSOR != 1) continue;
					//
					ArrayList<ContractReg>		execPaymentAutos	=	ContractDAO.getContractRegForControl("UN_REGISTER");
					Hashtable<String, String> TEMP = new Hashtable<String, String>();
					int number_rounds	=	0;
					while(execPaymentAutos.size() > 0){							
						
						if(number_rounds >= MainConfig.MAX_ROUND_UNREGISTER_PROCESSOR) execPaymentAutos.clear();
						else number_rounds ++;
						if(MainProcessor.isRunning == false) break;
						//
						ArrayList<RequestThread> requests = new ArrayList<RequestThread>();	
						int i = 0;
						for (ContractReg contractReg : execPaymentAutos) {	
					
							if (i >= MainConfig.MAX_THREAD_UNREGISTER_PROCESSOR)
								break;
							if (TEMP.containsKey(contractReg.getFollowId()))
								continue;
							
							ExecContractReg execPaymentAuto = new ExecContractReg();
							execPaymentAuto.setStatus("UN_REGISTER");
							execPaymentAuto.setContractReg(contractReg);
							
							RequestThread newRequest = new RequestThread(execPaymentAuto);
							requests.add(newRequest);
							TEMP.put(contractReg.getFollowId(), "1");
							i++;
						}			
						//
						if(requests.size() <= 0) execPaymentAutos.clear();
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
		FileLogger.debug(">> UnregisterProcessor was stoped working ...");
		FileLogger.debug("-------------------------------------------------------");
	}

}
