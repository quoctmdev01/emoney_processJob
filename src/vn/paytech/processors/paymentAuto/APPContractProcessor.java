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
import vn.paytech.dao.AccountDAO;
import vn.paytech.dao.ContractDAO;
import vn.paytech.entities.Account;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.OrderPayment;
import vn.paytech.notification.NotificationProcessor;
import vn.paytech.utilities.FileLogger;

/**
 * @author Admin
 *
 */
public class APPContractProcessor extends Thread {
	
	private static APPContractProcessor _shareInstance = null;
	public static APPContractProcessor shareInstance() {
		if (_shareInstance == null)
			new APPContractProcessor();
		return _shareInstance;
	}
	public APPContractProcessor() {
		_shareInstance = this;
	}

	public static long last_time_scanned 	=	0;
	
	static {
		try {
			AccountDAO.shareInstance();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void run() {
		
		/*
		-- 	Quét duyệt đơn hàng tự động
		- 	Đến 12h hệ thống tự động lấy danh sách đơn REA -> So sánh số dư của Đại lý với tiền đơn hàng
		- 	Nếu số dư < tiền đơn hàng 	-> Gửi cảnh báo nạp tiền lên tele
		- 	Nếu số dư >= tiền đơn hàng 	-> Hệ thống gọi hàm xác nhận đơn hàng tự động & update status = APP
		*/
		
		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> APPContractProcessor is starting up ...");
		
		try {
			
			//	Lấy đơn đang REA (TBL_ORDER_PAYMENTS.STATUS = REA)
			ArrayList<OrderPayment>		orderPayments	=	ContractDAO.getOrderPayments("REA");
			Hashtable<String, String> 	TEMP = new Hashtable<String, String>();
			
			System.out.println("orderPayments.size(): "+ orderPayments.size());
			System.out.println("orderPayments.toString(): "+ orderPayments.toString());
			
			if(orderPayments.size() > 0){
				
				//
				ArrayList<RequestThread> requests = new ArrayList<RequestThread>();
				
				for (OrderPayment orderPayment : orderPayments) {
					
					String orderId 		= 	orderPayment.getOrderId();
					long paymentAmount 	= 	orderPayment.getPaymentAmount();
					
					
					int flgContinue 	= 	1;
					
					Account account 	= 	AccountDAO.getAccount(orderPayment.getAccountId());
					if (account == null) {

						flgContinue 	= 	0;
					}
					if (account.getActive() != 1) {

						flgContinue 	= 	0;
					} else if (account.getPartnerId().equalsIgnoreCase(orderPayment.getPartnerId()) == false) {

						flgContinue 	= 	0;
					}
					
					System.out.println("orderId: "+ orderId);
					System.out.println("account balance: "+ account.getBalance());
					System.out.println("paymentAmount: "+ paymentAmount);
					System.out.println("status: "+ orderPayment.getStatus());
					System.out.println("orderStatus: "+ orderPayment.getOrderStatus());
					System.out.println("#####################################");
					
					//	Kiem tra so du					
					if(orderPayment.getOrderStatus().equalsIgnoreCase("REA") == true) {
						
						if(paymentAmount > account.getBalance()) {
							//	Gửi cảnh báo nạp tiền qua tele
							flgContinue 	= 	0;
							
							
						}
					}else if(orderPayment.getOrderStatus().equalsIgnoreCase("REA") == false) {
						flgContinue 	= 	0;
					}
					
					
					if(flgContinue == 1) {
						
						
						//	Gọi hàm duyệt đơn hàng
						ExecPaymentAuto trans = new ExecPaymentAuto();
						trans.setPartnerId(orderPayment.getPartnerId());
						trans.setAccountId(orderPayment.getAccountId());
						trans.setOrderId(orderPayment.getOrderId());
						trans.setStatus("WFP");
						trans.setType("APP");
						
						
						RequestThread newRequest = new RequestThread(trans);
						requests.add(newRequest);
						TEMP.put(trans.getAccountId(), "1");
						
						
						//	Nếu gạch thành công ngay -> Gọi hàm gửi mail đối soát
						// Cap nhat bang TBL_ORDER_PAYMENTS						
//						String update = ContractDAO.updateOrderPayment(orderPayment);
//						if(update.equalsIgnoreCase(Suggest.SUCCESS) == false) {
//							
//							System.out.println(">> RELOAD: [ Update: "+update+" | "+orderPayment.toJSON()+"]");
//							
//							NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+update+" | "+orderPayment.toJSON()+"]");
//							notify.start();
//							return;
//						}

						
						
						// Gui mail thong bao doi soat
						// ...
						
						
					}
					
				}	
				
				
				
				if(requests.size() <= 0) orderPayments.clear();
				else{
					for (RequestThread reqProcess : requests) {
						reqProcess.start();
					}
					for (RequestThread reqProcess : requests) {
						reqProcess.join();
					}
				}
				
			}
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		}
		
		FileLogger.debug(">> APPContractProcessor was stoped working ...");
		FileLogger.debug("-------------------------------------------------------");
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
