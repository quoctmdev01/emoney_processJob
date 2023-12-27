package vn.paytech.processors.evoucher;

import java.util.UUID;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.connect.MainAPI;
import vn.paytech.dao.PincodeExpiresDAO;
import vn.paytech.entities.PincodeExpires;
import vn.paytech.entities.Transaction;
import vn.paytech.notification.NotificationProcessor;
import vn.paytech.utilities.FileLogger;

public class RequestThread extends Thread {
	
	private Transaction trans = null;
	private PincodeExpires pincodeExpires = null;

	public RequestThread(Transaction transx, PincodeExpires pincodeExpiresx) {
		trans = transx;
		pincodeExpires = pincodeExpiresx;
	}

	public void run() {
		try {

			//	SETUP
			trans.setReferenceId(UUID.randomUUID().toString().replace("-", ""));
			
			//	UPDATE
			String reload = PincodeExpiresDAO.resetPincodeExpires(pincodeExpires);
			if(reload.equalsIgnoreCase(Suggest.SUCCESS) == false) {
				
				System.out.println(">> RELOAD: [ Update: "+reload+" | "+pincodeExpires.toJSON()+"]");
				
				NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+reload+" | "+pincodeExpires.toJSON()+"]");
				notify.start();
				return;
			}
			
			//	PEN 
			if(pincodeExpires.getStatus().equalsIgnoreCase("PEN")) {
				FileLogger.log(">> QUERY - Request: ["+pincodeExpires.toJSON()+"]", LogType.MAIN);
				String result = MainAPI.inquiryTransaction(trans);
				FileLogger.log(">> QUERY - Response: [referenceId: "+trans.getReferenceId()+" | "+result+"]", LogType.MAIN);
			}
			
			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		}
	}
}





