package vn.paytech.processors;

import java.util.UUID;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.connect.MainAPI;
import vn.paytech.dao.TransactionDAO;
import vn.paytech.entities.Transaction;
import vn.paytech.notification.NotificationProcessor;
import vn.paytech.utilities.FileLogger;

public class RequestThread extends Thread {
	
	private Transaction trans = null;

	public RequestThread(Transaction transx) {
		trans = transx;
	}

	public void run() {
		try {

			//	SETUP
			trans.setReferenceId(UUID.randomUUID().toString().replace("-", ""));
			
			//	UPDATE
			String reload = TransactionDAO.resetTransaction(trans);
			if(reload.equalsIgnoreCase(Suggest.SUCCESS) == false) {
				
				System.out.println(">> RELOAD: [ Update: "+reload+" | "+trans.toJSON()+"]");
				
				NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+reload+" | "+trans.toJSON()+"]");
				notify.start();
				return;
			}
			
			//	REQ 
			if(trans.getStatus().equalsIgnoreCase("REQ")) {
				FileLogger.log(">> QUERY - Request: ["+trans.toJSON()+"]", LogType.MAIN);
				String result = MainAPI.queryTransaction(trans);
				FileLogger.log(">> QUERY - Response: [referenceId: "+trans.getReferenceId()+" | "+result+"]", LogType.MAIN);
			}
			
			//	RCK
			else if(trans.getStatus().equalsIgnoreCase("RCK")) {
				FileLogger.log(">> CHECK - Request: ["+trans.toJSON()+"]", LogType.MAIN);
				String result = MainAPI.inquiryTransaction(trans);
				FileLogger.log(">> CHECK - Response: [referenceId: "+trans.getReferenceId()+" | "+result+"]", LogType.MAIN);
			}
			
			//	RYT
			else if(trans.getStatus().equalsIgnoreCase("RYT")) {
				FileLogger.log(">> RETRY - Request: ["+trans.toJSON()+"]", LogType.MAIN);
				String result = MainAPI.retryTransaction(trans);
				FileLogger.log(">> RETRY - Response: [referenceId: "+trans.getReferenceId()+" | "+result+"]", LogType.MAIN);
			}
			
			//	REV
			else if(trans.getStatus().equalsIgnoreCase("REV")) {
				FileLogger.log(">> REVERSE - Request: ["+trans.toJSON()+"]", LogType.MAIN);
				String result = MainAPI.reverseTransaction(trans);
				FileLogger.log(">> REVERSE - Response: [referenceId: "+trans.getReferenceId()+" | "+result+"]", LogType.MAIN);
			}
			
			//	VOC
			else if (trans.getStatus().equalsIgnoreCase("VOC")) {
				FileLogger.log(">> QUERY CANCEL - Request: [" + trans.toJSON() + "]", LogType.MAIN);
				String result = MainAPI.queryCancel(trans);
				FileLogger.log(">> QUERY CANCEL - Response: [referenceId: " + trans.getReferenceId() + " | " + result + "]", LogType.MAIN);
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		}
	}
}





