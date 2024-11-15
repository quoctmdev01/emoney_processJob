package vn.paytech.processors.paymentAuto;

import java.util.UUID;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.connect.MainAPI;
import vn.paytech.dao.ContractDAO;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.OrderPayment;
import vn.paytech.notification.NotificationProcessor;
import vn.paytech.utilities.Commons;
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
			if(execPaymentAutos.getType().equalsIgnoreCase("CREATE")) {
				
				System.out.println(">> QUERY - Request: ["+execPaymentAutos.toJSON()+"]");
				
				// Luu don hang trich no
				String orderId = execPaymentAutos.getPrefix() + Commons.getUUID();
				execPaymentAutos.setOrderId(orderId);
				
				OrderPayment orderPayment = new OrderPayment();
				orderPayment.setOrderId(execPaymentAutos.getOrderId());
				orderPayment.setPartnerId(execPaymentAutos.getPartnerId());
				orderPayment.setAccountId(execPaymentAutos.getAccountId());
				orderPayment.setMappingId(execPaymentAutos.getMappingId());
				orderPayment.setConfigId(execPaymentAutos.getConfigId());
				orderPayment.setStatus("REQ");
				orderPayment.setReason("Đang truy vấn");
				
				//	
				String save = ContractDAO.insert(orderPayment);
				System.out.println(">> save: " + save);
				if(save.equalsIgnoreCase(Suggest.SUCCESS) == false) {
					
					NotificationProcessor notify	=	new NotificationProcessor(">> INSERT orderPayment: [ save: "+save+" | "+orderPayment.toJSON()+"]");
					notify.start();
					
				}else {
					
					FileLogger.log(">> REGISTER ORDER - Request: ["+execPaymentAutos.toJSON()+"]", LogType.AUTOPAYMENT);
					String result = MainAPI.registerOrder(execPaymentAutos);
					FileLogger.log(">> REGISTER ORDER - Response: [referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]", LogType.AUTOPAYMENT);
					
					System.out.println(">> REGISTER ORDER - Response: [referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]");
				}
			}
			
			//	WFP 
			else if(execPaymentAutos.getType().equalsIgnoreCase("APPROVE")) {
				
				System.out.println(">> CONFIRM ORDER - Request: ["+execPaymentAutos.toJSON()+"]");
				 
				
				FileLogger.log(">> CONFIRM ORDER - Request: ["+execPaymentAutos.toJSON()+"]", LogType.AUTOPAYMENT);
				String result = MainAPI.confirmOrder(execPaymentAutos);
				FileLogger.log(">> CONFIRM ORDER - Response: [referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]", LogType.AUTOPAYMENT);
				
				
				
				System.out.println(">> CONFIRM ORDER - Response: [referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]");
				
				
			}

			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		}
	}
}





