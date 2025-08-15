package vn.paytech.processors.paymentAuto.sendMail;

import java.util.UUID;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.connect.ProviderHub;
import vn.paytech.dao.OrderBatchDAO;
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
			String reload = OrderBatchDAO.resetStatusSendMail(execPaymentAutos);
			if (reload.equalsIgnoreCase(Suggest.SUCCESS) == false) {

				System.out.println(">> RELOAD: [ Update: " + reload + " | " + execPaymentAutos.toJSON() + "]");
				NotificationProcessor notify = new NotificationProcessor(">> RELOAD: [ Update: " + reload + " | " + execPaymentAutos.toJSON() + "]");
				notify.start();
				return;
			}
			
			String result ="";
			// REA
			if ("099".equals(execPaymentAutos.getBillStatus())) {
				FileLogger.log(">> FEE - Request: [" + execPaymentAutos.toJSON() + "]", LogType.PROVIDER_HUB);
				execPaymentAutos.setTypeSendMail("FEE");
				result = ProviderHub.sendMailProviderHub(execPaymentAutos);
				FileLogger.log(">> FEE - Response: [referenceId: " + execPaymentAutos.getRequestId() + " | " + result + "]", LogType.PROVIDER_HUB);
				
				if (result.equals(Suggest.SUCCESS)) {
					// Update send to 100 // gửi mail thành công
					//execPaymentAutos.setBillCount(0);
					execPaymentAutos.setBillStatus("100");
					
					String sendMail = OrderBatchDAO.updateStatusSendMailFee(execPaymentAutos);
					if(sendMail.equalsIgnoreCase(Suggest.SUCCESS) == false) {
						System.out.println(">> RELOAD: [ Update: "+sendMail+" | "+execPaymentAutos.toJSON()+"]");
						NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+sendMail+" | "+execPaymentAutos.toJSON()+"]");
						notify.start();
					}
				}

				
			}

			// SUC
			else if ("099".equals(execPaymentAutos.getReconStatus())) {
				FileLogger.log(">> RECONCILE - Request: [" + execPaymentAutos.toJSON() + "]", LogType.PROVIDER_HUB);
				execPaymentAutos.setTypeSendMail("RECONCILE");
				result = ProviderHub.sendMailProviderHub(execPaymentAutos);
				FileLogger.log(">> RECONCILE - Response: [referenceId: " + execPaymentAutos.getRequestId() + " | " + result + "]", LogType.PROVIDER_HUB);
				
				if (result.equals(Suggest.SUCCESS)) {
					// Update send to 100 // gửi mail thành công
					execPaymentAutos.setReconStatus("100");
					execPaymentAutos.setOldStatus(execPaymentAutos.getStatus());
					execPaymentAutos.setStatus("SUC");
					//execPaymentAutos.setReconCount(0);
					
					String sendMail = OrderBatchDAO.updateStatusSendMailReconcile(execPaymentAutos);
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





