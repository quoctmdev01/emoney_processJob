package vn.paytech.utilities;

import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import vn.paytech.utilities.Debug;
import vn.paytech.utilities.FileLogger;
import vn.paytech.utilities.MemCache;
import vn.paytech.commons.LogType;




public class MemCache {
	public static long kTimeClearPeriod = 300000; //300s	
	
        private static volatile MemCache _shareInstance;
	public static long maxSize = 1000000;
	public static long nextTimeCheck = 0;
        public static MemCache shareInstance() {
                if (_shareInstance == null) {
                        synchronized (MemCache.class) {
                                if (_shareInstance == null) {
                                        _shareInstance = new MemCache();
                                }
                        }
                }
                return _shareInstance;
        }
	static Hashtable<Object, Object> mainHash = null;
	static Hashtable<Object, Object> timeHash = null;
	protected static void createHashtable(){
			mainHash = new Hashtable<Object, Object>();
			timeHash = new Hashtable<Object, Object>();
			nextTimeCheck = (new Date()).getTime() + kTimeClearPeriod;
	}
	
	public static List<String> getAllKeys(String prefix){
		if (prefix == null)
			prefix = "";
		List<String> listKeys = new ArrayList<String>();
		if (mainHash != null && !mainHash.isEmpty()){
			Enumeration<?> cursor = mainHash.keys();
			if (cursor.hasMoreElements()){
				String key = (String) cursor.nextElement();
				if (key.startsWith(prefix))
					listKeys.add(key);
			}
		}
		return listKeys;
	}
	
	protected static void clearAll(){
		if (mainHash == null)
			return;
		synchronized (mainHash) {
			mainHash.clear();
			timeHash.clear();
		}
	}
	
	private static final Lock lock = new ReentrantLock();
	public static List<Object> getAndRemoveAllObjects(){
		List<Object> listObject = new ArrayList<Object>();
		try{
			lock.tryLock();
			Enumeration<?> cursor = mainHash.elements();
			if (cursor.hasMoreElements()){
				Object oneObject = cursor.nextElement();
				listObject.add(oneObject);
			}
			clearAll();
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		} finally{
			try{
				lock.unlock();
			} catch (Exception e) {
				
			}
		}
		
		return listObject;
	}
	/**
	 * 	- Get Object
	 * @param key
	 * @return
	 */
	public static Object getObject(String key){
		if (key == null || key.equals(""))
			return null;
		if (mainHash == null){
			createHashtable();
			return null;
		}
		else {
			Object value = mainHash.get(key);
			return value;
		}
	}
	
	public static void removeObject(String key){
		if (key == null || key.equals(""))
			return;
		if (mainHash == null){
			createHashtable();
			return;
		}
		else {
			synchronized (mainHash) {
				mainHash.remove(key);
				//...timeHash.remove(Object-Key)...?
			}
		}
	}	
	
	public static void clearExpiredObject(){
		long timeNow = (new Date()).getTime();
//		Debug.Info("timeNow: " + timeNow + " - timeCheck: " + nextTimeCheck);
		
		if (nextTimeCheck >= timeNow)
			if (mainHash.size() < MemCache.maxSize)
			{
				Debug.showMessage("No clear. Size: " + mainHash.size());
				 //Don't clear
				return;
			}
		
		//Check to clear
		
		
		if (timeHash == null || mainHash == null || timeHash.isEmpty()){
			return;
		}
		
		Enumeration<?> cursor = timeHash.keys();
		try{
			Debug.showMessage("Before clear. Size: " + mainHash.size());
			synchronized (mainHash) {
				synchronized (timeHash) {
					while (cursor.hasMoreElements()){
						try{
							long timeKey = Long.parseLong(cursor.nextElement().toString());
//							Debug.Info("MCMemCache", "clearExpiredObject", "timeKey=" + timeKey);
							if (timeKey < timeNow){
								String key = (String) timeHash.get(timeKey);
//								Debug.Info("timeKey=" + timeKey + " - key: " + key);
								if (key != null && !key.equals("")){
									timeHash.remove(timeKey);
									mainHash.remove(key);
								}
							}
						}catch (Exception e) {
							e.printStackTrace();
							FileLogger.log(e, LogType.ERROR);
						}
					}
				}
				nextTimeCheck = (new Date()).getTime() + kTimeClearPeriod;
			}
			Debug.showMessage("After clear. Size: " + mainHash.size());
		}catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		}
	}
	
	public static boolean putObject(String key, Object value, long expire){
		if (mainHash == null)
			createHashtable();
		if (key == null || key.equals(""))
			return false;
		if (value == null)
			return false;
		clearExpiredObject();
		if (mainHash.size() >= MemCache.maxSize){
			//MemCache is full!
			return false;
		}
		synchronized (mainHash) {
			mainHash.put(key, value);
			synchronized (timeHash) {
				long expiredTime = (new Date()).getTime() + expire;
				timeHash.put(expiredTime, key);
			}
		}
		return true;
	}
	
	public static void main(String[] args) {
		MemCache.putObject("Test", "Test1", 20000);
		MemCache.putObject("Test", "Test2", 20000);
		System.out.println(MemCache.getObject("Test"));
	}
}
