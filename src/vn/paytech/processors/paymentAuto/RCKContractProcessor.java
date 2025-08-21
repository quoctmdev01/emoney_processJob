/**
 * 
 */
package vn.paytech.processors.paymentAuto;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.config.MainConfig;
import vn.paytech.connect.ProviderHub;
import vn.paytech.dao.AccountDAO;
import vn.paytech.dao.ContractDAO;
import vn.paytech.dao.OrderBatchDAO;
import vn.paytech.dao.OrderDAO;
import vn.paytech.dao.OrderPaymentDAO;
import vn.paytech.entities.Account;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.Order;
import vn.paytech.entities.OrderBatch;
import vn.paytech.entities.OrderPayment;
import vn.paytech.entities.PaymentAuto;
import vn.paytech.entities.Telegram;
import vn.paytech.notification.NotificationProcessor;
import vn.paytech.processors.MainProcessor;
import vn.paytech.utilities.Commons;
import vn.paytech.utilities.FileLogger;

/**
 * @author Admin
 *
 */
public class RCKContractProcessor extends Thread {
	
	private static RCKContractProcessor _shareInstance = null;
	public static RCKContractProcessor shareInstance() {
		if (_shareInstance == null)
			new RCKContractProcessor();
		return _shareInstance;
	}
	public RCKContractProcessor() {
		_shareInstance = this;
	}

	public static long last_time_scanned 	=	0;
	
	public void run() {
		
		/*
		-- 	Kiểm tra trạng thái gạch cước & gửi mail đối soát thanh toán cho đối tác
		
		- 	Hệ thống tự động kiểm tra trạng thái thanh toán của đơn hàng và gửi files đối soát ngay sau khi đơn hàng SUC
		- 	Nếu đơn hàng nào có số lượt reload_count > X -> Gửi cảnh báo gạch cước đơn hàng lên tele
		- 	Nếu trạng thái đơn hàng = SUC -> Gửi mail thông báo cước và cập nhật trạng thái SUC (Thành công) & update reload_count = 0, reset trạng thái quét
		*/		
		
		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> RCKContractProcessor is starting up ...");
		System.out.println("RCKContractProcessor is starting up ...");
		
		
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(MainConfig.TIME_SLEEP_PAYMENT_AUTO * 1000);
				if((new Date()).getTime() - last_time_scanned > MainConfig.TIME_RELOAD_PAYMENT_AUTO * 1000){
					last_time_scanned	=	(new Date()).getTime();
					if(MainConfig.ALLOW_PAYMENT_AUTO_PROCESSOR != 1) continue;					
					//	Lay don da duyet
					ArrayList<OrderPayment>		orderPayments	=	ContractDAO.getOrderPayments("APP");					
					//
					if(orderPayments.size() > 0){						
						//
						for (OrderPayment orderPayment : orderPayments) {
							//	Nếu TBL_ORDER_PAYMENTS.STATUS = APP, TBL_ORDERS.STATUS = SUC 
							//	-> Cập nhật TBL_ORDER_PAYMENTS.STATUS = SUC -> Gọi hàm gửi mail thông báo đối soát
							if(orderPayment.getStatus().equalsIgnoreCase("APP") == true && 
								orderPayment.getOrderStatus().equalsIgnoreCase("SUC") == true) 
							{								
								// Cap nhat bang TBL_ORDER_PAYMENTS
								orderPayment.setOldStatus("APP");
								orderPayment.setStatus("SUC");
								orderPayment.setReason("Gạch nợ Thành công");

							}
							else if(orderPayment.getStatus().equalsIgnoreCase("APP") == true && 
								orderPayment.getOrderStatus().equalsIgnoreCase("FAI") == true) 
							{	
								// Cap nhat bang TBL_ORDER_PAYMENTS
								orderPayment.setOldStatus("APP");
								orderPayment.setStatus("FAI");
								orderPayment.setReason("Gạch nợ Thất bại");
								
							}
							else {								
								//	UPDATE RELOAD_COUNT OrderPayment
								//orderPayment.setMappingId(orderPayment.getMappingId());
								orderPayment.setOldStatus("APP");
								orderPayment.setStatus("APP");
								orderPayment.setReason("Đã duyệt");
								
							}
							
							
							// updateOrderPayment
							String updateAPP = ContractDAO.updateOrderPayment(orderPayment);
							if(updateAPP.equalsIgnoreCase(Suggest.SUCCESS) == false) {
								
								NotificationProcessor notify	=	new NotificationProcessor(">> updateOrderPayment: [ updateAPP: "+updateAPP+" | "+orderPayment.toJSON()+"]");
								notify.start();
								continue;
							}
							
							// Viết logic kiểm tra. Trong danh sách orderPayment của BatchId có orderPayment nào status = APP", "REQ", "NEW", "REA", "SUC" không. Nếu không có thì kết thúc
							boolean blocked = OrderPaymentDAO.existsAnyInStatuses(orderPayment.getBatchId(), "APP", "REQ", "NEW", "REA", "SUC");
							if (!blocked) {
								FileLogger.debug("Order " + orderPayment.getBatchId() + " Kết thúc quá trình xử lý vì failed hết.");
								orderPayment.setStatus("FINISH");
								orderPayment.setReason("Kết thúc");
								
								updateAPP = ContractDAO.updateOrderPayment(orderPayment);
								if(updateAPP.equalsIgnoreCase(Suggest.SUCCESS) == false) {
									
									NotificationProcessor notify	=	new NotificationProcessor(">> updateOrderPayment: [ updateAPP: "+updateAPP+" | "+orderPayment.toJSON()+"]");
									notify.start();
									continue;
								}
							}
							
							
							// Gui mail thong bao cuoc
							if(orderPayment.getStatus().equalsIgnoreCase("SUC") == true && 
								orderPayment.getOrderStatus().equalsIgnoreCase("SUC") == true) 
							{
								// Update send to 099 // Cho gui mail
								ExecPaymentAuto execPaymentAutos = new ExecPaymentAuto();
								execPaymentAutos.setOrderId(orderPayment.getOrderId());
								execPaymentAutos.setStatus(orderPayment.getStatus());
								
								execPaymentAutos.setReconStatus("099");
								execPaymentAutos.setReconCount(0);
								
								OrderBatch orderBatch = new OrderBatch();
								orderBatch.setBatchId(orderPayment.getBatchId());
								execPaymentAutos.setOrderBatch(orderBatch);
								
								String sendMail = OrderBatchDAO.updateStatusSendMail(execPaymentAutos);
								if(sendMail.equalsIgnoreCase(Suggest.SUCCESS) == false) {
									System.out.println(">> RELOAD: [ Update: "+sendMail+" | "+execPaymentAutos.toJSON()+"]");
									
									NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+sendMail+" | "+execPaymentAutos.toJSON()+"]");
									notify.start();
								}
							}							
							
							// Gui canh bao tele
							if(orderPayment.getReloadCount() >= MainConfig.LIMIT_NOTI_TELE && 
								orderPayment.getReloadCount() <=20 &&
								orderPayment.getStatus().equalsIgnoreCase("APP") == true) 
							{
								Order order = OrderDAO.getOrder(orderPayment.getOrderId());
								if (Suggest.ORDER_ID_WRONG.equals(order.getStatus())) {
									FileLogger.log(">> RESULT SEND TELEGRAM NOT FOUND ORDER: "+orderPayment.getOrderId()+"]", LogType.MAIN);
									continue;
								}
								
								if (order.getRemainCount() > 0) {
									String ratioOrderPending = order.getRemainCount() + "/" + order.getTotalCount();
									
									StringBuilder sb = new StringBuilder();
									sb.append("⚠️ *CẢNH BÁO GẠCH CƯỚC PENDING* ⚠️\n");
									sb.append(String.format("`%s: %s`\n", Commons.getAlignedString("Đại lý", 15), Commons.getAlignedString(order.getAccountId(), 18)));
									sb.append(String.format("`%s: %s`\n", Commons.getAlignedString("Lượng pending",15), Commons.getAlignedString(ratioOrderPending,18)));
									sb.append(String.format("`%s: %s`\n", Commons.getAlignedString("Mã đơn hàng",15), Commons.getAlignedString(order.getOrderId(),18)));
									
									//sb.append(pendingSb);

									String resultSendTelegram = ProviderHub.sendTelegramProviderHub(new Telegram(MainConfig.REPORT_BOT_ID, MainConfig.REPORT_GROUP_ID, sb.toString()));
									FileLogger.log(">> RESULT SEND TELEGRAM " + resultSendTelegram + "]", LogType.MAIN);
								}
								
							}
							
						}	
						
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
				FileLogger.log(e, LogType.ERROR);
			}
		}
		
		
		FileLogger.debug(">> RCKContractProcessor was stoped working ...");
		FileLogger.debug("-------------------------------------------------------");
		
		System.out.println("RCKContractProcessor was stoped working ...");
	}

}
