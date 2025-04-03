package vn.paytech.processors.cancel;

import java.util.UUID;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.connect.MainAPI;
import vn.paytech.dao.CancelLogDAO;
import vn.paytech.entities.CancelLog;
import vn.paytech.notification.NotificationProcessor;
import vn.paytech.utilities.FileLogger;

public class RequestThread extends Thread {
	
	private CancelLog trans = null;

	public RequestThread(CancelLog transx) {
		trans = transx;
	}

	public void run() {
		try {

			//	SETUP
			trans.setReferenceId(UUID.randomUUID().toString().replace("-", ""));
			
			//	UPDATE
			String reload = CancelLogDAO.resetCancelLog(trans);
			if(reload.equalsIgnoreCase(Suggest.SUCCESS) == false) {
				
				System.out.println(">> RELOAD: [ Update: "+reload+" | "+trans.toJSON()+"]");
				
				NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+reload+" | "+trans.toJSON()+"]");
				notify.start();
				return;
			}
			
			//	INQUIRY 
			if(trans.getStatus().equalsIgnoreCase("PEN")) {
				FileLogger.log(">> QUERY - Request: ["+trans.toJSON()+"]", LogType.MAIN);
				String result = MainAPI.inquiryCancel(trans);
				FileLogger.log(">> QUERY - Response: [requestId: "+trans.getRequestId()+" | "+result+"]", LogType.MAIN);
			}
			
			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		}
	}
}





