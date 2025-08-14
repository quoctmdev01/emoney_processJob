/*
 * Copyright (c) by VNPT EPAY. All rights reversal
 * @author: Tung Zom
 * @date: May 19, 2011
 * @file: DateTimeTool.java
 */
package vn.paytech.utilities;

import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;

import vn.paytech.config.MainConfig;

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
	
	public static boolean isStartRewardMypoint() {
		String lstDate = MainConfig.DAY_START_REWARD;
		String[] lst = lstDate.split(",");

		Calendar calendar = Calendar.getInstance();
		int dayNow = calendar.get(Calendar.DATE);

		try {
			for (int i = 0; i < lst.length; i++) {
				if (dayNow == Integer.parseInt(lst[i]))
					return true;
			}
		} catch (Exception e) {
			return false;
		}
		return false;
	}
	
	/**
     * Lấy chuỗi kỳ cước (billing cycle) của ngày hiện tại.
     *
     * @return Chuỗi ngày tháng năm theo định dạng "ddMMyyyy". Ví dụ: "22072025"
     */
    public static String getCurrentBillingCycle() {
        // Lấy ngày hiện tại
        LocalDate today = LocalDate.now();
        
        // Định nghĩa khuôn mẫu (pattern) cho định dạng ddMMyyyy
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy");
        
        // Chuyển đổi ngày hiện tại thành chuỗi theo khuôn mẫu đã định nghĩa
        return today.format(formatter);
    }
    
    private static final Time END_OF_DAY = Time.valueOf(LocalTime.of(23, 59, 59));

    /** Convert LocalTime -> java.sql.Time; fallback 23:59:59 nếu null/lỗi. */
    public static Time toSqlTimeOrEod(LocalTime localTime) {
        if (localTime == null) return END_OF_DAY;
        try {
            return Time.valueOf(localTime);
        } catch (RuntimeException ex) {
            return END_OF_DAY;
        }
    }

	public static void main(String[] args) {
		System.out.println(getCurrentTime());
		System.out.println(getCurrentHour());
	}
}
