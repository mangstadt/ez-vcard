package ezvcard.io;

import static ezvcard.VCardVersion.V2_1;
import static ezvcard.VCardVersion.V3_0;
import static ezvcard.VCardVersion.V4_0;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringWriter;
import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;

import ezvcard.Ezvcard;
import ezvcard.VCard;
import ezvcard.VCardDataType;
import ezvcard.io.json.JCardWriter;
import ezvcard.io.xml.XCardDocument;
import ezvcard.io.xml.XCardWriter;
import ezvcard.parameter.AddressType;
import ezvcard.parameter.EmailType;
import ezvcard.parameter.Encoding;
import ezvcard.parameter.TelephoneType;
import ezvcard.parameter.UrlType;
import ezvcard.parameter.VCardParameters;
import ezvcard.property.Address;
import ezvcard.property.Email;
import ezvcard.property.Note;
import ezvcard.property.Telephone;
import ezvcard.property.Url;

class VersionStrictParametersTest {

	@Test
	void emailV21ToV40RemovesUnsupportedTypeAndKeepsCustomType() {
		String input =
			"BEGIN:VCARD\r\n" +
			"VERSION:2.1\r\n" +
			"EMAIL;INTERNET;PRIMARY:john@example.com\r\n" +
			"END:VCARD\r\n";

		VCard vcard = Ezvcard.parse(input).first();

		String strictOutput = Ezvcard.write(vcard).version(V4_0).prodId(false).versionStrict(true).go();
		VCard parsedStrict = Ezvcard.parse(strictOutput).first();
		Email strictEmail = parsedStrict.getEmails().get(0);
		assertEquals(Collections.singletonList(EmailType.get("PRIMARY")), strictEmail.getTypes());

		//original property parameters must remain unmodified
		assertEquals(Arrays.asList(EmailType.INTERNET, EmailType.get("PRIMARY")), vcard.getEmails().get(0).getTypes());

		String nonStrictOutput = Ezvcard.write(vcard).version(V4_0).prodId(false).versionStrict(false).go();
		VCard parsedNonStrict = Ezvcard.parse(nonStrictOutput).first();
		Email nonStrictEmail = parsedNonStrict.getEmails().get(0);
		assertEquals(Arrays.asList(EmailType.INTERNET, EmailType.get("PRIMARY")), nonStrictEmail.getTypes());
	}

	@Test
	void unsupportedParameterNamesRemovedWhenVersionStrict() {
		VCard vcard = new VCard();
		Note note = new Note("hello");
		note.setAltId("1");
		note.setParameter("TZ", "America/New_York");
		note.setParameter("CHARSET", "UTF-8");
		note.setParameter("X-CUSTOM", "keep");
		vcard.addNote(note);

		//vCard 3.0 does not support ALTID, TZ (4.0 only) or CHARSET (2.1 only)
		String v3Strict = Ezvcard.write(vcard).version(V3_0).prodId(false).versionStrict(true).go();
		assertFalse(v3Strict.contains("ALTID"));
		assertFalse(v3Strict.contains("TZ="));
		assertFalse(v3Strict.contains("CHARSET"));
		assertTrue(v3Strict.contains("X-CUSTOM=keep"));

		//vCard 3.0 with versionStrict(false) keeps all parameters
		String v3NonStrict = Ezvcard.write(vcard).version(V3_0).prodId(false).versionStrict(false).go();
		assertTrue(v3NonStrict.contains("ALTID=1"));
		assertTrue(v3NonStrict.contains("TZ="));
		assertTrue(v3NonStrict.contains("CHARSET=UTF-8"));
		assertTrue(v3NonStrict.contains("X-CUSTOM=keep"));

		//vCard 4.0 keeps ALTID and TZ, removes CHARSET (2.1 only)
		String v4Strict = Ezvcard.write(vcard).version(V4_0).prodId(false).versionStrict(true).go();
		assertTrue(v4Strict.contains("ALTID=1"));
		assertTrue(v4Strict.contains("TZ="));
		assertFalse(v4Strict.contains("CHARSET"));
		assertTrue(v4Strict.contains("X-CUSTOM=keep"));

		//vCard 2.1 keeps CHARSET, removes ALTID and TZ
		String v21Strict = Ezvcard.write(vcard).version(V2_1).prodId(false).versionStrict(true).go();
		assertFalse(v21Strict.contains("ALTID"));
		assertFalse(v21Strict.contains("TZ="));
		assertTrue(v21Strict.contains("CHARSET=UTF-8"));
		assertTrue(v21Strict.contains("X-CUSTOM=keep"));
	}

	@Test
	void unsupportedEncodingAndValueParameterValuesRemoved() {
		VCard vcard = new VCard();
		Note note = new Note("hello");
		note.getParameters().put(VCardParameters.ENCODING, Encoding.QUOTED_PRINTABLE.getValue());
		note.getParameters().put(VCardParameters.ENCODING, "x-custom-enc");
		note.getParameters().put(VCardParameters.VALUE, VCardDataType.URL.getName().toString());
		note.getParameters().put(VCardParameters.VALUE, VCardDataType.TEXT.getName().toString());
		note.getParameters().put(VCardParameters.VALUE, "x-custom-val");
		vcard.addNote(note);

		//In 4.0, QUOTED-PRINTABLE (2.1 only) and VALUE=URL (2.1 only) are removed; TEXT and custom values remain
		String v4Strict = Ezvcard.write(vcard).version(V4_0).prodId(false).versionStrict(true).go();
		assertFalse(v4Strict.contains("QUOTED-PRINTABLE"));
		assertTrue(v4Strict.contains("x-custom-enc"));
		assertFalse(v4Strict.contains("VALUE=url"));
		assertTrue(v4Strict.contains("x-custom-val"));

		//In 2.1, QUOTED-PRINTABLE and VALUE=URL are supported and preserved
		String v21Strict = Ezvcard.write(vcard).version(V2_1).prodId(false).versionStrict(true).go();
		assertTrue(v21Strict.contains("QUOTED-PRINTABLE"));
		assertTrue(v21Strict.contains("URL"));
	}

	@Test
	void unsupportedTypeValuesRemovedAcrossProperties() {
		VCard vcard = new VCard();

		Email email = new Email("a@example.com");
		email.getTypes().add(EmailType.INTERNET); //2.1, 3.0
		email.getTypes().add(EmailType.X400); //2.1, 3.0
		email.getTypes().add(EmailType.HOME); //4.0
		email.getTypes().add(EmailType.get("custom"));
		vcard.addEmail(email);

		Address adr = new Address();
		adr.setStreetAddress("123 Main St");
		adr.getTypes().add(AddressType.DOM); //2.1, 3.0
		adr.getTypes().add(AddressType.HOME); //all
		adr.getTypes().add(AddressType.get("custom"));
		vcard.addAddress(adr);

		Telephone tel = new Telephone("555-1234");
		tel.getTypes().add(TelephoneType.BBS); //2.1, 3.0
		tel.getTypes().add(TelephoneType.TEXT); //4.0
		tel.getTypes().add(TelephoneType.VOICE); //all
		tel.getTypes().add(TelephoneType.get("custom"));
		vcard.addTelephoneNumber(tel);

		Url url = new Url("https://example.com");
		url.getTypes().add(UrlType.WORK); //4.0
		url.getTypes().add(UrlType.get("custom"));
		vcard.addUrl(url);

		//vCard 4.0: removes INTERNET, DOM, BBS; keeps HOME, TEXT, VOICE, WORK, custom
		VCard parsedV4 = Ezvcard.parse(Ezvcard.write(vcard).version(V4_0).prodId(false).versionStrict(true).go()).first();
		assertEquals(Arrays.asList(EmailType.HOME, EmailType.get("custom")), parsedV4.getEmails().get(0).getTypes());
		assertEquals(Arrays.asList(AddressType.HOME, AddressType.get("custom")), parsedV4.getAddresses().get(0).getTypes());
		assertEquals(Arrays.asList(TelephoneType.TEXT, TelephoneType.VOICE, TelephoneType.get("custom")), parsedV4.getTelephoneNumbers().get(0).getTypes());
		assertEquals(Arrays.asList(UrlType.WORK, UrlType.get("custom")), parsedV4.getUrls().get(0).getTypes());

		//vCard 3.0: removes EmailType.HOME, TelephoneType.TEXT, UrlType.WORK; keeps INTERNET, X400, DOM, BBS, VOICE, custom
		VCard parsedV3 = Ezvcard.parse(Ezvcard.write(vcard).version(V3_0).prodId(false).versionStrict(true).go()).first();
		assertEquals(Arrays.asList(EmailType.INTERNET, EmailType.X400, EmailType.get("custom")), parsedV3.getEmails().get(0).getTypes());
		assertEquals(Arrays.asList(AddressType.DOM, AddressType.HOME, AddressType.get("custom")), parsedV3.getAddresses().get(0).getTypes());
		assertEquals(Arrays.asList(TelephoneType.BBS, TelephoneType.VOICE, TelephoneType.get("custom")), parsedV3.getTelephoneNumbers().get(0).getTypes());
		assertEquals(Collections.singletonList(UrlType.get("custom")), parsedV3.getUrls().get(0).getTypes());
	}

	@Test
	void unsupportedParametersRemovedInJCardAndXCardWriters() throws Exception {
		VCard vcard = new VCard();
		Email email = new Email("john@example.com");
		email.getTypes().add(EmailType.INTERNET);
		email.getTypes().add(EmailType.get("PRIMARY"));
		vcard.addEmail(email);

		//JCardWriter (vCard 4.0)
		StringWriter jsonSw = new StringWriter();
		try (JCardWriter jw = new JCardWriter(jsonSw)) {
			jw.setAddProdId(false);
			jw.setVersionStrict(true);
			jw.write(vcard);
		}
		assertFalse(jsonSw.toString().contains("internet"));
		assertTrue(jsonSw.toString().contains("primary"));

		//XCardWriter (vCard 4.0)
		StringWriter xmlSw = new StringWriter();
		try (XCardWriter xw = new XCardWriter(xmlSw)) {
			xw.setAddProdId(false);
			xw.setVersionStrict(true);
			xw.write(vcard);
		}
		assertFalse(xmlSw.toString().contains("internet"));
		assertTrue(xmlSw.toString().contains("primary"));

		//XCardDocument (vCard 4.0)
		XCardDocument xdoc = new XCardDocument();
		xdoc.addVCard(vcard);
		String xdocStr = xdoc.write();
		assertFalse(xdocStr.contains("internet"));
		assertTrue(xdocStr.contains("primary"));
	}

	@Test
	void isSupportedByChecksParameterSupport() {
		assertTrue(VCardParameters.isSupportedBy(VCardParameters.ALTID, V4_0));
		assertFalse(VCardParameters.isSupportedBy(VCardParameters.ALTID, V3_0));
		assertTrue(VCardParameters.isSupportedBy(VCardParameters.CHARSET, V2_1));
		assertFalse(VCardParameters.isSupportedBy(VCardParameters.CHARSET, V4_0));
		assertTrue(VCardParameters.isSupportedBy(VCardParameters.TYPE, V2_1));
		assertTrue(VCardParameters.isSupportedBy(VCardParameters.TYPE, V4_0));
	}
}
