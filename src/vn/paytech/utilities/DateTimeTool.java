/*
 * Copyright (c) by VNPT EPAY. All rights reversal
 * @author: Tung Zom
 * @date: May 19, 2011
 * @file: DateTimeTool.java
 */
package vn.paytech.utilities;

import java.sql.Timestamp;
import java.util.Date;

public class DateTimeTool {
	
	public static Timestamp getCurrentTime() {
		return new Timestamp(new Date().getTime());
	}
	
	public static int getCurrentHour(){
		return new Date().getHours();
	}
	
	
	/**
	 * Date diff.
	 * 
	 * @param date1
	 *            the date1
	 * @param date2
	 *            the date2
	 * @param distance
	 *            the distance
	 * @return the double
	 */
	public static double dateDiff(Date date1, Date date2, long distance) {
		double res = 0.0;
		res = (double) (date1.getTime() - date2.getTime()) / distance;

		return res;
	}

	/**
	 * Date diff by minute.
	 * 
	 * @param date1
	 *            the date1
	 * @param date2
	 *            the date2
	 * @return the double
	 */
	public static double dateDiffByMinute(Date date1, Date date2) {
		long MINISECOND_PER_MINUTE = 1000 * 60;

		return dateDiff(date1, date2, MINISECOND_PER_MINUTE);
	}

	/**
	 * Date diff by hour.
	 * 
	 * @param date1
	 *            the date1
	 * @param date2
	 *            the date2
	 * @return the double
	 */
	public static double dateDiffByHour(Date date1, Date date2) {
		long MINISECOND_PER_HOUR = 1000 * 60 * 60;

		return dateDiff(date1, date2, MINISECOND_PER_HOUR);
	}

	/**
	 * Date diff.
	 * 
	 * @param date1
	 *            the date1
	 * @param date2
	 *            the date2
	 * @param distance
	 *            the distance
	 * @return the double
	 */
	public static double dateDiff(long date1, long date2, long distance) {
		double res = 0.0;
		res = (double) (date1 - date2) / distance;

		return res;
	}

	/**
	 * Date diff by minute.
	 * 
	 * @param date1
	 *            the date1
	 * @param date2
	 *            the date2
	 * @return the double
	 */
	public static double dateDiffByMinute(long date1, long date2) {
		long MINISECOND_PER_MINUTE = 1000 * 60;

		return dateDiff(date1, date2, MINISECOND_PER_MINUTE);
	}

	/**
	 * Date diff by hour.
	 * 
	 * @param date1
	 *            the date1
	 * @param date2
	 *            the date2
	 * @return the double
	 */
	public static double dateDiffByHour(long date1, long date2) {
		long MINISECOND_PER_HOUR = 1000 * 60 * 60;

		return dateDiff(date1, date2, MINISECOND_PER_HOUR);
	}

	/**
	 * The main method.
	 * 
	 * @param args
	 *            the arguments
	 */
	public static void main(String[] args) {
		System.out.println(getCurrentTime());
		System.out.println(getCurrentHour());
	}
}
