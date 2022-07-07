package vn.paytech.utilities;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import vn.paytech.utilities.MD5;

public class DES {
	public static String encrypt(String key_st, String clearText){
		try {
			byte[] key_byte = MD5.hash(key_st).substring(0, 8).getBytes();
			SecretKey key = new SecretKeySpec(key_byte, 0, 8, "DES");
			Cipher crypter = Cipher.getInstance("DES");
			//
			crypter.init(Cipher.ENCRYPT_MODE, key);
			byte[] clear_bye = clearText.getBytes("UTF8");
			byte[] enc = crypter.doFinal(clear_bye);
			return  new sun.misc.BASE64Encoder().encode(enc);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	
	public static String decrypt(String key_st, String cipherText){
		try {
			byte[] key_byte = MD5.hash(key_st).substring(0, 8).getBytes();
			SecretKey key = new SecretKeySpec(key_byte, 0, 8, "DES");
			Cipher crypter = Cipher.getInstance("DES");
			//
			crypter.init(Cipher.DECRYPT_MODE, key);
			byte[] en_bye = new sun.misc.BASE64Decoder().decodeBuffer(cipherText);
			byte[] dec = crypter.doFinal(en_bye);
			return new String(dec, "UTF8");
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	public static void main(String[] args) {
		String key = "123456";
		String encrypt = encrypt(key, "1234tsdferger fetf3 34t");
		String decrypt = decrypt(key, encrypt);
		System.out.println(encrypt);
		System.out.println(decrypt);
	}
}
