/*
 * Copyright (c) by VNPT EPAY. All rights reversal
 * @author: Tung Zom
 * @date: May 19, 2011
 * @file: Logger.java
 */
// static final boolean VERBOSE = true;
//
//
// private String classname = "";
// public Logger(String classname) {
// this.classname = classname;
// }
//
// public void log (String msg) {
// if (VERBOSE) {
// Debug.showMessage("[" + this.classname + "] " + msg);
// }
// }
//
// //print error message
// public void error (String msg) {
// if (VERBOSE) {
// Debug.showMessage("[ERROR] [" + this.classname + "] " + msg);
// }
// }
//
// }
// Decompiled by DJ v3.9.9.91 Copyright 2005 Atanas Neshkov Date: 6/4/2006
// 7:31:06 PM
// Home Page : http://members.fortunecity.com/neshkov/dj.html - Check often for
// new version!
// Decompiler options: packimports(3)
// Source File Name: Logger.java

package vn.paytech.utilities;

import vn.paytech.utilities.Debug;

public class Logger {

	/**
	 * Instantiates a new logger.
	 * 
	 * @param classname
	 *            the classname
	 */
	public Logger(String classname) {
		this.classname = "";
		this.classname = classname;
	}

	/**
	 * Error.
	 * 
	 * @param msg
	 *            the msg
	 */
	public void error(String msg) {
		Debug.showMessage("[ERROR] [" + classname + "] " + msg);
	}

	public static boolean isVerbose() {
		return VERBOSE;
	}

	/**
	 * Log.
	 * 
	 * @param msg
	 *            the msg
	 */
	public void log(String msg) {
		if (VERBOSE) {
			Debug.showMessage("[" + classname + "]" + msg);
		}
	}

	public static void setVerbose(boolean val) {
		VERBOSE = val;
	}

	private static boolean VERBOSE = true;
	private String classname;

}