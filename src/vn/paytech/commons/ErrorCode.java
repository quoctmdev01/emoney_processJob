package vn.paytech.commons;

public class ErrorCode {
		
	public static final String	SUCCESS					=	"SUCCESS";
	public static final String	FAIL					=	"FAIL";
	public static final String 	PENDING					=	"PENDING";
	//
	public static final String	PARTNER_WAS_LOCKED		=	"PARTNER_WAS_LOCKED";
	public static final String	INVALID_PARTNER_NAME	=	"INVALID_PARTNER_NAME";
	public static final String 	INVALID_IP			 	= 	"INVALID_IP";
	public static final String 	INVALID_SIGN		 	= 	"INVALID_SIGN";
	//
	public static final String 	INVALID_REQUEST_ID		= 	"INVALID_REQUEST_ID";
	public static final String 	REQUEST_ID_WAS_EXIST	= 	"REQUEST_ID_WAS_EXIST";
	public static final String 	REQUEST_ID_NOT_FOUND	= 	"REQUEST_ID_NOT_FOUND";
	public static final String 	INVALID_REQUEST_TIME	= 	"INVALID_REQUEST_TIME";
	public static final String 	INVALID_SERIAL			= 	"INVALID_SERIAL";
	public static final String 	INVALID_PIN				= 	"INVALID_PIN";
	public static final String 	INCORRECT_PIN			= 	"INCORRECT_PIN";
	public static final String 	INVALID_CHANNEL			= 	"INVALID_CHANNEL";
	//
	public static final String 	INVALID_FUNCTION		= 	"INVALID_FUNCTION";
	public static final String 	INVALID_PRE_REQUEST_ID	= 	"INVALID_PRE_REQUEST_ID";
	//
	public static final String 	SYSTEM_BUSY				= 	"SYSTEM_BUSY";
	public static final String 	INVALID_CLIENT_ID		= 	"INVALID_CLIENT_ID";
	public static final String 	INVALID_CLIENT_KEY		= 	"INVALID_CLIENT_KEY";
	public static final String 	CLIENT_WAS_LOCKED		= 	"CLIENT_WAS_LOCKED";
	public static final String 	INVALID_CLIENT_IP		= 	"INVALID_CLIENT_IP";
	//
	public static final String 	CHANNEL_WAS_LOCKED		= 	"CHANNEL_WAS_LOCKED";
	public static final String 	INVALID_COMMISSION		= 	"INVALID_COMMISSION";
	//
	public static final String 	INVALID_TARGET			= 	"INVALID_TARGET";
	public static final String 	INVALID_AMOUNT			= 	"INVALID_AMOUNT";
	//
	public static final String 	NOT_ENOUGH_MONEY		= 	"NOT_ENOUGH_MONEY";
	
	public static enum StatusReward {
		PEN,SUC,APP,FAIL

	}
	
	public static enum Type {
		AIRTIME

	}
	
	
}

//# 00 - 09:	mÃ£ lá»—i tráº¡ng thÃ¡i giao dá»‹ch
//SUCCESS						=	00
//FAIL							=	01
//PENDING						=	02
//
//# 10 - 20:	mÃ£ lá»—i tráº¡ng thÃ¡i tÃ i khoáº£n Ä‘á»‘i tÃ¡c
//INVALID_PARTNER_NAME		=	09
//INVALID_PARTNER_NAME		=	10
//INVALID_IP					=	11
//INVALID_SIGN				=	12
//
//# 21 - 50:	mÃ£ lá»—i tráº¡ng thÃ¡i dá»¯ liá»‡u truyá»�n nháº­n
//INVALID_REQUEST_ID		=	21
//REQUEST_ID_WAS_EXIST		=	22
//REQUEST_ID_NOT_EXIST		=	23
//INVALID_REQUEST_TIME		=	24
//INVALID_IDNO				=	25
//IDNO_NOT_FOUND			=	26
//INVALID_PROVIDER			=	27
//INVALID_APPID				=	40
//APPID_WAS_EXIST			=	41
//APPID_NOT_FOUND			=	42
//INVALID_DOCS				=	46
//INVALID_FUNCTION			=	47
//INVALID_DOC_CODE			=	48
//INVALID_DOC_LINKS			=	49
//INVALID_IMG_LINK			=	50
//DOC_CODE_NOT_FOUND		=	51
//INVALID_ORDINAL			=	52
//INVALID_STORE_ID			=	56
//STORE_ID_NOT_FOUND		=	57
//SYSTEM_BUSY				=	100
