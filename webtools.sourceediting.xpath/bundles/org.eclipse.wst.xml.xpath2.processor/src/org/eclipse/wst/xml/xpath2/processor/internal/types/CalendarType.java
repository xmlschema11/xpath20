/*******************************************************************************
 * Copyright (c) 2005, 2009 Andrea Bittau, University College London, and others
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 *
 * Contributors:
 *     Andrea Bittau - initial API and implementation from the PsychoPath XPath 2.0
 *     David Carver - bug 280547 - fix dates for comparison 
 *     Jesper Steen Moller  - bug 262765 - fix type tests
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.internal.types;

import java.util.Calendar;

import org.eclipse.wst.xml.xpath2.processor.DynamicContext;

// common base for anything that uses a calendar... basically stuff doing with
// time... hopefully in the future this may be factored out here
/**
 * Common base for all Calendar based classes
 */
public abstract class CalendarType extends CtrType {

	// a value without a timezone is in the implicit timezone
	protected Calendar normalizeCalendar(Calendar cal, XSDuration timezone, DynamicContext context) {
		if (timezone == null && context != null) {
			timezone = context.tz();
		}
		return normalizeCalendar(cal, timezone);
	}

	// this value, in the implicit timezone when it has no timezone
	public CalendarType inImplicitTimezone(DynamicContext context) {
		return this;
	}

	public Calendar normalizeCalendar(Calendar cal, XSDuration timezone) {
		Calendar adjusted = (Calendar) cal.clone();
		
		if (timezone != null) {
			int hours = timezone.hours();
			int minutes = timezone.minutes();
			if (!timezone.negative()) {
				hours *= -1;
				minutes *= -1;
			}
			adjusted.add(Calendar.HOUR_OF_DAY, hours);
			adjusted.add(Calendar.MINUTE, minutes);
		}
		
		return adjusted;
		
	}

	/**
	 * Moves the fields of a calendar from a UTC offset to another one.
	 * 
	 * @param cal
	 *            the calendar, with the fields at the UTC offset from
	 * @param from
	 *            the UTC offset of the fields of cal: null for UTC
	 * @param to
	 *            the UTC offset of the fields of the result
	 * @return a new calendar with the fields at the UTC offset to
	 */
	public Calendar adjustCalendar(Calendar cal, XSDuration from, XSDuration to) {
		return fromUTC(normalizeCalendar(cal, from), to);
	}

	/**
	 * Moves the fields of a calendar from UTC to another UTC offset.
	 * 
	 * @param cal
	 *            the calendar, with the fields in UTC
	 * @param to
	 *            the UTC offset of the fields of the result
	 * @return a new calendar with the fields at the UTC offset to
	 */
	public static Calendar fromUTC(Calendar cal, XSDuration to) {
		Calendar adjusted = (Calendar) cal.clone();
		int sign = to.negative() ? -1 : 1;
		adjusted.add(Calendar.HOUR_OF_DAY, sign * to.hours());
		adjusted.add(Calendar.MINUTE, sign * to.minutes());
		return adjusted;
	}

	protected boolean isGDataType(AnyType aat) {
		if (! (aat instanceof AnyAtomicType)) return false;
	
		String type = aat.string_type();
		if (type.equals("xs:gMonthDay") ||
			type.equals("xs:gDay") ||
			type.equals("xs:gMonth") ||
			type.equals("xs:gYear") ||
			type.equals("xs:gYearMonth")) {
			return true;
		}
		return false;
	}
}
