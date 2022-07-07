package vn.paytech.utilities;

import java.security.spec.KeySpec;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESedeKeySpec;

import vn.paytech.utilities.MD5;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

public class TripleDES {

	public static String Encrypt(String plainText, String key) {
		try {
			byte[] arrayBytes = MD5.hash(key).substring(0,24).getBytes();
			KeySpec ks = new DESedeKeySpec(arrayBytes);
			SecretKeyFactory skf = SecretKeyFactory.getInstance("DESede");
			Cipher cipher = Cipher.getInstance("DESede");
			SecretKey seckey = skf.generateSecret(ks);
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
			byte[] arrayBytes = MD5.hash(key).substring(0,24).getBytes();
			KeySpec ks = new DESedeKeySpec(arrayBytes);
			SecretKeyFactory skf = SecretKeyFactory.getInstance("DESede");
			Cipher cipher = Cipher.getInstance("DESede");
			SecretKey seckey = skf.generateSecret(ks);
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
			return sTemp.getBytes();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	public static void main(String args[]) throws Exception {
		//TripleDes cho độ dài mã hóa 24 ký tự
		String key = "12132323ewfrwefwessdfxd";
		String plainText = "dsfsdfsdfsdfsd";
		String encrypt =  Encrypt(plainText, key);
		
		key = MD5.hash("594395934967394534343234");
		encrypt	=	"+SEiD7uPqbOGnXQ49jtlBQ==";
		
		String decrypt = Decrypt(encrypt, key);
		System.out.println("Encrypt: " + encrypt);
		System.out.println("Decrypt: " + decrypt);
		//kcTbBqO3JdeoF8owLCz6gw==
		//kcTbBqO3JdeoF8owLCz6gw==
	}

}