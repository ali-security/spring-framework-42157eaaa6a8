/*
 * Copyright 2002-2024 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.web.multipart.support;

import java.util.Locale;

import org.junit.jupiter.api.Test;

import org.springframework.web.testfixture.servlet.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link MultipartResolutionDelegate}.
 */
class MultipartResolutionDelegateTests {

	private static final Locale TURKISH = new Locale("tr", "TR");


	@Test
	void isMultipartRequestWithUpperCaseContentType() {
		assertThat(MultipartResolutionDelegate.isMultipartRequest(
				requestWithContentType("MULTIPART/FORM-DATA; boundary=----1234"))).isTrue();
	}

	@Test
	void isMultipartRequestWithNonMultipartContentType() {
		assertThat(MultipartResolutionDelegate.isMultipartRequest(
				requestWithContentType("application/json"))).isFalse();
	}

	@Test  // CVE-2024-38820: case conversion must not depend on the default Locale
	void isMultipartRequestWithUpperCaseContentTypeAndTurkishLocale() {
		Locale defaultLocale = Locale.getDefault();
		Locale.setDefault(TURKISH);
		try {
			// "MULTIPART/FORM-DATA".toLowerCase(TURKISH) yields "multıpart/form-data"
			// with a dotless "ı", which no longer starts with "multipart/".
			assertThat(MultipartResolutionDelegate.isMultipartRequest(
					requestWithContentType("MULTIPART/FORM-DATA; boundary=----1234"))).isTrue();
			assertThat(MultipartResolutionDelegate.isMultipartRequest(
					requestWithContentType("Multipart/Form-Data; boundary=----1234"))).isTrue();
		}
		finally {
			Locale.setDefault(defaultLocale);
		}
	}


	private static MockHttpServletRequest requestWithContentType(String contentType) {
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/");
		request.setContentType(contentType);
		return request;
	}

}
