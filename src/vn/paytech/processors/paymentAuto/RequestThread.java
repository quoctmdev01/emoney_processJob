package vn.paytech.processors.paymentAuto;

import java.util.ArrayList;
import java.util.UUID;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.connect.MainAPI;
import vn.paytech.dao.ContractBillingJobDAO;
import vn.paytech.dao.ContractDAO;
import vn.paytech.dao.OrderBatchDAO;
import vn.paytech.dao.TransactionDAO;
import vn.paytech.entities.ContractBillingJob;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.OrderBatch;
import vn.paytech.entities.OrderPayment;
import vn.paytech.entities.Transaction;
import vn.paytech.notification.NotificationProcessor;
import vn.paytech.utilities.DateTimeTool;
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
			
			//	REQ 
			if(execPaymentAutos.getType().equalsIgnoreCase("SCAN")) {
				
				//	UPDATE
				String reload = ContractDAO.updateScanStatus(execPaymentAutos.getContractReg());
				if(reload.equalsIgnoreCase(Suggest.SUCCESS) == false) {
					
					System.out.println(">> RELOAD: [ Update: "+reload+" | "+execPaymentAutos.getContractReg().toJSON()+"]");
					
					NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+reload+" | "+execPaymentAutos.getContractReg().toJSON()+"]");
					notify.start();
					return;
				}
				
				ContractBillingJob contractBillingJob = new ContractBillingJob();
				contractBillingJob.setBillId(execPaymentAutos.getRequestId());
				contractBillingJob.setContractId(execPaymentAutos.getContractId());
				contractBillingJob.setAccountId(execPaymentAutos.getAccountId());
				contractBillingJob.setBillingCycle(DateTimeTool.getCurrentBillingCycle());
				contractBillingJob.setStatus("REQ");
				contractBillingJob.setReason("Chờ truy vấn");
				contractBillingJob.setMappingId(execPaymentAutos.getMappingId());
				
				//	
				String save = ContractBillingJobDAO.insert(contractBillingJob);
				System.out.println(">> save: " + save);
				if(save.equalsIgnoreCase(Suggest.SUCCESS) == false) {
					
					NotificationProcessor notify	=	new NotificationProcessor(">> INSERT orderPayment: [ save: "+save+" | "+contractBillingJob.toJSON()+"]");
					notify.start();
					
				}else {
					
					FileLogger.log(">> INSERT BILLDING ORDER - Request: orderId["+execPaymentAutos.getOrderId()+"]["+execPaymentAutos.toJSON()+"]", LogType.AUTOPAYMENT);
					String result = Suggest.SUCCESS;
					FileLogger.log(">> REGISTER ORDER - Response: orderId["+execPaymentAutos.getOrderId()+"][referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]", LogType.AUTOPAYMENT);
					
					System.out.println(">> REGISTER ORDER - Response: [referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]");
				}
			}
			
			else if(execPaymentAutos.getType().equalsIgnoreCase("QUERY")) {

				//UPDATE
				String reload = ContractBillingJobDAO.updateStatusAndReloadTime(execPaymentAutos.getContractBillingJob());
				if(reload.equalsIgnoreCase(Suggest.SUCCESS) == false) {
					
					System.out.println(">> RELOAD: [ Update: "+reload+" | "+execPaymentAutos.getContractReg().toJSON()+"]");
					
					NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+reload+" | "+execPaymentAutos.getContractReg().toJSON()+"]");
					notify.start();
					return;
					
					// 	thuongnv: 
					//		+	Cần check lại luồng return này xem có bị dừng hẳn luồng không
					//		+	Cần cảnh báo check cước khi vượt quá số lượt (cấu hình) cho phép
				}
				
				//	
				FileLogger.log(">> CHECK AMOUNT - Request: orderId["+execPaymentAutos.getOrderId()+"]["+execPaymentAutos.toJSON()+"]", LogType.AUTOPAYMENT);
				String result = MainAPI.queryCustomer(execPaymentAutos);
				FileLogger.log(">> CHECK AMOUNT - Response: orderId["+execPaymentAutos.getOrderId()+"][referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]", LogType.AUTOPAYMENT);

				System.out.println(">> CHECK AMOUNT - Response: [referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]");
				

				
			}
			
			else if (execPaymentAutos.getType().equalsIgnoreCase("CREATE_ORDER")) {
				
				String batchId = execPaymentAutos.getPrefix() + execPaymentAutos.getAccountId() + DateTimeTool.getCurrentBillingCycle() + execPaymentAutos.getStartTime().toString(); 
				//
				OrderBatch orderBatch = new OrderBatch();
				orderBatch.setBatchId(batchId);
				orderBatch.setBatchType(execPaymentAutos.getBatchType());
				orderBatch.setStatus("PRC");
				orderBatch.setReason("Đang xử lý");
				orderBatch.setBillStatus("000");
				orderBatch.setBillCount(0);
				orderBatch.setReconStatus("000");
				orderBatch.setReconCount(0);
				orderBatch.setAcountId(execPaymentAutos.getAccountId());
				orderBatch.setLeader(execPaymentAutos.getLeader());
				orderBatch.setManager(execPaymentAutos.getManager());
				orderBatch.setPartnerId(execPaymentAutos.getPartnerId());				
				orderBatch.setStartBillTime(execPaymentAutos.getBillTime());
				orderBatch.setStartReconTime(execPaymentAutos.getReconTime());
				//
				OrderPayment orderPayment = new OrderPayment();
				orderPayment.setOrderId(execPaymentAutos.getOrderId());
				orderPayment.setPartnerId(execPaymentAutos.getPartnerId());
				orderPayment.setAccountId(execPaymentAutos.getAccountId());
				orderPayment.setMappingId(execPaymentAutos.getMappingId());
				orderPayment.setConfigId(execPaymentAutos.getConfigId());
				orderPayment.setStatus("REQ");
				orderPayment.setReason("Đang truy vấn");
				orderPayment.setLeader(execPaymentAutos.getLeader());
				orderPayment.setManager(execPaymentAutos.getManager());
				orderPayment.setBatchId(batchId);
				
				execPaymentAutos.setOrderPayment(orderPayment);
				execPaymentAutos.setOrderBatch(orderBatch);
				
				/*	thuongnv: 
					+	Sửa lại luồng này -> Cần insert OrderBatch trước khi insert OrderPayment
				 */
				
				//	
				if(execPaymentAutos.getBatchType().equalsIgnoreCase("AUTO")) {
					
					String saveOrderBatch = OrderBatchDAO.insertOrderBatch(execPaymentAutos);
					System.out.println(">> saveOrderBatch: " + saveOrderBatch);
					
					if(saveOrderBatch.equalsIgnoreCase(Suggest.SUCCESS) == false) {
						
						NotificationProcessor notify	=	new NotificationProcessor(">> INSERT orderBatch: [ save: "+saveOrderBatch+" | "+orderPayment.toJSON()+"]");
						notify.start();
						
					}else {
						
						String save = ContractDAO.insertOrderPayment(execPaymentAutos);
						System.out.println(">> save: " + save);
						if(save.equalsIgnoreCase(Suggest.SUCCESS) == false) {
							
							NotificationProcessor notify	=	new NotificationProcessor(">> INSERT orderPayment: [ save: "+save+" | "+orderPayment.toJSON()+"]");
							notify.start();
							
						}else {
							
							FileLogger.log(">> REGISTER ORDER - Request: orderId["+execPaymentAutos.getOrderId()+"]["+execPaymentAutos.toJSON()+"]", LogType.AUTOPAYMENT);
							String result 	= 	MainAPI.registerOrder(execPaymentAutos);
							FileLogger.log(">> REGISTER ORDER - Response: orderId["+execPaymentAutos.getOrderId()+"][referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]", LogType.AUTOPAYMENT);
							
							System.out.println(">> REGISTER ORDER - Response: [referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]");
						}
					}
					
				}else if(execPaymentAutos.getBatchType().equalsIgnoreCase("MANUAL")) {
					
					OrderBatch infoOrderBatch	=	OrderBatchDAO.getOneOrderBatch(execPaymentAutos.getAccountId(), execPaymentAutos.getBatchType(), "NEW");
					if(orderBatch.getResult().equalsIgnoreCase("SUC") == false) {
						
						NotificationProcessor notify	=	new NotificationProcessor(">> INFO orderBatch: [ infoOrderBatch: ORDER_ID_WRONG]");
						notify.start();
					}
					
					execPaymentAutos.getOrderBatch().setBatchId(infoOrderBatch.getBatchId());
					
					String save = ContractDAO.insertOrderPayment(execPaymentAutos);
					System.out.println(">> save: " + save);
					if(save.equalsIgnoreCase(Suggest.SUCCESS) == false) {
						
						NotificationProcessor notify	=	new NotificationProcessor(">> INSERT orderPayment: [ save: "+save+" | "+orderPayment.toJSON()+"]");
						notify.start();
						
					}else {
						
						FileLogger.log(">> REGISTER ORDER - Request: orderId["+execPaymentAutos.getOrderId()+"]["+execPaymentAutos.toJSON()+"]", LogType.AUTOPAYMENT);
						String result 	= 	MainAPI.registerOrder(execPaymentAutos);
						FileLogger.log(">> REGISTER ORDER - Response: orderId["+execPaymentAutos.getOrderId()+"][referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]", LogType.AUTOPAYMENT);
						
						System.out.println(">> REGISTER ORDER - Response: [referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]");
					}
				}
				
				
				// 	thuongnv: bo logic xu ly nay cua QuocTM
				/*
				String save = ContractDAO.insertOrderPayment(execPaymentAutos);
				System.out.println(">> save: " + save);
				if(save.equalsIgnoreCase(Suggest.SUCCESS) == false) {
					
					NotificationProcessor notify	=	new NotificationProcessor(">> INSERT orderPayment: [ save: "+save+" | "+orderPayment.toJSON()+"]");
					notify.start();
					
				}else {
					String saveOrderBatch = OrderBatchDAO.insertOrderBatch(execPaymentAutos);
					System.out.println(">> saveOrderBatch: " + saveOrderBatch);
					
					FileLogger.log(">> REGISTER ORDER - Request: orderId["+execPaymentAutos.getOrderId()+"]["+execPaymentAutos.toJSON()+"]", LogType.AUTOPAYMENT);
					String result = MainAPI.registerOrder(execPaymentAutos);
					FileLogger.log(">> REGISTER ORDER - Response: orderId["+execPaymentAutos.getOrderId()+"][referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]", LogType.AUTOPAYMENT);
					
					System.out.println(">> REGISTER ORDER - Response: [referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]");
				}*/

			}
			
			//	WFP 
			else if(execPaymentAutos.getType().equalsIgnoreCase("APPROVE")) {
				
				System.out.println(">> CONFIRM ORDER - Request: ["+execPaymentAutos.toJSON()+"]");
				 
				
				FileLogger.log(">> CONFIRM ORDER - Request: orderId["+execPaymentAutos.getOrderId()+"]["+execPaymentAutos.toJSON()+"]", LogType.AUTOPAYMENT);
				String result = MainAPI.confirmOrder(execPaymentAutos);
				FileLogger.log(">> CONFIRM ORDER - Response: orderId["+execPaymentAutos.getOrderId()+"][referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]", LogType.AUTOPAYMENT);
				
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		}
	}
}





