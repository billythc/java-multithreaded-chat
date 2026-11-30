# Java Multithreaded Chat

Academic Java project developed during Computer Science studies by Williams William Ikpe. Prepared for portfolio publication.

## Requirements

- JDK 21 (compilation verified with this version)
- Terminal with Bash or Zsh

## OnlineChatApplication

TCP chat server with per-client handlers and message broadcasting.

From the repository root:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out ChatServer
```

Keep the server running and open another terminal in the repository. Run `java -cp out ChatClient`. Repeat for additional clients. Uses localhost port 6000. This is a learning demo, not an authenticated or encrypted messaging service.

## Verification

Source compilation was checked using JDK 21. No automated test suite is included.
