# File Transfer Validator

A Java-based application for verifying file transfer integrity using SHA-256 checksums.

## Overview

File Transfer Validator compares files between source and destination directories to identify missing files, unexpected files, and content mismatches.

It uses recursive directory scanning, file size comparison, and SHA-256 hashing to verify that files have been transferred correctly.

## Features

- SHA-256 checksum-based integrity verification
- Recursive directory scanning
- File size comparison
- Missing file detection
- Extra file detection
- Content mismatch detection
- Buffered file reading for memory efficiency
- Error handling and validation reports
- Exit codes for automation workflows

## Technology Stack

- Java
- Java NIO
- SHA-256
- Java Collections
- Buffered I/O

## Project Structure

```text
file-transfer-validator/
├── src/
│   └── FileValidator.java
├── test_src/
├── test_dest/
├── out/
├── README.md
└── .gitignore
```

## Requirements

- JDK 8 or later
- Command Prompt or terminal

## Installation and Execution

Clone the repository:

```bash
git clone https://github.com/thapaswinieeshareddy/file-transfer-validator.git
cd file-transfer-validator
```

Compile:

```bash
javac -d out src/FileValidator.java
```

Run:

```bash
java -cp out FileValidator test_src test_dest
```

## Validation Results

| Status | Description |
|---|---|
| VALID | File contents match |
| MISSING | File is absent from destination |
| MISMATCH | File size or checksum differs |
| EXTRA | Unexpected destination file |
| ERROR | File could not be read |

## How It Works

1. Accepts source and destination directory paths.
2. Validates directory accessibility.
3. Recursively scans both directories.
4. Compares relative file paths.
5. Checks file sizes.
6. Calculates SHA-256 checksums.
7. Generates a validation report.

## Exit Codes

- `0` – Validation successful.
- `1` – File discrepancies detected.
- `2` – Invalid arguments or fatal error.

## Limitations

- Validates files after transfer; it does not perform the transfer itself.
- Symbolic links are unsupported.
- File timestamps and permissions are not compared.

## Future Improvements

- JUnit automated testing
- Parallel checksum processing
- Exportable validation reports
- Progress indicators

## Author

**Thapaswini Eesha Reddy**

GitHub: [thapaswinieeshareddy](https://github.com/thapaswinieeshareddy)
