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
import vn.paytech.dao.AccountDAO;
import vn.paytech.dao.ContractDAO;
import vn.paytech.entities.Account;
import vn.paytech.entities.ContractReg;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.OrderPayment;
import vn.paytech.entities.PaymentAuto;
import vn.paytech.entities.Product;
import vn.paytech.notification.NotificationProcessor;
import vn.paytech.processors.MainProcessor;
import vn.paytech.utilities.Classloader;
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
					//
					// Lists doi tac
					ArrayList<PaymentAuto>		partnerPayments	=	ContractDAO.getPartnerPayments();
					
//					System.out.println("==================================");
//					System.out.println("partnerPayments.size(): "+ partnerPayments.size());
//					System.out.println("==================================");
					
					
					
					
			        // DAILY | WEEKLY | MONTHLY | QUARTERLY
					
					
					
					
					if(partnerPayments.size() > 0){
						
						//
						ArrayList<RequestThread> requests = new ArrayList<RequestThread>();	
						
						for (PaymentAuto partnerPayment : partnerPayments) {
							
							boolean runProcess = false;
							
							String partnerId 		= 	partnerPayment.getPartnerId();
							String accountId 		= 	partnerPayment.getAccountId();
							String cycleType 		= 	partnerPayment.getCycleType();
							String dayOfWeek 		= 	partnerPayment.getDayOfWeek();
							String dayOfMonth 		= 	partnerPayment.getDayOfMonth();
							LocalTime startTime		= 	partnerPayment.getStartTime();
							LocalTime confirmTime	= 	partnerPayment.getConfirmTime();	
							String scanStatus		= 	partnerPayment.getScanStatus();
							
							System.out.println("+++++++++++ APP +++++++++++++");
//							System.out.println("partnerId: "+ partnerId);
//							System.out.println("accountId: "+ accountId);
//							System.out.println("cycleType: "+ cycleType);
//							System.out.println("StartTime: "+ startTime);
//							System.out.println("dayOfWeek: "+ dayOfWeek);
//							System.out.println("dayOfMonth: "+ dayOfMonth);
//							System.out.println("scanStatus: "+ scanStatus);
//							System.out.println("ConfirmTime: "+ confirmTime);
							
							
					        
					        // Chay lai ngay bat cu time nao
//					        if (scanStatus.equalsIgnoreCase("REC")) {
//					        	runProcess 	= 	true;
//					        	// partnerPayment.setOldScanStatus("REC");
//					        	System.out.println("Chạy lại ngay...");
//					        	
//					        }else {
					        	
					        	// partnerPayment.setOldScanStatus("NEW");
					        	
					        	// Lấy ngày hiện tại
						        LocalDate today 			= 	LocalDate.now();					        
						        // Lấy thứ trong tuần (DayOfWeek)
						        DayOfWeek currentDayOfWeek 	= 	today.getDayOfWeek();					        
						        // In ra kết quả
//						        System.out.println("today: " + today);
//						        System.out.println("currentDayOfWeek: " + currentDayOfWeek);
						        
						        
						        // Thời gian hiện tại
						        LocalTime 	now 	= 	LocalTime.now();
						        System.out.println("now: "+ now);
						        
					        	
					        	// Cộng thêm 60 phút vào 00:00:00
						        LocalTime 	timeConfirmPlus	= 	now.plusMinutes(MainConfig.MINUTE_START_TIME_PAYMENT);
						        System.out.println("timeConfirmPlus: "+ timeConfirmPlus);
					        	
					        	// Tinh theo ngay
								if(cycleType.equalsIgnoreCase("DAILY") == true && now.isBefore(timeConfirmPlus) && scanStatus.equalsIgnoreCase("PRC")) {
	
						        	runProcess 	= 	true;
						            System.out.println("Vao duyet don.");
									
						        // Check thu trong tuan
								}else if(cycleType.equalsIgnoreCase("WEEKLY") == true && currentDayOfWeek.equals(dayOfWeek) && scanStatus.equalsIgnoreCase("PRC")) {
									
									runProcess 	= 	true;
									
								// Check ngay trong thang
								}else if(cycleType.equalsIgnoreCase("MONTHLY") == true && today.equals(dayOfMonth) && scanStatus.equalsIgnoreCase("PRC")) {
									
									runProcess 	= 	true;
									
								}
//					        }
					        
								
							System.out.println("accountId: "+ accountId + " | scanStatus: "+ scanStatus + " | ConfirmTime: "+ confirmTime +" | runProcess DUYET don: "+ runProcess);
							
							if(runProcess) {
								
								// Lấy đơn đang REA (TBL_ORDER_PAYMENTS.STATUS = REA)
								ArrayList<OrderPayment>		orderPayments	=	ContractDAO.getOrderPayments("REA");
								Hashtable<String, String> 	TEMP = new Hashtable<String, String>();
								
								System.out.println("APP orderPayments.size(): "+ orderPayments.size());
								
								if(orderPayments.size() > 0){
									
									//
//									ArrayList<RequestThread> requests = new ArrayList<RequestThread>();
									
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
										
//										System.out.println("orderId: "+ orderId);
//										System.out.println("Tien dang co: "+ account.getBalance());
//										System.out.println("Can thanh toan: "+ paymentAmount);
//										System.out.println("status: "+ orderPayment.getStatus());
//										System.out.println("orderStatus: "+ orderPayment.getOrderStatus());
//										System.out.println("#####################################");
										
										//	Kiem tra so du
										if(orderPayment.getOrderStatus().equalsIgnoreCase("REA") == false) {
											flgContinue 	= 	0;
										}else {
											if(paymentAmount > account.getBalance()) {
												//	Gửi cảnh báo nạp tiền qua tele
												flgContinue 	= 	0;
												
												
											}
										}
										
										
										if(flgContinue == 1) {						
											
											//	Gọi hàm duyệt đơn hàng
											ExecPaymentAuto trans = new ExecPaymentAuto();
											trans.setMappingId(orderPayment.getMappingId());
											trans.setConfigId(orderPayment.getConfigId());
											trans.setPartnerId(orderPayment.getPartnerId());
											trans.setAccountId(orderPayment.getAccountId());
											trans.setOrderId(orderPayment.getOrderId());
											trans.setStatus("WFP");
											trans.setType("APP");
											
											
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
								
								System.out.println("------------- APP -------------");
							}
							
							
							
						}
						
//						System.out.println("requests.size: " + requests.size());
						
//						if(requests.size() <= 0) partnerPayments.clear();
//						else{
//							for (RequestThread reqProcess : requests) {
//								reqProcess.start();
//							}
//							for (RequestThread reqProcess : requests) {
//								reqProcess.join();
//							}
//						}
						
					}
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
		
//		LocalTime now2 = LocalTime.now(); // Lấy thời gian hiện tại
//        LocalTime specificTime = LocalTime.of(17, 11); // Tạo thời gian 17:11
//
//        if (now2.isBefore(specificTime)) {
//            System.out.println("Thời gian hiện tại trước 17:11");
//        } else {
//            System.out.println("Thời gian hiện tại sau hoặc bằng 17:11");
//        }
		
		LocalTime now2 = LocalTime.now(); // Lấy thời gian hiện tại
		LocalTime now3 = LocalTime.of(16, 11); // Lấy thời gian hiện tại
		LocalTime oneHourLater = now3.plusHours(1); // Tạo thời gian hiện tại cộng thêm 1 giờ
		
		System.out.println("now2: "+ now2);
		System.out.println("oneHourLater: "+ oneHourLater);
		
		// Kiểm tra nếu thời gian hiện tại nằm trong khoảng từ bây giờ đến 1 giờ sau
		if (now2.isBefore(oneHourLater)) {
		    System.out.println("Chạy ứng dụng, thời gian nằm trong khoảng từ bây giờ đến 1 giờ sau");
		} else {
		    System.out.println("Không nằm trong khoảng thời gian hợp lệ");
		}
        
        System.exit(1);
		
		
		// Lấy ngày hiện tại
        LocalDate today 			= 	LocalDate.now();					        
        // Lấy thứ trong tuần (DayOfWeek)
        DayOfWeek currentDayOfWeek 	= 	today.getDayOfWeek();					        
        // In ra kết quả
//        System.out.println("today: " + today);
//        System.out.println("currentDayOfWeek: " + currentDayOfWeek);
        
        LocalTime confirmTime = LocalTime.of(16, 11, 0);  // Giờ: 16, Phút: 15, Giây: 00
        System.out.println("Confirm time: " + confirmTime);
        
        
        // Thời gian hiện tại
        LocalTime 	now 	= 	LocalTime.now();
        System.out.println("now: "+ now);
        
    	
    	// Cộng thêm 60 phút vào 00:00:00
        LocalTime 	timePlus	= 	confirmTime.plusMinutes(MainConfig.MINUTE_START_TIME_PAYMENT);
        System.out.println("timePlus: "+ timePlus);
        
        String cycleType = "DAILY";
        String scanStatus = "PRC";
    	
    	// Tinh theo ngay
		if(cycleType.equalsIgnoreCase("DAILY") == true && now.isBefore(timePlus) && scanStatus.equalsIgnoreCase("PRC")) {

            System.out.println("Vao duyet don.");
			
        // Check thu trong tuan
		}else {
			System.out.println("Không .......");
		}
		
	}

}
