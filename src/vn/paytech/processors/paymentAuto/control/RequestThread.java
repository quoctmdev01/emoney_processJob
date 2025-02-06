package vn.paytech.processors.paymentAuto.control;

import java.util.UUID;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.connect.ProviderHub;
import vn.paytech.dao.ContractDAO;
import vn.paytech.entities.ExecContractReg;
import vn.paytech.notification.NotificationProcessor;
import vn.paytech.utilities.FileLogger;

public class RequestThread extends Thread {
	
	private ExecContractReg execContractReg = null;

	public RequestThread(ExecContractReg execPaymentAutosX) {
		execContractReg = execPaymentAutosX;
	}
	

	public void run() {
		try {
			// SETUP
			execContractReg.setRequestId(UUID.randomUUID().toString().replace("-", ""));
			
			// UPDATE
			String reload = ContractDAO.resetContractRegForControl(execContractReg);
			if (reload.equalsIgnoreCase(Suggest.SUCCESS) == false) {

				System.out.println(">> RELOAD: [ Update: " + reload + " | " + execContractReg.toJSON() + "]");
				NotificationProcessor notify = new NotificationProcessor(">> RELOAD: [ Update: " + reload + " | " + execContractReg.toJSON() + "]");
				notify.start();
				return;
			}
			
			String result ="";
			// register
			if ("REGISTER".equals(execContractReg.getStatus())) {
				FileLogger.log(">> REGISTER - TraceId: "+execContractReg.getRequestId()+" Request: [" + execContractReg.toJSON() + "]", LogType.PROVIDER_HUB);
				result = ProviderHub.sendRegisterProviderHub(execContractReg);
				FileLogger.log(">> REGISTER - TraceId: "+execContractReg.getRequestId()+" Response: [" + result + "]", LogType.PROVIDER_HUB);
				
				String register = Suggest.SUCCESS;
				if (result.equals(Suggest.SUCCESS)) {
					execContractReg.getContractReg().setRegFlg(1);
					register = ContractDAO.updateContractRegForControl(execContractReg);
				}
				else if (result.equals(Suggest.FAIL)) {
					execContractReg.getContractReg().setRegFlg(2);
					register = ContractDAO.updateContractRegForControl(execContractReg);
				}
				else if (result.equals(Suggest.WAITING_INQUIRY)) {
					execContractReg.getContractReg().setRegFlg(3);
					register = ContractDAO.updateContractRegForControl(execContractReg);
				}
				if(register.equalsIgnoreCase(Suggest.SUCCESS) == false) {
					System.out.println(">> RELOAD: [ Update: "+register+" | "+execContractReg.toJSON()+"]");
					NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+register+" | "+execContractReg.toJSON()+"]");
					notify.start();
				}
			}

			// unregister
			else if ("UN_REGISTER".equals(execContractReg.getStatus())) {
				FileLogger.log(">> UN_REGISTER - TraceId: "+execContractReg.getRequestId()+" Request: [" + execContractReg.toJSON() + "]", LogType.PROVIDER_HUB);
				result = ProviderHub.sendUnRegisterProviderHub(execContractReg);
				FileLogger.log(">> UN_REGISTER - TraceId: "+execContractReg.getRequestId()+" Response: [" + result + "]", LogType.PROVIDER_HUB);
				
				String unRegister ="";
				if (result.equals(Suggest.SUCCESS)) {
					execContractReg.getContractReg().setRegFlg(0);
					unRegister = ContractDAO.updateContractRegForControl(execContractReg);
				}else if (result.equals(Suggest.FAIL)) {
					execContractReg.getContractReg().setRegFlg(2);
					unRegister = ContractDAO.updateContractRegForControl(execContractReg);
				}
				
				if(unRegister.equalsIgnoreCase(Suggest.SUCCESS) == false) {
					System.out.println(">> RELOAD: [ Update: "+unRegister+" | "+execContractReg.toJSON()+"]");
					NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+unRegister+" | "+execContractReg.toJSON()+"]");
					notify.start();
				}
			}
			
			// unregister
			else if ("INQUIRY".equals(execContractReg.getStatus())) {
				FileLogger.log(">> INQUIRY - TraceId: "+execContractReg.getRequestId()+" Request: [" + execContractReg.toJSON() + "]", LogType.PROVIDER_HUB);
				result = ProviderHub.sendInquiryProviderHub(execContractReg);
				FileLogger.log(">> INQUIRY - TraceId: "+execContractReg.getRequestId()+" Response: [" + result + "]", LogType.PROVIDER_HUB);

				String unRegister ="";
				if (result.equals(Suggest.SUCCESS)) {
					execContractReg.getContractReg().setRegFlg(1);
					unRegister = ContractDAO.updateContractRegForControl(execContractReg);
				}else if (result.equals(Suggest.FAIL)) {
					execContractReg.getContractReg().setRegFlg(2);
					unRegister = ContractDAO.updateContractRegForControl(execContractReg);
				}

				if(unRegister.equalsIgnoreCase(Suggest.SUCCESS) == false) {
					System.out.println(">> RELOAD: [ Update: "+unRegister+" | "+execContractReg.toJSON()+"]");
					NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+unRegister+" | "+execContractReg.toJSON()+"]");
					notify.start();
				}
			}
			
			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		}
	}
}





