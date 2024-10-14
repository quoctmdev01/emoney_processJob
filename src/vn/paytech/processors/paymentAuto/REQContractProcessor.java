/**
 * 
 */
package vn.paytech.processors.paymentAuto;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;
import java.util.List;

import com.google.gson.Gson;

import vn.paytech.commons.LogType;
import vn.paytech.config.MainConfig;
import vn.paytech.dao.ContractDAO;
import vn.paytech.entities.ContractReg;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.PaymentAuto;
import vn.paytech.entities.Product;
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
		-> 	List đối tác 
		-> 	Đối tác cụ thể	
		->	List hợp đồng 
		->	Tạo đơn hàng 	
		->	Đánh dấu đối tác đã quét
		*/

//		FileLogger.debug("-------------------------------------------------------");
//		FileLogger.debug(">> PAYProcessor is starting up ...");
//		while (MainProcessor.isRunning) {
//			try {
//				Thread.sleep(1000);
//				if((new Date()).getTime() - last_time_scanned > MainConfig.TIME_RELOAD_EXEC_PAYMENT * 1000){
//					last_time_scanned	=	(new Date()).getTime();
//					if(MainConfig.ALLOW_PEN_PROCESSOR != 1) continue;
//					
//					
//				}
//			} catch (Exception e) {
//				e.printStackTrace();
//				FileLogger.log(e, LogType.ERROR);
//			}
//		}
//		FileLogger.debug(">> PENProcessor was stoped working ...");
//		FileLogger.debug("-------------------------------------------------------");
		
		
		
		
		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> REQContractProcessor is starting up ...");
		
		try {
			
			// Lists doi tac
			ArrayList<PaymentAuto>		partnerPayments	=	ContractDAO.getPartnerPayments();
			Hashtable<String, String> 	TEMP = new Hashtable<String, String>();
			
			System.out.println("partnerPayments.size(): "+ partnerPayments.size());
			
			if(partnerPayments.size() > 0){
				
				//
				ArrayList<RequestThread> requests = new ArrayList<RequestThread>();	
				
				for (PaymentAuto partnerPayment : partnerPayments) {
					
					String partnerId = partnerPayment.getPartnerId();
					String accountId = partnerPayment.getAccountId();
					System.out.println("partnerId: "+ partnerId);
					System.out.println("accountId: "+ accountId);
					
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
						trans.setEmail(partnerPayment.getEmails());
						trans.setType("REQ");
						trans.setConfigId(partnerPayment.getConfigId());
						
						// Tạo danh sách các đối tượng Product
				        List<Product> products = new ArrayList<>();
				        
						
						for (ContractReg contractReg : contractRegs) {
							
							System.out.println("contractId: "+ contractReg.getContractId());
							
							String productId 	= 	contractReg.getProductId();
							if(productId.isEmpty()) {
								productId 	= 	"EVN";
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
					        
					        RequestThread newRequest = new RequestThread(trans);
							requests.add(newRequest);
							TEMP.put(trans.getAccountId(), "1");
							
							
						}
						
					}
					
					System.out.println("--------------------------");
					
					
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
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		}
		
		FileLogger.debug(">> REQContractProcessor was stoped working ...");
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
