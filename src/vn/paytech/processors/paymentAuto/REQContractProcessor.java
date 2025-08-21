/**
 * 
 */
package vn.paytech.processors.paymentAuto;

import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;
import java.util.List;

import com.google.gson.Gson;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.config.MainConfig;
import vn.paytech.connect.ProviderHub;
import vn.paytech.dao.ContractBillingJobDAO;
import vn.paytech.dao.ContractDAO;
import vn.paytech.dao.OrderDAO;
import vn.paytech.dao.OrderPaymentDAO;
import vn.paytech.entities.ContractReg;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.Order;
import vn.paytech.entities.OrderPayment;
import vn.paytech.entities.PaymentAuto;
import vn.paytech.entities.Product;
import vn.paytech.entities.Telegram;
import vn.paytech.notification.NotificationProcessor;
import vn.paytech.processors.MainProcessor;
import vn.paytech.processors.RequestThread;
import vn.paytech.utilities.Commons;
import vn.paytech.utilities.FileLogger;

/**
 * @author Admin
 *
 */
public class REQContractProcessor extends Thread {
	
	private static REQContractProcessor _shareInstance = null;
	public static REQContractProcessor shareInstance() {
		if (_shareInstance == null)
			new REQContractProcessor();
		return _shareInstance;
	}
	public REQContractProcessor() {
		_shareInstance = this;
	}

	public static long last_time_scanned 	=	0;
	
	public void run() {
		
		/*
		--	Kiểm tra trạng thái truy vấn & gửi mail thông báo cước
		
		- 	Lấy đơn đang REQ (TBL_ORDER_PAYMENTS.STATUS = REQ)
		-	Nếu TBL_ORDER_PAYMENTS.STATUS = REQ, TBL_ORDERS.STATUS = REA -> Cập nhật TBL_ORDER_PAYMENTS.STATUS = REA
		- 	Cập nhật tăng số lượt reload_count
		- 	Nếu đơn hàng nào có số lượt reload_count > X -> Gửi cảnh báo truy vấn đơn hàng lên tele
		- 	Nếu trạng thái đơn hàng = REA và TBL_ORDER_PAYMENTS.SEND_MAIL = 0 -> Gửi mail thông báo cước ( kèm time nạp tiền để duyệt tự động ) và đánh dấu TBL_ORDER_PAYMENTS.SEND_MAIL = 1 & update reload_count = 0
		*/		
		
		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> REQContractProcessor is starting up ...");
		
		
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(MainConfig.TIME_SLEEP_PAYMENT_AUTO * 1000);
				if((new Date()).getTime() - last_time_scanned > MainConfig.TIME_RELOAD_PAYMENT_AUTO * 1000){
					last_time_scanned	=	(new Date()).getTime();
					if(MainConfig.ALLOW_PAYMENT_AUTO_PROCESSOR != 1) continue;
					
					//	Lấy đơn đang REQ (TBL_ORDER_PAYMENTS.STATUS = REQ)
					ArrayList<OrderPayment>		orderPayments	=	ContractDAO.getOrderPayments("REQ");
					//
					if(orderPayments.size() > 0){
						//
						for (OrderPayment orderPayment : orderPayments) {
							
							System.out.println(">> Truy van don hang: "+ orderPayment.getOrderId() + " | status: "+ orderPayment.getStatus() + " | OrderStatus: "+ orderPayment.getOrderStatus());
							
							if(orderPayment.getStatus().equalsIgnoreCase("REQ") && 
								orderPayment.getOrderStatus() == null)								
							{
								NotificationProcessor notify	=	new NotificationProcessor(">> CANH BAO: [ Don hang: "+ orderPayment.getOrderId() + " | Không tồn tại đơn hàng trong bảng TBL_ORDERS]");
								notify.start();
								continue;
								
							}
							else if(orderPayment.getStatus().equalsIgnoreCase("REQ") == true && 
								orderPayment.getOrderStatus().equalsIgnoreCase("NEW") == true) 
							{
								// UPDATE RELOAD_COUNT kiem tra TRUY VAN
								orderPayment.setOldStatus("REQ");
								orderPayment.setStatus("REQ");
								orderPayment.setReason("Đang truy vấn");
							}							
							//	Nếu TBL_ORDER_PAYMENTS.STATUS = REQ, TBL_ORDERS.STATUS = REA 
							//	-> Cập nhật TBL_ORDER_PAYMENTS.STATUS = REA -> Gọi hàm gửi mail thông báo cước
							else if(orderPayment.getStatus().equalsIgnoreCase("REQ") == true && 
								orderPayment.getOrderStatus().equalsIgnoreCase("REA") == true) 
							{								
								// Cap nhat bang TBL_ORDER_PAYMENTS		
								orderPayment.setOldStatus("REQ");
								orderPayment.setStatus("REA");
								orderPayment.setReason("Chờ xác nhận thanh toán");
								
								// Kiểm tra bảng TBL_TRANSACTION những order_id có STATUS = REJ và REASON bắt đầu bằng T005 - Hủy truy vấn 
								// Xử lý update TBL_CONTRACT_BILLING_JOBS: ORDER_ID = '' & IS_GROUPED = 0
								// Select TARGET theo orderId từ TBL_TRANSACTIONS (REJ/T005) rồi update CBJ theo (CONTRACT_ID, ORDER_ID)
							    String resetRes = ContractBillingJobDAO.resetJobsRejT005ByOrder(orderPayment.getOrderId());
							    if (!Suggest.SUCCESS.equalsIgnoreCase(resetRes)) {
							        String warn = "[WARN] resetJobsRejT005ByOrder FAIL | orderId=" + orderPayment.getOrderId()
							                    + " | result=" + resetRes;
							        System.out.println(warn);
							        try { FileLogger.log(warn, LogType.AUTOPAYMENT); } catch (Exception ignore) {}
							    }
								
							}
							else if(orderPayment.getStatus().equalsIgnoreCase("REQ") == true && 
								orderPayment.getOrderStatus().equalsIgnoreCase("REJ") == true) 
							{								
								// Cap nhat bang TBL_ORDER_PAYMENTS		
								orderPayment.setOldStatus("REQ");
								orderPayment.setStatus("REJ");
								orderPayment.setReason("Reject");
								
								orderPayment.setUpdateContractReg(false);
								
								// Select TARGET theo orderId từ TBL_TRANSACTIONS (REJ/T005) rồi update CBJ theo (CONTRACT_ID, ORDER_ID)
							    String resetRes = ContractBillingJobDAO.resetJobsRejT005ByOrder(orderPayment.getOrderId());
							    if (!Suggest.SUCCESS.equalsIgnoreCase(resetRes)) {
							        String warn = "[WARN] resetJobsRejT005ByOrder FAIL | orderId=" + orderPayment.getOrderId()
							                    + " | result=" + resetRes;
							        System.out.println(warn);
							        try { FileLogger.log(warn, LogType.AUTOPAYMENT); } catch (Exception ignore) {}
							    }
							}
							else {
								
								NotificationProcessor notify	=	new NotificationProcessor(">> CANH BAO: [ Lệch trạng thái orderPayment("+orderPayment.getStatus()+") vs order("+orderPayment.getOrderStatus()+") | Don hang: "+ orderPayment.getOrderId() +"]");
								notify.start();
								continue;
							}
							
							// Update orderPayment
							String update = ContractDAO.updateOrderPayment(orderPayment);
							if(update.equalsIgnoreCase(Suggest.SUCCESS) == false) {
								
								System.out.println(">> updateOrderPayment: [ update: "+update+" | "+orderPayment.toJSON()+"]");
								
								NotificationProcessor notify	=	new NotificationProcessor(">> updateOrderPayment: [ update: "+update+" | "+orderPayment.toJSON()+"]");
								notify.start();
								continue;
							}
							
							// Gui mail thong bao cuoc
							if(orderPayment.getStatus().equalsIgnoreCase("REA") == true && 
								orderPayment.getOrderStatus().equalsIgnoreCase("REA") == true) 
							{
								// Update send to 099 // Cho gui mail
								ExecPaymentAuto execPaymentAutos = new ExecPaymentAuto();
								execPaymentAutos.setOrderId(orderPayment.getOrderId());
								execPaymentAutos.setStatus(orderPayment.getStatus());
								
								execPaymentAutos.setBillStatus("099");
								execPaymentAutos.setBillCount(0);
								
								String sendMail = OrderPaymentDAO.updateStatusSendMail(execPaymentAutos);
								if(sendMail.equalsIgnoreCase(Suggest.SUCCESS) == false) {
									System.out.println(">> RELOAD: [ Update: "+sendMail+" | "+execPaymentAutos.toJSON()+"]");
									
									NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+sendMail+" | "+execPaymentAutos.toJSON()+"]");
									notify.start();
								}								
							}
								
							// Gui canh bao tele
							if(orderPayment.getReloadCount() >= MainConfig.LIMIT_NOTI_TELE && 
								orderPayment.getReloadCount() <=20 &&
								orderPayment.getOrderStatus().equalsIgnoreCase("NEW") == true) {
								
								Order order = OrderDAO.getOrder(orderPayment.getOrderId());
								if (Suggest.ORDER_ID_WRONG.equals(order.getStatus())) {
									FileLogger.log(">> RESULT SEND TELEGRAM NOT FOUND ORDER: "+orderPayment.getOrderId()+"]", LogType.MAIN);
									continue;
								}
								

								int countOrderPending = order.getTotalCount() - order.getQueryCount();
								if (countOrderPending > 0) {
									String ratioOrderPending = countOrderPending + "/" + order.getTotalCount();
									
									StringBuilder sb = new StringBuilder();
									sb.append("⚠️ *TRUY VẤN TỰ ĐỘNG PENDING* ⚠️\n");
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
		
		FileLogger.debug(">> REQContractProcessor was stoped working ...");
		FileLogger.debug("-------------------------------------------------------");
	}

}
