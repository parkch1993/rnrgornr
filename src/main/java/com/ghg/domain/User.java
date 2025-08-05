//실제 저장되는 객체들, DB 제약 (저장 실패 방지)

package com.ghg.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false, unique = true, length = 15)
	private String userId;

	@Column(nullable = false)
	private String password;

	@Column(nullable = false, length = 10)
	private String name;

	@Column(nullable = false, unique = true, length = 20)
	private String nickname;

	@Column(nullable = false, length = 40)
	private String email;

	@Column(nullable = false, length = 20)
	private String phone;

	@Column(nullable = false, length = 50)
	private String address;

	@Column(name = "referral_path", nullable = false, length = 20)
	private String referralPath;

	@Column(name = "referral_custom", length = 20)
	private String referralCustom;

	@Column(name = "receive_email_update", nullable = false)
	private boolean receiveEmail;

	@Column(name = "receive_sms_update", nullable = false)
	private boolean receiveSms;

	@Column(name = "is_admin")
	private Boolean isAdmin;

	private boolean agreeTerms;
	private boolean agreePrivacy;

	// ▼ getters & setters
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getNickname() {
		return nickname;
	}

	public void setNickname(String nickname) {
		this.nickname = nickname;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getReferralPath() {
		return referralPath;
	}

	public void setReferralPath(String referralPath) {
		this.referralPath = referralPath;
	}

	public String getReferralCustom() {
		return referralCustom;
	}

	public void setReferralCustom(String referralCustom) {
		this.referralCustom = referralCustom;
	}

	public boolean isReceiveEmail() {
		return receiveEmail;
	}

	public void setReceiveEmail(boolean receiveEmail) {
		this.receiveEmail = receiveEmail;
	}

	public boolean isReceiveSms() {
		return receiveSms;
	}

	public void setReceiveSms(boolean receiveSms) {
		this.receiveSms = receiveSms;
	}

	public boolean isAgreeTerms() {
		return agreeTerms;
	}

	public void setAgreeTerms(boolean agreeTerms) {
		this.agreeTerms = agreeTerms;
	}

	public boolean isAgreePrivacy() {
		return agreePrivacy;
	}

	public void setAgreePrivacy(boolean agreePrivacy) {
		this.agreePrivacy = agreePrivacy;
	}

	public Boolean getIsAdmin() {
		return Boolean.TRUE.equals(isAdmin);
	}

	public void setIsAdmin(Boolean isAdmin) {
		this.isAdmin = isAdmin;
	}
}
