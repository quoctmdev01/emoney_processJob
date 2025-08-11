/**
 * 
 */
package vn.paytech.processors.paymentAuto;

import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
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
	
	// ================== Utils ==================
	private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

	private static int clampWindow(int minutes) {
	    // 1..1439 để tránh cửa sổ rỗng hoặc >= 24h
	    return Math.max(1, Math.min(minutes, 1439));
	}

	private static boolean isWithinWindow(LocalTime now, LocalTime start, int minutes) {
	    if (start == null) return false;
	    int window = clampWindow(minutes);

	    LocalTime end = start.plusMinutes(window);

	    if (end.isAfter(start)) {
	        // Không qua đêm: [start, end)
	        return !now.isBefore(start) && now.isBefore(end);
	    } else {
	        // Qua đêm: [start..24h) U [00:00..end)
	        return !now.isBefore(start) || now.isBefore(end);
	    }
	}

	private static boolean matchesCycle(String cycleType,
	                                    DayOfWeek todayDow, int todayDom,
	                                    DayOfWeek confirmDow, int confirmDom) {
	    if (cycleType == null) return false;
	    switch (cycleType.toUpperCase()) {
	        case "DAILY":
	            return true;
	        case "WEEKLY":
	            return confirmDow != null && todayDow == confirmDow;
	        case "MONTHLY":
	            return confirmDom > 0 && todayDom == confirmDom;
	        default:
	            return false;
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
		System.out.println("APPContractProcessor is starting up ...");
		
		
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(MainConfig.TIME_SLEEP_PAYMENT_AUTO * 1000);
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
							
//							boolean runProcess = false;
//							
//							String partnerId 			= 	partnerPayment.getPartnerId();
//							String accountId 			= 	partnerPayment.getAccountId();
//							String cycleType 			= 	partnerPayment.getCycleType();
//							DayOfWeek confirmWeekDay	= 	partnerPayment.getConfirmWeekDay();							
//							int confirmMonthDay			= 	partnerPayment.getConfirmMonthDay();
//							LocalTime confirmTime		= 	partnerPayment.getConfirmTime();	
//							String scanStatus			= 	partnerPayment.getScanStatus();					        	
//							// Lấy ngày hiện tại
//					        LocalDate today 			= 	LocalDate.now();					        
//					        DayOfWeek currentDayOfWeek 	= 	today.getDayOfWeek();
//					        int currDayOfMonth 			= 	today.getDayOfMonth();
//					        LocalTime now 				= 	LocalTime.now();
//					        LocalTime timePlus			= 	confirmTime.plusMinutes(MainConfig.MINUTE_CONFIRM_TIME_PAYMENT);					        
//					        
//					        boolean isInTimeRange;
//					        if (MainConfig.MINUTE_CONFIRM_TIME_PAYMENT <= 0) {
//					            isInTimeRange = false; // Time cau hinh khong hop le
//					        } else {
//					        	if (timePlus.isAfter(confirmTime)) {
//						            // Trường hợp confirmTime < timePlus (cùng ngày)
//						            isInTimeRange = !now.isBefore(confirmTime) && now.isBefore(timePlus);
//						        } else {
//						            // Trường hợp confirmTime > timePlus (qua đêm)
//						            isInTimeRange = !now.isBefore(confirmTime) || now.isBefore(timePlus);
//						        }
//
//						        if (isInTimeRange) {
//						            System.out.println("Thời gian hiện tại nằm trong khoảng cho phép");
//						        } else {
//						            System.out.println("Thời gian hiện tại không nằm trong khoảng cho phép");
//						        }
//					        }
//					        
//					        
//					        
//
//					        
//					        
//					        
//					        String logAPP = "accountId: "+ accountId + " | scanStatus: "+ scanStatus + " | now:" + now +" | timePlus cong: "+ timePlus + " | confirmTime: "+ confirmTime + " | currentDayOfWeek: "+currentDayOfWeek+" | confirmWeekDay: "+ confirmWeekDay + " | currDayOfMonth: "+ currDayOfMonth + " | confirmMonthDay: "+ confirmMonthDay + " | isInTimeRange: "+ isInTimeRange;
//					        FileLogger.log(">> APPROVE ORDER - ["+logAPP+"]", LogType.AUTOPAYMENT);
//					        
//					        // 	Check DUYET DON theo ngay | Tuan | Thang
//				        	//	timePlus = confirmTime + time config MINUTE_CONFIRM_TIME_PAYMENT
//							if(		(
//									(isInTimeRange) && cycleType.equals("DAILY") 	== true ) 
//								|| 	((isInTimeRange) && cycleType.equals("WEEKLY") 	== true && currentDayOfWeek.equals(confirmWeekDay))
//								|| 	((isInTimeRange) && cycleType.equals("MONTHLY") 	== true && currDayOfMonth == confirmMonthDay)
//							) {
//
//				        		runProcess 	= 	true;
//				        		
//				        		FileLogger.log(">> Bat co duyet don", LogType.AUTOPAYMENT);
//							}
							
							
							// ================== Main logic ==================
							boolean runProcess = false;

							String partnerId         = partnerPayment.getPartnerId();
							String accountId         = partnerPayment.getAccountId();
							String cycleType         = partnerPayment.getCycleType();
							DayOfWeek confirmWeekDay = partnerPayment.getConfirmWeekDay();
							int confirmMonthDay      = partnerPayment.getConfirmMonthDay();
							LocalTime confirmTime    = partnerPayment.getConfirmTime();
							String scanStatus        = partnerPayment.getScanStatus();

							// Thời gian hiện tại theo TZ VN
							LocalDate today          = LocalDate.now(ZONE);
							DayOfWeek dowToday       = today.getDayOfWeek();
							int domToday             = today.getDayOfMonth();
							LocalTime now            = LocalTime.now(ZONE);

							// Tính cửa sổ
							int windowMinutes        = MainConfig.MINUTE_CONFIRM_TIME_PAYMENT;

							// 1) Kiểm tra nằm trong cửa sổ thời gian
							boolean isInTimeRange    = (confirmTime != null) && isWithinWindow(now, confirmTime, windowMinutes);

							// 2) Kiểm tra khớp chu kỳ
							boolean matchCycle       = matchesCycle(cycleType, dowToday, domToday, confirmWeekDay, confirmMonthDay);

							// 3) Quyết định chạy
							runProcess = isInTimeRange && matchCycle;

							// 4) Logging gọn, đầy đủ
							LocalTime timePlus = (confirmTime == null) ? null : confirmTime.plusMinutes(clampWindow(windowMinutes));
							String logAPP = String.format(
							    "accountId=%s | scanStatus=%s | now=%s | confirmTime=%s | timePlus=%s | cycleType=%s | dowToday=%s | confirmWeekDay=%s | domToday=%d | confirmMonthDay=%d | window=%d | inRange=%s | matchCycle=%s | run=%s",
							    accountId, scanStatus, now, confirmTime, timePlus, cycleType, dowToday, confirmWeekDay,
							    domToday, confirmMonthDay, clampWindow(windowMinutes), isInTimeRange, matchCycle, runProcess
							);
							FileLogger.log(">> CONFIRM ORDER - [" + logAPP + "]", LogType.AUTOPAYMENT);
					        
							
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
