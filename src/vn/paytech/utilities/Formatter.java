/*
 * Copyright (c) by VNPT EPAY. All rights reversal
 * @author: Tung Zom
 * @date: May 19, 2011
 * @file: Formatter.java
 */
package vn.paytech.utilities;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import vn.paytech.utilities.Debug;
import vn.paytech.utilities.StringTool;

public class Formatter {

	/**
	 * Date format.
	 * 
	 * @param date
	 *            the date
	 * @return the string
	 */
	public static String dateFormat(String date) {
		try {

			Date tmp = getDate(date);
			return dateFormat(tmp);
		} catch (Exception e) {
			e.printStackTrace();
			return "";
		}
	}

	/**
	 * Date format.
	 * 
	 * @param date
	 *            the date
	 * @param pattern
	 *            the pattern
	 * @return the string
	 */
	public static String dateFormat(Date date, String pattern) {
		try {
			SimpleDateFormat formater = new SimpleDateFormat(pattern);
			return formater.format(date);
		} catch (Exception e) {
			return "";
		}
	}

	/**
	 * Date format.
	 * 
	 * @param date
	 *            the date
	 * @return the string
	 */
	public static String dateFormat(Date date) {
		try {
			String pattern = "dd/MM";
			SimpleDateFormat formater = new SimpleDateFormat(pattern);
			return formater.format(date);
		} catch (Exception e) {
			return "";
		}
	}

	/**
	 * Gets the date.
	 * 
	 * @param date
	 *            the date
	 * @return the date
	 */
	public static Date getDate(String date) {

		try {
			// String pattern = "ddMMyy";
			String pattern = "yyMMdd";

			SimpleDateFormat formater = new SimpleDateFormat(pattern);

			Date tmp = formater.parse(date);

			return tmp;
		} catch (ParseException e) {
			e.printStackTrace();
		}

		return null;

	}

	/**
	 * Gets the date.
	 * 
	 * @param date
	 *            the date
	 * @param pattern
	 *            the pattern
	 * @return the date
	 */
	public static Date getDate(String date, String pattern) {

		try {
			SimpleDateFormat formater = new SimpleDateFormat(pattern);
			Date tmp = formater.parse(date);
			return tmp;
		} catch (ParseException e) {
			e.printStackTrace();
		}
		return null;

	}

	/**
	 * Currency format2.
	 * 
	 * @param num
	 *            the num
	 * @return the string
	 */
	public static String currencyFormat2(String num) {
		try {
			String tmp = num;
			double d = Double.parseDouble(tmp);
			NumberFormat formatter = new DecimalFormat(",###.##");
			return formatter.format(d);
		} catch (Exception e) {
			return "";
		}
	}

	/**
	 * Currency format.
	 * 
	 * @param num
	 *            the num
	 * @return the string
	 */
	public static String currencyFormat(String num) {
		try {
			String tmp = num.substring(0, num.length()) + "." + num.substring(num.length() - 2);
			double d = Double.parseDouble(tmp);
			NumberFormat formatter = new DecimalFormat(",###.##");
			return formatter.format(d);
		} catch (Exception e) {
			return "";
		}
	}

	/**
	 * Currency format.
	 * 
	 * @param num
	 *            the num
	 * @param pattern
	 *            the pattern
	 * @return the string
	 */
	public static String currencyFormat(String num, String pattern) {
		try {
			String tmp = num.substring(0, num.length() - 2) + "." + num.substring(num.length() - 2);
			Debug.showMessage(tmp);
			double d = Double.parseDouble(tmp);
			NumberFormat formatter = new DecimalFormat(pattern);
			return formatter.format(d);
		} catch (Exception e) {
			return "";
		}
	}

	/**
	 * Currency format.
	 * 
	 * @param num
	 *            the num
	 * @return the string
	 */
	public static String currencyFormat(double num) {
		NumberFormat formatter = new DecimalFormat(",###.##");
		return formatter.format(num);
	}

	/**
	 * Currency format.
	 * 
	 * @param num
	 *            the num
	 * @param pattern
	 *            the pattern
	 * @return the string
	 */
	public static String currencyFormat(double num, String pattern) {
		NumberFormat formatter = new DecimalFormat(pattern);
		return formatter.format(num);
	}

	/**
	 * Currency format3.
	 * 
	 * @param str
	 *            the str
	 * @return the string
	 */
	public static String currencyFormat3(String str) {
		String txt = str;
		txt = StringTool.removeChar(txt, ',');
		int tmp = 0;
		try {
			tmp = Integer.parseInt(txt);
		} catch (Exception e) {
			return "0";
		}
		txt = "" + tmp;
		String out = "";
		for (int i = txt.length() - 1; i >= 0; i--) {
			out = txt.charAt(i) + out;
			if ((txt.length() - i) % 3 == 0 && i != 0) {
				out = "," + out;
			}
		}

		return out;
	}

	/**
	 * The main method.
	 * 
	 * @param args
	 *            the arguments
	 */
	public static void main(String[] args) {
		Date date = new Date();
		date = getDate("07/09/12-11:38:27", "dd/MM/yy-HH:mm:ss");
		Debug.showMessage(currencyFormat2("100000.0"));
		Debug.showMessage(dateFormat(date, "HH:mm dd/MM/yyyy"));
		Debug.showMessage(dateFormat(date, "yyMMdd"));
		System.out.println(vn.paytech.utilities.Formatter.dateFormat(date, "yyyyMMddHHmmss"));
		
	}
}
