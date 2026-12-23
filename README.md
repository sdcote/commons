Coyote Commons
==============

A library of utility classes gathered since the early days of Java 1.

This is a library of various utility classes to make life a bit easier. It was developed over the past 15+ years of working on various projects and represents a collection of helpful routines created since Java 1.1, many of which have since been included in one form or another in either the Java API set or some other open source project.

Sure there is probably a function in this collection that is already provided by another commons project, but I/we were just not interested in adding another dependency to our project just for a function or two.

This library will grow as I go through my code libraries and find useful functions and classes in other projects.

Security
--------
There are several security related classes in this package including encryption utilities and a security context model to implement Role Based Access Control (RBAC) in any Java component. Multiple security contexts can be supported and the permissions model is extensible.
 
These security classes form the building blocks of more secure components and require their proper employment at the application level to secure a component or application.


Build and Publish
-----------------
This project uses JitPack to build and publish the library. The build and publish process is automated using Drone CI and JitPack. The build process is defined in the jitpack.yml file and the publish process is defined in the .drone.yml file. The build and publish process is triggered by a push to the master branch or a tag push.

Releasing a new version is as easy as pushing a release tag to the main branch. The build and publish process will be triggered automatically by Drone CI and JitPack.

```bash
git tag -a v1.20.0 -m "Release 1.20.0"
git push origin v1.20.0
```

Consuming the dependency just need to use the jitpack.io repository and reference the release tag (or commit id):

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>com.github.sdcote</groupId>
        <artifactId>commons</artifactId>
        <version>v1.20.0</version>
    </dependency>
</dependencies>
```

Features 
========

Snap Jobs
---------
Snap Jobs (`coyote.commons.snap.SnapJob`) provide a lightweight, configuration-driven framework for creating and running standalone or scheduled Java jobs without CLI boilerplate. Extend `coyote.commons.snap.AbstractSnapJob` to implement your job logic, define one or more jobs (along with optional cron/interval schedules, logging, and an embedded HTTP management server) in a JSON configuration file, and launch them from the command line using `coyote.BootStrap`:

```bash
java -cp "target/commons-1.20.0.jar:lib/*" coyote.BootStrap myjob.json
```

See the [Snap Jobs Guide](docs/SnapJobs.md) for detailed instructions on creating custom jobs, configuring single or multi-job schedules, using `coyote.BootStrap`, and running jobs from the command line.