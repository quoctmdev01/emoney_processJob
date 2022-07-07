/*
 * Copyright (c) by VNPT EPAY. All rights reversal
 * @author: Tung Zom
 * @date: May 19, 2011
 * @file: CRC32.java
 */
package vn.paytech.utilities;

import vn.paytech.utilities.CRC32;
import vn.paytech.utilities.Debug;

public class CRC32 {
	byte[] buf;

	/**
	 * Instantiates a new cR c32.
	 */
	public CRC32() {
	}

	/**
	 * Update.
	 * 
	 * @param b
	 *            the b
	 */
	public void update(byte[] b) {
		this.buf = b;
	}

	public int getValue() {

		/**************************************************************************
		 * Using direct calculation
		 **************************************************************************/

		int crc = 0xffffffff;
		int poly = 0xEDB88320;
		for (int k = 0; k < buf.length; k++) {
			byte b = buf[k];
			int temp = (crc ^ b) & 0xff;

			// read 8 bits one at a time
			for (int i = 0; i < 8; i++) {
				if ((temp & 1) == 1) {
					temp = (temp >>> 1) ^ poly;
				} else {
					temp = (temp >>> 1);
				}
			}
			crc = (crc >>> 8) ^ temp;
		}

		// flip bits
		crc = crc ^ 0xffffffff;

		return crc;

	}

	/**
	 * The main method.
	 * 
	 * @param args
	 *            the arguments
	 */
	public static void main(String[] args) {
		CRC32 crc32 = new CRC32();
		crc32.update("123456789".getBytes());
		Debug.showMessage("" + crc32.getValue());
	}

}
