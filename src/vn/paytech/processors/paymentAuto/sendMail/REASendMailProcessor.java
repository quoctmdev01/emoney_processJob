/**
 * 
 */
package vn.paytech.processors.paymentAuto.sendMail;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;

import vn.paytech.commons.LogType;
import vn.paytech.config.MainConfig;
import vn.paytech.dao.OrderBatchDAO;
import vn.paytech.dao.OrderPaymentDAO;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.processors.MainProcessor;
import vn.paytech.utilities.Commons;
import vn.paytech.utilities.FileLogger;

/**
 * Gửi mail thông báo cước cho khách hàng
 * OrderPayment
 * Status = REA
 * SendMail = 099
 * SendCount <=5
 * SendTime <=2phut
 */
public class REASendMailProcessor extends Thread {
	
	private static REASendMailProcessor _shareInstance = null;
	public static REASendMailProcessor shareInstance() {
		if (_shareInstance == null)
			new REASendMailProcessor();
		return _shareInstance;
	}
	
	public REASendMailProcessor() {
		_shareInstance = this;
	}
	
	public static long last_time_scanned 	=	0;
	
	public void run() {
		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> REASendMailProcessor is starting up ...");
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(1000);
				if((new Date()).getTime() - last_time_scanned > MainConfig.TIME_RELOAD_ORDER_PAYMENT * 1000){
					last_time_scanned	=	(new Date()).getTime();
					if(MainConfig.ALLOW_REA_SENDMAIL_PROCESSOR != 1) continue;
					//
					ArrayList<ExecPaymentAuto>		execPaymentAutos	=	OrderBatchDAO.getOrderBatch("REA");
					Hashtable<String, String> TEMP = new Hashtable<String, String>();
					int number_rounds	=	0;
					while(execPaymentAutos.size() > 0){							
						
						if(number_rounds >= MainConfig.MAX_ROUND_REA_SENDMAIL_PROCESSOR) execPaymentAutos.clear();
						else number_rounds ++;
						if(MainProcessor.isRunning == false) break;
						//
						ArrayList<RequestThread> requests = new ArrayList<RequestThread>();	
						int i = 0;
						for (ExecPaymentAuto execPaymentAuto : execPaymentAutos) {	
							
							LocalTime startBillTime			= 	execPaymentAuto.getStartBillTime();
							int timePlus        = MainConfig.MINUTE_SEND_TIME_MAIL;
							boolean isInTimeRange    = (startBillTime != null) && Commons.isWithinWindow(LocalTime.now(ZoneId.of("Asia/Ho_Chi_Minh")), startBillTime, timePlus);
							
							if(isInTimeRange) {
								
								// Viết logic kiểm tra. Trong danh sách orderPayment của BatchId có orderPayment nào status = REQ không. Nếu có thì không gửi mail nữa.
								boolean blocked = OrderPaymentDAO.existsAnyInStatuses(execPaymentAuto.getOrderId(), "REQ");
								if (blocked) {
									FileLogger.debug("Order " + execPaymentAuto.getOrderId()
											+ " is blocked from sending mail due to existing APP or REQ status.");
									continue;
								}
								
								if (i >= MainConfig.MAX_THREAD_REA_SENDMAIL_PROCESSOR)
									break;
								if (TEMP.containsKey(execPaymentAuto.getOrderId()))
									continue;
								
								
								RequestThread newRequest = new RequestThread(execPaymentAuto);
								requests.add(newRequest);
								TEMP.put(execPaymentAuto.getOrderId(), "1");
								i++;
							}
					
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
		FileLogger.debug(">> REASendMailProcessor was stoped working ...");
		FileLogger.debug("-------------------------------------------------------");
	}

}
