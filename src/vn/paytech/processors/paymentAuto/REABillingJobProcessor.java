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
import vn.paytech.dao.ContractBillingJobDAO;
import vn.paytech.dao.ContractDAO;
import vn.paytech.dao.OrderBatchDAO;
import vn.paytech.dao.PartnerDAO;
import vn.paytech.entities.ContractBillingJob;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.OrderBatch;
import vn.paytech.entities.Partner;
import vn.paytech.entities.PaymentAuto;
import vn.paytech.entities.Product;
import vn.paytech.notification.NotificationProcessor;
import vn.paytech.processors.MainProcessor;
import vn.paytech.utilities.Commons;
import vn.paytech.utilities.FileLogger;

/**
 * 
 */
public class REABillingJobProcessor extends Thread {
	
	private static REABillingJobProcessor _shareInstance = null;
	public static REABillingJobProcessor shareInstance() {
		if (_shareInstance == null)
			new REABillingJobProcessor();
		return _shareInstance;
	}
	public REABillingJobProcessor() {
		_shareInstance = this;
	}

	public static long last_time_scanned 	=	0;
	
	public void run() {

		/*
		-- 	Quét đại lý đăng ký trích nợ tự động có trạng thái chưa quét & tạo đơn tự động
		
		-	Lấy danh sách đại lý đăng ký trích nợ tự động chưa quét
		-	Lấy mã hợp đồng đăng ký trích nợ theo đại lý
		-	Tạo đơn hàng theo đại lý
		-	Đánh dấu trạng thái đã quét của đại lý
		*/
		
		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> REABillingJobProcessor is starting up ...");
		
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(MainConfig.TIME_SLEEP_PAYMENT_AUTO * 1000);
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
							boolean forceGroup 			= 	false;
							int 	mappingId 			= 	partnerPayment.getMappingId();
							int 	configId 			= 	partnerPayment.getConfigId();
							String 	partnerId 			= 	partnerPayment.getPartnerId();
							String 	accountId 			= 	partnerPayment.getAccountId();
							String 	leader 				= 	partnerPayment.getLeader();
							String 	manager 			= 	partnerPayment.getManager();
							String 	cycleType 			= 	partnerPayment.getCycleType();
							DayOfWeek dayOfWeek			= 	partnerPayment.getDayOfWeek();
							int 	dayOfMonth 			= 	partnerPayment.getDayOfMonth();
							String 	emailTo 			= 	partnerPayment.getEmailTo();
							LocalTime startTime			= 	partnerPayment.getStartTime();	
							String scanStatus			= 	partnerPayment.getScanStatus();							
					        LocalDate today 			= 	LocalDate.now();					        
					        DayOfWeek currDayOfWeek 	= 	today.getDayOfWeek();					        
					        int currDayOfMonth 			= 	today.getDayOfMonth();
					        LocalTime now 				= 	LocalTime.now();
					        LocalTime timePlus			= 	startTime.plusMinutes(MainConfig.MINUTE_START_TIME_PAYMENT);
					        LocalTime timeMinus 		= 	startTime.minusMinutes(MainConfig.MINUTE_START_TIME_RESET);
					        
					        LocalTime endTime 			= 	partnerPayment.getEndTime();
					        
					        /*	thuongnv: 
								+	endTime.plusSeconds(60); nghĩa là gì ?
							 */
					        
					        
					        Partner partner 			= 	new Partner();
					        String 	prefix 				=	"";
					        String 	batchType 			=	"AUTO";
					        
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
								
								// Chay lai thu cong
						        if (scanStatus.equalsIgnoreCase("REC")) {
						        	
						        	batchType					=	"MANUAL";
						        	
						        	OrderBatch infoOrderBatch	=	OrderBatchDAO.getOneOrderBatch(accountId, batchType, "PRC");
									if(infoOrderBatch.getResult().equalsIgnoreCase(Suggest.SUCCESS) == false) {
										
										NotificationProcessor notify	=	new NotificationProcessor(">> INFO orderBatch: [ infoOrderBatch: ORDER_ID_WRONG]");
										notify.start();
									}else {
										
										//	Set lai thoi gian thiet lap thu cong
										startTime	=	infoOrderBatch.getStartTime();
										timePlus	=	startTime.plusMinutes(MainConfig.MINUTE_START_TIME_PAYMENT);
										timeMinus	=	startTime.minusMinutes(MainConfig.MINUTE_START_TIME_RESET);
										endTime		=	infoOrderBatch.getEndTime();
									}
						        	
						        }
						        
						        LocalTime endTimePlus = null;
						        if(endTime != null)  
						        endTimePlus 		= 	endTime.plusMinutes(MainConfig.MINUTE_END_TIME_REA);
						        
						        //	Check thoi gian bat dau gom don theo ngay | Tuan | Thang ( Chay thu cong case tuan | thang can check lai logic code )
								if(		((now.isAfter(startTime) && now.isBefore(timePlus)) && cycleType.equals("DAILY") 		== true ) 
									|| 	((now.isAfter(startTime) && now.isBefore(timePlus)) && cycleType.equals("WEEKLY") 		== true && currDayOfWeek.equals(dayOfWeek))
									|| 	((now.isAfter(startTime) && now.isBefore(timePlus)) && cycleType.equals("MONTHLY") 		== true && currDayOfMonth == dayOfMonth)
									) {

									//	Gom don ngay
									runProcess 	= 	true;

								}

								//	Check thoi gian ket thuc gom don
								if(		((now.isAfter(endTime) && now.isBefore(endTimePlus)) && cycleType.equals("DAILY") 		== true ) 
									|| 	((now.isAfter(startTime) && now.isBefore(endTimePlus)) && cycleType.equals("WEEKLY") 	== true && currDayOfWeek.equals(dayOfWeek))
									|| 	((now.isAfter(startTime) && now.isBefore(endTimePlus)) && cycleType.equals("MONTHLY") 	== true && currDayOfMonth == dayOfMonth)
										) {

									runProcess 	= 	true;
									forceGroup  = 	true;

								}
						        
						        
						        String logNEW = "[accountId: "+ accountId + "][batchType: "+ batchType + "][scanStatus: "+ partnerPayment.getScanStatus() + "][startTime: "+ startTime + "][startTime cong: "+ timePlus + "][startTime time tru: "+ timeMinus +"][time Hien tai: " +now+"][gom don ngay: "+ runProcess + "]";
						        FileLogger.log(">> REGISTER ORDER - "+ logNEW, LogType.AUTOPAYMENT);
						        
								if(runProcess) {
									
									/*	thuongnv: 
										+	Đưa số tiền, số lượng 700000, 10 ra constants
									 */
									
									// Lists hop dong
									List<ContractBillingJob>	 contractBillingJobs = ContractBillingJobDAO.createOrderGroup(accountId, MainConfig.PAYAUTO_MAX_BATCH_AMOUNT, MainConfig.PAYAUTO_MAX_BATCH_COUNT, forceGroup);
									
 									if(contractBillingJobs.size() > 0){
										
										ExecPaymentAuto trans = new ExecPaymentAuto();
										trans.setPartnerId(partnerId);
										trans.setPrefix(prefix);
										trans.setAccountId(accountId);
										trans.setLeader(leader);
										trans.setManager(manager);
										//String refer = getDayNow();
										trans.setRefer(getDayNow());
										trans.setAutoCharge(0);
										trans.setEmail(emailTo);
										trans.setType("CREATE_ORDER");
										trans.setMappingId(mappingId);
										trans.setConfigId(configId);
										
										trans.setBillTime(partnerPayment.getBillTime());
										trans.setReconTime(partnerPayment.getReconTime());
										trans.setStartTime(startTime);
										trans.setCycleType(cycleType);
										trans.setConfirmTime(partnerPayment.getConfirmTime());
										trans.setEndTime(endTime);
										
										// Luu don hang trich no
										String orderId = prefix + Commons.getUUID();
										trans.setOrderId(orderId);
										trans.setBatchType(batchType);
										
										// Tạo danh sách các đối tượng Product
								        List<Product> products = new ArrayList<>();
										
										for (ContractBillingJob contractBillingJob : contractBillingJobs) {
											
											Product product = new Product();
											product.setType("ELECTRIC");
											product.setIssuerId("EVN");
											product.setTarget(contractBillingJob.getContractId());
											products.add(product);
										}
										
//										// update orderId
//										String updateContractBilling = ContractBillingJobDAO.updateOrderId(contractBillingJobs, orderId);
//										if(updateContractBilling.equalsIgnoreCase(Suggest.SUCCESS) == false) {
//											
//											System.out.println(">> RELOAD: [ Update: "+updateContractBilling+" | "+trans.toJSON()+"]");
//											
//											NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+updateContractBilling+" | "+trans.toJSON()+"]");
//											notify.start();
//											return;
//										}
										
										// In ra chuỗi JSON của danh sách
										if(products.size() > 0){
											
											partnerPayment.setScanStatus("PRC");
											partnerPayment.setScanReason("Đang xử lý");
											
											// Sử dụng Gson để chuyển đổi danh sách sang JSON
									        Gson gson = new Gson();
									        String json = gson.toJson(products);
									        trans.setProducts(json);
									        trans.setContractBillingJobs(contractBillingJobs);
									        
									        RequestThread newRequest = new RequestThread(trans);
											requests.add(newRequest);
											TEMP.put(trans.getAccountId(), "1");
										}
										
										if(requests.size() <= 0) partnerPayments.clear();
										else {
											for (RequestThread reqProcess : requests) {
												 // Chỉ start nếu thread còn ở trạng thái NEW
											    if (reqProcess.getState() == Thread.State.NEW) {
											        reqProcess.start();
											    } else {
											        System.err.println("Skip start: duplicated or already started " + reqProcess);
											    }
											}
											for (RequestThread reqProcess : requests) {
												reqProcess.join();
											}
										}

									}
								}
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
		
		FileLogger.debug(">> REABillingJobProcessor was stoped working ...");
		FileLogger.debug("-------------------------------------------------------");

	}
	
	public static String getDayNow() {
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		return format.format(new Date());
	}


}
