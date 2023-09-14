package vn.paytech.processors.virtualAccount;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.connect.ProxyGW;
import vn.paytech.dao.ExecutionPaymentDAO;
import vn.paytech.dao.ResourceDAO;
import vn.paytech.entities.Execution;
import vn.paytech.entities.ExecutionPayment;
import vn.paytech.notification.NotificationProcessor;
import vn.paytech.utilities.FileLogger;

public class RequestThread extends Thread {
	
	private Execution exec = null;

	public RequestThread(Execution excesx) {
		exec = excesx;
	}

	public void run() {
		try {
			ExecutionPayment excePayment = exec.getExecutionPayment();

			//	UPDATE
			String reload = ExecutionPaymentDAO.resetExecPayment(excePayment);
			if(reload.equalsIgnoreCase(Suggest.SUCCESS) == false) {
				
				NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+reload+" | "+exec.toJSON()+"]");
				notify.start();
				return;
			}
			
			//	099 
			if(excePayment.getCallback().equalsIgnoreCase("099")) {
				FileLogger.log(">> QUERY VA - Request: ["+exec.toJSON()+"]", LogType.MAIN);
				
				String result = ProxyGW.notifyBalance(exec);
				FileLogger.log(">> result notifyBalance: [result: "+result+"]", LogType.MAIN);
				
				if (result.equals(Suggest.PENDING) == false) {
					if (result.equals(Suggest.SUCCESS)) {
						exec.getExecutionPayment().setCallback("100");
					} else if (result.equals(Suggest.FAIL)) {
						exec.getExecutionPayment().setCallback("099");
						exec.getExecutionPayment().setReloadCount(1000);
					}
					
					String endPushNotify = ResourceDAO.updateStatusNotify(exec);
					if (endPushNotify.equalsIgnoreCase(Suggest.SUCCESS) == false) {
						NotificationProcessor notify = new NotificationProcessor(">> updateStatusNotify: [ endPushNotify: ERROR | " + exec.toJSON() + "]");
						notify.start();
					}
				}
				
			}
		
			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		}
	}
	
	
}





