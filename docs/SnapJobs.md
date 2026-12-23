# Snap Jobs Guide

Snap Jobs (`coyote.commons.snap.SnapJob`) provide a lightweight, configuration-driven framework for building and running standalone or scheduled Java jobs without writing command-line boilerplate. Developers focus on implementing job logic while `coyote.BootStrap` and `coyote.commons.snap.JobLoader` handle configuration loading, logging, scheduling, graceful shutdown, and optional HTTP management.

## Table of Contents

- [Core Components](#core-components)
- [Creating a Snap Job](#creating-a-snap-job)
- [Configuring Snap Jobs](#configuring-snap-jobs)
  - [Single Job Configuration](#single-job-configuration)
  - [Class Name Resolution](#class-name-resolution)
  - [Multiple Jobs](#multiple-jobs)
  - [Scheduling and Repeatability](#scheduling-and-repeatability)
  - [Logging Configuration](#logging-configuration)
  - [Integrated HTTP Management Server](#integrated-http-management-server)
- [The `coyote.BootStrap` Loader](#the-coyotebootstrap-loader)
  - [Execution Lifecycle](#execution-lifecycle)
  - [Direct vs. Scheduler Mode](#direct-vs-scheduler-mode)
  - [Configuration Location Resolution](#configuration-location-resolution)
  - [Application Directories and Properties](#application-directories-and-properties)
  - [Command-Line Options](#command-line-options)
  - [Exit Codes](#exit-codes)
- [Running Snap Jobs from the Command Line](#running-snap-jobs-from-the-command-line)
  - [Invoking `coyote.BootStrap` with `java`](#invoking-coyotebootstrap-with-java)
  - [Using the `snap` Launcher Scripts](#using-the-snap-launcher-scripts)
  - [Running Programmatically](#running-programmatically)
- [Related Documentation](#related-documentation)

---

## Core Components

| Class | Role |
| :--- | :--- |
| `coyote.commons.snap.SnapJob` | Core interface (extends `Runnable`) defining the job lifecycle: `configure(Config)`, `start()`, `stop()`, `getName()`/`setName()`, and `setCommandLineArguments(String[])`. |
| `coyote.commons.snap.AbstractSnapJob` | Base implementation providing home/work directory resolution, a `SymbolTable`, operational statistics (`StatBoard`), an `OperationalContext`, and a template-method configuration lifecycle. |
| `coyote.commons.snap.JobLoader` | Dynamically instantiates and configures `SnapJob` instances from a JSON `Config` and wraps them in `ScheduledJob` / `CronJob` runners. |
| `coyote.commons.snap.LoggingConfigurator` | Configures `coyote.commons.log.Log` loggers from the top-level `logging` configuration section. |
| `coyote.BootStrap` | Main command-line entry point that locates and reads configuration, initializes logging, loads jobs, manages single-run or scheduled execution, and optionally starts an HTTP control server. |

### Built-In Snap Jobs

Coyote Commons includes ready-to-use `SnapJob` implementations:

- **`coyote.RtwJob`**: Executes Read-Transform-Write (RTW) data pipelines backed by `TransformEngine` (see [TransformEngine.md](TransformEngine.md)).
- **`coyote.Vault`**: Launches the MiniVault GUI utility from Snap job scripts and waits until the window closes (see [Vault.md](Vault.md)).

---

## Creating a Snap Job

### The `SnapJob` Interface

Every Snap Job implements `coyote.commons.snap.SnapJob`:

```java
public interface SnapJob extends Runnable {
    String APP_WORK = "app.work";

    void configure(Config cfg) throws ConfigurationException;
    void start();
    void stop();
    void setCommandLineArguments(String[] args);
    String getName();
    void setName(String name);
}
```

Any class loaded dynamically by `JobLoader` must also provide a **public no-argument constructor**.

### Extending `AbstractSnapJob`

Most jobs should extend `coyote.commons.snap.AbstractSnapJob` rather than implementing `SnapJob` from scratch.

`AbstractSnapJob.configure(Config)` is `final` and implements the Template Method pattern in the following order:

1. Stores the provided `Config` in the protected `configuration` field (or an empty `Config` if `null`).
2. `determineHomeDirectory()` — Ensures the `app.home` system property is set and normalized.
3. `determineWorkDirectory()` — Resolves and creates the `app.work` directory (defaulting to `<app.home>/wrk`, or `user.dir` if unavailable).
4. `preConfigure()` — Populates the protected `symbols` (`SymbolTable`) with:
   - Environment variables prefixed with `env.` (e.g., `env.PATH`)
   - System properties prefixed with `sys.` (e.g., `sys.user.dir`)
   - Command-line arguments prefixed with `cmd.arg.` (when supplied via `setCommandLineArguments`)
   - `jobdir` (`app.home`) and `wrkdir` (`app.work`)
5. `doConfigure()` — **Override this method** to read parameters from `configuration`, resolve templates with `Template.preProcess(value, symbols)`, and validate required settings (throwing `ConfigurationException` on error).
6. `postConfigure()` — Optional hook called after `doConfigure()`.

When executed, `AbstractSnapJob.run()` delegates to `start()`. Override `start()` with your job's work, and override `stop()` to support graceful shutdown (invoked by the JVM shutdown hook or HTTP control commands).

### Example Custom Snap Job

```java
package com.example.jobs;

import coyote.commons.StringUtil;
import coyote.commons.cfg.ConfigurationException;
import coyote.commons.log.Log;
import coyote.commons.snap.AbstractSnapJob;
import coyote.commons.template.Template;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class ReportJob extends AbstractSnapJob {

    private volatile boolean running = true;
    private String message;
    private File outputFile;

    @Override
    protected void doConfigure() throws ConfigurationException {
        message = configuration.getString("message");
        if (StringUtil.isBlank(message)) {
            throw new ConfigurationException("The 'message' property is required.");
        }

        // Resolve template variables such as [#$wrkdir#] or [#$env.USER#]
        String target = configuration.getString("output");
        if (StringUtil.isBlank(target)) {
            target = "[#$wrkdir#]/report.txt";
        }
        outputFile = new File(Template.preProcess(target, symbols));
    }

    @Override
    public void start() {
        Log.info("Starting " + getName());
        try {
            if (running) {
                Files.writeString(outputFile.toPath(), message + System.lineSeparator());
                Log.info("Wrote report to " + outputFile.getAbsolutePath());
            }
        } catch (IOException e) {
            Log.error("Failed writing report: " + e.getMessage());
        }
    }

    @Override
    public void stop() {
        Log.info("Stopping " + getName());
        running = false;
    }
}
```

---

## Configuring Snap Jobs

Snap Jobs are configured using JSON files. All top-level and job-level section keys are matched case-insensitively.

### Single Job Configuration

A configuration file must contain a `Job` section specifying at least a `class` property. Job-specific settings may be placed inside a nested `configuration` object or directly on the job object itself (if `configuration` is omitted, the entire job section is passed to `SnapJob.configure(Config)`).

```json
{
  "Job": {
    "name": "DailyReport",
    "class": "com.example.jobs.ReportJob",
    "configuration": {
      "message": "Hello from Snap Jobs!",
      "output": "[#$wrkdir#]/daily-report.txt"
    }
  },
  "logging": [
    {
      "StandardError": {
        "name": "error",
        "categories": "warn, error, fatal"
      }
    },
    {
      "StandardOutput": {
        "name": "default",
        "categories": "info, notice"
      }
    }
  ]
}
```

### Class Name Resolution

If the `class` value does not contain a package separator (`.`):

1. `JobLoader` searches the classpath for a matching class name using `ClasspathUtil.resolve(className)`.
2. If none is found, it falls back to prefixing `coyote.` (for example, `"RtwJob"` resolves to `coyote.RtwJob`).

For custom jobs in your own packages, using the fully qualified class name (e.g., `com.example.jobs.ReportJob`) is recommended.

### Multiple Jobs

Define multiple jobs in a single configuration file by making `Job` a JSON array. When multiple jobs are present, `BootStrap` automatically runs them via the internal `Scheduler`:

```json
{
  "Job": [
    {
      "name": "ThreeMinuteJob",
      "class": "RtwJob",
      "Schedule": {
        "minutes": "*/3"
      },
      "Reader": {
        "class": "StaticReader",
        "fields": { "JobName": "ThreeMinuteJob", "Timestamp": "[#$iso8601date#]" }
      },
      "Writer": {
        "class": "ConsoleWriter",
        "format": "json",
        "indent": true
      }
    },
    {
      "name": "HeartbeatJob",
      "class": "com.example.jobs.ReportJob",
      "Schedule": {
        "millis": 30000
      },
      "configuration": {
        "message": "Heartbeat OK"
      }
    }
  ],
  "logging": [
    { "StandardOutput": { "name": "default", "categories": "info, warn, error, fatal" } }
  ]
}
```

### Scheduling and Repeatability

Each job definition supports three ways to run repeatedly:

1. **Fixed interval (`millis`)**: Runs repeatedly every `N` milliseconds using `ScheduledJob`:
   ```json
   "schedule": {
     "millis": 60000
   }
   ```
2. **Cron schedule (`pattern` or individual fields)**: Runs on a cron schedule using `CronJob` and `CronEntry`:
   ```json
   "schedule": {
     "pattern": "*/5 * * * *"
   }
   ```
   Or using individual cron fields (`minutes`, `hours`, `days`, `months`, `weekdays`), which support wildcards (`*`), ranges (`0-15`), steps (`*/2`), lists (`1,6,12`), and range steps (`1-5/2`):
   ```json
   "schedule": {
     "minutes": "0,30",
     "hours": "8-18",
     "weekdays": "1-5"
   }
   ```
   > **Note:** When both `pattern` and individual fields are provided in the same `schedule` block, fields are applied in order so later entries override earlier ones.
3. **Continuous repeat (`repeat`)**: Reschedules the job immediately after each completion:
   ```json
   {
     "name": "DirectoryWatcher",
     "class": "RtwJob",
     "repeat": true
   }
   ```

### Logging Configuration

`LoggingConfigurator` configures `coyote.commons.log.Log` from the top-level `logging` section (either a single object or an array of logger objects). Each entry maps a logger class name to its settings. Unqualified class names default to the `coyote.commons.log` package, which includes:

- `StandardOutput` — writes to `stdout`
- `StandardError` — writes to `stderr`
- `ConsoleAppender` — writes to `stdout` or `stderr` based on `target`
- `FileAppender` — writes to a file specified by `target`
- `CyclingFileAppender` — writes to rotating log files
- `NullLogger` — discards log events

Example with both console and file logging:

```json
"logging": [
  {
    "StandardError": {
      "name": "error",
      "categories": "warn, error, fatal"
    }
  },
  {
    "StandardOutput": {
      "name": "console",
      "categories": "info, notice, debug"
    }
  },
  {
    "FileAppender": {
      "name": "file",
      "target": "myjob.log",
      "categories": "info, notice, warn, error, fatal"
    }
  }
]
```

- Relative file `target` paths are resolved under `<app.home>/log` (or the configuration file's directory / `<user.dir>/snap/log` if `app.home` is not set).
- If no `logging` section is present in the configuration file, `LoggingConfigurator` installs `NullLogger`, suppressing log output after configuration loads.

### Integrated HTTP Management Server

Adding a top-level `Server` section starts an embedded `HTTPDRouter` for remote monitoring and control (including Basic Auth, group access control, IP ACLs, DoS rate limiting, and TLS/HTTPS):

```json
{
  "Server": {
    "port": 8080,
    "Users": {
      "User": {
        "Name": "admin",
        "Password": "secretPassword",
        "Groups": "admin"
      }
    }
  },
  "Job": {
    "name": "MonitoredJob",
    "class": "com.example.jobs.ReportJob",
    "schedule": { "millis": 60000 },
    "configuration": { "message": "Running..." }
  }
}
```

Built-in endpoints:
- `GET /api/status` — Returns loader status.
- `POST /api/command` — Accepts JSON `{ "command": "start" | "stop" | "shutdown" }` (protected with `@Auth`).

See [BootStrap HTTP Server Guide](bootstrap-http-server.md) for full details on TLS, authentication, and custom responders.

---

## The `coyote.BootStrap` Loader

`coyote.BootStrap` is the main class for executing Snap Jobs from the command line. It standardizes startup, configuration discovery, logging, scheduling, and shutdown across all jobs.

### Execution Lifecycle

When `BootStrap.main(String[] args)` runs:

1. **Static initialization**: Enables console logging (`Log.initConsoleLogging()`) for startup messages and installs a default `UncaughtExceptionHandler` on threads to log fatal stack traces.
2. **Environment check**: Validates `app.home` if set via system property or environment variable.
3. **Argument parsing**: Parses CLI flags (`-h`, `-d`, `-q`) and extracts the first non-option argument as the configuration location.
4. **Configuration resolution & loading**: Resolves the configuration file or URI, reads the JSON into a `Config`, and sets the `cfg.uri` (and `cfg.dir` for local files) system properties.
5. **Logging setup**: Passes the loaded configuration to `LoggingConfigurator.configure(...)`.
6. **Job loading**: Loads all jobs under the `Job` section using `JobLoader.loadJobs(configuration)`. Each job is wrapped in a `SnapJobRunner` that catches and logs any `Throwable` from `start()` so a failing job will not crash sibling jobs or the scheduler.
7. **Server setup (optional)**: If a `Server` section is present, configures the embedded HTTP management server.
8. **Execution & shutdown**: Registers a JVM shutdown hook (`BootstrapHook`) to stop active jobs, shut down the scheduler, and stop the HTTP server cleanly on termination, then executes the job(s).

### Direct vs. Scheduler Mode

`BootStrap` chooses its execution mode automatically:

- **Direct (single-job) mode**: Used when there is **one** job, it is **not repeatable** (no `schedule` and `repeat` is not `true`), and **no `Server`** is configured. `BootStrap` runs the job directly on the main thread and exits with code `0` once `start()` returns.
- **Scheduler (daemon/multi-job) mode**: Used when there are **multiple jobs**, **any job is repeatable/scheduled**, or a **`Server`** is configured. `BootStrap` registers all jobs with `coyote.commons.job.Scheduler`, starts the HTTP server (if configured), and runs the scheduler loop until stopped or interrupted.

### Configuration Location Resolution

The first non-option CLI argument can be a URI or a file path. `BootStrap` resolves it as follows:

1. **URI with scheme** (e.g., `file:///opt/app/cfg/job.json`, `http://...`, `https://...`): Loaded directly from the URI.
2. **Exact file path**: If the argument points to an existing absolute or relative local file, that file is used.
3. **Shared `cfg` directory (`<app.home>/cfg/<arg>`)**: For relative paths, if `app.home` is set and `<app.home>/cfg/<arg>` exists, it is used.
4. **Local `.json` fallback (`<arg>.json`)**: Checks for `<arg>.json` in the current working directory.
5. **Shared `cfg` `.json` fallback (`<app.home>/cfg/<arg>.json`)**: If `app.home` is set, checks `<app.home>/cfg/<arg>.json`.

This lets you run a job simply by its base name (e.g., `Simple`) when `app.home` points to a directory containing `cfg/Simple.json`.

### Application Directories and Properties

Directory resolution is managed by `coyote.commons.CoyoteEnvironment`, where **JVM system properties take precedence over environment variables**:

| Property / Variable | Purpose | Default / Behavior |
| :--- | :--- | :--- |
| `app.home` | Application home directory. Used by `BootStrap` to locate `cfg/` and by `LoggingConfigurator` to locate `log/`. | Set via `-Dapp.home=...` or `app.home` env var. In `AbstractSnapJob`, defaults to the current working directory (`user.dir`) if unset. |
| `app.work` | Working directory for job artifacts and outputs (`[#$wrkdir#]`). | Set via `-Dapp.work=...` or `app.work` env var. Defaults to `<app.home>/wrk` (created automatically if missing), or `user.dir`. |
| `cfg.uri` | Set automatically by `BootStrap` to the resolved configuration URI. | Read-only runtime property. |
| `cfg.dir` | Set automatically by `BootStrap` to the parent directory of the configuration file (for local `file:` URIs). | Read-only runtime property. |

### Command-Line Options

`BootStrap` parses POSIX-style options before the configuration location:

| Option | Long Option | Description |
| :--- | :--- | :--- |
| `-h` | `--help` | Print help and exit (`0`). |
| `-d` | `--debug` | Enable logging for all categories during startup. |
| `-q` | `--quiet` | Disable logging for all categories during startup. |

### Exit Codes

| Code | Meaning |
| :---: | :--- |
| `0` | Normal completion (or `-h` / `--help`). |
| `1` | No `Job` section found in configuration (or no configuration URI defined). |
| `2` | No jobs were created from the configuration. |
| `6` | `ConfigurationException` while loading or configuring jobs. |
| `7` | Error reading or parsing the configuration file/URI. |
| `8` | No configuration location was specified on the command line. |
| `9` | Configuration file was not found. |
| `10` | The `<app.home>/cfg` path exists but is not a directory. |
| `11` | The `<app.home>/cfg` directory does not exist. |
| `12` | Relative configuration file was not found and `app.home` is not set. |
| `13` | Configuration file exists but is not readable. |

---

## Running Snap Jobs from the Command Line

### Invoking `coyote.BootStrap` with `java`

Build or obtain the Coyote Commons JAR along with your job classes and any dependencies on the classpath, then invoke `coyote.BootStrap` with the configuration file path or URI:

```bash
# Run a job from a local JSON file
java -cp "target/commons-1.20.0.jar:my-jobs.jar" coyote.BootStrap path/to/myjob.json

# Run with app.home and app.work configured (resolves /opt/myapp/cfg/myjob.json)
java -Dapp.home=/opt/myapp -Dapp.work=/opt/myapp/wrk \
     -cp "/opt/myapp/lib/*" \
     coyote.BootStrap myjob

# Enable verbose startup logging or silence startup logs
java -cp "/opt/myapp/lib/*" coyote.BootStrap -d myjob.json
java -cp "/opt/myapp/lib/*" coyote.BootStrap -q myjob.json

# Load a job configuration over HTTP/HTTPS
java -cp "/opt/myapp/lib/*" coyote.BootStrap https://config.example.com/jobs/myjob.json
```

On Windows, replace `:` with `;` in the `-cp` classpath argument.

### Using the `snap` Launcher Scripts

This project includes ready-made launcher scripts in `src/dist/bin/`:

- **`src/dist/bin/snap`** (Unix / Linux / macOS)
- **`src/dist/bin/snap.bat`** (Windows)

The scripts expect a standard distribution directory layout:

```text
<APP_HOME>/
├── bin/
│   ├── snap          # *nix launcher script
│   └── snap.bat      # Windows launcher script
├── cfg/              # JSON job configuration files
├── lib/              # commons JAR, custom job JARs, and dependencies
├── fix/              # Optional patch classes (prepended to classpath)
├── wrk/              # Default working directory (app.work)
└── log/              # Default directory for relative log files
```

The launcher script automatically detects `APP_HOME` from its own location, builds the classpath from `fix/`, `cfg/` (on *nix), and `lib/*.jar`, sets `-Dapp.home` (and `-Dapp.work` on *nix), applies `JAVA_OPTS` and `SNAP_OPTS`, and launches `coyote.BootStrap`:

```bash
# Run <APP_HOME>/cfg/Simple.json
bin/snap Simple

# Run with an explicit file path
bin/snap /etc/myapp/daily-report.json

# Pass custom JVM options
SNAP_OPTS="-Xms128m -Xmx512m" bin/snap MultiJobDaemon
```

On Windows:

```cmd
bin\snap.bat Simple
```

### Running Programmatically

You can also load and execute Snap Jobs directly inside an existing Java application without invoking `BootStrap`:

```java
Config cfg = Config.read(new File("myjob.json").toURI());

// Load all jobs (respecting schedules and repeat flags)
List<ScheduledJob> jobs = JobLoader.loadJobs(cfg);
for (ScheduledJob job : jobs) {
    job.run();
}
```

Or load a single `SnapJob` from a job config section:

```java
SnapJob job = JobLoader.loadJob(jobConfig);
job.setCommandLineArguments(args);
job.start();
```

---

## Related Documentation

- [Scheduler Documentation](Scheduler.md) — Details on `coyote.commons.job.Scheduler` and `ScheduledJob`.
- [BootStrap HTTP Server Guide](bootstrap-http-server.md) — Remote control, TLS/HTTPS, authentication, and custom responders.
- [Transform Engine Guide](TransformEngine.md) — Configuring `coyote.RtwJob` Read-Transform-Write pipelines.
- [Vault Guide](Vault.md) — Using the `coyote.Vault` Snap Job and encrypted secrets.
- [Template Guide](Templates/Template.md) & [SymbolTable Guide](Templates/SymbolTable.md) — Template syntax (`[#$symbol#]`) and built-in symbols.
