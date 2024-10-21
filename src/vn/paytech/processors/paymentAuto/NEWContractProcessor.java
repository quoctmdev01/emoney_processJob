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

import vn.paytech.commons.Function;
import vn.paytech.commons.LogType;
import vn.paytech.config.MainConfig;
import vn.paytech.dao.ContractDAO;
import vn.paytech.dao.TransactionDAO;
import vn.paytech.entities.ContractReg;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.PaymentAuto;
import vn.paytech.entities.Product;
import vn.paytech.entities.Transaction;
import vn.paytech.processors.MainProcessor;
import vn.paytech.processors.RequestThread;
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
		System.out.println("NEWContractProcessor is starting up ...");
		
		
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(5000);
				if((new Date()).getTime() - last_time_scanned > MainConfig.TIME_RELOAD_PAYMENT_AUTO * 1000){
					last_time_scanned	=	(new Date()).getTime();
					if(MainConfig.ALLOW_PAYMENT_AUTO_PROCESSOR != 1) continue;
					//
					// Lists doi tac
					ArrayList<PaymentAuto>		partnerPayments	=	ContractDAO.getPartnerPayments();
					Hashtable<String, String> 	TEMP = new Hashtable<String, String>();
					
					System.out.println("==================================");
					System.out.println("partnerPayments.size(): "+ partnerPayments.size());
					System.out.println("==================================");
					
					
					
					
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
							System.out.println("partnerId: "+ partnerId);
							System.out.println("accountId: "+ accountId);
							System.out.println("cycleType: "+ cycleType);
							System.out.println("StartTime: "+ startTime);
							System.out.println("ConfirmTime: "+ confirmTime);
							
							
							// Lấy ngày hiện tại
					        LocalDate today 			= 	LocalDate.now();					        
					        // Lấy thứ trong tuần (DayOfWeek)
					        DayOfWeek currentDayOfWeek 	= 	today.getDayOfWeek();					        
					        // In ra kết quả
					        System.out.println("today: " + today);
					        System.out.println("currentDayOfWeek: " + currentDayOfWeek);
							
							
							if(cycleType.equalsIgnoreCase("DAILY") == true) {
								// Tinh theo thoi gian
								
								// Thời gian hiện tại
						        LocalTime 	now 	= 	LocalTime.now();
						        System.out.println("now: "+ now);
						        
						        // Thời gian 00:00:00
						        LocalTime midnight 	= 	startTime;
						        System.out.println("midnight: "+ midnight);
						        
						        // Cộng thêm 5 phút vào 00:00:00
						        LocalTime 	timePlus	= 	midnight.plusMinutes(MainConfig.MIN_START_TIME_PAYMENT);
						        System.out.println("timePlus: "+ timePlus);
						        
						        // So sánh
						        if (now.isBefore(timePlus)) {
						        	runProcess 	= 	true;
						            System.out.println("Thời gian hiện tại nhỏ hơn "+midnight+" cộng "+timePlus+" phút.");
						        } else {
						            System.out.println("Thời gian hiện tại lớn hơn hoặc bằng "+midnight+" cộng "+timePlus+" phút.");
						        }						        
								
								
							}else if(cycleType.equalsIgnoreCase("WEEKLY") == true) {
								// Lay ngay trong tuan
								
								runProcess 	= 	true;
								
								
							}else if(cycleType.equalsIgnoreCase("MONTHLY") == true) {
								// Lay ngay trong thang
								
								runProcess 	= 	true;
								
								
							}
							
							
							
							if(runProcess) {
								
								// Lists hop dong
								ArrayList<ContractReg>	 contractRegs = ContractDAO.getContractRegs(accountId);
								
								System.out.println("contractRegs.size(): "+ contractRegs.size());
								
								
								if(contractRegs.size() > 0){
									
									ExecPaymentAuto trans = new ExecPaymentAuto();
									trans.setPartnerId(partnerId);
									trans.setAccountId(accountId);
									String refer = getDayNow();
									trans.setRefer(refer);
									trans.setAutoCharge(0);
									trans.setEmail(partnerPayment.getEmailTo());
									trans.setType("REQ");
									trans.setConfigId(partnerPayment.getConfigId());
									
									// Tạo danh sách các đối tượng Product
							        List<Product> products = new ArrayList<>();
							        
									
									for (ContractReg contractReg : contractRegs) {
										
										System.out.println("contractId: "+ contractReg.getContractId());
										
										String productId 	= 	"EVN";
										if (contractReg.getProductId() != null && !contractReg.getProductId().isEmpty()) {								
											productId 	= 	contractReg.getProductId();
										}
										
										products.add(new Product(productId, contractReg.getContractId(), 1, 1));
									}
									
									// In ra chuỗi JSON của danh sách
							        System.out.println("products size=" + products.size());
									
									if(products.size() > 0){
										// Sử dụng Gson để chuyển đổi danh sách sang JSON
								        Gson gson = new Gson();
								        String json = gson.toJson(products);
								        trans.setProducts(json);
								        
								        System.out.println("products json=" + json);
								        
//								        RequestThread newRequest = new RequestThread(trans);
//										requests.add(newRequest);
//										TEMP.put(trans.getAccountId(), "1");
										
										
									}
									
								}
								
								System.out.println("--------------------------");
							}
							
							
							
						}	
						
						System.out.println("requests.size: " + requests.size());
						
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

}
