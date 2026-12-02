/*******************************************************************************
 * Copyright (c) 2009 Standards for Technology in Automotive Retail and others
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 *
 * Contributors:
 *    David Carver - initial API and implementation
 *    Jesper Steen Moller - bug 283404 - fixed locale
 *     Mukul Gandhi - bug 280798 - PsychoPath XPath 2.0 support for JDK 1.4
 *******************************************************************************/

package org.eclipse.wst.xml.xpath2.processor.internal.types;

import java.math.BigDecimal;
import java.math.MathContext;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.FieldPosition;
import java.util.Locale;

/**
 * This is an XPath specific implementation of DecimalFormat to handle
 * some of the xpath specific formatting requirements.   Specifically
 * it allows for E# to be represented to indicate that the exponent value
 * is optional.  Otherwise all existing DecimalFormat patterns are handled
 * as is.
 * @author dcarver
 * @since 1.1
 *
 */
public class XPathDecimalFormat extends DecimalFormat {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -8229885955864187400L;
	private static final String NEG_INFINITY = "-INF";
	private static final String POS_INFINITY = "INF";
	private static final String NAN = "NaN";

	public XPathDecimalFormat(String pattern) {
		// Xpath hardcodes this to US locale
		super(pattern, new DecimalFormatSymbols(Locale.US));
	}

	/**
	 * The XPath text of a number: the pattern is not used for a Float and for a Double.
	 */
	public String xpathFormat(Object obj) {
		return formatXPath(obj);
	}

	private String formatXPath(Object obj) {
		if (obj instanceof Float) {
			return formatFloatValue((Float) obj);
		}
		if (obj instanceof Double) {
			return formatDoubleValue((Double) obj);
		}
		return super.format(obj, new StringBuffer(), new FieldPosition(0)).toString();
	}

	private String formatDoubleValue(Double doubleValue) {
		if (isDoubleNegativeInfinity(doubleValue)) {
			return NEG_INFINITY;
		}
		if (isDoublePositiveInfinity(doubleValue)) {
			return POS_INFINITY;
		}
		double value = doubleValue.doubleValue();
		if (value != value) {
			return NAN;
		}
		if (value == 0) {
			return 1 / value < 0 ? "-0" : "0";
		}
		BigDecimal exact = new BigDecimal(value);
		BigDecimal shortest = null;
		// 17 digits always give back the same double
		for (int digits = 1; digits <= 17; digits++) {
			shortest = exact.round(new MathContext(digits));
			if (Double.parseDouble(shortest.toString()) == value) {
				break;
			}
		}
		double abs = Math.abs(value);
		return xpathText(shortest, abs >= 1E-6 && abs < 1E6);
	}

	private boolean isDoublePositiveInfinity(Double doubleValue) {
		return doubleValue.doubleValue() == Double.POSITIVE_INFINITY;
	}

	private boolean isDoubleNegativeInfinity(Double doubleValue) {
		return doubleValue.doubleValue() == Double.NEGATIVE_INFINITY;
	}

	private String formatFloatValue(Float floatValue) {
		if (isFloatNegInfinity(floatValue)) {
			return NEG_INFINITY;
		}
		if (isFloatPosInfinity(floatValue)) {
			return POS_INFINITY;
		}
		float value = floatValue.floatValue();
		if (value != value) {
			return NAN;
		}
		if (value == 0) {
			return 1 / value < 0 ? "-0" : "0";
		}
		BigDecimal exact = new BigDecimal(value);
		BigDecimal shortest = null;
		// 9 digits always give back the same float
		for (int digits = 1; digits <= 9; digits++) {
			shortest = exact.round(new MathContext(digits));
			if (Float.parseFloat(shortest.toString()) == value) {
				break;
			}
		}
		float abs = Math.abs(value);
		return xpathText(shortest, abs >= 1E-6f && abs < 1E6f);
	}

	private boolean isFloatPosInfinity(Float floatValue) {
		return floatValue.floatValue() == Float.POSITIVE_INFINITY;
	}

	private boolean isFloatNegInfinity(Float floatValue) {
		return floatValue.floatValue() == Float.NEGATIVE_INFINITY;
	}

	// plain: without an exponent, otherwise a digit, the others and the exponent, as in 1.5E-7
	private static String xpathText(BigDecimal number, boolean plain) {
		BigDecimal stripped = number.stripTrailingZeros();
		if (plain) {
			return stripped.toPlainString();
		}
		String digits = stripped.unscaledValue().abs().toString();
		return (stripped.signum() < 0 ? "-" : "") + digits.charAt(0) + "."
				+ (digits.length() == 1 ? "0" : digits.substring(1))
				+ "E" + (digits.length() - 1 - stripped.scale());
	}

}
