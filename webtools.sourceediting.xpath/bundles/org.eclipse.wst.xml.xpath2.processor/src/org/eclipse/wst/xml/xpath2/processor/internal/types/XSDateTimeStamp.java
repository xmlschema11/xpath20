/*******************************************************************************
 * Copyright (c) 2026 Michele Locati and others.
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.internal.types;

import java.util.Calendar;
import java.util.GregorianCalendar;

import org.eclipse.wst.xml.xpath2.processor.DynamicError;
import org.eclipse.wst.xml.xpath2.processor.ResultSequence;
import org.eclipse.wst.xml.xpath2.processor.ResultSequenceFactory;

/**
 * A representation of the dateTimeStamp datatype of XSD 1.1: a dateTime that
 * always has a timezone
 */
public class XSDateTimeStamp extends XSDateTime {
	private static final String XS_DATE_TIME_STAMP = "xs:dateTimeStamp";

	/**
	 * Initiates a new representation of a supplied date and time
	 *
	 * @param cal
	 *            The Calendar representation of the date and time to be stored
	 * @param tz
	 *            The timezone of the date to be stored.
	 */
	public XSDateTimeStamp(Calendar cal, XSDuration tz) {
		super(cal, tz);
	}

	/**
	 * Inititates a new representation of the current date and time
	 */
	public XSDateTimeStamp() {
		this(new GregorianCalendar(), new XSDayTimeDuration());
	}

	/**
	 * Retrieves the datatype's full pathname
	 *
	 * @return "xs:dateTimeStamp" which is the datatype's full pathname
	 */
	public String string_type() {
		return XS_DATE_TIME_STAMP;
	}

	/**
	 * Retrieves the datatype's name
	 *
	 * @return "dateTimeStamp" which is the datatype's name
	 */
	public String type_name() {
		return "dateTimeStamp";
	}

	/**
	 * Parses a String representation of a date and time with a timezone
	 *
	 * @param str
	 *            The String representation of the date and time
	 * @return The XSDateTimeStamp representation of the date and time, or null
	 *         if the String is not a dateTime or if it has no timezone
	 */
	public static XSDateTimeStamp parseDateTimeStamp(String str) {
		return fromDateTime(parseDateTime(str));
	}

	private static XSDateTimeStamp fromDateTime(XSDateTime dateTime) {
		if (dateTime == null || !dateTime.timezoned()) {
			return null;
		}
		return new XSDateTimeStamp(dateTime.calendar(), dateTime.tz());
	}

	/**
	 * Creates a new result sequence consisting of the retrievable date and time
	 * value in the supplied result sequence
	 *
	 * @param arg
	 *            The result sequence from which to extract the date and time
	 *            value.
	 * @return A new result sequence consisting of the date and time value
	 *         supplied.
	 * @throws DynamicError
	 *             FORG0001 if the value has no timezone
	 */
	public ResultSequence constructor(ResultSequence arg) throws DynamicError {
		ResultSequence rs = super.constructor(arg);

		if (rs.empty())
			return rs;

		XSDateTimeStamp stamp = fromDateTime((XSDateTime) rs.first());
		if (stamp == null)
			throw DynamicError.cant_cast(null);

		return ResultSequenceFactory.create_new(stamp);
	}
}
