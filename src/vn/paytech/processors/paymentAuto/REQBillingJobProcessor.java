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
import vn.paytech.dao.AccountDAO;
import vn.paytech.dao.ContractBillingJobDAO;
import vn.paytech.dao.PartnerDAO;
import vn.paytech.entities.Account;
import vn.paytech.entities.ContractBillingJob;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.Partner;
import vn.paytech.entities.Product;
import vn.paytech.processors.MainProcessor;
import vn.paytech.utilities.FileLogger;

/**
 * 
 */
public class REQBillingJobProcessor extends Thread {
	
	private static REQBillingJobProcessor _shareInstance = null;
	public static REQBillingJobProcessor shareInstance() {
		if (_shareInstance == null)
			new REQBillingJobProcessor();
		return _shareInstance;
	}
	public REQBillingJobProcessor() {
		_shareInstance = this;
	}

	public static long last_time_scanned 	=	0;
	
	public void run() {

		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> REQBillingJobProcessor is starting up ...");
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(1000);
				if((new Date()).getTime() - last_time_scanned > MainConfig.TIME_RELOAD_PAYMENT_AUTO * 1000){
					last_time_scanned	=	(new Date()).getTime();
					if(MainConfig.ALLOW_PAYMENT_AUTO_PROCESSOR != 1) continue;
					//
					ArrayList<ContractBillingJob>		contractBillingJobs	=	ContractBillingJobDAO.getContractBillingJobs("REQ");
					Hashtable<String, String> TEMP = new Hashtable<String, String>();
					int number_rounds	=	0;
					while(contractBillingJobs.size() > 0){							
						
						if(number_rounds >= MainConfig.MAX_ROUND_REQ_BILLING_JOB_PROCESS) contractBillingJobs.clear();
						else number_rounds ++;
						if(MainProcessor.isRunning == false) break;
						//
						ArrayList<RequestThread> requests = new ArrayList<RequestThread>();	
						int i = 0;
						for (ContractBillingJob contractBillingJob : contractBillingJobs) {	
					
							if(i >= MainConfig.MAX_THREAD_REQ_BILLING_JOB_PROCESS) break;
							if(TEMP.containsKey(contractBillingJob.getBillId())) continue;
							
							Account account = AccountDAO.getAccount(contractBillingJob.getAccountId());
							Partner partner = PartnerDAO.getPartner(account.getPartnerId());
							
							ExecPaymentAuto trans = new ExecPaymentAuto();
							trans.setPartnerId(account.getPartnerId());
							trans.setPrefix(partner.getPrefix());
							trans.setAccountId(account.getAccountId());
							trans.setLeader(account.getLeader());
							trans.setManager(account.getManager());
							String refer = getDayNow();
							trans.setRefer(refer);
							trans.setAutoCharge(0);
							trans.setType("QUERY");
							trans.setContractBillingJob(contractBillingJob);
							
							// Tạo danh sách các đối tượng Product
							List<Product> products = new ArrayList<>();
							Product product = new Product();
							product.setIssuerId("EVN");
							product.setTarget(contractBillingJob.getContractId());
							product.setType("ELECTRIC");
							products.add(product);
							
							Gson gson = new Gson();
							String json = gson.toJson(products);
							trans.setProducts(json);
							
							RequestThread newRequest = new RequestThread(trans);
							requests.add(newRequest);
							TEMP.put(contractBillingJob.getBillId(), "1");
							i++;
						}			
						//
						if(requests.size() <= 0) contractBillingJobs.clear();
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
			} catch (Exception e) {
				e.printStackTrace();
				FileLogger.log(e, LogType.ERROR);
			}
		}
		FileLogger.debug(">> REQBillingJobProcessor was stoped working ...");
		FileLogger.debug("-------------------------------------------------------");
	}
	
	public static String getDayNow() {
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		return format.format(new Date());
	}


}
