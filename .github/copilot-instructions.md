# Copilot Instructions — Spring PetClinic

## Package-by-feature, not package-by-layer

This codebase organizes code **by domain feature**, not by technical layer.
Each business domain lives in its own package under
`org.springframework.samples.petclinic`, and that single package contains
everything needed for that domain: entity/model classes, Spring Data
repositories, controllers, validators, and formatters.

Examples of existing domain packages:

- `owner` — contains `Owner`, `Pet`, `PetType`, `Visit` entities together with
  `OwnerRepository`, `PetTypeRepository`, `OwnerController`, `PetController`,
  `VisitController`, `OwnerRestController`, `PetValidator`, `PetTypeFormatter`.
- `vet` — contains `Vet`, `Specialty`, `Vets` together with `VetRepository`
  and `VetController`.
- `system` — cross-cutting application configuration and controllers
  (`WebConfiguration`, `CacheConfiguration`, `WelcomeController`,
  `CrashController`).
- `model` — shared base classes reused across domains (`BaseEntity`,
  `NamedEntity`, `Person`).

There is **no** separate `controller`, `service`, or `repository` package at
the top level, and no `service` layer at all — controllers depend directly on
Spring Data repositories.

## Rule for new functionality

When implementing a **new business domain/entity**:

1. Create a **new package** under `org.springframework.samples.petclinic`
   named after that domain (singular, lowercase, no underscores — matching
   `owner`, `vet`, `system`).
2. Put the entity, its Spring Data repository, and its controller(s) **all
   inside that new package** — do not scatter them into `owner`, `vet`,
   `system`, or a generic `controller`/`repository`/`model` package.
3. Only reuse the top-level `model` package for base classes genuinely shared
   across multiple domains (e.g. extending `BaseEntity` or `NamedEntity`),
   not for entities that belong to a single feature.
4. Follow the conventions already used in sibling packages: constructor
   injection of the repository, a `package-info.java` with a short package
   description, and the existing Apache 2.0 license header at the top of
   every new file.

When extending an **existing domain** (e.g. adding a field or endpoint to
`Owner` or `Vet`), keep the change inside that domain's existing package —
do not pull it out into a new layer-based package.
