package vn.paytech.processors;

import java.util.Scanner;

import vn.paytech.processors.KeywordProcessor;
import vn.paytech.processors.MainProcessor;
import vn.paytech.utilities.FileLogger;

public class KeywordProcessor extends Thread {
	private static KeywordProcessor _shareInstance = null;
	public static Scanner keywordScan = new Scanner(System.in);
	public static KeywordProcessor shareInstance() {
		if (_shareInstance == null)
			new KeywordProcessor();
		return _shareInstance;
	}
	public KeywordProcessor() {
		_shareInstance = this;
	}

	@Override
	public void run() {

		FileLogger.debug("--------------------------------------------------------------------------");
		FileLogger.debug(">> Command List:");
		FileLogger.debug(">> G : Information");
		FileLogger.debug(">> Q : Quit");
		
		while (MainProcessor.isRunning) {
			try {
				String input = keywordScan.next();
				if ("Q".equalsIgnoreCase(input.trim())) {
					FileLogger.debug("--------------------------------------------------------------------------");
					MainProcessor.isRunning	= false;
				}
				else if ("G".equalsIgnoreCase(input.trim())) {
					FileLogger.debug("--------------------------------------------------------------------------");
					FileLogger.debug(">> Information:");
					FileLogger.debug("--------------------------------------------------------------------------");
				}
				else {
					FileLogger.debug("--------------------------------------------------------------------------");
					FileLogger.debug(">> Command List:");
					FileLogger.debug(">> G : Information");
					FileLogger.debug(">> Q : Quit");
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		keywordScan.close();
	}
}
