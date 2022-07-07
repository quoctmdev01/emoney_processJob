package vn.paytech.utilities;

import com.thoughtworks.xstream.XStream;

public class XMLSerialization {
	public static String ObjectToXML(Object obj) {
		XStream xstream = new XStream();
		String xmlString = xstream.toXML(obj);
		return xmlString;
	}
	
	public static Object XMLToObject(String xmlString)
	{
		XStream xstream = new XStream();
		return xstream.fromXML(xmlString);
	}
}
