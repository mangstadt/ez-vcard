package ezvcard.property;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import ezvcard.SupportedVersions;
import ezvcard.VCard;
import ezvcard.VCardVersion;
import ezvcard.ValidationWarning;
import ezvcard.parameter.Pid;
import ezvcard.parameter.VCardParameters;

/*
 Copyright (c) 2012-2026, Michael Angstadt
 All rights reserved.

 Redistribution and use in source and binary forms, with or without
 modification, are permitted provided that the following conditions are met: 

 1. Redistributions of source code must retain the above copyright notice, this
 list of conditions and the following disclaimer. 
 2. Redistributions in binary form must reproduce the above copyright notice,
 this list of conditions and the following disclaimer in the documentation
 and/or other materials provided with the distribution. 

 THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.

 The views and conclusions contained in the software and documentation are those
 of the authors and should not be interpreted as representing official policies, 
 either expressed or implied, of the FreeBSD Project.
 */

/**
 * <p>
 * Defines a social media profile that is associated with the person. The value
 * is usually the URI of the profile, but it can also be a free-form username.
 * </p>
 * 
 * <p>
 * <b>Code sample</b>
 * </p>
 * 
 * <pre class="brush:java">
 * VCard vcard = new VCard();
 * 
 * //URI
 * SocialProfile profile = new SocialProfile("https://example.com/@foo");
 * vcard.addSocialProfile(profile);
 * 
 * //free-form username
 * profile = new SocialProfile();
 * profile.setText("peter94");
 * vcard.addSocialProfile(profile);
 * </pre>
 * 
 * <p>
 * <b>Property name:</b> {@code SOCIALPROFILE}
 * </p>
 * <p>
 * <b>Supported versions:</b> {@code 4.0}
 * </p>
 * @author MiMoHo
 * @see <a href="https://www.rfc-editor.org/rfc/rfc9554.html#section-3.5">RFC 9554
 * Section 3.5</a>
 */
@SupportedVersions(VCardVersion.V4_0)
public class SocialProfile extends VCardProperty implements HasAltId {
	private String uri;
	private String text;

	/**
	 * Creates a social profile property.
	 */
	public SocialProfile() {
		//empty
	}

	/**
	 * Creates a social profile property.
	 * @param uri the URI of the profile (e.g. "https://example.com/@foo")
	 */
	public SocialProfile(String uri) {
		setUri(uri);
	}

	/**
	 * Copy constructor.
	 * @param original the property to make a copy of
	 */
	public SocialProfile(SocialProfile original) {
		super(original);
		uri = original.uri;
		text = original.text;
	}

	/**
	 * Gets the URI value.
	 * @return the URI value or null if no URI value is set
	 */
	public String getUri() {
		return uri;
	}

	/**
	 * Sets the URI.
	 * @param uri the URI
	 */
	public void setUri(String uri) {
		this.uri = uri;
		text = null;
	}

	/**
	 * Gets the text value.
	 * @return the text value or null if no text value is set
	 */
	public String getText() {
		return text;
	}

	/**
	 * Sets the value to free-form text (such as a username) instead of a URI.
	 * @param text the text
	 */
	public void setText(String text) {
		this.text = text;
		uri = null;
	}

	/**
	 * Gets the name of the online service that this profile belongs to.
	 * @return the service name (e.g. "Mastodon") or null if not set
	 * @see VCardParameters#getServiceType
	 */
	public String getServiceType() {
		return parameters.getServiceType();
	}

	/**
	 * Sets the name of the online service that this profile belongs to. This
	 * must be set if the property value is text.
	 * @param serviceType the service name (e.g. "Mastodon") or null to remove
	 * @see VCardParameters#setServiceType
	 */
	public void setServiceType(String serviceType) {
		parameters.setServiceType(serviceType);
	}

	/**
	 * Gets the person's username on the online service.
	 * @return the username or null if not set
	 * @see VCardParameters#getUsername
	 */
	public String getUsername() {
		return parameters.getUsername();
	}

	/**
	 * Sets the person's username on the online service. This may only be set
	 * if the property value is a URI.
	 * @param username the username or null to remove
	 * @see VCardParameters#setUsername
	 */
	public void setUsername(String username) {
		parameters.setUsername(username);
	}

	@Override
	public List<Pid> getPids() {
		return super.getPids();
	}

	@Override
	public Integer getPref() {
		return super.getPref();
	}

	@Override
	public void setPref(Integer pref) {
		super.setPref(pref);
	}

	//@Override
	public String getAltId() {
		return parameters.getAltId();
	}

	//@Override
	public void setAltId(String altId) {
		parameters.setAltId(altId);
	}

	@Override
	protected void _validate(List<ValidationWarning> warnings, VCardVersion version, VCard vcard) {
		if (uri == null && text == null) {
			warnings.add(new ValidationWarning(8));
		}

		if (text != null) {
			if (getServiceType() == null) {
				warnings.add(new ValidationWarning(36));
			}
			if (getUsername() != null) {
				warnings.add(new ValidationWarning(37));
			}
		}
	}

	@Override
	protected Map<String, Object> toStringValues() {
		Map<String, Object> values = new LinkedHashMap<>();
		values.put("uri", uri);
		values.put("text", text);
		return values;
	}

	@Override
	public SocialProfile copy() {
		return new SocialProfile(this);
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + Objects.hash(text, uri);
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (!super.equals(obj)) return false;
		if (getClass() != obj.getClass()) return false;
		SocialProfile other = (SocialProfile) obj;
		return Objects.equals(text, other.text) && Objects.equals(uri, other.uri);
	}
}
