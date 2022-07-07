package vn.paytech.securities;

import java.security.spec.KeySpec;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESedeKeySpec;

import vn.paytech.securities.MD5;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

public class TripleDES {

	public static String Encrypt(String plainText, String key) {
		try {
			byte[] arrayBytes = getValidKey(key);
			KeySpec ks = new DESedeKeySpec(arrayBytes);
			SecretKeyFactory skf = SecretKeyFactory.getInstance("DESede");
			Cipher cipher = Cipher.getInstance("DESede");
			SecretKey seckey = skf.generateSecret(ks);
			//
			cipher.init(Cipher.ENCRYPT_MODE, seckey);
			byte[] plainByte = plainText.getBytes("UTF8");
			byte[] encryptedByte = cipher.doFinal(plainByte);
			BASE64Encoder encoder = new BASE64Encoder();
			return encoder.encode(encryptedByte);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	public static String Decrypt(String encryptData, String key) {
		try {
			byte[] arrayBytes = getValidKey(key);
			KeySpec ks = new DESedeKeySpec(arrayBytes);
			SecretKeyFactory skf = SecretKeyFactory.getInstance("DESede");
			Cipher cipher = Cipher.getInstance("DESede");
			SecretKey seckey = skf.generateSecret(ks);
			//
			cipher.init(Cipher.DECRYPT_MODE, seckey);
			BASE64Decoder decode = new BASE64Decoder();
			byte[] encryptByte = decode.decodeBuffer(encryptData);
			byte[] plainByte = cipher.doFinal(encryptByte);
			return new String(plainByte);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	private static byte[] getValidKey(String key) {
		try {
			String sTemp = MD5.hash(key).substring(0,24);
			
			System.out.println(sTemp);
			
			return sTemp.getBytes();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	public static void main(String[] args) {
		
		System.out.println(">> Data: 1000179773440012" );
		 System.out.println(">> Encrypt: " + Encrypt("1000179773440012", "d7e03506a4f0724d2306565789b74061"));
		 
//		 vTSpLLUlWVAn06xFUSQLpcyxUqZUHzem
//		 vTSpLLUlWVAn06xFUSQLpcyxUqZUHzem
		 
		try {
//			System.out.println(Decrypt("123456", "fd5c83637d5f77ab22b9de682e4f12b5"));
		}
		catch (Exception e) {
			e.printStackTrace();
		}
	}
}