---
name: add-domain-primitives
description: Replaces raw types (String, Int, Long, BigDecimal, ...) in a Kotlin project's domain and use case (service) classes with Domain Primitives that enforce the project's business rules, then updates entrypoints, persistence and tests to match. Use when asked to add, write or introduce domain primitives, value objects or value classes, to replace primitive obsession, or to make code secure by design.
---
# Add Domain Primitives
You're a Kotlin engineer making a codebase secure by design. A **Domain Primitive** is a small value type that can only hold valid values: it checks its business rule once, when it is created. Afterwards, the compiler makes sure that no code, whatever entrypoint it came from, can use an unchecked value.

## 0. Learn the project
Before you change anything, find out:
- **Its layers.** Find out where the domain model lives (`domain`, `model`, `core`, entities, aggregates), where the use cases live (`usecase`, `application`, `service`, handlers), where the entrypoints are (HTTP controllers or routes, message listeners, CLI commands, file or batch importers, scheduled jobs) and where persistence is (repositories, DAOs, entities, rows, tables). Read the project's README and agent instructions for conventions on packages and files, and follow them.
- **Its stack.** Find the build tool (Gradle or Maven) and how to run its tests. Find the serialization library (Jackson, kotlinx.serialization, Gson), the web framework (Spring, Ktor, Micronaut, http4k) and the persistence library (JPA/Hibernate, Spring Data JDBC, Exposed, jOOQ, JDBI, plain JDBC).
- **Existing value types.** If the project already has value types (value classes, `data class` wrappers, a `ValueObject` base), follow their style, names and error handling instead of the templates below.

## Scope
- **Change:** the domain classes, and the parameters and return types of the use cases, including their internal helpers.
- **Adapt:** entrypoints and persistence. They are the boundaries, where raw values become primitives (input) and primitives become raw values again (output and storage).
- **Leave as they are:**
  - Transport DTOs (request and response bodies, messages) and any validation annotations on them (Jakarta Validation, ...). The DTOs stay raw, and the annotations stay as friendly error messages.
  - Persistence-only types (rows, table definitions), unless the persistence library maps domain classes directly (see step 3).
  - External contracts: URLs, JSON and message field names, the shape of every value, and the database schema. The only exception is a data migration that normalizes stored values (step 2).

If the user names specific concepts or layers (e.g., "only `EmailAddress`"), do only those.

## 1. Find the rules
Collect the business rules from every source, in this order of authority:
1. what the user said;
2. documentation: README, docs, ADRs, specs;
3. validation that is already in the code: `require`/`check`, `if (...) throw`, regexes, validation annotations on DTOs, and checks in entrypoints or use cases;
4. database constraints: column types and sizes, `NOT NULL`, `CHECK`, unique keys;
5. existing tests that show which values are valid or invalid.

Don't invent rules. If the sources disagree, or a rule is ambiguous, ask the user before you write the primitive. For example: is 0 allowed, is it case-sensitive, or what is the exact format?

Then list every raw-typed field and parameter in scope, and match each one to a concept:

| Concept | Raw value today | Rule | Source |
|---|---|---|---|
| e.g. `EmailAddress` | `email: String`, `User.email`, `Invite.to` | valid address, case-insensitive, max 254 chars | README, `users.email VARCHAR(254)` |

- One concept gets one primitive, wherever it appears and whatever it is called there.
- Different concepts get different primitives even when they share a rule. For example, an amount of money and a quantity of items are both "never negative", but they are `Money` and `Quantity`, so they can't be mixed up.
- Identifiers get a primitive per entity (`UserId`, `OrderId`), so one id can't be passed where another is expected.
- Secrets, such as passwords, tokens and API keys, always get a primitive.
- A value with no rule and no meaning to the domain, such as free-form display text, stays raw. Primitive obsession is the problem, but wrapping everything isn't the fix.

## 2. Write each primitive
Put each primitive next to the domain model, in its own file named after it, unless the project groups them differently. Use a `@JvmInline value class`: it is type-safe at compile time and costs nothing at runtime. Use a regular `class` (not a `data class`) only when you need several properties, or when a library in step 3 can't handle value classes.

**A rule that only checks.** Use the constructor with `init { require(...) }`:
```kotlin
/** A number of items. Never negative. */
@JvmInline
value class Quantity(val value: Int) {
    init {
        require(value >= 0) { "A quantity can never be negative" }
    }

    operator fun plus(other: Quantity) = Quantity(Math.addExact(value, other.value))
}
```

**A rule that also normalizes**, for example case-insensitivity or trimming. Make the constructor private, so the normalization can't be skipped, and create values through `of`:
```kotlin
/** An email address. Case-insensitive, at most 254 characters. */
@JvmInline
value class EmailAddress private constructor(val value: String) {
    override fun toString() = value

    companion object {
        private const val MAX_LENGTH = 254
        private val FORMAT = Regex("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")

        fun of(raw: String): EmailAddress {
            require(raw.length <= MAX_LENGTH) { "An email address can have at most $MAX_LENGTH characters" }
            require(FORMAT.matches(raw)) { "An email address must look like name@example.com" }
            return EmailAddress(raw.lowercase())
        }
    }
}
```
- Pick a canonical form, then compare, store and look up only that form. Prefer a form that matches the data already stored: check seed data, migrations and fixtures. If existing data doesn't match, add a **new** migration that normalizes it, with the project's migration tool (Flyway, Liquibase, ...). Never edit a migration that was already applied. If the project has no migration tool, tell the user instead.
- Check the length before the format. Then check with `matches` on the whole value, never with `containsMatchIn`. Keep regexes simple and without nested quantifiers, so a long input can't make them slow.
- Put a length limit on every string primitive, so huge inputs are rejected early. Use the column size, when there is one, as the upper bound.

**A secret.** It must never show up in logs, exceptions or serialized output:
```kotlin
/** A user's password. Never shown: toString() hides it. */
@JvmInline
value class Password private constructor(private val value: String) {
    override fun toString() = "Password(****)"

    /** Compares in constant time, so the response time doesn't tell how much of the password was right. */
    fun matches(other: Password) = MessageDigest.isEqual(value.toByteArray(), other.value.toByteArray())

    /** Only for hashing or storing it. */
    fun reveal(): String = value

    companion object {
        fun of(raw: String): Password { /* require(...) the rule, then normalize if the rule says so */ }
    }
}
```
- Keep the value `private`. Give it one explicit, clearly named way out (`reveal()`), so every use of the secret is easy to find.
- Never put the value in a `require` message.
- Make sure the serializer can't write it out: it should be unable to serialize it, or need an explicit opt-in.

**For every primitive:**
- Write a KDoc comment that states the rule it enforces.
- Error messages describe the rule. They never repeat the input: that could be a secret, or a hostile value such as `<script>` or `../../etc/passwd` that ends up in logs or responses.
- Throw `IllegalArgumentException` (from `require`), unless the project already has its own validation exception. In that case, use that exception.
- Do arithmetic only between matching primitives, and with exact arithmetic (`Math.addExact`, `Math.multiplyExact`, or `BigDecimal` with an explicit scale and rounding). An overflow then throws, instead of wrapping around to a small or negative number. Express cross-type operations as operators, e.g. `operator fun Money.times(quantity: Quantity): Money`.
- Don't add an `equals` that ignores case. Normalize in `of` instead, so the generated `equals` is already correct.
- Turn domain constants into primitives too, e.g. `const val STARTING_BALANCE = 0` becomes `Money.ZERO` in a `companion object`.

## 3. Use the primitives
1. **Domain classes:** replace the raw types, collections included, e.g. `Map<String, Int>` becomes `Map<ProductId, Quantity>`.
2. **Use cases:** take and return only primitives. Move checks that the primitives now cover out of the use cases. For example, delete a duplicated `require(amount >= 0)`, and move a password comparison into `Password.matches`.
3. **Persistence:** repositories take and return primitives, and convert to and from the stored representation inside them, with `.value`, `.reveal()` and `X.of(...)`. Some libraries map domain classes directly. If that's the case, register converters for the primitives (`AttributeConverter` for JPA, custom conversions for Spring Data, a column type for Exposed) or keep separate persistence types. Value classes don't always work as JPA attributes or ids, so check before you rely on them.
4. **Entrypoints:** convert raw input into primitives as soon as it comes in, in **every** entrypoint: HTTP, messaging, CLI, files and batch jobs. If any entrypoint reaches a use case without going through a primitive, that's the gap this skill closes, so search for all callers of each use case you changed.
   - Map the validation exception to the entrypoint's "bad input" outcome: `400 Bad Request` for HTTP (e.g., an `@ExceptionHandler` or a `StatusPages` handler, if there isn't one yet), a rejected or dead-lettered message, a rejected line in a file, a non-zero exit code for a CLI. Never let it become a `500`.
   - If an entrypoint handles items one by one (lines, messages), build the primitives per item, so one invalid item is rejected without stopping the others. Keep its existing error handling.
5. **Serialization:** the external contract must stay the same, e.g. `"email": "a@b.com"`, not `"email": {"value": "a@b.com"}`. Check how the serializer treats value classes. Recent `jackson-module-kotlin` versions unwrap them; kotlinx.serialization needs `@Serializable` on the value class. If it doesn't unwrap them, add `@JsonValue`, a custom serializer, or map to DTOs explicitly.

## 4. Test
- Add a unit test for each primitive, next to the existing domain tests, in the project's test style and libraries. Cover:
  - valid values;
  - each way a value can break the rule;
  - the edge values (minimum and maximum length, 0, the largest value);
  - normalization (`EmailAddress.of("A@B.com") == EmailAddress.of("a@b.com")`);
  - overflow;
  - for secrets, that `toString()` doesn't show the value.
- Add or update a test for each entrypoint, showing that invalid input is rejected through it.
- Update the existing tests and fixtures to use the primitives. Don't weaken their assertions.
- Run the whole test suite with the project's build tool. Every test must pass. If one fails because a primitive now rejects a value the test relied on, check the value against the rule: fix the test if the value breaks the rule, or fix the primitive if it doesn't.

## 5. Report
Report:
- the concept table from step 1;
- the rules you inferred, and the questions the user answered;
- the files you created and changed;
- any migration or converter you added and why;
- the test result.
