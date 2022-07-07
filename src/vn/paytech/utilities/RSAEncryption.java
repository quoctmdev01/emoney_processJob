package vn.paytech.utilities;


import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Security;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Scanner;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import vn.paytech.utilities.Base64Utils;
import vn.paytech.utilities.RSAEncryption;

public class RSAEncryption{

	/**
	 * 
	 */
	String publicKeyStr;
	String privateKeyStr;
//	private static String install = "RSA/ECB/NOPADDING";
	private static String install = "RSA/ECB/PKcs1padding";


	public RSAEncryption() {
		super();
		// TODO Auto-generated constructor stub
	}

	public void genKey() throws NoSuchAlgorithmException {
		KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
		kpg.initialize(2048);
		KeyPair kp = kpg.genKeyPair();
		writeFilePem(kp);
		Key publicKey = kp.getPublic();
		Key privateKey = kp.getPrivate();
		byte[] bpublicKey = publicKey.getEncoded();
		byte[] bprivateKey = privateKey.getEncoded();
		publicKeyStr = Base64Utils.base64Encode(bpublicKey);
		privateKeyStr = Base64Utils.base64Encode(bprivateKey);

		System.out.println("This is publickey: " + publicKeyStr);
		System.out.println("This is privatekey: " + privateKeyStr);

		System.out.println("publickey: " + publicKeyStr);
		System.out.println("privatekey: " + privateKeyStr);
		
		
		// writefile(privateKeyStr);

	}
	
	private static void writeFilePem(KeyPair pair) {
		FileOutputStream ospvt = null;
		FileOutputStream ospub = null;
		try {
			ospvt = new FileOutputStream("pvt.pem");

			ospvt.write(pair.getPrivate().getEncoded());
			ospvt.flush();

			ospub = new FileOutputStream("pub.pem");

			ospub.write(pair.getPublic().getEncoded());
			ospub.flush();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		finally{
			
			try {
				ospub.close();
				ospvt.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
		}
	}

	private static void writefile(String input) {
		try {
			// Create file
			FileWriter fstream = new FileWriter("keypair.txt", false);
			BufferedWriter out = new BufferedWriter(fstream);
			out.write(input);
			// Close the output stream
			out.close();
		} catch (Exception e) {// Catch exception if any
			System.err.println("Error: " + e.getMessage());
		}
	}

	public static void genKeyFiles() {
		KeyPairGenerator gen;
		try {
			gen = KeyPairGenerator.getInstance("RSA");
			KeyPair pair = gen.generateKeyPair();
			FileOutputStream ospvt = new FileOutputStream("pvt.pem");
			try {
				ospvt.write(pair.getPrivate().getEncoded());
				
				
				ospvt.flush();
				ospvt.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} finally {

			}
			FileOutputStream ospub = new FileOutputStream("pub.pem");
			try {
				ospub.write(pair.getPublic().getEncoded());
				
				ospub.write(Base64Utils.base64Decode((Base64Utils.base64Encode(pair.getPublic()
						.getEncoded()))));
				ospub.flush();
				ospub.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} finally {

			}
		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	public static void genKeyFiles_() {
		try {
			KeyPairGenerator keyGen = KeyPairGenerator
					.getInstance("DSA", "SUN");
			SecureRandom random = SecureRandom.getInstance("SHA1PRNG", "SUN");
			keyGen.initialize(1024, random);

			KeyPair pair = keyGen.generateKeyPair();
			PrivateKey priv = pair.getPrivate();
			PublicKey pub = pair.getPublic();

			byte[] encPriv = priv.getEncoded();
			byte[] encPub = pub.getEncoded();
			// FileOutputStream privfos = new
			// FileOutputStream("DSAPrivateKey.key");
			String privateKeyStr = Base64Utils.base64Encode(encPriv);
			String publicKeyStr = Base64Utils.base64Encode(encPub);
			writefile(privateKeyStr);
			writefile(publicKeyStr);
			// privfos.write(encPriv);
			// privfos.close();

			// FileOutputStream pubfos = new
			// FileOutputStream("DSAPublicKey.key");
			// pubfos.write(encPub);
			// pubfos.close();

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	/**
	 * @return the publicKeyStr
	 */
	public String getPublicKeyStr() {
		return publicKeyStr;
	}

	/**
	 * @param publicKeyStr
	 *            the publicKeyStr to set
	 */
	public void setPublicKeyStr(String publicKeyStr) {
		this.publicKeyStr = publicKeyStr;
	}

	/**
	 * @return the privateKeyStr
	 */
	public String getPrivateKeyStr() {
		return privateKeyStr;
	}

	/**
	 * @param privateKeyStr
	 *            the privateKeyStr to set
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeySpecException
	 */
	public void setPrivateKeyStr(String privateKeyStr)
			throws InvalidKeySpecException, NoSuchAlgorithmException {
		this.privateKeyStr = privateKeyStr;

	}

	public String encrypt(String clear_text) throws InvalidKeySpecException,
			NoSuchAlgorithmException, NoSuchPaddingException,
			InvalidKeyException, IllegalBlockSizeException,
			BadPaddingException, NoSuchProviderException {
		byte[] bpublicKey = Base64Utils.base64Decode(publicKeyStr);
		Security.addProvider(new BouncyCastleProvider());
		PublicKey key = KeyFactory.getInstance("RSA").generatePublic(
				new X509EncodedKeySpec(bpublicKey));

		Cipher cipher = Cipher.getInstance(install, "BC");

		cipher.init(Cipher.ENCRYPT_MODE, key);

		byte[] cipherData = cipher.doFinal(clear_text.getBytes());
		return Base64Utils.base64Encode(cipherData);
		// return "";
	}

	public String decrypt(String cipher_text) throws InvalidKeySpecException,
			NoSuchAlgorithmException, NoSuchPaddingException,
			InvalidKeyException, IllegalBlockSizeException,
			BadPaddingException, NoSuchProviderException, Exception {
		byte[] bprivateKey = Base64Utils.base64Decode(privateKeyStr);
		// PKCS8EncodedKeySpec pkcs8EncodedKeySpec
		Security.addProvider(new BouncyCastleProvider());
		PrivateKey key = KeyFactory.getInstance("RSA").generatePrivate(
				(new PKCS8EncodedKeySpec(bprivateKey)));

		Cipher cipher = Cipher.getInstance(install, "BC");

		cipher.init(Cipher.DECRYPT_MODE, key);
		byte[] cipherData = null;
		try {
			cipherData = cipher.doFinal(Base64Utils.base64Decode(cipher_text));
		} catch (Exception e) {
			// TODO Auto-generated catch block
			throw e;
		}
		return new String(cipherData);
	}

	

	public static void main(String[] args) {
		genKeyFiles();
		// genKeyFiles();
//		try {
//			DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");// "yyyy/MM/dd HH:mm:ss");
//			Date date = new Date();
//			String currentdate = dateFormat.format(date);
//			date = dateFormat.parse(currentdate);
//			System.out.println(date + "'");
//		} catch (Exception e1) {
//			// TODO Auto-generated catch block
//			e1.printStackTrace();
//			return;
//		}
		
		RSAEncryption rsa = new RSAEncryption();
		String text = "141123652871";// "123456";//1111
		try {											  
			rsa.setPrivateKeyStr("MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQCU6Dl1wArtEvIcTMuoCkfPSfrx+1gTrPft6g3tPD7PvRhSH3znkFy5HH21rwSFbNsxxm3uIw7HnDk0cNxDHz14SClekaA9K10OUvu9RBu6IfUjDT+6gelKUMS6nTZO+Wl/RNU1iilgWyDaf/pCz2KUiL7zOoIxI9pyV1419n3v3IIyVWxwgoWJVOu06rCfVZbbeO+uDNGHhlo/EoLti6oEzYqjzEi5P1zWB2CMctWeJU3Fthbvd0BTdhmwCFpLKZjfFtp8RMZhw79jCuY7GfZkdnwM0hGbdcQ0Jta90mfqrBthCEdFUCZVroIhVVJAs7FDmpvqwnl+OZmPrcrR5CcHAgMBAAECggEAZ0RtpPWcHjHHakzv6AfJKT67I9oViP+pqXtqUR44yUTwevOPYeBCDbZuj/NihU2q7egZEM+LTm9PVMj4WCxwKtyQpB8GK6XJEUgHgYicWgd2w+pKSgQSUBGXfXvN0BM0UKjh3BGHBGXucNnUK0U7rprvIitvYrjko+tnULEzQYZx6GVQ0x+fEqj3D6LmiS+ZuQK4F+R4DXDCyi8fY9FWdX1CQ9MAOJy/Nhkc7d/wkvmbrNSqufDJNGNNrpEJCTLaEPieukWLwi73ZBGVUHLJfOouDs9VIyFjgRtbTqec7YHT124C9vq77zUpkReu8V+3G3TqVME0CbY4xXVspCAbUQKBgQDRMuiQ7/rOAcjFAkrBvSi8JaHRRH1LNskowDkRGZR1nb/QsFNGCSYuB5MdMdlakq/s6tXKKyhbUmQY3BdM7qflJcVeqUjgSc9gb32mhN87J+2XFyz92udva4J88jA8VK7bTCMdCwbaFeAfSfzLM+FobTOIlfnRm3xD0qf0MbJV9QKBgQC2OFRqn37WwTxoKtLoKGDzT1Yge0+yX7HNkYnqTZ/6LgI0Gp+GlQi5uSZki/J4/UZR+4gnGqWYhMSfaGaSfcXwZhw2bQtX1s3kQc4bDhAjaCH1nXcAylTGKhpfh4IRJs85hKsomZRol7aLc1aW+ReszDJBKNo5lWzxunbqyvmviwKBgBgy+F4TtIJyCGRpsHYayISDIeXQM2Io8zoIilFlERxN5Ctiyi82zbjTXXwqEQd+ImWYgKSDO4bc0AFkLDnU/YzvQpaBpJF1WEzCeNlzU1NHeh9ZKfYvhUgJOq3zYgsIjLWHaCRq6x79GtDjwR9MYA2xXB23o49Qmh5KVu1TdlqlAoGAfeLUjwS5P+wnq19KbZDXyb/ZpH8MRBLQZ1BQk0olZ1U5uH1cEEIN0SEUYQo97VAssJ6xJTLHjGLM48PgePvjL32bqA4VdA22GCdOGGrSw2NBcsniWO1vO6gCqFSZivfg2b/J7zaKzOdi+VwpSgu0S3CWl2V9vaJ5rVZAqVyoupkCgYB/fhdXDM1nLscFiq+JaaxU3OaXLoBcVQROqh88ZBHeFwbo4aCAk3D7qp+ODvRXtkay9byaq3KSsROuhEEMBPv/FSUZYXgDDgLxdsB6exbBgSXhb59eYiliaAV4xMuXmcSsSMmeF1Jtf5v29dHhicJ7Kjc/4QvWiDs5d6SO3Nc7qA==");
			rsa.setPublicKeyStr("MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAlOg5dcAK7RLyHEzLqApHz0n68ftYE6z37eoN7Tw+z70YUh9855BcuRx9ta8EhWzbMcZt7iMOx5w5NHDcQx89eEgpXpGgPStdDlL7vUQbuiH1Iw0/uoHpSlDEup02Tvlpf0TVNYopYFsg2n/6Qs9ilIi+8zqCMSPacldeNfZ979yCMlVscIKFiVTrtOqwn1WW23jvrgzRh4ZaPxKC7YuqBM2Ko8xIuT9c1gdgjHLVniVNxbYW73dAU3YZsAhaSymY3xbafETGYcO/YwrmOxn2ZHZ8DNIRm3XENCbWvdJn6qwbYQhHRVAmVa6CIVVSQLOxQ5qb6sJ5fjmZj63K0eQnBwIDAQAB");
								 //MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAs+JvfyTOMHqvjxHJyDZGHZpz3atV7qcOT8mijXGGG3S+8Bb2p2kREGJwrzC2IIErCQUcZ3Wa3wTugKQDxqXESPt76HN2353ufegbvTI9kYgK0MLFpY8OZAMsaTytVrvUEVHjqGXZO4z7oVTqByuBwcZAvK+sN39+MqisS6ZejACbbQLkWZgcSgt5wBAaDaEa2lvRYcVbNyO/mqTU6SSfd+w78uM07BpmxhimOMwf+l/qs+Z04LUm4Ay7b+AHHAwbaHeehC1wInzNDfipgR0H0FCa/LOnEblj2HVpptB/NY4XNG+CDHTBKkxzEw92D/Nj1JIlr1oP0l+/VdAnxxiWuQIDAQAB
			rsa.setInstall(install);
//			String cipher = "xtVz8iCOcn2zYPoC/tpXuPi1W3B4BxizxLRY5sQSztxMKn8kdc3Mtsnjq679G+tsLB0a/syTivXlGghcjKuTEtv11Xem8PbBEARgTJMM1v0zMLczDx6/VUeuxNogDvIJQqGBUxabxqWD0+k5SBqCMBVC3TvRlFpB6viBL/wKqXk=";//rsa.encrypt(text);
			
//			System.out.println("Public Key: " + rsa.getPublicKeyStr());
//			System.out.println("Private Key: " + rsa.getPrivateKeyStr());

//			System.out.println("ciper: " + cipher);

			text = rsa.encrypt(text);
			//pWJ0GgNNr3zHw7VLPl2Onh3D07utQb6LEmzeDhkopQKCAJP9ZfcN2/6eAmR/hHNSbM9NYYDceBN9GJ6zKiVle/M2ZleAeFjzqX9L06eOd4rFV/hhxuyYVL04NyOf9TPekhhxT5irYTDo6Og==
//			text = rsa.decrypt(cipher);
			System.out.println("Cipher: " + text);
			System.out.println("Clear:" + rsa.decrypt(text));
//			Scanner sc = new Scanner(System.in);
//			sc.next();
		} catch (InvalidKeyException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (InvalidKeySpecException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (NoSuchPaddingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IllegalBlockSizeException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (BadPaddingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (NoSuchProviderException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void setInstall(String install) {
		this.install = install;
	}

	public String getInstall() {
		return install;
	}

}
