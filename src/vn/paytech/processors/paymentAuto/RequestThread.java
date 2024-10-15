package vn.paytech.processors.paymentAuto;

import java.util.UUID;

import vn.paytech.commons.LogType;
import vn.paytech.connect.MainAPI;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.utilities.FileLogger;

public class RequestThread extends Thread {
	
	private ExecPaymentAuto execPaymentAutos = null;

	public RequestThread(ExecPaymentAuto execPaymentAutosX) {
		execPaymentAutos = execPaymentAutosX;
	}
	

	public void run() {
		try {

			//	SETUP
			execPaymentAutos.setRequestId(UUID.randomUUID().toString().replace("-", ""));
			
			System.out.println("execPaymentAutos.getType(): "+ execPaymentAutos.getType());
			
			//	REQ 
			if(execPaymentAutos.getType().equalsIgnoreCase("REQ")) {
				
				System.out.println(">> QUERY - Request: ["+execPaymentAutos.toJSON()+"]");
				 
				
				FileLogger.log(">> QUERY - Request: ["+execPaymentAutos.toJSON()+"]", LogType.MAIN);
				String result = MainAPI.registerOrder(execPaymentAutos);
				FileLogger.log(">> QUERY - Response: [referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]", LogType.MAIN);
				
				
				
				System.out.println(">> QUERY - Response: [referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]");
			}
			
			//	WFP 
			else if(execPaymentAutos.getType().equalsIgnoreCase("APP")) {
				
				System.out.println(">> CONFIRM ORDER - Request: ["+execPaymentAutos.toJSON()+"]");
				 
				
				FileLogger.log(">> CONFIRM ORDER - Request: ["+execPaymentAutos.toJSON()+"]", LogType.MAIN);
				String result = MainAPI.confirmOrder(execPaymentAutos);
				FileLogger.log(">> CONFIRM ORDER - Response: [referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]", LogType.MAIN);
				
				
				
				System.out.println(">> CONFIRM ORDER - Response: [referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]");
				
				
			}

			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		}
	}
}





