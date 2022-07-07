package vn.paytech.redis;

public class Redis {
	public static boolean REDIS_AVAIABLE = true;
	
	static final String TOPUP	 		=	"NH.TOPUP";
	static final String SERIAL	 		=	"NH.Serials.";
	static final String PIN		 		=	"NH.Pins.";
	
//	public static long getAmountFromSerial(String provider, String serial){
//		long amount	=	0;
//		try {
//			Jedis jedis = new Jedis(MainConfig.REDIS_HOST, MainConfig.REDIS_PORT, MainConfig.REDIS_TIMEOUT * 1000); //ms.
//			jedis.connect();
//			if(MainConfig.REDIS_AUTH == 1)
//				jedis.auth(MainConfig.REDIS_PASSWORD);
//			jedis.select(MainConfig.REDIS_DB);
//			//
//			String flag	=	jedis.get(SERIAL + provider + serial);
//			if(flag == null) amount = 0;
//			else{
//				try {
//					amount	=	Long.parseLong(flag);
//				} catch (Exception e) {
//					amount	=	0;
//				}
//			}
//			jedis.disconnect();
//		} catch (Exception e) {
//			e.printStackTrace();
//			FileLogger.log(e, LogType.ERROR);
//		}
//		return amount;
//	}
//	
//	public static boolean cachePin(String pin){
//		boolean result = false;
//		try {
//			Jedis jedis = new Jedis(MainConfig.REDIS_HOST, MainConfig.REDIS_PORT, MainConfig.REDIS_TIMEOUT * 1000); //ms.
//			jedis.connect();
//			if(MainConfig.REDIS_AUTH == 1)
//				jedis.auth(MainConfig.REDIS_PASSWORD);
//			jedis.select(MainConfig.REDIS_DB);
//			String flag	=	jedis.set(PIN + "["+pin+"]", "1");
//			if(flag.equalsIgnoreCase("OK")) result	=	true;
//			jedis.disconnect();
//		} catch (Exception e) {
//			e.printStackTrace();
//			FileLogger.log(e, LogType.ERROR);
//		}
//		return result;
//	}
//	
//	public static boolean removePin(String pin){
//		boolean result = false;
//		try {
//			Jedis jedis = new Jedis(MainConfig.REDIS_HOST, MainConfig.REDIS_PORT, MainConfig.REDIS_TIMEOUT * 1000); //ms.
//			jedis.connect();
//			if(MainConfig.REDIS_AUTH == 1)
//				jedis.auth(MainConfig.REDIS_PASSWORD);
//			jedis.select(MainConfig.REDIS_DB);
//			long del = jedis.del(PIN+ "["+pin+"]");
//			if(del > 0) result	=	true;
//			jedis.disconnect();
//		} catch (Exception e) {
//			e.printStackTrace();
//			FileLogger.log(e, LogType.ERROR);
//		}
//		return result;
//	}
//	
//	public static boolean removeSerial(String serial){
//		boolean result = false;
//		try {
//			Jedis jedis = new Jedis(MainConfig.REDIS_HOST, MainConfig.REDIS_PORT, MainConfig.REDIS_TIMEOUT * 1000); //ms.
//			jedis.connect();
//			if(MainConfig.REDIS_AUTH == 1)
//				jedis.auth(MainConfig.REDIS_PASSWORD);
//			jedis.select(MainConfig.REDIS_DB);
//			long del = jedis.del(SERIAL+ "["+serial+"]");
//			if(del > 0) result	=	true;
//			jedis.disconnect();
//		} catch (Exception e) {
//			e.printStackTrace();
//			FileLogger.log(e, LogType.ERROR);
//		}
//		return result;
//	}
//	
//	public static boolean cacheSerial(String provider, String serial, long amount){
//		boolean result = false;
//		try {
//			Jedis jedis = new Jedis(MainConfig.REDIS_HOST, MainConfig.REDIS_PORT, MainConfig.REDIS_TIMEOUT * 1000); //ms.
//			jedis.connect();
//			if(MainConfig.REDIS_AUTH == 1)
//				jedis.auth(MainConfig.REDIS_PASSWORD);
//			jedis.select(MainConfig.REDIS_DB);
//			String flag	=	jedis.set(SERIAL + provider + serial, amount + "");
//			if(flag.equalsIgnoreCase("OK")) result	=	true;
//			jedis.disconnect();
//		} catch (Exception e) {
//			e.printStackTrace();
//			FileLogger.log(e, LogType.ERROR);
//		}
//		return result;
//	}
	
	
	public static void main(String[] args) {
		try {
			
//			Date time1 = new Date();
//			resetTU();
//			Date time2 = new Date();
//			
//			System.out.println(time2.getTime() - time1.getTime());
//			System.out.println("OK!");
			//
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
