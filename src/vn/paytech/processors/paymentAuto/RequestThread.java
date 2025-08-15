package vn.paytech.processors.paymentAuto;

import java.util.UUID;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.connect.MainAPI;
import vn.paytech.dao.ContractBillingJobDAO;
import vn.paytech.dao.ContractDAO;
import vn.paytech.dao.OrderBatchDAO;
import vn.paytech.entities.ContractBillingJob;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.OrderBatch;
import vn.paytech.entities.OrderPayment;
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
					
					NotificationProcessor notify	=	new NotificationProcessor(">> INSERT BILLDING JOBS: [ save: "+save+" | "+contractBillingJob.toJSON()+"]");
					notify.start();
					
				}else {
					FileLogger.log(">> INSERT BILLDING JOBS [accountId: "+execPaymentAutos.getAccountId()+"][contractId:"+execPaymentAutos.getContractId()+"]", LogType.AUTOPAYMENT);
				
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
				FileLogger.log(">> CHECK AMOUNT - Request: billId["+execPaymentAutos.getContractBillingJob().getBillId()+"]["+execPaymentAutos.toJSON()+"]", LogType.AUTOPAYMENT);
				String result 	= 	MainAPI.queryCustomer(execPaymentAutos);
				FileLogger.log(">> CHECK AMOUNT - Response: billId["+execPaymentAutos.getContractBillingJob().getBillId()+"]["+result+"]", LogType.AUTOPAYMENT);

			}

			else if (execPaymentAutos.getType().equalsIgnoreCase("CREATE_ORDER")) {
				OrderBatch orderBatch	= null;

				if(execPaymentAutos.getBatchType().equalsIgnoreCase("MANUAL")) {
					orderBatch	=	OrderBatchDAO.getOneOrderBatch(execPaymentAutos.getAccountId(), execPaymentAutos.getBatchType(), "PRC");
					if(orderBatch.getResult().equalsIgnoreCase("SUC") == false) {

						NotificationProcessor notify	=	new NotificationProcessor(">> INFO orderBatch: [ infoOrderBatch: ORDER_ID_WRONG]");
						notify.start();
					}
				} else if (execPaymentAutos.getBatchType().equalsIgnoreCase("AUTO")) {
					String batchId = execPaymentAutos.getPrefix() + execPaymentAutos.getAccountId() + DateTimeTool.getCurrentBillingCycle() + execPaymentAutos.getStartTime().toString().replaceAll(":", ""); 
					//
					orderBatch = new OrderBatch();
					orderBatch.setBatchId(batchId);
					orderBatch.setBatchType(execPaymentAutos.getBatchType());
					orderBatch.setStatus("PRC");
					orderBatch.setReason("Đang xử lý");
					orderBatch.setBillStatus("099");
					orderBatch.setBillCount(0);
					orderBatch.setReconStatus("000");
					orderBatch.setReconCount(0);
					orderBatch.setAcountId(execPaymentAutos.getAccountId());
					orderBatch.setLeader(execPaymentAutos.getLeader());
					orderBatch.setManager(execPaymentAutos.getManager());
					orderBatch.setPartnerId(execPaymentAutos.getPartnerId());	
					orderBatch.setMappingId(execPaymentAutos.getMappingId());
					orderBatch.setConfigId(execPaymentAutos.getConfigId());
				}
				
				
				//
				OrderPayment orderPayment = new OrderPayment();
				orderPayment.setOrderId(execPaymentAutos.getOrderId());
				orderPayment.setPartnerId(execPaymentAutos.getPartnerId());
				orderPayment.setAccountId(execPaymentAutos.getAccountId());
				orderPayment.setStatus("REQ");
				orderPayment.setReason("Đang truy vấn");
				orderPayment.setLeader(execPaymentAutos.getLeader());
				orderPayment.setManager(execPaymentAutos.getManager());
				orderPayment.setBatchId(orderBatch.getBatchId());
				
				execPaymentAutos.setOrderPayment(orderPayment);
				execPaymentAutos.setOrderBatch(orderBatch);
				
				
				// kiểm tra batchId có tồn tại trong bảng TBL_ORDER_BATCHES chưa? nếu đã tồn tại thì không cần tạo mới nữa | chưa thì tạo mới
				// todo 
				
				
				// Thực hiện một loạt các thao tác với bảng TBL_ORDER_BATCHES và TBL_ORDER_PAYMENTS và TBL_CONTRACTS_BILLING_JOBS
				// todo 
				
				
				//	
				//if(execPaymentAutos.getBatchType().equalsIgnoreCase("AUTO")) {
					

					String resultUpdate = ContractBillingJobDAO.upsertAll_CreateOrder(execPaymentAutos);
					System.out.println(">> upsertAll_CreateOrder: " + resultUpdate);

					if (!Suggest.SUCCESS.equalsIgnoreCase(resultUpdate)
					        && !Suggest.ORDER_ID_OR_TRANSACTION_ID_DUPLICATED.equalsIgnoreCase(resultUpdate)) {
					    NotificationProcessor notify = new NotificationProcessor(
					        ">> FAIL all-in-one: " + resultUpdate + " | " + execPaymentAutos.toJSON()
					    );
					    notify.start();
					    return;
					}else {
							FileLogger.log(">> REGISTER ORDER - Request: orderId["+execPaymentAutos.getOrderId()+"]["+execPaymentAutos.toJSON()+"]", LogType.AUTOPAYMENT);
							String result 	= 	MainAPI.registerOrder(execPaymentAutos);
							FileLogger.log(">> REGISTER ORDER - Response: orderId["+execPaymentAutos.getOrderId()+"][referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]", LogType.AUTOPAYMENT);
							
							System.out.println(">> REGISTER ORDER - Response: [referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]");
					}
					
//				}else if(execPaymentAutos.getBatchType().equalsIgnoreCase("MANUAL")) {
//					
//					OrderBatch infoOrderBatch	=	OrderBatchDAO.getOneOrderBatch(execPaymentAutos.getAccountId(), execPaymentAutos.getBatchType(), "NEW");
//					if(infoOrderBatch.getResult().equalsIgnoreCase("SUC") == false) {
//						
//						NotificationProcessor notify	=	new NotificationProcessor(">> INFO orderBatch: [ infoOrderBatch: ORDER_ID_WRONG]");
//						notify.start();
//					}
//					
//					execPaymentAutos.getOrderBatch().setBatchId(infoOrderBatch.getBatchId());
//					
//					String save = ContractDAO.insertOrderPayment(execPaymentAutos);
//					System.out.println(">> save: " + save);
//					if(save.equalsIgnoreCase(Suggest.SUCCESS) == false) {
//						
//						NotificationProcessor notify	=	new NotificationProcessor(">> INSERT orderPayment: [ save: "+save+" | "+orderPayment.toJSON()+"]");
//						notify.start();
//						
//					}else {
//						
//						FileLogger.log(">> REGISTER ORDER - Request: orderId["+execPaymentAutos.getOrderId()+"]["+execPaymentAutos.toJSON()+"]", LogType.AUTOPAYMENT);
//						String result 	= 	MainAPI.registerOrder(execPaymentAutos);
//						FileLogger.log(">> REGISTER ORDER - Response: orderId["+execPaymentAutos.getOrderId()+"][referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]", LogType.AUTOPAYMENT);
//						
//						System.out.println(">> REGISTER ORDER - Response: [referenceId: "+execPaymentAutos.getAccountId()+" | "+result+"]");
//					}
//				}
				
				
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





