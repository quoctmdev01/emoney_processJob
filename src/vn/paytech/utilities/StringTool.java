/*
 * Copyright (c) by VNPT EPAY. All rights reversal
 * @author: Tung Zom
 * @date: May 19, 2011
 * @file: StringTool.java
 */
package vn.paytech.utilities;

import java.util.ArrayList;
import java.util.Random;
import java.util.Vector;

import vn.paytech.utilities.Debug;

public class StringTool {
	static final char NINE = (char) 0x39;
	static final char ZERO = (char) 0x30;
	static final char CH_a = 'a';
	static final char CH_z = 'z';
	static final char CH_A = 'A';
	static final char CH_Z = 'Z';

	private static String digits = "0123456789abcdef";

	/**
	 * Mix.
	 * 
	 * @param m1
	 *            the m1
	 * @param m2
	 *            the m2
	 * @return the string
	 */
	public static String mix(String m1, String m2) {
		String mix = "";

		int minLength = m1.length() < m2.length() ? m1.length() : m2.length();

		for (int i = 0; i < minLength; i++) {
			mix += "" + m1.charAt(i) + m2.charAt(i);
		}

		if (m1.length() > minLength) {
			mix += m1.substring(minLength);
		}

		if (m2.length() > minLength) {
			mix += m2.substring(minLength);
		}

		return mix;
	}

	/**
	 * Append string.
	 * 
	 * @param oldS
	 *            the old s
	 * @param pos
	 *            the pos
	 * @param s
	 *            the s
	 * @return the string
	 */
	public static String appendString(String oldS, int pos, String s) {
		return (oldS.substring(0, pos) + s + oldS.substring(pos));
	}

	// To replace a character at a specified position
	/**
	 * Replace char at.
	 * 
	 * @param s
	 *            the s
	 * @param pos
	 *            the pos
	 * @param c
	 *            the c
	 * @return the string
	 */
	public static String replaceCharAt(String s, int pos, char c) {
		// return s.substring(0, pos) + c + s.substring(pos + 1);
		StringBuffer buf = new StringBuffer(s);
		buf.setCharAt(pos, c);
		return buf.toString();
	}

	/**
	 * Replace.
	 * 
	 * @param s
	 *            the s
	 * @param a
	 *            the a
	 * @param b
	 *            the b
	 * @return the string
	 */
	public static String replace(String s, String a, String b) {
		if (s == null) {
			return null;
		}

		StringBuffer newString = new StringBuffer(s);
		int pos = -1;
		while ((pos = s.indexOf(a, pos + 1)) != -1) {

			newString.delete(pos, pos + a.length());
			newString.insert(pos, b);
			s = newString.toString();
		}

		return newString.toString();
	}

	// replace char with string
	/**
	 * Replace char.
	 * 
	 * @param s
	 *            the s
	 * @param a
	 *            the a
	 * @param b
	 *            the b
	 * @return the string
	 */
	public static String replaceChar(String s, char a, String b) {
		if (s == null) {
			return null;
		}

		StringBuffer newString = new StringBuffer();
		for (int i = 0; i < s.length(); i++) {
			char cur = s.charAt(i);
			if (cur == a) {
				newString.append(b);
			} else {
				newString.append(cur);
			}
		}
		return newString.toString();
	}

	// To remove a character
	/**
	 * Removes the char.
	 * 
	 * @param s
	 *            the s
	 * @param c
	 *            the c
	 * @return the string
	 */
	public static String removeChar(String s, char c) {
		if (s == null) {
			return null;
		}

		StringBuffer newString = new StringBuffer();
		for (int i = 0; i < s.length(); i++) {
			char cur = s.charAt(i);
			if (cur != c) {
				newString.append(cur);
			}
		}
		return newString.toString();
	}

	// To remove a character at a specified position
	/**
	 * Removes the char at.
	 * 
	 * @param s
	 *            the s
	 * @param pos
	 *            the pos
	 * @return the string
	 */
	public static String removeCharAt(String s, int pos) {
		// return s.substring(0, pos) + s.substring(pos + 1);
		StringBuffer buf = new StringBuffer(s.length() - 1);
		buf.append(s.substring(0, pos)).append(s.substring(pos + 1));
		return buf.toString();
	}

	// .,*/abc --> abc
	/**
	 * Removes the special chars in front.
	 * 
	 * @param s
	 *            the s
	 * @return the string
	 */
	public static String removeSpecialCharsInFront(String s) {
		if (s == null) {
			return null;
		}
		String result = "";
		char currChar;
		for (int i = 0; i < s.length(); i++) {
			currChar = s.charAt(i);
			if ((currChar >= ZERO && currChar <= NINE)
					|| (currChar >= CH_a && currChar <= CH_z)
					|| (currChar >= CH_A && currChar <= CH_Z)) {
				result = s.substring(i);
				break;
			}
		}
		return result;
	}

	// "a.b-c" --> "abc"
	/**
	 * Removes the special chars in string.
	 * 
	 * @param s
	 *            the s
	 * @return the string
	 */
	public static String removeSpecialCharsInString(String s) {
		if (s == null) {
			return null;
		}
		StringBuffer buffer = new StringBuffer();
		char ch;
		for (int i = 0; i < s.length(); i++) {
			ch = s.charAt(i);
			if ((ch >= ZERO && ch <= NINE) || (ch >= CH_a && ch <= CH_z)
					|| (ch >= CH_A && ch <= CH_Z)) {
				buffer.append(ch);
			}
		}
		return buffer.toString();
	}

	/**
	 * Only2 space between words.
	 * 
	 * @param text
	 *            the text
	 * @return the string
	 */
	public static String only2SpaceBetweenWords(String text) {
		if (text == null) {
			return null;
		}

		StringBuffer buffer = new StringBuffer();
		boolean lastCharIsSpace = false;
		for (int i = 0; i < text.length(); i++) {
			char ch = text.charAt(i);
			if (ch == 0x20) {
				if (lastCharIsSpace) {
					continue;
				} else {
					lastCharIsSpace = true;
				}
			} else if (lastCharIsSpace) {
				lastCharIsSpace = false;
			}
			buffer.append(ch);
		}
		return buffer.toString();
	}

	/*
	 * In text: a string having some seperator(s) Out a collection of elements
	 * without (between) seperator
	 */
	/**
	 * Parses the string.
	 * 
	 * @param text
	 *            the text
	 * @param seperator
	 *            the seperator
	 * @return the vector
	 */
	public static Vector parseString(String text, String seperator) {
		Vector vResult = new Vector();
		if (text == null || "".equals(text)) {
			return vResult;
		}

		String tempStr = text.trim();
		String currentLabel = null;

		int index = tempStr.indexOf(seperator);
		while (index != -1) {
			currentLabel = tempStr.substring(0, index).trim();
			// Only accept not null element
			if (!"".equals(currentLabel)) {
				vResult.addElement(currentLabel);
			}
			tempStr = tempStr.substring(index + 1);
			index = tempStr.indexOf(seperator);
		}
		// Last label
		currentLabel = tempStr.trim();
		if (!"".equals(currentLabel)) {
			vResult.addElement(currentLabel);
		}
		return vResult;
	}

	// final static String[] seperators = { " ", ".", ",", "-", "_", "=" };
	final static String[] seperators = { " ", "#" };

	/**
	 * Parses the string.
	 * 
	 * @param text
	 *            the text
	 * @return the vector
	 */
	public static Vector parseString(String text) {
		Vector vResult = new Vector();
		if (text == null || "".equals(text)) {
			return vResult;
		}

		String tempStr = text.trim();
		String currentLabel = null;

		int index = getNextIndex(tempStr);
		while (index != -1) {
			currentLabel = tempStr.substring(0, index).trim();
			// Only accept not null element
			if (!"".equals(currentLabel)) {
				vResult.addElement(currentLabel);
			}
			tempStr = tempStr.substring(index + 1);
			index = getNextIndex(tempStr);
		}
		// Last label
		currentLabel = tempStr.trim();
		if (!"".equals(currentLabel)) {
			vResult.addElement(currentLabel);
		}
		return vResult;
	}

	/**
	 * Gets the next index.
	 * 
	 * @param text
	 *            the text
	 * @return the next index
	 */
	private static int getNextIndex(String text) {
		int index = 0;
		int newIdx = 0;
		boolean hasOne = false;
		for (int i = 0; i < seperators.length; i++) {
			newIdx = text.indexOf(seperators[i]);
			if (!hasOne) {
				if (newIdx != -1) {
					index = newIdx;
					hasOne = true;
				}
			} else if (newIdx != -1) {
				if (newIdx < index) {
					index = newIdx;
				}
			}
		}
		if (!hasOne) {
			index = -1;
		}
		return index;
	}

	/* Seperator is any charactor not in rage of (0-9), (a-z), (A-Z) */
	/**
	 * Parses the string ex.
	 * 
	 * @param text
	 *            the text
	 * @return the vector
	 */
	public static Vector parseStringEx(String text) {
		Vector vResult = new Vector();
		if (text == null || "".equals(text)) {
			return vResult;
		}

		String tempStr = text.trim();
		String currLabel = "";
		char currChar = 0;
		for (int i = 0; i < tempStr.length(); i++) {
			currChar = tempStr.charAt(i);
			if ((currChar >= ZERO && currChar <= NINE)
					|| (currChar >= CH_a && currChar <= CH_z)
					|| (currChar >= CH_A && currChar <= CH_Z)) {
				currLabel = currLabel + currChar;
			} else if (currLabel.length() > 0) {
				vResult.addElement(currLabel);
				currLabel = new String("");
			}
		}
		// last label
		if (currLabel.length() > 0) {
			vResult.addElement(currLabel);
		}
		return vResult;
	}

	// public static String generateStringFromCollection(Vector coll){
	// String st="";
	// String s="";
	// if(coll.size()>0){
	// Iterator it=coll. iterator();
	// it.hasNext();
	// s=(String)it.next();
	// s="'"+s+"'";
	// st="("+s;
	// while(it.hasNext()){
	// s=(String)it.next();
	// s="'"+s+"'";
	// st=st+","+s;
	// }
	// st=st+")";
	//    		
	// }
	// return st;
	// }

	/**
	 * Checks if is numberic.
	 * 
	 * @param sNumber
	 *            the s number
	 * @return true, if is numberic
	 */
	public static boolean isNumberic(String sNumber) {
		if (sNumber == null || "".equals(sNumber)) {
			return false;
		}
		char ch_max = (char) 0x39;
		char ch_min = (char) 0x30;

		for (int i = 0; i < sNumber.length(); i++) {
			char ch = sNumber.charAt(i);
			if ((ch < ch_min) || (ch > ch_max)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Checks if is start with character.
	 * 
	 * @param s
	 *            the s
	 * @return true, if is start with character
	 */
	public static boolean isStartWithCharacter(String s) {
		if (s == null || "".equals(s)) {
			return false;
		}

		char ch = s.charAt(0);
		Debug.showMessage(ch);
		if (ch >= CH_A && ch <= CH_Z) {
			return true;
		}

		return false;
	}

	/**************************************************************************/
	/* GENERATE RANDOM STRING OF CHARACTERS */
	/**************************************************************************/
	private static char[] charArray = null; // Holds an array of character (used
	// to get the random character for
	// the random string)
	private static Random random = null; // random object
	// Create an arrays of characters (A--Z, 0--9)
	static {
		int numOfChars = 'Z' - 'A' + 1;
		int numOfDigits = '9' - '0' + 1;

		random = new Random(); // create a random object

		charArray = new char[numOfChars + numOfDigits];
		for (int i = 0; i < numOfChars; i++) {
			charArray[i] = (char) ('A' + i);
		}
		for (int i = 0; i < numOfDigits; i++) {
			charArray[numOfChars + i] = (char) ('0' + i);
		}
		// Debug.showMessage(charArray);
	}

	// returns a random string of chars: A--Z, 0--9
	/**
	 * Generate random string.
	 * 
	 * @param length
	 *            the length
	 * @return the string
	 */
	public String generateRandomString(int length) {
		char[] ch = new char[length];
		for (int i = 0; i < length; i++) {
			ch[i] = charArray[random.nextInt(charArray.length)];
		}
		return new String(ch);
	}

	/**
	 * To hex.
	 * 
	 * @param data
	 *            the data
	 * @param length
	 *            the length
	 * @return the string
	 */
	public static String toHex(byte[] data, int length) {
		StringBuffer buf = new StringBuffer();

		for (int i = 0; i != length; i++) {
			int v = data[i] & 0xff;

			buf.append(digits.charAt(v >> 4));
			buf.append(digits.charAt(v & 0xf));
		}

		return buf.toString();
	}

	/**
	 * Return the passed in byte array as a hex string.
	 * 
	 * @param data
	 *            the bytes to be converted.
	 * @return a hex representation of data.
	 */
	public static String toHex(byte[] data) {
		return toHex(data, data.length);
	}

	/**
	 * Convert a byte array of 8 bit characters into a String.
	 * 
	 * @param bytes
	 *            the array containing the characters
	 * @param length
	 *            the number of bytes to process
	 * @return a String representation of bytes
	 */
	public static String toString(byte[] bytes, int length) {
		char[] chars = new char[length];

		for (int i = 0; i != chars.length; i++) {
			chars[i] = (char) (bytes[i] & 0xff);
		}

		return new String(chars);
	}

	/**
	 * Convert a byte array of 8 bit characters into a String.
	 * 
	 * @param bytes
	 *            the array containing the characters
	 * @return a String representation of bytes
	 */
	public static String toString(byte[] bytes) {
		return toString(bytes, bytes.length);
	}

	/**
	 * Convert the passed in String to a byte array by taking the bottom 8 bits
	 * of each character it contains.
	 * 
	 * @param string
	 *            the string to be converted
	 * @return a byte array representation
	 */
	public static byte[] toByteArray(String string) {
		byte[] bytes = new byte[string.length()];
		char[] chars = string.toCharArray();

		for (int i = 0; i != chars.length; i++) {
			bytes[i] = (byte) chars[i];
		}

		return bytes;
	}

	/**
	 * Convert string to hex.
	 * 
	 * @param str
	 *            the str
	 * @return the string
	 */
	public static String convertStringToHex(String str) {

		char[] chars = str.toCharArray();

		StringBuffer hex = new StringBuffer();
		for (int i = 0; i < chars.length; i++) {
			hex.append(Integer.toHexString(chars[i]));
		}

		return hex.toString();
	}

	/**
	 * Convert hex to string.
	 * 
	 * @param hex
	 *            the hex
	 * @return the string
	 */
	public static String convertHexToString(String hex) {

		StringBuilder sb = new StringBuilder();
		StringBuilder temp = new StringBuilder();

		// 49204c6f7665204a617661 split into two characters 49, 20, 4c...
		for (int i = 0; i < hex.length() - 1; i += 2) {

			// grab the hex in pairs
			String output = hex.substring(i, (i + 2));
			// convert hex to decimal
			int decimal = Integer.parseInt(output, 16);
			// convert the decimal to character
			sb.append((char) decimal);

			temp.append(decimal);
		}
		Debug.showMessage("Decimal : " + temp.toString());

		return sb.toString();
	}

	/**
	 * Checks if is contain.
	 * 
	 * @param list
	 *            the list
	 * @param item
	 *            the item
	 * @return true, if is contain
	 */
	public static boolean isContain(String[] list, String item) {
		for (String string : list) {
			if (string.equalsIgnoreCase(item)) {
				return true;
			}
		}
		return false;
	}
	

	
	public static boolean isContain(String list, String item) {
		String[] split = list.split(";");
		if (split != null || split.length > 0) {
			for (String string : split) {
				if (item.contains(string)) {
					return true;
				}
			}
		}
		return false;
	}
	
	public static int isContain(ArrayList<String> list, String item) {		
		if (list != null || list.size() > 0) {
			for (int i =0; i< list.size(); i++) {
				if (item.contains(list.get(i))) {
					return i;
				}
			}
		}
		return -1;
	}


//	public static String getResponseCode(int code) {		
//		if (code > 0) {
//		return String.format("%03d", code);
//		} else {
//			code = -code;
//			return 
//		}
//	}

	public static String getResponseCode(int code, String prefix) {
		if (code >= 0) {
		return prefix + String.format("%03d", code);
		} else {
			code = -code;
			return "-" + prefix + String.format("%03d", code);
		}
	}

//	public static String getResponseCode(String code) {
//		try {
//			int iCode = Integer.parseInt(code);
//			return getResponseCode(iCode);
//		} catch (Exception e) {
//			return code;
//		}
//	}

	public static String getResponseCode(String code, String prefix) {
		try {
			int iCode = Integer.parseInt(code);
			return getResponseCode(iCode, prefix);
		} catch (Exception e) {
			return code;
		}		
	}
	
	public static int parseInt(String code) {
		try {
			return Integer.parseInt(code);
		} catch (Exception e) {
			return -1;
		}		
	}
	
	public static void main(String[] args) {
//		System.out.println(StringTool.isContain(ANYPAYConfig.allowAmount.split(";"), "1000"));
	}
}
