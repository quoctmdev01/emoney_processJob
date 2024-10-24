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
import vn.paytech.dao.OrderDAO;
import vn.paytech.dao.OrderPaymentDAO;
import vn.paytech.entities.Account;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.Order;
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
				Thread.sleep(5000);
				if((new Date()).getTime() - last_time_scanned > MainConfig.TIME_RELOAD_PAYMENT_AUTO * 1000){
					last_time_scanned	=	(new Date()).getTime();
					if(MainConfig.ALLOW_PAYMENT_AUTO_PROCESSOR != 1) continue;
					//
					
//				 	Lấy đơn đang REQ (TBL_ORDER_PAYMENTS.STATUS = REQ)
					ArrayList<OrderPayment>		orderPayments	=	ContractDAO.getOrderPayments("APP");
					Hashtable<String, String> 	TEMP = new Hashtable<String, String>();
					
//					System.out.println("RCKContractProcessor orderPayments.size(): "+ orderPayments.size());
					
					//
					if(orderPayments.size() > 0){
						
						//
						for (OrderPayment orderPayment : orderPayments) {
							
							//	UPDATE RELOAD_COUNT kiem tra GACH CUOC
							orderPayment.setMappingId(orderPayment.getMappingId());
							orderPayment.setOldStatus("APP");
							orderPayment.setStatus("APP");
							String updateAPP = ContractDAO.updateOrderPayment(orderPayment);
							if(updateAPP.equalsIgnoreCase(Suggest.SUCCESS) == false) {
								
								System.out.println(">> updateOrderPayment: [ updateAPP: "+updateAPP+" | "+orderPayment.toJSON()+"]");
								
								NotificationProcessor notify	=	new NotificationProcessor(">> updateOrderPayment: [ updateAPP: "+updateAPP+" | "+orderPayment.toJSON()+"]");
								notify.start();
								return;
							}
							
							
							//	Nếu TBL_ORDER_PAYMENTS.STATUS = APP, TBL_ORDERS.STATUS = SUC 
							//	-> Cập nhật TBL_ORDER_PAYMENTS.STATUS = SUC -> Gọi hàm gửi mail thông báo đối soát
							if(orderPayment.getStatus().equalsIgnoreCase("APP") == true && 
								orderPayment.getOrderStatus().equalsIgnoreCase("SUC") == true) 
							{
								
								// Cap nhat bang TBL_ORDER_PAYMENTS
								orderPayment.setOldStatus("APP");
								orderPayment.setStatus("SUC");
								String updateSUC = ContractDAO.updateOrderPayment(orderPayment);
								if(updateSUC.equalsIgnoreCase(Suggest.SUCCESS) == false) {
									
									System.out.println(">> updateOrderPayment: [ updateSUC: "+updateSUC+" | "+orderPayment.toJSON()+"]");
									
									NotificationProcessor notify	=	new NotificationProcessor(">> updateOrderPayment: [ updateSUC: "+updateSUC+" | "+orderPayment.toJSON()+"]");
									notify.start();
									return;
								}
								
								// UPDATE TBL_TEMPLATE_MAPPINGS trang thai quet			
								PaymentAuto partnerPayment = new PaymentAuto();
								partnerPayment.setMappingId(orderPayment.getMappingId());
								partnerPayment.setScanStatus("SUC");
								partnerPayment.setScanReason("Thanh cong");
								String updateJobSUC = ContractDAO.updateStatusJob(partnerPayment);
								if(updateJobSUC.equalsIgnoreCase(Suggest.SUCCESS) == false) {
									
									System.out.println(">> updateStatusJob: [ updateJobSUC: "+updateJobSUC+" | "+partnerPayment.toJSON()+"]");
									
									NotificationProcessor notify	=	new NotificationProcessor(">> updateStatusJob: [ updateSUC: "+updateSUC+" | "+partnerPayment.toJSON()+"]");
									notify.start();
									return;
								}

								
								// Gui mail thong bao cuoc
								// Update send to 099 // Chá»� gá»­i mail
								ExecPaymentAuto execPaymentAutos = new ExecPaymentAuto();
								execPaymentAutos.setOrderId(orderPayment.getOrderId());
								execPaymentAutos.setStatus(orderPayment.getStatus());
								execPaymentAutos.setSendCount(0);
								execPaymentAutos.setSendMail("099");
								
								String sendMail = OrderPaymentDAO.updateStatusSendMail(execPaymentAutos);
								if(sendMail.equalsIgnoreCase(Suggest.SUCCESS) == false) {
									System.out.println(">> RELOAD: [ Update: "+sendMail+" | "+execPaymentAutos.toJSON()+"]");
									
									NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+sendMail+" | "+execPaymentAutos.toJSON()+"]");
									notify.start();
								}
								
								
								
							}
							
							
							// Gui canh bao tele
							if(orderPayment.getReloadCount() >= MainConfig.LIMIT_NOTI_TELE && 
								orderPayment.getOrderStatus().equalsIgnoreCase("APP") == true) 
							{
								Order order = OrderDAO.getOrder(orderPayment.getOrderId());
								if (Suggest.ORDER_ID_WRONG.equals(order.getStatus())) {
									FileLogger.log(">> RESULT SEND TELEGRAM NOT FOUND ORDER: "+orderPayment.getOrderId()+"]", LogType.MAIN);
									return;
								}
								
								String ratioOrderPending = order.getRemainCount() + "/" + order.getTotalCount();
								
								StringBuilder sb = new StringBuilder();
								sb.append("⚠️ CẢNH BÁO GẠCH CƯỚC PENDING ⚠️\n");
								sb.append(String.format("`%s: %s`\n", Commons.getAlignedString("Đại lý", 15), Commons.getAlignedString(orderPayment.getAccountId(), 18)));
								sb.append(String.format("`%s: %s`\n", Commons.getAlignedString("Mã đơn hàng",15), Commons.getAlignedString(orderPayment.getAccountId(),18)));
								sb.append(String.format("`%s: %s`\n", Commons.getAlignedString("Lượng pending",15), Commons.getAlignedString(ratioOrderPending,18)));
								
								//sb.append(pendingSb);

								String resultSendTelegram = ProviderHub.sendTelegramProviderHub(new Telegram(MainConfig.REPORT_BOT_ID, MainConfig.REPORT_GROUP_ID, sb.toString()));
								FileLogger.log(">> RESULT SEND TELEGRAM " + resultSendTelegram + "]", LogType.MAIN);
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
	
	public static String getExpiryDate(long time){
		SimpleDateFormat format = new SimpleDateFormat(MainConfig.FORMATTER_DATETIME);
		return format.format(new Date(time));
	}
	
	public static String getTimeNow(){
		SimpleDateFormat format = new SimpleDateFormat(MainConfig.FORMATTER_DATETIME);
		return format.format(new Date());
	}

	public static String getDay() {
		SimpleDateFormat format = new SimpleDateFormat("ddMM");
		return format.format(new Date());
	}

	public static String getDayNow() {
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		return format.format(new Date());
	}

}
