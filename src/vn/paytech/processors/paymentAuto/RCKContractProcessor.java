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
import vn.paytech.dao.ContractDAO;
import vn.paytech.entities.OrderPayment;
import vn.paytech.notification.NotificationProcessor;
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
		-> 	List đối tác 
		-> 	Đối tác cụ thể	
		->	List hợp đồng 
		->	Tạo đơn hàng 	
		->	Đánh dấu đối tác đã quét
		*/

//		5h 	Quét kiểm tra trạng thái truy vấn
//		->	List gd trích nợ đang truy vấn
//		->	Gửi cảnh báo tele cho admin kiểm tra những gd đang truy vấn
//		-> 	Xử lý các gd chưa kết thúc truy vấn	
//		->	Gửi thông báo cước & time cần nạp thêm tiền nếu có ( time nạp thêm = now + 4h )
//	
//		->	( Nếu còn hồ sơ chưa REA -> Hủy truy vấn thủ công | tự động )
//		->	Cảnh báo tele Nếu % gd REA thấp hơn nhiều tổng số gd	( % cảnh báo lấy trong cấu hình )
//		->	Gọi hàm gửi mail thông báo cước cho đối tác
		
		
		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> RCKContractProcessor is starting up ...");
		
		try {
			
//			--	Kiểm tra trạng thái truy vấn & gửi mail thông báo cước
//			- 	Lấy đơn đang REQ (TBL_ORDER_PAYMENTS.STATUS = REQ)
//			-	Nếu TBL_ORDER_PAYMENTS.STATUS = REQ, TBL_ORDERS.STATUS = REA -> Cập nhật TBL_ORDER_PAYMENTS.STATUS = REA
//			- 	Cập nhật tăng số lượt reload_count
//			- 	Nếu đơn hàng nào có số lượt reload_count > X -> Gửi cảnh báo truy vấn đơn hàng lên tele
//			- 	Nếu trạng thái đơn hàng = REA và TBL_ORDER_PAYMENTS.SEND_MAIL = 0 -> Gửi mail thông báo cước ( kèm time nạp tiền để duyệt tự động ) và đánh dấu TBL_ORDER_PAYMENTS.SEND_MAIL = 1 & update reload_count = 0
		
			
			// 	Lấy đơn đang REQ (TBL_ORDER_PAYMENTS.STATUS = REQ)
			ArrayList<OrderPayment>		orderPayments	=	ContractDAO.getOrderPayments("REQ");
			Hashtable<String, String> 	TEMP = new Hashtable<String, String>();
			
			System.out.println("orderPayments.size(): "+ orderPayments.size());
			System.out.println("orderPayments.toString(): "+ orderPayments.toString());
			
			if(orderPayments.size() > 0){
				
				//
				ArrayList<RequestThread> requests = new ArrayList<RequestThread>();
				
				for (OrderPayment orderPayment : orderPayments) {
					
					String orderId = orderPayment.getOrderId();
					
					System.out.println("orderId: "+ orderId);
					
					
					// update reload_count
//					trans.setReferenceId(UUID.randomUUID().toString().replace("-", ""));
					
					//	UPDATE
					String updateOrderPayment = ContractDAO.updateOrderPayment(orderPayment);
					if(updateOrderPayment.equalsIgnoreCase(Suggest.SUCCESS) == false) {
						
						System.out.println(">> RELOAD: [ Update: "+updateOrderPayment+" | "+orderPayment.toJSON()+"]");
						
						NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+updateOrderPayment+" | "+orderPayment.toJSON()+"]");
						notify.start();
						return;
					}
					
					
					//	Nếu TBL_ORDER_PAYMENTS.STATUS = REQ, TBL_ORDERS.STATUS = REA 
					//	-> Cập nhật TBL_ORDER_PAYMENTS.STATUS = REA -> Gọi hàm gửi mail thông báo cước
					if(orderPayment.getOrderStatus().equalsIgnoreCase("REA") == true && orderPayment.getStatus().equalsIgnoreCase("REQ") == true) {
						
						
						
						
						// Cap nhat bang TBL_ORDER_PAYMENTS						
						String reload = ContractDAO.updateOrderPayment(orderPayment);
						if(reload.equalsIgnoreCase(Suggest.SUCCESS) == false) {
							
							System.out.println(">> RELOAD: [ Update: "+reload+" | "+orderPayment.toJSON()+"]");
							
							NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+reload+" | "+orderPayment.toJSON()+"]");
							notify.start();
							return;
						}

						
						// Gui mail thong bao cuoc
						// ...
						
						
						
					}
					
					
					
					if(orderPayment.getOrderStatus().equalsIgnoreCase("REQ") == true && orderPayment.getReloadCount() >= MainConfig.LIMIT_NOTI_TELE) {
						// Gui canh bao tele
						
						
						
					}
					
					
					
				}	
				
				
				
			}
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		}
		
		FileLogger.debug(">> RCKContractProcessor was stoped working ...");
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
