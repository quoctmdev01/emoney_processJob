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
				FileLogger.log(">> QUERY - Request: ["+exec.toJSON()+"]", LogType.MAIN);
				
				String result = ProxyGW.notifyBalance(exec);
				
				if (result.equals(Suggest.SUCCESS)) {
					String endPushNotify = ResourceDAO.updateStatusNotify(exec);
					if(endPushNotify.equalsIgnoreCase(Suggest.SUCCESS) == false) {
						NotificationProcessor notify	=	new NotificationProcessor(">> PushNotify: [ endPushNotify: ERROR | "+exec.toJSON()+"]");
						notify.start();
					}
				}
				
				FileLogger.log(">> QUERY - Response: [requset: "+excePayment.getRequestId()+" | "+result+"]", LogType.MAIN);
			}
		
			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		}
	}
	
	
}





