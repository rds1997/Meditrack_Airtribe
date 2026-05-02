# Design Decisions — MediTrack

## 1. Person as Abstract Class, not Interface

`Person` is an abstract class (not an interface) because:
- It holds **shared state** (id, name, age, phone, email) that all subtypes need.
- It provides a partial implementation (`equals`/`hashCode` based on ID, `toString`).
- It declares `generateBill()` as abstract, forcing Doctor and Patient to provide their own billing logic — demonstrating **polymorphism through overriding**.

An interface cannot hold state; abstract class was the right fit here.

## 2. Enums Instead of Strings for Status and Specialization

Using `AppointmentStatus.CONFIRMED` instead of `"confirmed"`:
- Prevents typos at runtime.
- Enables `switch` exhaustiveness checking in modern Java.
- `getDisplayName()` on the enum keeps UI strings separate from code names.

## 3. Immutable BillSummary

`BillSummary` is a snapshot object — it represents a point-in-time billing view for a patient. Making it immutable:
- Eliminates accidental mutation after construction.
- Makes it safe to pass across threads (Bonus: thread safety by design).
- Final class + final fields + no setters = true immutability contract.

## 4. Deep Copy in Patient and Appointment

`Patient` holds a `List<String> medicalHistory`. A shallow clone (default `Object.clone()`) would copy the reference to this list — mutations in the clone would silently corrupt the original. The deep copy (`new ArrayList<>(this.medicalHistory)`) creates a fully independent copy.

`Appointment.clone()` delegates to `patient.clone()` — demonstrating how deep copy must recurse into nested mutable objects.

## 5. Generic DataStore<T>

Rather than having separate `ArrayList<Doctor>` and `ArrayList<Patient>` fields in every service, `DataStore<T>` provides a unified get-by-key + iterable abstraction. This:
- Reduces duplication across services.
- Demonstrates generics and the Comparator interface (`getSorted`).
- Wraps `HashMap` (O(1) lookup) and `ArrayList` (ordered iteration) together.

## 6. Singleton IdGenerator (Eager)

`IdGenerator` uses eager initialization (`private static final IdGenerator INSTANCE = new IdGenerator()`). This is thread-safe without synchronization because the JVM guarantees class initialization is atomic. `AtomicInteger` counters ensure thread-safe ID generation even under concurrency.

## 7. Searchable as a Generic Interface with Default Method

`Searchable<T>` defines `searchByAge` as a `default` method throwing `UnsupportedOperationException`. This allows Doctor (which has no age-based search requirement) to implement `Searchable<Doctor>` without being forced to implement `searchByAge`. Patient's service overrides it with real logic — demonstrating selective interface implementation.

## 8. Separation of Concerns

Services (`DoctorService`, `PatientService`, `AppointmentService`) own business logic and hold `DataStore` instances. Entities are pure data objects with no service references. `Validator` is stateless and centralized. `Main.java` handles only I/O and menu routing. This aligns with the Single Responsibility Principle.

## 9. CSV as Persistence Layer (Bonus A)

CSV was chosen over Java Serialization as the primary persistence format because:
- Human-readable and easy to inspect/edit.
- No `serialVersionUID` drift concerns across refactors.
- `try-with-resources` with `BufferedReader`/`BufferedWriter` demonstrates I/O patterns cleanly.

## 10. Streams Used Only in Analytics

Stream API (`filter`, `mapToDouble`, `groupingBy`) is used in service analytics methods and not in core CRUD paths. This keeps the core logic readable while demonstrating Java 8+ features in appropriate contexts.
