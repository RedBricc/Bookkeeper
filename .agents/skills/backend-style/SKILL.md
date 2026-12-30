---
name: backend-style
description: Apply backend style to any backend code or database migration.
---

# Backend Style

Use these rules for backend implementation and review, including Bookkeeper UI written in Java. Follow the canonical
repository guidance reached through `AGENTS.md` for database lifecycle, audit fields, and business defaults.
Existing code does not override these rules; do not copy historical inconsistencies into new work.

## Scope and behavior

- Before adding a backend type, trace the affected call path and inspect its existing capability owner. Extend that
  owner when the behavior belongs to the same capability, even when the exact method does not exist yet. Finding no
  duplicate implementation does not establish that a new service is needed.
- Introduce a separate service only for a distinct responsibility that does not fit the existing owner, and identify
  that boundary from the code. Decide ownership before applying naming and interface conventions. An existing owner's
  name or implementation style is not a reason to create a parallel service or perform an unrelated refactor.
- Preserve existing behavior and permissions unless the requested change explicitly replaces them. New permissions
  gate new capabilities; preserve existing rights in both UI controls and persistence paths.
- Add validation only for confirmed requirements. Do not tighten existing fields as part of unrelated work.

## Gradle

- Target Java 25. Keep the toolchain, dependency repositories and dependency management in `build.gradle`.
  Reuse managed versions and existing definitions instead of introducing a separate catalog or duplicating versions.
- Preserve compatibility with Gradle's configuration cache. Put execution behavior in typed tasks, declare their
  inputs and outputs, and never access `Project` or project extensions while a task executes.

## Formatting

- Separate complete logical actions with blank lines. Keep the statements that perform one action together: creating
  an entry, setting its fields, and saving it form one group. Start a new group for the next entry or independent action.
  Apply this in production code and test fixtures; do not split a cohesive action merely because it uses different operations.
- Leave a blank line after a guard block before the normal path, and before a final return or terminal throw that
  follows a completed block of work. Apply the same grouping inside lambdas and try blocks; keep closely related
  assignments together.
- Separate each form field's declaration and binding from the next field with a blank line. Also separate
  initialization, form assembly, layout configuration, and save handling.
- Format fluent binding chains with one call per line and consistent continuation indentation. For other fluent
  chains and streams, keep short expressions on one line; otherwise put each operation on its own line and keep
  closing parentheses with the code they close, except for the multiline argument lists required below.
- For method and constructor calls with three or more arguments, including record constructors, put each argument
  on its own indented line after the opening `(` and the closing `)` on its own line aligned with the call.
  Apply this even when the call fits on one line. Keep nested streams and ternaries readable with their own
  line breaks and indentation. Declaration formatting is covered separately below.
- Keep lines under 200 characters.
- In multiline method signatures, keep the first parameter beside the method name and align subsequent parameters
  beneath it, one per line. Keep short parameter annotations beside their parameter.
- Treat the line limit as a ceiling, not a wrapping target. Expand compound conditions with several independent
  checks onto separate lines, with continuation `&&` or `||` at the start of each line. For a long ternary, put `?`
  and `:` branches on separate lines. Expand dense nested calls with one argument per line and indentation for each
  nesting level; closing parentheses may occupy their own line when that makes the nesting clearer.
- Format records with each component on its own line and annotations on separate lines above it. Separate components
  with blank lines when components have Jakarta annotations, including `@Nullable` and validation constraints;
  otherwise use consecutive lines.
  Put `) {` on its own line aligned with the record declaration. Leave no blank line inside an empty record body.
- In Java files, leave one blank line inside the outer type before its final closing brace, except for empty records.
  End the file with a single terminating newline after that brace, without an extra blank line at EOF.

## Java

- Use `var` for local variables. Keep fields, parameters, and return types explicit.
- Name an unused lambda or catch parameter `_`.
- Add a short reason beside every warning suppression, such as `// Used by Jakarta validation`.
- Annotate intentionally nullable parameters with `@Nullable`, including private helpers. Keep the contract visible
  where the value is consumed.
- Name boolean parameters as readable predicates, such as `shouldIncludeNotes`, rather than an ambiguous action
  such as `include`.
- Keep the domain context needed to understand method and type names, without repeating context already clear from
  the owning type. Preserve meaningful action subjects and type purposes; prefer `submitQuest` over `submit` and
  `AdventureEditDialog` over `AdventureDialog`. Repository lookup naming follows the jOOQ guidance below.
- For new types, choose suffixes by their established role: `Setting` for settings stored in the database, `Properties` for
  `@ConfigurationProperties`, `Configuration` for Spring setup, `Service` for capability logic, `Api` for HTTP
  controllers, `Repository` for persistence, `Command` for operation inputs, `Client` for external integrations,
  `Mapper` for object mapping, `Validator` for validation, `Scheduler` for scheduled work dispatch, and `Type` for category enums.
- Use `Event` for notifications, `Listener` for event consumers, `View` for navigable screens, `Dialog` for modal
  interactions, `Component` for reusable UI elements, `Layout` for UI arrangement, and `Impl` for interface implementations.
- Prefer expressive method, type, and variable names over comments or Javadoc explaining what the code does.
  Reserve comments for reasons or constraints that naming cannot clearly convey.
- Name variables for what their values represent, including units where relevant. A reader should not need to inspect
  the assignment to understand the name; prefer `receivedByteCount` over `received`.
- Prefer the direct standard API over a hand-built equivalent, such as `Stream.of` instead of a throwaway list and
  `Comparator.comparing` instead of a comparison lambda.
- When you discover a deprecated API, stop and ask the user how to proceed. Recommend its documented replacement.
- Use `BigDecimal` for money and other exact decimal values; `double` and `float` are rare exceptions. Define scale
  and rounding at the business boundary that owns the decision.
- Handle multiple enum cases exhaustively with no `default`. Write explicit throwing branches for unsupported cases.
  Use direct equality for a single comparison.
- Model closed sets of business values with enums or typed variants, not strings or dispatch that relies on strings. Reuse
  existing domain and generated types instead of defining parallel representations.
- Keep helpers as instance methods. Use `static` only for constants, factories, or behavior that belongs to the class
  rather than an instance.
- Extract substantial phases that form a complete operation into descriptively
  named private helpers even when used only once. Keep the caller focused on the sequence of operations and exception translation;
  keep the loop, filtering, and completion rules together in the helper. Put narrow warning suppressions on the
  helper that needs them.
- Prefer guard clauses and early `continue`, `return`, or `throw` for missing data and exceptional cases so the normal
  path stays flat, rather than nesting the main work inside positive checks.
- Model fixed data shapes with records or classes. Deserialize known JSON and XML into types instead of traversing
  trees by string keys. Do not wrap a primitive or collection unless the wrapper enforces a real domain rule.
- Use Lombok for boilerplate in data classes: selected `@Getter` or `@Setter`, `@Data` when all of it fits, `@Builder` for
  many or optional fields, `@Accessors(chain = true)` for fluent mutable data. Never `@Data` on services or
  classes with substantial behavior.
- Reuse the mapping a capability already owns instead of writing a parallel one.
- Import types at the top of the file. Never use a fully qualified name inline; an unimported type fails to compile,
  an inline qualified name does not.
- Use Apache Commons Lang for string operations: `StringUtils` for blank and empty checks, `Strings.CS` or
  `Strings.CI` for comparisons. Do not write custom null checks or comparisons.
- Do not silently clamp invalid values or invent defaults inside a method.
- Handle nullable boxed values, including query results, before unboxing according to what null means. Do not
  suppress the warning or invent a fallback.
- Catch an exception only when the current layer can recover or translate it. Preserve the cause; let central handling
  deal with unexpected failures.
- Use try-with-resources for any `AutoCloseable` that fits a block, never manual `finally` cleanup.
- No methods that only forward the same parameters to another method, except in rare, explicitly
  justified cases.

## Spring

- Inject dependencies through final fields and Lombok `@RequiredArgsConstructor`, rather than writing constructors manually.
- Name an injected field after its full type, such as `AdventureRepository adventureRepository`. For a
  generic wrapper, name the wrapped type followed by the wrapper, such as
  `Supplier<QuestRepository> questRepositorySupplier`. For a collection, use the plural of the
  element type, such as `List<Quest> quests`. The sole exception is `DSLContext`,
  which is always named `db`.
- Keep endpoints limited to transport concerns: validate input, call a service, and map the response.
- Keep business decisions and orchestration in the owning capability.
- For service mutations, use commands tailored to the operation, containing only accepted inputs. Apply Jakarta
  constraints to fields and validate commands at the service boundary with `@Valid`.
- Use boxed `Boolean` for boolean fields in save commands. For required choices, use `@NotNull` and have
  each caller supply the value explicitly. Map the stored value on edit so a missing mapping fails validation.
- Prefer Jakarta Bean Validation for declarative request and value constraints. Keep validation that depends on state,
  spans records, or checks permissions and workflows in the owning capability service, rather than database routines or triggers.
- Give Jakarta constraints a short, actionable custom message when the user can affect the value. Use the default
  message for values supplied by the system, such as internal command objects, loaded records, and download paths.
  Do not duplicate the same rule across layers.
- Map persistence records to commands explicitly through a named factory such as `UpdateAdventureCommand.from(record)`
  or an existing explicit mapper. Do not map commands by matching property names.
- Limit the database to structural persistence integrity such as primary keys, foreign keys, uniqueness, and indexes.
- Keep transaction boundaries in services. Mark database read flows read-only, keep write transactions short, and do not
  hold a transaction open during an external call.
- Treat status codes, JSON fields, null handling, and defaults as part of the API contract. Use typed request and
  response objects.
- Use `@ConfigurationProperties` for grouped settings. Use `@Value` only for isolated properties.
- Use boxed types for settings when missing values must remain visible as null.
- Keep initialization of persistent defaults in a dedicated setup class, outside service startup listeners,
  field initializers and constructors.

## Bookkeeper UI

- Use meaningful business details in displayed labels. Usually name or a combination of fields. Omit internal database IDs.
  Tables and dedicated ID fields may still show them where useful.
- Before creating UI components or styles, look for existing implementations and reuse them where they fit.
- For grid cells, prefer value providers or `TextRenderer` for plain text and reusable Lit-backed renderers for richer
  content. Keep `ComponentRenderer` where the required server-side component behavior cannot be preserved otherwise.
- Reuse existing grid renderers where possible. Put reusable renderers in separate classes.
- Rendering optimizations must preserve the content and interactions users already have, including inline media,
  downloads, keyboard access and permissions. Reducing functionality requires an explicit product decision.
- Keep per-cell rendering focused on presentation. Fetch supporting data in batches outside renderer callbacks where
  possible, and use Vaadin's existing state and lifecycle mechanisms instead of duplicating them.
- When a component needs more than two inline style properties, prefer a CSS class. Keep feature-specific styles
  local; use the shared theme when the style serves a reusable UI pattern.
- Keep Vaadin components local to the method that builds them unless later operations need direct access. Retain
  component fields only for that ongoing responsibility; do not introduce holder classes merely to relocate fields.
- Show progress dialogs only for operations expected to take at least 5 seconds. Run shorter
  operations in the background without progress popups; keep affected controls disabled where needed.
- Use `FormLayout` for forms. Create and configure the layout near the start, then add each field alongside its
  declaration and binding rather than collecting everything in one large constructor or `add` call at the end.
- Default form responsive steps to `new FormLayout.ResponsiveStep("0", 1)` and
  `new FormLayout.ResponsiveStep("400px", 2)`, unless the form specifically needs a different layout.
- Default create/edit form dialogs to `setWidth("21cm")` and `setMaxWidth("95vw")`. Simple prompts such as
  text input and confirmation dialogs retain their own sizing.
- Default grids to ordering by ID only, ascending or descending according to the context. Use another default ordering
  only when the workflow specifically needs it.
- Use a grid view for record management, with a top Create action and row action columns for Edit
  and Void where supported. Create and Edit share a save dialog; Void uses a text input dialog to collect the reason.
  Keep the listing out of the form dialog and refresh the grid after successful mutations.
- Put substantial edit forms, bindings, validation, and save handling in dedicated dialog classes. Calling views
  should open the dialog and handle completion.
- After validating a bound form, use `binder.getBean()` directly when the save operation prevents further editing.
  Capture the bean before starting background work; do not copy every field into a second command unless concurrent
  mutation actually requires a snapshot.
- Check shared component lifecycle behavior before adding completion, closing, or refresh handling. Keep ownership
  clear: completing a child dialog does not automatically complete its parent.
- In reusable components with multiple modes create only the components needed for the selected mode.
  When the mode is known at construction, do not build other modes' controls just to hide them.
- Use visibility changes for UI that actually changes during use.

## Spring infrastructure

- Prefer straightforward blocking code and reuse available executors, preserving context propagation. Introduce a dedicated executor only for an explicit concurrency or resource limit. Virtual threads do
  not replace pools, timeouts, or backpressure.
- Use Spring scheduling instead of custom timer threads. Put `@Scheduled` methods in dedicated `*Scheduler` classes,
  not services. Schedulers fetch pending work and dispatch it to services; services own the business operations.
  Share the same business flow with manual execution, state the business timezone, and make execution safe for
  duplicate or multi-instance invocation.
- Use retry support compatible with the installed Spring version instead of hand-written retry loops.
  Retry only identified transient failures on idempotent operations with an explicit bounded policy;
  keep durable business attempts visible in their owning workflow.
- Do not cache by default. When a measured need justifies caching, use Spring Cache with an explicit lifetime,
  invalidation rule, and a model for consistency across application instances. A cache is never authoritative business or integration
  state.

## File storage

- Delete the database association before attempting to delete the file from storage. Prefer an orphaned file
  over a database reference to a deleted file. Do not introduce recovery infrastructure unless explicitly requested.

## Logging

- At the final boundary that handles an exception, always log the error message and full stack trace, including the
  underlying cause. Pass the exception to the logger; never replace diagnostic details with only a generic message.
- Log important business actions once when they start, with useful identifiers and counts, without logging
  credentials or sensitive values. Do not add a matching success/completion log that merely says the action finished.
  Do not duplicate audit trails with routine persistence logs.
- For actions that take a long time, log periodic aggregate progress at a bounded interval. Do not log each row, item, or
  individual step, and do not repeat the same action log across layers.

## jOOQ

- Use generated tables, fields, records, and enums. Do not guess schema names or use string identifiers when generated
  types exist.
- Use generated record setters such as `record.setNotes(value)` instead of `record.set(ADVENTURE.NOTES, value)`
  whenever a typed setter exists. Replace legacy generic assignments in the code being changed, preserving values,
  null handling, and persistence behavior. Use generic `.set(...)` only for APIs without a suitable typed setter, such
  as SQL query builders or dynamic field assignments.
- Refer to generated jOOQ tables directly. Do not alias them or assign them to variables unless necessary for the query.
- Prefer Java enums mapped through jOOQ `enumConverter` forced types,
  over native PostgreSQL enums.
- Repositories should return one POJO type and operate on one record type. That scope supplies the entity context,
  so omit the entity's name from routine lookups: use `getById` and `findByIds`. Make restricted listings explicit,
  such as `findAllNonVoided` rather than `findAll`, and avoid jOOQ operation names.
- Use `fetchOptional` or `fetchOptionalInto` when zero or one row is valid, and `fetchSingle` or `fetchSingleInto` when
  exactly one is required. Investigate every discovered `fetchOne` or derivative, including existing code. Retain a
  nullable result only when callers genuinely depend on that contract, and annotate the method with `@Nullable`;
  otherwise use an optional result or require exactly one row.
- Treat predicates, joins, ordering, grouping, distinctness, pagination, and uniqueness as behavior.
- Compose dynamic predicates as `Condition` values, assigning the result of each `and` or `or`, then pass the
  completed condition to the query. Do not rely on query-step mutation to retain discarded predicate changes.
  Fix this pattern when encountered in code being changed.
- Keep checks that enforce a repository lookup's result contract inside the repository. Callers should not repeat
  checks for missing records or incomplete results. Preserve intentionally partial lookup contracts.
- Use bound values. Never concatenate request data into SQL.
- Avoid N+1 access and unbounded reads. Consider the supporting index for production query paths.
- Never edit generated sources. Start schema changes with a Flyway migration.
- Define new services and repositories as interfaces with separate `*Impl` implementations. Inject the interface into callers.
- Use generated POJOs or query projections at repository boundaries. Keep mutable jOOQ records inside repository
  implementations.
- Repositories expose one `save` method rather than separate create, update, and upsert methods. Accept a POJO and
  return the saved POJO when callers need generated values. Separate operations require extraordinary justification.
- Repositories may depend only on `DSLContext db`. A class needing another bean is a service and belongs
  in the owning capability.
- Services may expose save operations only when they add business logic such as validation or orchestration. Delegate
  persistence to the repository's save method instead of implementing inserts or updates in the service.

## Tests

- Write all new tests in Java using JUnit Jupiter.
- Test business behavior at the narrowest useful boundary. Use service tests when orchestration is the behavior.
  Cover edge cases, error handling, and unexpected input with realistic data, not only the happy path.
- Exercise the real subject through the entry point its callers or users use, with normal construction and lifecycle.
  Do not invoke private helpers through reflection or bypass initialization with a mock of the subject just to make
  it testable. A private refactor that preserves behavior should not break the test.
- Mock collaborators only when their behavior is outside the claim being tested. When the risk lies in database or
  framework behavior, exercise that behavior rather than scripting the expected result. If a meaningful automated
  test is impractical, report the verification gap instead of adding an artificial test for coverage.
- Repositories should almost never have dedicated tests. Test only complex query logic where database behavior itself
  is the risk, and use PostgreSQL rather than mocking jOOQ.
- Reuse `AbstractDatabaseIntegrationTest` and its PostgreSQL container for database tests. Isolate each test's
  data and do not assume a clean database.
- Use a controllable clock for time-dependent behavior. Advance time in tests without sleeping. Restore any
  shared clock after each test and avoid running tests that change it concurrently. A fixed Java clock does
  not change PostgreSQL's clock. Pass controlled timestamps into queries when database time matters.
- Use the application's configured time zone instead of hard-coded offsets. Use an external system's documented
  zone at its integration boundary. Compare stored timestamps by instant so tests also pass in UTC.

- Assert observable behavior and typed contracts, not log wording, comments, or configuration prose. Assert the
  condition by name, such as `assertNull` rather than `assertEquals(null, value)`. Do not declare `throws` for an
  exception the test cannot throw.
- Pin the exact payload sent to an external system; its shape is a contract we do not control and a library or
  annotation change can alter it silently.
- Make reusable fixtures for common data shapes instead of duplicating setup.
