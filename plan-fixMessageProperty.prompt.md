## Plan: Fix message property resolution

TL;DR - The app returns the default because the property key isn't found at runtime. I will outline two safe fix options: (A) use the local `demo.message` property, or (B) run and debug the config-server so `config.demo.message` is loaded. I will only apply changes after you pick an option.

**Steps**
1. Confirm which option you want: Option A (local property) or Option B (config-server). (*alignment; blocks execution*)
2. Option A — Change controller to local `demo.message`:
   - Edit `demo/src/main/java/com/example/demo/MessageController.java` to use `@Value("${demo.message:default-message}")`.
   - Rebuild and run the demo module.
   - Verify `/message` returns the expected text from `demo/src/main/resources/application.properties`.
3. Option B — Use config-server `config.demo.message`:
   - Start `config-server` first (`d:\demo\config-server` `./mvnw.cmd spring-boot:run`).
   - Verify `http://localhost:8888/demo/default` returns config containing `config.demo.message`.
   - Start `demo` and check logs for successful config import and property source.
   - If import fails, inspect `config-server` logs and `config/demo.properties` for the correct key `config.demo.message`.
4. Capture and fix errors:
   - Common error: "Failed to fetch remote config" -> fix by starting config server or correcting URL.
   - Common error: wrong key name -> update either the property key or controller annotation.
   - Common error: optional import silently ignored -> remove `optional:` prefix or ensure server is up.
5. Verification:
   - `curl http://localhost:8080/message` returns the expected string.
   - Demo logs show loaded property source (remote or local).

**Files potentially modified (only after you approve)**
- `demo/src/main/java/com/example/demo/MessageController.java` — change property key if Option A chosen.
- `config-server/config/demo.properties` — confirm `config.demo.message` exists for Option B.

**Verification commands**
- Start config server:
```powershell
cd d:\demo\config-server
.\mvnw.cmd spring-boot:run
```
- Check config endpoint:
```powershell
curl http://localhost:8888/demo/default
```
- Start demo:
```powershell
cd d:\demo\demo
.\mvnw.cmd spring-boot:run
```
- Test message endpoint:
```powershell
curl http://localhost:8080/message
```

**Decisions & Assumptions**
- I will not modify files or run commands until you pick Option A or B and confirm I can run processes in your workspace.
- You previously asked to exclude specific files; ensure none of the needed files are excluded.

**Next step for you**
- Reply with Option A or Option B and whether I should apply changes and run the apps now.
