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
import vn.paytech.dao.ContractDAO;
import vn.paytech.dao.PartnerDAO;
import vn.paytech.entities.ContractReg;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.Partner;
import vn.paytech.entities.PaymentAuto;
import vn.paytech.entities.Product;
import vn.paytech.notification.NotificationProcessor;
import vn.paytech.processors.MainProcessor;
import vn.paytech.utilities.FileLogger;

/**
 * @author Admin
 *
 */
public class NEWContractProcessor extends Thread {
	
	private static NEWContractProcessor _shareInstance = null;
	public static NEWContractProcessor shareInstance() {
		if (_shareInstance == null)
			new NEWContractProcessor();
		return _shareInstance;
	}
	public NEWContractProcessor() {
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
		-- 	Quét đại lý đăng ký trích nợ tự động có trạng thái chưa quét & tạo đơn tự động
		
		-	Lấy danh sách đại lý đăng ký trích nợ tự động chưa quét
		-	Lấy mã hợp đồng đăng ký trích nợ theo đại lý
		-	Tạo đơn hàng theo đại lý
		-	Đánh dấu trạng thái đã quét của đại lý
		*/
		
		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> NEWContractProcessor is starting up ...");
		
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(1000);
				if((new Date()).getTime() - last_time_scanned > MainConfig.TIME_RELOAD_PAYMENT_AUTO * 1000){
					last_time_scanned	=	(new Date()).getTime();
					if(MainConfig.ALLOW_PAYMENT_AUTO_PROCESSOR != 1) continue;
					// Lists doi tac
					ArrayList<PaymentAuto>		partnerPayments	=	ContractDAO.getPartnerPayments();
					Hashtable<String, String> 	TEMP = new Hashtable<String, String>();
					
					System.out.println("++++++++++++++ NEW START ++++++++++++++++");
					
					if(partnerPayments.size() > 0){						
						//
						ArrayList<RequestThread> requests = new ArrayList<RequestThread>();	
						
						for (PaymentAuto partnerPayment : partnerPayments) {
							
							boolean runProcess 			= 	false;
							boolean resetProcess 		= 	false;							
							int 	mappingId 			= 	partnerPayment.getMappingId();
							int 	configId 			= 	partnerPayment.getConfigId();
							String 	partnerId 			= 	partnerPayment.getPartnerId();
							String 	accountId 			= 	partnerPayment.getAccountId();
							String 	cycleType 			= 	partnerPayment.getCycleType();
							DayOfWeek dayOfWeek			= 	partnerPayment.getDayOfWeek();
							int 	dayOfMonth 			= 	partnerPayment.getDayOfMonth();
							String 	emailTo 			= 	partnerPayment.getEmailTo();
							LocalTime startTime			= 	partnerPayment.getStartTime();	
							String scanStatus			= 	partnerPayment.getScanStatus();							
							// Lấy ngày hiện tại
					        LocalDate today 			= 	LocalDate.now();					        
					        DayOfWeek currDayOfWeek 	= 	today.getDayOfWeek();					        
					        int currDayOfMonth 			= 	today.getDayOfMonth();
					        LocalTime now 				= 	LocalTime.now();
					        LocalTime timePlus			= 	startTime.plusMinutes(MainConfig.MINUTE_START_TIME_PAYMENT);
					        LocalTime timeMinus 		= 	startTime.minusMinutes(MainConfig.MINUTE_START_TIME_RESET);
					        
					        Partner partner 			= 	new Partner();
					        String 	prefix 				=	"";
							
					        // Chay lai ngay bat cu time nao
					        if (scanStatus.equalsIgnoreCase("REC")) {
					        	runProcess 	= 	true;
					        	// partnerPayment.setOldScanStatus("REC");
					        	System.out.println("Tao don moi ngay...");
					        	
					        }else {
					        	
					        	System.out.println("accountId: "+ accountId + " -> scanStatus: "+ scanStatus + " | now: "+ now +" | timeMinus: "+ timeMinus + " | startTime: "+ startTime + " | cycleType: "+ cycleType + " | currDayOfWeek: "+ currDayOfWeek + " | dayOfWeek: "+ dayOfWeek + " | dayOfMonth: "+ dayOfMonth + " | currDayOfMonth: "+ currDayOfMonth);
						        
						        // 	Check reset chu ky theo ngay | Tuan | Thang		
					        	//	timeMinus = startTime - time config MINUTE_START_TIME_RESET
								if(		(scanStatus.equalsIgnoreCase("SUC")	&& 	now.isAfter(timeMinus) && now.isBefore(startTime) && cycleType.equals("DAILY") 		== true) 
									|| 	(scanStatus.equalsIgnoreCase("SUC") && 	now.isAfter(timeMinus) && now.isBefore(startTime) && cycleType.equals("WEEKLY")		== true && currDayOfWeek.equals(dayOfWeek))
									|| 	(scanStatus.equalsIgnoreCase("SUC") && 	now.isAfter(timeMinus) && now.isBefore(startTime) && cycleType.equals("MONTHLY")	== true && currDayOfMonth == dayOfMonth)
								) {
	
									resetProcess 	= 	true;
									
									// UPDATE TBL_TEMPLATE_MAPPINGS trang thai quet	
									partnerPayment.setOldScanStatus("SUC");
									partnerPayment.setScanStatus("NEW");
									partnerPayment.setScanReason("Chờ quét");
									String updateSUC = ContractDAO.updateStatusJob(partnerPayment);
									if(updateSUC.equalsIgnoreCase(Suggest.SUCCESS) == false) {
										
										NotificationProcessor notify	=	new NotificationProcessor(">> updateStatusJob: [ updateSUC: "+updateSUC+" | "+partnerPayment.toJSON()+"]");
										notify.start();
									}
								}
					        	
						        // 	Check TAO DON theo ngay | Tuan | Thang - 
								//	timePlus = startTime + time config MINUTE_START_TIME_PAYMENT
								if(		(partnerPayment.getScanStatus().equalsIgnoreCase("NEW") == true && (now.isAfter(startTime) && now.isBefore(timePlus)) && cycleType.equals("DAILY") 		== true ) 
									|| 	(partnerPayment.getScanStatus().equalsIgnoreCase("NEW") == true && (now.isAfter(startTime) && now.isBefore(timePlus)) && cycleType.equals("WEEKLY") 	== true && currDayOfWeek.equals(dayOfWeek))
									|| 	(partnerPayment.getScanStatus().equalsIgnoreCase("NEW") == true && (now.isAfter(startTime) && now.isBefore(timePlus)) && cycleType.equals("MONTHLY") 	== true && currDayOfMonth == dayOfMonth)
								) {
	
					        		runProcess 	= 	true;
					        		
					        		partner 	= 	PartnerDAO.getPartner(partnerId);
					    			if (partner == null) {

					    				NotificationProcessor notify	=	new NotificationProcessor(">> getPartner: [ partner: "+partnerId+" | null]");
										notify.start();
					    			}
					    			if (partner.getActive() != 1) {

					    				NotificationProcessor notify	=	new NotificationProcessor(">> getPartner: [ partner: "+partnerId+" | active: "+partner.getActive()+"]");
										notify.start();
					    			}else {
					    				prefix 	= 	partner.getPrefix();
					    			}
								}								
					        }
					        
					        
					        String logNEW = "accountId: "+ accountId + " | scanStatus: "+ partnerPayment.getScanStatus() + " | startTime: "+ startTime + " | startTime cong: "+ timePlus + " | startTime time tru: "+ timeMinus +" | time Hien tai:" +now+" | TAO don: "+ runProcess + " | RESET: "+ resetProcess;
					        FileLogger.log(">> APPROVE ORDER - logNEW: ["+logNEW+"]", LogType.AUTOPAYMENT);
					        
					        System.out.println("accountId: "+ accountId +" -> logNEW: "+ logNEW);
					        
							if(runProcess) {
								
								// Lists hop dong
								ArrayList<ContractReg>	 contractRegs = ContractDAO.getContractRegs(accountId);
								
								if(contractRegs.size() > 0){
									
									ExecPaymentAuto trans = new ExecPaymentAuto();
									trans.setPartnerId(partnerId);
									trans.setPrefix(prefix);
									trans.setAccountId(accountId);
									String refer = getDayNow();
									trans.setRefer(refer);
									trans.setAutoCharge(0);
									trans.setEmail(emailTo);
									trans.setType("CREATE");
									trans.setMappingId(mappingId);
									trans.setConfigId(configId);
									
									// Tạo danh sách các đối tượng Product
							        List<Product> products = new ArrayList<>();
							        
									
									for (ContractReg contractReg : contractRegs) {
										
										String productId 	= 	"EVN";
										if (contractReg.getProductId() != null && !contractReg.getProductId().isEmpty()) {								
											productId 		= 	contractReg.getProductId();
										}
										
										products.add(new Product(productId, contractReg.getContractId(), 1, 1));
									}
									
									// In ra chuỗi JSON của danh sách
									if(products.size() > 0){
										
										partnerPayment.setScanStatus("PRC");
										partnerPayment.setScanReason("Đang xử lý");
										
										// Sử dụng Gson để chuyển đổi danh sách sang JSON
								        Gson gson = new Gson();
								        String json = gson.toJson(products);
								        trans.setProducts(json);
								        
								        RequestThread newRequest = new RequestThread(trans);
										requests.add(newRequest);
										TEMP.put(trans.getAccountId(), "1");
									}
								}
							}
						}
						
						if(requests.size() <= 0) partnerPayments.clear();
						else{
							for (RequestThread reqProcess : requests) {
								reqProcess.start();
							}
							for (RequestThread reqProcess : requests) {
								reqProcess.join();
							}
						}
					}
					
					System.out.println("++++++++++++++  NEW END  ++++++++++++++++");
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
        // Thời gian hiện tại
        LocalTime currentTime = LocalTime.now();

        // Giả sử đây là thời gian cấu hình từ MainConfig
        LocalTime configTime = LocalTime.of(18, 55); // Ví dụ là 10:00 AM

        // Trừ đi 1 giờ từ thời gian cấu hình
        LocalTime configMinusOneHour = configTime.minusHours(1);
        System.out.println("configMinusOneHour: "+ configMinusOneHour);
        
        if (currentTime.isAfter(configMinusOneHour) && currentTime.isBefore(configTime)) {
            System.out.println("Thời gian hiện tại nằm trong phạm vi 1 giờ trước giờ cấu hình, ứng dụng sẽ chạy.");
            // Chạy ứng dụng
        } else {
            System.out.println("Thời gian hiện tại không nằm trong phạm vi yêu cầu.");
        }

    }

}
