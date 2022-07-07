package vn.paytech.utilities;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DateConvert {
public static String dateToString(Date date, String formatString) {
	DateFormat dateFormat = new SimpleDateFormat(formatString);//"yyyy/MM/dd HH:mm:ss");	
	return dateFormat.format(date);	 	
}
}
