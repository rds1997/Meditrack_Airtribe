# Setup Instructions — MediTrack

## Prerequisites

| Tool | Version | Download |
|---|---|---|
| Java JDK | 17 or later | https://adoptium.net |
| Git | Any recent | https://git-scm.com |

---

## Step 1 — Install JDK

1. Download **Eclipse Temurin JDK 17** (or later) from https://adoptium.net.
2. Run the installer. On macOS/Linux you can also use `brew install temurin` or `sdk install java`.
3. Verify:

```bash
java -version
# Expected: openjdk version "17.x.x" ...

javac -version
# Expected: javac 17.x.x
```

> **Screenshot placeholder**: Insert screenshot of terminal showing `java -version` output.

---

## Step 2 — Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/MediTrack.git
cd MediTrack
```

---

## Step 3 — Compile

```bash
# Create output directory
mkdir -p out

# Collect all Java source files and compile
find src -name "*.java" > sources.txt
javac -d out @sources.txt
```

On Windows (PowerShell):

```powershell
New-Item -ItemType Directory -Force out
Get-ChildItem -Recurse -Filter "*.java" src | ForEach-Object { $_.FullName } | Out-File sources.txt
javac -d out "@sources.txt"
```

> **Screenshot placeholder**: Insert screenshot of successful `javac` compilation.

---

## Step 4 — Run the Application

```bash
# Standard start
java -cp out com.airtribe.meditrack.Main

# Start with CSV data pre-loaded
java -cp out com.airtribe.meditrack.Main --loadData
```

> **Screenshot placeholder**: Insert screenshot of the main menu appearing in terminal.

---

## Step 5 — Run Tests

```bash
java -cp out com.airtribe.meditrack.test.TestRunner
```

Expected output ends with:
```
=== Results: N passed, 0 failed ===
```

---

## Directory Structure After Compilation

```
MediTrack/
├── out/                   ← compiled .class files
│   └── com/airtribe/meditrack/...
├── data/                  ← created automatically on first CSV save
│   ├── patients.csv
│   └── doctors.csv
├── src/
├── docs/
└── README.md
```

---

## IDE Setup (Optional)

**IntelliJ IDEA**:
1. File → Open → select the `MediTrack` root folder.
2. Mark `src/main/java` as Sources Root (right-click → Mark Directory As).
3. Run `Main` directly from the IDE.

**VS Code**:
1. Install the "Extension Pack for Java".
2. Open the `MediTrack` folder.
3. The Java extension will auto-detect sources.
