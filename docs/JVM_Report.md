# JVM Report — MediTrack

## 1. Overview: Write Once, Run Anywhere

Java source code (`.java`) is compiled by `javac` into **bytecode** (`.class` files). This bytecode is platform-independent. The JVM on each target operating system translates bytecode into native machine instructions at runtime — this is the foundation of Java's "Write Once, Run Anywhere" promise.

```
Source (.java)  →  javac  →  Bytecode (.class)  →  JVM  →  Native OS Instructions
```

---

## 2. JVM Architecture

### 2.1 Class Loader Subsystem

The ClassLoader loads `.class` files into memory on demand. It operates in three layers:

| Layer | Responsibility |
|---|---|
| Bootstrap ClassLoader | Loads core Java classes (`java.lang`, `java.util`, etc.) from the JDK |
| Extension ClassLoader | Loads classes from `$JAVA_HOME/lib/ext` |
| Application ClassLoader | Loads classes from the application's classpath (our `out/` directory) |

Loading follows **delegation**: each loader first asks its parent. Only if the parent cannot find the class does the child attempt to load it.

### 2.2 Runtime Data Areas

| Area | Per | Description |
|---|---|---|
| **Method Area** | JVM | Stores class metadata, static fields, and bytecode of methods |
| **Heap** | JVM | All object instances and arrays live here; garbage collected |
| **Stack** | Thread | Each thread has its own stack of frames (one per method call), holding local variables and the operand stack |
| **PC Register** | Thread | Holds the address of the current bytecode instruction being executed |
| **Native Method Stack** | Thread | Supports native (JNI) method calls |

In MediTrack: every `new Patient(...)` allocates on the **Heap**. Local variables inside service methods live on the **Stack**. The `static TAX_RATE` in `Constants` resides in the **Method Area**.

### 2.3 Execution Engine

The execution engine reads bytecode instructions and executes them:

- **Interpreter**: Reads and executes bytecode one instruction at a time. Fast startup, but slower for repeated code.
- **JIT Compiler (Just-In-Time)**: Detects "hot" methods (frequently called) and compiles them to native machine code at runtime. Subsequent calls execute the compiled native code directly — much faster.
- **Garbage Collector**: Reclaims heap memory from objects no longer referenced.

### 2.4 JIT Compiler vs Interpreter

| | Interpreter | JIT Compiler |
|---|---|---|
| Execution | One bytecode at a time | Compiles entire method to native code |
| Speed | Slower (repeated work) | Faster after warm-up |
| Startup | Fast | Small delay for compilation |
| Best for | Short scripts, one-off runs | Long-running server applications |

The HotSpot JVM (used by OpenJDK) uses a tiered approach: interpreted → C1 (client) compiler → C2 (server) compiler, optimizing progressively as code runs more.

### 2.5 JVM in MediTrack

| MediTrack Feature | JVM Concept |
|---|---|
| `static TAX_RATE` in `Constants` | Stored in Method Area; static block fires at class load |
| `IdGenerator` Singleton | Single object on the Heap; Class object in Method Area |
| `DataStore<T>` collections | ArrayList/HashMap instances on the Heap |
| `TestRunner.main()` call stack | New Stack Frame pushed per method call |
| `Patient.clone()` | New object allocated on the Heap |

---

## 3. Garbage Collection

Objects become eligible for GC when no live references point to them. The GC runs in the background and is not triggered manually in standard Java. In MediTrack, cancelled appointments or removed patients eventually become eligible for collection once removed from `DataStore`.

---

## References

- Oracle JVM Spec: https://docs.oracle.com/javase/specs/jvms/se17/html/
- OpenJDK HotSpot architecture: https://openjdk.org/groups/hotspot/
