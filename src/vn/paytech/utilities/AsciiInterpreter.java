/*
 * Copyright (c) by VNPT EPAY. All rights reversal
 * @author: Tung Zom
 * @date: May 19, 2011
 * @file: AsciiInterpreter.java
 */

package vn.paytech.utilities;

import vn.paytech.utilities.AsciiInterpreter;

/**
 * Implements ASCII Interpreter. Strings are converted to and from ASCII bytes.
 * This uses the US-ASCII encoding which all JVMs must support.
 * 
 * @author joconnor
 * @version $Revision$ $Date: 2003-11-15 08:15:49 -0300 (Sat, 15 Nov 2003) $
 */
public class AsciiInterpreter {
	/** An instance of this Interpreter. Only one needed for the whole system */
	public static final AsciiInterpreter INSTANCE = new AsciiInterpreter();

	/**
	 * (non-Javadoc).
	 * 
	 * @param data
	 *            the data
	 * @return the byte[]
	 * @see org.jpos.iso.Interpreter#interpret(java.lang.String)
	 */
	public byte[] interpret(String data) {
		byte[] b = new byte[data.length()];
		for (int i = data.length() - 1; i >= 0; i--) {
			b[i] = (byte) data.charAt(i);
		}
		return b;
	}

	/**
	 * (non-Javadoc).
	 * 
	 * @param rawData
	 *            the raw data
	 * @param length
	 *            the length
	 * @return the string
	 * @see org.jpos.iso.Interpreter#uninterpret(byte[])
	 */
	public String uninterpret(byte[] rawData, int length) {
		char[] ret = new char[length];
		for (int i = 0; i < length; i++) {
			ret[i] = (char) rawData[i];
		}
		return new String(ret);
	}

	/**
	 * (non-Javadoc).
	 * 
	 * @param nDataUnits
	 *            the n data units
	 * @return the packed length
	 * @see org.jpos.iso.Interpreter#getPackedLength(int)
	 */
	public int getPackedLength(int nDataUnits) {
		return nDataUnits;
	}
}
