package org.medicmobile.webapp.mobile;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class JavascriptUtilsTest {

	@Test
	public void safeFormat_escapesQuote() {
		assertEquals("console.log('a\\'b')",
				JavascriptUtils.safeFormat("console.log('%s')", "a'b"));
	}

	@Test
	public void safeFormat_escapesBackslashBeforeQuote() {
		assertEquals("console.log('a\\\\\\'b')",
				JavascriptUtils.safeFormat("console.log('%s')", "a\\'b"));
	}

	@Test
	public void safeFormat_escapesTrailingBackslash() {
		assertEquals("console.log('ends with backslash\\\\')",
				JavascriptUtils.safeFormat("console.log('%s')", "ends with backslash\\"));
	}

	@Test
	public void safeFormat_escapesNewlines() {
		assertEquals("console.log('line1\\nline2\\rline3')",
				JavascriptUtils.safeFormat("console.log('%s')", "line1\nline2\rline3"));
	}
}
