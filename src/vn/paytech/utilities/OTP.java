/*
 * Copyright (c) by VNPT EPAY. All rights reversal
 * @author: Tung Zom
 * @date: May 19, 2011
 * @file: OTP.java
 */
package vn.paytech.utilities;

import java.util.Random;

import vn.paytech.utilities.Debug;
import vn.paytech.utilities.OTP;

public class OTP {

	/**
	 * Gen otp.
	 * 
	 * @return the string
	 */
	public static String genOTP() {
		Random random = new Random();
		int subResult = 0;
		do {
			subResult = random.nextInt(999999);
		} while (subResult < 100000);
		return subResult + "";
	}

	/**
	 * The main method.
	 * 
	 * @param args
	 *            the arguments
	 */
	public static void main(String[] args) {
		Debug.showMessage(OTP.genOTP());
	}
}
