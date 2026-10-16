package ezvcard.io.scribe;

import com.github.mangstadt.vinnie.io.VObjectPropertyValues;

import ezvcard.VCardDataType;
import ezvcard.VCardVersion;
import ezvcard.io.ParseContext;
import ezvcard.io.html.HCardElement;
import ezvcard.io.json.JCardValue;
import ezvcard.io.text.WriteContext;
import ezvcard.io.xml.XCardElement;
import ezvcard.parameter.VCardParameters;
import ezvcard.property.SocialProfile;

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
 */

/**
 * Marshals {@link SocialProfile} properties.
 * @author MiMoHo
 */
public class SocialProfileScribe extends VCardPropertyScribe<SocialProfile> {
	public SocialProfileScribe() {
		super(SocialProfile.class, "SOCIALPROFILE");
	}

	@Override
	protected VCardDataType _defaultDataType(VCardVersion version) {
		return VCardDataType.URI;
	}

	@Override
	protected VCardDataType _dataType(SocialProfile property, VCardVersion version) {
		if (property.getUri() != null) {
			return VCardDataType.URI;
		}
		if (property.getText() != null) {
			return VCardDataType.TEXT;
		}
		return VCardDataType.URI;
	}

	@Override
	protected String _writeText(SocialProfile property, WriteContext context) {
		String uri = property.getUri();
		if (uri != null) {
			return uri;
		}

		String text = property.getText();
		if (text != null) {
			return VObjectPropertyValues.escape(text);
		}

		return "";
	}

	@Override
	protected SocialProfile _parseText(String value, VCardDataType dataType, VCardParameters parameters, ParseContext context) {
		value = VObjectPropertyValues.unescape(value);

		SocialProfile property = new SocialProfile();
		if (dataType == VCardDataType.TEXT) {
			property.setText(value);
		} else {
			property.setUri(value);
		}
		return property;
	}

	@Override
	protected void _writeXml(SocialProfile property, XCardElement parent) {
		String uri = property.getUri();
		if (uri != null) {
			parent.append(VCardDataType.URI, uri);
			return;
		}

		String text = property.getText();
		if (text != null) {
			parent.append(VCardDataType.TEXT, text);
			return;
		}

		parent.append(VCardDataType.URI, "");
	}

	@Override
	protected SocialProfile _parseXml(XCardElement element, VCardParameters parameters, ParseContext context) {
		String uri = element.first(VCardDataType.URI);
		if (uri != null) {
			return new SocialProfile(uri);
		}

		String text = element.first(VCardDataType.TEXT);
		if (text != null) {
			SocialProfile property = new SocialProfile();
			property.setText(text);
			return property;
		}

		throw missingXmlElements(VCardDataType.URI, VCardDataType.TEXT);
	}

	@Override
	protected SocialProfile _parseHtml(HCardElement element, ParseContext context) {
		String href = element.absUrl("href");
		if (href.isEmpty()) {
			return super._parseHtml(element, context);
		}
		return new SocialProfile(href);
	}

	@Override
	protected JCardValue _writeJson(SocialProfile property) {
		String uri = property.getUri();
		if (uri != null) {
			return JCardValue.single(uri);
		}

		String text = property.getText();
		if (text != null) {
			return JCardValue.single(text);
		}

		return JCardValue.single("");
	}

	@Override
	protected SocialProfile _parseJson(JCardValue value, VCardDataType dataType, VCardParameters parameters, ParseContext context) {
		String valueStr = value.asSingle();

		SocialProfile property = new SocialProfile();
		if (dataType == VCardDataType.TEXT) {
			property.setText(valueStr);
		} else {
			property.setUri(valueStr);
		}
		return property;
	}
}
