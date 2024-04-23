package vn.paytech.entities;

import com.google.gson.annotations.Expose;

public class Partner {

	@Expose String	partnerId;
	@Expose String	prefix;
	@Expose int		active				=	0;
	@Expose String 	type;
	@Expose int		templateId			=	0;
	@Expose String	secret;
	
	@Expose String	privateKeyIpn;
	@Expose String	urlIpn;
	/**
	 * @return the partnerId
	 */
	public String getPartnerId() {
		return partnerId;
	}
	/**
	 * @param partnerId the partnerId to set
	 */
	public void setPartnerId(String partnerId) {
		this.partnerId = partnerId;
	}
	/**
	 * @return the prefix
	 */
	public String getPrefix() {
		return prefix;
	}
	/**
	 * @param prefix the prefix to set
	 */
	public void setPrefix(String prefix) {
		this.prefix = prefix;
	}
	/**
	 * @return the active
	 */
	public int getActive() {
		return active;
	}
	/**
	 * @param active the active to set
	 */
	public void setActive(int active) {
		this.active = active;
	}
	/**
	 * @return the type
	 */
	public String getType() {
		return type;
	}
	/**
	 * @param type the type to set
	 */
	public void setType(String type) {
		this.type = type;
	}
	/**
	 * @return the templateId
	 */
	public int getTemplateId() {
		return templateId;
	}
	/**
	 * @param templateId the templateId to set
	 */
	public void setTemplateId(int templateId) {
		this.templateId = templateId;
	}
	/**
	 * @return the secret
	 */
	public String getSecret() {
		return secret;
	}
	/**
	 * @param secret the secret to set
	 */
	public void setSecret(String secret) {
		this.secret = secret;
	}
	/**
	 * @return the privateKeyIpn
	 */
	public String getPrivateKeyIpn() {
		return privateKeyIpn;
	}
	/**
	 * @param privateKeyIpn the privateKeyIpn to set
	 */
	public void setPrivateKeyIpn(String privateKeyIpn) {
		this.privateKeyIpn = privateKeyIpn;
	}
	/**
	 * @return the urlIpn
	 */
	public String getUrlIpn() {
		return urlIpn;
	}
	/**
	 * @param urlIpn the urlIpn to set
	 */
	public void setUrlIpn(String urlIpn) {
		this.urlIpn = urlIpn;
	}
	
}
