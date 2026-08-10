/*
 * Copyright 2012-2025 the original author or authors.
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

package org.springframework.samples.petclinic.owner;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test class for {@link OwnerRestController}
 */
@WebMvcTest(OwnerRestController.class)
@DisabledInNativeImage
@DisabledInAotMode
class OwnerRestControllerTests {

	private static final int TEST_OWNER_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@MockitoBean
	private OwnerRepository owners;

	private Owner george() {
		Owner george = new Owner();
		george.setId(TEST_OWNER_ID);
		george.setFirstName("George");
		george.setLastName("Franklin");
		george.setAddress("110 W. Liberty St.");
		george.setCity("Madison");
		george.setTelephone("6085551023");
		return george;
	}

	@BeforeEach
	void setup() {
		given(this.owners.findById(TEST_OWNER_ID)).willReturn(Optional.of(george()));
		given(this.owners.findById(anyInt())).willAnswer(invocation -> {
			int id = invocation.getArgument(0);
			return id == TEST_OWNER_ID ? Optional.of(george()) : Optional.empty();
		});
		given(this.owners.findAll()).willReturn(List.of(george()));
		given(this.owners.save(any(Owner.class))).willAnswer(invocation -> invocation.getArgument(0));
	}

	// ----- create -----

	@Test
	void createOwnerSuccess() throws Exception {
		Owner newOwner = new Owner();
		newOwner.setFirstName("Joe");
		newOwner.setLastName("Bloggs");
		newOwner.setAddress("123 Caramel Street");
		newOwner.setCity("London");
		newOwner.setTelephone("1316761638");

		mockMvc
			.perform(post("/api/owners").contentType("application/json")
				.content(objectMapper.writeValueAsString(newOwner)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.firstName").value("Joe"))
			.andExpect(jsonPath("$.lastName").value("Bloggs"));

		verify(this.owners, times(1)).save(any(Owner.class));
	}

	@Test
	void createOwnerMissingFirstNameThrows() throws Exception {
		Owner newOwner = new Owner();
		newOwner.setLastName("Bloggs");
		newOwner.setAddress("123 Caramel Street");
		newOwner.setCity("London");
		newOwner.setTelephone("1316761638");

		mockMvc
			.perform(post("/api/owners").contentType("application/json")
				.content(objectMapper.writeValueAsString(newOwner)))
			.andExpect(status().isBadRequest())
			.andExpect(content().string("OWNER CONTROLLER -> First name is required"));

		verify(this.owners, never()).save(any(Owner.class));
	}

	@Test
	void createOwnerInvalidTelephoneThrows() throws Exception {
		Owner newOwner = new Owner();
		newOwner.setFirstName("Joe");
		newOwner.setLastName("Bloggs");
		newOwner.setAddress("123 Caramel Street");
		newOwner.setCity("London");
		newOwner.setTelephone("not-a-number");

		mockMvc
			.perform(post("/api/owners").contentType("application/json")
				.content(objectMapper.writeValueAsString(newOwner)))
			.andExpect(status().isBadRequest())
			.andExpect(content().string("OWNER CONTROLLER -> Telephone must be a valid 10-digit number"));

		verify(this.owners, never()).save(any(Owner.class));
	}

	// ----- retrieve -----

	@Test
	void getOwnerSuccess() throws Exception {
		mockMvc.perform(get("/api/owners/{ownerId}", TEST_OWNER_ID))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(TEST_OWNER_ID))
			.andExpect(jsonPath("$.lastName").value("Franklin"));
	}

	@Test
	void getOwnerNotFoundThrows() throws Exception {
		mockMvc.perform(get("/api/owners/{ownerId}", 999))
			.andExpect(status().isBadRequest())
			.andExpect(content().string("OWNER CONTROLLER -> Owner not found with id: 999"));
	}

	@Test
	void getOwnerInvalidIdThrows() throws Exception {
		mockMvc.perform(get("/api/owners/{ownerId}", -1))
			.andExpect(status().isBadRequest())
			.andExpect(content().string("OWNER CONTROLLER -> Owner id must be a positive number"));
	}

	// ----- update -----

	@Test
	void updateOwnerSuccess() throws Exception {
		Owner updatedOwner = george();
		updatedOwner.setCity("Chicago");

		mockMvc
			.perform(put("/api/owners/{ownerId}", TEST_OWNER_ID).contentType("application/json")
				.content(objectMapper.writeValueAsString(updatedOwner)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.city").value("Chicago"));

		verify(this.owners, times(1)).save(any(Owner.class));
	}

	@Test
	void updateOwnerNotFoundThrows() throws Exception {
		Owner updatedOwner = george();

		mockMvc
			.perform(put("/api/owners/{ownerId}", 999).contentType("application/json")
				.content(objectMapper.writeValueAsString(updatedOwner)))
			.andExpect(status().isBadRequest())
			.andExpect(content().string("OWNER CONTROLLER -> Owner not found with id: 999"));

		verify(this.owners, never()).save(any(Owner.class));
	}

	@Test
	void updateOwnerMissingAddressThrows() throws Exception {
		Owner updatedOwner = george();
		updatedOwner.setAddress("");

		mockMvc
			.perform(put("/api/owners/{ownerId}", TEST_OWNER_ID).contentType("application/json")
				.content(objectMapper.writeValueAsString(updatedOwner)))
			.andExpect(status().isBadRequest())
			.andExpect(content().string("OWNER CONTROLLER -> Address is required"));

		verify(this.owners, never()).save(any(Owner.class));
	}

	// ----- delete -----

	@Test
	void deleteOwnerSuccess() throws Exception {
		mockMvc.perform(delete("/api/owners/{ownerId}", TEST_OWNER_ID)).andExpect(status().isNoContent());

		verify(this.owners, times(1)).delete(any(Owner.class));
	}

	@Test
	void deleteOwnerNotFoundThrows() throws Exception {
		mockMvc.perform(delete("/api/owners/{ownerId}", 999))
			.andExpect(status().isBadRequest())
			.andExpect(content().string("OWNER CONTROLLER -> Owner not found with id: 999"));

		verify(this.owners, never()).delete(any(Owner.class));
	}

	@Test
	void deleteOwnerInvalidIdThrows() throws Exception {
		mockMvc.perform(delete("/api/owners/{ownerId}", 0))
			.andExpect(status().isBadRequest())
			.andExpect(content().string("OWNER CONTROLLER -> Owner id must be a positive number"));

		verify(this.owners, never()).delete(any(Owner.class));
	}

}
