# Practical MCQ Quiz - When to Use What

This version is designed to train implementation judgment: where a pattern belongs, when to use it, and what problem it solves. Every question is followed immediately by the answer and a short reason.

---

## Spring Boot and API Design

1) You need an endpoint that returns JSON directly from a controller. What should you use?

- A) `@Controller`
- B) `@RestController`
- C) `@Repository`
- D) `@Configuration`

Answer: B) `@RestController` — it is the right choice when the controller is meant to serve JSON responses.

2) You want a clean endpoint response that can carry status code, headers, and body. What should you return?

- A) `String`
- B) `void`
- C) `ResponseEntity<T>`
- D) `ObjectMapper`

Answer: C) `ResponseEntity<T>` — use it when the HTTP status and headers matter.

3) You are creating a resource through POST. Which status should you return most of the time?

- A) 200 OK
- B) 201 Created
- C) 204 No Content
- D) 302 Found

Answer: B) 201 Created — creation should be explicit and standard.

4) You are deleting a resource and do not need to return a body. Which status is best?

- A) 200 OK
- B) 201 Created
- C) 204 No Content
- D) 409 Conflict

Answer: C) 204 No Content — the delete succeeded and there is no response body.

5) You need to update only one field, such as invoice status. Which HTTP method fits best?

- A) GET
- B) PUT
- C) PATCH
- D) POST

Answer: C) PATCH — use it for partial updates.

6) When should you use `@Valid` on a request body?

- A) When you want validation rules on the DTO to run before the service layer
- B) When you want to skip validation
- C) When you want to encrypt the body
- D) When you want to cache the request

Answer: A) Use `@Valid` when input must be checked early and rejected before business logic runs.

7) You need to pass `status=OVERDUE` in the URL. Which annotation should read that value?

- A) `@PathVariable`
- B) `@RequestParam`
- C) `@RequestBody`
- D) `@Header`

Answer: B) `@RequestParam` — it reads query string values.

8) You need to read `/customers/12`. Which annotation should capture `12`?

- A) `@PathVariable`
- B) `@RequestParam`
- C) `@Valid`
- D) `@RequestBody`

Answer: A) `@PathVariable` — it binds URL path segments.

9) Why should controllers stay thin?

- A) Because they should hold all business rules
- B) Because business rules are easier to test and reuse in the service layer
- C) Because they should directly call the database
- D) Because they should avoid DTOs

Answer: B) Keep controllers thin so services own the logic.

10) When should you use `Page<T>` instead of `List<T>`?

- A) When you need pagination metadata like total pages and total elements
- B) When you need binary output
- C) When you need to sort only one item
- D) When you want a POST response

Answer: A) Use `Page<T>` for large result sets and UI pagination.

---

## Security and Authentication

11) You are building a REST API that uses JWT. What session policy should you usually choose?

- A) `ALWAYS`
- B) `IF_REQUIRED`
- C) `STATELESS`
- D) `NEVER`

Answer: C) `STATELESS` — each request should carry its own authentication context.

12) You need the backend to accept tokens in the `Authorization` header. What should happen first in the request chain?

- A) The JWT filter should run before Spring’s default username/password filter
- B) The controller should validate the token manually
- C) The database should verify the header
- D) The frontend should skip the header

Answer: A) Put the JWT filter early so the security context is available before authorization checks.

13) When should you use `BCryptPasswordEncoder`?

- A) When you need to store passwords safely
- B) When you need to sign JWTs
- C) When you need to encrypt HTTP responses
- D) When you need to compress JSON

Answer: A) Use BCrypt for password hashing and salting.

14) A login fails because the username or password is wrong. What status should the API return?

- A) 400
- B) 401
- C) 403
- D) 500

Answer: B) 401 Unauthorized — credentials are missing or invalid.

15) A user is logged in but not allowed to perform an action. What status should be returned?

- A) 401
- B) 403
- C) 404
- D) 201

Answer: B) 403 Forbidden — the user is known, but the action is not allowed.

16) You need to allow the frontend running on localhost to call the backend in development. What should you configure?

- A) CORS allowed origins and methods
- B) Entity mappings
- C) Database indexes
- D) JWT expiration only

Answer: A) Configure CORS so the browser allows the cross-origin request.

17) Why is `Authorization: Bearer <token>` used instead of sending the token in the body for protected requests?

- A) Because it is the standard header for bearer token auth
- B) Because bodies cannot contain JSON
- C) Because it disables validation
- D) Because it is required only for GET requests

Answer: A) Bearer tokens belong in the Authorization header.

---

## Persistence and JPA

18) You want to model invoices belonging to one customer. Which relation fits?

- A) `@ManyToMany`
- B) `@OneToOne`
- C) `@ManyToOne`
- D) `@ElementCollection`

Answer: C) `@ManyToOne` — many invoices can belong to one customer.

19) You want a customer to own many invoices and remove orphan invoices automatically. What should you use?

- A) `cascade = CascadeType.ALL` and `orphanRemoval = true`
- B) `@Transient`
- C) `FetchType.EAGER`
- D) `@MappedSuperclass`

Answer: A) Use cascading and orphan removal when the parent truly owns the children.

20) You need a field to be written once at insert time and never updated. What annotation pattern helps?

- A) `@Column(updatable = false)` plus a lifecycle method like `@PrePersist`
- B) `@Transient`
- C) `@OneToOne`
- D) `@RequestParam`

Answer: A) Mark it non-updatable and initialize it before insert.

21) Why is `@PrePersist` useful on timestamps or default values?

- A) It runs before insert and lets you initialize values consistently
- B) It runs after delete
- C) It validates the controller request
- D) It generates API docs

Answer: A) It is a simple place to set creation timestamps and defaults.

22) When should you use `FetchType.LAZY`?

- A) When the relationship is large or expensive and you do not always need it
- B) When you want every relation loaded immediately
- C) When you want to replace DTOs
- D) When you want to disable JPA

Answer: A) Lazy loading helps avoid unnecessary database work.

23) You need to prevent duplicate invoice numbers. What database-level idea should support that?

- A) A unique constraint
- B) A view
- C) A stored procedure only
- D) A DTO

Answer: A) A unique constraint protects the data even if application code fails.

24) You want to keep payment history tied to an invoice and remove it when the invoice is deleted. What relationship pattern should you use?

- A) Parent-child with cascade and orphan removal
- B) Separate unrelated entities
- C) `@Embedded`
- D) DTO mapping only

Answer: A) Use a parent-child relationship when the child has no meaning without the parent.

25) Why is `@Enumerated(EnumType.STRING)` usually better than ordinal storage for status fields?

- A) It stores readable names and is safer when enum order changes
- B) It makes queries impossible
- C) It removes the need for tables
- D) It encrypts the column

Answer: A) String storage is more stable and easier to debug.

---

## Transactions and Business Rules

26) Where should payment balance checks be performed?

- A) In the controller only
- B) In the service layer inside a transaction
- C) In the frontend only
- D) In the DTO constructor

Answer: B) Business checks belong in the service layer, ideally inside a transaction.

27) A payment amount is larger than the remaining invoice balance. What should the service do?

- A) Accept it and fix later
- B) Reject it as an overpayment
- C) Create a new invoice automatically
- D) Ignore the extra amount

Answer: B) Reject overpayments to keep the ledger accurate.

28) You need to create a payment and update the invoice balance together. What should wrap both operations?

- A) A controller method
- B) A transaction
- C) A DTO mapper
- D) A Swagger annotation

Answer: B) Use a transaction so both updates succeed or fail together.

29) Two users pay the same invoice at the same time. What risk are you trying to prevent?

- A) Race condition and inconsistent remaining balance
- B) Faster response time
- C) Better UI rendering
- D) More Swagger docs

Answer: A) Concurrent updates can corrupt financial state if not controlled.

30) What can help protect against lost updates on an invoice entity?

- A) `@Version` optimistic locking
- B) `@Deprecated`
- C) `@Builder`
- D) `@RequestMapping`

Answer: A) Optimistic locking is a common fix for concurrent update problems.

31) When should you use `@Transactional`?

- A) For a business flow that changes multiple related records and should act atomically
- B) For controller-only rendering
- C) For DTO fields
- D) For static assets

Answer: A) Use it when several database actions must behave as one unit.

32) Why should a customer with unpaid invoices not be deleted?

- A) Because the app is slower otherwise
- B) To protect audit history and data integrity
- C) Because DELETE is not supported by Spring
- D) Because invoices cannot be linked to customers

Answer: B) Financial history must remain traceable.

---

## Error Handling and API Contracts

33) A DTO fails validation. What is the correct kind of response?

- A) 200 OK
- B) 400 Bad Request
- C) 201 Created
- D) 204 No Content

Answer: B) Return 400 when the client sent invalid input.

34) A requested customer does not exist. What should the API return?

- A) 404 Not Found
- B) 401 Unauthorized
- C) 409 Conflict
- D) 500 Internal Server Error

Answer: A) Use 404 for missing resources.

35) Why centralize exception handling with something like `@ControllerAdvice`?

- A) To make every controller repeat the same try/catch code
- B) To keep error responses consistent across the app
- C) To skip validation
- D) To replace services

Answer: B) Central handling avoids duplication and keeps API errors predictable.

36) When should you use 409 Conflict?

- A) When the client sends invalid JSON
- B) When a request breaks a business rule like duplicate username or illegal delete state
- C) When the server is down
- D) When the user is logged out

Answer: B) Use 409 when the request conflicts with current state or business rules.

---

## React Frontend and Integration

37) Why does the frontend keep quiz state in `useState`?

- A) To store local UI data and re-render when it changes
- B) To query the database
- C) To write backend routes
- D) To compile code faster

Answer: A) `useState` is for local component state.

38) Why should the quiz app disable answer buttons after the user picks one option?

- A) To avoid multiple answers for the same question and keep state simple
- B) To reduce JSON size
- C) To speed up the backend
- D) To force browser refresh

Answer: A) It prevents accidental double-selection and simplifies scoring logic.

39) Why shuffle questions when the quiz starts?

- A) To make the app slower
- B) To avoid memorizing order and create better practice variety
- C) To reduce validation errors
- D) To replace scoring

Answer: B) Random order improves learning and recall.

40) The frontend calls a protected API and gets 401. What should it usually do?

- A) Keep retrying forever
- B) Send the user to login or prompt re-authentication
- C) Ignore it and render empty data
- D) Delete the backend

Answer: B) 401 usually means the user needs to log in again.

41) When should the frontend show server-side validation messages?

- A) Never
- B) Whenever the backend rejects user input so the user knows what to fix
- C) Only in production logs
- D) Only after a page refresh

Answer: B) Good UX means showing actionable feedback.

---

## Java Fundamentals You Use Here

42) When should you use `map` in a Java Stream pipeline?

- A) When you want to transform each item into another form
- B) When you want to remove all items
- C) When you want to call a controller
- D) When you want to create a transaction

Answer: A) `map` transforms one value into another.

43) When should you use `filter` in a Stream pipeline?

- A) When you want to keep only matching items
- B) When you want to convert DTOs to entities
- C) When you want to write to the database
- D) When you want to sort by default

Answer: A) `filter` narrows a collection to matching values.

44) Why are `equals` and `hashCode` important?

- A) They decide how objects behave in `Set` and `Map`
- B) They start the application
- C) They configure CORS
- D) They create DTOs automatically

Answer: A) Equality and hashing must be correct for collections and lookups.

45) Why are final constructor-injected dependencies useful?

- A) They make the class easier to reason about and test
- B) They make HTTP faster
- C) They remove the need for beans
- D) They skip validation

Answer: A) Constructor injection with final fields is clean and test-friendly.

---

## Testing and Debugging

46) For a service unit test, what should you normally mock?

- A) The service itself
- B) External dependencies like repositories or other services
- C) The entire JVM
- D) The controller annotations

Answer: B) Mock dependencies so you test the service logic in isolation.

47) What is the Arrange-Act-Assert pattern for?

- A) Writing SQL
- B) Writing clear tests
- C) Building REST paths
- D) Encrypting passwords

Answer: B) It gives tests a simple, readable structure.

48) What should you inspect first when an API fails unexpectedly?

- A) Random code style changes
- B) Logs, stack traces, and the exact failing request path
- C) Frontend colors
- D) README spacing

Answer: B) Error details are the fastest path to the real cause.

49) Why run CI on every PR?

- A) To catch regressions before merge
- B) To make merging impossible
- C) To replace code review
- D) To remove tests

Answer: A) CI gives early feedback and protects the main branch.

50) When should you use a global exception handler instead of local try/catch blocks?

- A) When the same kind of error may occur across many controllers
- B) When you need a unique catch block in one place only
- C) When you want to hide all errors
- D) When you are writing HTML

Answer: A) Use a global handler for consistent API-wide error mapping.

---

## Build-It-From-Scratch Questions

51) You need to create a new invoice and assign it to a customer. What steps belong in the service?

- A) Verify customer exists, create invoice, set initial totals/status, and persist it in one transaction
- B) Only update the UI
- C) Skip validation and save directly from the controller
- D) Put all logic in the DTO

Answer: A) Validate the customer, initialize invoice state, and save atomically.

52) You want to return invoice data with payment history to the client. What should you do?

- A) Return entities directly after the session closes
- B) Map entities to response DTOs while relations are still accessible
- C) Delete the payment rows first
- D) Use only `@PathVariable`

Answer: B) Map to DTOs inside the service before leaving the transaction/session boundary.

53) You want a field like `createdAt` to be set automatically on insert. What is the right place?

- A) Frontend form
- B) Entity lifecycle method such as `@PrePersist`
- C) Controller return value
- D) Swagger config

Answer: B) Entity lifecycle hooks are the right fit for persistence defaults.

54) You want to make a delete operation safe for business rules. What should happen before deletion?

- A) Check the business constraints first, then delete only if allowed
- B) Delete first and check later
- C) Ignore invoices
- D) Return 201

Answer: A) Validate the business state before mutating data.

55) You want to add a new endpoint for “overdue invoices only.” What is a good design?

- A) Create a resource-focused GET endpoint like `/invoices/overdue`
- B) Put it in the frontend only
- C) Hide it in a DTO
- D) Use POST for reading data

Answer: A) Make it a clear, resource-oriented GET endpoint.

---

If you want, I can next convert this into:

- a harder interview-style set,
- a coding-challenge set with small implementation tasks,
- or a larger quiz bank formatted for your React quiz app.
