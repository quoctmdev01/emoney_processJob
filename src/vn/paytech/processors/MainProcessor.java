package vn.paytech.processors;

import java.util.TimeZone;

import vn.paytech.config.DBConfig;
import vn.paytech.config.MainConfig;
import vn.paytech.dao.AccountDAO;
import vn.paytech.processors.cancel.InquiryCancelProcessor;
import vn.paytech.processors.evoucher.PENPincodeProcessor;
import vn.paytech.processors.mypoint.RewardProcessor;
import vn.paytech.processors.mypoint.ScanProcessor;
import vn.paytech.processors.paymentAuto.APPContractProcessor;
import vn.paytech.processors.paymentAuto.REABillingJobProcessor;
import vn.paytech.processors.paymentAuto.REQContractProcessor;
import vn.paytech.processors.paymentAuto.control.InquiryProcessor;
import vn.paytech.processors.paymentAuto.control.RegisterProcessor;
import vn.paytech.processors.paymentAuto.control.UnregisterProcessor;
import vn.paytech.processors.paymentAuto.sendMail.REASendMailProcessor;
import vn.paytech.processors.paymentAuto.sendMail.SUCSendMailProcessor;
import vn.paytech.processors.paymentAuto.NEWContractProcessor;
import vn.paytech.processors.paymentAuto.RCKContractProcessor;
import vn.paytech.processors.paymentAuto.REQBillingJobProcessor;
import vn.paytech.processors.virtualAccount.PENProcessor;
import vn.paytech.utilities.Classloader;


public class MainProcessor {
	
	public static boolean 	isRunning 	= 	true;

	public void loadConfig() {
		try {
			DBConfig.loadProperties();
			MainConfig.shareInstance().loadProperties();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void start(){
		
		try {
			System.out.println("------------------------------------------------------");
			System.out.println(">> PAYTECH ProcessorJOB is starting up ...");
			TimeZone.setDefault(TimeZone.getTimeZone("Asia/Bangkok"));
			//
			KeywordProcessor.shareInstance().start();			
//			ReloadProcessor.shareInstance().start();
//			REQProcessor.shareInstance().start();
//			RCKProcessor.shareInstance().start();
//			RYTProcessor.shareInstance().start();
//			REVProcessor.shareInstance().start();
//			// Mypoint
//			ScanProcessor.shareInstance().start();
//			RewardProcessor.shareInstance().start();
//			//VA
//			PENProcessor.shareInstance().start();
//			//VOCProcessor.shareInstance().start();
//			PENPincodeProcessor.shareInstance().start();
//			
//			// auto payment bill
//			NEWContractProcessor.shareInstance().start();
//			REQContractProcessor.shareInstance().start();
//			APPContractProcessor.shareInstance().start();
//			RCKContractProcessor.shareInstance().start();	
			REABillingJobProcessor.shareInstance().start();
//			REQBillingJobProcessor.shareInstance().start();
//			
//			
//			REASendMailProcessor.shareInstance().start();
//			SUCSendMailProcessor.shareInstance().start();
//			
//			RegisterProcessor.shareInstance().start();
//			UnregisterProcessor.shareInstance().start();
//			InquiryProcessor.shareInstance().start();
//			
//			InquiryCancelProcessor.shareInstance().start();
			
			while(true){
				if(
					(ReloadProcessor.shareInstance().isAlive() == false) &&
					(NEWContractProcessor.shareInstance().isAlive() == false) &&
					(RCKProcessor.shareInstance().isAlive() == false) &&
					(RYTProcessor.shareInstance().isAlive() == false) &&
					(REVProcessor.shareInstance().isAlive() == false) &&
					(ScanProcessor.shareInstance().isAlive() == false)&&
					(RewardProcessor.shareInstance().isAlive() == false)&&
					(PENProcessor.shareInstance().isAlive() == false) &&
					//(VOCProcessor.shareInstance().isAlive() == false) &&
					(PENPincodeProcessor.shareInstance().isAlive() == false) &&
					(SUCSendMailProcessor.shareInstance().isAlive() == false) &&
					(REASendMailProcessor.shareInstance().isAlive() == false) &&
					(RegisterProcessor.shareInstance().isAlive() == false) &&
					(UnregisterProcessor.shareInstance().isAlive() == false) &&
					(InquiryProcessor.shareInstance().isAlive() == false) &&
					(InquiryCancelProcessor.shareInstance().isAlive() == false) &&
					(REABillingJobProcessor.shareInstance().isAlive() == false) &&
					(REQBillingJobProcessor.shareInstance().isAlive() == false)
				)
					break;
				else
					Thread.sleep(1000);
			}
			System.out.println("-------------------------------------------------------------");
			System.out.println(">> PAYTECH ProcessorJOB was stopped working ...");
			System.out.println(">> Quit in 3s ...");
			Thread.sleep(3000);
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void main(String[] args) {
		Classloader.loadLib();
		AccountDAO.shareInstance();
		MainProcessor mainControl = new MainProcessor();
		mainControl.start();
	}

}
