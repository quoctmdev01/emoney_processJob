package vn.paytech.processors.paymentAuto.senMail;

import java.util.UUID;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.connect.ProviderHub;
import vn.paytech.dao.OrderPaymentDAO;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.notification.NotificationProcessor;
import vn.paytech.utilities.FileLogger;

public class RequestThread extends Thread {
	
	private ExecPaymentAuto execPaymentAutos = null;

	public RequestThread(ExecPaymentAuto execPaymentAutosX) {
		execPaymentAutos = execPaymentAutosX;
	}
	

	public void run() {
		try {
			// SETUP
			execPaymentAutos.setRequestId(UUID.randomUUID().toString().replace("-", ""));
			
			// UPDATE
			String reload = OrderPaymentDAO.resetStatusSendMail(execPaymentAutos);
			if (reload.equalsIgnoreCase(Suggest.SUCCESS) == false) {

				System.out.println(">> RELOAD: [ Update: " + reload + " | " + execPaymentAutos.toJSON() + "]");
				NotificationProcessor notify = new NotificationProcessor(">> RELOAD: [ Update: " + reload + " | " + execPaymentAutos.toJSON() + "]");
				notify.start();
				return;
			}
			
			String result ="";
			// REA
			if (execPaymentAutos.getStatus().equalsIgnoreCase("REA")) {
				FileLogger.log(">> FEE - Request: [" + execPaymentAutos.toJSON() + "]", LogType.MAIN);
				result = ProviderHub.sendMailProviderHub(execPaymentAutos);
				FileLogger.log(">> FEE - Response: [referenceId: " + execPaymentAutos.getRequestId() + " | " + result + "]", LogType.MAIN);
				
				if (result.equals(Suggest.SUCCESS)) {
					// Update send to 100 // gửi mail thành công
					execPaymentAutos.setBillCount(0);
					execPaymentAutos.setBillStatus("100");
					
					String sendMail = OrderPaymentDAO.updateStatusSendMail(execPaymentAutos);
					if(sendMail.equalsIgnoreCase(Suggest.SUCCESS) == false) {
						System.out.println(">> RELOAD: [ Update: "+sendMail+" | "+execPaymentAutos.toJSON()+"]");
						NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+sendMail+" | "+execPaymentAutos.toJSON()+"]");
						notify.start();
					}
				}

				
			}

			// SUC
			else if (execPaymentAutos.getStatus().equalsIgnoreCase("SUC")) {
				FileLogger.log(">> RECONCILE - Request: [" + execPaymentAutos.toJSON() + "]", LogType.MAIN);
				result = ProviderHub.sendMailProviderHub(execPaymentAutos);
				FileLogger.log(">> RECONCILE - Response: [referenceId: " + execPaymentAutos.getRequestId() + " | " + result + "]", LogType.MAIN);
				
				if (result.equals(Suggest.SUCCESS)) {
					// Update send to 100 // gửi mail thành công
					execPaymentAutos.setReconStatus("100");
					execPaymentAutos.setReconCount(0);
					
					String sendMail = OrderPaymentDAO.updateStatusSendMail(execPaymentAutos);
					if(sendMail.equalsIgnoreCase(Suggest.SUCCESS) == false) {
						System.out.println(">> RELOAD: [ Update: "+sendMail+" | "+execPaymentAutos.toJSON()+"]");
						NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+sendMail+" | "+execPaymentAutos.toJSON()+"]");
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





