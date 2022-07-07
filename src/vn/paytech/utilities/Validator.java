/*
 * Copyright (c) by VNPT EPAY. All rights reversal
 * @author: Tung Zom
 * @date: May 19, 2011
 * @file: Validator.java
 */
package vn.paytech.utilities;

public class Validator {
	
	/**
	 * Checks if is integer.
	 * 
	 * @param value
	 *            the value
	 * @return true, if is integer
	 */
	public static boolean isInteger(String value) {
		boolean rs = false;
		try {
			Integer intValue = Integer.parseInt(value);
			rs = true;
		} catch (NumberFormatException e) {
			rs = false;
		}
		return rs;
	}

	/**
	 * Checks if is positive integer.
	 * 
	 * @param value
	 *            the value
	 * @return true, if is positive integer
	 */
	public static boolean isPositiveInteger(String value) {
		boolean rs = false;
		try {
			Integer intValue = Integer.parseInt(value);
			if (intValue > 0) {
				rs = true;
			} else {
				rs = false;
			}
		} catch (NumberFormatException e) {
			rs = false;
		}
		return rs;
	}
}
