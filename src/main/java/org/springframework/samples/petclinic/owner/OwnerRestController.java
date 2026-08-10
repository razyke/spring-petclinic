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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller providing CRUD operations for the {@link Owner} entity.
 */
@RestController
@RequestMapping("/api/owners")
class OwnerRestController {

	private static final Logger logger = LoggerFactory.getLogger(OwnerRestController.class);

	private static final String ERROR_PREFIX = "OWNER CONTROLLER -> ";

	private final OwnerRepository owners;

	public OwnerRestController(OwnerRepository owners) {
		this.owners = owners;
	}

	@PostMapping
	public ResponseEntity<Owner> createOwner(@RequestBody Owner owner) {
		logger.debug("Received request to create owner: {}", owner);
		validateOwner(owner);
		Owner savedOwner = this.owners.save(owner);
		return ResponseEntity.status(HttpStatus.CREATED).body(savedOwner);
	}

	@GetMapping("/{ownerId}")
	public ResponseEntity<Owner> getOwner(@PathVariable("ownerId") Integer ownerId) {
		logger.debug("Received request to fetch owner with id: {}", ownerId);
		validateOwnerId(ownerId);
		Owner owner = this.owners.findAll()
			.stream()
			.filter(candidate -> ownerId.equals(candidate.getId()))
			.findFirst()
			.orElseThrow(() -> new IllegalArgumentException(ERROR_PREFIX + "Owner not found with id: " + ownerId));
		return ResponseEntity.ok(owner);
	}

	@PutMapping("/{ownerId}")
	public ResponseEntity<Owner> updateOwner(@PathVariable("ownerId") Integer ownerId, @RequestBody Owner owner) {
		logger.debug("Received request to update owner with id: {}", ownerId);
		validateOwnerId(ownerId);
		validateOwner(owner);
		findOwnerOrThrow(ownerId);
		owner.setId(ownerId);
		Owner updatedOwner = this.owners.save(owner);
		return ResponseEntity.ok(updatedOwner);
	}

	@DeleteMapping("/{ownerId}")
	public ResponseEntity<Void> deleteOwner(@PathVariable("ownerId") Integer ownerId) {
		logger.debug("Received request to delete owner with id: {}", ownerId);
		validateOwnerId(ownerId);
		Owner owner = findOwnerOrThrow(ownerId);
		this.owners.delete(owner);
		return ResponseEntity.noContent().build();
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
		return ResponseEntity.badRequest().body(ex.getMessage());
	}

	private Owner findOwnerOrThrow(Integer ownerId) {
		return this.owners.findById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException(ERROR_PREFIX + "Owner not found with id: " + ownerId));
	}

	private void validateOwnerId(Integer ownerId) {
		if (ownerId == null || ownerId <= 0) {
			throw new IllegalArgumentException(ERROR_PREFIX + "Owner id must be a positive number");
		}
	}

	private void validateOwner(Owner owner) {
		if (owner == null) {
			throw new IllegalArgumentException(ERROR_PREFIX + "Owner data must not be null");
		}
		if (!StringUtils.hasText(owner.getFirstName())) {
			throw new IllegalArgumentException(ERROR_PREFIX + "First name is required");
		}
		if (!StringUtils.hasText(owner.getLastName())) {
			throw new IllegalArgumentException(ERROR_PREFIX + "Last name is required");
		}
		if (!StringUtils.hasText(owner.getAddress())) {
			throw new IllegalArgumentException(ERROR_PREFIX + "Address is required");
		}
		if (!StringUtils.hasText(owner.getCity())) {
			throw new IllegalArgumentException(ERROR_PREFIX + "City is required");
		}
		if (!StringUtils.hasText(owner.getTelephone()) || !owner.getTelephone().matches("\\d{10}")) {
			throw new IllegalArgumentException(ERROR_PREFIX + "Telephone must be a valid 10-digit number");
		}
	}

}
