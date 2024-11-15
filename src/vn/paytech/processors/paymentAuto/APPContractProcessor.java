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

import vn.paytech.commons.LogType;
import vn.paytech.config.MainConfig;
import vn.paytech.dao.AccountDAO;
import vn.paytech.dao.ContractDAO;
import vn.paytech.entities.Account;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.OrderPayment;
import vn.paytech.entities.PaymentAuto;
import vn.paytech.notification.NotificationProcessor;
import vn.paytech.processors.MainProcessor;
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
	
	/*
	->  reload 5 phút/ lần
	->  lấy time start trong cấu hình DB để quét tạo đơn
	->  lấy time confirm trong cấu hình DB để quét duyệt đơn
	->  2 luồng quét kiểm tra truy vấn và quét kiểm tra thanh toán chạy liên tục 5 phút check 1 lần
	*/
	
	public void run() {
		
		/*
		-- 	Quét duyệt đơn hàng tự động
		- 	Đến 12h hệ thống tự động lấy danh sách đơn REA -> So sánh số dư của Đại lý với tiền đơn hàng
		- 	Nếu số dư < tiền đơn hàng 	-> Gửi cảnh báo nạp tiền lên tele
		- 	Nếu số dư >= tiền đơn hàng 	-> Hệ thống gọi hàm xác nhận đơn hàng tự động & update status = APP
		*/
		
		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> APPContractProcessor is starting up ...");
		System.out.println("APPContractProcessor is starting up ...");
		
		
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(5000);
				if((new Date()).getTime() - last_time_scanned > MainConfig.TIME_RELOAD_PAYMENT_AUTO * 1000){
					last_time_scanned	=	(new Date()).getTime();
					if(MainConfig.ALLOW_PAYMENT_AUTO_PROCESSOR != 1) continue;
					// Lists doi tac
					ArrayList<PaymentAuto>		partnerPayments	=	ContractDAO.getPartnerPayments();					
					
					System.out.println("++++++++++++++ APP START ++++++++++++++++");
					
					if(partnerPayments.size() > 0){
						
						//
						ArrayList<RequestThread> requests = new ArrayList<RequestThread>();	
						
						for (PaymentAuto partnerPayment : partnerPayments) {
							
							boolean runProcess = false;
							
							String partnerId 			= 	partnerPayment.getPartnerId();
							String accountId 			= 	partnerPayment.getAccountId();
							String cycleType 			= 	partnerPayment.getCycleType();
							DayOfWeek confirmWeekDay	= 	partnerPayment.getConfirmWeekDay();							
							int confirmMonthDay			= 	partnerPayment.getConfirmMonthDay();
							LocalTime confirmTime		= 	partnerPayment.getConfirmTime();	
							String scanStatus			= 	partnerPayment.getScanStatus();					        	
							// Lấy ngày hiện tại
					        LocalDate today 			= 	LocalDate.now();					        
					        DayOfWeek currentDayOfWeek 	= 	today.getDayOfWeek();
					        int currDayOfMonth 			= 	today.getDayOfMonth();
					        LocalTime now 				= 	LocalTime.now();
					        LocalTime timePlus			= 	confirmTime.plusMinutes(MainConfig.MINUTE_CONFIRM_TIME_PAYMENT);
					        
					        
					        String logAPP = "accountId: "+ accountId + " | scanStatus: "+ scanStatus + " | now:" + now +" | timePlus cong: "+ timePlus + " | confirmTime: "+ confirmTime + " | currentDayOfWeek: "+currentDayOfWeek+" | confirmWeekDay: "+ confirmWeekDay + " | currDayOfMonth: "+ currDayOfMonth + " | confirmMonthDay: "+ confirmMonthDay;
							
					        System.out.println(logAPP);
					        
					        FileLogger.log(">> APPROVE ORDER - logAPP: ["+logAPP+"]", LogType.AUTOPAYMENT);
					        
					        
					        boolean isInTimeRange;
					        if (confirmTime.isBefore(timePlus)) {
					            // Trường hợp confirmTime < timePlus (cùng ngày)
					            isInTimeRange = now.isAfter(confirmTime) && now.isBefore(timePlus);
					        } else {
					            // Trường hợp confirmTime > timePlus (qua đêm)
					            isInTimeRange = now.isAfter(confirmTime) || now.isBefore(timePlus);
					        }

					        if (isInTimeRange) {
					            System.out.println("Thời gian hiện tại nằm trong khoảng cho phép");
					        } else {
					            System.out.println("Thời gian hiện tại không nằm trong khoảng cho phép");
					        }
					        				        
					        
					        // 	Check DUYET DON theo ngay | Tuan | Thang
				        	//	timePlus = confirmTime + time config MINUTE_CONFIRM_TIME_PAYMENT
							if(		(
//									scanStatus.equalsIgnoreCase("PRC") && (now.isAfter(timePlus) && now.isBefore(confirmTime)) && cycleType.equals("DAILY") 	== true ) 
									 scanStatus.equalsIgnoreCase("PRC") && (isInTimeRange) && cycleType.equals("DAILY") 	== true ) 
//								|| 	(scanStatus.equalsIgnoreCase("PRC") && (now.isAfter(timePlus) && now.isBefore(confirmTime)) && cycleType.equals("WEEKLY") 	== true && currentDayOfWeek.equals(confirmWeekDay))
								|| 	(scanStatus.equalsIgnoreCase("PRC") && (isInTimeRange) && cycleType.equals("WEEKLY") 	== true && currentDayOfWeek.equals(confirmWeekDay))
//								|| 	(scanStatus.equalsIgnoreCase("PRC") && (now.isAfter(timePlus) && now.isBefore(confirmTime)) && cycleType.equals("MONTHLY") 	== true && currDayOfMonth == confirmMonthDay)
								|| 	(scanStatus.equalsIgnoreCase("PRC") && (isInTimeRange) && cycleType.equals("MONTHLY") 	== true && currDayOfMonth == confirmMonthDay)
							) {

				        		runProcess 	= 	true;
				        		
				        		FileLogger.log(">> Bat co duyet don", LogType.AUTOPAYMENT);
							}
					        
							
							if(runProcess) {
								
								// Lấy đơn đang REA (TBL_ORDER_PAYMENTS.STATUS = REA)
								ArrayList<OrderPayment>		orderPayments	=	ContractDAO.getOrderPayments("REA");
								Hashtable<String, String> 	TEMP = new Hashtable<String, String>();
								
//								FileLogger.log(">> APPROVE ORDER - tk: "+ accountId +" | Tong don cho duyet: ["+orderPayments.size()+"]", LogType.AUTOPAYMENT);
								
								if(orderPayments.size() > 0){
									
									//
									for (OrderPayment orderPayment : orderPayments) {
										
										String orderId 		= 	orderPayment.getOrderId();
										long paymentAmount 	= 	orderPayment.getPaymentAmount();
										
//										FileLogger.log(">> APPROVE ORDER - orderId: "+ orderId +"]", LogType.AUTOPAYMENT);
										
										
										int flgContinue 	= 	1;
										
										Account account 	= 	AccountDAO.getAccount(orderPayment.getAccountId());
										if (account == null) {

											flgContinue 	= 	0;
											
											FileLogger.log(">> CANH BAO: Khong tim thay tai khoan: ["+accountId+"]", LogType.AUTOPAYMENT);
										}
										if (account.getActive() != 1) {

											flgContinue 	= 	0;

											FileLogger.log(">> CANH BAO: Tai khoan dang bi khoa: ["+accountId+"]", LogType.AUTOPAYMENT);
											
										} else if (account.getPartnerId().equalsIgnoreCase(orderPayment.getPartnerId()) == false) {

											flgContinue 	= 	0;
											
											FileLogger.log(">> CANH BAO: Tai khoan khong chinh xac: ["+accountId+"]", LogType.AUTOPAYMENT);
										}
										
										//	Kiem tra trang thai trong TBL_ORDERS
										if(orderPayment.getOrderStatus().equalsIgnoreCase("REA") == false) {
											flgContinue 	= 	0;
											
											NotificationProcessor notify	=	new NotificationProcessor(">> TRICH NO TU DONG: Don hang lech trang thai voi order payment: ["+orderPayment.getOrderStatus()+"]");
											notify.start();
											
											FileLogger.log(">> CANH BAO: tk: "+accountId+" | Don hang lech trang thai - TBL_ORDERS: "+orderPayment.getOrderStatus()+" vs TBL_ORDER_PAYMENTS: "+orderPayment.getStatus(), LogType.AUTOPAYMENT);
											
										}else {
											if(paymentAmount > account.getBalance()) {
												//	Gửi cảnh báo nạp tiền qua tele
												flgContinue 	= 	0;
												
												
											}
										}
										
										//	Gọi hàm duyệt đơn hàng
										if(flgContinue == 1) {						
											
											ExecPaymentAuto trans = new ExecPaymentAuto();
											trans.setMappingId(orderPayment.getMappingId());
											trans.setConfigId(orderPayment.getConfigId());
											trans.setPartnerId(orderPayment.getPartnerId());
											trans.setAccountId(orderPayment.getAccountId());
											trans.setOrderId(orderPayment.getOrderId());
											trans.setStatus("WFP");
											trans.setType("APPROVE");											
											
											RequestThread newRequest = new RequestThread(trans);
											requests.add(newRequest);
											TEMP.put(trans.getAccountId(), "1");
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
							}							
						}
					}
					
					System.out.println("++++++++++++++  APP END  ++++++++++++++++");
				}
			} catch (Exception e) {
				e.printStackTrace();
				FileLogger.log(e, LogType.ERROR);
			}
		}
		
		FileLogger.debug(">> NEWContractProcessor was stoped working ...");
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
	
	public static void main(String[] args) {
		
		// Giả sử thời gian cấu hình là 11:45
        LocalTime confirmTime = LocalTime.of(13, 48);

        // Tính thời gian cấu hình + 1 giờ
        LocalTime timePlus = confirmTime.plusMinutes(MainConfig.MINUTE_CONFIRM_TIME_PAYMENT);

        // Giả sử thời gian duyệt đơn là 12:10
        LocalTime now = LocalTime.now();

        // Kiểm tra confirmTime có nằm trong khoảng từ configTime đến configTimePlusOneHour hay không
        if (now.isAfter(confirmTime) && now.isBefore(timePlus)) {
            System.out.println("Thời gian duyệt đơn nằm trong khoảng thời gian cấu hình cộng thêm 1 giờ.");
        } else {
            System.out.println("Thời gian duyệt đơn không nằm trong khoảng thời gian cấu hình cộng thêm 1 giờ.");
        }
		
	}

}
